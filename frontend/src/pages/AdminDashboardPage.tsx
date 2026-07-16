import {
  AlertTriangle,
  Bell,
  Banknote,
  BarChart3,
  Building2,
  CalendarDays,
  CheckCircle2,
  ClipboardCheck,
  ClipboardList,
  CreditCard,
  FileSignature,
  Info,
  LayoutDashboard,
  LogOut,
  Download,
  Map,
  MapPin,
  Menu,
  FileText,
  Headphones,
  PlusCircle,
  RefreshCw,
  ReceiptText,
  Search,
  Settings,
  Store,
  Users,
  WalletCards,
  X,
  XCircle,
} from 'lucide-react'
import { useEffect, useMemo, useState } from 'react'
import type { FormEvent, ReactNode } from 'react'
import { useNavigate } from 'react-router-dom'
import { Bar, BarChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import { useAuth } from '../auth/useAuth'
import { FilterSelect } from '../components/FilterSelect'
import { StatusBadge } from '../components/StatusBadge'
import {
  apiErrorMessage,
  cancelRentInvoice,
  createLeaseContractFromApplication,
  createRentInvoiceForContract,
  downloadAdminTenantDocument,
  exportAdminRentInvoicesCsv,
  exportAdminTasksCsv,
  generateCurrentMonthRentInvoices,
  getAdminLeaseApplications,
  getAdminLeaseContracts,
  getAdminRentInvoices,
  getAdminStalls,
  getAdminTasks,
  getAdminTenantDocuments,
  getAdminTenants,
  getAreas,
  getDashboardSummary,
  getNotifications,
  getRevenueReport,
  markAllNotificationsRead,
  markNotificationRead,
  renewLeaseContract,
  reviewLeaseApplication,
  terminateLeaseContract,
  updateAdminTenantVerification,
  updateStallStatus,
} from '../lib/api'
import {
  contractStatusLabel,
  documentTypeLabel,
  formatFileSize,
  formatCompactVnd,
  formatVnd,
  leaseApplicationStatusLabel,
  paymentMethodLabel,
  paymentStatusLabel,
  roleLabel,
  statusLabel,
  tenantTypeLabel,
  typeLabel,
  verificationStatusLabel,
} from '../lib/format'
import type {
  AdminTask,
  AdminTenantDocument,
  AdminTenantProfile,
  Area,
  AppNotification,
  ContractStatus,
  DashboardSummary,
  LeaseApplication,
  LeaseApplicationStatus,
  LeaseContract,
  PaymentStatus,
  RentInvoice,
  RevenueReport,
  Stall,
  StallStatus,
  StallType,
  TenantVerificationStatus,
} from '../types'

type AdminView = 'dashboard' | 'tasks' | 'floor' | 'stalls' | 'tenants' | 'applications' | 'contracts' | 'invoices' | 'reports'
type StatusFilter = StallStatus | 'ALL'
type TypeFilter = StallType | 'ALL'
type TenantStatusFilter = TenantVerificationStatus | 'ALL'
type ApplicationStatusFilter = LeaseApplicationStatus | 'ALL'
type ContractStatusFilter = ContractStatus | 'ALL'
type ContractExpiryFilter = 'ALL' | 'EXPIRING_30' | 'EXPIRED'
type PaymentStatusFilter = PaymentStatus | 'ALL'
type TaskTypeFilter = AdminTask['type'] | 'ALL'
type TaskPriorityFilter = AdminTask['priority'] | 'ALL'

const navItems: Array<{ label: string; icon: typeof LayoutDashboard; view: AdminView }> = [
  { label: 'Dashboard', icon: LayoutDashboard, view: 'dashboard' },
  { label: 'Việc cần làm', icon: ClipboardCheck, view: 'tasks' },
  { label: 'Sơ đồ mặt bằng', icon: Map, view: 'floor' },
  { label: 'Gian hàng', icon: Store, view: 'stalls' },
  { label: 'Khách thuê', icon: Users, view: 'tenants' },
  { label: 'Đơn thuê', icon: ClipboardList, view: 'applications' },
  { label: 'Hợp đồng', icon: FileSignature, view: 'contracts' },
  { label: 'Công nợ', icon: CreditCard, view: 'invoices' },
  { label: 'Báo cáo', icon: BarChart3, view: 'reports' },
]

const statusOptions: Array<{ value: StallStatus; label: string }> = [
  { value: 'AVAILABLE', label: 'Sẵn sàng' },
  { value: 'RESERVED', label: 'Đang giữ chỗ' },
  { value: 'OCCUPIED', label: 'Đang thuê' },
  { value: 'MAINTENANCE', label: 'Bảo trì' },
]

const statusFilterOptions: Array<{ value: StatusFilter; label: string }> = [
  { value: 'ALL', label: 'Tất cả trạng thái' },
  ...statusOptions,
]

const typeFilterOptions: Array<{ value: TypeFilter; label: string }> = [
  { value: 'ALL', label: 'Tất cả loại gian' },
  { value: 'FOOD_COURT', label: 'Food court' },
  { value: 'KIOSK', label: 'Kiosk dịch vụ' },
  { value: 'SOUVENIR', label: 'Lưu niệm' },
  { value: 'RETAIL', label: 'Bán lẻ' },
]

const applicationStatusOptions: Array<{ value: ApplicationStatusFilter; label: string }> = [
  { value: 'ALL', label: 'Tất cả đơn thuê' },
  { value: 'PENDING', label: 'Chờ duyệt' },
  { value: 'NEED_MORE_INFO', label: 'Cần bổ sung' },
  { value: 'APPROVED', label: 'Đã duyệt' },
  { value: 'REJECTED', label: 'Từ chối' },
  { value: 'DEPOSIT_PENDING', label: 'Chờ đặt cọc' },
  { value: 'DEPOSIT_PAID', label: 'Đã đặt cọc' },
]

const tenantStatusOptions: Array<{ value: TenantStatusFilter; label: string }> = [
  { value: 'ALL', label: 'Tất cả hồ sơ' },
  { value: 'DRAFT', label: 'Bản nháp' },
  { value: 'PENDING_REVIEW', label: 'Chờ duyệt' },
  { value: 'VERIFIED', label: 'Đã xác minh' },
  { value: 'NEED_MORE_INFO', label: 'Cần bổ sung' },
  { value: 'REJECTED', label: 'Từ chối' },
]

const contractStatusOptions: Array<{ value: ContractStatusFilter; label: string }> = [
  { value: 'ALL', label: 'Tất cả hợp đồng' },
  { value: 'DRAFT', label: 'Bản nháp' },
  { value: 'ACTIVE', label: 'Đang hiệu lực' },
  { value: 'EXPIRED', label: 'Hết hạn' },
  { value: 'TERMINATED', label: 'Đã chấm dứt' },
]

const contractExpiryOptions: Array<{ value: ContractExpiryFilter; label: string }> = [
  { value: 'ALL', label: 'Tất cả thời hạn' },
  { value: 'EXPIRING_30', label: 'Sắp hết hạn 30 ngày' },
  { value: 'EXPIRED', label: 'Đã hết hạn' },
]

const invoiceStatusOptions: Array<{ value: PaymentStatusFilter; label: string }> = [
  { value: 'ALL', label: 'Tất cả hóa đơn' },
  { value: 'UNPAID', label: 'Chưa thanh toán' },
  { value: 'OVERDUE', label: 'Quá hạn' },
  { value: 'PAID', label: 'Đã thanh toán' },
  { value: 'CANCELLED', label: 'Đã hủy' },
]

const taskTypeOptions: Array<{ value: TaskTypeFilter; label: string }> = [
  { value: 'ALL', label: 'Tất cả loại việc' },
  { value: 'LEASE_APPLICATION_REVIEW', label: 'Duyệt đơn thuê' },
  { value: 'DEPOSIT_FOLLOW_UP', label: 'Nhắc đặt cọc' },
  { value: 'CONTRACT_EXPIRING', label: 'Hợp đồng sắp hết hạn' },
  { value: 'CONTRACT_EXPIRED', label: 'Hợp đồng hết hạn' },
  { value: 'RENT_DUE_SOON', label: 'Hóa đơn sắp đến hạn' },
  { value: 'RENT_OVERDUE', label: 'Hóa đơn quá hạn' },
]

const taskPriorityOptions: Array<{ value: TaskPriorityFilter; label: string }> = [
  { value: 'ALL', label: 'Tất cả ưu tiên' },
  { value: 'URGENT', label: 'Khẩn cấp' },
  { value: 'HIGH', label: 'Cao' },
  { value: 'MEDIUM', label: 'Trung bình' },
  { value: 'LOW', label: 'Thấp' },
]

const dateFormatter = new Intl.DateTimeFormat('vi-VN')
const dateTimeFormatter = new Intl.DateTimeFormat('vi-VN', {
  dateStyle: 'short',
  timeStyle: 'short',
})

export function AdminDashboardPage() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const [activeView, setActiveView] = useState<AdminView>('dashboard')
  const [areas, setAreas] = useState<Area[]>([])
  const [summary, setSummary] = useState<DashboardSummary | null>(null)
  const [stalls, setStalls] = useState<Stall[]>([])
  const [applications, setApplications] = useState<LeaseApplication[]>([])
  const [contracts, setContracts] = useState<LeaseContract[]>([])
  const [rentInvoices, setRentInvoices] = useState<RentInvoice[]>([])
  const [adminTasks, setAdminTasks] = useState<AdminTask[]>([])
  const [tenantProfiles, setTenantProfiles] = useState<AdminTenantProfile[]>([])
  const [tenantDocuments, setTenantDocuments] = useState<AdminTenantDocument[]>([])
  const [revenueReport, setRevenueReport] = useState<RevenueReport | null>(null)
  const [notifications, setNotifications] = useState<AppNotification[]>([])
  const [notificationsOpen, setNotificationsOpen] = useState(false)
  const [mobileNavOpen, setMobileNavOpen] = useState(false)
  const [loadingNotifications, setLoadingNotifications] = useState(false)
  const [areaId, setAreaId] = useState('ALL')
  const [status, setStatus] = useState<StatusFilter>('ALL')
  const [type, setType] = useState<TypeFilter>('ALL')
  const [tenantStatus, setTenantStatus] = useState<TenantStatusFilter>('ALL')
  const [tenantSearch, setTenantSearch] = useState('')
  const [applicationStatus, setApplicationStatus] = useState<ApplicationStatusFilter>('ALL')
  const [contractStatus, setContractStatus] = useState<ContractStatusFilter>('ALL')
  const [contractExpiry, setContractExpiry] = useState<ContractExpiryFilter>('ALL')
  const [taskType, setTaskType] = useState<TaskTypeFilter>('ALL')
  const [taskPriority, setTaskPriority] = useState<TaskPriorityFilter>('ALL')
  const [invoiceStatus, setInvoiceStatus] = useState<PaymentStatusFilter>('ALL')
  const [invoicePeriod, setInvoicePeriod] = useState('')
  const [reportFromPeriod, setReportFromPeriod] = useState(() => periodMonthsAgo(5))
  const [reportToPeriod, setReportToPeriod] = useState(() => currentBillingPeriod())
  const [search, setSearch] = useState('')
  const [selectedStallId, setSelectedStallId] = useState<number | null>(null)
  const [selectedTenantId, setSelectedTenantId] = useState<number | null>(null)
  const [selectedApplicationId, setSelectedApplicationId] = useState<number | null>(null)
  const [reviewNote, setReviewNote] = useState('')
  const [tenantReviewNote, setTenantReviewNote] = useState('')
  const [savingId, setSavingId] = useState<number | null>(null)
  const [reviewingId, setReviewingId] = useState<number | null>(null)
  const [updatingTenantId, setUpdatingTenantId] = useState<number | null>(null)
  const [creatingContractId, setCreatingContractId] = useState<number | null>(null)
  const [creatingInvoiceContractId, setCreatingInvoiceContractId] = useState<number | null>(null)
  const [renewingContractId, setRenewingContractId] = useState<number | null>(null)
  const [terminatingContractId, setTerminatingContractId] = useState<number | null>(null)
  const [cancellingInvoiceId, setCancellingInvoiceId] = useState<number | null>(null)
  const [renewingContract, setRenewingContract] = useState<LeaseContract | null>(null)
  const [renewEndDate, setRenewEndDate] = useState('')
  const [renewMonthlyRent, setRenewMonthlyRent] = useState('')
  const [renewTerms, setRenewTerms] = useState('')
  const [generatingInvoices, setGeneratingInvoices] = useState(false)
  const [exportingInvoices, setExportingInvoices] = useState(false)
  const [exportingTasks, setExportingTasks] = useState(false)
  const [loadingTenantDocuments, setLoadingTenantDocuments] = useState(false)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')
  const unreadNotifications = notifications.filter((notification) => notification.unread).length
  const urgentTasks = adminTasks.filter((task) => task.priority === 'URGENT' || task.priority === 'HIGH').length

  useEffect(() => {
    if (!mobileNavOpen) {
      return
    }

    function handleEscape(event: KeyboardEvent) {
      if (event.key === 'Escape') {
        setMobileNavOpen(false)
      }
    }

    window.addEventListener('keydown', handleEscape)
    return () => window.removeEventListener('keydown', handleEscape)
  }, [mobileNavOpen])

  const filters = useMemo(
    () => ({
      areaId: areaId === 'ALL' ? undefined : Number(areaId),
      status: status === 'ALL' ? undefined : status,
      type: type === 'ALL' ? undefined : type,
      search: search.trim() || undefined,
    }),
    [areaId, search, status, type],
  )

  const applicationStatusFilter = useMemo(() => {
    return applicationStatus === 'ALL' ? undefined : applicationStatus
  }, [applicationStatus])

  const tenantFilters = useMemo(
    () => ({
      status: tenantStatus === 'ALL' ? undefined : tenantStatus,
      search: tenantSearch.trim() || undefined,
    }),
    [tenantSearch, tenantStatus],
  )

  const contractStatusFilter = useMemo(() => {
    return contractStatus === 'ALL' ? undefined : contractStatus
  }, [contractStatus])

  const contractFilters = useMemo(() => {
    if (contractExpiry === 'EXPIRING_30') {
      return { expiringWithinDays: 30 }
    }
    if (contractExpiry === 'EXPIRED') {
      return { status: 'EXPIRED' as ContractStatus }
    }
    return { status: contractStatusFilter }
  }, [contractExpiry, contractStatusFilter])

  const invoiceStatusFilter = useMemo(() => {
    return invoiceStatus === 'ALL' ? undefined : invoiceStatus
  }, [invoiceStatus])

  const invoiceFilters = useMemo(
    () => ({
      status: invoiceStatusFilter,
      billingPeriod: invoicePeriod.trim() || undefined,
    }),
    [invoicePeriod, invoiceStatusFilter],
  )

  const taskFilters = useMemo(
    () => ({
      type: taskType === 'ALL' ? undefined : taskType,
      priority: taskPriority === 'ALL' ? undefined : taskPriority,
    }),
    [taskPriority, taskType],
  )

  const reportFilters = useMemo(
    () => ({
      from: reportFromPeriod || undefined,
      to: reportToPeriod || undefined,
    }),
    [reportFromPeriod, reportToPeriod],
  )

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
          setError('Không tải được danh sách khu.')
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

    async function loadNotifications() {
      setLoadingNotifications(true)
      try {
        const data = await getNotifications()
        if (active) {
          setNotifications(data)
        }
      } catch {
        if (active) {
          setNotifications([])
        }
      } finally {
        if (active) {
          setLoadingNotifications(false)
        }
      }
    }

    loadNotifications()

    return () => {
      active = false
    }
  }, [])

  useEffect(() => {
    let active = true

    async function loadAdminData() {
      setLoading(true)
      setError('')

      try {
        const [summaryData, stallData, applicationData, contractData, invoiceData, reportData, taskData, tenantData] = await Promise.all([
          getDashboardSummary(),
          getAdminStalls(filters),
          getAdminLeaseApplications(applicationStatusFilter),
          getAdminLeaseContracts(contractFilters),
          getAdminRentInvoices(invoiceFilters),
          getRevenueReport(reportFilters),
          getAdminTasks(taskFilters),
          getAdminTenants(tenantFilters),
        ])
        if (!active) {
          return
        }
        setSummary(summaryData)
        setStalls(stallData)
        setApplications(applicationData)
        setContracts(contractData)
        setRentInvoices(invoiceData)
        setRevenueReport(reportData)
        setAdminTasks(taskData)
        setTenantProfiles(tenantData)
        setSelectedStallId((current) => current ?? stallData[0]?.id ?? null)
        setSelectedTenantId((current) => {
          if (current && tenantData.some((profile) => profile.id === current)) {
            return current
          }
          return tenantData[0]?.id ?? null
        })
        setSelectedApplicationId((current) => {
          if (current && applicationData.some((application) => application.id === current)) {
            return current
          }
          return applicationData[0]?.id ?? null
        })
      } catch {
        if (active) {
          setError('Không tải được dữ liệu quản trị. Hãy kiểm tra backend hoặc đăng nhập lại.')
        }
      } finally {
        if (active) {
          setLoading(false)
        }
      }
    }

    loadAdminData()

    return () => {
      active = false
    }
  }, [applicationStatusFilter, contractFilters, filters, invoiceFilters, reportFilters, taskFilters, tenantFilters])

  const chartData = useMemo(() => {
    if (!summary) {
      return []
    }

    return [
      { label: 'Sẵn sàng', value: summary.availableStalls },
      { label: 'Giữ chỗ', value: summary.reservedStalls },
      { label: 'Đang thuê', value: summary.occupiedStalls },
      { label: 'Bảo trì', value: summary.maintenanceStalls },
    ]
  }, [summary])

  const groupedStalls = useMemo(() => {
    return stalls.reduce<Record<string, Stall[]>>((groups, stall) => {
      groups[stall.areaCode] = [...(groups[stall.areaCode] ?? []), stall]
      return groups
    }, {})
  }, [stalls])

  const selectedStall = useMemo(() => {
    return stalls.find((stall) => stall.id === selectedStallId) ?? stalls[0] ?? null
  }, [selectedStallId, stalls])

  const selectedTenant = useMemo(() => {
    return tenantProfiles.find((profile) => profile.id === selectedTenantId) ?? tenantProfiles[0] ?? null
  }, [selectedTenantId, tenantProfiles])

  const selectedApplication = useMemo(() => {
    return applications.find((application) => application.id === selectedApplicationId) ?? applications[0] ?? null
  }, [applications, selectedApplicationId])

  useEffect(() => {
    setReviewNote(selectedApplication?.reviewNote ?? '')
  }, [selectedApplication?.id, selectedApplication?.reviewNote])

  useEffect(() => {
    setTenantReviewNote(selectedTenant?.notes ?? '')
  }, [selectedTenant?.id, selectedTenant?.notes])

  useEffect(() => {
    let active = true

    async function loadTenantDocuments() {
      if (activeView !== 'tenants' || !selectedTenantId) {
        setTenantDocuments([])
        return
      }

      setLoadingTenantDocuments(true)
      try {
        const documents = await getAdminTenantDocuments(selectedTenantId)
        if (active) {
          setTenantDocuments(documents)
        }
      } catch {
        if (active) {
          setTenantDocuments([])
        }
      } finally {
        if (active) {
          setLoadingTenantDocuments(false)
        }
      }
    }

    loadTenantDocuments()

    return () => {
      active = false
    }
  }, [activeView, selectedTenantId])

  const title = {
    dashboard: 'Dashboard tổng quan',
    tasks: 'Việc cần làm',
    floor: 'Sơ đồ mặt bằng',
    stalls: 'Quản lý gian hàng',
    applications: 'Duyệt đơn thuê',
    tenants: 'Quản lý khách thuê',
    contracts: 'Quản lý hợp đồng',
    invoices: 'Công nợ tiền thuê',
    reports: 'Báo cáo doanh thu',
  }[activeView]

  function handleLogout() {
    logout()
    navigate('/login', { replace: true })
  }

  async function handleNotificationOpenChange() {
    setNotificationsOpen((current) => !current)
    if (!notificationsOpen) {
      setLoadingNotifications(true)
      try {
        setNotifications(await getNotifications())
      } finally {
        setLoadingNotifications(false)
      }
    }
  }

  async function handleNotificationClick(notification: AppNotification) {
    if (notification.unread) {
      const updated = await markNotificationRead(notification.id)
      setNotifications((current) => current.map((item) => (item.id === updated.id ? updated : item)))
    }
    if (notification.actionUrl) {
      navigate(notification.actionUrl)
    }
    setNotificationsOpen(false)
  }

  async function handleMarkAllNotificationsRead() {
    const updated = await markAllNotificationsRead()
    setNotifications(updated)
  }

  async function handleStatusChange(stallId: number, nextStatus: StallStatus) {
    setSavingId(stallId)
    setError('')
    setMessage('')

    try {
      const updated = await updateStallStatus(stallId, nextStatus)
      setStalls((current) => current.map((stall) => (stall.id === updated.id ? updated : stall)))
      setSummary(await getDashboardSummary())
      setMessage(`Đã cập nhật ${updated.code} sang trạng thái ${statusLabel(updated.status)}.`)
    } catch {
      setError('Không cập nhật được trạng thái gian hàng. Vui lòng thử lại.')
    } finally {
      setSavingId(null)
    }
  }

  async function handleApplicationReview(applicationId: number, nextStatus: LeaseApplicationStatus) {
    setReviewingId(applicationId)
    setError('')
    setMessage('')

    try {
      const updated = await reviewLeaseApplication(applicationId, {
        status: nextStatus,
        reviewNote,
      })
      setApplications((current) => current.map((application) => (application.id === updated.id ? updated : application)))
      setSelectedApplicationId(updated.id)
      const [summaryData, stallData] = await Promise.all([getDashboardSummary(), getAdminStalls(filters)])
      setSummary(summaryData)
      setStalls(stallData)
      setMessage(`Đã cập nhật đơn ${updated.stallCode} sang trạng thái ${leaseApplicationStatusLabel(updated.status)}.`)
    } catch (reviewError) {
      setError(apiErrorMessage(reviewError, 'Không duyệt được đơn thuê. Vui lòng kiểm tra trạng thái gian hàng.'))
    } finally {
      setReviewingId(null)
    }
  }

  async function handleTenantVerification(profileId: number, nextStatus: TenantVerificationStatus) {
    setUpdatingTenantId(profileId)
    setError('')
    setMessage('')

    try {
      const updated = await updateAdminTenantVerification(profileId, {
        verificationStatus: nextStatus,
        notes: tenantReviewNote,
      })
      setTenantProfiles((current) => current.map((profile) => (profile.id === updated.id ? updated : profile)))
      setSelectedTenantId(updated.id)
      setMessage(`Đã cập nhật hồ sơ ${updated.displayName} sang trạng thái ${verificationStatusLabel(updated.verificationStatus)}.`)
    } catch (tenantError) {
      setError(apiErrorMessage(tenantError, 'Không cập nhật được trạng thái hồ sơ khách thuê. Vui lòng thử lại.'))
    } finally {
      setUpdatingTenantId(null)
    }
  }

  async function handleCreateContract(applicationId: number) {
    setCreatingContractId(applicationId)
    setError('')
    setMessage('')

    try {
      const created = await createLeaseContractFromApplication(applicationId, {
        terms: 'Điều khoản hợp đồng demo được tạo từ hồ sơ thuê đã đặt cọc.',
      })
      const [summaryData, stallData] = await Promise.all([getDashboardSummary(), getAdminStalls(filters)])

      setContracts((current) => [created, ...current.filter((contract) => contract.id !== created.id)])
      setSummary(summaryData)
      setStalls(stallData)
      setMessage(`Đã tạo hợp đồng ${created.contractNumber} cho ${created.stallCode}.`)
    } catch (contractError) {
      setError(apiErrorMessage(contractError, 'Không tạo được hợp đồng. Vui lòng kiểm tra trạng thái đặt cọc.'))
    } finally {
      setCreatingContractId(null)
    }
  }

  async function handleCreateRentInvoice(contractId: number) {
    const billingPeriod = currentBillingPeriod()
    setCreatingInvoiceContractId(contractId)
    setError('')
    setMessage('')

    try {
      const created = await createRentInvoiceForContract(contractId, {
        billingPeriod,
        note: `Hóa đơn tiền thuê kỳ ${billingPeriod}`,
      })
      setRentInvoices((current) => [created, ...current.filter((invoice) => invoice.id !== created.id)])
      setSummary(await getDashboardSummary())
      setMessage(`Đã tạo hóa đơn tiền thuê kỳ ${created.billingPeriod} cho ${created.stallCode}.`)
    } catch (invoiceError) {
      setError(apiErrorMessage(invoiceError, 'Không tạo được hóa đơn. Vui lòng kiểm tra hợp đồng hoặc kỳ hóa đơn.'))
    } finally {
      setCreatingInvoiceContractId(null)
    }
  }

  function openRenewContract(contract: LeaseContract) {
    setRenewingContract(contract)
    setRenewEndDate(addMonthsToDateString(contract.endDate, 1))
    setRenewMonthlyRent(String(contract.monthlyRent))
    setRenewTerms(`Gia hạn hợp đồng ${contract.contractNumber} thêm 1 tháng.`)
    setError('')
    setMessage('')
  }

  async function handleRenewContractSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!renewingContract) {
      return
    }

    setRenewingContractId(renewingContract.id)
    setError('')
    setMessage('')

    try {
      const updated = await renewLeaseContract(renewingContract.id, {
        newEndDate: renewEndDate,
        monthlyRent: renewMonthlyRent ? Number(renewMonthlyRent) : undefined,
        terms: renewTerms.trim() || undefined,
      })
      setContracts((current) => current.map((contract) => (contract.id === updated.id ? updated : contract)))
      setSummary(await getDashboardSummary())
      setRenewingContract(null)
      setMessage(`Đã gia hạn hợp đồng ${updated.contractNumber} đến ${formatDate(updated.endDate)}.`)
    } catch (renewError) {
      setError(apiErrorMessage(renewError, 'Không gia hạn được hợp đồng. Vui lòng kiểm tra ngày kết thúc mới.'))
    } finally {
      setRenewingContractId(null)
    }
  }

  async function handleTerminateContract(contract: LeaseContract) {
    const reason = window.prompt(
      `Nhập lý do chấm dứt hợp đồng ${contract.contractNumber}. Các hóa đơn chưa thanh toán sẽ được hủy:`,
    )
    if (!reason?.trim()) {
      return
    }

    setTerminatingContractId(contract.id)
    setError('')
    setMessage('')
    try {
      const updated = await terminateLeaseContract(contract.id, { reason: reason.trim() })
      const [invoiceData, summaryData, stallData] = await Promise.all([
        getAdminRentInvoices(invoiceFilters),
        getDashboardSummary(),
        getAdminStalls(filters),
      ])
      setContracts((current) => current.map((item) => (item.id === updated.id ? updated : item)))
      setRentInvoices(invoiceData)
      setSummary(summaryData)
      setStalls(stallData)
      setMessage(`Đã chấm dứt hợp đồng ${updated.contractNumber} và trả ${updated.stallCode} về trạng thái sẵn sàng.`)
    } catch (terminateError) {
      setError(apiErrorMessage(terminateError, 'Không chấm dứt được hợp đồng.'))
    } finally {
      setTerminatingContractId(null)
    }
  }

  async function handleCancelInvoice(invoice: RentInvoice) {
    const reason = window.prompt(`Nhập lý do hủy hóa đơn kỳ ${invoice.billingPeriod} của ${invoice.stallCode}:`)
    if (!reason?.trim()) {
      return
    }

    setCancellingInvoiceId(invoice.id)
    setError('')
    setMessage('')
    try {
      const updated = await cancelRentInvoice(invoice.id, { reason: reason.trim() })
      setRentInvoices((current) => current.map((item) => (item.id === updated.id ? updated : item)))
      setSummary(await getDashboardSummary())
      setMessage(`Đã hủy hóa đơn #${updated.id} kỳ ${updated.billingPeriod}.`)
    } catch (cancelError) {
      setError(apiErrorMessage(cancelError, 'Không hủy được hóa đơn.'))
    } finally {
      setCancellingInvoiceId(null)
    }
  }

  async function handleGenerateCurrentMonthInvoices() {
    setGeneratingInvoices(true)
    setError('')
    setMessage('')

    try {
      const created = await generateCurrentMonthRentInvoices()
      setRentInvoices((current) => {
        const existingIds = new Set(created.map((invoice) => invoice.id))
        return [...created, ...current.filter((invoice) => !existingIds.has(invoice.id))]
      })
      setSummary(await getDashboardSummary())
      setMessage(
        created.length > 0
          ? `Đã sinh ${created.length} hóa đơn tiền thuê tháng này.`
          : 'Tất cả hợp đồng active đã có hóa đơn tháng này.',
      )
    } catch (invoiceError) {
      setError(apiErrorMessage(invoiceError, 'Không sinh được hóa đơn tháng này. Vui lòng thử lại.'))
    } finally {
      setGeneratingInvoices(false)
    }
  }

  async function handleExportInvoicesCsv() {
    setExportingInvoices(true)
    setError('')
    setMessage('')

    try {
      const blob = await exportAdminRentInvoicesCsv(invoiceFilters)
      const url = URL.createObjectURL(blob)
      const anchor = document.createElement('a')
      const suffix = invoicePeriod || 'tat-ca'
      anchor.href = url
      anchor.download = `cong-no-tien-thue-${suffix}.csv`
      document.body.appendChild(anchor)
      anchor.click()
      anchor.remove()
      URL.revokeObjectURL(url)
      setMessage('Đã xuất file CSV công nợ tiền thuê.')
    } catch (exportError) {
      setError(apiErrorMessage(exportError, 'Không xuất được file CSV công nợ. Vui lòng thử lại.'))
    } finally {
      setExportingInvoices(false)
    }
  }

  async function handleExportTasksCsv() {
    setExportingTasks(true)
    setError('')
    setMessage('')

    try {
      const blob = await exportAdminTasksCsv(taskFilters)
      const url = URL.createObjectURL(blob)
      const anchor = document.createElement('a')
      const suffix = [taskType, taskPriority].filter((value) => value !== 'ALL').join('-') || 'tat-ca'
      anchor.href = url
      anchor.download = `viec-can-lam-${suffix}.csv`
      document.body.appendChild(anchor)
      anchor.click()
      anchor.remove()
      URL.revokeObjectURL(url)
      setMessage('Đã xuất file CSV việc cần làm.')
    } catch (exportError) {
      setError(apiErrorMessage(exportError, 'Không xuất được file CSV việc cần làm. Vui lòng thử lại.'))
    } finally {
      setExportingTasks(false)
    }
  }

  return (
    <div className={`admin-shell ${mobileNavOpen ? 'admin-nav-open' : ''}`}>
      <button
        type="button"
        className="admin-nav-backdrop"
        aria-label="Đóng điều hướng quản trị"
        tabIndex={mobileNavOpen ? 0 : -1}
        onClick={() => setMobileNavOpen(false)}
      />
      <aside id="admin-navigation" className="admin-sidebar">
        <div className="admin-brand">
          <span className="brand-mark">
            <Building2 size={19} />
          </span>
          <span className="brand-copy">
            <strong>StallLease</strong>
            <small>Operations</small>
          </span>
          <button
            type="button"
            className="admin-nav-close"
            aria-label="Đóng điều hướng quản trị"
            onClick={() => setMobileNavOpen(false)}
          >
            <X size={20} />
          </button>
        </div>
        <span className="sidebar-label">Điều hành</span>
        <nav className="admin-nav" aria-label="Điều hướng quản trị">
          {navItems.map((item) => {
            const Icon = item.icon
            return (
              <button
                key={item.view}
                type="button"
                className={activeView === item.view ? 'active' : ''}
                onClick={() => {
                  setActiveView(item.view)
                  setMobileNavOpen(false)
                }}
              >
                <Icon size={18} />
                {item.label}
              </button>
            )
          })}
          <button type="button" onClick={() => { setMobileNavOpen(false); navigate('/admin/inquiries') }}>
            <ClipboardList size={18} />
            Yêu cầu tư vấn
          </button>
          <button type="button" onClick={() => { setMobileNavOpen(false); navigate('/admin/catalog') }}>
            <Store size={18} />
            CRUD khu / gian
          </button>
          <button type="button" onClick={() => { setMobileNavOpen(false); navigate('/admin/support') }}>
            <Headphones size={18} />
            Hỗ trợ khách thuê
          </button>
          {user?.role === 'ADMIN' ? (
            <button type="button" onClick={() => { setMobileNavOpen(false); navigate('/admin/system') }}>
              <Settings size={18} />
              User / cấu hình
            </button>
          ) : null}
        </nav>
        <div className="sidebar-footer">
          <span className="live-dot" />
          <small>Hệ thống đang hoạt động</small>
        </div>
      </aside>

      <main className="admin-main">
        <header className="admin-topbar">
          <button
            type="button"
            className="admin-mobile-menu-toggle"
            aria-label="Mở điều hướng quản trị"
            aria-controls="admin-navigation"
            aria-expanded={mobileNavOpen}
            onClick={() => setMobileNavOpen(true)}
          >
            <Menu size={20} />
          </button>
          <div>
            <p className="eyebrow">Không gian quản trị</p>
            <h1>{title}</h1>
          </div>
          <div className="admin-actions">
            {user ? (
              <div className="admin-user">
                <strong>{user.fullName}</strong>
                <span>{roleLabel(user.role)}</span>
              </div>
            ) : null}
            <button
              type="button"
              className="icon-button notification-button"
              aria-label="Thông báo"
              onClick={handleNotificationOpenChange}
            >
              <Bell size={19} />
              {unreadNotifications > 0 ? <span>{unreadNotifications}</span> : null}
            </button>
            {notificationsOpen ? (
              <NotificationPopover
                notifications={notifications}
                loading={loadingNotifications}
                onNotificationClick={handleNotificationClick}
                onMarkAllRead={handleMarkAllNotificationsRead}
              />
            ) : null}
            <button type="button" className="icon-button" aria-label="Đăng xuất" onClick={handleLogout}>
              <LogOut size={19} />
            </button>
          </div>
        </header>

        {error ? <div className="alert-state">{error}</div> : null}
        {message ? <div className="success-state compact">{message}</div> : null}

        <section className="kpi-grid">
          <KpiCard label="Tổng gian" value={summary?.totalStalls ?? '--'} icon={<Store size={20} />} />
          <KpiCard label="Sẵn sàng" value={summary?.availableStalls ?? '--'} icon={<Map size={20} />} />
          <KpiCard label="Chờ đặt cọc" value={summary?.depositPendingApplications ?? '--'} icon={<ReceiptText size={20} />} />
          <KpiCard
            label="Công nợ thuê"
            value={summary ? formatCompactVnd(summary.rentUnpaidAmount + summary.rentOverdueAmount) : '--'}
            icon={<Banknote size={20} />}
          />
          <KpiCard label="Sắp hết hạn" value={summary?.expiringSoonContracts ?? '--'} icon={<AlertTriangle size={20} />} />
          <KpiCard label="Việc gấp" value={urgentTasks} icon={<ClipboardCheck size={20} />} />
        </section>

        {activeView === 'tasks' ? (
          <TaskFilterBar
            type={taskType}
            priority={taskPriority}
            onTypeChange={setTaskType}
            onPriorityChange={setTaskPriority}
          />
        ) : activeView === 'applications' ? (
          <ApplicationFilterBar status={applicationStatus} onStatusChange={setApplicationStatus} />
        ) : activeView === 'tenants' ? (
          <TenantFilterBar
            status={tenantStatus}
            search={tenantSearch}
            onStatusChange={setTenantStatus}
            onSearchChange={setTenantSearch}
          />
        ) : activeView === 'contracts' ? (
          <ContractFilterBar
            status={contractStatus}
            expiry={contractExpiry}
            onStatusChange={setContractStatus}
            onExpiryChange={setContractExpiry}
          />
        ) : activeView === 'invoices' ? (
          <InvoiceFilterBar
            status={invoiceStatus}
            billingPeriod={invoicePeriod}
            onStatusChange={setInvoiceStatus}
            onBillingPeriodChange={setInvoicePeriod}
          />
        ) : activeView === 'reports' ? (
          <ReportFilterBar
            fromPeriod={reportFromPeriod}
            toPeriod={reportToPeriod}
            onFromPeriodChange={setReportFromPeriod}
            onToPeriodChange={setReportToPeriod}
          />
        ) : (
          <AdminFilters
            areas={areas}
            areaId={areaId}
            status={status}
            type={type}
            search={search}
            onAreaIdChange={setAreaId}
            onStatusChange={setStatus}
            onTypeChange={setType}
            onSearchChange={setSearch}
          />
        )}

        {activeView === 'dashboard' ? (
          <DashboardOverview loading={loading} chartData={chartData} summary={summary} />
        ) : null}

        {activeView === 'tasks' ? (
          <AdminTasksWorkspace
            tasks={adminTasks}
            loading={loading}
            exporting={exportingTasks}
            onOpenTask={navigate}
            onExportCsv={handleExportTasksCsv}
          />
        ) : null}

        {activeView === 'floor' ? (
          <FloorManager
            groupedStalls={groupedStalls}
            selectedStall={selectedStall}
            savingId={savingId}
            onSelect={setSelectedStallId}
            onStatusChange={handleStatusChange}
          />
        ) : null}

        {activeView === 'stalls' ? (
          <StallTable
            stalls={stalls}
            loading={loading}
            savingId={savingId}
            onStatusChange={handleStatusChange}
          />
        ) : null}

        {activeView === 'tenants' ? (
          <TenantAdminWorkspace
            tenants={tenantProfiles}
            selectedTenant={selectedTenant}
            selectedTenantId={selectedTenantId}
            documents={tenantDocuments}
            loading={loading}
            loadingDocuments={loadingTenantDocuments}
            updatingTenantId={updatingTenantId}
            reviewNote={tenantReviewNote}
            onSelect={setSelectedTenantId}
            onReviewNoteChange={setTenantReviewNote}
            onUpdateVerification={handleTenantVerification}
          />
        ) : null}

        {activeView === 'applications' ? (
          <ApplicationReviewWorkspace
            applications={applications}
            selectedApplication={selectedApplication}
            selectedApplicationId={selectedApplicationId}
            contracts={contracts}
            reviewNote={reviewNote}
            loading={loading}
            reviewingId={reviewingId}
            creatingContractId={creatingContractId}
            onSelect={setSelectedApplicationId}
            onReviewNoteChange={setReviewNote}
            onReview={handleApplicationReview}
            onCreateContract={handleCreateContract}
          />
        ) : null}

        {activeView === 'contracts' ? (
          <ContractsWorkspace
            contracts={contracts}
            loading={loading}
            creatingInvoiceContractId={creatingInvoiceContractId}
            renewingContractId={renewingContractId}
            terminatingContractId={terminatingContractId}
            onCreateInvoice={handleCreateRentInvoice}
            onRenewContract={openRenewContract}
            onTerminateContract={handleTerminateContract}
          />
        ) : null}

        {activeView === 'invoices' ? (
          <InvoicesWorkspace
            invoices={rentInvoices}
            loading={loading}
            generating={generatingInvoices}
            exporting={exportingInvoices}
            cancellingInvoiceId={cancellingInvoiceId}
            summary={summary}
            onGenerateCurrentMonth={handleGenerateCurrentMonthInvoices}
            onExportCsv={handleExportInvoicesCsv}
            onCancelInvoice={handleCancelInvoice}
          />
        ) : null}

        {activeView === 'reports' ? (
          <RevenueReportWorkspace loading={loading} report={revenueReport} />
        ) : null}

        {renewingContract ? (
          <ContractRenewalDialog
            contract={renewingContract}
            endDate={renewEndDate}
            monthlyRent={renewMonthlyRent}
            terms={renewTerms}
            saving={renewingContractId === renewingContract.id}
            onEndDateChange={setRenewEndDate}
            onMonthlyRentChange={setRenewMonthlyRent}
            onTermsChange={setRenewTerms}
            onClose={() => setRenewingContract(null)}
            onSubmit={handleRenewContractSubmit}
          />
        ) : null}
      </main>
    </div>
  )
}

