import { ArrowLeft, CalendarDays, ClipboardCheck, MapPin, Ruler, WalletCards } from 'lucide-react'
import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { useAuth } from '../auth/useAuth'
import { StatusBadge } from '../components/StatusBadge'
import { getStall } from '../lib/api'
import { formatVnd, typeLabel } from '../lib/format'
import type { Stall } from '../types'

export function StallDetailPage() {
  const { id } = useParams()
  const { user } = useAuth()
  const [stall, setStall] = useState<Stall | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true

    async function loadStall() {
      if (!id) {
        setError('Thiếu mã gian hàng.')
        setLoading(false)
        return
      }

      try {
        const data = await getStall(Number(id))
        if (active) {
          setStall(data)
        }
      } catch {
        if (active) {
          setError('Không tìm thấy gian hàng hoặc backend chưa chạy.')
        }
      } finally {
        if (active) {
          setLoading(false)
        }
      }
    }

    loadStall()

    return () => {
      active = false
    }
  }, [id])

  if (loading) {
    return <div className="detail-loading">Đang tải chi tiết gian hàng...</div>
  }

  if (error || !stall) {
    return (
      <div className="detail-loading">
        <p>{error || 'Không có dữ liệu gian hàng.'}</p>
        <Link to="/stalls" className="secondary-button">
          <ArrowLeft size={18} />
          Quay lại danh sách
        </Link>
      </div>
    )
  }

  const applicationPath = `/tenant/applications/new?stallId=${stall.id}`
  const loginPath = `/login?redirect=${encodeURIComponent(applicationPath)}`
  const canApply = stall.status === 'AVAILABLE'

  return (
    <section className="detail-page">
      <Link to="/stalls" className="back-link">
        <ArrowLeft size={18} />
        Danh sách gian hàng
      </Link>

      <div className="detail-hero">
        <img src={stall.imageUrl} alt={stall.name} />
        <div className="detail-panel">
          <p className="eyebrow">{stall.code}</p>
          <h1>{stall.name}</h1>
          <div className="detail-inline">
            <StatusBadge status={stall.status} />
            <span>{typeLabel(stall.type)}</span>
          </div>
          <p>{stall.description}</p>

          <div className="detail-facts">
            <span>
              <MapPin size={18} />
              {stall.areaName}
            </span>
            <span>
              <Ruler size={18} />
              {stall.sizeM2} m2
            </span>
            <span>
              <WalletCards size={18} />
              Cọc {formatVnd(stall.depositAmount)}
            </span>
            <span>
              <CalendarDays size={18} />
              Hợp đồng theo tháng
            </span>
          </div>

          <div className="detail-price">
            <span>Giá thuê tháng</span>
            <strong>{formatVnd(stall.monthlyPrice)}</strong>
          </div>

          <div className="detail-notes">
            <span>Vị trí lưới: hàng {stall.gridRow}, cột {stall.gridCol}</span>
            <span>Phù hợp để so sánh nhanh với ngân sách và diện tích mong muốn trong bộ gợi ý.</span>
          </div>

          {canApply ? (
            <div className="detail-cta-group">
              <Link to={user ? applicationPath : loginPath} className="primary-button detail-cta">
                <ClipboardCheck size={18} />
                Đăng ký bằng tài khoản
              </Link>
              <Link to={`/lease-inquiry?stallId=${stall.id}`} className="secondary-button detail-cta">
                Nhận tư vấn trước
              </Link>
            </div>
          ) : (
            <button type="button" className="primary-button detail-cta" disabled>
              <ClipboardCheck size={18} />
              Gian này chưa sẵn sàng nhận đơn
            </button>
          )}
        </div>
      </div>
    </section>
  )
}
