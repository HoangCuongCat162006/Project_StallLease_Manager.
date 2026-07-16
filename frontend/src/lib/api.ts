import axios from 'axios'
import type {
  AdminTask,
  AdminTenantDocument,
  AdminTenantProfile,
  AdminUser,
  Area,
  AppNotification,
  AuthResponse,
  ChatbotMessageResponse,
  ContractStatus,
  DashboardSummary,
  EmailVerificationChallengeResponse,
  ForgotPasswordResponse,
  LeaseApplication,
  LeaseApplicationCreatePayload,
  LeaseApplicationReviewPayload,
  LeaseApplicationStatus,
  LeaseContract,
  LeaseContractCreatePayload,
  LeaseContractRenewPayload,
  LeaseContractTerminatePayload,
  MockDepositPaymentPayload,
  MockRentPaymentPayload,
  PaymentStatus,
  PublicInquiryStatus,
  PublicLeaseInquiry,
  RentInvoice,
  RentInvoiceCreatePayload,
  RentInvoiceCancelPayload,
  RevenueReport,
  Stall,
  StallMatchRequest,
  StallRecommendation,
  StallStatus,
  StallType,
  SupportCategory,
  SupportPriority,
  SupportRequest,
  SupportRequestCreatePayload,
  SupportRequestUpdatePayload,
  SupportStatus,
  SystemSetting,
  TenantDocument,
  TenantDashboardSummary,
  TenantDocumentType,
  TenantProfile,
  TenantProfileUpdatePayload,
  TenantVerificationStatus,
  TenantVerificationUpdatePayload,
  UserProfile,
  UserRole,
  VnPayCreatePayload,
  VnPayPaymentResponse,
} from '../types'
import { getAccessToken } from './session'

const api = axios.create({
  // Local development goes through Vite's proxy so every browser host uses
  // the same working API route without depending on CORS.
  baseURL: import.meta.env.VITE_API_BASE_URL ?? '/api',
  timeout: 10000,
})

