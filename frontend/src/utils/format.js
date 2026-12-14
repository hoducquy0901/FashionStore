const formatter = new Intl.NumberFormat('vi-VN');
export const money = (value) => `${formatter.format(Number(value) || 0)} ₫`;
