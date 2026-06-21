import { useEffect, useState } from 'react';
import { Check, X } from 'lucide-react';
import { get, patch } from '../api/client';
import { Badge, Button, Card, Empty, Loading, PageHeader } from '../components/ui';
import { date, errMsg } from '../utils/format';
const tone = (s) => s === 'APPROVED' ? 'green' : s === 'REJECTED' ? 'red' : 'yellow';
const text = (s) => s === 'APPROVED' ? 'Đã duyệt' : s === 'REJECTED' ? 'Từ chối' : 'Chờ duyệt';
export default function LeaveRequestsPage() { const [data, setData] = useState([]); const [loading, setLoading] = useState(true); const load = () => get('/api/leaves').then(setData).finally(() => setLoading(false)); useEffect(() => { load(); }, []); async function decide(x, status) { if (!confirm(`${status === 'APPROVED' ? 'Duyệt' : 'Từ chối'} đơn nghỉ của ${x.employeeName}?`))
    return; try {
    await patch(`/api/leaves/${x.id}/decision`, { status });
    load();
}
catch (e) {
    alert(errMsg(e));
} } return <><PageHeader title="Duyệt đơn nghỉ phép" subtitle={`${data.filter(x => x.status === 'PENDING').length} đơn đang chờ`}/><Card>{loading ? <Loading /> : data.length ? <div className="table-wrap"><table className="data-table"><thead><tr><th>Nhân viên</th><th>Thời gian</th><th>Loại nghỉ</th><th>Lý do</th><th>Trạng thái</th><th>Người duyệt</th><th></th></tr></thead><tbody>{data.map(x => <tr key={x.id}><td><strong>{x.employeeCode}</strong><div>{x.employeeName}</div></td><td>{date(x.startDate)} → {date(x.endDate)}</td><td>{x.leaveType}</td><td>{x.reason}</td><td><Badge tone={tone(x.status)}>{text(x.status)}</Badge></td><td>{x.approvedBy || '—'}</td><td>{x.status === 'PENDING' && <div className="td-actions"><Button variant="success" onClick={() => decide(x, 'APPROVED')}><Check size={15}/>Duyệt</Button><Button variant="danger" onClick={() => decide(x, 'REJECTED')}><X size={15}/>Từ chối</Button></div>}</td></tr>)}</tbody></table></div> : <Empty />}</Card></>; }
