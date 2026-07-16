import {
  ArrowLeft,
  Building2,
  CalendarDays,
  CheckCircle2,
  ClipboardCheck,
  Clock3,
  CreditCard,
  FileText,
  Loader2,
  ReceiptText,
  Store,
  WalletCards,
} from 'lucide-react'
import { useEffect, useMemo, useState } from 'react'
import type { FormEvent } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import {
  apiErrorMessage,
  createLeaseApplication,
  createVnPayDepositPayment,
  getMyLeaseApplications,
  getStall,
  getTenantProfile,
  payLeaseApplicationDeposit,
} from '../lib/api'
import {
  formatVnd,
  leaseApplicationStatusLabel,
  paymentMethodLabel,
  paymentStatusLabel,
  typeLabel,
} from '../lib/format'
import type { LeaseApplication, PaymentStatus, Stall, TenantProfile } from '../types'

const dateFormatter = new Intl.DateTimeFormat('vi-VN')
const dateTimeFormatter = new Intl.DateTimeFormat('vi-VN', {
  dateStyle: 'short',
  timeStyle: 'short',
})

export function TenantApplicationsPage() {
  const [searchParams] = useSearchParams()
  const stallIdParam = searchParams.get('stallId')
  const stallId = stallIdParam ? Number(stallIdParam) : null

  const [stall, setStall] = useState<Stall | null>(null)
  const [profile, setProfile] = useState<TenantProfile | null>(null)
  const [applications, setApplications] = useState<LeaseApplication[]>([])
  const [startDate, setStartDate] = useState(() => dateAfter(7))
  const [endDate, setEndDate] = useState(() => dateAfter(97))
  const [businessLine, setBusinessLine] = useState('')
  const [note, setNote] = useState('')
  const [loading, setLoading] = useState(true)
  const [submitting, setSubmitting] = useState(false)
  const [payingId, setPayingId] = useState<number | null>(null)
  const [payingMode, setPayingMode] = useState<'vnpay' | 'mock' | null>(null)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')

  useEffect(() => {
    let active = true

    async function loadApplicationPage() {
      setLoading(true)
      setError('')

      try {
        const [profileData, applicationData, stallData] = await Promise.all([
          getTenantProfile(),
          getMyLeaseApplications(),
          stallId ? getStall(stallId) : Promise.resolve(null),
        ])
        if (!active) {
          return
        }
        setProfile(profileData)
        setApplications(applicationData)
        setStall(stallData)
        setBusinessLine(profileData.businessLine ?? '')
        if (!stallId) {
          setError('Bạn cần chọn một gian hàng trước khi gửi đơn thuê.')
        }
      } catch (loadError) {
        if (active) {
          setError(apiErrorMessage(loadError, 'Không tải được dữ liệu đơn thuê. Vui lòng đăng nhập lại hoặc kiểm tra backend.'))
        }
      } finally {
        if (active) {
          setLoading(false)
        }
      }
    }

    loadApplicationPage()

    return () => {
      active = false
    }
  }, [stallId])

  const activeApplicationForStall = useMemo(() => {
    if (!stall) {
      return null
    }
    return applications.find((application) => {
      return (
        application.stallId === stall.id &&
        ['PENDING', 'NEED_MORE_INFO', 'APPROVED', 'DEPOSIT_PENDING', 'DEPOSIT_PAID'].includes(application.status)
      )
    })
  }, [applications, stall])

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!stall) {
      setError('Bạn cần chọn một gian hàng trước khi gửi đơn thuê.')
      return
    }

    setSubmitting(true)
    setError('')
    setMessage('')

    try {
      const created = await createLeaseApplication({
        stallId: stall.id,
        startDate,
        endDate,
        businessLine,
        note,
      })
      setApplications((current) => [created, ...current])
      setMessage('Đã gửi đơn thuê. Nhân viên sẽ kiểm tra hồ sơ và phản hồi trong trang này.')
      setNote('')
    } catch (submitError) {
      setError(apiErrorMessage(submitError, 'Không gửi được đơn thuê. Vui lòng kiểm tra lại thông tin.'))
    } finally {
      setSubmitting(false)
    }
  }

  async function handlePayDeposit(applicationId: number, mode: 'vnpay' | 'mock') {
    setPayingId(applicationId)
    setPayingMode(mode)
    setError('')
    setMessage('')

    try {
      if (mode === 'vnpay') {
        const payment = await createVnPayDepositPayment(applicationId)
        window.location.assign(payment.paymentUrl)
        return
      }
      const paid = await payLeaseApplicationDeposit(applicationId, {
        payerName: profile?.displayName,
        note: 'Thanh toán cọc demo từ giao diện tenant',
      })
      setApplications((current) => current.map((application) => (application.id === paid.id ? paid : application)))
      setMessage(`Đã thanh toán cọc cho ${paid.stallCode}. Mã giao dịch: ${paid.depositTransactionCode}.`)
    } catch (paymentError) {
      setError(apiErrorMessage(paymentError, 'Không thanh toán được tiền cọc. Vui lòng thử lại.'))
    } finally {
      setPayingId(null)
      setPayingMode(null)
    }
  }

  if (loading) {
    return <div className="detail-loading">Đang tải trang đăng ký thuê...</div>
  }

  return (
    <section className="application-page">
      <div className="tenant-heading">
        <div>
          <p className="eyebrow">Đăng ký thuê gian hàng</p>
          <h1>Gửi đơn thuê và đặt cọc giữ chỗ</h1>
          <p>
            Theo dõi trạng thái hồ sơ thuê, phản hồi từ staff và thanh toán cọc qua VNPay sandbox hoặc chế độ mock.
          </p>
        </div>
        <Link to="/stalls" className="secondary-button application-back">
          <ArrowLeft size={18} />
          Chọn gian khác
        </Link>
      </div>

      {error ? <div className="alert-state">{error}</div> : null}
      {message ? <div className="success-state compact">{message}</div> : null}

      <div className="application-grid">
        <form className="tenant-form application-form" onSubmit={handleSubmit}>
          <div className="form-heading">
            <span className="brand-mark">
              <ClipboardCheck size={19} />
            </span>
            <div>
              <h2>Thông tin đơn thuê</h2>
              <p>Staff sẽ dùng thông tin này để duyệt hồ sơ và tạo yêu cầu đặt cọc giữ chỗ.</p>
            </div>
          </div>

          {stall ? (
            <article className="selected-stall-card">
              <img src={stall.imageUrl} alt={stall.name} />
              <div>
                <p className="eyebrow">{stall.code}</p>
                <h3>{stall.name}</h3>
                <span>{stall.areaName}</span>
                <span>{typeLabel(stall.type)}</span>
                <strong>{formatVnd(stall.monthlyPrice)}/tháng</strong>
              </div>
            </article>
          ) : (
            <div className="empty-state compact-empty">
              <span className="empty-icon">SL</span>
              <h2>Chưa chọn gian</h2>
              <p>Quay lại danh sách gian hàng để chọn gian cần thuê.</p>
            </div>
          )}

          <div className="form-two-col">
            <label className="form-field">
              <span>Ngày bắt đầu</span>
              <div>
                <CalendarDays size={18} />
                <input
                  type="date"
                  value={startDate}
                  onChange={(event) => setStartDate(event.target.value)}
                  required
                />
              </div>
            </label>

            <label className="form-field">
              <span>Ngày kết thúc</span>
              <div>
                <CalendarDays size={18} />
                <input
                  type="date"
                  value={endDate}
                  onChange={(event) => setEndDate(event.target.value)}
                  required
                />
              </div>
            </label>
          </div>

          <label className="form-field">
            <span>Ngành hàng dự kiến</span>
            <div>
              <Store size={18} />
              <input
                value={businessLine}
                onChange={(event) => setBusinessLine(event.target.value)}
                placeholder="Ví dụ: Cà phê, đồ uống, quà lưu niệm"
                required
              />
            </div>
          </label>

          <label className="form-field textarea-field">
            <span>Ghi chú cho staff</span>
            <textarea
              value={note}
              onChange={(event) => setNote(event.target.value)}
              rows={5}
              placeholder="Nhu cầu điện nước, ngày setup, thương hiệu, số nhân sự..."
            />
          </label>

          {profile ? (
            <div className="application-profile-note">
              <Building2 size={18} />
              <span>
                Hồ sơ gửi dưới tên <strong>{profile.displayName}</strong> ({profile.email}).
              </span>
            </div>
          ) : null}

          {activeApplicationForStall ? (
            <div className="alert-state compact">
              Gian này đã có đơn đang xử lý: {leaseApplicationStatusLabel(activeApplicationForStall.status)}.
            </div>
          ) : null}

          <button
            className="primary-button form-submit"
            type="submit"
            disabled={submitting || !stall || Boolean(activeApplicationForStall)}
          >
            {submitting ? <Loader2 size={18} /> : <ClipboardCheck size={18} />}
            {submitting ? 'Đang gửi...' : 'Gửi đơn thuê'}
          </button>
        </form>

        <aside className="application-list-panel">
          <div className="form-heading">
            <span className="brand-mark">
              <FileText size={19} />
            </span>
            <div>
              <h2>Đơn thuê của tôi</h2>
              <p>Theo dõi xét duyệt, hạn đặt cọc và giao dịch cọc.</p>
            </div>
          </div>

          {applications.length === 0 ? (
            <div className="empty-state compact-empty">
              <span className="empty-icon">APP</span>
              <h2>Chưa có đơn thuê</h2>
              <p>Gửi đơn đầu tiên cho gian bạn đang xem.</p>
            </div>
          ) : (
            <div className="application-list">
              {applications.map((application) => (
                <ApplicationItem
                  key={application.id}
                  application={application}
                  paying={payingId === application.id}
                  payingMode={payingId === application.id ? payingMode : null}
                  onPayDeposit={handlePayDeposit}
                />
              ))}
            </div>
          )}
        </aside>
      </div>
    </section>
  )
}

