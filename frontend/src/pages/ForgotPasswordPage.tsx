import { ArrowLeft, ArrowRight, KeyRound, Mail, ShieldCheck } from 'lucide-react'
import { useState } from 'react'
import type { FormEvent } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { apiErrorMessage, forgotPassword, resetPassword } from '../lib/api'

export function ForgotPasswordPage() {
  const navigate = useNavigate()
  const [email, setEmail] = useState('user@gmail.com')
  const [otp, setOtp] = useState('')
  const [newPassword, setNewPassword] = useState('')
  const [message, setMessage] = useState('')
  const [demoOtp, setDemoOtp] = useState('')
  const [error, setError] = useState('')
  const [requesting, setRequesting] = useState(false)
  const [resetting, setResetting] = useState(false)

  async function handleRequestOtp(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setError('')
    setMessage('')
    setRequesting(true)

    try {
      const response = await forgotPassword({ email })
      setMessage(response.message)
      setDemoOtp(response.demoOtp ?? '')
      if (response.demoOtp) {
        setOtp(response.demoOtp)
      }
    } catch (requestError) {
      setError(apiErrorMessage(requestError, 'Không thể gửi mã OTP. Vui lòng thử lại.'))
    } finally {
      setRequesting(false)
    }
  }

  async function handleResetPassword(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setError('')
    setResetting(true)

    try {
      await resetPassword({ email, otp, newPassword })
      navigate('/login', { replace: true })
    } catch (resetError) {
      setError(apiErrorMessage(resetError, 'Không thể đặt lại mật khẩu. Vui lòng kiểm tra mã OTP.'))
    } finally {
      setResetting(false)
    }
  }

  return (
    <section className="auth-page">
      <section className="auth-panel narrow">
        <div className="auth-copy">
          <Link to="/login" className="back-link">
            <ArrowLeft size={18} />
            Về đăng nhập
          </Link>
          <p className="eyebrow">Khôi phục truy cập</p>
          <h1>Đặt lại mật khẩu bằng OTP</h1>
          <p>
            Nhập email tài khoản, hệ thống sẽ tạo OTP có thời hạn. Khi chưa cấu hình SMTP, mã demo sẽ hiện trực tiếp để
            bạn test local.
          </p>
        </div>

        <div className="forgot-stack">
          <form className="auth-form" onSubmit={handleRequestOtp}>
            <div className="form-heading">
              <span className="brand-mark">
                <Mail size={19} />
              </span>
              <div>
                <h2>Nhận mã OTP</h2>
                <p>Mã gồm 6 chữ số và hết hạn sau 10 phút.</p>
              </div>
            </div>
            <label className="form-field">
              <span>Email</span>
              <div>
                <Mail size={18} />
                <input type="email" value={email} onChange={(event) => setEmail(event.target.value)} required />
              </div>
            </label>
            <button className="primary-button form-submit" type="submit" disabled={requesting}>
              {requesting ? 'Đang gửi...' : 'Gửi mã OTP'}
              <ArrowRight size={18} />
            </button>
          </form>

          <form className="auth-form" onSubmit={handleResetPassword}>
            <div className="form-heading">
              <span className="brand-mark">
                <ShieldCheck size={19} />
              </span>
              <div>
                <h2>Xác nhận mật khẩu mới</h2>
                <p>Nhập mã OTP vừa nhận và mật khẩu mới.</p>
              </div>
            </div>
            <label className="form-field">
              <span>Mã OTP</span>
              <div>
                <KeyRound size={18} />
                <input
                  inputMode="numeric"
                  pattern="[0-9]{6}"
                  value={otp}
                  onChange={(event) => setOtp(event.target.value)}
                  required
                />
              </div>
            </label>
            <label className="form-field">
              <span>Mật khẩu mới</span>
              <div>
                <KeyRound size={18} />
                <input
                  type="password"
                  value={newPassword}
                  onChange={(event) => setNewPassword(event.target.value)}
                  minLength={6}
                  required
                />
              </div>
            </label>
            {message ? <div className="success-state compact">{message}</div> : null}
            {demoOtp ? <div className="otp-demo">Mã OTP demo: {demoOtp}</div> : null}
            {error ? <div className="alert-state compact">{error}</div> : null}
            <button className="primary-button form-submit" type="submit" disabled={resetting}>
              {resetting ? 'Đang đặt lại...' : 'Đặt lại mật khẩu'}
              <ArrowRight size={18} />
            </button>
          </form>
        </div>
      </section>
    </section>
  )
}
