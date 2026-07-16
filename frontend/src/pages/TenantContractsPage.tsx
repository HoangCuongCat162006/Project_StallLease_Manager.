import {
  CalendarDays,
  Download,
  FileSignature,
  Loader2,
  MapPin,
  ReceiptText,
  Store,
  WalletCards,
} from 'lucide-react'
import { useEffect, useState } from 'react'
import { apiErrorMessage, downloadMyLeaseContract, getMyLeaseContracts } from '../lib/api'
import { contractStatusLabel, formatVnd } from '../lib/format'
import type { ContractStatus, LeaseContract } from '../types'

const dateFormatter = new Intl.DateTimeFormat('vi-VN')

export function TenantContractsPage() {
  const [contracts, setContracts] = useState<LeaseContract[]>([])
  const [loading, setLoading] = useState(true)
  const [downloadingId, setDownloadingId] = useState<number | null>(null)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')

  useEffect(() => {
    let active = true

    async function loadContracts() {
      setLoading(true)
      setError('')
      try {
        const data = await getMyLeaseContracts()
        if (active) {
          setContracts(data)
        }
      } catch (loadError) {
        if (active) {
          setError(apiErrorMessage(loadError, 'Không tải được danh sách hợp đồng. Vui lòng đăng nhập lại.'))
        }
      } finally {
        if (active) {
          setLoading(false)
        }
      }
    }

    loadContracts()

    return () => {
      active = false
    }
  }, [])

  async function handleDownload(contract: LeaseContract) {
    setDownloadingId(contract.id)
    setError('')
    setMessage('')

    try {
      const blob = await downloadMyLeaseContract(contract.id)
      const url = URL.createObjectURL(blob)
      const anchor = document.createElement('a')
      anchor.href = url
      anchor.download = `hop-dong-${contract.contractNumber}.pdf`
      document.body.appendChild(anchor)
      anchor.click()
      anchor.remove()
      URL.revokeObjectURL(url)
      setMessage(`Đã tải hợp đồng ${contract.contractNumber}.`)
    } catch (downloadError) {
      setError(apiErrorMessage(downloadError, 'Không tải được hợp đồng. Vui lòng thử lại.'))
    } finally {
      setDownloadingId(null)
    }
  }

  if (loading) {
    return <div className="detail-loading">Đang tải hợp đồng thuê...</div>
  }

  return (
    <section className="contract-page">
      <div className="tenant-heading">
        <div>
          <p className="eyebrow">Hợp đồng thuê</p>
          <h1>Hợp đồng gian hàng của tôi</h1>
          <p>Xem hợp đồng đã tạo sau khi đặt cọc, theo dõi thời hạn thuê và tải bản PDF về máy.</p>
        </div>
      </div>

      {error ? <div className="alert-state">{error}</div> : null}
      {message ? <div className="success-state compact">{message}</div> : null}

      {contracts.length === 0 ? (
        <div className="empty-state">
          <span className="empty-icon">HD</span>
          <h2>Chưa có hợp đồng</h2>
          <p>Hợp đồng sẽ xuất hiện sau khi bạn đặt cọc và staff tạo hợp đồng từ dashboard.</p>
        </div>
      ) : (
        <div className="contract-grid">
          {contracts.map((contract) => (
            <ContractCard
              key={contract.id}
              contract={contract}
              downloading={downloadingId === contract.id}
              onDownload={handleDownload}
            />
          ))}
        </div>
      )}
    </section>
  )
}

function ContractCard({
  contract,
  downloading,
  onDownload,
}: {
  contract: LeaseContract
  downloading: boolean
  onDownload: (contract: LeaseContract) => void
}) {
  return (
    <article className="contract-card">
      <div className="contract-card-top">
        <span className="contract-icon">
          <FileSignature size={20} />
        </span>
        <div>
          <p className="eyebrow">{contract.contractNumber}</p>
          <h2>{contract.stallCode} - {contract.stallName}</h2>
        </div>
        <ContractStatusPill status={contract.status} />
      </div>

      <div className="contract-info-grid">
        <span>
          <MapPin size={16} />
          {contract.areaName}
        </span>
        <span>
          <CalendarDays size={16} />
          {formatDate(contract.startDate)} - {formatDate(contract.endDate)}
        </span>
        <span>
          <WalletCards size={16} />
          Cọc {formatVnd(contract.depositAmount)}
        </span>
        <span>
          <ReceiptText size={16} />
          Thuê {formatVnd(contract.monthlyRent)}/tháng
        </span>
        <span>
          <Store size={16} />
          Người tạo: {contract.createdByName}
        </span>
      </div>

      {contract.status === 'TERMINATED' && contract.terminationReason ? (
        <p className="lifecycle-notice">
          Hợp đồng đã chấm dứt{contract.terminatedAt ? ` ngày ${formatDate(contract.terminatedAt)}` : ''}: {contract.terminationReason}
        </p>
      ) : null}

      <button type="button" className="contract-download-button" disabled={downloading} onClick={() => onDownload(contract)}>
        {downloading ? <Loader2 size={17} /> : <Download size={17} />}
        {downloading ? 'Đang tải...' : 'Tải hợp đồng'}
      </button>
    </article>
  )
}

function ContractStatusPill({ status }: { status: ContractStatus }) {
  return <span className={`contract-status contract-${status.toLowerCase()}`}>{contractStatusLabel(status)}</span>
}

function formatDate(value: string) {
  return dateFormatter.format(new Date(value))
}
