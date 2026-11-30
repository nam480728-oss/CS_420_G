package com.cs420.restaurant.realtime;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.messaging.converter.MappingJackson2MessageConverter;
import org.springframework.messaging.simp.stomp.StompFrameHandler;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.messaging.simp.stomp.StompSession;
import org.springframework.messaging.simp.stomp.StompSessionHandlerAdapter;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;

import java.lang.reflect.Type;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test đầu-cuối trên server thật (cổng ngẫu nhiên) + MySQL thật:
 * STOMP client subscribe → gọi REST → nhận đúng sự kiện realtime.
 * Cần MySQL, bật bằng DB_IT=true. Bàn 10 được dùng và dọn sạch sau test.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EnabledIfEnvironmentVariable(named = "DB_IT", matches = "true")
class WebSocketIntegrationTest {

    private static final int TABLE_ID = 10;

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate rest;

    @Autowired
    private JdbcTemplate jdbc;

    private final ObjectMapper json = new ObjectMapper();
    private final BlockingQueue<JsonNode> orders = new LinkedBlockingQueue<>();
    private final BlockingQueue<JsonNode> tables = new LinkedBlockingQueue<>();
    private StompSession session;

    @BeforeEach
    void connectAndSubscribe() throws Exception {
        cleanTable();
        WebSocketStompClient stomp = new WebSocketStompClient(new StandardWebSocketClient());
        // Server gửi content-type application/json → dùng converter JSON (StringMessageConverter chỉ nhận text/plain)
        stomp.setMessageConverter(new MappingJackson2MessageConverter());
        stomp.setDefaultHeartbeat(new long[]{0, 0});
        session = stomp.connectAsync("ws://localhost:" + port + "/ws", new StompSessionHandlerAdapter() { })
                .get(5, TimeUnit.SECONDS);
        session.subscribe("/topic/orders", handler(orders));
        session.subscribe("/topic/tables", handler(tables));
        Thread.sleep(300);   // chờ SUBSCRIBE tới broker
    }

    @AfterEach
    void tearDown() {
        if (session != null) {
            session.disconnect();
        }
        cleanTable();
    }

    private void cleanTable() {
        jdbc.update("DELETE oi FROM order_items oi JOIN orders o ON o.id = oi.order_id WHERE o.table_id = ?", TABLE_ID);
        jdbc.update("DELETE FROM orders WHERE table_id = ?", TABLE_ID);
        jdbc.update("UPDATE dining_tables SET status = 'AVAILABLE' WHERE id = ?", TABLE_ID);
    }

    private StompFrameHandler handler(BlockingQueue<JsonNode> queue) {
        return new StompFrameHandler() {
            @Override
            public Type getPayloadType(StompHeaders headers) {
                return JsonNode.class;
            }

            @Override
            public void handleFrame(StompHeaders headers, Object payload) {
                queue.add((JsonNode) payload);
            }
        };
    }

    private ResponseEntity<String> post(String path, String body) {
        HttpHeaders h = new HttpHeaders();
        // Phải ghi rõ UTF-8, mặc định String body được mã hóa ISO-8859-1 làm hỏng tiếng Việt
        h.setContentType(new MediaType(MediaType.APPLICATION_JSON, java.nio.charset.StandardCharsets.UTF_8));
        return rest.postForEntity("http://localhost:" + port + "/api/v1" + path, new HttpEntity<>(body, h), String.class);
    }

