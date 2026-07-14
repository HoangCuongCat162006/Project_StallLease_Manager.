import type {
  ContractStatus,
  LeaseApplicationStatus,
  PaymentMethod,
  PaymentStatus,
  PaymentType,
  StallStatus,
  StallType,
  TenantDocumentType,
  TenantType,
  TenantVerificationStatus,
  UserRole,
} from '../types'

const vndFormatter = new Intl.NumberFormat('vi-VN', {
  style: 'currency',
  currency: 'VND',
  maximumFractionDigits: 0,
})

const compactFormatter = new Intl.NumberFormat('vi-VN', {
  notation: 'compact',
  maximumFractionDigits: 1,
})

export function formatVnd(value: number) {
  return vndFormatter.format(value)
}

export function formatCompactVnd(value: number) {
  return `${compactFormatter.format(value)} VND`
}

export function statusLabel(status: StallStatus) {
  const labels: Record<StallStatus, string> = {
    AVAILABLE: 'Sẵn sàng',
    RESERVED: 'Đang giữ chỗ',
    OCCUPIED: 'Đang thuê',
    MAINTENANCE: 'Bảo trì',
  }
  return labels[status]
}

export function typeLabel(type: StallType) {
  const labels: Record<StallType, string> = {
    FOOD_COURT: 'Food court',
    KIOSK: 'Kiosk dịch vụ',
    SOUVENIR: 'Lưu niệm',
    RETAIL: 'Bán lẻ',
  }
  return labels[type]
}

export function roleLabel(role: UserRole) {
  const labels: Record<UserRole, string> = {
    ADMIN: 'Quản trị viên',
    STAFF: 'Nhân viên',
    USER: 'Khách thuê',
  }
  return labels[role]
}

export function tenantTypeLabel(type: TenantType) {
  const labels: Record<TenantType, string> = {
    INDIVIDUAL: 'Cá nhân',
    BUSINESS: 'Doanh nghiệp',
  }
  return labels[type]
}

export function verificationStatusLabel(status: TenantVerificationStatus) {
  const labels: Record<TenantVerificationStatus, string> = {
    DRAFT: 'Bản nháp',
    PENDING_REVIEW: 'Chờ duyệt',
    VERIFIED: 'Đã xác minh',
    NEED_MORE_INFO: 'Cần bổ sung',
    REJECTED: 'Từ chối',
  }
  return labels[status]
}

export function documentTypeLabel(type: TenantDocumentType) {
  const labels: Record<TenantDocumentType, string> = {
    ID_CARD: 'CCCD/Hộ chiếu',
    BUSINESS_LICENSE: 'Đăng ký kinh doanh',
    INDUSTRY_LICENSE: 'Giấy phép ngành hàng',
    OTHER: 'Tài liệu khác',
  }
  return labels[type]
}

export function leaseApplicationStatusLabel(status: LeaseApplicationStatus) {
  const labels: Record<LeaseApplicationStatus, string> = {
    PENDING: 'Chờ duyệt',
    NEED_MORE_INFO: 'Cần bổ sung',
    APPROVED: 'Đã duyệt',
    REJECTED: 'Từ chối',
    DEPOSIT_PENDING: 'Chờ đặt cọc',
    DEPOSIT_PAID: 'Đã đặt cọc',
  }
  return labels[status]
}

export function paymentStatusLabel(status: PaymentStatus) {
  const labels: Record<PaymentStatus, string> = {
    UNPAID: 'Chưa thanh toán',
    PAID: 'Đã thanh toán',
    OVERDUE: 'Quá hạn',
    CANCELLED: 'Đã hủy',
  }
  return labels[status]
}

export function paymentMethodLabel(method: PaymentMethod) {
  const labels: Record<PaymentMethod, string> = {
    MOCK: 'Thanh toán demo',
    VNPAY: 'VNPay',
    MOMO: 'MoMo',
    CASH: 'Tiền mặt',
  }
  return labels[method]
}

export function paymentTypeLabel(type: PaymentType) {
  const labels: Record<PaymentType, string> = {
    DEPOSIT: 'Tiền cọc',
    MONTHLY_RENT: 'Tiền thuê tháng',
  }
  return labels[type]
}

export function contractStatusLabel(status: ContractStatus) {
  const labels: Record<ContractStatus, string> = {
    DRAFT: 'Bản nháp',
    ACTIVE: 'Đang hiệu lực',
    EXPIRED: 'Hết hạn',
    TERMINATED: 'Đã chấm dứt',
  }
  return labels[status]
}

export function formatFileSize(size: number) {
  if (size < 1024) {
    return `${size} B`
  }
  if (size < 1024 * 1024) {
    return `${(size / 1024).toFixed(1)} KB`
  }
  return `${(size / 1024 / 1024).toFixed(1)} MB`
}
