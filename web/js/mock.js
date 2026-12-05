/**
 * Dữ liệu mock khi chạy USE_MOCK = true.
 * Chép từ docs/mock/tables.json và docs/mock/orders-open.json.
 */
const MockStore = (() => {
  const tables = [
    {"id": 1, "code": "B01", "name": "Bàn 01", "area": "Tầng 1", "capacity": 2, "status": "AVAILABLE", "currentOrder": null},
    {"id": 2, "code": "B02", "name": "Bàn 02", "area": "Tầng 1", "capacity": 2, "status": "AVAILABLE", "currentOrder": null},
    {"id": 3, "code": "B03", "name": "Bàn 03", "area": "Tầng 1", "capacity": 4, "status": "AVAILABLE", "currentOrder": null},
    {"id": 4, "code": "B04", "name": "Bàn 04", "area": "Tầng 1", "capacity": 4, "status": "AVAILABLE", "currentOrder": null},
    {"id": 5, "code": "B05", "name": "Bàn 05", "area": "Tầng 1", "capacity": 4, "status": "OCCUPIED", "currentOrder": {"id": 7, "orderCode": "OD-0007", "itemCount": 3, "total": 125000, "createdAt": "2026-12-02T11:02:10"}},
    {"id": 6, "code": "B06", "name": "Bàn 06", "area": "Tầng 1", "capacity": 6, "status": "AVAILABLE", "currentOrder": null},
    {"id": 7, "code": "B07", "name": "Bàn 07", "area": "Tầng 2", "capacity": 4, "status": "AVAILABLE", "currentOrder": null},
    {"id": 8, "code": "B08", "name": "Bàn 08", "area": "Tầng 2", "capacity": 4, "status": "OCCUPIED", "currentOrder": {"id": 8, "orderCode": "OD-0008", "itemCount": 3, "total": 95000, "createdAt": "2026-12-02T11:15:40"}},
    {"id": 9, "code": "B09", "name": "Bàn 09", "area": "Tầng 2", "capacity": 6, "status": "AVAILABLE", "currentOrder": null},
    {"id": 10, "code": "B10", "name": "Bàn 10", "area": "Tầng 2", "capacity": 8, "status": "AVAILABLE", "currentOrder": null},
  ];
  const orders = [
    {"id": 7, "orderCode": "OD-0007", "status": "OPEN", "table": {"id": 5, "code": "B05", "name": "Bàn 05"}, "waiterName": "Thịnh", "note": "", "items": [{"id": 13, "menuItemId": 1, "itemName": "Phở bò tái", "unitPrice": 55000, "quantity": 2, "lineTotal": 110000, "note": "ít hành", "createdAt": "2026-12-02T11:02:10"}, {"id": 14, "menuItemId": 11, "itemName": "Trà chanh", "unitPrice": 15000, "quantity": 1, "lineTotal": 15000, "note": "", "createdAt": "2026-12-02T11:02:10"}], "itemCount": 3, "total": 125000, "paymentMethod": null, "createdAt": "2026-12-02T11:02:10", "paidAt": null},
    {"id": 8, "orderCode": "OD-0008", "status": "OPEN", "table": {"id": 8, "code": "B08", "name": "Bàn 08"}, "waiterName": "Nhân viên 4", "note": "", "items": [{"id": 15, "menuItemId": 3, "itemName": "Cơm tấm sườn bì chả", "unitPrice": 45000, "quantity": 1, "lineTotal": 45000, "note": "", "createdAt": "2026-12-02T11:15:40"}, {"id": 16, "menuItemId": 12, "itemName": "Cà phê sữa đá", "unitPrice": 25000, "quantity": 2, "lineTotal": 50000, "note": "", "createdAt": "2026-12-02T11:15:40"}], "itemCount": 3, "total": 95000, "paymentMethod": null, "createdAt": "2026-12-02T11:15:40", "paidAt": null},
  ];

  function clone(obj) {
    return JSON.parse(JSON.stringify(obj));
  }

  function envelope(data, message = "OK") {
    return {
      success: true,
      message,
      errorCode: null,
      data: clone(data),
    };
  }

  function getTables() {
    return envelope(tables);
  }

  function getOrders(status) {
    const filtered = status
      ? orders.filter((o) => String(o.status).toUpperCase() === String(status).toUpperCase())
      : orders;
    return envelope(filtered);
  }

  function getOrderById(id) {
    const found = orders.find((o) => Number(o.id) === Number(id));
    if (!found) {
      return {
        success: false,
        message: `Không tìm thấy order #${id}`,
        errorCode: "NOT_FOUND",
        data: null,
      };
    }
    return envelope(found);
  }

  function payOrder(id, paymentMethod) {
    const order = orders.find((o) => Number(o.id) === Number(id));
    if (!order) {
      return {
        success: false,
        message: `Không tìm thấy order #${id}`,
        errorCode: "NOT_FOUND",
        data: null,
      };
    }
    if (order.status === "PAID") {
      return {
        success: false,
        message: `Order ${order.orderCode} đã được thanh toán`,
        errorCode: "ORDER_ALREADY_PAID",
        data: null,
      };
    }
    order.status = "PAID";
    order.paymentMethod = paymentMethod;
    // Giờ địa phương dạng "2026-12-02T11:02:10", giống server
    order.paidAt = new Date().toLocaleString("sv-SE").replace(" ", "T");

    const table = tables.find((t) => t.id === order.table.id);
    table.status = "AVAILABLE";
    table.currentOrder = null;

    return envelope(order, "Thanh toán thành công");
  }

  return {
    tables,
    orders,
    getTables,
    getOrders,
    getOrderById,
    payOrder,
  };
})();
