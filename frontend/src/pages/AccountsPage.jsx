import { useEffect, useState } from 'react';
import { Plus, Pencil, Trash2, KeyRound } from 'lucide-react';
import { del, get, patch, post, put } from '../api/client';
import { Badge, Button, Card, Empty, Field, Loading, Modal, PageHeader } from '../components/ui';
import { datetime, errMsg } from '../utils/format';
const blank = { username: '', email: '', password: '123456', role: 'EMPLOYEE', employeeId: '', enabled: true };
export default function AccountsPage() { const [data, setData] = useState([]); const [emps, setEmps] = useState([]); const [loading, setLoading] = useState(true); const [edit, setEdit] = useState(null); const [open, setOpen] = useState(false); const [form, setForm] = useState(blank); const [error, setError] = useState(''); const load = () => Promise.all([get('/api/accounts'), get('/api/employees')]).then(([a, b]) => { setData(a); setEmps(b); }).finally(() => setLoading(false)); useEffect(() => { load(); }, []); function show(x) { setEdit(x || null); setForm(x ? { username: x.username, email: x.email, password: '', role: x.role, employeeId: x.employeeId?.toString() || '', enabled: x.enabled } : blank); setError(''); setOpen(true); } async function save(e) { e.preventDefault(); const payload = { ...form, employeeId: form.employeeId ? +form.employeeId : null, password: form.password || null }; try {
    edit ? await put(`/api/accounts/${edit.id}`, payload) : await post('/api/accounts', payload);
    setOpen(false);
    load();
}
catch (e) {
    setError(errMsg(e));
} } async function reset(x) { const password = prompt(`Mật khẩu mới cho ${x.username}:`, '123456'); if (!password)
    return; try {
    await patch(`/api/accounts/${x.id}/password`, { password });
    alert('Đã đặt lại mật khẩu');
}
catch (e) {
    alert(errMsg(e));
} } async function remove(x) { if (!confirm(`Xóa tài khoản ${x.username}?`))
    return; try {
    await del(`/api/accounts/${x.id}`);
    load();
}
catch (e) {
    alert(errMsg(e));
} } return <><PageHeader title="Quản lý tài khoản" actions={<Button onClick={() => show()}><Plus size={16}/>Tạo tài khoản</Button>}/><Card>{loading ? <Loading /> : data.length ? <div className="table-wrap"><table className="data-table"><thead><tr><th>Tên đăng nhập</th><th>Email</th><th>Vai trò</th><th>Nhân viên liên kết</th><th>Trạng thái</th><th>Đăng nhập gần nhất</th><th></th></tr></thead><tbody>{data.map(x => <tr key={x.id}><td><strong>{x.username}</strong></td><td>{x.email}</td><td><Badge tone={x.role === 'ADMIN' ? 'yellow' : 'blue'}>{x.role}</Badge></td><td>{x.employeeName || '—'}</td><td><Badge tone={x.enabled ? 'green' : 'red'}>{x.enabled ? 'Hoạt động' : 'Đã khóa'}</Badge></td><td>{datetime(x.lastLoginAt)}</td><td><div className="td-actions"><Button variant="ghost" onClick={() => reset(x)} title="Đặt lại mật khẩu"><KeyRound size={16}/></Button><Button variant="ghost" onClick={() => show(x)}><Pencil size={16}/></Button><Button variant="ghost" onClick={() => remove(x)}><Trash2 size={16} className="danger-text"/></Button></div></td></tr>)}</tbody></table></div> : <Empty />}</Card><Modal open={open} title={edit ? 'Sửa tài khoản' : 'Tạo tài khoản'} onClose={() => setOpen(false)}><form onSubmit={save}><div className="modal-body">{error && <div className="alert alert-error">{error}</div>}<div className="form-grid"><Field label="Tên đăng nhập" required><input value={form.username} onChange={e => setForm({ ...form, username: e.target.value })}/></Field><Field label="Email" required><input type="email" value={form.email} onChange={e => setForm({ ...form, email: e.target.value })}/></Field><Field label={edit ? 'Mật khẩu mới (để trống nếu giữ nguyên)' : 'Mật khẩu'} required={!edit}><input type="password" value={form.password} onChange={e => setForm({ ...form, password: e.target.value })}/></Field><Field label="Vai trò"><select value={form.role} onChange={e => setForm({ ...form, role: e.target.value })}><option value="EMPLOYEE">EMPLOYEE</option><option value="ADMIN">ADMIN</option></select></Field><Field label="Liên kết nhân viên"><select value={form.employeeId} onChange={e => setForm({ ...form, employeeId: e.target.value })}><option value="">-- Không liên kết --</option>{emps.map(x => <option value={x.id} key={x.id}>{x.employeeCode} - {x.fullName}</option>)}</select></Field><Field label="Trạng thái"><select value={form.enabled ? '1' : '0'} onChange={e => setForm({ ...form, enabled: e.target.value === '1' })}><option value="1">Hoạt động</option><option value="0">Khóa</option></select></Field></div></div><div className="modal-footer"><Button type="button" variant="secondary" onClick={() => setOpen(false)}>Hủy</Button><Button>Lưu</Button></div></form></Modal></>; }
