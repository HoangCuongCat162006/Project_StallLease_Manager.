import {
  CalendarDays,
  CheckCircle2,
  CreditCard,
  Download,
  FileText,
  Loader2,
  MapPin,
  ReceiptText,
  WalletCards,
} from 'lucide-react'
import type { ReactNode } from 'react'
import { useEffect, useMemo, useState } from 'react'
import {
  apiErrorMessage,
  createVnPayRentPayment,
  downloadMyRentInvoice,
  getMyRentInvoices,
  payRentInvoice,
} from '../lib/api'
import { formatVnd, paymentMethodLabel, paymentStatusLabel } from '../lib/format'
import type { PaymentStatus, RentInvoice } from '../types'

const dateTimeFormatter = new Intl.DateTimeFormat('vi-VN', {
  dateStyle: 'short',
  timeStyle: 'short',
})

export function TenantPaymentsPage() {
  const [invoices, setInvoices] = useState<RentInvoice[]>([])
  const [loading, setLoading] = useState(true)
  const [payingId, setPayingId] = useState<number | null>(null)
  const [payingMode, setPayingMode] = useState<'vnpay' | 'mock' | null>(null)
  const [downloadingId, setDownloadingId] = useState<number | null>(null)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')

  useEffect(() => {
    let active = true

    async function loadInvoices() {
      setLoading(true)
      setError('')
      try {
        const data = await getMyRentInvoices()
        if (active) {
          setInvoices(data)
        }
      } catch (loadError) {
        if (active) {
          setError(apiErrorMessage(loadError, 'Không tải được danh sách hóa đơn. Vui lòng đăng nhập lại.'))
        }
      } finally {
        if (active) {
          setLoading(false)
        }
      }
    }

    loadInvoices()

    return () => {
      active = false
    }
  }, [])

  const totals = useMemo(() => {
    return invoices.reduce(
      (acc, invoice) => {
        if (invoice.status === 'PAID') {
          acc.paid += invoice.amount
        } else if (invoice.status === 'OVERDUE') {
          acc.overdue += invoice.amount
        } else if (invoice.status === 'UNPAID') {
          acc.unpaid += invoice.amount
        }
        return acc
      },
      { unpaid: 0, overdue: 0, paid: 0 },
    )
  }, [invoices])

  async function handlePay(invoice: RentInvoice, mode: 'vnpay' | 'mock') {
    setPayingId(invoice.id)
    setPayingMode(mode)
    setError('')
    setMessage('')

    try {
      if (mode === 'vnpay') {
        const payment = await createVnPayRentPayment(invoice.id)
        window.location.assign(payment.paymentUrl)
        return
      }
      const paid = await payRentInvoice(invoice.id, {
        payerName: 'Khách thuê',
        note: `Thanh toán hóa đơn kỳ ${invoice.billingPeriod}`,
      })
      setInvoices((current) => current.map((item) => (item.id === paid.id ? paid : item)))
      setMessage(`Đã thanh toán hóa đơn kỳ ${paid.billingPeriod}.`)
    } catch (payError) {
      setError(apiErrorMessage(payError, 'Không thanh toán được hóa đơn. Vui lòng thử lại.'))
    } finally {
      setPayingId(null)
      setPayingMode(null)
    }
  }

  async function handleDownload(invoice: RentInvoice) {
    setDownloadingId(invoice.id)
    setError('')
    setMessage('')
    try {
      const blob = await downloadMyRentInvoice(invoice.id)
      const url = URL.createObjectURL(blob)
      const anchor = document.createElement('a')
      anchor.href = url
      anchor.download = `hoa-don-${invoice.billingPeriod}-${invoice.id}.pdf`
      document.body.appendChild(anchor)
      anchor.click()
      anchor.remove()
      URL.revokeObjectURL(url)
      setMessage(`Đã tải hóa đơn PDF kỳ ${invoice.billingPeriod}.`)
    } catch (downloadError) {
      setError(apiErrorMessage(downloadError, 'Không tải được hóa đơn PDF. Vui lòng thử lại.'))
    } finally {
      setDownloadingId(null)
    }
  }

  if (loading) {
    return <div className="detail-loading">Đang tải hóa đơn tiền thuê...</div>
  }

  return (
    <section className="payment-page">
      <div className="tenant-heading">
        <div>
          <p className="eyebrow">Thanh toán</p>
          <h1>Hóa đơn tiền thuê của tôi</h1>
          <p>Theo dõi tiền thuê theo tháng, thanh toán qua VNPay sandbox hoặc mock và tải hóa đơn PDF.</p>
        </div>
      </div>

      {error ? <div className="alert-state">{error}</div> : null}
      {message ? <div className="success-state compact">{message}</div> : null}

      <section className="payment-summary-grid">
        <PaymentSummaryCard label="Chưa thanh toán" value={formatVnd(totals.unpaid)} icon={<ReceiptText size={20} />} />
        <PaymentSummaryCard label="Quá hạn" value={formatVnd(totals.overdue)} icon={<CalendarDays size={20} />} />
        <PaymentSummaryCard label="Đã thanh toán" value={formatVnd(totals.paid)} icon={<CheckCircle2 size={20} />} />
      </section>

      {invoices.length === 0 ? (
        <div className="empty-state">
          <span className="empty-icon">PAY</span>
          <h2>Chưa có hóa đơn</h2>
          <p>Hóa đơn tiền thuê sẽ xuất hiện sau khi staff tạo kỳ thanh toán từ hợp đồng đang hiệu lực.</p>
        </div>
      ) : (
        <div className="invoice-grid">
          {invoices.map((invoice) => (
            <TenantInvoiceCard
              key={invoice.id}
              invoice={invoice}
              paying={payingId === invoice.id}
              payingMode={payingId === invoice.id ? payingMode : null}
              downloading={downloadingId === invoice.id}
              onPay={handlePay}
              onDownload={handleDownload}
            />
          ))}
        </div>
      )}
    </section>
  )
}

