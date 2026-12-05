/**
 * Tầng WebSocket STOMP cho Web Thu ngân (WEB-03 & WEB-05).
 * Subscribe:
 *   - /topic/tables
 *   - /topic/orders
 * Tự động kết nối lại sau 3000ms khi mất kết nối.
 */
const SocketClient = (() => {
  let client = null;
  let hasConnectedOnce = false;
  let isDisconnected = false;
  let handlers = {
    onStatusChange: () => {},
    onTableEvent: () => {},
    onOrderEvent: () => {},
    onConnected: () => {},
    onLog: () => {},
  };

  function normalizeMessage(raw) {
    let parsed = raw;
    if (typeof raw === "string") {
      try {
        parsed = JSON.parse(raw);
      } catch (_err) {
        return { eventType: "UNKNOWN", data: raw, raw };
      }
    }
    const eventType = String(
      (parsed && (parsed.eventType || parsed.type || parsed.event)) || "UNKNOWN"
    ).toUpperCase();
    const data =
      parsed && Object.prototype.hasOwnProperty.call(parsed, "data")
        ? parsed.data
        : parsed && Object.prototype.hasOwnProperty.call(parsed, "payload")
          ? parsed.payload
          : parsed;

    return { eventType, data, raw: parsed };
  }

  function setStatus(status, detail) {
    handlers.onStatusChange(status, detail);
  }

  function dispatchTopic(topic, body) {
    const normalized = normalizeMessage(body);
    if (topic === "/topic/tables") {
      handlers.onTableEvent(normalized);
    } else if (topic === "/topic/orders") {
      handlers.onOrderEvent(normalized);
    }
  }

  function connect(customHandlers = {}) {
    handlers = { ...handlers, ...customHandlers };

    if (USE_MOCK) {
      hasConnectedOnce = true;
      isDisconnected = false;
      setStatus("mock", "Chế độ Mock");
      handlers.onLog("SYSTEM", "Đang chạy ở chế độ Mock (USE_MOCK = true).");
      return;
    }

    if (!window.StompJs || !window.StompJs.Client) {
      setStatus("disconnected", "Thiếu thư viện @stomp/stompjs");
      handlers.onLog("SYSTEM", "Lỗi: Không tải được js/vendor/stomp.umd.min.js.");
      return;
    }

    if (client) {
      try {
        client.deactivate();
      } catch (_err) {
        // Bỏ qua lỗi khi đóng client cũ
      }
    }

    setStatus("connecting", "Đang kết nối...");

    client = new window.StompJs.Client({
      brokerURL: WS_URL,
      reconnectDelay: SOCKET_RECONNECT_DELAY_MS,
      heartbeatIncoming: 10000,
      heartbeatOutgoing: 10000,

      onConnect: () => {
        const isReconnect = hasConnectedOnce && isDisconnected;
        hasConnectedOnce = true;
        isDisconnected = false;
        setStatus("connected", "Đã kết nối");

        client.subscribe("/topic/tables", (frame) => {
          dispatchTopic("/topic/tables", frame.body);
        });

        client.subscribe("/topic/orders", (frame) => {
          dispatchTopic("/topic/orders", frame.body);
        });

        if (isReconnect) {
          handlers.onLog("SYSTEM", "Đã kết nối lại máy chủ! Đang tải lại dữ liệu...");
        } else {
          handlers.onLog("SYSTEM", `Đã kết nối STOMP (${WS_URL}) và đăng ký /topic/tables, /topic/orders.`);
        }

        // API.md mục 7.3: mỗi lần kết nối (kể cả lần đầu) đều tải lại dữ liệu qua REST
        handlers.onConnected({ isReconnect });
      },

      onStompError: (frame) => {
        const msg = (frame && frame.headers && frame.headers.message) || "Lỗi STOMP broker";
        setStatus("reconnecting", msg);
        handlers.onLog("SYSTEM", `Lỗi STOMP: ${msg}`);
      },

      onWebSocketClose: () => {
        if (!isDisconnected) {
          isDisconnected = true;
          handlers.onLog(
            "SYSTEM",
            `Mất kết nối WebSocket. Tự động thử lại mỗi ${SOCKET_RECONNECT_DELAY_MS / 1000} giây...`
          );
        }
        setStatus("reconnecting", "Mất kết nối – đang thử lại...");
      },

      onWebSocketError: () => {
        if (!isDisconnected) {
          isDisconnected = true;
        }
        setStatus("reconnecting", "Mất kết nối – đang thử lại...");
      },
    });

    client.activate();
  }

  function disconnect() {
    if (client) {
      client.deactivate();
      client = null;
    }
    setStatus("disconnected", "Đã ngắt kết nối");
  }

  return {
    connect,
    disconnect,
  };
})();
