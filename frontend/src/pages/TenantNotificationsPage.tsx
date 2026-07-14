import { AlertTriangle, Bell, CheckCircle2, CreditCard } from 'lucide-react'
import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import {
  apiErrorMessage,
  getNotifications,
  markAllNotificationsRead,
  markNotificationRead,
} from '../lib/api'
import type { AppNotification } from '../types'

const dateTimeFormatter = new Intl.DateTimeFormat('vi-VN', {
  dateStyle: 'short',
  timeStyle: 'short',
})

export function TenantNotificationsPage() {
  const [notifications, setNotifications] = useState<AppNotification[]>([])
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true

    async function loadNotifications() {
      setLoading(true)
      setError('')
      try {
        const data = await getNotifications()
        if (active) {
          setNotifications(data)
        }
      } catch (loadError) {
        if (active) {
          setError(apiErrorMessage(loadError, 'Không tải được thông báo. Vui lòng thử lại.'))
        }
      } finally {
        if (active) {
          setLoading(false)
        }
      }
    }

    loadNotifications()

    return () => {
      active = false
    }
  }, [])

  async function handleRead(notification: AppNotification) {
    if (!notification.unread) {
      return
    }
    const updated = await markNotificationRead(notification.id)
    setNotifications((current) => current.map((item) => (item.id === updated.id ? updated : item)))
  }

  async function handleReadAll() {
    setSaving(true)
    try {
      setNotifications(await markAllNotificationsRead())
    } catch (readError) {
      setError(apiErrorMessage(readError, 'Không cập nhật được trạng thái thông báo.'))
    } finally {
      setSaving(false)
    }
  }

  const unreadCount = notifications.filter((notification) => notification.unread).length

  return (
    <section className="notification-page">
      <header className="tenant-heading">
        <div>
          <p className="eyebrow">Trung tâm thông báo</p>
          <h1>Nhắc việc của bạn</h1>
          <p>Theo dõi hóa đơn sắp đến hạn, quá hạn và các nhắc việc quan trọng trong quá trình thuê gian.</p>
        </div>
        <div className="profile-status-card">
          <span>Chưa đọc</span>
          <strong>{unreadCount}</strong>
          <small>{notifications.length} thông báo trong lịch sử</small>
        </div>
      </header>

      {error ? <div className="alert-state">{error}</div> : null}

      <div className="notification-toolbar">
        <div>
          <Bell size={20} />
          <strong>Danh sách thông báo</strong>
        </div>
        <button type="button" className="create-contract-button" disabled={saving || unreadCount === 0} onClick={handleReadAll}>
          <CheckCircle2 size={17} />
          Đọc tất cả
        </button>
      </div>

      {loading ? <div className="chart-loading">Đang tải thông báo...</div> : null}

      {!loading && notifications.length === 0 ? (
        <div className="empty-state">
          <span className="empty-icon">TB</span>
          <h2>Chưa có thông báo</h2>
          <p>Khi có hóa đơn sắp đến hạn hoặc quá hạn, hệ thống sẽ hiển thị tại đây.</p>
        </div>
      ) : null}

      {!loading && notifications.length > 0 ? (
        <div className="tenant-notification-list">
          {notifications.map((notification) => (
            <article
              key={notification.id}
              className={`tenant-notification-card notification-${notification.severity.toLowerCase()} ${
                notification.unread ? 'unread' : ''
              }`}
            >
              <span className="notification-card-icon">
                {notification.severity === 'DANGER' ? <AlertTriangle size={20} /> : <CreditCard size={20} />}
              </span>
              <div>
                <strong>{notification.title}</strong>
                <p>{notification.message}</p>
                <small>{dateTimeFormatter.format(new Date(notification.createdAt))}</small>
              </div>
              <div className="tenant-notification-actions">
                {notification.actionUrl ? (
                  <Link to={notification.actionUrl} onClick={() => handleRead(notification)}>
                    Mở
                  </Link>
                ) : null}
                {notification.unread ? (
                  <button type="button" onClick={() => handleRead(notification)}>
                    Đã đọc
                  </button>
                ) : (
                  <span>Đã đọc</span>
                )}
              </div>
            </article>
          ))}
        </div>
      ) : null}
    </section>
  )
}
