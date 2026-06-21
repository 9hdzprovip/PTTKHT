import { useEffect, useState } from 'react';
import { Calculator } from 'lucide-react';
import { get, post } from '../api/client';
import { Button, Card, Empty, Loading, MonthYear, PageHeader } from '../components/ui';
import { currentMonth, errMsg, vnd } from '../utils/format';
export default function SalaryPage() { const n = currentMonth(); const [month, setMonth] = useState(n.month); const [year, setYear] = useState(n.year); const [data, setData] = useState([]); const [loading, setLoading] = useState(true); const [busy, setBusy] = useState(false); const [error, setError] = useState(''); const load = () => { setLoading(true); return get(`/api/salaries?month=${month}&year=${year}`).then(setData).catch(e => setError(errMsg(e))).finally(() => setLoading(false)); }; useEffect(() => { load(); }, [month, year]); async function calculate() { if (data.length && !confirm(`Tính lại lương tháng ${month}/${year}? Dữ liệu cũ sẽ được cập nhật.`))
    return; setBusy(true); setError(''); try {
    setData(await post(`/api/salaries/calculate?month=${month}&year=${year}`));
}
catch (e) {
    setError(errMsg(e));
}
finally {
    setBusy(false);
} } const total = data.reduce((s, x) => s + x.finalSalary, 0); return <><PageHeader title="Tính lương" subtitle={`Tổng thực lĩnh: ${vnd(total)}`} actions={<><MonthYear month={month} year={year} onMonth={setMonth} onYear={setYear}/><Button onClick={calculate} disabled={busy}><Calculator size={17}/>{busy ? 'Đang tính...' : 'Tính lương'}</Button></>}/>{error && <div className="alert alert-error">{error}</div>}<Card>{loading ? <Loading /> : data.length ? <div className="table-wrap"><table className="data-table"><thead><tr><th>Nhân viên</th><th>Lương cơ bản</th><th>Lương theo công</th><th>Phụ cấp</th><th>Tăng ca</th><th>Thưởng</th><th>Phạt</th><th>Thực lĩnh</th></tr></thead><tbody>{data.map(x => <tr key={x.id}><td><strong>{x.employeeCode}</strong><div>{x.employeeName}</div></td><td>{vnd(x.baseSalary)}</td><td>{vnd(x.workingSalary)}</td><td>{vnd(x.allowance)}</td><td>{vnd(x.overtimeSalary)}</td><td className="success-text">+{vnd(x.bonusTotal)}</td><td className="danger-text">-{vnd(x.penaltyTotal)}</td><td className="salary-total">{vnd(x.finalSalary)}</td></tr>)}</tbody><tfoot><tr><td colSpan={7} className="text-right"><strong>Tổng cộng</strong></td><td className="salary-total">{vnd(total)}</td></tr></tfoot></table></div> : <Empty text="Chưa có bảng lương. Hãy import chấm công rồi bấm Tính lương."/>}</Card><Card className="card-pad mt-16"><h3>Công thức</h3><p className="note code">Lương ngày = Lương cơ bản / Ngày công chuẩn<br />Lương theo công = Lương ngày × (Ngày làm + Ngày nghỉ phép được duyệt)<br />Lương tăng ca = Giờ tăng ca × Lương giờ × 1.5<br />Thực lĩnh = Lương theo công + Phụ cấp + Tăng ca + Thưởng − Phạt</p></Card></>; }
