import { ArrowRight, CalendarDays, Mail, MapPin, Phone, Store, UserRound } from 'lucide-react'
import { useEffect, useMemo, useState } from 'react'
import type { FormEvent } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import { useAuth } from '../auth/useAuth'
import { apiErrorMessage, createPublicLeaseInquiry, getStalls } from '../lib/api'
import type { Stall } from '../types'

export function LeaseInquiryPage() {
  const { user } = useAuth()
  const [searchParams] = useSearchParams()
  const requestedStallId = searchParams.get('stallId') ?? ''
  const [stalls, setStalls] = useState<Stall[]>([])
  const [stallId, setStallId] = useState(requestedStallId)
  const [fullName, setFullName] = useState(user?.fullName ?? '')
  const [email, setEmail] = useState(user?.email ?? '')
  const [phone, setPhone] = useState(user?.phone ?? '')
  const [businessLine, setBusinessLine] = useState('')
  const [desiredStartDate, setDesiredStartDate] = useState('')
  const [message, setMessage] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [success, setSuccess] = useState('')
  const [error, setError] = useState('')

  useEffect(() => {
    getStalls({ status: 'AVAILABLE' })
      .then(setStalls)
      .catch(() => setError('Không tải được danh sách gian hàng. Bạn vẫn có thể gửi yêu cầu tư vấn chung.'))
  }, [])

  const selectedStall = useMemo(
    () => stalls.find((stall) => String(stall.id) === stallId),
    [stallId, stalls],
  )

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setSubmitting(true)
    setError('')
    setSuccess('')

    try {
      const inquiry = await createPublicLeaseInquiry({
        stallId: stallId ? Number(stallId) : undefined,
        fullName,
        email,
        phone,
        businessLine,
        desiredStartDate: desiredStartDate || undefined,
        message: message || undefined,
      })
      setSuccess(`Đã gửi yêu cầu #${inquiry.id}. Bộ phận vận hành sẽ liên hệ với bạn sớm.`)
      setMessage('')
    } catch (submitError) {
      setError(apiErrorMessage(submitError, 'Không thể gửi yêu cầu. Vui lòng kiểm tra thông tin và thử lại.'))
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <section className="public-inquiry-page">
      <div className="public-inquiry-shell">
        <div className="public-inquiry-copy">
          <p className="eyebrow">Tư vấn mặt bằng</p>
          <h1>Gửi yêu cầu thuê gian hàng</h1>
          <p>
            Chưa cần tạo tài khoản. Hãy cho chúng tôi biết nhu cầu, ngành hàng và gian bạn quan tâm; Staff sẽ liên hệ để tư vấn bước tiếp theo.
          </p>
          <div className="inquiry-benefits">
            <span><Store size={18} /> Tư vấn gian phù hợp ngân sách</span>
            <span><CalendarDays size={18} /> Chủ động thời điểm bắt đầu thuê</span>
            <span><MapPin size={18} /> Thông tin rõ ràng theo từng khu</span>
          </div>
          {selectedStall ? (
            <article className="inquiry-selected-stall">
              <strong>{selectedStall.code} · {selectedStall.name}</strong>
              <span>{selectedStall.areaName} · {selectedStall.sizeM2} m²</span>
            </article>
          ) : null}
        </div>

        <form className="public-inquiry-form" onSubmit={handleSubmit}>
          <div className="form-heading">
            <span className="brand-mark"><Store size={19} /></span>
            <div>
              <h2>Thông tin liên hệ</h2>
              <p>Các trường có dấu * là bắt buộc.</p>
            </div>
          </div>

          <div className="inquiry-form-grid">
            <label className="form-field">
              <span>Họ và tên *</span>
              <div><UserRound size={18} /><input value={fullName} onChange={(event) => setFullName(event.target.value)} required /></div>
            </label>
            <label className="form-field">
              <span>Email *</span>
              <div><Mail size={18} /><input type="email" value={email} onChange={(event) => setEmail(event.target.value)} required /></div>
            </label>
            <label className="form-field">
              <span>Số điện thoại *</span>
              <div><Phone size={18} /><input value={phone} onChange={(event) => setPhone(event.target.value)} required /></div>
            </label>
            <label className="form-field">
              <span>Ngày dự kiến bắt đầu</span>
              <div><CalendarDays size={18} /><input type="date" min={new Date().toISOString().slice(0, 10)} value={desiredStartDate} onChange={(event) => setDesiredStartDate(event.target.value)} /></div>
            </label>
          </div>

          <label className="form-field">
            <span>Gian hàng quan tâm</span>
            <select value={stallId} onChange={(event) => setStallId(event.target.value)}>
              <option value="">Cần Staff tư vấn gian phù hợp</option>
              {stalls.map((stall) => <option key={stall.id} value={stall.id}>{stall.code} · {stall.name} · {stall.areaName}</option>)}
            </select>
          </label>

          <label className="form-field">
            <span>Ngành hàng dự kiến *</span>
            <input value={businessLine} onChange={(event) => setBusinessLine(event.target.value)} placeholder="Ví dụ: cà phê, quà lưu niệm, dịch vụ..." required />
          </label>
          <label className="form-field">
            <span>Nội dung cần tư vấn</span>
            <textarea value={message} onChange={(event) => setMessage(event.target.value)} rows={4} placeholder="Ngân sách, diện tích, yêu cầu điện nước hoặc thời hạn thuê..." />
          </label>

          {success ? <div className="success-state compact">{success}</div> : null}
          {error ? <div className="alert-state compact">{error}</div> : null}

          <button className="primary-button form-submit" type="submit" disabled={submitting}>
            {submitting ? 'Đang gửi...' : 'Gửi yêu cầu tư vấn'}
            <ArrowRight size={18} />
          </button>
          <Link className="text-action inquiry-browse-link" to="/stalls">Xem thêm gian hàng</Link>
        </form>
      </div>
    </section>
  )
}
