import { ArrowLeft, Building2, LogOut } from 'lucide-react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/useAuth'
import { roleLabel } from '../lib/format'

export function AdminSubpageHeader({ eyebrow, title }: { eyebrow: string; title: string }) {
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  function handleLogout() {
    logout()
    navigate('/login', { replace: true })
  }

  return (
    <header className="management-topbar">
      <Link to="/admin" className="management-back-link">
        <ArrowLeft size={18} />
        <span className="brand-mark"><Building2 size={18} /></span>
        Quay lại dashboard
      </Link>
      <div className="management-title">
        <p className="eyebrow">{eyebrow}</p>
        <h1>{title}</h1>
      </div>
      <div className="management-user">
        <div><strong>{user?.fullName}</strong><span>{user ? roleLabel(user.role) : ''}</span></div>
        <button className="icon-button" type="button" aria-label="Đăng xuất" onClick={handleLogout}><LogOut size={18} /></button>
      </div>
    </header>
  )
}
