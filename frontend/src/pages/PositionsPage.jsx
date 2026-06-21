import { useEffect, useState } from 'react';
import { Plus, Pencil, Trash2 } from 'lucide-react';
import { del, get, post, put } from '../api/client';
import { Button, Card, Empty, Field, Loading, Modal, PageHeader } from '../components/ui';
import { errMsg, vnd } from '../utils/format';
const blank = { positionName: '', allowance: 0, salaryCoefficient: 1 };
export default function PositionsPage() { const [data, setData] = useState([]); const [loading, setLoading] = useState(true); const [edit, setEdit] = useState(null); const [open, setOpen] = useState(false); const [form, setForm] = useState(blank); const [error, setError] = useState(''); const load = () => get('/api/positions').then(setData).finally(() => setLoading(false)); useEffect(() => { load(); }, []); function show(x) { setEdit(x || null); setForm(x ? { positionName: x.positionName, allowance: x.allowance, salaryCoefficient: x.salaryCoefficient } : blank); setOpen(true); setError(''); } async function save(e) { e.preventDefault(); try {
    edit ? await put(`/api/positions/${edit.id}`, form) : await post('/api/positions', form);
    setOpen(false);
    load();
}
catch (e) {
    setError(errMsg(e));
} } async function remove(x) { if (!confirm(`Xóa chức vụ "${x.positionName}"?`))
    return; try {
    await del(`/api/positions/${x.id}`);
    load();
}
catch (e) {
    alert(errMsg(e));
} } return <><PageHeader title="Quản lý chức vụ" actions={<Button onClick={() => show()}><Plus size={16}/>Thêm chức vụ</Button>}/><Card>{loading ? <Loading /> : data.length ? <div className="table-wrap"><table className="data-table"><thead><tr><th>Tên chức vụ</th><th>Phụ cấp</th><th>Hệ số lương</th><th className="text-right">Thao tác</th></tr></thead><tbody>{data.map(x => <tr key={x.id}><td><strong>{x.positionName}</strong></td><td>{vnd(x.allowance)}</td><td>{x.salaryCoefficient}</td><td><div className="td-actions"><Button variant="ghost" onClick={() => show(x)}><Pencil size={16}/></Button><Button variant="ghost" onClick={() => remove(x)}><Trash2 size={16} className="danger-text"/></Button></div></td></tr>)}</tbody></table></div> : <Empty />}</Card><Modal open={open} title={edit ? 'Sửa chức vụ' : 'Thêm chức vụ'} onClose={() => setOpen(false)}><form onSubmit={save}><div className="modal-body">{error && <div className="alert alert-error">{error}</div>}<div className="form-grid"><Field label="Tên chức vụ" required><input value={form.positionName} onChange={e => setForm({ ...form, positionName: e.target.value })}/></Field><Field label="Phụ cấp" required><input type="number" min="0" value={form.allowance} onChange={e => setForm({ ...form, allowance: +e.target.value })}/></Field><Field label="Hệ số lương" required><input type="number" min="0.1" step="0.1" value={form.salaryCoefficient} onChange={e => setForm({ ...form, salaryCoefficient: +e.target.value })}/></Field></div></div><div className="modal-footer"><Button type="button" variant="secondary" onClick={() => setOpen(false)}>Hủy</Button><Button>Lưu</Button></div></form></Modal></>; }
