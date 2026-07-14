import {
  BriefcaseBusiness,
  Download,
  FileText,
  IdCard,
  Loader2,
  MapPin,
  Phone,
  Save,
  UploadCloud,
  UserRound,
} from 'lucide-react'
import { useEffect, useMemo, useState } from 'react'
import type { FormEvent } from 'react'
import { FilterSelect } from '../components/FilterSelect'
import {
  apiErrorMessage,
  downloadTenantDocument,
  getTenantDocuments,
  getTenantProfile,
  updateTenantProfile,
  uploadTenantDocument,
} from '../lib/api'
import {
  documentTypeLabel,
  formatFileSize,
  tenantTypeLabel,
  verificationStatusLabel,
} from '../lib/format'
import type {
  TenantDocument,
  TenantDocumentType,
  TenantProfile,
  TenantProfileUpdatePayload,
  TenantType,
} from '../types'

const documentTypes: TenantDocumentType[] = ['ID_CARD', 'BUSINESS_LICENSE', 'INDUSTRY_LICENSE', 'OTHER']

export function TenantProfilePage() {
  const [profile, setProfile] = useState<TenantProfile | null>(null)
  const [documents, setDocuments] = useState<TenantDocument[]>([])
  const [tenantType, setTenantType] = useState<TenantType>('INDIVIDUAL')
  const [displayName, setDisplayName] = useState('')
  const [phone, setPhone] = useState('')
  const [address, setAddress] = useState('')
  const [businessName, setBusinessName] = useState('')
  const [taxCode, setTaxCode] = useState('')
  const [businessLine, setBusinessLine] = useState('')
  const [notes, setNotes] = useState('')
  const [documentType, setDocumentType] = useState<TenantDocumentType>('ID_CARD')
  const [file, setFile] = useState<File | null>(null)
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [uploading, setUploading] = useState(false)
  const [downloadingDocumentId, setDownloadingDocumentId] = useState<number | null>(null)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')

  useEffect(() => {
    let active = true

    async function loadTenantData() {
      try {
        const [profileData, documentData] = await Promise.all([getTenantProfile(), getTenantDocuments()])
        if (!active) {
          return
        }
        setProfile(profileData)
        setDocuments(documentData)
        fillForm(profileData)
      } catch (loadError) {
        if (active) {
          setError(apiErrorMessage(loadError, 'Không tải được hồ sơ khách thuê. Vui lòng đăng nhập lại.'))
        }
      } finally {
        if (active) {
          setLoading(false)
        }
      }
    }

    loadTenantData()

    return () => {
      active = false
    }
  }, [])

  const completedDocumentTypes = useMemo(() => {
    return new Set(documents.map((document) => document.documentType))
  }, [documents])

  function fillForm(nextProfile: TenantProfile) {
    setTenantType(nextProfile.tenantType)
    setDisplayName(nextProfile.displayName ?? '')
    setPhone(nextProfile.phone ?? '')
    setAddress(nextProfile.address ?? '')
    setBusinessName(nextProfile.businessName ?? '')
    setTaxCode(nextProfile.taxCode ?? '')
    setBusinessLine(nextProfile.businessLine ?? '')
    setNotes(nextProfile.notes ?? '')
  }

  async function handleSave(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setSaving(true)
    setError('')
    setMessage('')

    const payload: TenantProfileUpdatePayload = {
      tenantType,
      displayName,
      phone,
      address,
      businessName,
      taxCode,
      businessLine,
      notes,
    }

    try {
      const updated = await updateTenantProfile(payload)
      setProfile(updated)
      fillForm(updated)
      setMessage('Đã lưu hồ sơ thuê và chuyển sang trạng thái chờ duyệt.')
    } catch (saveError) {
      setError(apiErrorMessage(saveError, 'Không lưu được hồ sơ. Vui lòng kiểm tra lại thông tin.'))
    } finally {
      setSaving(false)
    }
  }

  async function handleUpload(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!file) {
      setError('Vui lòng chọn file cần tải lên.')
      return
    }

    setUploading(true)
    setError('')
    setMessage('')

    try {
      const uploaded = await uploadTenantDocument(documentType, file)
      setDocuments((current) => [uploaded, ...current])
      setFile(null)
      setMessage('Đã tải giấy tờ lên hồ sơ thuê.')
    } catch (uploadError) {
      setError(apiErrorMessage(uploadError, 'Không upload được giấy tờ. Vui lòng thử lại.'))
    } finally {
      setUploading(false)
    }
  }

  async function handleDownloadDocument(tenantDocument: TenantDocument) {
    setDownloadingDocumentId(tenantDocument.id)
    setError('')
    setMessage('')

    try {
      const blob = await downloadTenantDocument(tenantDocument.id)
      const url = URL.createObjectURL(blob)
      const anchor = document.createElement('a')
      anchor.href = url
      anchor.download = tenantDocument.originalFileName
      document.body.appendChild(anchor)
      anchor.click()
      anchor.remove()
      URL.revokeObjectURL(url)
      setMessage(`Đã tải ${tenantDocument.originalFileName}.`)
    } catch (downloadError) {
      setError(apiErrorMessage(downloadError, 'Không tải được giấy tờ. Vui lòng thử lại.'))
    } finally {
      setDownloadingDocumentId(null)
    }
  }

  if (loading) {
    return <div className="detail-loading">Đang tải hồ sơ khách thuê...</div>
  }

  return (
    <section className="tenant-page">
      <div className="tenant-heading">
        <div>
          <p className="eyebrow">Hồ sơ khách thuê</p>
          <h1>Thông tin thuê gian hàng</h1>
          <p>Cập nhật thông tin pháp lý và tải giấy tờ để nhân viên có thể xét duyệt hồ sơ thuê.</p>
        </div>
        {profile ? (
          <div className="profile-status-card">
            <span>{verificationStatusLabel(profile.verificationStatus)}</span>
            <strong>{tenantTypeLabel(profile.tenantType)}</strong>
            <small>{profile.email}</small>
          </div>
        ) : null}
      </div>

      {error ? <div className="alert-state">{error}</div> : null}
      {message ? <div className="success-state compact">{message}</div> : null}

      <div className="tenant-grid">
        <form className="tenant-form" onSubmit={handleSave}>
          <div className="form-heading">
            <span className="brand-mark">
              <UserRound size={19} />
            </span>
            <div>
              <h2>Thông tin hồ sơ</h2>
              <p>Dữ liệu này sẽ dùng cho đơn thuê và hợp đồng ở các ngày tiếp theo.</p>
            </div>
          </div>

          <div className="segmented-control">
            {(['INDIVIDUAL', 'BUSINESS'] as TenantType[]).map((type) => (
              <button
                key={type}
                type="button"
                className={tenantType === type ? 'active' : ''}
                onClick={() => setTenantType(type)}
              >
                {tenantTypeLabel(type)}
              </button>
            ))}
          </div>

          <label className="form-field">
            <span>Tên hiển thị</span>
            <div>
              <UserRound size={18} />
              <input value={displayName} onChange={(event) => setDisplayName(event.target.value)} required />
            </div>
          </label>

          <div className="form-two-col">
            <label className="form-field">
              <span>Số điện thoại</span>
              <div>
                <Phone size={18} />
                <input value={phone} onChange={(event) => setPhone(event.target.value)} />
              </div>
            </label>

            <label className="form-field">
              <span>Ngành hàng</span>
              <div>
                <BriefcaseBusiness size={18} />
                <input value={businessLine} onChange={(event) => setBusinessLine(event.target.value)} />
              </div>
            </label>
          </div>

          <label className="form-field">
            <span>Địa chỉ liên hệ</span>
            <div>
              <MapPin size={18} />
              <input value={address} onChange={(event) => setAddress(event.target.value)} />
            </div>
          </label>

          <div className="form-two-col">
            <label className="form-field">
              <span>Tên doanh nghiệp</span>
              <div>
                <BriefcaseBusiness size={18} />
                <input value={businessName} onChange={(event) => setBusinessName(event.target.value)} />
              </div>
            </label>

            <label className="form-field">
              <span>Mã số thuế</span>
              <div>
                <IdCard size={18} />
                <input value={taxCode} onChange={(event) => setTaxCode(event.target.value)} />
              </div>
            </label>
          </div>

          <label className="form-field textarea-field">
            <span>Ghi chú hồ sơ</span>
            <textarea value={notes} onChange={(event) => setNotes(event.target.value)} rows={4} />
          </label>

          <button className="primary-button form-submit" type="submit" disabled={saving}>
            {saving ? <Loader2 size={18} /> : <Save size={18} />}
            {saving ? 'Đang lưu...' : 'Lưu hồ sơ'}
          </button>
        </form>

        <aside className="document-panel">
          <form className="tenant-form upload-form" onSubmit={handleUpload}>
            <div className="form-heading">
              <span className="brand-mark">
                <UploadCloud size={19} />
              </span>
              <div>
                <h2>Giấy tờ hồ sơ</h2>
                <p>Upload CCCD, đăng ký kinh doanh hoặc giấy phép ngành hàng.</p>
              </div>
            </div>

            <label className="form-field">
              <span>Loại giấy tờ</span>
              <FilterSelect
                icon={<FileText size={18} />}
                options={documentTypes.map((type) => ({ value: type, label: documentTypeLabel(type) }))}
                tone="amber"
                value={documentType}
                onChange={setDocumentType}
              />
            </label>

            <label className="upload-dropzone">
              <UploadCloud size={24} />
              <span>{file ? file.name : 'Chọn file giấy tờ'}</span>
              <small>{file ? formatFileSize(file.size) : 'PDF, ảnh hoặc tài liệu dưới 10MB'}</small>
              <input
                type="file"
                onChange={(event) => setFile(event.target.files?.[0] ?? null)}
              />
            </label>

            <button className="primary-button form-submit" type="submit" disabled={uploading}>
              {uploading ? <Loader2 size={18} /> : <UploadCloud size={18} />}
              {uploading ? 'Đang upload...' : 'Upload giấy tờ'}
            </button>
          </form>

          <div className="document-checklist">
            {documentTypes.map((type) => (
              <span key={type} className={completedDocumentTypes.has(type) ? 'done' : ''}>
                {documentTypeLabel(type)}
              </span>
            ))}
          </div>

          <div className="document-list">
            {documents.length === 0 ? (
              <div className="empty-state compact-empty">
                <span className="empty-icon">DOC</span>
                <h2>Chưa có giấy tờ</h2>
                <p>Tải lên CCCD hoặc đăng ký kinh doanh để hoàn thiện hồ sơ.</p>
              </div>
            ) : (
              documents.map((document) => (
                <article key={document.id} className="document-item">
                  <span className="document-icon">
                    <FileText size={18} />
                  </span>
                  <div>
                    <strong>{document.originalFileName}</strong>
                    <p>
                      {documentTypeLabel(document.documentType)} · {formatFileSize(document.fileSize)}
                    </p>
                  </div>
                  <button
                    type="button"
                    className="document-download-button"
                    disabled={downloadingDocumentId === document.id}
                    onClick={() => handleDownloadDocument(document)}
                    aria-label={`Tải ${document.originalFileName}`}
                  >
                    {downloadingDocumentId === document.id ? <Loader2 size={16} /> : <Download size={16} />}
                  </button>
                </article>
              ))
            )}
          </div>
        </aside>
      </div>
    </section>
  )
}
