import { ArrowLeft, ArrowRight, KeyRound, Mail, RefreshCw, ShieldCheck } from 'lucide-react'
import { useState } from 'react'
import type { FormEvent } from 'react'
import { Link, useLocation, useNavigate, useSearchParams } from 'react-router-dom'
import { useAuth } from '../auth/useAuth'
import { apiErrorMessage, resendEmailVerification } from '../lib/api'
import type { EmailVerificationChallengeResponse } from '../types'

interface VerifyEmailLocationState {
  challenge?: EmailVerificationChallengeResponse
}

export function VerifyEmailPage() {
  const { verifyEmail } = useAuth()
  const location = useLocation()
  const navigate = useNavigate()
  const [searchParams] = useSearchParams()
  const initialChallenge = (location.state as VerifyEmailLocationState | null)?.challenge
  const [email, setEmail] = useState(searchParams.get('email') ?? initialChallenge?.email ?? '')
  const [otp, setOtp] = useState(initialChallenge?.demoOtp ?? '')
  const [challenge, setChallenge] = useState(initialChallenge)
  const [message, setMessage] = useState(initialChallenge?.message ?? '')
  const [error, setError] = useState('')
  const [verifying, setVerifying] = useState(false)
  const [resending, setResending] = useState(false)

  async function handleVerify(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setError('')
    setVerifying(true)

    try {
      await verifyEmail({ email, otp })
      navigate('/tenant', { replace: true })
    } catch (verifyError) {
      setError(apiErrorMessage(verifyError, 'Không thể xác thực email. Vui lòng kiểm tra lại mã OTP.'))
    } finally {
      setVerifying(false)
    }
  }

  async function handleResend() {
    setError('')
    setMessage('')
    setResending(true)

    try {
      const response = await resendEmailVerification({ email })
      setChallenge(response)
      setMessage(response.message)
      setOtp(response.demoOtp ?? '')
    } catch (resendError) {
      setError(apiErrorMessage(resendError, 'Không thể gửi lại mã OTP. Vui lòng thử lại sau.'))
    } finally {
      setResending(false)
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
          <p className="eyebrow">Bảo vệ tài khoản</p>
          <h1>Xác thực email bằng OTP</h1>
          <p>
            Nhập mã gồm 6 chữ số đã được gửi tới email của bạn. Tài khoản chỉ có thể đăng nhập sau khi xác thực thành công.
          </p>
          <div className="auth-feature-list">
            <span>
              <ShieldCheck size={18} />
              Mã có thời hạn và giới hạn số lần thử
            </span>
            <span>
              <RefreshCw size={18} />
              Tối đa 3 lần gửi lại mã
            </span>
          </div>
        </div>

        <form className="auth-form" onSubmit={handleVerify}>
          <div className="form-heading">
            <span className="brand-mark">
              <Mail size={19} />
            </span>
            <div>
              <h2>Nhập mã xác thực</h2>
              <p>Mã OTP mới nhất sẽ thay thế mã đã gửi trước đó.</p>
            </div>
          </div>

          <label className="form-field">
            <span>Email</span>
            <div>
              <Mail size={18} />
              <input type="email" value={email} onChange={(event) => setEmail(event.target.value)} required />
            </div>
          </label>

          <label className="form-field">
            <span>Mã OTP</span>
            <div>
              <KeyRound size={18} />
              <input
                inputMode="numeric"
                autoComplete="one-time-code"
                pattern="[0-9]{6}"
                maxLength={6}
                value={otp}
                onChange={(event) => setOtp(event.target.value.replace(/\D/g, ''))}
                required
              />
            </div>
          </label>

          {message ? <div className="success-state compact">{message}</div> : null}
          {challenge?.demoOtp ? <div className="otp-demo">Mã OTP demo: {challenge.demoOtp}</div> : null}
          {challenge ? (
            <div className="otp-demo">
              Mã hết hạn lúc {new Date(challenge.expiresAt).toLocaleString('vi-VN')}. Còn {challenge.resendsRemaining} lần gửi lại.
            </div>
          ) : null}
          {error ? <div className="alert-state compact">{error}</div> : null}

          <button className="primary-button form-submit" type="submit" disabled={verifying || resending}>
            {verifying ? 'Đang xác thực...' : 'Xác thực email'}
            <ArrowRight size={18} />
          </button>
          <button
            className="secondary-button form-submit"
            type="button"
            onClick={handleResend}
            disabled={verifying || resending || !email}
          >
            <RefreshCw size={18} />
            {resending ? 'Đang gửi lại...' : 'Gửi lại mã OTP'}
          </button>

          <div className="auth-links">
            <Link to="/register">Đăng ký bằng email khác</Link>
            <Link to="/login">Quay lại đăng nhập</Link>
          </div>
        </form>
      </section>
    </section>
  )
}