interface KpiCardProps {
  label: string
  value: string | number
  icon: ReactNode
}

function KpiCard({ label, value, icon }: KpiCardProps) {
  return (
    <article className="kpi-card">
      <span className="kpi-icon">{icon}</span>
      <div>
        <p>{label}</p>
        <strong>{value}</strong>
      </div>
    </article>
  )
}

function NotificationPopover({
  notifications,
  loading,
  onNotificationClick,
  onMarkAllRead,
}: {
  notifications: AppNotification[]
  loading: boolean
  onNotificationClick: (notification: AppNotification) => void
  onMarkAllRead: () => void
}) {
  const hasUnread = notifications.some((notification) => notification.unread)

  return (
    <section className="notification-popover">
      <div className="notification-popover-heading">
        <div>
          <p className="eyebrow">Trung tâm thông báo</p>
          <h2>Nhắc việc vận hành</h2>
        </div>
        <button type="button" disabled={!hasUnread} onClick={onMarkAllRead}>
          Đọc tất cả
        </button>
      </div>

      {loading ? <div className="notification-empty">Đang tải thông báo...</div> : null}

      {!loading && notifications.length === 0 ? (
        <div className="notification-empty">Chưa có thông báo mới.</div>
      ) : null}

      {!loading ? (
        <div className="notification-list">
          {notifications.slice(0, 8).map((notification) => (
            <button
              key={notification.id}
              type="button"
              className={`notification-item notification-${notification.severity.toLowerCase()} ${
                notification.unread ? 'unread' : ''
              }`}
              onClick={() => onNotificationClick(notification)}
            >
              <span className="notification-dot" />
              <strong>{notification.title}</strong>
              <p>{notification.message}</p>
              <small>{formatDateTime(notification.createdAt)}</small>
            </button>
          ))}
        </div>
      ) : null}
    </section>
  )
}

