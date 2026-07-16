import { ArrowRight, BarChart3, CheckCircle2, Clock3, LayoutGrid, ShieldCheck, Sparkles, Store } from 'lucide-react'
import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { getDashboardSummary, getStalls } from '../lib/api'
import { formatCompactVnd } from '../lib/format'
import type { DashboardSummary, Stall } from '../types'
import { StallCard } from '../components/StallCard'

export function HomePage() {
  const [summary, setSummary] = useState<DashboardSummary | null>(null)
  const [featuredStalls, setFeaturedStalls] = useState<Stall[]>([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    let active = true

    async function loadHomeData() {
      try {
        const [summaryResult, stallsData] = await Promise.all([
          getDashboardSummary().catch(() => null),
          getStalls(),
        ])

        if (!active) {
          return
        }

        const availableStalls = stallsData.filter((stall) => stall.status === 'AVAILABLE')
        const fallbackSummary: DashboardSummary = {
          totalStalls: stallsData.length,
          availableStalls: availableStalls.length,
          reservedStalls: stallsData.filter((stall) => stall.status === 'RESERVED').length,
          occupiedStalls: stallsData.filter((stall) => stall.status === 'OCCUPIED').length,
          maintenanceStalls: stallsData.filter((stall) => stall.status === 'MAINTENANCE').length,
          monthlyPotentialRevenue: stallsData.reduce((total, stall) => total + stall.monthlyPrice, 0),
          pendingApplications: 0,
          depositPendingApplications: 0,
          depositPaidApplications: 0,
          depositPendingAmount: 0,
          depositPaidAmount: 0,
          rentUnpaidInvoices: 0,
          rentOverdueInvoices: 0,
          rentUnpaidAmount: 0,
          rentOverdueAmount: 0,
          rentPaidAmount: 0,
          expiringSoonContracts: 0,
          expiredContracts: 0,
        }
        setSummary(summaryResult ?? fallbackSummary)
        setFeaturedStalls(availableStalls.slice(0, 3))
      } finally {
        if (active) {
          setLoading(false)
        }
      }
    }

    loadHomeData()

    return () => {
      active = false
    }
  }, [])

  return (
    <>
      <section className="hero-section">
        <div className="hero-content">
          <p className="hero-kicker">
            <Sparkles size={18} />
            Nền tảng quản lý thuê gian hàng cao cấp
          </p>
          <h1>
            Không gian tốt.
            <span> Vận hành thông minh.</span>
          </h1>
          <p className="hero-copy">
            Tìm kiếm, cho thuê và quản lý mặt bằng trên một hệ thống thống nhất — từ gian trống,
            hồ sơ khách thuê đến hợp đồng và dòng tiền.
          </p>
          <div className="hero-actions">
            <Link to="/stalls" className="primary-button">
              <Store size={18} />
              Xem gian trống
            </Link>
            <Link to="/lease-inquiry" className="secondary-button">
              <LayoutGrid size={18} />
              Nhận tư vấn thuê
            </Link>
          </div>
          <div className="hero-trust-row" aria-label="Lợi ích nổi bật">
            <span><ShieldCheck size={16} /> Quy trình minh bạch</span>
            <span><Clock3 size={16} /> Cập nhật tức thời</span>
            <span><BarChart3 size={16} /> Báo cáo trực quan</span>
          </div>
        </div>
      </section>

      <section className="stats-band" aria-label="Tổng quan hệ thống">
        <div className="stat-item">
          <span>Tổng gian</span>
          <strong>{summary?.totalStalls ?? '--'}</strong>
        </div>
        <div className="stat-item">
          <span>Sẵn sàng thuê</span>
          <strong>{summary?.availableStalls ?? '--'}</strong>
        </div>
        <div className="stat-item">
          <span>Doanh thu tiềm năng</span>
          <strong>{summary ? formatCompactVnd(summary.monthlyPotentialRevenue) : '--'}</strong>
        </div>
      </section>

      <section className="section-wrap">
        <div className="section-heading">
          <div>
            <p className="eyebrow">Danh sách nổi bật</p>
            <h2>Mặt bằng nổi bật, sẵn sàng bắt đầu</h2>
          </div>
          <Link to="/stalls" className="text-action">
            Xem tất cả
            <ArrowRight size={17} />
          </Link>
        </div>

        {loading ? (
          <div className="skeleton-grid" aria-label="Đang tải dữ liệu">
            <div />
            <div />
            <div />
          </div>
        ) : (
          <div className="stall-grid">
            {featuredStalls.map((stall) => (
              <StallCard key={stall.id} stall={stall} />
            ))}
          </div>
        )}
      </section>

      <section className="process-band">
        <div className="process-step">
          <strong>01</strong>
          <CheckCircle2 size={20} />
          <span>Chọn gian trống</span>
        </div>
        <div className="process-step">
          <strong>02</strong>
          <CheckCircle2 size={20} />
          <span>Gửi hồ sơ thuê</span>
        </div>
        <div className="process-step">
          <strong>03</strong>
          <CheckCircle2 size={20} />
          <span>Nhân viên duyệt và giữ chỗ</span>
        </div>
        <div className="process-step">
          <strong>04</strong>
          <CheckCircle2 size={20} />
          <span>Thanh toán cọc</span>
        </div>
      </section>
    </>
  )
}
