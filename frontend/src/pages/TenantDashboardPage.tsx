import {
  AlertTriangle,
  Bell,
  CalendarDays,
  CheckCircle2,
  ClipboardList,
  CreditCard,
  FileSignature,
  FileText,
  MapPin,
  ReceiptText,
  Store,
  UploadCloud,
  WalletCards,
} from 'lucide-react'
import type { ReactNode } from 'react'
import { useEffect, useMemo, useState } from 'react'
import { Link } from 'react-router-dom'
import { apiErrorMessage, getTenantDashboardSummary } from '../lib/api'
import {
  contractStatusLabel,
  formatCompactVnd,
  formatVnd,
  paymentStatusLabel,
  verificationStatusLabel,
} from '../lib/format'
import type { TenantDashboardAction, TenantDashboardSummary } from '../types'

const dateFormatter = new Intl.DateTimeFormat('vi-VN')
const dateTimeFormatter = new Intl.DateTimeFormat('vi-VN', {
  dateStyle: 'short',
  timeStyle: 'short',
})

export function TenantDashboardPage() {
  const [summary, setSummary] = useState<TenantDashboardSummary | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true

    async function loadDashboard() {
      setLoading(true)
      setError('')
      try {
        const data = await getTenantDashboardSummary()
        if (active) {
          setSummary(data)
        }
      } catch (loadError) {
        if (active) {
          setError(apiErrorMessage(loadError, 'Không tải được tổng quan khách thuê. Vui lòng đăng nhập lại.'))
        }
      } finally {
        if (active) {
          setLoading(false)
        }
      }
    }

    loadDashboard()

    return () => {
      active = false
    }
  }, [])

  const profileScore = useMemo(() => {
    if (!summary) {
      return 0
    }
    const fields = [
      summary.profile.displayName,
      summary.profile.phone,
      summary.profile.address,
      summary.profile.businessLine,
      summary.profile.tenantType === 'BUSINESS' ? summary.profile.businessName : 'ok',
      summary.documentCount > 0 ? 'ok' : '',
    ]
    return Math.round((fields.filter(Boolean).length / fields.length) * 100)
  }, [summary])

  if (loading) {
    return <div className="detail-loading">Đang tải tổng quan khách thuê...</div>
  }

  if (!summary) {
    return (
      <section className="tenant-dashboard-page">
        <div className="alert-state">{error || 'Không có dữ liệu tổng quan.'}</div>
      </section>
    )
  }

  const outstandingAmount = summary.unpaidAmount + summary.overdueAmount
  const hasRisk = summary.overdueInvoices > 0 || summary.expiringContracts > 0 || summary.depositPendingApplications > 0

  return (
    <section className="tenant-dashboard-page">
      <header className="tenant-heading tenant-dashboard-heading">
        <div>
          <p className="eyebrow">Cổng khách thuê</p>
          <h1>Xin chào, {summary.profile.displayName}</h1>
          <p>Theo dõi nhanh hồ sơ, hợp đồng, hóa đơn và các việc cần xử lý trong một màn hình.</p>
        </div>
        <div className={`tenant-health-card ${hasRisk ? 'needs-attention' : 'healthy'}`}>
          <span>{hasRisk ? 'Cần theo dõi' : 'Ổn định'}</span>
          <strong>{verificationStatusLabel(summary.profile.verificationStatus)}</strong>
          <small>Hồ sơ hoàn thiện {profileScore}%</small>
        </div>
      </header>

      {error ? <div className="alert-state">{error}</div> : null}

      <section className="tenant-dashboard-kpis">
        <TenantKpiCard label="Hợp đồng hiệu lực" value={summary.activeContracts} icon={<FileSignature size={20} />} />
        <TenantKpiCard label="Cần thanh toán" value={formatCompactVnd(outstandingAmount)} icon={<ReceiptText size={20} />} />
        <TenantKpiCard label="Thông báo mới" value={summary.unreadNotifications} icon={<Bell size={20} />} />
        <TenantKpiCard label="Giấy tờ hồ sơ" value={summary.documentCount} icon={<FileText size={20} />} />
      </section>

      <section className="tenant-dashboard-grid">
        <div className="tenant-action-panel">
          <div className="tenant-panel-heading">
            <div>
              <p className="eyebrow">Việc cần làm</p>
              <h2>Ưu tiên của bạn</h2>
            </div>
            <span>{summary.actions.length} việc</span>
          </div>

          {summary.actions.length === 0 ? (
            <div className="tenant-clear-state">
              <CheckCircle2 size={24} />
              <strong>Không có việc gấp</strong>
              <p>Hồ sơ, hợp đồng và công nợ hiện chưa có cảnh báo cần xử lý ngay.</p>
            </div>
          ) : (
            <div className="tenant-action-list">
              {summary.actions.map((action) => (
                <TenantActionCard key={`${action.type}-${action.title}`} action={action} />
              ))}
            </div>
          )}
        </div>

        <aside className="tenant-side-panel">
          <div className="tenant-panel-heading">
            <div>
              <p className="eyebrow">Tài sản thuê</p>
              <h2>Hợp đồng hiện tại</h2>
            </div>
          </div>
          {summary.currentContract ? (
            <div className="tenant-contract-snapshot">
              <span className="contract-icon">
                <Store size={20} />
              </span>
              <div>
                <p className="eyebrow">{summary.currentContract.contractNumber}</p>
                <h3>{summary.currentContract.stallCode} - {summary.currentContract.stallName}</h3>
                <span className={`contract-status contract-${summary.currentContract.status.toLowerCase()}`}>
                  {contractStatusLabel(summary.currentContract.status)}
                </span>
              </div>
              <div className="tenant-snapshot-meta">
                <span>
                  <MapPin size={16} />
                  {summary.currentContract.areaName}
                </span>
                <span>
                  <CalendarDays size={16} />
                  {formatDate(summary.currentContract.startDate)} - {formatDate(summary.currentContract.endDate)}
                </span>
                <span>
                  <WalletCards size={16} />
                  {formatVnd(summary.currentContract.monthlyRent)}/tháng
                </span>
              </div>
              <Link className="contract-download-button" to="/tenant/contracts">
                <FileSignature size={17} />
                Xem hợp đồng
              </Link>
            </div>
          ) : (
            <div className="tenant-clear-state subtle">
              <FileSignature size={24} />
              <strong>Chưa có hợp đồng</strong>
              <p>Hợp đồng sẽ xuất hiện sau khi đơn thuê được duyệt, đặt cọc và staff tạo hợp đồng.</p>
            </div>
          )}
        </aside>
      </section>

      <section className="tenant-dashboard-grid lower">
        <div className="tenant-side-panel">
          <div className="tenant-panel-heading">
            <div>
              <p className="eyebrow">Thanh toán</p>
              <h2>Hóa đơn gần nhất</h2>
            </div>
          </div>
          {summary.nextInvoice ? (
            <div className="tenant-invoice-snapshot">
              <div className="invoice-amount-row">
                <span>Kỳ {summary.nextInvoice.billingPeriod}</span>
                <strong>{formatVnd(summary.nextInvoice.amount)}</strong>
              </div>
              <div className="tenant-snapshot-meta">
                <span>
                  <ReceiptText size={16} />
                  {summary.nextInvoice.contractNumber}
                </span>
                <span>
                  <CalendarDays size={16} />
                  Hạn {summary.nextInvoice.dueAt ? formatDateTime(summary.nextInvoice.dueAt) : '--'}
                </span>
                <span className={`payment-status payment-${summary.nextInvoice.status.toLowerCase()}`}>
                  {paymentStatusLabel(summary.nextInvoice.status)}
                </span>
              </div>
              <Link className="contract-download-button" to="/tenant/payments">
                <CreditCard size={17} />
                Mở thanh toán
              </Link>
            </div>
          ) : (
            <div className="tenant-clear-state subtle">
              <ReceiptText size={24} />
              <strong>Không có hóa đơn chờ thanh toán</strong>
              <p>Khi staff tạo hóa đơn tiền thuê, thông tin hạn thanh toán sẽ hiển thị tại đây.</p>
            </div>
          )}
        </div>

        <div className="tenant-quick-links">
          <Link to="/tenant/profile">
            <FileText size={20} />
            <span>Hồ sơ thuê</span>
            <small>{summary.documentCount} giấy tờ</small>
          </Link>
          <Link to="/tenant/applications/new">
            <ClipboardList size={20} />
            <span>Đơn thuê</span>
            <small>{summary.pendingApplications + summary.depositPendingApplications} đang xử lý</small>
          </Link>
          <Link to="/tenant/payments">
            <CreditCard size={20} />
            <span>Thanh toán</span>
            <small>{summary.unpaidInvoices + summary.overdueInvoices} hóa đơn cần xem</small>
          </Link>
          <Link to="/tenant/notifications">
            <Bell size={20} />
            <span>Thông báo</span>
            <small>{summary.unreadNotifications} chưa đọc</small>
          </Link>
        </div>
      </section>
    </section>
  )
}

