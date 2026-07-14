import axios from 'axios'
import type {
  AdminTask,
  AdminTenantDocument,
  AdminTenantProfile,
  Area,
  AppNotification,
  AuthResponse,
  ContractStatus,
  DashboardSummary,
  ForgotPasswordResponse,
  LeaseApplication,
  LeaseApplicationCreatePayload,
  LeaseApplicationReviewPayload,
  LeaseApplicationStatus,
  LeaseContract,
  LeaseContractCreatePayload,
  LeaseContractRenewPayload,
  MockDepositPaymentPayload,
  MockRentPaymentPayload,
  PaymentStatus,
  RentInvoice,
  RentInvoiceCreatePayload,
  RevenueReport,
  Stall,
  StallMatchRequest,
  StallRecommendation,
  StallStatus,
  StallType,
  TenantDocument,
  TenantDashboardSummary,
  TenantDocumentType,
  TenantProfile,
  TenantProfileUpdatePayload,
  TenantVerificationStatus,
  TenantVerificationUpdatePayload,
  UserProfile,
} from '../types'
import { getAccessToken } from './session'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080/api',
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

export async function getAreas() {
  const response = await api.get<Area[]>('/public/areas')
  return response.data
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

export async function getStall(id: number) {
  const response = await api.get<Stall>(`/public/stalls/${id}`)
  return response.data
}

export async function getStallRecommendations(payload: StallMatchRequest) {
  const response = await api.post<StallRecommendation[]>('/public/stalls/recommendations', payload)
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

export async function loginUser(payload: LoginPayload) {
  const response = await api.post<AuthResponse>('/auth/login', payload)
  return response.data
}

export async function registerUser(payload: RegisterPayload) {
  const response = await api.post<AuthResponse>('/auth/register', payload)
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
    return error.response?.data?.message ?? error.response?.data?.detail ?? error.response?.data?.error ?? fallback
  }
  return fallback
}
