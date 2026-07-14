import { ArrowRight, MapPin, Ruler } from 'lucide-react'
import { Link } from 'react-router-dom'
import { formatCompactVnd, typeLabel } from '../lib/format'
import type { Stall } from '../types'
import { StatusBadge } from './StatusBadge'

interface StallCardProps {
  stall: Stall
}

export function StallCard({ stall }: StallCardProps) {
  return (
    <article className="stall-card">
      <div className="stall-card-media">
        <img src={stall.imageUrl} alt={stall.name} className="stall-card-image" loading="lazy" />
        <StatusBadge status={stall.status} />
      </div>
      <div className="stall-card-body">
        <div className="stall-card-top">
          <div>
            <p className="eyebrow">{stall.code}</p>
            <h3>{stall.name}</h3>
          </div>
        </div>

        <p className="muted-line">
          <MapPin size={16} />
          {stall.areaName}
        </p>

        <div className="stall-meta-row">
          <span>
            <Ruler size={15} />
            {stall.sizeM2} m2
          </span>
          <span>{typeLabel(stall.type)}</span>
        </div>

        <div className="stall-price-row">
          <div>
            <span>Giá thuê tháng</span>
            <strong>{formatCompactVnd(stall.monthlyPrice)}</strong>
          </div>
          <Link to={`/stalls/${stall.id}`} className="icon-link" aria-label={`Xem ${stall.name}`}>
            <ArrowRight size={18} />
          </Link>
        </div>
      </div>
    </article>
  )
}
