/**
 * Dữ liệu mock (lấy từ docs/mock/ khi chạy USE_MOCK = true).
 * Hiện để trống vì thư mục docs/mock/ chưa có trong bản repo này.
 */
const MockStore = (() => {
  const tables = [];
  const orders = [];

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
        errorCode: "ORDER_NOT_FOUND",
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
        errorCode: "ORDER_NOT_FOUND",
        data: null,
      };
    }
    order.status = "PAID";
    order.paymentMethod = paymentMethod || "CASH";
    order.paidAt = new Date().toISOString();
    order.updatedAt = order.paidAt;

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
