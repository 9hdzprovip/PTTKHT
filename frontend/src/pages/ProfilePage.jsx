import { useEffect, useState } from 'react';
import { Mail, Phone, Building2, Briefcase, CalendarDays, Wallet, ShieldCheck } from 'lucide-react';
import { get } from '../api/client';
import { Badge, Card, Loading, PageHeader } from '../components/ui';
import { date, errMsg, vnd } from '../utils/format';
import { useAuth } from '../context/AuthContext';

export default function ProfilePage() {
  const [data, setData] = useState(null);
  const [error, setError] = useState('');

  const load = () => {
    get('/api/profile')
      .then(setData)
      .catch((e) => setError(errMsg(e)));
  };

  useEffect(load, []);

  if (!data) {
    return <Loading />;
  }

  const e = data.employee;
  const name = e?.fullName || data.user.username;

  return (
    <>
      <PageHeader title="Thông tin cá nhân" />
      
      <Card className="profile-hero">
        <div className="profile-avatar">
          {(name || 'U').slice(0, 1).toUpperCase()}
        </div>
        <div>
          <h2>{name}</h2>
          <Badge tone={data.user.role === 'ADMIN' ? 'yellow' : 'blue'}>
            {data.user.role === 'ADMIN' ? 'Quản trị viên' : 'Nhân viên'}
          </Badge>
          <p className="text-muted">{data.user.email}</p>
        </div>
      </Card>

      {error && <div className="alert alert-error mt-16">{error}</div>}

      {e ? (
        <div className="grid-2 mt-16">
          <Card className="card-pad">
            <h3>Thông tin hồ sơ</h3>
            <div className="info-grid">
              <Info icon={<Mail />} label="Email" value={e.email} />
              <Info icon={<Phone />} label="Điện thoại" value={e.phone || '—'} />
              <Info icon={<Building2 />} label="Phòng ban" value={e.departmentName || '—'} />
              <Info icon={<Briefcase />} label="Chức vụ" value={e.positionName || '—'} />
              <Info icon={<CalendarDays />} label="Ngày sinh" value={date(e.birthDate)} />
              <Info icon={<CalendarDays />} label="Ngày vào làm" value={date(e.hireDate)} />
            </div>
          </Card>

          <Card className="card-pad">
            <h3>Thông tin lương</h3>
            <div className="info-grid">
              <Info icon={<Wallet />} label="Lương cơ bản" value={vnd(e.baseSalary)} />
              <Info icon={<Wallet />} label="Phụ cấp" value={vnd(e.allowance)} />
              <Info icon={<Briefcase />} label="Hệ số lương" value={String(e.salaryCoefficient ?? 1)} />
              <Info icon={<ShieldCheck />} label="Trạng thái" value={e.status === 'ACTIVE' ? 'Đang làm việc' : 'Ngừng làm'} />
            </div>
          </Card>
        </div>
      ) : (
        <Card className="card-pad mt-16">
          <h3>
            <ShieldCheck size={18} /> Tài khoản quản trị
          </h3>
          <p>Tài khoản này có toàn quyền quản lý hệ thống và chưa liên kết với hồ sơ nhân viên.</p>
        </Card>
      )}
    </>
  );
}

function Info({ icon, label, value }) {
  return (
    <div className="info-item">
      <small>{label}</small>
      <div style={{ display: 'flex', gap: 8, alignItems: 'center' }}>
        {icon}
        <strong>{value}</strong>
      </div>
    </div>
  );
}