interface AdminFiltersProps {
  areas: Area[]
  areaId: string
  status: StatusFilter
  type: TypeFilter
  search: string
  onAreaIdChange: (value: string) => void
  onStatusChange: (value: StatusFilter) => void
  onTypeChange: (value: TypeFilter) => void
  onSearchChange: (value: string) => void
}

function AdminFilters({
  areas,
  areaId,
  status,
  type,
  search,
  onAreaIdChange,
  onStatusChange,
  onTypeChange,
  onSearchChange,
}: AdminFiltersProps) {
  return (
    <section className="admin-filter-bar">
      <label className="search-field">
        <Search size={18} />
        <input
          value={search}
          onChange={(event) => onSearchChange(event.target.value)}
          placeholder="Tìm mã gian, tên gian"
        />
      </label>

      <FilterSelect
        icon={<Map size={18} />}
        options={[
          { value: 'ALL', label: 'Tất cả khu' },
          ...areas.map((area) => ({ value: String(area.id), label: area.name })),
        ]}
        tone="blue"
        value={areaId}
        onChange={onAreaIdChange}
      />

      <FilterSelect
        icon={<RefreshCw size={18} />}
        options={statusFilterOptions}
        tone="emerald"
        value={status}
        onChange={onStatusChange}
      />

      <FilterSelect
        icon={<Store size={18} />}
        options={typeFilterOptions}
        tone="amber"
        value={type}
        onChange={onTypeChange}
      />
    </section>
  )
}

