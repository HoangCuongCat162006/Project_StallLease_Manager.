import { Edit3, Map, PlusCircle, Save, Store, Trash2, XCircle } from 'lucide-react'
import { useEffect, useState } from 'react'
import type { FormEvent } from 'react'
import { AdminSubpageHeader } from '../components/AdminSubpageHeader'
import {
  apiErrorMessage,
  createArea,
  createStall,
  deleteArea,
  deleteStall,
  getAdminStalls,
  getAreas,
  updateArea,
  updateStall,
} from '../lib/api'
import type { AreaUpsertPayload, StallUpsertPayload } from '../lib/api'
import { formatVnd, statusLabel, typeLabel } from '../lib/format'
import type { Area, Stall, StallStatus, StallType } from '../types'

const emptyArea: AreaUpsertPayload = { code: '', name: '', description: '', floorLabel: '', displayOrder: 1 }

function emptyStall(areaId = 0): StallUpsertPayload {
  return {
    areaId,
    code: '',
    name: '',
    type: 'RETAIL',
    sizeM2: 10,
    monthlyPrice: 10000000,
    depositAmount: 20000000,
    status: 'AVAILABLE',
    description: '',
    imageUrl: '',
    gridRow: 1,
    gridCol: 1,
  }
}

const stallTypes: StallType[] = ['FOOD_COURT', 'KIOSK', 'SOUVENIR', 'RETAIL']
const stallStatuses: StallStatus[] = ['AVAILABLE', 'RESERVED', 'OCCUPIED', 'MAINTENANCE']

