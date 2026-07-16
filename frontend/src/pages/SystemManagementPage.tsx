import { Edit3, Save, Settings, ShieldCheck, UserPlus, Users, XCircle } from 'lucide-react'
import { useEffect, useState } from 'react'
import type { FormEvent } from 'react'
import { AdminSubpageHeader } from '../components/AdminSubpageHeader'
import {
  apiErrorMessage,
  createAdminUser,
  getAdminUsers,
  getSystemSettings,
  updateAdminUser,
  updateSystemSetting,
} from '../lib/api'
import { roleLabel } from '../lib/format'
import type { AdminUser, SystemSetting, UserRole } from '../types'

interface UserFormState {
  fullName: string
  email: string
  phone: string
  password: string
  role: UserRole
  enabled: boolean
  emailVerified: boolean
}

const emptyUser: UserFormState = {
  fullName: '',
  email: '',
  phone: '',
  password: '123456',
  role: 'STAFF',
  enabled: true,
  emailVerified: true,
}

const roles: UserRole[] = ['ADMIN', 'STAFF', 'USER']

export function SystemManagementPage() {
  const [users, setUsers] = useState<AdminUser[]>([])
  const [settings, setSettings] = useState<SystemSetting[]>([])
  const [settingValues, setSettingValues] = useState<Record<string, string>>({})
  const [userForm, setUserForm] = useState<UserFormState>(emptyUser)
  const [editingUserId, setEditingUserId] = useState<number | null>(null)
  const [search, setSearch] = useState('')
  const [savingUser, setSavingUser] = useState(false)
  const [savingSettings, setSavingSettings] = useState(false)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')

  async function loadData() {
    const [userData, settingData] = await Promise.all([getAdminUsers(), getSystemSettings()])
    setUsers(userData)
    setSettings(settingData)
    setSettingValues(Object.fromEntries(settingData.map((setting) => [setting.key, setting.value])))
  }

  useEffect(() => {
    loadData()
      .catch((loadError) => setError(apiErrorMessage(loadError, 'Không tải được dữ liệu quản trị hệ thống.')))
      .finally(() => setLoading(false))
  }, [])

  function resetUserForm() {
    setEditingUserId(null)
    setUserForm(emptyUser)
  }

  function editUser(account: AdminUser) {
    setEditingUserId(account.id)
    setUserForm({
      fullName: account.fullName,
      email: account.email,
      phone: account.phone ?? '',
      password: '',
      role: account.role,
      enabled: account.enabled,
      emailVerified: account.emailVerified,
    })
  }

  async function handleUserSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setSavingUser(true)
    setError('')
    setMessage('')
    try {
      const saved = editingUserId
        ? await updateAdminUser(editingUserId, {
            fullName: userForm.fullName,
            phone: userForm.phone || undefined,
            role: userForm.role,
            enabled: userForm.enabled,
            emailVerified: userForm.emailVerified,
          })
        : await createAdminUser({
            ...userForm,
            phone: userForm.phone || undefined,
          })
      await loadData()
      resetUserForm()
      setMessage(`Đã ${editingUserId ? 'cập nhật' : 'tạo'} tài khoản ${saved.email}.`)
    } catch (saveError) {
      setError(apiErrorMessage(saveError, 'Không lưu được tài khoản.'))
    } finally {
      setSavingUser(false)
    }
  }

  async function handleSettingsSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setSavingSettings(true)
    setError('')
    setMessage('')
    try {
      await Promise.all(settings.map((setting) => updateSystemSetting(setting.key, settingValues[setting.key] ?? '')))
      await loadData()
      setMessage('Đã lưu cấu hình hệ thống. Thời hạn giữ chỗ mới sẽ áp dụng cho yêu cầu đặt cọc tiếp theo.')
    } catch (saveError) {
      setError(apiErrorMessage(saveError, 'Không lưu được cấu hình hệ thống.'))
    } finally {
      setSavingSettings(false)
    }
  }

  const visibleUsers = users.filter((account) => {
    const keyword = search.trim().toLowerCase()
    return !keyword || account.fullName.toLowerCase().includes(keyword) || account.email.toLowerCase().includes(keyword)
  })

  return (
    <div className="admin-subpage">
      <AdminSubpageHeader eyebrow="Task 7 · Admin only" title="Người dùng và cấu hình hệ thống" />
      <main className="management-content">
        {error ? <div className="alert-state compact">{error}</div> : null}
        {message ? <div className="success-state compact">{message}</div> : null}

        <section className="management-grid two-columns system-management-grid">
          <form className="management-card management-form" onSubmit={handleUserSubmit}>
            <div className="management-card-heading"><span><UserPlus size={19} /></span><div><h2>{editingUserId ? 'Chỉnh sửa tài khoản' : 'Tạo tài khoản'}</h2><p>Admin có thể tạo Staff, Admin hoặc User.</p></div></div>
            <div className="management-form-grid">
              <label><span>Họ và tên</span><input value={userForm.fullName} onChange={(event) => setUserForm({ ...userForm, fullName: event.target.value })} required /></label>
              <label><span>Email</span><input type="email" value={userForm.email} onChange={(event) => setUserForm({ ...userForm, email: event.target.value })} required disabled={Boolean(editingUserId)} /></label>
              <label><span>Số điện thoại</span><input value={userForm.phone} onChange={(event) => setUserForm({ ...userForm, phone: event.target.value })} /></label>
              {!editingUserId ? <label><span>Mật khẩu ban đầu</span><input type="password" minLength={6} value={userForm.password} onChange={(event) => setUserForm({ ...userForm, password: event.target.value })} required /></label> : null}
              <label><span>Vai trò</span><select value={userForm.role} onChange={(event) => setUserForm({ ...userForm, role: event.target.value as UserRole })}>{roles.map((role) => <option key={role} value={role}>{roleLabel(role)}</option>)}</select></label>
            </div>
            <div className="management-checks">
              <label><input type="checkbox" checked={userForm.enabled} onChange={(event) => setUserForm({ ...userForm, enabled: event.target.checked })} />Tài khoản hoạt động</label>
              <label><input type="checkbox" checked={userForm.emailVerified} onChange={(event) => setUserForm({ ...userForm, emailVerified: event.target.checked })} />Email đã xác thực</label>
            </div>
            <div className="management-actions"><button className="primary-button" type="submit" disabled={savingUser}><Save size={17} />{savingUser ? 'Đang lưu...' : 'Lưu tài khoản'}</button>{editingUserId ? <button className="secondary-button" type="button" onClick={resetUserForm}><XCircle size={17} />Hủy sửa</button> : null}</div>
          </form>

          <form className="management-card management-form" onSubmit={handleSettingsSubmit}>
            <div className="management-card-heading"><span><Settings size={19} /></span><div><h2>Cấu hình hệ thống</h2><p>Các giá trị vận hành được lưu trong database.</p></div></div>
            {settings.map((setting) => (
              <label key={setting.key}><span>{setting.description}</span><input type={setting.key.includes('days') ? 'number' : setting.key.includes('email') ? 'email' : 'text'} min={setting.key.includes('days') ? 1 : undefined} max={setting.key.includes('days') ? 365 : undefined} value={settingValues[setting.key] ?? ''} onChange={(event) => setSettingValues((current) => ({ ...current, [setting.key]: event.target.value }))} required /><small>{setting.key}</small></label>
            ))}
            <button className="primary-button" type="submit" disabled={savingSettings}><Save size={17} />{savingSettings ? 'Đang lưu...' : 'Lưu cấu hình'}</button>
          </form>
        </section>

        <section className="management-card">
          <div className="management-card-heading"><span><Users size={19} /></span><div><h2>Danh sách tài khoản</h2><p>{users.length} tài khoản trong hệ thống</p></div></div>
          <label className="management-search"><span>Tìm tài khoản</span><input value={search} onChange={(event) => setSearch(event.target.value)} placeholder="Tên hoặc email" /></label>
          {loading ? <div className="chart-loading">Đang tải tài khoản...</div> : (
            <div className="table-scroll"><table className="admin-table management-table"><thead><tr><th>Người dùng</th><th>Vai trò</th><th>Email</th><th>Trạng thái</th><th>Đăng nhập cuối</th><th>Thao tác</th></tr></thead><tbody>{visibleUsers.map((account) => (
              <tr key={account.id}><td><strong>{account.fullName}</strong><small className="table-subtext">{account.phone || '--'}</small></td><td>{roleLabel(account.role)}</td><td>{account.emailVerified ? <span className="inline-verified"><ShieldCheck size={15} />Đã xác thực</span> : 'Chưa xác thực'}</td><td>{account.enabled ? 'Hoạt động' : 'Đã khóa'}</td><td>{account.lastLoginAt ? new Date(account.lastLoginAt).toLocaleString('vi-VN') : 'Chưa đăng nhập'}</td><td><button className="table-action-button" type="button" onClick={() => editUser(account)}><Edit3 size={15} />Sửa</button></td></tr>
            ))}</tbody></table></div>
          )}
        </section>
      </main>
    </div>
  )
}
