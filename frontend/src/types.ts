export type StallStatus = 'AVAILABLE' | 'RESERVED' | 'OCCUPIED' | 'MAINTENANCE'

export type StallType = 'FOOD_COURT' | 'KIOSK' | 'SOUVENIR' | 'RETAIL'

export interface Area {
  id: number
  code: string
  name: string
  description: string
  floorLabel: string
  displayOrder: number
}

export interface Stall {
  id: number
  areaId: number
  areaCode: string
  areaName: string
  code: string
  name: string
  type: StallType
  sizeM2: number
  monthlyPrice: number
  depositAmount: number
  status: StallStatus
  description: string
  imageUrl: string
  gridRow: number
  gridCol: number
}

export interface DashboardSummary {
  totalStalls: number
  availableStalls: number
  reservedStalls: number
  occupiedStalls: number
  maintenanceStalls: number
  monthlyPotentialRevenue: number
  pendingApplications: number
  depositPendingApplications: number
  depositPaidApplications: number
  depositPendingAmount: number
  depositPaidAmount: number
  rentUnpaidInvoices: number
  rentOverdueInvoices: number
  rentUnpaidAmount: number
  rentOverdueAmount: number
  rentPaidAmount: number
  expiringSoonContracts: number
  expiredContracts: number
}

export interface StallMatchRequest {
  businessLine: string
  maxMonthlyBudget: number
  minSizeM2?: number
  preferredAreaCode?: string
  highTrafficPriority: boolean
  includeReserved: boolean
}

export interface StallRecommendation {
  matchScore: number
  fitLabel: string
  reasons: string[]
  cautions: string[]
  stall: Stall
}

export type PublicInquiryStatus = 'NEW' | 'CONTACTED' | 'CONVERTED' | 'CLOSED'

export interface PublicLeaseInquiry {
  id: number
  stallId?: number | null
  stallCode?: string | null
  stallName?: string | null
  fullName: string
  email: string
  phone: string
  businessLine: string
  desiredStartDate?: string | null
  message?: string | null
  status: PublicInquiryStatus
  staffNote?: string | null
  createdAt: string
}

export interface ChatbotMessageResponse {
  answer: string
  suggestions: string[]
}

export type UserRole = 'ADMIN' | 'STAFF' | 'USER'

export interface UserProfile {
  id: number
  fullName: string
  email: string
  phone?: string | null
  role: UserRole
  enabled: boolean
  emailVerified: boolean
}

export interface AdminUser extends UserProfile {
  lastLoginAt?: string | null
  createdAt: string
}

export interface SystemSetting {
  key: string
  value: string
  description: string
}

export interface AuthResponse {
  accessToken: string
  tokenType: 'Bearer'
  expiresAt: string
  user: UserProfile
}

export interface EmailVerificationChallengeResponse {
  message: string
  email: string
  demoOtp?: string
  expiresAt: string
  resendAvailableAt: string
  resendsRemaining: number
}

export interface ForgotPasswordResponse {
  message: string
  demoOtp?: string
  expiresAt?: string
}

export type TenantType = 'INDIVIDUAL' | 'BUSINESS'

export type TenantVerificationStatus = 'DRAFT' | 'PENDING_REVIEW' | 'VERIFIED' | 'NEED_MORE_INFO' | 'REJECTED'

export type TenantDocumentType = 'ID_CARD' | 'BUSINESS_LICENSE' | 'INDUSTRY_LICENSE' | 'OTHER'

export interface TenantProfile {
  id: number
  userId: number
  email: string
  tenantType: TenantType
  displayName: string
  phone?: string | null
  address?: string | null
  businessName?: string | null
  taxCode?: string | null
  businessLine?: string | null
  notes?: string | null
  verificationStatus: TenantVerificationStatus
}

export interface TenantProfileUpdatePayload {
  tenantType: TenantType
  displayName: string
  phone?: string
  address?: string
  businessName?: string
  taxCode?: string
  businessLine?: string
  notes?: string
}

export interface TenantDocument {
  id: number
  documentType: TenantDocumentType
  originalFileName: string
  contentType?: string | null
  fileSize: number
  downloadUrl: string
  uploadedAt: string
}