function ApplicationItem({
  application,
  paying,
  payingMode,
  onPayDeposit,
}: {
  application: LeaseApplication
  paying: boolean
  payingMode: 'vnpay' | 'mock' | null
  onPayDeposit: (applicationId: number, mode: 'vnpay' | 'mock') => void
}) {
  const canPayDeposit = application.status === 'DEPOSIT_PENDING' && application.depositPaymentStatus === 'UNPAID'

  return (
    <article className="application-item">
      <div className="application-item-top">
        <div>
          <p className="eyebrow">{application.stallCode}</p>
          <h3>{application.stallName}</h3>
        </div>
        <ApplicationStatusPill status={application.status} />
      </div>

      <ApplicationProgress status={application.status} />

      <div className="application-meta">
        <span>
          <CalendarDays size={16} />
          {formatDate(application.startDate)} - {formatDate(application.endDate)}
        </span>
        <span>
          <WalletCards size={16} />
          Cọc {formatVnd(application.depositAmount)}
        </span>
      </div>

      {application.reviewNote ? <p className="review-note">{application.reviewNote}</p> : null}

      {application.depositPaymentStatus ? (
        <DepositPanel
          application={application}
          canPay={canPayDeposit}
          paying={paying}
          payingMode={payingMode}
          onPayDeposit={onPayDeposit}
        />
      ) : null}
    </article>
  )
}

