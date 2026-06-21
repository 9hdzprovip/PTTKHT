import { useState } from 'react';
import { Download, Upload } from 'lucide-react';
import { download, upload } from '../api/client';
import { Button, Card, MonthYear, PageHeader } from '../components/ui';
import { currentMonth, errMsg } from '../utils/format';
export default function AttendanceImportPage() { const n = currentMonth(); const [month, setMonth] = useState(n.month); const [year, setYear] = useState(n.year); const [file, setFile] = useState(null); const [result, setResult] = useState(null); const [error, setError] = useState(''); const [busy, setBusy] = useState(false); async function template() { try {
    await download(`/api/attendance/template?month=${month}&year=${year}`, `attendance-template-${month}-${year}.xlsx`);
}
catch (e) {
    setError(errMsg(e));
} } async function submit() { if (!file) {
    setError('Vui lòng chọn file Excel');
    return;
} setBusy(true); setError(''); try {
    setResult(await upload('/api/attendance/import', file, `?month=${month}&year=${year}`));
}
catch (e) {
    setError(errMsg(e));
}
finally {
    setBusy(false);
} } return <><PageHeader title="Import chấm công" subtitle="Nhập bảng chấm công theo tháng từ Excel" actions={<MonthYear month={month} year={year} onMonth={setMonth} onYear={setYear}/>}/><div className="grid-2"><Card className="card-pad"><h3>1. Tải file mẫu</h3><p className="note">File gồm các cột: Mã nhân viên, Họ tên, Ngày công chuẩn, Ngày công thực tế và Giờ tăng ca. Số ngày nghỉ được tự động lấy từ đơn đã duyệt.</p><Button variant="secondary" onClick={template}><Download size={17}/>Tải file mẫu Excel</Button></Card><Card className="card-pad"><h3>2. Chọn file và import</h3><div className="upload-box"><Upload size={36}/><p>{file ? file.name : 'Chọn file .xlsx đã điền dữ liệu'}</p><input type="file" accept=".xlsx,.xls" onChange={e => setFile(e.target.files?.[0] || null)}/></div><div style={{ marginTop: 14 }}><Button onClick={submit} disabled={busy}>{busy ? 'Đang import...' : 'Import chấm công'}</Button></div></Card></div>{error && <div className="alert alert-error mt-16">{error}</div>}{result && <Card className="card-pad mt-16"><h3>Kết quả import</h3><div className="alert alert-success">Thành công {result.successRows}/{result.totalRows} dòng. Lỗi: {result.errorRows}</div>{result.errors.length > 0 && <ul className="danger-text">{result.errors.map((x, i) => <li key={i}>{x}</li>)}</ul>}</Card>}</>; }
