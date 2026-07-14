import { Navigate, useLocation } from 'react-router-dom'
import type { ReactNode } from 'react'
import { ShieldAlert } from 'lucide-react'
import { roleLabel } from '../lib/format'
import type { UserRole } from '../types'
import { useAuth } from './useAuth'

export function ProtectedRoute({ children, roles }: { children: ReactNode; roles?: UserRole[] }) {
  const { booting, token, user } = useAuth()
  const location = useLocation()

  if (booting) {
    return <div className="auth-loading">Đang kiểm tra phiên đăng nhập...</div>
  }

  if (!token || !user) {
    return <Navigate to={`/login?redirect=${encodeURIComponent(location.pathname)}`} replace />
  }

  if (roles && !roles.includes(user.role)) {
    return (
      <main className="access-denied">
        <span className="empty-icon">
          <ShieldAlert size={24} />
        </span>
        <h1>Bạn chưa có quyền truy cập khu vực này</h1>
        <p>
          Tài khoản hiện tại là {roleLabel(user.role)}. Dashboard quản trị chỉ dành cho Admin hoặc Staff.
        </p>
      </main>
    )
  }

  return children
}
