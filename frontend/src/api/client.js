const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080';
export class ApiError extends Error {
    constructor(message, status, details) { super(message); this.status = status; this.details = details; }
}
export function assetUrl(path) { if (!path)
    return ''; return path.startsWith('http') ? path : `${API_URL}${path}`; }
export async function api(path, options = {}) {
    const token = localStorage.getItem('employee_hub_token');
    const headers = new Headers(options.headers);
    if (!(options.body instanceof FormData))
        headers.set('Content-Type', 'application/json');
    if (token)
        headers.set('Authorization', `Bearer ${token}`);
    const res = await fetch(`${API_URL}${path}`, { ...options, headers });
    if (res.status === 401) {
        localStorage.removeItem('employee_hub_token');
        localStorage.removeItem('employee_hub_user');
        if (location.pathname != '/login')
            location.href = '/login';
    }
    if (!res.ok) {
        let data = {};
        try {
            data = await res.json();
        }
        catch { }
        throw new ApiError(data.message || `Lỗi HTTP ${res.status}`, res.status, data);
    }
    if (res.status === 204)
        return undefined;
    const ct = res.headers.get('content-type') || '';
    return ct.includes('json') ? res.json() : res.blob();
}
export const get = (p) => api(p);
export const post = (p, b) => api(p, { method: 'POST', body: b === undefined ? undefined : JSON.stringify(b) });
export const put = (p, b) => api(p, { method: 'PUT', body: JSON.stringify(b) });
export const patch = (p, b) => api(p, { method: 'PATCH', body: JSON.stringify(b) });
export const del = (p) => api(p, { method: 'DELETE' });
export async function upload(path, file, params = '') { const fd = new FormData(); fd.append('file', file); return api(`${path}${params}`, { method: 'POST', body: fd }); }
export async function download(path, filename) { const blob = await api(path); const u = URL.createObjectURL(blob); const a = document.createElement('a'); a.href = u; a.download = filename; a.click(); URL.revokeObjectURL(u); }
