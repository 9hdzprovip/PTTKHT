import { useState } from 'react';
import { Building2 } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { Field, Button } from '../components/ui';
import { errMsg } from '../utils/format';
export default function LoginPage() { const { login } = useAuth(); const [id, setId] = useState('admin'); const [pw, setPw] = useState('123456'); const [error, setError] = useState(''); const [loading, setLoading] = useState(false); async function submit(e) { e.preventDefault(); setLoading(true); setError(''); try {
    await login(id, pw);
}
catch (e) {
    setError(errMsg(e));
}
finally {
    setLoading(false);
} } return <div className="login-page"><div className="card login-card"><div className="login-logo"><Building2 size={30}/></div><h1>Employee Hub</h1><p>Hệ thống quản lý nhân viên</p>{error && <div className="alert alert-error">{error}</div>}<form onSubmit={submit}><Field label="Tên đăng nhập hoặc email" required><input value={id} onChange={e => setId(e.target.value)} autoFocus/></Field><Field label="Mật khẩu" required><input type="password" value={pw} onChange={e => setPw(e.target.value)}/></Field><Button disabled={loading}>{loading ? 'Đang đăng nhập...' : 'Đăng nhập'}</Button></form><div className="demo-box"><strong>Tài khoản mẫu</strong><br />ADMIN: <span className="code">admin / 123456</span><br />EMPLOYEE: <span className="code">employee1 / 123456</span></div></div></div>; }
