import { Headphones, Mail, Save, SlidersHorizontal } from 'lucide-react'
import { useEffect, useState } from 'react'
import { AdminSubpageHeader } from '../components/AdminSubpageHeader'
import { apiErrorMessage, getAdminSupportRequests, updateAdminSupportRequest } from '../lib/api'
import type { SupportPriority, SupportRequest, SupportStatus } from '../types'

const statuses: Array<{ value: SupportStatus; label: string }> = [
  { value: 'OPEN', label: 'Mới tiếp nhận' },
  { value: 'IN_PROGRESS', label: 'Đang xử lý' },
  { value: 'WAITING_TENANT', label: 'Chờ khách thuê' },
  { value: 'RESOLVED', label: 'Đã giải quyết' },
  { value: 'CLOSED', label: 'Đã đóng' },
]

const priorities: Array<{ value: SupportPriority; label: string }> = [
  { value: 'LOW', label: 'Thấp' },
  { value: 'MEDIUM', label: 'Bình thường' },
  { value: 'HIGH', label: 'Cao' },
  { value: 'URGENT', label: 'Khẩn cấp' },
]

type Draft = { status: SupportStatus; priority: SupportPriority; staffNote: string }

export function SupportManagementPage() {
  const [requests, setRequests] = useState<SupportRequest[]>([])
  const [drafts, setDrafts] = useState<Record<number, Draft>>({})
  const [filter, setFilter] = useState<SupportStatus | 'ALL'>('ALL')
  const [loading, setLoading] = useState(true)
  const [savingId, setSavingId] = useState<number | null>(null)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')

  useEffect(() => {
    setLoading(true)
    setError('')
    getAdminSupportRequests({ status: filter === 'ALL' ? undefined : filter })
      .then((data) => {
        setRequests(data)
        setDrafts(Object.fromEntries(data.map((item) => [item.id, { status: item.status, priority: item.priority, staffNote: item.staffNote ?? '' }])))
      })
      .catch((loadError) => setError(apiErrorMessage(loadError, 'Không tải được danh sách hỗ trợ.')))
      .finally(() => setLoading(false))
  }, [filter])

  function changeDraft(id: number, patch: Partial<Draft>) {
    setDrafts((current) => ({ ...current, [id]: { ...current[id], ...patch } }))
  }

  async function saveRequest(request: SupportRequest) {
    const draft = drafts[request.id]
    if (!draft) return
    setSavingId(request.id)
    setError('')
    setMessage('')
    try {
      const updated = await updateAdminSupportRequest(request.id, draft)
      setRequests((current) => current.map((item) => (item.id === updated.id ? updated : item)))
      setDrafts((current) => ({ ...current, [updated.id]: { status: updated.status, priority: updated.priority, staffNote: updated.staffNote ?? '' } }))
      setMessage(`Đã cập nhật phiếu hỗ trợ #${updated.id}.`)
    } catch (saveError) {
      setError(apiErrorMessage(saveError, 'Không cập nhật được phiếu hỗ trợ.'))
    } finally {
      setSavingId(null)
    }
  }

  return (
    <div className="admin-subpage">
      <AdminSubpageHeader eyebrow="Task 11 · Operations" title="Hỗ trợ khách thuê" />
      <main className="management-content">
        <section className="management-toolbar">
          <div><strong>{requests.length}</strong><span> phiếu theo bộ lọc</span></div>
          <label><span><SlidersHorizontal size={15} /> Trạng thái</span><select value={filter} onChange={(event) => setFilter(event.target.value as SupportStatus | 'ALL')}><option value="ALL">Tất cả</option>{statuses.map((item) => <option key={item.value} value={item.value}>{item.label}</option>)}</select></label>
        </section>
        {error ? <div className="alert-state compact">{error}</div> : null}
        {message ? <div className="success-state compact">{message}</div> : null}
        {loading ? <div className="chart-loading">Đang tải phiếu hỗ trợ...</div> : null}
        {!loading && requests.length === 0 ? <div className="empty-state"><Headphones size={28} /><h2>Không có phiếu phù hợp</h2><p>Hãy chọn bộ lọc khác hoặc chờ yêu cầu mới từ khách thuê.</p></div> : null}
        <section className="support-admin-grid">
          {requests.map((request) => {
            const draft = drafts[request.id]
            return (
              <article key={request.id} className="management-card support-admin-card">
                <div className="support-ticket-heading"><div><p className="eyebrow">Phiếu #{request.id} · {request.category}</p><h2>{request.subject}</h2><small>{new Date(request.createdAt).toLocaleString('vi-VN')}</small></div><span className={`support-priority priority-${request.priority.toLowerCase()}`}>{priorities.find((item) => item.value === request.priority)?.label}</span></div>
                <div className="inquiry-contact-row"><span><Headphones size={16} />{request.tenantDisplayName}</span><span><Mail size={16} />{request.tenantEmail}</span></div>
                <p className="support-description">{request.description}</p>
                {draft ? <><div className="support-form-grid"><label><span>Trạng thái</span><select value={draft.status} onChange={(event) => changeDraft(request.id, { status: event.target.value as SupportStatus })}>{statuses.map((item) => <option key={item.value} value={item.value}>{item.label}</option>)}</select></label><label><span>Mức ưu tiên</span><select value={draft.priority} onChange={(event) => changeDraft(request.id, { priority: event.target.value as SupportPriority })}>{priorities.map((item) => <option key={item.value} value={item.value}>{item.label}</option>)}</select></label></div><label><span>Phản hồi / ghi chú xử lý</span><textarea rows={4} maxLength={4000} value={draft.staffNote} onChange={(event) => changeDraft(request.id, { staffNote: event.target.value })} /></label><button className="secondary-button" type="button" disabled={savingId === request.id} onClick={() => void saveRequest(request)}><Save size={16} />{savingId === request.id ? 'Đang lưu...' : 'Lưu xử lý'}</button></> : null}
                {request.assignedToName ? <small className="support-assignee">Phụ trách: {request.assignedToName}</small> : null}
              </article>
            )
          })}
        </section>
      </main>
    </div>
  )
}
