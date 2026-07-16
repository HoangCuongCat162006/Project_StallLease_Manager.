import { ArrowRight, KeyRound, Mail, Phone, ShieldCheck, User, UserPlus } from 'lucide-react'
import { useMemo, useState } from 'react'
import type { FormEvent } from 'react'
import { Link, useNavigate, useSearchParams } from 'react-router-dom'
import { useAuth } from '../auth/useAuth'
import { apiErrorMessage } from '../lib/api'
import { roleLabel } from '../lib/format'
import type { UserRole } from '../types'

const demoAccounts: Array<{ label: string; email: string; role: UserRole }> = [
  { label: 'Admin', email: 'admin@gmail.com', role: 'ADMIN' },
  { label: 'Staff', email: 'staff@gmail.com', role: 'STAFF' },
  { label: 'User', email: 'user@gmail.com', role: 'USER' },
]

export function AuthPage({ mode }: { mode: 'login' | 'register' }) {
  const isLogin = mode === 'login'
  const { login, register } = useAuth()
  const navigate = useNavigate()
  const [searchParams] = useSearchParams()
  const [fullName, setFullName] = useState('')
  const [email, setEmail] = useState(() => (mode === 'login' ? 'admin@gmail.com' : ''))
  const [phone, setPhone] = useState('')
  const [password, setPassword] = useState(() => (mode === 'login' ? '123456' : ''))
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  const redirectPath = searchParams.get('redirect')

  const heading = useMemo(() => {
    return isLogin ? 'Đăng nhập hệ thống' : 'Tạo tài khoản khách thuê'
  }, [isLogin])

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setError('')
    setSubmitting(true)

    try {
      if (isLogin) {
        const response = await login({ email, password })
        const fallbackPath = response.user.role === 'ADMIN' || response.user.role === 'STAFF' ? '/admin' : '/tenant'
        navigate(redirectPath || fallbackPath, { replace: true })
        return
      }

      const challenge = await register({ fullName, email, phone, password })
      navigate(`/verify-email?email=${encodeURIComponent(challenge.email)}`, {
        replace: true,
        state: { challenge },
      })
    } catch (submitError) {
      setError(apiErrorMessage(submitError, 'Không thể xử lý yêu cầu. Vui lòng kiểm tra lại thông tin.'))
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <section className="auth-page">
      <section className="auth-panel">
        <div className="auth-copy">
          <p className="eyebrow">StallLease Manager</p>
          <h1>{heading}</h1>
          <p>
            Một tài khoản cho toàn bộ hành trình thuê gian hàng, từ hồ sơ ban đầu đến hợp đồng và thanh toán định kỳ.
          </p>
          <div className="auth-feature-list">
            <span>
              <ShieldCheck size={18} />
              Truy cập an toàn theo từng vai trò
            </span>
            <span>
              <KeyRound size={18} />
              Dữ liệu tài khoản được bảo vệ
            </span>
          </div>
        </div>

        <form className="auth-form" onSubmit={handleSubmit}>
          <div className="form-heading">
            <span className="brand-mark">
              {isLogin ? <KeyRound size={19} /> : <UserPlus size={19} />}
            </span>
            <div>
              <h2>{isLogin ? 'Chào mừng trở lại' : 'Bắt đầu hồ sơ thuê'}</h2>
              <p>{isLogin ? 'Chọn tài khoản demo hoặc nhập tài khoản của bạn.' : 'Tài khoản mới mặc định là User.'}</p>
            </div>
          </div>

          {!isLogin ? (
            <label className="form-field">
              <span>Họ và tên</span>
              <div>
                <User size={18} />
                <input value={fullName} onChange={(event) => setFullName(event.target.value)} required />
              </div>
            </label>
          ) : null}

          <label className="form-field">
            <span>Email</span>
            <div>
              <Mail size={18} />
              <input
                type="email"
                value={email}
                onChange={(event) => setEmail(event.target.value)}
                required
              />
            </div>
          </label>

          {!isLogin ? (
            <label className="form-field">
              <span>Số điện thoại</span>
              <div>
                <Phone size={18} />
                <input value={phone} onChange={(event) => setPhone(event.target.value)} />
              </div>
            </label>
          ) : null}

          <label className="form-field">
            <span>Mật khẩu</span>
            <div>
              <KeyRound size={18} />
              <input
                type="password"
                value={password}
                onChange={(event) => setPassword(event.target.value)}
                minLength={6}
                required
              />
            </div>
          </label>

          {isLogin ? (
            <div className="demo-account-row">
              {demoAccounts.map((account) => (
                <button
                  key={account.email}
                  type="button"
                  onClick={() => {
                    setEmail(account.email)
                    setPassword('123456')
                  }}
                >
                  <span>{account.label}</span>
                  <small>{roleLabel(account.role)}</small>
                </button>
              ))}
            </div>
          ) : null}

          {error ? <div className="alert-state compact">{error}</div> : null}

          <button className="primary-button form-submit" type="submit" disabled={submitting}>
            {submitting ? 'Đang xử lý...' : isLogin ? 'Đăng nhập' : 'Đăng ký'}
            <ArrowRight size={18} />
          </button>

          <div className="auth-links">
            {isLogin ? (
              <>
                <Link to="/verify-email">Xác thực email</Link>
                <Link to="/forgot-password">Quên mật khẩu?</Link>
                <Link to="/register">Tạo tài khoản mới</Link>
              </>
            ) : (
              <Link to="/login">Tôi đã có tài khoản</Link>
            )}
          </div>
        </form>
      </section>
    </section>
  )
}