function PaymentSummaryCard({ label, value, icon }: { label: string; value: string; icon: ReactNode }) {
  return (
    <article className="payment-summary-card">
      <span>{icon}</span>
      <div>
        <p>{label}</p>
        <strong>{value}</strong>
      </div>
    </article>
  )
}

function TenantInvoiceCard({
  invoice,
  paying,
  payingMode,
  downloading,
  onPay,
  onDownload,
}: {
  invoice: RentInvoice
  paying: boolean
  payingMode: 'vnpay' | 'mock' | null
  downloading: boolean
  onPay: (invoice: RentInvoice, mode: 'vnpay' | 'mock') => void
  onDownload: (invoice: RentInvoice) => void
}) {
  const canPay = invoice.status === 'UNPAID' || invoice.status === 'OVERDUE'

  return (
    <article className="invoice-card">
      <div className="invoice-card-top">
        <span className="contract-icon">
          <ReceiptText size={20} />
        </span>
        <div>
          <p className="eyebrow">Kỳ {invoice.billingPeriod}</p>
          <h2>{invoice.stallCode} - {invoice.stallName}</h2>
        </div>
        <PaymentStatusPill status={invoice.status} />
      </div>

      <div className="invoice-amount-row">
        <span>Số tiền</span>
        <strong>{formatVnd(invoice.amount)}</strong>
      </div>

      <div className="contract-info-grid">
        <span>
          <MapPin size={16} />
          {invoice.areaName}
        </span>
        <span>
          <CalendarDays size={16} />
          Hạn {invoice.dueAt ? formatDateTime(invoice.dueAt) : '--'}
        </span>
        <span>
          <FileText size={16} />
          {invoice.contractNumber}
        </span>
        <span>
          <WalletCards size={16} />
          {invoice.paymentMethod ? paymentMethodLabel(invoice.paymentMethod) : 'Chưa có giao dịch'}
        </span>
      </div>

      {invoice.transactionCode ? <p className="invoice-code">Mã giao dịch: {invoice.transactionCode}</p> : null}
      {invoice.paidAt ? <p className="invoice-code">Đã thanh toán: {formatDateTime(invoice.paidAt)}</p> : null}

      {invoice.status === 'CANCELLED' && invoice.cancellationReason ? (
        <p className="lifecycle-notice">Hóa đơn đã hủy: {invoice.cancellationReason}</p>
      ) : null}

      <div className="payment-action-group">
        {canPay ? (
          <>
            <button type="button" className="contract-download-button" disabled={paying} onClick={() => onPay(invoice, 'vnpay')}>
              {payingMode === 'vnpay' ? <Loader2 size={17} /> : <CreditCard size={17} />}
              {payingMode === 'vnpay' ? 'Đang chuyển VNPay...' : 'Thanh toán qua VNPay'}
            </button>
            <button type="button" className="secondary-button mock-payment-button" disabled={paying} onClick={() => onPay(invoice, 'mock')}>
              {payingMode === 'mock' ? <Loader2 size={17} /> : <WalletCards size={17} />}
              {payingMode === 'mock' ? 'Đang xử lý mock...' : 'Thanh toán mock'}
            </button>
          </>
        ) : null}
        <button type="button" className="secondary-button invoice-download-button" disabled={downloading} onClick={() => onDownload(invoice)}>
          {downloading ? <Loader2 size={17} /> : <Download size={17} />}
          {downloading ? 'Đang tạo PDF...' : 'Tải hóa đơn PDF'}
        </button>
      </div>
    </article>
  )
}

function PaymentStatusPill({ status }: { status: PaymentStatus }) {
  return <span className={`payment-status payment-${status.toLowerCase()}`}>{paymentStatusLabel(status)}</span>
}

function formatDateTime(value: string) {
  return dateTimeFormatter.format(new Date(value))
}
