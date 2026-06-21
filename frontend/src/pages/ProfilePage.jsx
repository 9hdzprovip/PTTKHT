import { useEffect, useState } from 'react';
import { Camera, Mail, Phone, Building2, Briefcase, CalendarDays, Wallet, ShieldCheck } from 'lucide-react';
import { get, upload, assetUrl } from '../api/client';
import { Badge, Card, Loading, PageHeader } from '../components/ui';
import { date, errMsg, vnd } from '../utils/format';
import { useAuth } from '../context/AuthContext';
export default function ProfilePage() { const { user, setUser } = useAuth(); const [data, setData] = useState(null); const [error, setError] = useState(''); const [busy, setBusy] = useState(false); const load = () => get('/api/profile').then(setData).catch(e => setError(errMsg(e))); useEffect(load, []); async function avatar(file) { if (!file)
    return; setBusy(true); try {
    const e = await upload('/api/profile/avatar', file);
    setData(d => d ? { ...d, employee: e } : d);
    setUser({ ...user, avatarUrl: e.avatarUrl });
}
catch (e) {
    setError(errMsg(e));
}
finally {
    setBusy(false);
} } if (!data)
    return <Loading />; const e = data.employee; const name = e?.fullName || data.user.username; return <><PageHeader title="Thông tin cá nhân"/><Card className="profile-hero">{e?.avatarUrl ? <img className="profile-avatar" src={assetUrl(e.avatarUrl)}/> : <div className="profile-avatar">{name.slice(0, 1)}</div>}<div><h2>{name}</h2><Badge tone={data.user.role === 'ADMIN' ? 'yellow' : 'blue'}>{data.user.role === 'ADMIN' ? 'Quản trị viên' : 'Nhân viên'}</Badge><p className="text-muted">{data.user.email}</p>{e && <label className="btn btn-secondary"><Camera size={16}/>{busy ? 'Đang tải...' : 'Đổi ảnh'}<input hidden type="file" accept="image/png,image/jpeg,image/webp" onChange={x => avatar(x.target.files?.[0])}/></label>}</div></Card>{error && <div className="alert alert-error mt-16">{error}</div>}{e ? <div className="grid-2 mt-16"><Card className="card-pad"><h3>Thông tin hồ sơ</h3><div className="info-grid"><Info icon={<Mail />} label="Email" value={e.email}/><Info icon={<Phone />} label="Điện thoại" value={e.phone || '—'}/><Info icon={<Building2 />} label="Phòng ban" value={e.departmentName || '—'}/><Info icon={<Briefcase />} label="Chức vụ" value={e.positionName || '—'}/><Info icon={<CalendarDays />} label="Ngày sinh" value={date(e.birthDate)}/><Info icon={<CalendarDays />} label="Ngày vào làm" value={date(e.hireDate)}/></div></Card><Card className="card-pad"><h3>Thông tin lương</h3><div className="info-grid"><Info icon={<Wallet />} label="Lương cơ bản" value={vnd(e.baseSalary)}/><Info icon={<Wallet />} label="Phụ cấp" value={vnd(e.allowance)}/><Info icon={<Briefcase />} label="Hệ số lương" value={String(e.salaryCoefficient ?? 1)}/><Info icon={<ShieldCheck />} label="Trạng thái" value={e.status === 'ACTIVE' ? 'Đang làm việc' : 'Ngừng làm'}/></div></Card></div> : <Card className="card-pad mt-16"><h3><ShieldCheck size={18}/> Tài khoản quản trị</h3><p>Tài khoản này có toàn quyền quản lý hệ thống và chưa liên kết với hồ sơ nhân viên.</p></Card>}</>; }
function Info({ icon, label, value }) { return <div className="info-item"><small>{label}</small><div style={{ display: 'flex', gap: 8, alignItems: 'center' }}>{icon}<strong>{value}</strong></div></div>; }
