// 125000 -> "125.000 ₫" (không phụ thuộc Intl của máy)
export const formatMoney = (value) =>
  `${String(value).replace(/\B(?=(\d{3})+(?!\d))/g, '.')} ₫`;

// "2026-12-02T11:02:10" -> "11:02" (server đã trả giờ VN)
export const formatTime = (value) => (value ? value.slice(11, 16) : '');

export const TABLE_STATUS = {
  AVAILABLE: { label: 'Trống', color: '#16A34A' },
  OCCUPIED: { label: 'Có khách', color: '#DC2626' },
};

export const COLORS = { primary: '#C2410C', background: '#F9FAFB' };
