import { useState } from 'react'
import type { ReactNode } from 'react'

export type FilterSelectTone = 'emerald' | 'amber' | 'blue' | 'neutral' | 'danger'

export function FilterSelect<T extends string>({
  icon,
  options,
  tone,
  value,
  disabled = false,
  onChange,
}: {
  icon: ReactNode
  options: Array<{ value: T; label: string }>
  tone: FilterSelectTone
  value: T
  disabled?: boolean
  onChange: (value: T) => void
}) {
  const [open, setOpen] = useState(false)
  const selected = options.find((option) => option.value === value) ?? options[0]

  return (
    <div
      className={`filter-select filter-select-${tone}`}
      onBlur={(event) => {
        if (!event.currentTarget.contains(event.relatedTarget)) {
          setOpen(false)
        }
      }}
    >
      <button
        type="button"
        className="filter-select-trigger"
        aria-haspopup="listbox"
        aria-expanded={open}
        disabled={disabled}
        onClick={() => setOpen((current) => (disabled ? false : !current))}
      >
        <span className="filter-select-icon">{icon}</span>
        <span>{selected.label}</span>
      </button>
      {open ? (
        <div className="filter-select-menu" role="listbox" tabIndex={-1}>
          {options.map((option) => (
            <button
              key={option.value}
              type="button"
              className={option.value === value ? 'active' : ''}
              role="option"
              aria-selected={option.value === value}
              onClick={() => {
                onChange(option.value)
                setOpen(false)
              }}
            >
              {option.label}
            </button>
          ))}
        </div>
      ) : null}
    </div>
  )
}