function TenantFilterBar({
  status,
  search,
  onStatusChange,
  onSearchChange,
}: {
  status: TenantStatusFilter
  search: string
  onStatusChange: (value: TenantStatusFilter) => void
  onSearchChange: (value: string) => void
}) {
  return (
    <section className="admin-filter-bar tenant-filter-bar">
      <label className="search-field">
        <Search size={18} />
        <input
          value={search}
          onChange={(event) => onSearchChange(event.target.value)}
          placeholder="Tìm tên, email, số điện thoại"
        />
      </label>
      <FilterSelect
        icon={<Users size={18} />}
        options={tenantStatusOptions}
        tone="emerald"
        value={status}
        onChange={onStatusChange}
      />
    </section>
  )
}

function ApplicationFilterBar({
  status,
  onStatusChange,
}: {
  status: ApplicationStatusFilter
  onStatusChange: (value: ApplicationStatusFilter) => void
}) {
  return (
    <section className="admin-filter-bar application-filter-bar">
      <FilterSelect
        icon={<ClipboardList size={18} />}
        options={applicationStatusOptions}
        tone="amber"
        value={status}
        onChange={onStatusChange}
      />
    </section>
  )
}

function TaskFilterBar({
  type,
  priority,
  onTypeChange,
  onPriorityChange,
}: {
  type: TaskTypeFilter
  priority: TaskPriorityFilter
  onTypeChange: (value: TaskTypeFilter) => void
  onPriorityChange: (value: TaskPriorityFilter) => void
}) {
  return (
    <section className="admin-filter-bar task-filter-bar">
      <FilterSelect
        icon={<ClipboardCheck size={18} />}
        options={taskTypeOptions}
        tone="emerald"
        value={type}
        onChange={onTypeChange}
      />
      <FilterSelect
        icon={<AlertTriangle size={18} />}
        options={taskPriorityOptions}
        tone="danger"
        value={priority}
        onChange={onPriorityChange}
      />
    </section>
  )
}