export interface AdminTenantProfile {
  id: number
  userId: number
  fullName: string
  email: string
  accountPhone?: string | null
  tenantType: TenantType
  displayName: string
  phone?: string | null
  address?: string | null
  businessName?: string | null
  taxCode?: string | null
  businessLine?: string | null
  notes?: string | null
  verificationStatus: TenantVerificationStatus
  documentCount: number
  createdAt: string
  updatedAt: string
}

export interface AdminTenantDocument {
  id: number
  documentType: TenantDocumentType
  originalFileName: string
  contentType?: string | null
  fileSize: number
  downloadUrl: string
  uploadedAt: string
}

export interface TenantVerificationUpdatePayload {
  verificationStatus: TenantVerificationStatus
  notes?: string
}

export type TenantDashboardActionSeverity = 'INFO' | 'WARNING' | 'DANGER' | 'SUCCESS'

export interface TenantDashboardAction {
  type: string
  severity: TenantDashboardActionSeverity
  title: string
  description: string
  actionUrl: string
  dueAt?: string | null
  amount?: number | null
}

export type LeaseApplicationStatus =
  | 'PENDING'
  | 'NEED_MORE_INFO'
  | 'APPROVED'
  | 'REJECTED'
  | 'DEPOSIT_PENDING'
  | 'DEPOSIT_PAID'

export type PaymentStatus = 'UNPAID' | 'PAID' | 'OVERDUE' | 'CANCELLED'

export type PaymentMethod = 'MOCK' | 'VNPAY' | 'MOMO' | 'CASH'

export type PaymentType = 'DEPOSIT' | 'MONTHLY_RENT'

export interface LeaseApplication {
  id: number
  tenantProfileId: number
  tenantDisplayName: string
  tenantEmail: string
  stallId: number
  stallCode: string
  stallName: string
  areaName: string
  stallType: StallType
  monthlyPrice: number
  depositAmount: number
  startDate: string
  endDate: string
  businessLine: string
  note?: string | null
  status: LeaseApplicationStatus
  reviewNote?: string | null
  reviewedByName?: string | null
  reviewedAt?: string | null
  depositPaymentId?: number | null
  depositPaymentStatus?: PaymentStatus | null
  depositDueAt?: string | null
  depositPaidAt?: string | null
  depositPaymentMethod?: PaymentMethod | null
  depositTransactionCode?: string | null
  createdAt: string
  updatedAt: string
}

export interface LeaseApplicationCreatePayload {
  stallId: number
  startDate: string
  endDate: string
  businessLine: string
  note?: string
}

export interface LeaseApplicationReviewPayload {
  status: LeaseApplicationStatus
  reviewNote?: string
}

export interface MockDepositPaymentPayload {
  payerName?: string
  note?: string
}

export interface MockRentPaymentPayload {
  payerName?: string
  note?: string
}

export interface VnPayCreatePayload {
  bankCode?: string
  locale?: 'vn' | 'en'
}

export interface VnPayPaymentResponse {
  paymentUrl: string
  transactionReference: string
  expiresAt: string
  sandbox: boolean
  message: string
}

export type ContractStatus = 'DRAFT' | 'ACTIVE' | 'EXPIRED' | 'TERMINATED'

export interface LeaseContract {
  id: number
  leaseApplicationId: number
  tenantProfileId: number
  tenantDisplayName: string
  tenantEmail: string
  stallId: number
  stallCode: string
  stallName: string
  areaName: string
  contractNumber: string
  status: ContractStatus
  startDate: string
  endDate: string
  depositAmount: number
  monthlyRent: number
  terms?: string | null
  createdByName: string
  activatedAt?: string | null
  terminatedAt?: string | null
  terminationReason?: string | null
  terminatedByName?: string | null
  daysUntilEnd: number
  expiringSoon: boolean
  createdAt: string
  updatedAt: string
}

export interface LeaseContractCreatePayload {
  terms?: string
}

export interface LeaseContractRenewPayload {
  newEndDate: string
  monthlyRent?: number
  terms?: string
}

