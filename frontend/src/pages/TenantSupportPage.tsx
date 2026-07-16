import { Headphones, LifeBuoy, Send, ShieldCheck } from 'lucide-react'
import { type FormEvent, useEffect, useState } from 'react'
import { apiErrorMessage, createSupportRequest, getMySupportRequests } from '../lib/api'
import type { SupportCategory, SupportPriority, SupportRequest } from '../types'

const categories: Array<{ value: SupportCategory; label: string }> = [
  { value: 'BILLING', label: 'Hóa đơn và thanh toán' },
  { value: 'CONTRACT', label: 'Hợp đồng thuê' },
  { value: 'STALL', label: 'Gian hàng và cơ sở vật chất' },
  { value: 'PROFILE', label: 'Hồ sơ khách thuê' },
  { value: 'TECHNICAL', label: 'Lỗi kỹ thuật' },
  { value: 'OTHER', label: 'Vấn đề khác' },
]

const priorities: Array<{ value: SupportPriority; label: string }> = [
  { value: 'LOW', label: 'Thấp' },
  { value: 'MEDIUM', label: 'Bình thường' },
  { value: 'HIGH', label: 'Cao' },
  { value: 'URGENT', label: 'Khẩn cấp' },
]

const statusLabels: Record<SupportRequest['status'], string> = {
  OPEN: 'Mới tiếp nhận',
  IN_PROGRESS: 'Đang xử lý',
  WAITING_TENANT: 'Chờ khách thuê',
  RESOLVED: 'Đã giải quyết',
  CLOSED: 'Đã đóng',
}

export function TenantSupportPage() {
  const [requests, setRequests] = useState<SupportRequest[]>([])
  const [category, setCategory] = useState<SupportCategory>('BILLING')
  const [priority, setPriority] = useState<SupportPriority>('MEDIUM')
  const [subject, setSubject] = useState('')
  const [description, setDescription] = useState('')
  const [loading, setLoading] = useState(true)
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')

  useEffect(() => {
    getMySupportRequests()
      .then(setRequests)
      .catch((loadError) => setError(apiErrorMessage(loadError, 'Không tải được lịch sử hỗ trợ.')))
      .finally(() => setLoading(false))
  }, [])

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setSubmitting(true)
    setError('')
    setMessage('')
    try {
      const created = await createSupportRequest({ category, priority, subject, description })
      setRequests((current) => [created, ...current])
      setSubject('')
      setDescription('')
      setPriority('MEDIUM')
      setMessage(`Đã gửi yêu cầu hỗ trợ #${created.id}. Nhân viên sẽ phản hồi trên trang này.`)
    } catch (submitError) {
      setError(apiErrorMessage(submitError, 'Không gửi được yêu cầu hỗ trợ.'))
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <section className="support-page">
      <header className="tenant-heading">
        <div>
          <p className="eyebrow">Trung tâm hỗ trợ</p>
          <h1>Chúng tôi có thể giúp gì cho bạn?</h1>
          <p>Gửi vấn đề về hợp đồng, hóa đơn, gian hàng hoặc tài khoản và theo dõi tiến độ xử lý tại một nơi.</p>
        </div>
        <div className="profile-status-card">
          <Headphones size={24} />
          <strong>{requests.filter((item) => !['RESOLVED', 'CLOSED'].includes(item.status)).length}</strong>
          <small>yêu cầu đang được theo dõi</small>
        </div>
      </header>

      {error ? <div className="alert-state">{error}</div> : null}
      {message ? <div className="success-state">{message}</div> : null}

      <div className="support-layout">
        <form className="support-form management-card" onSubmit={handleSubmit}>
          <div className="support-section-heading">
            <span><LifeBuoy size={20} /></span>
            <div><p className="eyebrow">Phiếu mới</p><h2>Gửi yêu cầu hỗ trợ</h2></div>
          </div>
          <div className="support-form-grid">
            <label><span>Nhóm vấn đề</span><select value={category} onChange={(event) => setCategory(event.target.value as SupportCategory)}>{categories.map((item) => <option key={item.value} value={item.value}>{item.label}</option>)}</select></label>
            <label><span>Mức ưu tiên</span><select value={priority} onChange={(event) => setPriority(event.target.value as SupportPriority)}>{priorities.map((item) => <option key={item.value} value={item.value}>{item.label}</option>)}</select></label>
          </div>
          <label><span>Tiêu đề</span><input required maxLength={160} value={subject} onChange={(event) => setSubject(event.target.value)} placeholder="Mô tả ngắn gọn vấn đề" /></label>
          <label><span>Nội dung chi tiết</span><textarea required maxLength={4000} rows={6} value={description} onChange={(event) => setDescription(event.target.value)} placeholder="Cho chúng tôi biết tình huống, mã hợp đồng hoặc kỳ hóa đơn liên quan..." /></label>
          <button className="primary-button" type="submit" disabled={submitting}><Send size={17} />{submitting ? 'Đang gửi...' : 'Gửi yêu cầu'}</button>
          <p className="support-trust"><ShieldCheck size={15} /> Thông tin chỉ được dùng để xử lý yêu cầu vận hành của bạn.</p>
        </form>

        <section className="support-history">
          <div className="support-section-heading"><span><Headphones size={20} /></span><div><p className="eyebrow">Lịch sử</p><h2>Yêu cầu của bạn</h2></div></div>
          {loading ? <div className="chart-loading">Đang tải yêu cầu hỗ trợ...</div> : null}
          {!loading && requests.length === 0 ? <div className="empty-state compact-empty"><h2>Chưa có yêu cầu</h2><p>Phiếu hỗ trợ mới sẽ xuất hiện tại đây.</p></div> : null}
          <div className="support-ticket-list">
            {requests.map((request) => (
              <article key={request.id} className="support-ticket-card">
                <div className="support-ticket-heading"><div><p className="eyebrow">Phiếu #{request.id}</p><h3>{request.subject}</h3></div><span className={`support-status status-${request.status.toLowerCase()}`}>{statusLabels[request.status]}</span></div>
                <p>{request.description}</p>
                <div className="support-ticket-meta"><span>{categories.find((item) => item.value === request.category)?.label}</span><span>Ưu tiên: {priorities.find((item) => item.value === request.priority)?.label}</span><span>{new Date(request.createdAt).toLocaleString('vi-VN')}</span></div>
                {request.staffNote ? <div className="support-staff-note"><strong>Phản hồi từ {request.assignedToName ?? 'bộ phận hỗ trợ'}:</strong><p>{request.staffNote}</p></div> : null}
              </article>
            ))}
          </div>
        </section>
      </div>
    </section>
  )
}
