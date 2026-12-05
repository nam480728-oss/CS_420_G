/**
 * Tầng gọi REST API cho Web Thu ngân.
 * Đọc khung phản hồi chuẩn: { success, message, errorCode, data }
 */
const ApiClient = (() => {
  class ApiError extends Error {
    constructor(message, errorCode = null, status = 0) {
      super(message || "Lỗi kết nối máy chủ");
      this.name = "ApiError";
      this.errorCode = errorCode;
      this.status = status;
    }
  }

  async function request(path, options = {}) {
    const url = `${API_BASE_URL.replace(/\/$/, "")}${path}`;
    let response;
    try {
      response = await fetch(url, {
        headers: {
          "Content-Type": "application/json",
          ...(options.headers || {}),
        },
        ...options,
      });
    } catch (_err) {
      throw new ApiError("Không kết nối được máy chủ", "NETWORK_ERROR");
    }

    let payload = null;
    const contentType = response.headers.get("content-type") || "";
    if (contentType.includes("application/json")) {
      payload = await response.json();
    } else {
      const text = await response.text();
      if (!response.ok) {
        throw new ApiError(text || `HTTP ${response.status}`, null, response.status);
      }
      return text;
    }

    if (!response.ok || (payload && payload.success === false)) {
      const msg = (payload && payload.message) || `Yêu cầu thất bại (${response.status})`;
      const code = (payload && payload.errorCode) || null;
      throw new ApiError(msg, code, response.status);
    }

    if (payload && Object.prototype.hasOwnProperty.call(payload, "data")) {
      return payload.data;
    }
    return payload;
  }

  function unwrapMock(result) {
    if (!result || result.success === false) {
      throw new ApiError(
        (result && result.message) || "Thao tác mock thất bại",
        (result && result.errorCode) || "MOCK_ERROR",
        400
      );
    }
    return result.data;
  }

  /**
   * GET /tables
   * @returns {Promise<Array>}
   */
  async function getTables() {
    if (USE_MOCK) {
      return unwrapMock(MockStore.getTables());
    }
    return request("/tables");
  }

  /**
   * GET /orders?status=OPEN
   * @param {string} [status="OPEN"]
   * @returns {Promise<Array>}
   */
  async function getOrders(status = "OPEN") {
    if (USE_MOCK) {
      return unwrapMock(MockStore.getOrders(status));
    }
    const query = status ? `?status=${encodeURIComponent(status)}` : "";
    return request(`/orders${query}`);
  }

  /**
   * GET /orders/{id}
   * @param {number|string} orderId
   * @returns {Promise<Object>}
   */
  async function getOrderById(orderId) {
    if (USE_MOCK) {
      return unwrapMock(MockStore.getOrderById(orderId));
    }
    return request(`/orders/${encodeURIComponent(orderId)}`);
  }

  /**
   * POST /orders/{id}/pay
   * @param {number|string} orderId
   * @param {"CASH"|"TRANSFER"} paymentMethod
   * @returns {Promise<Object>}
   */
  async function payOrder(orderId, paymentMethod) {
    if (USE_MOCK) {
      return unwrapMock(MockStore.payOrder(orderId, paymentMethod));
    }
    return request(`/orders/${encodeURIComponent(orderId)}/pay`, {
      method: "POST",
      body: JSON.stringify({ paymentMethod }),
    });
  }

  return {
    ApiError,
    getTables,
    getOrders,
    getOrderById,
    payOrder,
  };
})();