function ContractFilterBar({
  status,
  expiry,
  onStatusChange,
  onExpiryChange,
}: {
  status: ContractStatusFilter
  expiry: ContractExpiryFilter
  onStatusChange: (value: ContractStatusFilter) => void
  onExpiryChange: (value: ContractExpiryFilter) => void
}) {
  return (
    <section className="admin-filter-bar contract-filter-bar">
      <FilterSelect
        icon={<FileSignature size={18} />}
        options={contractStatusOptions}
        tone="emerald"
        value={status}
        onChange={onStatusChange}
      />
      <FilterSelect
        icon={<AlertTriangle size={18} />}
        options={contractExpiryOptions}
        tone="amber"
        value={expiry}
        onChange={onExpiryChange}
      />
    </section>
  )
}

function InvoiceFilterBar({
  status,
  billingPeriod,
  onStatusChange,
  onBillingPeriodChange,
}: {
  status: PaymentStatusFilter
  billingPeriod: string
  onStatusChange: (value: PaymentStatusFilter) => void
  onBillingPeriodChange: (value: string) => void
}) {
  return (
    <section className="admin-filter-bar invoice-filter-bar">
      <FilterSelect
        icon={<ReceiptText size={18} />}
        options={invoiceStatusOptions}
        tone="amber"
        value={status}
        onChange={onStatusChange}
      />
      <label className="select-field">
        <CalendarDays size={18} />
        <input
          type="month"
          value={billingPeriod}
          onChange={(event) => onBillingPeriodChange(event.target.value)}
          aria-label="Kỳ hóa đơn"
        />
      </label>
    </section>
  )
}

function ReportFilterBar({
  fromPeriod,
  toPeriod,
  onFromPeriodChange,
  onToPeriodChange,
}: {
  fromPeriod: string
  toPeriod: string
  onFromPeriodChange: (value: string) => void
  onToPeriodChange: (value: string) => void
}) {
  return (
    <section className="admin-filter-bar invoice-filter-bar">
      <label className="select-field">
        <CalendarDays size={18} />
        <input
          type="month"
          value={fromPeriod}
          onChange={(event) => onFromPeriodChange(event.target.value)}
          aria-label="Từ tháng"
        />
      </label>
      <label className="select-field">
        <CalendarDays size={18} />
        <input
          type="month"
          value={toPeriod}
          onChange={(event) => onToPeriodChange(event.target.value)}
          aria-label="Đến tháng"
        />
      </label>
    </section>
  )
}

