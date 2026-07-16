import { Bell, Building2, ClipboardList, CreditCard, FileSignature, FileText, Headphones, LayoutDashboard, LogIn, LogOut, Mail, MapPin, Menu, ShieldCheck, Store, X } from 'lucide-react'
import { useEffect, useState } from 'react'
import { Link, NavLink, Outlet, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/useAuth'
import { ChatbotWidget } from './ChatbotWidget'
import { roleLabel } from '../lib/format'

export function PublicLayout() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const [menuOpen, setMenuOpen] = useState(false)
  const canOpenTenantArea = user?.role === 'USER'
  const canOpenDashboard = user?.role === 'ADMIN' || user?.role === 'STAFF'
  const isTenantArea = location.pathname.startsWith('/tenant')

  useEffect(() => {
    if (!menuOpen) {
      return
    }

    function handleEscape(event: KeyboardEvent) {
      if (event.key === 'Escape') {
        setMenuOpen(false)
      }
    }

    window.addEventListener('keydown', handleEscape)
    return () => window.removeEventListener('keydown', handleEscape)
  }, [menuOpen])

  function handleLogout() {
    logout()
    setMenuOpen(false)
    navigate('/')
  }

  function closeMenu() {
    setMenuOpen(false)
  }

  return (
    <div
      className={`app-shell ${isTenantArea ? 'tenant-shell' : 'public-shell'} ${
        canOpenTenantArea ? 'extended-nav-shell' : ''
      }`}
    >
      <header className="site-header">
        <NavLink to="/" className="brand-link" aria-label="Trang chủ StallLease Manager" onClick={closeMenu}>
          <span className="brand-mark">
            <Building2 size={19} />
          </span>
          <span className="brand-copy">
            <strong>StallLease</strong>
            <small>Quản lý mặt bằng</small>
          </span>
        </NavLink>

        <button
          type="button"
          className="mobile-menu-toggle"
          aria-label={menuOpen ? 'Đóng menu' : 'Mở menu'}
          aria-controls="primary-navigation"
          aria-expanded={menuOpen}
          onClick={() => setMenuOpen((current) => !current)}
        >
          {menuOpen ? <X size={21} /> : <Menu size={21} />}
        </button>

        <nav id="primary-navigation" className={`site-nav ${menuOpen ? 'open' : ''}`} aria-label="Điều hướng chính">
          <NavLink to="/stalls" onClick={closeMenu}>
            <Store size={17} />
            Gian hàng
          </NavLink>
          {!canOpenTenantArea ? (
            <NavLink to="/lease-inquiry" onClick={closeMenu}>
              <ClipboardList size={17} />
              Đăng ký thuê
            </NavLink>
          ) : null}
          {canOpenTenantArea ? (
            <NavLink to="/tenant" onClick={closeMenu}>
              <LayoutDashboard size={17} />
              Tổng quan
            </NavLink>
          ) : null}
          {canOpenTenantArea ? (
            <NavLink to="/tenant/profile" onClick={closeMenu}>
              <FileText size={17} />
              Hồ sơ thuê
            </NavLink>
          ) : null}
          {canOpenTenantArea ? (
            <NavLink to="/tenant/applications/new" onClick={closeMenu}>
              <ClipboardList size={17} />
              Đơn thuê
            </NavLink>
          ) : null}
          {canOpenTenantArea ? (
            <NavLink to="/tenant/contracts" onClick={closeMenu}>
              <FileSignature size={17} />
              Hợp đồng
            </NavLink>
          ) : null}
          {canOpenTenantArea ? (
            <NavLink to="/tenant/payments" onClick={closeMenu}>
              <CreditCard size={17} />
              Thanh toán
            </NavLink>
          ) : null}
          {canOpenTenantArea ? (
            <NavLink to="/tenant/notifications" onClick={closeMenu}>
              <Bell size={17} />
              Thông báo
            </NavLink>
          ) : null}
          {canOpenTenantArea ? (
            <NavLink to="/tenant/support" onClick={closeMenu}>
              <Headphones size={17} />
              Hỗ trợ
            </NavLink>
          ) : null}
          {canOpenDashboard ? (
            <NavLink to="/admin" onClick={closeMenu}>
              <LayoutDashboard size={17} />
              Quản trị
            </NavLink>
          ) : null}
          {user ? (
            <>
              <span className="user-chip">
                {user.fullName}
                <small>{roleLabel(user.role)}</small>
              </span>
              <button type="button" className="nav-button" onClick={handleLogout}>
                <LogOut size={17} />
                Đăng xuất
              </button>
            </>
          ) : (
            <NavLink to="/login" onClick={closeMenu}>
              <LogIn size={17} />
              Đăng nhập
            </NavLink>
          )}
        </nav>
      </header>

      <main>
        <Outlet />
      </main>

      {!isTenantArea ? <ChatbotWidget /> : null}

      {!isTenantArea ? (
        <footer className="site-footer">
          <div className="site-footer-grid">
            <div className="footer-brand">
              <Link to="/" className="brand-link" aria-label="StallLease Manager">
                <span className="brand-mark">
                  <Building2 size={19} />
                </span>
                <span className="brand-copy">
                  <strong>StallLease</strong>
                  <small>Quản lý mặt bằng</small>
                </span>
              </Link>
              <p>Nền tảng tinh gọn cho toàn bộ hành trình thuê và vận hành gian hàng.</p>
              <span className="footer-trust"><ShieldCheck size={15} /> Dữ liệu rõ ràng, vận hành an tâm</span>
            </div>

            <div className="footer-column">
              <strong>Khám phá</strong>
              <Link to="/stalls">Danh sách gian hàng</Link>
              <Link to="/lease-inquiry">Gửi yêu cầu thuê</Link>
              <Link to="/register">Đăng ký khách thuê</Link>
              <Link to="/login">Đăng nhập hệ thống</Link>
            </div>

            <div className="footer-column">
              <strong>Liên hệ</strong>
              <span><MapPin size={15} /> Trung tâm thương mại StallLease</span>
              <span><Mail size={15} /> Bộ phận quản lý mặt bằng</span>
            </div>
          </div>
          <div className="site-footer-bottom">
            <span>© 2026 StallLease Manager</span>
            <span>Designed for better spaces.</span>
          </div>
        </footer>
      ) : null}
    </div>
  )
}