    @Test
    void restWritesArePushedOverWebSocketAfterCommit() throws Exception {
        // 1. Mở order → ORDER_CREATED (/topic/orders) + TABLE_STATUS_CHANGED (/topic/tables)
        ResponseEntity<String> created = post("/orders", """
                {"tableId":10,"waiterName":"Thịnh","items":[{"menuItemId":2,"quantity":1},{"menuItemId":13,"quantity":1}]}
                """);
        assertThat(created.getStatusCode().value()).isEqualTo(201);
        int orderId = json.readTree(created.getBody()).at("/data/id").asInt();

        JsonNode orderMsg = orders.poll(5, TimeUnit.SECONDS);
        assertThat(orderMsg).as("phải nhận ORDER_CREATED").isNotNull();
        assertThat(orderMsg.get("type").asText()).isEqualTo("ORDER_CREATED");
        assertThat(orderMsg.get("timestamp").asText()).matches("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}");
        // data của sự kiện = đúng object Order mà REST trả về
        assertThat(orderMsg.get("data")).isEqualTo(json.readTree(created.getBody()).get("data"));

        JsonNode tableMsg = tables.poll(5, TimeUnit.SECONDS);
        assertThat(tableMsg).as("phải nhận TABLE_STATUS_CHANGED").isNotNull();
        assertThat(tableMsg.get("type").asText()).isEqualTo("TABLE_STATUS_CHANGED");
        assertThat(tableMsg.get("data").toString()).isEqualTo("{\"tableId\":10,\"status\":\"OCCUPIED\"}");

        // 2. Mở lại bàn → 409, KHÔNG có sự kiện nào (transaction rollback)
        assertThat(post("/orders", "{\"tableId\":10,\"waiterName\":\"Tú\",\"items\":[{\"menuItemId\":1,\"quantity\":1}]}")
                .getStatusCode().value()).isEqualTo(409);
        assertThat(orders.poll(800, TimeUnit.MILLISECONDS)).isNull();
        assertThat(tables.poll(200, TimeUnit.MILLISECONDS)).isNull();

        // 3. Thêm món → ORDER_ITEMS_ADDED với total mới, bàn không đổi trạng thái
        assertThat(post("/orders/" + orderId + "/items", "{\"items\":[{\"menuItemId\":15,\"quantity\":2}]}")
                .getStatusCode().value()).isEqualTo(200);
        JsonNode added = orders.poll(5, TimeUnit.SECONDS);
        assertThat(added).isNotNull();
        assertThat(added.get("type").asText()).isEqualTo("ORDER_ITEMS_ADDED");
        assertThat(added.at("/data/total").asLong()).isEqualTo(50000 + 30000 + 2 * 10000);
        assertThat(added.at("/data/items").size()).isEqualTo(3);
        assertThat(tables.poll(500, TimeUnit.MILLISECONDS)).isNull();

        // 4. Thanh toán → ORDER_PAID (status PAID) + TABLE_STATUS_CHANGED về AVAILABLE
        ResponseEntity<String> paid = post("/orders/" + orderId + "/pay", "{\"paymentMethod\":\"TRANSFER\"}");
        assertThat(paid.getStatusCode().value()).isEqualTo(200);
        JsonNode paidMsg = orders.poll(5, TimeUnit.SECONDS);
        assertThat(paidMsg).isNotNull();
        assertThat(paidMsg.get("type").asText()).isEqualTo("ORDER_PAID");
        assertThat(paidMsg.at("/data/status").asText()).isEqualTo("PAID");
        assertThat(paidMsg.at("/data/paymentMethod").asText()).isEqualTo("TRANSFER");
        assertThat(paidMsg.get("data")).isEqualTo(json.readTree(paid.getBody()).get("data"));
        JsonNode freed = tables.poll(5, TimeUnit.SECONDS);
        assertThat(freed).isNotNull();
        assertThat(freed.get("data").toString()).isEqualTo("{\"tableId\":10,\"status\":\"AVAILABLE\"}");

        // 5. Thanh toán lần 2 → 409, thêm món vào order đã đóng → 409; không có sự kiện nào
        assertThat(post("/orders/" + orderId + "/pay", "{\"paymentMethod\":\"CASH\"}").getStatusCode().value())
                .isEqualTo(409);
        assertThat(post("/orders/" + orderId + "/items", "{\"items\":[{\"menuItemId\":1,\"quantity\":1}]}")
                .getStatusCode().value()).isEqualTo(409);
        assertThat(orders.poll(800, TimeUnit.MILLISECONDS)).isNull();
        assertThat(tables.poll(200, TimeUnit.MILLISECONDS)).isNull();

        // 6. Bàn trống lại → mở order mới cho bàn đó được
        assertThat(post("/orders", "{\"tableId\":10,\"waiterName\":\"Tú\",\"items\":[{\"menuItemId\":1,\"quantity\":1}]}")
                .getStatusCode().value()).isEqualTo(201);
    }
}
