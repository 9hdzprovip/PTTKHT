import { useEffect, useState } from 'react';
import { Plus, Trash2 } from 'lucide-react';
import { del, get, post } from '../api/client';
import { Badge, Button, Card, Empty, Field, Loading, Modal, PageHeader } from '../components/ui';
import { date, errMsg } from '../utils/format';
const blank = { startDate: '', endDate: '', leaveType: 'ANNUAL', reason: '' };
const tone = (s) => s === 'APPROVED' ? 'green' : s === 'REJECTED' ? 'red' : 'yellow';
export default function MyLeavesPage() { const [data, setData] = useState([]); const [loading, setLoading] = useState(true); const [open, setOpen] = useState(false); const [form, setForm] = useState(blank); const [error, setError] = useState(''); const load = () => get('/api/leaves/mine').then(setData).finally(() => setLoading(false)); useEffect(() => { load(); }, []); async function save(e) { e.preventDefault(); try {
    await post('/api/leaves/mine', form);
    setOpen(false);
    setForm(blank);
    load();
}
catch (e) {
    setError(errMsg(e));
} } async function remove(x) { if (!confirm('Xóa đơn nghỉ đang chờ duyệt?'))
    return; try {
    await del(`/api/leaves/mine/${x.id}`);
    load();
}
catch (e) {
    alert(errMsg(e));
} } return <><PageHeader title="Đơn nghỉ của tôi" actions={<Button onClick={() => { setError(''); setOpen(true); }}><Plus size={16}/>Tạo đơn nghỉ</Button>}/><Card>{loading ? <Loading /> : data.length ? <div className="table-wrap"><table className="data-table"><thead><tr><th>Thời gian</th><th>Loại nghỉ</th><th>Lý do</th><th>Trạng thái</th><th>Người duyệt</th><th></th></tr></thead><tbody>{data.map(x => <tr key={x.id}><td>{date(x.startDate)} → {date(x.endDate)}</td><td>{x.leaveType}</td><td>{x.reason}</td><td><Badge tone={tone(x.status)}>{x.status}</Badge></td><td>{x.approvedBy || '—'}</td><td>{x.status === 'PENDING' && <Button variant="ghost" onClick={() => remove(x)}><Trash2 size={16} className="danger-text"/></Button>}</td></tr>)}</tbody></table></div> : <Empty />}</Card><Modal open={open} title="Tạo đơn nghỉ phép" onClose={() => setOpen(false)}><form onSubmit={save}><div className="modal-body">{error && <div className="alert alert-error">{error}</div>}<div className="form-grid"><Field label="Từ ngày" required><input type="date" value={form.startDate} onChange={e => setForm({ ...form, startDate: e.target.value })}/></Field><Field label="Đến ngày" required><input type="date" value={form.endDate} onChange={e => setForm({ ...form, endDate: e.target.value })}/></Field><Field label="Loại nghỉ"><select value={form.leaveType} onChange={e => setForm({ ...form, leaveType: e.target.value })}><option value="ANNUAL">Nghỉ phép năm</option><option value="SICK">Nghỉ ốm</option><option value="UNPAID">Nghỉ không lương</option><option value="OTHER">Khác</option></select></Field><Field label="Lý do" required><textarea value={form.reason} onChange={e => setForm({ ...form, reason: e.target.value })}/></Field></div></div><div className="modal-footer"><Button type="button" variant="secondary" onClick={() => setOpen(false)}>Hủy</Button><Button>Gửi đơn</Button></div></form></Modal></>; }