export interface LeaseContractTerminatePayload {
  reason: string
}

export interface RentInvoice {
  id: number
  leaseApplicationId: number
  leaseContractId: number
  contractNumber: string
  tenantProfileId: number
  tenantDisplayName: string
  tenantEmail: string
  stallId: number
  stallCode: string
  stallName: string
  areaName: string
  type: PaymentType
  status: PaymentStatus
  amount: number
  billingPeriod: string
  dueAt?: string | null
  paidAt?: string | null
  paymentMethod?: PaymentMethod | null
  transactionCode?: string | null
  cancelledAt?: string | null
  cancellationReason?: string | null
  note?: string | null
  createdAt: string
  updatedAt: string
}

export interface RentInvoiceCreatePayload {
  billingPeriod?: string
  dueDate?: string
  note?: string
}

export interface RentInvoiceCancelPayload {
  reason: string
}

export type SupportCategory = 'BILLING' | 'CONTRACT' | 'STALL' | 'PROFILE' | 'TECHNICAL' | 'OTHER'

export type SupportPriority = 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT'

export type SupportStatus = 'OPEN' | 'IN_PROGRESS' | 'WAITING_TENANT' | 'RESOLVED' | 'CLOSED'

export interface SupportRequest {
  id: number
  tenantProfileId: number
  tenantDisplayName: string
  tenantEmail: string
  category: SupportCategory
  priority: SupportPriority
  status: SupportStatus
  subject: string
  description: string
  staffNote?: string | null
  assignedToName?: string | null
  resolvedAt?: string | null
  createdAt: string
  updatedAt: string
}

export interface SupportRequestCreatePayload {
  category: SupportCategory
  priority: SupportPriority
  subject: string
  description: string
}

export interface SupportRequestUpdatePayload {
  status: SupportStatus
  priority: SupportPriority
  staffNote?: string
}

export interface MonthlyRevenueSummary {
  billingPeriod: string
  invoiceCount: number
  paidInvoices: number
  unpaidInvoices: number
  overdueInvoices: number
  billedAmount: number
  paidAmount: number
  outstandingAmount: number
}

export interface RevenueReport {
  fromPeriod: string
  toPeriod: string
  invoiceCount: number
  paidInvoices: number
  unpaidInvoices: number
  overdueInvoices: number
  billedAmount: number
  paidAmount: number
  outstandingAmount: number
  collectionRate: number
  months: MonthlyRevenueSummary[]
}

export type AppNotificationType = 'CONTRACT_EXPIRING' | 'CONTRACT_EXPIRED' | 'RENT_DUE_SOON' | 'RENT_OVERDUE'

export type AppNotificationSeverity = 'INFO' | 'WARNING' | 'DANGER'

export interface AppNotification {
  id: number
  type: AppNotificationType
  severity: AppNotificationSeverity
  title: string
  message: string
  actionUrl?: string | null
  unread: boolean
  readAt?: string | null
  createdAt: string
}

export type AdminTaskType =
  | 'LEASE_APPLICATION_REVIEW'
  | 'DEPOSIT_FOLLOW_UP'
  | 'CONTRACT_EXPIRING'
  | 'CONTRACT_EXPIRED'
  | 'RENT_DUE_SOON'
  | 'RENT_OVERDUE'

export type AdminTaskPriority = 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT'

export interface AdminTask {
  id: string
  type: AdminTaskType
  priority: AdminTaskPriority
  title: string
  description: string
  relatedCode?: string | null
  tenantName?: string | null
  amount?: number | null
  dueAt?: string | null
  actionUrl?: string | null
  createdAt: string
}

export interface TenantDashboardSummary {
  profile: TenantProfile
  documentCount: number
  activeContracts: number
  expiringContracts: number
  pendingApplications: number
  depositPendingApplications: number
  unpaidInvoices: number
  overdueInvoices: number
  unpaidAmount: number
  overdueAmount: number
  monthlyRentTotal: number
  unreadNotifications: number
  currentContract?: LeaseContract | null
  nextInvoice?: RentInvoice | null
  actions: TenantDashboardAction[]
}
