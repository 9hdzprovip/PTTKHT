import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import {
  LayoutDashboard,
  User,
  Users,
  Building2,
  Briefcase,
  KeyRound,
  CalendarCheck,
  Upload,
  ClipboardList,
  Award,
  Wallet,
  LogOut,
  Menu,
  X
} from 'lucide-react';
import { useState } from 'react';

const admin = [
  ['/dashboard', 'Dashboard', LayoutDashboard],
  ['/profile', 'Thông tin cá nhân', User],
  ['/employees', 'Nhân viên', Users],
  ['/departments', 'Phòng ban', Building2],
  ['/positions', 'Chức vụ', Briefcase],
  ['/accounts', 'Tài khoản', KeyRound],
  ['/leave-requests', 'Duyệt đơn nghỉ', CalendarCheck],
  ['/attendance-import', 'Import chấm công', Upload],
  ['/attendance-monthly', 'Bảng chấm công', ClipboardList],
  ['/bonus-penalties', 'Thưởng / Phạt', Award],
  ['/salary', 'Tính lương', Wallet]
];

const emp = [
  ['/profile', 'Thông tin cá nhân', User],
  ['/my-leaves', 'Đơn nghỉ của tôi', CalendarCheck],
  ['/my-salary', 'Lương của tôi', Wallet]
];

export function Layout() {
  const { user, logout } = useAuth();
  const nav = useNavigate();
  const [open, setOpen] = useState(false);

  const items = user?.role === 'ADMIN' ? admin : emp;

  const out = () => {
    logout();
    nav('/login');
  };

  return (
    <div className="app-shell">
      <aside className={`sidebar ${open ? 'sidebar-open' : ''}`}>
        <div className="brand">
          <div className="brand-icon">
            <Building2 size={21} />
          </div>
          <div>
            <strong>Employee Hub</strong>
            <small>Quản lý nhân viên</small>
          </div>
          <button className="mobile-close" onClick={() => setOpen(false)}>
            <X />
          </button>
        </div>
        <nav>
          {items.map(([to, label, Icon]) => (
            <NavLink
              key={to}
              to={to}
              onClick={() => setOpen(false)}
              className={({ isActive }) => (isActive ? 'active' : '')}
            >
              <Icon size={18} />
              <span>{label}</span>
            </NavLink>
          ))}
        </nav>
        <div className="sidebar-foot">© 2026 Employee Hub</div>
      </aside>

      {open && <div className="sidebar-overlay" onClick={() => setOpen(false)} />}

      <div className="main-area">
        <header className="topbar">
          <button className="mobile-menu" onClick={() => setOpen(true)}>
            <Menu />
          </button>
          <div />
          <div className="userbox">
            <div className="usertext">
              <strong>{user?.employeeName || user?.username}</strong>
              <small>{user?.role === 'ADMIN' ? 'Quản trị viên' : 'Nhân viên'}</small>
            </div>
            <div className="avatar avatar-fallback">
              {(user?.employeeName || user?.username || 'U').slice(0, 1).toUpperCase()}
            </div>
            <button className="logout" onClick={out}>
              <LogOut size={17} />
              <span>Đăng xuất</span>
            </button>
          </div>
        </header>
        <main className="content">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