function ApplicationProgress({ status }: { status: LeaseApplication['status'] }) {
  const steps = [
    { label: 'Gửi đơn', done: true },
    { label: 'Duyệt hồ sơ', done: ['DEPOSIT_PENDING', 'DEPOSIT_PAID', 'APPROVED'].includes(status) },
    { label: 'Đặt cọc', done: status === 'DEPOSIT_PAID' },
    { label: 'Chờ hợp đồng', done: status === 'DEPOSIT_PAID' },
  ]

  return (
    <div className="payment-timeline">
      {steps.map((step) => (
        <span key={step.label} className={step.done ? 'done' : ''}>
          {step.done ? <CheckCircle2 size={14} /> : <Clock3 size={14} />}
          {step.label}
        </span>
      ))}
    </div>
  )
}

function DepositPanel({
  application,
  canPay,
  paying,
  payingMode,
  onPayDeposit,
}: {
  application: LeaseApplication
  canPay: boolean
  paying: boolean
  payingMode: 'vnpay' | 'mock' | null
  onPayDeposit: (applicationId: number, mode: 'vnpay' | 'mock') => void
}) {
  return (
    <div className="deposit-card">
      <div className="deposit-card-top">
        <span className="deposit-icon">
          <ReceiptText size={18} />
        </span>
        <div>
          <strong>Đặt cọc giữ chỗ</strong>
          <p>{formatVnd(application.depositAmount)}</p>
        </div>
        <PaymentStatusPill status={application.depositPaymentStatus ?? 'UNPAID'} />
      </div>

      <div className="payment-detail-grid">
        {application.depositDueAt ? (
          <span>
            <Clock3 size={15} />
            Hạn cọc: {formatDateTime(application.depositDueAt)}
          </span>
        ) : null}
        {application.depositPaidAt ? (
          <span>
            <CheckCircle2 size={15} />
            Đã trả: {formatDateTime(application.depositPaidAt)}
          </span>
        ) : null}
        {application.depositPaymentMethod ? (
          <span>
            <CreditCard size={15} />
            {paymentMethodLabel(application.depositPaymentMethod)}
          </span>
        ) : null}
        {application.depositTransactionCode ? (
          <span>
            <ReceiptText size={15} />
            {application.depositTransactionCode}
          </span>
        ) : null}
      </div>

      {canPay ? (
        <div className="payment-action-group">
          <button type="button" className="deposit-action" disabled={paying} onClick={() => onPayDeposit(application.id, 'vnpay')}>
            {payingMode === 'vnpay' ? <Loader2 size={17} /> : <CreditCard size={17} />}
            {payingMode === 'vnpay' ? 'Đang chuyển VNPay...' : 'Thanh toán qua VNPay'}
          </button>
          <button type="button" className="secondary-button mock-payment-button" disabled={paying} onClick={() => onPayDeposit(application.id, 'mock')}>
            {payingMode === 'mock' ? <Loader2 size={17} /> : <WalletCards size={17} />}
            {payingMode === 'mock' ? 'Đang xử lý mock...' : 'Thanh toán mock'}
          </button>
        </div>
      ) : null}
    </div>
  )
}

function ApplicationStatusPill({ status }: { status: LeaseApplication['status'] }) {
  return <span className={`application-status status-${status.toLowerCase().replaceAll('_', '-')}`}>{leaseApplicationStatusLabel(status)}</span>
}

function PaymentStatusPill({ status }: { status: PaymentStatus }) {
  return <span className={`payment-status payment-${status.toLowerCase()}`}>{paymentStatusLabel(status)}</span>
}

function formatDate(value: string) {
  return dateFormatter.format(new Date(value))
}

function formatDateTime(value: string) {
  return dateTimeFormatter.format(new Date(value))
}

function dateAfter(days: number) {
  const date = new Date()
  date.setDate(date.getDate() + days)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}