api.interceptors.request.use((config) => {
  const token = getAccessToken()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

export interface StallFilters {
  areaId?: number
  status?: StallStatus
  type?: StallType
  search?: string
}

export interface AreaUpsertPayload {
  code: string
  name: string
  description?: string
  floorLabel?: string
  displayOrder: number
}

export interface StallUpsertPayload {
  areaId: number
  code: string
  name: string
  type: StallType
  sizeM2: number
  monthlyPrice: number
  depositAmount: number
  status: StallStatus
  description?: string
  imageUrl?: string
  gridRow: number
  gridCol: number
}

export interface PublicLeaseInquiryPayload {
  stallId?: number
  fullName: string
  email: string
  phone: string
  businessLine: string
  desiredStartDate?: string
  message?: string
}

export interface AdminUserCreatePayload {
  fullName: string
  email: string
  phone?: string
  password: string
  role: UserRole
  enabled: boolean
  emailVerified: boolean
}

export interface AdminUserUpdatePayload {
  fullName: string
  phone?: string
  role: UserRole
  enabled: boolean
  emailVerified: boolean
}

export async function getAreas() {
  const response = await api.get<Area[]>('/public/areas')
  return response.data
}

export async function createArea(payload: AreaUpsertPayload) {
  const response = await api.post<Area>('/admin/areas', payload)
  return response.data
}

export async function updateArea(id: number, payload: AreaUpsertPayload) {
  const response = await api.put<Area>(`/admin/areas/${id}`, payload)
  return response.data
}

export async function deleteArea(id: number) {
  await api.delete(`/admin/areas/${id}`)
}

export async function getStalls(filters: StallFilters = {}) {
  const response = await api.get<Stall[]>('/public/stalls', {
    params: filters,
  })
  return response.data
}

export async function getAdminStalls(filters: StallFilters = {}) {
  const response = await api.get<Stall[]>('/admin/stalls', {
    params: filters,
  })
  return response.data
}

export async function createStall(payload: StallUpsertPayload) {
  const response = await api.post<Stall>('/admin/stalls', payload)
  return response.data
}

export async function updateStall(id: number, payload: StallUpsertPayload) {
  const response = await api.put<Stall>(`/admin/stalls/${id}`, payload)
  return response.data
}

export async function deleteStall(id: number) {
  await api.delete(`/admin/stalls/${id}`)
}

export async function getStall(id: number) {
  const response = await api.get<Stall>(`/public/stalls/${id}`)
  return response.data
}

export async function getStallRecommendations(payload: StallMatchRequest) {
  const response = await api.post<StallRecommendation[]>('/public/stalls/recommendations', payload)
  return response.data
}

export async function createPublicLeaseInquiry(payload: PublicLeaseInquiryPayload) {
  const response = await api.post<PublicLeaseInquiry>('/public/lease-inquiries', payload)
  return response.data
}

export async function sendChatbotMessage(message: string) {
  const response = await api.post<ChatbotMessageResponse>('/public/chatbot/messages', { message })
  return response.data
}

export async function getAdminPublicInquiries(status?: PublicInquiryStatus) {
  const response = await api.get<PublicLeaseInquiry[]>('/admin/public-inquiries', { params: { status } })
  return response.data
}

export async function updateAdminPublicInquiry(
  id: number,
  payload: { status: PublicInquiryStatus; staffNote?: string },
) {
  const response = await api.patch<PublicLeaseInquiry>(`/admin/public-inquiries/${id}`, payload)
  return response.data
}

export async function getAdminUsers(filters: { role?: UserRole; enabled?: boolean; search?: string } = {}) {
  const response = await api.get<AdminUser[]>('/admin/users', { params: filters })
  return response.data
}

export async function createAdminUser(payload: AdminUserCreatePayload) {
  const response = await api.post<AdminUser>('/admin/users', payload)
  return response.data
}

export async function updateAdminUser(id: number, payload: AdminUserUpdatePayload) {
  const response = await api.put<AdminUser>(`/admin/users/${id}`, payload)
  return response.data
}

export async function getSystemSettings() {
  const response = await api.get<SystemSetting[]>('/admin/settings')
  return response.data
}

export async function updateSystemSetting(key: string, value: string) {
  const response = await api.put<SystemSetting>(`/admin/settings/${encodeURIComponent(key)}`, { value })
  return response.data
}

export async function getDashboardSummary() {
  const response = await api.get<DashboardSummary>('/admin/dashboard/summary')
  return response.data
}

export async function getAdminTasks(filters: { type?: AdminTask['type']; priority?: AdminTask['priority'] } = {}) {
  const response = await api.get<AdminTask[]>('/admin/tasks', {
    params: filters,
  })
  return response.data
}

export async function exportAdminTasksCsv(filters: { type?: AdminTask['type']; priority?: AdminTask['priority'] } = {}) {
  const response = await api.get<Blob>('/admin/tasks/export.csv', {
    params: filters,
    responseType: 'blob',
  })
  return response.data
}

export async function getAdminTenants(filters: { status?: TenantVerificationStatus; search?: string } = {}) {
  const response = await api.get<AdminTenantProfile[]>('/admin/tenants', {
    params: filters,
  })
  return response.data
}

export async function getAdminTenantDocuments(profileId: number) {
  const response = await api.get<AdminTenantDocument[]>(`/admin/tenants/${profileId}/documents`)
  return response.data
}

export async function updateAdminTenantVerification(profileId: number, payload: TenantVerificationUpdatePayload) {
  const response = await api.patch<AdminTenantProfile>(`/admin/tenants/${profileId}/verification`, payload)
  return response.data
}

export async function downloadAdminTenantDocument(profileId: number, documentId: number) {
  const response = await api.get<Blob>(`/admin/tenants/${profileId}/documents/${documentId}/download`, {
    responseType: 'blob',
  })
  return response.data
}

export async function updateStallStatus(id: number, status: StallStatus) {
  const response = await api.patch<Stall>(`/admin/stalls/${id}/status`, { status })
  return response.data
}

export interface LoginPayload {
  email: string
  password: string
}

export interface RegisterPayload {
  fullName: string
  email: string
  phone?: string
  password: string
}

export interface ForgotPasswordPayload {
  email: string
}

export interface ResetPasswordPayload {
  email: string
  otp: string
  newPassword: string
}

export interface EmailVerificationPayload {
  email: string
  otp: string
}

export interface ResendEmailVerificationPayload {
  email: string
}

export async function loginUser(payload: LoginPayload) {
  const response = await api.post<AuthResponse>('/auth/login', payload)
  return response.data
}

export async function registerUser(payload: RegisterPayload) {
  const response = await api.post<EmailVerificationChallengeResponse>('/auth/register', payload)
  return response.data
}

export async function verifyEmailUser(payload: EmailVerificationPayload) {
  const response = await api.post<AuthResponse>('/auth/verify-email', payload)
  return response.data
}

export async function resendEmailVerification(payload: ResendEmailVerificationPayload) {
  const response = await api.post<EmailVerificationChallengeResponse>('/auth/resend-verification', payload)
  return response.data
}

export async function getCurrentUser() {
  const response = await api.get<UserProfile>('/auth/me')
  return response.data
}

export async function forgotPassword(payload: ForgotPasswordPayload) {
  const response = await api.post<ForgotPasswordResponse>('/auth/forgot-password', payload)
  return response.data
}

export async function resetPassword(payload: ResetPasswordPayload) {
  const response = await api.post<{ message: string }>('/auth/reset-password', payload)
  return response.data
}

export async function getTenantProfile() {
  const response = await api.get<TenantProfile>('/tenant/profile')
  return response.data
}

export async function getTenantDashboardSummary() {
  const response = await api.get<TenantDashboardSummary>('/tenant/dashboard/summary')
  return response.data
}

export async function updateTenantProfile(payload: TenantProfileUpdatePayload) {
  const response = await api.put<TenantProfile>('/tenant/profile', payload)
  return response.data
}

export async function getTenantDocuments() {
  const response = await api.get<TenantDocument[]>('/tenant/documents')
  return response.data
}

export async function downloadTenantDocument(id: number) {
  const response = await api.get<Blob>(`/tenant/documents/${id}/download`, {
    responseType: 'blob',
  })
  return response.data
}

export async function uploadTenantDocument(documentType: TenantDocumentType, file: File) {
  const formData = new FormData()
  formData.append('documentType', documentType)
  formData.append('file', file)
  const response = await api.post<TenantDocument>('/tenant/documents', formData)
  return response.data
}

export async function getMyLeaseApplications() {
  const response = await api.get<LeaseApplication[]>('/tenant/applications')
  return response.data
}

export async function createLeaseApplication(payload: LeaseApplicationCreatePayload) {
  const response = await api.post<LeaseApplication>('/tenant/applications', payload)
  return response.data
}

export async function getAdminLeaseApplications(status?: LeaseApplicationStatus) {
  const response = await api.get<LeaseApplication[]>('/admin/applications', {
    params: { status },
  })
  return response.data
}

export async function reviewLeaseApplication(id: number, payload: LeaseApplicationReviewPayload) {
  const response = await api.patch<LeaseApplication>(`/admin/applications/${id}/review`, payload)
  return response.data
}

export async function payLeaseApplicationDeposit(id: number, payload: MockDepositPaymentPayload) {
  const response = await api.post<LeaseApplication>(`/tenant/applications/${id}/deposit/mock-pay`, payload)
  return response.data
}

export async function createVnPayDepositPayment(id: number, payload: VnPayCreatePayload = { locale: 'vn' }) {
  const response = await api.post<VnPayPaymentResponse>(`/tenant/applications/${id}/deposit/vnpay`, payload)
  return response.data
}

export async function getAdminLeaseContracts(filters: { status?: ContractStatus; expiringWithinDays?: number } = {}) {
  const response = await api.get<LeaseContract[]>('/admin/contracts', {
    params: filters,
  })
  return response.data
}

export async function createLeaseContractFromApplication(applicationId: number, payload: LeaseContractCreatePayload) {
  const response = await api.post<LeaseContract>(`/admin/contracts/from-application/${applicationId}`, payload)
  return response.data
}

export async function renewLeaseContract(id: number, payload: LeaseContractRenewPayload) {
  const response = await api.patch<LeaseContract>(`/admin/contracts/${id}/renew`, payload)
  return response.data
}

export async function terminateLeaseContract(id: number, payload: LeaseContractTerminatePayload) {
  const response = await api.patch<LeaseContract>(`/admin/contracts/${id}/terminate`, payload)
  return response.data
}

export async function getMyLeaseContracts() {
  const response = await api.get<LeaseContract[]>('/tenant/contracts')
  return response.data
}

export async function downloadMyLeaseContract(id: number) {
  const response = await api.get<Blob>(`/tenant/contracts/${id}/download`, {
    responseType: 'blob',
  })
  return response.data
}

export async function getAdminRentInvoices(filters: { status?: PaymentStatus; billingPeriod?: string } = {}) {
  const response = await api.get<RentInvoice[]>('/admin/rent-invoices', {
    params: filters,
  })
  return response.data
}

export async function exportAdminRentInvoicesCsv(filters: { status?: PaymentStatus; billingPeriod?: string } = {}) {
  const response = await api.get<Blob>('/admin/rent-invoices/export.csv', {
    params: filters,
    responseType: 'blob',
  })
  return response.data
}

export async function getRevenueReport(filters: { from?: string; to?: string } = {}) {
  const response = await api.get<RevenueReport>('/admin/reports/revenue', {
    params: filters,
  })
  return response.data
}

export async function createRentInvoiceForContract(contractId: number, payload: RentInvoiceCreatePayload) {
  const response = await api.post<RentInvoice>(`/admin/rent-invoices/contracts/${contractId}`, payload)
  return response.data
}

export async function cancelRentInvoice(id: number, payload: RentInvoiceCancelPayload) {
  const response = await api.patch<RentInvoice>(`/admin/rent-invoices/${id}/cancel`, payload)
  return response.data
}

export async function generateCurrentMonthRentInvoices() {
  const response = await api.post<RentInvoice[]>('/admin/rent-invoices/generate-current-month')
  return response.data
}

export async function getMyRentInvoices() {
  const response = await api.get<RentInvoice[]>('/tenant/rent-invoices')
  return response.data
}

export async function payRentInvoice(id: number, payload: MockRentPaymentPayload) {
  const response = await api.post<RentInvoice>(`/tenant/rent-invoices/${id}/mock-pay`, payload)
  return response.data
}

export async function createVnPayRentPayment(id: number, payload: VnPayCreatePayload = { locale: 'vn' }) {
  const response = await api.post<VnPayPaymentResponse>(`/tenant/rent-invoices/${id}/vnpay`, payload)
  return response.data
}

export async function downloadMyRentInvoice(id: number) {
  const response = await api.get<Blob>(`/tenant/rent-invoices/${id}/download`, {
    responseType: 'blob',
  })
  return response.data
}

export async function getMySupportRequests() {
  const response = await api.get<SupportRequest[]>('/tenant/support-requests')
  return response.data
}

export async function createSupportRequest(payload: SupportRequestCreatePayload) {
  const response = await api.post<SupportRequest>('/tenant/support-requests', payload)
  return response.data
}

export async function getAdminSupportRequests(
  filters: { status?: SupportStatus; category?: SupportCategory; priority?: SupportPriority } = {},
) {
  const response = await api.get<SupportRequest[]>('/admin/support-requests', { params: filters })
  return response.data
}

export async function updateAdminSupportRequest(id: number, payload: SupportRequestUpdatePayload) {
  const response = await api.patch<SupportRequest>(`/admin/support-requests/${id}`, payload)
  return response.data
}

export async function getNotifications() {
  const response = await api.get<AppNotification[]>('/notifications')
  return response.data
}

export async function getUnreadNotificationCount() {
  const response = await api.get<{ unreadCount: number }>('/notifications/unread-count')
  return response.data.unreadCount
}

export async function markNotificationRead(id: number) {
  const response = await api.patch<AppNotification>(`/notifications/${id}/read`)
  return response.data
}

export async function markAllNotificationsRead() {
  const response = await api.patch<AppNotification[]>('/notifications/read-all')
  return response.data
}

export function apiErrorMessage(error: unknown, fallback: string) {
  if (axios.isAxiosError<{ message?: string; error?: string; detail?: string }>(error)) {
    const serverMessage = error.response?.data?.message ?? error.response?.data?.detail ?? error.response?.data?.error
    if (serverMessage) {
      return serverMessage
    }
    if (error.code === 'ECONNABORTED') {
      return 'Backend phản hồi quá chậm. Vui lòng thử lại.'
    }
    if (!error.response) {
      return 'Không kết nối được backend. Hãy kiểm tra backend đang chạy ở cổng 8080.'
    }
  }
  return fallback
}
