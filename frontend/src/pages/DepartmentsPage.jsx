import { useEffect, useState } from 'react';
import { Plus, Pencil, Trash2 } from 'lucide-react';
import { del, get, post, put } from '../api/client';
import { Button, Card, Empty, Field, Loading, Modal, PageHeader } from '../components/ui';
import { errMsg } from '../utils/format';
const blank = { departmentName: '', description: '' };
export default function DepartmentsPage() { const [data, setData] = useState([]); const [loading, setLoading] = useState(true); const [edit, setEdit] = useState(null); const [open, setOpen] = useState(false); const [form, setForm] = useState(blank); const [error, setError] = useState(''); const load = () => get('/api/departments').then(setData).finally(() => setLoading(false)); useEffect(() => { load(); }, []); function show(x) { setEdit(x || null); setForm(x ? { departmentName: x.departmentName, description: x.description } : blank); setOpen(true); setError(''); } async function save(e) { e.preventDefault(); try {
    edit ? await put(`/api/departments/${edit.id}`, form) : await post('/api/departments', form);
    setOpen(false);
    load();
}
catch (e) {
    setError(errMsg(e));
} } async function remove(x) { if (!confirm(`Xóa phòng ban "${x.departmentName}"?`))
    return; try {
    await del(`/api/departments/${x.id}`);
    load();
}
catch (e) {
    alert(errMsg(e));
} } return <><PageHeader title="Quản lý phòng ban" actions={<Button onClick={() => show()}><Plus size={16}/>Thêm phòng ban</Button>}/><Card>{loading ? <Loading /> : data.length ? <div className="table-wrap"><table className="data-table"><thead><tr><th>Tên phòng ban</th><th>Mô tả</th><th className="text-right">Thao tác</th></tr></thead><tbody>{data.map(x => <tr key={x.id}><td><strong>{x.departmentName}</strong></td><td>{x.description}</td><td><div className="td-actions"><Button variant="ghost" onClick={() => show(x)}><Pencil size={16}/></Button><Button variant="ghost" onClick={() => remove(x)}><Trash2 size={16} className="danger-text"/></Button></div></td></tr>)}</tbody></table></div> : <Empty />}</Card><Modal open={open} title={edit ? 'Sửa phòng ban' : 'Thêm phòng ban'} onClose={() => setOpen(false)}><form onSubmit={save}><div className="modal-body">{error && <div className="alert alert-error">{error}</div>}<div className="form-grid"><Field label="Tên phòng ban" required><input value={form.departmentName} onChange={e => setForm({ ...form, departmentName: e.target.value })}/></Field><Field label="Mô tả" required><textarea value={form.description} onChange={e => setForm({ ...form, description: e.target.value })}/></Field></div></div><div className="modal-footer"><Button type="button" variant="secondary" onClick={() => setOpen(false)}>Hủy</Button><Button>Lưu</Button></div></form></Modal></>; }