export function CatalogManagementPage() {
  const [areas, setAreas] = useState<Area[]>([])
  const [stalls, setStalls] = useState<Stall[]>([])
  const [areaForm, setAreaForm] = useState<AreaUpsertPayload>(emptyArea)
  const [stallForm, setStallForm] = useState<StallUpsertPayload>(emptyStall())
  const [editingAreaId, setEditingAreaId] = useState<number | null>(null)
  const [editingStallId, setEditingStallId] = useState<number | null>(null)
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')

  async function loadCatalog() {
    const [areaData, stallData] = await Promise.all([getAreas(), getAdminStalls()])
    setAreas(areaData)
    setStalls(stallData)
    setStallForm((current) => ({ ...current, areaId: current.areaId || areaData[0]?.id || 0 }))
  }

  useEffect(() => {
    loadCatalog()
      .catch((loadError) => setError(apiErrorMessage(loadError, 'Không tải được dữ liệu khu và gian hàng.')))
      .finally(() => setLoading(false))
  }, [])

  function resetAreaForm() {
    setEditingAreaId(null)
    setAreaForm(emptyArea)
  }

  function resetStallForm() {
    setEditingStallId(null)
    setStallForm(emptyStall(areas[0]?.id ?? 0))
  }

  async function handleAreaSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setSaving(true)
    setError('')
    setMessage('')
    try {
      const saved = editingAreaId ? await updateArea(editingAreaId, areaForm) : await createArea(areaForm)
      await loadCatalog()
      resetAreaForm()
      setMessage(`Đã ${editingAreaId ? 'cập nhật' : 'tạo'} khu ${saved.code}.`)
    } catch (saveError) {
      setError(apiErrorMessage(saveError, 'Không lưu được khu vực.'))
    } finally {
      setSaving(false)
    }
  }

  async function handleStallSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setSaving(true)
    setError('')
    setMessage('')
    try {
      const saved = editingStallId ? await updateStall(editingStallId, stallForm) : await createStall(stallForm)
      await loadCatalog()
      resetStallForm()
      setMessage(`Đã ${editingStallId ? 'cập nhật' : 'tạo'} gian ${saved.code}.`)
    } catch (saveError) {
      setError(apiErrorMessage(saveError, 'Không lưu được gian hàng.'))
    } finally {
      setSaving(false)
    }
  }

  async function handleDeleteArea(area: Area) {
    if (!window.confirm(`Xóa khu ${area.code}? Chỉ khu không có gian hàng mới được xóa.`)) return
    setError('')
    try {
      await deleteArea(area.id)
      await loadCatalog()
      setMessage(`Đã xóa khu ${area.code}.`)
    } catch (deleteError) {
      setError(apiErrorMessage(deleteError, 'Không xóa được khu vực.'))
    }
  }

  async function handleDeleteStall(stall: Stall) {
    if (!window.confirm(`Xóa gian ${stall.code}? Dữ liệu đã phát sinh nghiệp vụ sẽ được bảo vệ.`)) return
    setError('')
    try {
      await deleteStall(stall.id)
      await loadCatalog()
      setMessage(`Đã xóa gian ${stall.code}.`)
    } catch (deleteError) {
      setError(apiErrorMessage(deleteError, 'Không xóa được gian hàng.'))
    }
  }

  function editArea(area: Area) {
    setEditingAreaId(area.id)
    setAreaForm({
      code: area.code,
      name: area.name,
      description: area.description ?? '',
      floorLabel: area.floorLabel ?? '',
      displayOrder: area.displayOrder,
    })
  }

  function editStall(stall: Stall) {
    setEditingStallId(stall.id)
    setStallForm({
      areaId: stall.areaId,
      code: stall.code,
      name: stall.name,
      type: stall.type,
      sizeM2: stall.sizeM2,
      monthlyPrice: stall.monthlyPrice,
      depositAmount: stall.depositAmount,
      status: stall.status,
      description: stall.description ?? '',
      imageUrl: stall.imageUrl ?? '',
      gridRow: stall.gridRow,
      gridCol: stall.gridCol,
    })
  }

  return (
    <div className="admin-subpage">
      <AdminSubpageHeader eyebrow="Task 6 · Area / Stall" title="CRUD khu vực và gian hàng" />
      <main className="management-content">
        {error ? <div className="alert-state compact">{error}</div> : null}
        {message ? <div className="success-state compact">{message}</div> : null}

        <section className="management-grid two-columns">
          <form className="management-card management-form" onSubmit={handleAreaSubmit}>
            <div className="management-card-heading">
              <span><Map size={19} /></span>
              <div><h2>{editingAreaId ? 'Chỉnh sửa khu vực' : 'Tạo khu vực mới'}</h2><p>Mã khu phải duy nhất.</p></div>
            </div>
            <div className="management-form-grid">
              <label><span>Mã khu</span><input value={areaForm.code} onChange={(event) => setAreaForm({ ...areaForm, code: event.target.value })} required maxLength={30} /></label>
              <label><span>Tên khu</span><input value={areaForm.name} onChange={(event) => setAreaForm({ ...areaForm, name: event.target.value })} required /></label>
              <label><span>Tầng / vị trí</span><input value={areaForm.floorLabel} onChange={(event) => setAreaForm({ ...areaForm, floorLabel: event.target.value })} /></label>
              <label><span>Thứ tự hiển thị</span><input type="number" min={0} value={areaForm.displayOrder} onChange={(event) => setAreaForm({ ...areaForm, displayOrder: Number(event.target.value) })} required /></label>
            </div>
            <label><span>Mô tả</span><textarea rows={3} value={areaForm.description} onChange={(event) => setAreaForm({ ...areaForm, description: event.target.value })} /></label>
            <div className="management-actions">
              <button className="primary-button" type="submit" disabled={saving}><Save size={17} />{saving ? 'Đang lưu...' : 'Lưu khu vực'}</button>
              {editingAreaId ? <button className="secondary-button" type="button" onClick={resetAreaForm}><XCircle size={17} />Hủy sửa</button> : null}
            </div>
          </form>

          <section className="management-card">
            <div className="management-card-heading"><span><Map size={19} /></span><div><h2>Danh sách khu</h2><p>{areas.length} khu vực</p></div></div>
            <div className="management-list compact-list">
              {areas.map((area) => (
                <article key={area.id}>
                  <div><strong>{area.code} · {area.name}</strong><span>{area.floorLabel || 'Chưa gán tầng'} · thứ tự {area.displayOrder}</span></div>
                  <div className="row-actions">
                    <button type="button" onClick={() => editArea(area)}><Edit3 size={16} />Sửa</button>
                    <button type="button" className="danger" onClick={() => void handleDeleteArea(area)}><Trash2 size={16} />Xóa</button>
                  </div>
                </article>
              ))}
            </div>
          </section>
        </section>

        <form className="management-card management-form" onSubmit={handleStallSubmit}>
          <div className="management-card-heading">
            <span><Store size={19} /></span>
            <div><h2>{editingStallId ? 'Chỉnh sửa gian hàng' : 'Tạo gian hàng mới'}</h2><p>Quản lý đầy đủ thông tin thương mại và vị trí floor map.</p></div>
          </div>
          <div className="management-form-grid four-columns">
            <label><span>Khu vực</span><select value={stallForm.areaId} onChange={(event) => setStallForm({ ...stallForm, areaId: Number(event.target.value) })} required>{areas.map((area) => <option key={area.id} value={area.id}>{area.code} · {area.name}</option>)}</select></label>
            <label><span>Mã gian</span><input value={stallForm.code} onChange={(event) => setStallForm({ ...stallForm, code: event.target.value })} required /></label>
            <label><span>Tên gian</span><input value={stallForm.name} onChange={(event) => setStallForm({ ...stallForm, name: event.target.value })} required /></label>
            <label><span>Loại gian</span><select value={stallForm.type} onChange={(event) => setStallForm({ ...stallForm, type: event.target.value as StallType })}>{stallTypes.map((value) => <option key={value} value={value}>{typeLabel(value)}</option>)}</select></label>
            <label><span>Diện tích (m²)</span><input type="number" min="0.01" step="0.01" value={stallForm.sizeM2} onChange={(event) => setStallForm({ ...stallForm, sizeM2: Number(event.target.value) })} required /></label>
            <label><span>Giá thuê tháng</span><input type="number" min="0" step="1000" value={stallForm.monthlyPrice} onChange={(event) => setStallForm({ ...stallForm, monthlyPrice: Number(event.target.value) })} required /></label>
            <label><span>Tiền cọc</span><input type="number" min="0" step="1000" value={stallForm.depositAmount} onChange={(event) => setStallForm({ ...stallForm, depositAmount: Number(event.target.value) })} required /></label>
            <label><span>Trạng thái</span><select value={stallForm.status} onChange={(event) => setStallForm({ ...stallForm, status: event.target.value as StallStatus })}>{stallStatuses.map((value) => <option key={value} value={value}>{statusLabel(value)}</option>)}</select></label>
            <label><span>Hàng floor map</span><input type="number" min={1} value={stallForm.gridRow} onChange={(event) => setStallForm({ ...stallForm, gridRow: Number(event.target.value) })} required /></label>
            <label><span>Cột floor map</span><input type="number" min={1} value={stallForm.gridCol} onChange={(event) => setStallForm({ ...stallForm, gridCol: Number(event.target.value) })} required /></label>
            <label className="span-two"><span>URL ảnh</span><input value={stallForm.imageUrl} onChange={(event) => setStallForm({ ...stallForm, imageUrl: event.target.value })} /></label>
          </div>
          <label><span>Mô tả</span><textarea rows={3} value={stallForm.description} onChange={(event) => setStallForm({ ...stallForm, description: event.target.value })} /></label>
          <div className="management-actions">
            <button className="primary-button" type="submit" disabled={saving || areas.length === 0}><PlusCircle size={17} />{saving ? 'Đang lưu...' : editingStallId ? 'Lưu thay đổi' : 'Tạo gian hàng'}</button>
            {editingStallId ? <button className="secondary-button" type="button" onClick={resetStallForm}><XCircle size={17} />Hủy sửa</button> : null}
          </div>
        </form>

        <section className="management-card">
          <div className="management-card-heading"><span><Store size={19} /></span><div><h2>Danh sách gian hàng</h2><p>{stalls.length} gian · xóa được bảo vệ khi đã có nghiệp vụ.</p></div></div>
          {loading ? <div className="chart-loading">Đang tải dữ liệu...</div> : (
            <div className="table-scroll">
              <table className="admin-table management-table">
                <thead><tr><th>Mã</th><th>Tên gian</th><th>Khu</th><th>Loại</th><th>Diện tích</th><th>Giá thuê</th><th>Trạng thái</th><th>Thao tác</th></tr></thead>
                <tbody>{stalls.map((stall) => (
                  <tr key={stall.id}>
                    <td><strong>{stall.code}</strong></td><td>{stall.name}</td><td>{stall.areaCode}</td><td>{typeLabel(stall.type)}</td><td>{stall.sizeM2} m²</td><td>{formatVnd(stall.monthlyPrice)}</td><td>{statusLabel(stall.status)}</td>
                    <td><div className="row-actions"><button type="button" onClick={() => editStall(stall)}><Edit3 size={15} />Sửa</button><button type="button" className="danger" onClick={() => void handleDeleteStall(stall)}><Trash2 size={15} />Xóa</button></div></td>
                  </tr>
                ))}</tbody>
              </table>
            </div>
          )}
        </section>
      </main>
    </div>
  )
}
