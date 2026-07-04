import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { useAuth } from './context/AuthContext';
import { Layout } from './components/Layout';
import LoginPage from './pages/LoginPage';
import DashboardPage from './pages/DashboardPage';
import ProfilePage from './pages/ProfilePage';
import DepartmentsPage from './pages/DepartmentsPage';
import PositionsPage from './pages/PositionsPage';
import EmployeesPage from './pages/EmployeesPage';
import AccountsPage from './pages/AccountsPage';
import LeaveRequestsPage from './pages/LeaveRequestsPage';
import AttendanceImportPage from './pages/AttendanceImportPage';
import AttendanceMonthlyPage from './pages/AttendanceMonthlyPage';
import BonusPenaltiesPage from './pages/BonusPenaltiesPage';
import SalaryPage from './pages/SalaryPage';
import MyLeavesPage from './pages/MyLeavesPage';
import MySalaryPage from './pages/MySalaryPage';

function Protected() {
  const { user } = useAuth();
  return user ? <Layout /> : <Navigate to="/login" replace />;
}

function Admin({ children }) {
  const { user } = useAuth();
  return user?.role === 'ADMIN' ? children : <Navigate to="/profile" replace />;
}

export default function App() {
  const { user } = useAuth();

  return (
    <BrowserRouter>
      <Routes>
        <Route
          path="/login"
          element={user ? <Navigate to={user.role === 'ADMIN' ? '/dashboard' : '/profile'} replace /> : <LoginPage />}
        />
        <Route element={<Protected />}>
          <Route index element={<Navigate to={user?.role === 'ADMIN' ? '/dashboard' : '/profile'} replace />} />
          <Route path="profile" element={<ProfilePage />} />
          <Route path="dashboard" element={<Admin><DashboardPage /></Admin>} />
          <Route path="departments" element={<Admin><DepartmentsPage /></Admin>} />
          <Route path="positions" element={<Admin><PositionsPage /></Admin>} />
          <Route path="employees" element={<Admin><EmployeesPage /></Admin>} />
          <Route path="accounts" element={<Admin><AccountsPage /></Admin>} />
          <Route path="leave-requests" element={<Admin><LeaveRequestsPage /></Admin>} />
          <Route path="attendance-import" element={<Admin><AttendanceImportPage /></Admin>} />
          <Route path="attendance-monthly" element={<Admin><AttendanceMonthlyPage /></Admin>} />
          <Route path="bonus-penalties" element={<Admin><BonusPenaltiesPage /></Admin>} />
          <Route path="salary" element={<Admin><SalaryPage /></Admin>} />
          <Route path="my-leaves" element={<MyLeavesPage />} />
          <Route path="my-salary" element={<MySalaryPage />} />
        </Route>
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </BrowserRouter>
  );
}