function TenantKpiCard({ label, value, icon }: { label: string; value: ReactNode; icon: ReactNode }) {
  return (
    <article className="tenant-kpi-card">
      <span>{icon}</span>
      <div>
        <p>{label}</p>
        <strong>{value}</strong>
      </div>
    </article>
  )
}

function TenantActionCard({ action }: { action: TenantDashboardAction }) {
  const Icon = action.severity === 'DANGER' ? AlertTriangle : action.type === 'DOCUMENT' ? UploadCloud : action.type === 'RENT' ? CreditCard : Bell
  return (
    <article className={`tenant-action-card action-${action.severity.toLowerCase()}`}>
      <span>
        <Icon size={18} />
      </span>
      <div>
        <strong>{action.title}</strong>
        <p>{action.description}</p>
        <div className="tenant-action-meta">
          {action.amount ? <small>{formatVnd(action.amount)}</small> : null}
          {action.dueAt ? <small>Hạn {formatDateTime(action.dueAt)}</small> : null}
        </div>
      </div>
      <Link to={action.actionUrl}>Xử lý</Link>
    </article>
  )
}

function formatDate(value: string) {
  return dateFormatter.format(new Date(value))
}

function formatDateTime(value: string) {
  return dateTimeFormatter.format(new Date(value))
}
