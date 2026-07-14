import { lazy, Suspense } from 'react'
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import { AuthProvider } from './auth/AuthContext'
import { ProtectedRoute } from './auth/ProtectedRoute'
import { PublicLayout } from './components/PublicLayout'

const AdminDashboardPage = lazy(() =>
  import('./pages/AdminDashboardPage').then((module) => ({ default: module.AdminDashboardPage })),
)
const AuthPage = lazy(() => import('./pages/AuthPage').then((module) => ({ default: module.AuthPage })))
const ForgotPasswordPage = lazy(() =>
  import('./pages/ForgotPasswordPage').then((module) => ({ default: module.ForgotPasswordPage })),
)
const HomePage = lazy(() => import('./pages/HomePage').then((module) => ({ default: module.HomePage })))
const StallDetailPage = lazy(() =>
  import('./pages/StallDetailPage').then((module) => ({ default: module.StallDetailPage })),
)
const StallsPage = lazy(() => import('./pages/StallsPage').then((module) => ({ default: module.StallsPage })))
const TenantApplicationsPage = lazy(() =>
  import('./pages/TenantApplicationsPage').then((module) => ({ default: module.TenantApplicationsPage })),
)
const TenantContractsPage = lazy(() =>
  import('./pages/TenantContractsPage').then((module) => ({ default: module.TenantContractsPage })),
)
const TenantDashboardPage = lazy(() =>
  import('./pages/TenantDashboardPage').then((module) => ({ default: module.TenantDashboardPage })),
)
const TenantNotificationsPage = lazy(() =>
  import('./pages/TenantNotificationsPage').then((module) => ({ default: module.TenantNotificationsPage })),
)
const TenantPaymentsPage = lazy(() =>
  import('./pages/TenantPaymentsPage').then((module) => ({ default: module.TenantPaymentsPage })),
)
const TenantProfilePage = lazy(() =>
  import('./pages/TenantProfilePage').then((module) => ({ default: module.TenantProfilePage })),
)

function RouteLoading() {
  return <div className="auth-loading">Đang tải giao diện...</div>
}

function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <Suspense fallback={<RouteLoading />}>
          <Routes>
            <Route element={<PublicLayout />}>
              <Route index element={<HomePage />} />
              <Route path="/stalls" element={<StallsPage />} />
              <Route path="/stalls/:id" element={<StallDetailPage />} />
              <Route path="/login" element={<AuthPage mode="login" />} />
              <Route path="/register" element={<AuthPage mode="register" />} />
              <Route path="/forgot-password" element={<ForgotPasswordPage />} />
              <Route
                path="/tenant"
                element={
                  <ProtectedRoute roles={['USER']}>
                    <TenantDashboardPage />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/tenant/profile"
                element={
                  <ProtectedRoute roles={['USER']}>
                    <TenantProfilePage />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/tenant/applications/new"
                element={
                  <ProtectedRoute roles={['USER']}>
                    <TenantApplicationsPage />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/tenant/contracts"
                element={
                  <ProtectedRoute roles={['USER']}>
                    <TenantContractsPage />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/tenant/payments"
                element={
                  <ProtectedRoute roles={['USER']}>
                    <TenantPaymentsPage />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/tenant/notifications"
                element={
                  <ProtectedRoute roles={['USER']}>
                    <TenantNotificationsPage />
                  </ProtectedRoute>
                }
              />
            </Route>
            <Route
              path="/admin"
              element={
                <ProtectedRoute roles={['ADMIN', 'STAFF']}>
                  <AdminDashboardPage />
                </ProtectedRoute>
              }
            />
            <Route path="*" element={<Navigate to="/" replace />} />
          </Routes>
        </Suspense>
      </AuthProvider>
    </BrowserRouter>
  )
}

export default App
