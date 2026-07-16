import {
  AlertTriangle,
  CheckCircle2,
  Filter,
  RefreshCw,
  Search,
  SlidersHorizontal,
  Sparkles,
  Store,
  Target,
} from 'lucide-react'
import { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import type { FormEvent } from 'react'
import { Link } from 'react-router-dom'
import { FilterSelect } from '../components/FilterSelect'
import { StallCard } from '../components/StallCard'
import { apiErrorMessage, getAreas, getStallRecommendations, getStalls } from '../lib/api'
import { formatVnd, statusLabel, typeLabel } from '../lib/format'
import type { Area, Stall, StallRecommendation, StallStatus, StallType } from '../types'

type StatusFilter = StallStatus | 'ALL'
type TypeFilter = StallType | 'ALL'

const statusOptions: Array<{ value: StatusFilter; label: string }> = [
  { value: 'ALL', label: 'Tất cả trạng thái' },
  { value: 'AVAILABLE', label: 'Sẵn sàng' },
  { value: 'RESERVED', label: 'Đang giữ chỗ' },
  { value: 'OCCUPIED', label: 'Đang thuê' },
  { value: 'MAINTENANCE', label: 'Bảo trì' },
]

const typeOptions: Array<{ value: TypeFilter; label: string }> = [
  { value: 'ALL', label: 'Tất cả loại gian' },
  { value: 'FOOD_COURT', label: 'Food court' },
  { value: 'KIOSK', label: 'Kiosk dịch vụ' },
  { value: 'SOUVENIR', label: 'Lưu niệm' },
  { value: 'RETAIL', label: 'Bán lẻ' },
]

const businessLineOptions = ['Ẩm thực', 'Cà phê/đồ uống', 'Dịch vụ tiện ích', 'Lưu niệm', 'Mỹ phẩm/bán lẻ']

export function StallsPage() {
  const [areas, setAreas] = useState<Area[]>([])
  const [stalls, setStalls] = useState<Stall[]>([])
  const [recommendations, setRecommendations] = useState<StallRecommendation[]>([])
  const [areaId, setAreaId] = useState('ALL')
  const [status, setStatus] = useState<StatusFilter>('AVAILABLE')
  const [type, setType] = useState<TypeFilter>('ALL')
  const [search, setSearch] = useState('')
  const [businessLine, setBusinessLine] = useState('Ẩm thực')
  const [budget, setBudget] = useState('22000000')
  const [minSize, setMinSize] = useState('18')
  const [preferredAreaCode, setPreferredAreaCode] = useState('A')
  const [highTrafficPriority, setHighTrafficPriority] = useState(true)
  const [includeReserved, setIncludeReserved] = useState(false)
  const [loading, setLoading] = useState(true)
  const [matchLoading, setMatchLoading] = useState(false)
  const [error, setError] = useState('')
  const [matchError, setMatchError] = useState('')
  const initialRecommendationsLoaded = useRef(false)

  const filters = useMemo(
    () => ({
      areaId: areaId === 'ALL' ? undefined : Number(areaId),
      status: status === 'ALL' ? undefined : status,
      type: type === 'ALL' ? undefined : type,
      search: search.trim() || undefined,
    }),
    [areaId, search, status, type],
  )

  const visibleSummary = useMemo(() => {
    const availableCount = stalls.filter((stall) => stall.status === 'AVAILABLE').length
    const lowestPrice = stalls.reduce<number | null>((lowest, stall) => {
      if (lowest === null) {
        return stall.monthlyPrice
      }
      return Math.min(lowest, stall.monthlyPrice)
    }, null)

    return {
      total: stalls.length,
      availableCount,
      lowestPrice,
    }
  }, [stalls])

  useEffect(() => {
    let active = true

    async function loadAreas() {
      try {
        const areaData = await getAreas()
        if (active) {
          setAreas(areaData)
        }
      } catch {
        if (active) {
          setError('Không tải được danh sách khu. Kiểm tra backend localhost:8080.')
        }
      }
    }

    loadAreas()

    return () => {
      active = false
    }
  }, [])

  useEffect(() => {
    let active = true

    async function loadStalls() {
      setLoading(true)
      setError('')

      try {
        const data = await getStalls(filters)
        if (active) {
          setStalls(data)
        }
      } catch {
        if (active) {
          setError('Không tải được dữ liệu gian hàng. Hãy chạy backend trước.')
        }
      } finally {
        if (active) {
          setLoading(false)
        }
      }
    }

    loadStalls()

    return () => {
      active = false
    }
  }, [filters])

  const loadRecommendations = useCallback(async (event?: FormEvent<HTMLFormElement>) => {
    event?.preventDefault()
    setMatchError('')

    const monthlyBudget = Number(budget)
    const minimumSize = minSize ? Number(minSize) : undefined
    if (!Number.isFinite(monthlyBudget) || monthlyBudget < 1_000_000) {
      setRecommendations([])
      setMatchError('Ngân sách thuê tháng phải từ 1.000.000 VND trở lên.')
      return
    }
    if (minimumSize !== undefined && (!Number.isFinite(minimumSize) || minimumSize < 1)) {
      setRecommendations([])
      setMatchError('Diện tích tối thiểu phải từ 1 m² trở lên.')
      return
    }

    setMatchLoading(true)

    try {
      const data = await getStallRecommendations({
        businessLine: businessLine.trim(),
        maxMonthlyBudget: monthlyBudget,
        minSizeM2: minimumSize,
        preferredAreaCode: preferredAreaCode === 'ALL' ? undefined : preferredAreaCode,
        highTrafficPriority,
        includeReserved,
      })
      setRecommendations(data)
    } catch (recommendationError) {
      setRecommendations([])
      setMatchError(apiErrorMessage(recommendationError, 'Không tạo được gợi ý. Vui lòng thử lại.'))
    } finally {
      setMatchLoading(false)
    }
  }, [budget, businessLine, highTrafficPriority, includeReserved, minSize, preferredAreaCode])

  useEffect(() => {
    if (initialRecommendationsLoaded.current) {
      return
    }

    initialRecommendationsLoaded.current = true
    void loadRecommendations()
  }, [loadRecommendations])

  return (
    <section className="catalog-page">
      <div className="catalog-heading">
        <div>
          <p className="eyebrow">Danh mục công khai</p>
          <h1>Danh sách gian hàng</h1>
          <p>
            Tra cứu gian còn trống theo khu, loại hình, ngân sách và xem gợi ý phù hợp với ngành hàng trước khi gửi hồ
            sơ thuê.
          </p>
        </div>
      </div>

      <section className="match-section">
        <form className="match-form" onSubmit={loadRecommendations}>
          <div className="match-heading">
            <span className="brand-mark">
              <Sparkles size={19} />
            </span>
            <div>
              <p className="eyebrow">Gợi ý thông minh</p>
              <h2>Tìm gian phù hợp</h2>
            </div>
          </div>

          <label className="form-field">
            <span>Ngành hàng</span>
            <div>
              <Store size={18} />
              <input
                list="business-lines"
                value={businessLine}
                onChange={(event) => setBusinessLine(event.target.value)}
                required
              />
              <datalist id="business-lines">
                {businessLineOptions.map((option) => (
                  <option key={option} value={option} />
                ))}
              </datalist>
            </div>
          </label>

          <div className="match-fields">
            <label className="form-field">
              <span>Ngân sách/tháng</span>
              <div>
                <Target size={18} />
                <input
                  type="number"
                  min={1000000}
                  step={500000}
                  value={budget}
                  onChange={(event) => setBudget(event.target.value)}
                  required
                />
              </div>
            </label>

            <label className="form-field">
              <span>Diện tích tối thiểu</span>
              <div>
                <SlidersHorizontal size={18} />
                <input
                  type="number"
                  min={1}
                  step={1}
                  value={minSize}
                  onChange={(event) => setMinSize(event.target.value)}
                />
              </div>
            </label>
          </div>

          <label className="form-field">
            <span>Khu ưu tiên</span>
            <FilterSelect
              icon={<Filter size={18} />}
              options={[
                { value: 'ALL', label: 'Không ưu tiên' },
                ...areas.map((area) => ({ value: area.code, label: area.name })),
              ]}
              tone="blue"
              value={preferredAreaCode}
              onChange={setPreferredAreaCode}
            />
          </label>

          <div className="toggle-row">
            <label>
              <input
                type="checkbox"
                checked={highTrafficPriority}
                onChange={(event) => setHighTrafficPriority(event.target.checked)}
              />
              Ưu tiên khu đông khách
            </label>
            <label>
              <input
                type="checkbox"
                checked={includeReserved}
                onChange={(event) => setIncludeReserved(event.target.checked)}
              />
              Xem cả gian giữ chỗ
            </label>
          </div>

          {matchError ? <div className="alert-state compact">{matchError}</div> : null}

          <button className="primary-button form-submit" type="submit" disabled={matchLoading}>
            {matchLoading ? 'Đang tính điểm...' : 'Tìm gợi ý'}
            <Sparkles size={18} />
          </button>
        </form>

        <div className="match-results">
          {matchLoading ? (
            <div className="match-loading">Đang chấm điểm gian hàng...</div>
          ) : recommendations.length === 0 ? (
            <div className="empty-state compact-empty">
              <span className="empty-icon">AI</span>
              <h2>Chưa có gợi ý</h2>
              <p>Nhập nhu cầu thuê để hệ thống xếp hạng gian phù hợp.</p>
            </div>
          ) : (
            recommendations.map((recommendation) => (
              <RecommendationCard key={recommendation.stall.id} recommendation={recommendation} />
            ))
          )}
        </div>
      </section>

      <div className="catalog-stats">
        <span>
          <strong>{visibleSummary.total}</strong>
          gian đang hiển thị
        </span>
        <span>
          <strong>{visibleSummary.availableCount}</strong>
          gian sẵn sàng
        </span>
        <span>
          <strong>{visibleSummary.lowestPrice ? formatVnd(visibleSummary.lowestPrice) : '--'}</strong>
          giá thấp nhất
        </span>
      </div>

      <div className="filter-bar">
        <label className="search-field">
          <Search size={18} />
          <input
            value={search}
            onChange={(event) => setSearch(event.target.value)}
            placeholder="Tìm mã gian, tên gian, mô tả"
          />
        </label>

        <FilterSelect
          icon={<Filter size={18} />}
          options={[
            { value: 'ALL', label: 'Tất cả khu' },
            ...areas.map((area) => ({ value: String(area.id), label: area.name })),
          ]}
          tone="blue"
          value={areaId}
          onChange={setAreaId}
        />

        <FilterSelect
          icon={<RefreshCw size={18} />}
          options={statusOptions}
          tone="emerald"
          value={status}
          onChange={setStatus}
        />

        <FilterSelect
          icon={<Store size={18} />}
          options={typeOptions}
          tone="amber"
          value={type}
          onChange={setType}
        />
      </div>

      {error ? <div className="alert-state">{error}</div> : null}

      {loading ? (
        <div className="skeleton-grid" aria-label="Đang tải danh sách gian">
          <div />
          <div />
          <div />
          <div />
          <div />
          <div />
        </div>
      ) : stalls.length === 0 ? (
        <div className="empty-state">
          <span className="empty-icon">SL</span>
          <h2>Không có gian phù hợp</h2>
          <p>Thử đổi khu, trạng thái, loại gian hoặc từ khóa tìm kiếm.</p>
        </div>
      ) : (
        <div className="stall-grid catalog-grid">
          {stalls.map((stall) => (
            <StallCard key={stall.id} stall={stall} />
          ))}
        </div>
      )}
    </section>
  )
}

function RecommendationCard({ recommendation }: { recommendation: StallRecommendation }) {
  const { stall } = recommendation

  return (
    <Link to={`/stalls/${stall.id}`} className="match-card">
      <div className="match-score">
        <strong>{recommendation.matchScore}%</strong>
        <span>{recommendation.fitLabel}</span>
      </div>
      <div className="match-card-main">
        <p className="eyebrow">
          {stall.code} · {statusLabel(stall.status)}
        </p>
        <h3>{stall.name}</h3>
        <div className="match-meta">
          <span>{stall.areaName}</span>
          <span>{typeLabel(stall.type)}</span>
          <span>{formatVnd(stall.monthlyPrice)}/tháng</span>
        </div>
        <div className="match-notes">
          {recommendation.reasons.slice(0, 2).map((reason) => (
            <span key={reason} className="good-note">
              <CheckCircle2 size={15} />
              {reason}
            </span>
          ))}
          {recommendation.cautions.slice(0, 1).map((caution) => (
            <span key={caution} className="caution-note">
              <AlertTriangle size={15} />
              {caution}
            </span>
          ))}
        </div>
      </div>
    </Link>
  )
}