function DashboardOverview({
  loading,
  chartData,
  summary,
}: {
  loading: boolean
  chartData: Array<{ label: string; value: number }>
  summary: DashboardSummary | null
}) {
  return (
    <section className="admin-grid">
      <div className="chart-card">
        <div className="card-heading">
          <div>
            <p className="eyebrow">Tồn kho mặt bằng</p>
            <h2>Trạng thái gian hàng</h2>
          </div>
        </div>

        {loading ? (
          <div className="chart-loading">Đang tải biểu đồ...</div>
        ) : (
          <ResponsiveContainer width="100%" height={280}>
            <BarChart data={chartData} margin={{ top: 8, right: 8, left: 0, bottom: 8 }}>
              <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
              <XAxis dataKey="label" tickLine={false} axisLine={false} />
              <YAxis allowDecimals={false} tickLine={false} axisLine={false} />
              <Tooltip formatter={(value) => [value, 'Số gian']} />
              <Bar dataKey="value" fill="#4f46e5" radius={[8, 8, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        )}
      </div>

      <div className="chart-card">
        <div className="card-heading">
          <div>
            <p className="eyebrow">Tiền thuê tháng</p>
            <h2>Doanh thu đang nắm giữ</h2>
          </div>
        </div>
        <div className="revenue-panel">
          <span>{summary ? formatVnd(summary.monthlyPotentialRevenue) : '--'}</span>
          <p>
            Cọc chờ thu: {summary ? formatVnd(summary.depositPendingAmount) : '--'} · Cọc đã thu:{' '}
            {summary ? formatVnd(summary.depositPaidAmount) : '--'}
          </p>
          <p>
            Thuê chưa thu: {summary ? formatVnd(summary.rentUnpaidAmount) : '--'} · Quá hạn:{' '}
            {summary ? formatVnd(summary.rentOverdueAmount) : '--'} · Đã thu:{' '}
            {summary ? formatVnd(summary.rentPaidAmount) : '--'}
          </p>
        </div>
      </div>
    </section>
  )
}

function AdminTasksWorkspace({
  tasks,
  loading,
  exporting,
  onOpenTask,
  onExportCsv,
}: {
  tasks: AdminTask[]
  loading: boolean
  exporting: boolean
  onOpenTask: (url: string) => void
  onExportCsv: () => void
}) {
  if (loading) {
    return <div className="chart-loading">Đang tải việc cần làm...</div>
  }

  const urgent = tasks.filter((task) => task.priority === 'URGENT').length
  const high = tasks.filter((task) => task.priority === 'HIGH').length
  const contractTasks = tasks.filter((task) => task.type === 'CONTRACT_EXPIRING' || task.type === 'CONTRACT_EXPIRED').length

  return (
    <section className="task-workspace">
      <div className="invoice-toolbar task-toolbar">
        <div>
          <p className="eyebrow">Bảng việc vận hành</p>
          <h2>Ưu tiên xử lý trong ngày</h2>
        </div>
        <button type="button" className="invoice-create-button" disabled={exporting} onClick={onExportCsv}>
          <Download size={18} />
          {exporting ? 'Đang xuất...' : 'Xuất CSV'}
        </button>
      </div>

      {tasks.length === 0 ? (
        <div className="empty-state">
          <span className="empty-icon">OK</span>
          <h2>Không có việc tồn đọng</h2>
          <p>Các đơn thuê, hợp đồng và công nợ hiện chưa cần xử lý ngay.</p>
        </div>
      ) : (
        <>
          <div className="invoice-summary-row task-summary-row">
            <KpiCard label="Tổng việc" value={tasks.length} icon={<ClipboardCheck size={20} />} />
            <KpiCard label="Khẩn cấp" value={urgent} icon={<AlertTriangle size={20} />} />
            <KpiCard label="Ưu tiên cao" value={high} icon={<Info size={20} />} />
            <KpiCard label="Hợp đồng" value={contractTasks} icon={<FileSignature size={20} />} />
          </div>

          <div className="task-list">
            {tasks.map((task) => (
              <article key={task.id} className={`task-card task-${task.priority.toLowerCase()}`}>
                <span className="task-icon">
                  {task.type.includes('RENT') ? <CreditCard size={18} /> : task.type.includes('CONTRACT') ? <FileSignature size={18} /> : <ClipboardList size={18} />}
                </span>
                <div className="task-main">
                  <div className="task-title-row">
                    <span className={`task-priority priority-${task.priority.toLowerCase()}`}>{taskPriorityLabel(task.priority)}</span>
                    <span>{taskTypeLabel(task.type)}</span>
                  </div>
                  <h2>{task.title}</h2>
                  <p>{task.description}</p>
                  <div className="task-meta">
                    {task.relatedCode ? <span>{task.relatedCode}</span> : null}
                    {task.tenantName ? <span>{task.tenantName}</span> : null}
                    {task.amount ? <span>{formatVnd(task.amount)}</span> : null}
                    {task.dueAt ? <span>Hạn {formatDateTime(task.dueAt)}</span> : null}
                  </div>
                </div>
                {task.actionUrl ? (
                  <button type="button" className="invoice-create-button" onClick={() => onOpenTask(task.actionUrl ?? '/admin')}>
                    Mở xử lý
                  </button>
                ) : null}
              </article>
            ))}
          </div>
        </>
      )}
    </section>
  )
}

function FloorManager({
  groupedStalls,
  selectedStall,
  savingId,
  onSelect,
  onStatusChange,
}: {
  groupedStalls: Record<string, Stall[]>
  selectedStall: Stall | null
  savingId: number | null
  onSelect: (id: number) => void
  onStatusChange: (id: number, status: StallStatus) => void
}) {
  return (
    <section className="admin-workspace">
      <div className="floor-map admin-floor-map">
        {Object.entries(groupedStalls).map(([areaCode, areaStalls]) => (
          <div key={areaCode} className="floor-area">
            <div className="floor-title">
              <strong>Khu {areaCode}</strong>
              <span>{areaStalls[0]?.areaName}</span>
            </div>
            <div className="stall-tile-grid">
              {areaStalls.map((stall) => (
                <button
                  key={stall.id}
                  type="button"
                  className={`stall-tile tile-${stall.status.toLowerCase()} ${
                    selectedStall?.id === stall.id ? 'selected' : ''
                  }`}
                  onClick={() => onSelect(stall.id)}
                >
                  <span>{stall.code}</span>
                  <StatusBadge status={stall.status} />
                </button>
              ))}
            </div>
          </div>
        ))}
      </div>

      <aside className="stall-control-panel">
        {selectedStall ? (
          <>
            <p className="eyebrow">Điều phối trạng thái</p>
            <h2>{selectedStall.name}</h2>
            <div className="control-meta">
              <span>{selectedStall.code}</span>
              <span>{selectedStall.areaName}</span>
              <span>{typeLabel(selectedStall.type)}</span>
            </div>
            <StatusBadge status={selectedStall.status} />
            <StatusActions
              stall={selectedStall}
              savingId={savingId}
              onStatusChange={onStatusChange}
            />
          </>
        ) : (
          <div className="empty-state compact-empty">
            <span className="empty-icon">SL</span>
            <h2>Chọn một gian</h2>
            <p>Bấm vào ô trên sơ đồ để cập nhật trạng thái vận hành.</p>
          </div>
        )}
      </aside>
    </section>
  )
}

function StallTable({
  stalls,
  loading,
  savingId,
  onStatusChange,
}: {
  stalls: Stall[]
  loading: boolean
  savingId: number | null
  onStatusChange: (id: number, status: StallStatus) => void
}) {
  if (loading) {
    return <div className="chart-loading">Đang tải bảng gian hàng...</div>
  }

  if (stalls.length === 0) {
    return (
      <div className="empty-state">
        <span className="empty-icon">SL</span>
        <h2>Không có gian phù hợp</h2>
        <p>Thử đổi bộ lọc phía trên.</p>
      </div>
    )
  }

  return (
    <section className="table-card">
      <div className="table-scroll">
        <table className="admin-table">
          <thead>
            <tr>
              <th>Mã gian</th>
              <th>Tên gian</th>
              <th>Khu</th>
              <th>Loại</th>
              <th>Diện tích</th>
              <th>Giá thuê</th>
              <th>Trạng thái</th>
            </tr>
          </thead>
          <tbody>
            {stalls.map((stall) => (
              <tr key={stall.id}>
                <td>
                  <strong>{stall.code}</strong>
                </td>
                <td>{stall.name}</td>
                <td>{stall.areaName}</td>
                <td>{typeLabel(stall.type)}</td>
                <td>{stall.sizeM2} m2</td>
                <td>{formatVnd(stall.monthlyPrice)}</td>
                <td>
                  <StatusSelect
                    stall={stall}
                    savingId={savingId}
                    onStatusChange={onStatusChange}
                  />
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </section>
  )
}

function ContractsWorkspace({
  contracts,
  loading,
  creatingInvoiceContractId,
  renewingContractId,
  terminatingContractId,
  onCreateInvoice,
  onRenewContract,
  onTerminateContract,
}: {
  contracts: LeaseContract[]
  loading: boolean
  creatingInvoiceContractId: number | null
  renewingContractId: number | null
  terminatingContractId: number | null
  onCreateInvoice: (id: number) => void
  onRenewContract: (contract: LeaseContract) => void
  onTerminateContract: (contract: LeaseContract) => void
}) {
  if (loading) {
    return <div className="chart-loading">Đang tải danh sách hợp đồng...</div>
  }

  if (contracts.length === 0) {
    return (
      <div className="empty-state">
        <span className="empty-icon">HD</span>
        <h2>Chưa có hợp đồng</h2>
        <p>Hợp đồng sẽ xuất hiện khi staff tạo từ đơn thuê đã đặt cọc.</p>
      </div>
    )
  }

  return (
    <section className="contract-admin-list">
      {contracts.map((contract) => (
        <article key={contract.id} className={`contract-admin-card ${contract.expiringSoon ? 'contract-card-warning' : ''}`}>
          <span className="contract-icon">
            <FileSignature size={19} />
          </span>
          <div className="contract-admin-main">
            <p className="eyebrow">{contract.contractNumber}</p>
            <h2>{contract.stallCode} - {contract.stallName}</h2>
            <span>{contract.tenantDisplayName} · {contract.tenantEmail}</span>
          </div>
          <div className="contract-admin-meta">
            <span>
              <MapPin size={16} />
              {contract.areaName}
            </span>
            <span>
              <CalendarDays size={16} />
              {formatDate(contract.startDate)} - {formatDate(contract.endDate)}
            </span>
            <span>
              <WalletCards size={16} />
              Cọc {formatVnd(contract.depositAmount)}
            </span>
            <span className={contract.expiringSoon ? 'contract-expiry-warning' : undefined}>
              <AlertTriangle size={16} />
              {contract.status === 'ACTIVE'
                ? contract.daysUntilEnd >= 0
                  ? `Còn ${contract.daysUntilEnd} ngày`
                  : 'Đã quá hạn'
                : contractStatusLabel(contract.status)}
            </span>
          </div>
          <div className="contract-admin-actions">
            <ContractStatusPill status={contract.status} />
            {contract.status === 'ACTIVE' || contract.status === 'EXPIRED' ? (
              <button
                type="button"
                className="invoice-create-button contract-renew-button"
                disabled={renewingContractId === contract.id}
                onClick={() => onRenewContract(contract)}
              >
                <RefreshCw size={16} />
                {renewingContractId === contract.id ? 'Đang gia hạn...' : 'Gia hạn'}
              </button>
            ) : null}
            {contract.status === 'ACTIVE' ? (
              <button
                type="button"
                className="invoice-create-button"
                disabled={creatingInvoiceContractId === contract.id}
                onClick={() => onCreateInvoice(contract.id)}
              >
                <PlusCircle size={16} />
                {creatingInvoiceContractId === contract.id ? 'Đang tạo...' : 'Tạo hóa đơn tháng'}
              </button>
            ) : null}
            {contract.status === 'ACTIVE' ? (
              <button
                type="button"
                className="invoice-cancel-button"
                disabled={terminatingContractId === contract.id}
                onClick={() => onTerminateContract(contract)}
              >
                <XCircle size={16} />
                {terminatingContractId === contract.id ? 'Đang chấm dứt...' : 'Chấm dứt'}
              </button>
            ) : null}
            {contract.status === 'TERMINATED' && contract.terminationReason ? (
              <small className="lifecycle-reason">Lý do: {contract.terminationReason}</small>
            ) : null}
          </div>
        </article>
      ))}
    </section>
  )
}

function ContractRenewalDialog({
  contract,
  endDate,
  monthlyRent,
  terms,
  saving,
  onEndDateChange,
  onMonthlyRentChange,
  onTermsChange,
  onClose,
  onSubmit,
}: {
  contract: LeaseContract
  endDate: string
  monthlyRent: string
  terms: string
  saving: boolean
  onEndDateChange: (value: string) => void
  onMonthlyRentChange: (value: string) => void
  onTermsChange: (value: string) => void
  onClose: () => void
  onSubmit: (event: FormEvent<HTMLFormElement>) => void
}) {
  return (
    <div className="renewal-dialog-backdrop" role="presentation">
      <form className="renewal-dialog" onSubmit={onSubmit}>
        <div className="renewal-dialog-heading">
          <div>
            <p className="eyebrow">Gia hạn hợp đồng</p>
            <h2>{contract.contractNumber}</h2>
            <span>
              {contract.stallCode} - {contract.stallName} · hết hạn {formatDate(contract.endDate)}
            </span>
          </div>
          <button type="button" className="icon-button" aria-label="Đóng" onClick={onClose}>
            <XCircle size={18} />
          </button>
        </div>

        <div className="renewal-form-grid">
          <label className="form-field">
            <span>Ngày kết thúc mới</span>
            <input type="date" required value={endDate} onChange={(event) => onEndDateChange(event.target.value)} />
          </label>
          <label className="form-field">
            <span>Giá thuê tháng mới</span>
            <input
              type="number"
              min="1"
              step="1000"
              value={monthlyRent}
              onChange={(event) => onMonthlyRentChange(event.target.value)}
            />
          </label>
        </div>

        <label className="form-field renewal-terms-field">
          <span>Ghi chú phụ lục</span>
          <textarea value={terms} onChange={(event) => onTermsChange(event.target.value)} />
        </label>

        <div className="renewal-dialog-actions">
          <button type="button" className="invoice-create-button contract-renew-button" onClick={onClose}>
            Hủy
          </button>
          <button type="submit" className="create-contract-button" disabled={saving}>
            <RefreshCw size={16} />
            {saving ? 'Đang lưu...' : 'Lưu gia hạn'}
          </button>
        </div>
      </form>
    </div>
  )
}

function TenantAdminWorkspace({
  tenants,
  selectedTenant,
  selectedTenantId,
  documents,
  loading,
  loadingDocuments,
  updatingTenantId,
  reviewNote,
  onSelect,
  onReviewNoteChange,
  onUpdateVerification,
}: {
  tenants: AdminTenantProfile[]
  selectedTenant: AdminTenantProfile | null
  selectedTenantId: number | null
  documents: AdminTenantDocument[]
  loading: boolean
  loadingDocuments: boolean
  updatingTenantId: number | null
  reviewNote: string
  onSelect: (id: number) => void
  onReviewNoteChange: (value: string) => void
  onUpdateVerification: (id: number, status: TenantVerificationStatus) => void
}) {
  async function handleDownloadDocument(document: AdminTenantDocument) {
    if (!selectedTenant) {
      return
    }
    const blob = await downloadAdminTenantDocument(selectedTenant.id, document.id)
    const url = URL.createObjectURL(blob)
    const anchor = window.document.createElement('a')
    anchor.href = url
    anchor.download = document.originalFileName
    anchor.click()
    URL.revokeObjectURL(url)
  }

  if (loading) {
    return <div className="chart-loading">Đang tải danh sách khách thuê...</div>
  }

  if (tenants.length === 0) {
    return (
      <div className="empty-state">
        <span className="empty-icon">TEN</span>
        <h2>Chưa có hồ sơ khách thuê</h2>
        <p>Hồ sơ sẽ xuất hiện khi khách thuê đăng ký tài khoản và cập nhật thông tin.</p>
      </div>
    )
  }

  return (
    <section className="tenant-admin-layout">
      <div className="tenant-admin-list">
        {tenants.map((tenant) => (
          <button
            key={tenant.id}
            type="button"
            className={`tenant-admin-card ${selectedTenantId === tenant.id ? 'selected' : ''}`}
            onClick={() => onSelect(tenant.id)}
          >
            <span className="tenant-avatar">{tenant.displayName.slice(0, 2).toUpperCase()}</span>
            <div>
              <strong>{tenant.displayName}</strong>
              <span>{tenant.email}</span>
              <small>{tenantTypeLabel(tenant.tenantType)} · {tenant.documentCount} giấy tờ</small>
            </div>
            <TenantVerificationPill status={tenant.verificationStatus} />
          </button>
        ))}
      </div>

      <aside className="tenant-admin-panel">
        {selectedTenant ? (
          <>
            <div className="form-heading">
              <span className="brand-mark">
                <Users size={19} />
              </span>
              <div>
                <h2>{selectedTenant.displayName}</h2>
                <p>{selectedTenant.email}</p>
              </div>
            </div>

            <div className="tenant-admin-summary">
              <div>
                <span>Loại khách</span>
                <strong>{tenantTypeLabel(selectedTenant.tenantType)}</strong>
              </div>
              <div>
                <span>Trạng thái</span>
                <strong>{verificationStatusLabel(selectedTenant.verificationStatus)}</strong>
              </div>
              <div>
                <span>Số điện thoại</span>
                <strong>{selectedTenant.phone ?? selectedTenant.accountPhone ?? '--'}</strong>
              </div>
              <div>
                <span>Ngành hàng</span>
                <strong>{selectedTenant.businessLine ?? '--'}</strong>
              </div>
              <div>
                <span>Doanh nghiệp</span>
                <strong>{selectedTenant.businessName ?? '--'}</strong>
              </div>
              <div>
                <span>Mã số thuế</span>
                <strong>{selectedTenant.taxCode ?? '--'}</strong>
              </div>
            </div>

            {selectedTenant.address ? (
              <p className="review-note">Địa chỉ: {selectedTenant.address}</p>
            ) : null}

            <div className="tenant-document-review">
              <div className="tenant-panel-heading compact">
                <div>
                  <p className="eyebrow">Giấy tờ hồ sơ</p>
                  <h2>{documents.length} tài liệu</h2>
                </div>
              </div>

              {loadingDocuments ? (
                <div className="compact-empty">Đang tải giấy tờ...</div>
              ) : documents.length === 0 ? (
                <div className="compact-empty">Khách thuê chưa tải giấy tờ.</div>
              ) : (
                <div className="tenant-document-list">
                  {documents.map((document) => (
                    <button
                      key={document.id}
                      type="button"
                      className="tenant-document-card"
                      onClick={() => handleDownloadDocument(document)}
                    >
                      <span className="document-icon">
                        <FileText size={18} />
                      </span>
                      <div>
                        <strong>{document.originalFileName}</strong>
                        <span>
                          {documentTypeLabel(document.documentType)} · {formatFileSize(document.fileSize)}
                        </span>
                      </div>
                      <Download size={17} />
                    </button>
                  ))}
                </div>
              )}
            </div>

            <label className="form-field textarea-field">
              <span>Ghi chú xác minh</span>
              <textarea
                value={reviewNote}
                onChange={(event) => onReviewNoteChange(event.target.value)}
                rows={4}
                placeholder="Ví dụ: Hồ sơ hợp lệ, thiếu giấy phép ngành hàng, cần bổ sung mặt hàng kinh doanh..."
              />
            </label>

            <div className="tenant-verification-actions">
              <button
                type="button"
                className="approve"
                disabled={updatingTenantId === selectedTenant.id || selectedTenant.verificationStatus === 'VERIFIED'}
                onClick={() => onUpdateVerification(selectedTenant.id, 'VERIFIED')}
              >
                <CheckCircle2 size={18} />
                Xác minh
              </button>
              <button
                type="button"
                className="more-info"
                disabled={updatingTenantId === selectedTenant.id || selectedTenant.verificationStatus === 'NEED_MORE_INFO'}
                onClick={() => onUpdateVerification(selectedTenant.id, 'NEED_MORE_INFO')}
              >
                <Info size={18} />
                Bổ sung
              </button>
              <button
                type="button"
                className="reject"
                disabled={updatingTenantId === selectedTenant.id || selectedTenant.verificationStatus === 'REJECTED'}
                onClick={() => onUpdateVerification(selectedTenant.id, 'REJECTED')}
              >
                <XCircle size={18} />
                Từ chối
              </button>
            </div>
          </>
        ) : (
          <div className="empty-state compact-empty">
            <span className="empty-icon">TEN</span>
            <h2>Chọn hồ sơ</h2>
            <p>Bấm một khách thuê để xem chi tiết và xác minh hồ sơ.</p>
          </div>
        )}
      </aside>
    </section>
  )
}

function InvoicesWorkspace({
  invoices,
  loading,
  generating,
  exporting,
  cancellingInvoiceId,
  summary,
  onGenerateCurrentMonth,
  onExportCsv,
  onCancelInvoice,
}: {
  invoices: RentInvoice[]
  loading: boolean
  generating: boolean
  exporting: boolean
  cancellingInvoiceId: number | null
  summary: DashboardSummary | null
  onGenerateCurrentMonth: () => void
  onExportCsv: () => void
  onCancelInvoice: (invoice: RentInvoice) => void
}) {
  if (loading) {
    return <div className="chart-loading">Đang tải danh sách hóa đơn...</div>
  }

  return (
    <section className="invoice-admin-workspace">
      <div className="invoice-toolbar">
        <div>
          <p className="eyebrow">Tiền thuê tháng</p>
          <h2>Công nợ và lịch sử thanh toán</h2>
        </div>
        <div className="invoice-toolbar-actions">
          <button type="button" className="invoice-create-button" disabled={exporting} onClick={onExportCsv}>
            <Download size={18} />
            {exporting ? 'Đang xuất...' : 'Xuất CSV'}
          </button>
          <button type="button" className="create-contract-button" disabled={generating} onClick={onGenerateCurrentMonth}>
            <PlusCircle size={18} />
            {generating ? 'Đang sinh hóa đơn...' : 'Sinh hóa đơn tháng này'}
          </button>
        </div>
      </div>

      <div className="invoice-summary-row">
        <KpiCard label="Chưa thu" value={summary ? formatCompactVnd(summary.rentUnpaidAmount) : '--'} icon={<ReceiptText size={20} />} />
        <KpiCard label="Quá hạn" value={summary ? formatCompactVnd(summary.rentOverdueAmount) : '--'} icon={<CalendarDays size={20} />} />
        <KpiCard label="Đã thu" value={summary ? formatCompactVnd(summary.rentPaidAmount) : '--'} icon={<CheckCircle2 size={20} />} />
      </div>

      {invoices.length === 0 ? (
        <div className="empty-state">
          <span className="empty-icon">PAY</span>
          <h2>Chưa có hóa đơn tiền thuê</h2>
          <p>Sinh hóa đơn tháng này hoặc tạo hóa đơn từ từng hợp đồng active.</p>
        </div>
      ) : (
        <div className="invoice-admin-list">
          {invoices.map((invoice) => (
            <article key={invoice.id} className="invoice-admin-card">
              <span className="contract-icon">
                <ReceiptText size={19} />
              </span>
              <div className="contract-admin-main">
                <p className="eyebrow">Kỳ {invoice.billingPeriod}</p>
                <h2>{invoice.stallCode} - {invoice.stallName}</h2>
                <span>{invoice.tenantDisplayName} · {invoice.tenantEmail}</span>
              </div>
              <div className="contract-admin-meta">
                <span>
                  <FileSignature size={16} />
                  {invoice.contractNumber}
                </span>
                <span>
                  <CalendarDays size={16} />
                  Hạn {invoice.dueAt ? formatDateTime(invoice.dueAt) : '--'}
                </span>
                <span>
                  <WalletCards size={16} />
                  {invoice.paymentMethod ? paymentMethodLabel(invoice.paymentMethod) : 'Chưa có giao dịch'}
                </span>
              </div>
              <div className="invoice-admin-side">
                <strong>{formatVnd(invoice.amount)}</strong>
                <PaymentStatusPill status={invoice.status} />
                {invoice.transactionCode ? <span>{invoice.transactionCode}</span> : null}
                {invoice.status === 'UNPAID' || invoice.status === 'OVERDUE' ? (
                  <button
                    type="button"
                    className="invoice-cancel-button"
                    disabled={cancellingInvoiceId === invoice.id}
                    onClick={() => onCancelInvoice(invoice)}
                  >
                    <XCircle size={15} />
                    {cancellingInvoiceId === invoice.id ? 'Đang hủy...' : 'Hủy hóa đơn'}
                  </button>
                ) : null}
                {invoice.status === 'CANCELLED' && invoice.cancellationReason ? (
                  <small className="lifecycle-reason">{invoice.cancellationReason}</small>
                ) : null}
              </div>
            </article>
          ))}
        </div>
      )}
    </section>
  )
}

function RevenueReportWorkspace({
  loading,
  report,
}: {
  loading: boolean
  report: RevenueReport | null
}) {
  if (loading) {
    return <div className="chart-loading">Đang tải báo cáo doanh thu...</div>
  }

  if (!report) {
    return (
      <div className="empty-state">
        <span className="empty-icon">BC</span>
        <h2>Chưa có dữ liệu báo cáo</h2>
        <p>Hãy tạo hóa đơn tiền thuê để hệ thống tổng hợp doanh thu theo tháng.</p>
      </div>
    )
  }

  const chartData = report.months.map((month) => ({
    label: month.billingPeriod,
    paidAmount: month.paidAmount,
    outstandingAmount: month.outstandingAmount,
  }))

  return (
    <section className="report-workspace">
      <div className="invoice-summary-row">
        <KpiCard label="Tổng hóa đơn" value={report.invoiceCount} icon={<ReceiptText size={20} />} />
        <KpiCard label="Đã thu" value={formatCompactVnd(report.paidAmount)} icon={<CheckCircle2 size={20} />} />
        <KpiCard label="Còn phải thu" value={formatCompactVnd(report.outstandingAmount)} icon={<Banknote size={20} />} />
        <KpiCard label="Tỷ lệ thu" value={`${Number(report.collectionRate).toFixed(1)}%`} icon={<BarChart3 size={20} />} />
      </div>

      <section className="admin-grid">
        <div className="chart-card">
          <div className="card-heading">
            <div>
              <p className="eyebrow">Doanh thu theo tháng</p>
              <h2>Đã thu và còn phải thu</h2>
            </div>
          </div>
          <ResponsiveContainer width="100%" height={300}>
            <BarChart data={chartData} margin={{ top: 8, right: 8, left: 0, bottom: 8 }}>
              <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
              <XAxis dataKey="label" tickLine={false} axisLine={false} />
              <YAxis tickFormatter={(value) => formatCompactVnd(Number(value))} tickLine={false} axisLine={false} />
              <Tooltip formatter={(value, name) => [formatVnd(Number(value)), name === 'paidAmount' ? 'Đã thu' : 'Còn phải thu']} />
              <Bar dataKey="paidAmount" fill="#4f46e5" radius={[8, 8, 0, 0]} />
              <Bar dataKey="outstandingAmount" fill="#06b6d4" radius={[8, 8, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </div>

        <div className="chart-card">
          <div className="card-heading">
            <div>
              <p className="eyebrow">Tổng hợp kỳ báo cáo</p>
              <h2>{report.fromPeriod} - {report.toPeriod}</h2>
            </div>
          </div>
          <div className="revenue-panel">
            <span>{formatVnd(report.billedAmount)}</span>
            <p>
              Đã thu: {formatVnd(report.paidAmount)} · Còn phải thu: {formatVnd(report.outstandingAmount)}
            </p>
            <p>
              Hóa đơn đã thu: {report.paidInvoices} · Chưa thu: {report.unpaidInvoices} · Quá hạn: {report.overdueInvoices}
            </p>
          </div>
        </div>
      </section>

      <section className="table-card">
        <div className="table-scroll">
          <table className="admin-table">
            <thead>
              <tr>
                <th>Kỳ</th>
                <th>Hóa đơn</th>
                <th>Đã thu</th>
                <th>Chưa thu</th>
                <th>Quá hạn</th>
                <th>Doanh thu ghi nhận</th>
                <th>Tiền đã thu</th>
                <th>Còn phải thu</th>
              </tr>
            </thead>
            <tbody>
              {report.months.map((month) => (
                <tr key={month.billingPeriod}>
                  <td>{month.billingPeriod}</td>
                  <td>{month.invoiceCount}</td>
                  <td>{month.paidInvoices}</td>
                  <td>{month.unpaidInvoices}</td>
                  <td>{month.overdueInvoices}</td>
                  <td>{formatVnd(month.billedAmount)}</td>
                  <td>{formatVnd(month.paidAmount)}</td>
                  <td>{formatVnd(month.outstandingAmount)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>
    </section>
  )
}

function ApplicationReviewWorkspace({
  applications,
  selectedApplication,
  selectedApplicationId,
  contracts,
  reviewNote,
  loading,
  reviewingId,
  creatingContractId,
  onSelect,
  onReviewNoteChange,
  onReview,
  onCreateContract,
}: {
  applications: LeaseApplication[]
  selectedApplication: LeaseApplication | null
  selectedApplicationId: number | null
  contracts: LeaseContract[]
  reviewNote: string
  loading: boolean
  reviewingId: number | null
  creatingContractId: number | null
  onSelect: (id: number) => void
  onReviewNoteChange: (value: string) => void
  onReview: (id: number, status: LeaseApplicationStatus) => void
  onCreateContract: (id: number) => void
}) {
  if (loading) {
    return <div className="chart-loading">Đang tải danh sách đơn thuê...</div>
  }

  if (applications.length === 0) {
    return (
      <div className="empty-state">
        <span className="empty-icon">APP</span>
        <h2>Chưa có đơn thuê</h2>
        <p>Khi khách gửi đơn từ trang chi tiết gian hàng, đơn sẽ xuất hiện tại đây.</p>
      </div>
    )
  }

  const contractForApplication = selectedApplication
    ? contracts.find((contract) => contract.leaseApplicationId === selectedApplication.id) ?? null
    : null

  return (
    <section className="application-admin-layout">
      <div className="application-admin-list">
        {applications.map((application) => (
          <button
            key={application.id}
            type="button"
            className={`application-admin-card ${selectedApplicationId === application.id ? 'selected' : ''}`}
            onClick={() => onSelect(application.id)}
          >
            <span className="application-card-code">{application.stallCode}</span>
            <strong>{application.stallName}</strong>
            <span>{application.tenantDisplayName}</span>
            <span>{formatDate(application.startDate)} - {formatDate(application.endDate)}</span>
            <ApplicationStatusPill status={application.status} />
          </button>
        ))}
      </div>

      <aside className="application-review-panel">
        {selectedApplication ? (
          <>
            <div className="form-heading">
              <span className="brand-mark">
                <ClipboardCheck size={19} />
              </span>
              <div>
                <h2>Duyệt đơn thuê</h2>
                <p>{selectedApplication.tenantEmail}</p>
              </div>
            </div>

            <div className="application-review-summary">
              <div>
                <span>Khách thuê</span>
                <strong>{selectedApplication.tenantDisplayName}</strong>
              </div>
              <div>
                <span>Gian hàng</span>
                <strong>{selectedApplication.stallCode} - {selectedApplication.stallName}</strong>
              </div>
              <div>
                <span>Ngành hàng</span>
                <strong>{selectedApplication.businessLine}</strong>
              </div>
              <div>
                <span>Giá thuê</span>
                <strong>{formatVnd(selectedApplication.monthlyPrice)}/tháng</strong>
              </div>
              <div>
                <span>Tiền cọc</span>
                <strong>{formatVnd(selectedApplication.depositAmount)}</strong>
              </div>
            </div>

            {selectedApplication.note ? <p className="review-note">{selectedApplication.note}</p> : null}

            {selectedApplication.depositPaymentStatus ? (
              <div className="deposit-admin-note">
                <div>
                  <WalletCards size={17} />
                  <strong>{paymentStatusLabel(selectedApplication.depositPaymentStatus)}</strong>
                </div>
                {selectedApplication.depositDueAt ? <span>Hạn cọc: {formatDateTime(selectedApplication.depositDueAt)}</span> : null}
                {selectedApplication.depositPaidAt ? <span>Đã trả: {formatDateTime(selectedApplication.depositPaidAt)}</span> : null}
                {selectedApplication.depositPaymentMethod ? <span>{paymentMethodLabel(selectedApplication.depositPaymentMethod)}</span> : null}
                {selectedApplication.depositTransactionCode ? <span>Mã GD: {selectedApplication.depositTransactionCode}</span> : null}
              </div>
            ) : null}

            {contractForApplication ? (
              <div className="contract-linked-note">
                <div>
                  <FileSignature size={17} />
                  <strong>{contractForApplication.contractNumber}</strong>
                </div>
                <span>{contractStatusLabel(contractForApplication.status)}</span>
                <span>
                  Hiệu lực {formatDate(contractForApplication.startDate)} - {formatDate(contractForApplication.endDate)}
                </span>
              </div>
            ) : null}

            <label className="form-field textarea-field">
              <span>Ghi chú phản hồi</span>
              <textarea
                value={reviewNote}
                onChange={(event) => onReviewNoteChange(event.target.value)}
                rows={5}
                placeholder="Ví dụ: Hồ sơ hợp lệ, giữ chỗ 7 ngày để khách đặt cọc..."
              />
            </label>

            <div className="review-action-grid">
              <button
                type="button"
                className="approve"
                disabled={
                  reviewingId === selectedApplication.id ||
                  selectedApplication.status === 'DEPOSIT_PENDING' ||
                  selectedApplication.status === 'DEPOSIT_PAID'
                }
                onClick={() => onReview(selectedApplication.id, 'APPROVED')}
              >
                <CheckCircle2 size={18} />
                Yêu cầu cọc
              </button>
              <button
                type="button"
                className="more-info"
                disabled={reviewingId === selectedApplication.id || selectedApplication.status === 'NEED_MORE_INFO'}
                onClick={() => onReview(selectedApplication.id, 'NEED_MORE_INFO')}
              >
                <Info size={18} />
                Bổ sung
              </button>
              <button
                type="button"
                className="reject"
                disabled={reviewingId === selectedApplication.id || selectedApplication.status === 'REJECTED'}
                onClick={() => onReview(selectedApplication.id, 'REJECTED')}
              >
                <XCircle size={18} />
                Từ chối
              </button>
            </div>

            {selectedApplication.status === 'DEPOSIT_PAID' && !contractForApplication ? (
              <button
                type="button"
                className="create-contract-button"
                disabled={creatingContractId === selectedApplication.id}
                onClick={() => onCreateContract(selectedApplication.id)}
              >
                <FileSignature size={18} />
                {creatingContractId === selectedApplication.id ? 'Đang tạo hợp đồng...' : 'Tạo hợp đồng thuê'}
              </button>
            ) : null}
          </>
        ) : (
          <div className="empty-state compact-empty">
            <span className="empty-icon">APP</span>
            <h2>Chọn đơn thuê</h2>
            <p>Bấm một đơn trong danh sách để xem chi tiết và phản hồi.</p>
          </div>
        )}
      </aside>
    </section>
  )
}

function StatusActions({
  stall,
  savingId,
  onStatusChange,
}: {
  stall: Stall
  savingId: number | null
  onStatusChange: (id: number, status: StallStatus) => void
}) {
  return (
    <div className="status-action-grid">
      {statusOptions.map((option) => (
        <button
          key={option.value}
          type="button"
          className={stall.status === option.value ? 'active' : ''}
          disabled={savingId === stall.id || stall.status === option.value}
          onClick={() => onStatusChange(stall.id, option.value)}
        >
          {savingId === stall.id && stall.status !== option.value ? 'Đang lưu...' : option.label}
        </button>
      ))}
    </div>
  )
}

function StatusSelect({
  stall,
  savingId,
  onStatusChange,
}: {
  stall: Stall
  savingId: number | null
  onStatusChange: (id: number, status: StallStatus) => void
}) {
  return (
    <FilterSelect
      icon={<RefreshCw size={16} />}
      options={statusOptions}
      tone="neutral"
      value={stall.status}
      disabled={savingId === stall.id}
      onChange={(value) => onStatusChange(stall.id, value)}
    />
  )
}

function ApplicationStatusPill({ status }: { status: LeaseApplicationStatus }) {
  return <span className={`application-status status-${status.toLowerCase().replaceAll('_', '-')}`}>{leaseApplicationStatusLabel(status)}</span>
}

function ContractStatusPill({ status }: { status: ContractStatus }) {
  return <span className={`contract-status contract-${status.toLowerCase()}`}>{contractStatusLabel(status)}</span>
}

function PaymentStatusPill({ status }: { status: PaymentStatus }) {
  return <span className={`payment-status payment-${status.toLowerCase()}`}>{paymentStatusLabel(status)}</span>
}

function TenantVerificationPill({ status }: { status: TenantVerificationStatus }) {
  return (
    <span className={`tenant-verification-status tenant-verification-${status.toLowerCase().replaceAll('_', '-')}`}>
      {verificationStatusLabel(status)}
    </span>
  )
}

function taskTypeLabel(type: AdminTask['type']) {
  const labels: Record<AdminTask['type'], string> = {
    LEASE_APPLICATION_REVIEW: 'Đơn thuê',
    DEPOSIT_FOLLOW_UP: 'Đặt cọc',
    CONTRACT_EXPIRING: 'Sắp hết hạn',
    CONTRACT_EXPIRED: 'Hết hạn',
    RENT_DUE_SOON: 'Sắp đến hạn',
    RENT_OVERDUE: 'Quá hạn',
  }
  return labels[type]
}

function taskPriorityLabel(priority: AdminTask['priority']) {
  const labels: Record<AdminTask['priority'], string> = {
    LOW: 'Thấp',
    MEDIUM: 'Trung bình',
    HIGH: 'Cao',
    URGENT: 'Khẩn cấp',
  }
  return labels[priority]
}

function currentBillingPeriod() {
  const now = new Date()
  return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`
}

function periodMonthsAgo(months: number) {
  const date = new Date()
  date.setMonth(date.getMonth() - months)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}`
}

function addMonthsToDateString(value: string, months: number) {
  const [year, month, day] = value.split('-').map(Number)
  const date = new Date(year, month - 1, day)
  date.setMonth(date.getMonth() + months)
  return [
    date.getFullYear(),
    String(date.getMonth() + 1).padStart(2, '0'),
    String(date.getDate()).padStart(2, '0'),
  ].join('-')
}

function formatDate(value: string) {
  return dateFormatter.format(new Date(value))
}

function formatDateTime(value: string) {
  return dateTimeFormatter.format(new Date(value))
}
