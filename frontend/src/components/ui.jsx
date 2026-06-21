import { useEffect } from 'react';
export function PageHeader({ title, subtitle, actions }) { return <div className="page-header"><div><h1>{title}</h1>{subtitle && <p>{subtitle}</p>}</div><div className="actions">{actions}</div></div>; }
export function Card({ children, className = '' }) { return <div className={`card ${className}`}>{children}</div>; }
export function Button({ children, variant = 'primary', ...p }) { return <button {...p} className={`btn btn-${variant} ${p.className || ''}`}>{children}</button>; }
export function Badge({ children, tone = 'gray' }) { return <span className={`badge badge-${tone}`}>{children}</span>; }
export function Modal({ open, title, onClose, children, wide = false }) { useEffect(() => { const f = (e) => e.key === 'Escape' && onClose(); addEventListener('keydown', f); return () => removeEventListener('keydown', f); }, [onClose]); if (!open)
    return null; return <div className="modal-backdrop" onMouseDown={e => e.target === e.currentTarget && onClose()}><div className={`modal ${wide ? 'modal-wide' : ''}`}><div className="modal-head"><h2>{title}</h2><button onClick={onClose}>×</button></div>{children}</div></div>; }
export function Field({ label, children, required = false }) { return <label className="field"><span>{label}{required && ' *'}</span>{children}</label>; }
export function Empty({ text = 'Chưa có dữ liệu' }) { return <div className="empty">{text}</div>; }
export function Loading() { return <div className="loading">Đang tải...</div>; }
export function MonthYear({ month, year, onMonth, onYear }) { return <div className="month-year"><select value={month} onChange={e => onMonth(+e.target.value)}>{Array.from({ length: 12 }, (_, i) => <option key={i + 1} value={i + 1}>Tháng {i + 1}</option>)}</select><select value={year} onChange={e => onYear(+e.target.value)}>{[year - 2, year - 1, year, year + 1].map(y => <option key={y}>{y}</option>)}</select></div>; }
