import { Mail, MessageSquareText, Phone, Save } from 'lucide-react'
import { useEffect, useState } from 'react'
import { AdminSubpageHeader } from '../components/AdminSubpageHeader'
import { apiErrorMessage, getAdminPublicInquiries, updateAdminPublicInquiry } from '../lib/api'
import type { PublicInquiryStatus, PublicLeaseInquiry } from '../types'

const statuses: Array<{ value: PublicInquiryStatus; label: string }> = [
  { value: 'NEW', label: 'Mới tiếp nhận' },
  { value: 'CONTACTED', label: 'Đã liên hệ' },
  { value: 'CONVERTED', label: 'Đã chuyển đổi' },
  { value: 'CLOSED', label: 'Đã đóng' },
]

export function InquiryManagementPage() {
  const [inquiries, setInquiries] = useState<PublicLeaseInquiry[]>([])
  const [filter, setFilter] = useState<PublicInquiryStatus | 'ALL'>('ALL')
  const [notes, setNotes] = useState<Record<number, string>>({})
  const [savingId, setSavingId] = useState<number | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')

  useEffect(() => {
    setLoading(true)
    getAdminPublicInquiries(filter === 'ALL' ? undefined : filter)
      .then((data) => {
        setInquiries(data)
        setNotes(Object.fromEntries(data.map((item) => [item.id, item.staffNote ?? ''])))
      })
      .catch((loadError) => setError(apiErrorMessage(loadError, 'Không tải được yêu cầu tư vấn.')))
      .finally(() => setLoading(false))
  }, [filter])

  async function updateInquiry(inquiry: PublicLeaseInquiry, status: PublicInquiryStatus) {
    setSavingId(inquiry.id)
    setError('')
    setMessage('')
    try {
      const updated = await updateAdminPublicInquiry(inquiry.id, { status, staffNote: notes[inquiry.id] })
      setInquiries((current) => current.map((item) => (item.id === updated.id ? updated : item)))
      setMessage(`Đã cập nhật yêu cầu #${updated.id}.`)
    } catch (updateError) {
      setError(apiErrorMessage(updateError, 'Không cập nhật được yêu cầu tư vấn.'))
    } finally {
      setSavingId(null)
    }
  }

  return (
    <div className="admin-subpage">
      <AdminSubpageHeader eyebrow="Task 5 · Public leads" title="Yêu cầu tư vấn thuê" />
      <main className="management-content">
        <section className="management-toolbar">
          <div><strong>{inquiries.length}</strong><span> yêu cầu theo bộ lọc</span></div>
          <label><span>Trạng thái</span><select value={filter} onChange={(event) => setFilter(event.target.value as PublicInquiryStatus | 'ALL')}><option value="ALL">Tất cả</option>{statuses.map((item) => <option key={item.value} value={item.value}>{item.label}</option>)}</select></label>
        </section>
        {error ? <div className="alert-state compact">{error}</div> : null}
        {message ? <div className="success-state compact">{message}</div> : null}
        {loading ? <div className="chart-loading">Đang tải yêu cầu tư vấn...</div> : null}
        {!loading && inquiries.length === 0 ? <div className="empty-state"><h2>Chưa có yêu cầu</h2><p>Yêu cầu từ form công khai sẽ xuất hiện tại đây.</p></div> : null}
        <section className="inquiry-admin-grid">
          {inquiries.map((inquiry) => (
            <article key={inquiry.id} className="management-card inquiry-admin-card">
              <div className="inquiry-admin-heading">
                <span><MessageSquareText size={19} /></span>
                <div><p className="eyebrow">Yêu cầu #{inquiry.id}</p><h2>{inquiry.fullName}</h2><small>{new Date(inquiry.createdAt).toLocaleString('vi-VN')}</small></div>
                <select value={inquiry.status} onChange={(event) => void updateInquiry(inquiry, event.target.value as PublicInquiryStatus)} disabled={savingId === inquiry.id}>{statuses.map((item) => <option key={item.value} value={item.value}>{item.label}</option>)}</select>
              </div>
              <div className="inquiry-contact-row"><span><Mail size={16} />{inquiry.email}</span><span><Phone size={16} />{inquiry.phone}</span></div>
              <div className="inquiry-meta"><span>Ngành hàng: <strong>{inquiry.businessLine}</strong></span><span>Gian quan tâm: <strong>{inquiry.stallCode ? `${inquiry.stallCode} · ${inquiry.stallName}` : 'Cần tư vấn'}</strong></span><span>Bắt đầu: <strong>{inquiry.desiredStartDate ? new Date(inquiry.desiredStartDate).toLocaleDateString('vi-VN') : 'Chưa xác định'}</strong></span></div>
              {inquiry.message ? <p className="inquiry-customer-message">“{inquiry.message}”</p> : null}
              <label><span>Ghi chú xử lý</span><textarea rows={3} value={notes[inquiry.id] ?? ''} onChange={(event) => setNotes((current) => ({ ...current, [inquiry.id]: event.target.value }))} /></label>
              <button className="secondary-button" type="button" disabled={savingId === inquiry.id} onClick={() => void updateInquiry(inquiry, inquiry.status)}><Save size={16} />{savingId === inquiry.id ? 'Đang lưu...' : 'Lưu ghi chú'}</button>
            </article>
          ))}
        </section>
      </main>
    </div>
  )
}
