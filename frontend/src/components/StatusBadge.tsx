import clsx from 'clsx'
import type { StallStatus } from '../types'
import { statusLabel } from '../lib/format'

interface StatusBadgeProps {
  status: StallStatus
}

export function StatusBadge({ status }: StatusBadgeProps) {
  return (
    <span className={clsx('status-badge', `status-${status.toLowerCase()}`)}>
      {statusLabel(status)}
    </span>
  )
}
