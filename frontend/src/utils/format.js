export const vnd = (n) => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND', maximumFractionDigits: 0 }).format(Number(n || 0));
export const date = (s) => s ? new Date(s).toLocaleDateString('vi-VN') : '—';
export const datetime = (s) => s ? new Date(s).toLocaleString('vi-VN') : '—';
export const errMsg = (e) => e instanceof Error ? e.message : 'Có lỗi xảy ra';
export const currentMonth = () => ({ month: new Date().getMonth() + 1, year: new Date().getFullYear() });
