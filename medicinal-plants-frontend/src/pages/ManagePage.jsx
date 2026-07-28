import { useEffect, useState } from 'react'
import './ManagePage.css'

const API = 'http://localhost:8080/api'

const EMPTY_FORM = {
  name: '', latinName: '', familyName: '',
  description: '', bloomingPeriod: '', dosage: '', imageUrl: '',
}

const FIELD_META = [
  { key: 'name',           label: 'Име на български',      placeholder: 'Напр. Риган',            required: true },
  { key: 'latinName',      label: 'Латинско наименование', placeholder: 'Напр. Origanum vulgare'  },
  { key: 'familyName',     label: 'Семейство',             placeholder: 'Напр. Lamiaceae'         },
  { key: 'bloomingPeriod', label: 'Период на цъфтеж',      placeholder: 'Напр. Юни – Август'      },
  { key: 'imageUrl',       label: 'URL на изображение',    placeholder: 'https://...'             },
]

export default function ManagePage() {
  const [activeTab,     setActiveTab]     = useState('add')

  const [addForm,       setAddForm]       = useState(EMPTY_FORM)
  const [addStatus,     setAddStatus]     = useState(null)
  const [addLoading,    setAddLoading]    = useState(false)

 
  const [plants,        setPlants]        = useState([])
  const [plantsLoading, setPlantsLoading] = useState(false)
  const [filter,        setFilter]        = useState('')
  const [confirmDel,    setConfirmDel]    = useState(null) // plant name
  const [deleteLoading, setDeleteLoading] = useState(null) // plant name
  const [deleteStatus,  setDeleteStatus]  = useState(null)

  useEffect(() => {
    if (activeTab === 'delete') loadPlants()
  }, [activeTab])

  const loadPlants = () => {
    setPlantsLoading(true)
    fetch(`${API}/plants`)
      .then(r => r.json())
      .then(data => setPlants(data))
      .catch(console.error)
      .finally(() => setPlantsLoading(false))
  }

  const handleAdd = async () => {
    if (!addForm.name.trim()) return
    setAddLoading(true)
    setAddStatus(null)
    try {
      const params = new URLSearchParams()
      Object.entries(addForm).forEach(([k, v]) => { if (v.trim()) params.append(k, v.trim()) })
      const res  = await fetch(`${API}/agents/ontology/add?${params}`, { method: 'POST' })
      const text = await res.text()
      setAddStatus({ ok: true, message: text })
      setAddForm(EMPTY_FORM)
    } catch {
      setAddStatus({ ok: false, message: 'Грешка при добавяне.' })
    } finally {
      setAddLoading(false)
    }
  }

  
  const handleDelete = async (plantName) => {
    setDeleteLoading(plantName)
    setDeleteStatus(null)
    try {
      const res  = await fetch(
        `${API}/agents/ontology/delete/${encodeURIComponent(plantName)}`,
        { method: 'DELETE' }
      )
      const text = await res.text()
      setPlants(prev => prev.filter(p => p.name !== plantName))
      setDeleteStatus({ ok: true, message: text })
    } catch {
      setDeleteStatus({ ok: false, message: 'Грешка при изтриване.' })
    } finally {
      setDeleteLoading(null)
      setConfirmDel(null)
    }
  }

  const filteredPlants = plants.filter(p =>
    p.name?.toLowerCase().includes(filter.toLowerCase()) ||
    p.latinName?.toLowerCase().includes(filter.toLowerCase())
  )

  return (
    <div className="fade-up">

      
      <div className="manage-hero">
        <div className="manage-hero-inner">
          <div className="manage-hero-eyebrow">
            <span className="manage-hero-dot" />
            Администрация
          </div>
          <h1>Управление на<br /><em>онтологията</em></h1>
          <p>Добави или изтрий лечебни растения от онтологията в реално време чрез FIPA агенти.</p>
        </div>
      </div>

      <div className="manage-page">

       
        <div className="manage-tabs-wrap">
          <div className="manage-tabs">
            <button
              className={`manage-tab ${activeTab === 'add' ? 'active' : ''}`}
              onClick={() => { setActiveTab('add'); setAddStatus(null) }}
            >
              <span>➕</span> Добави растение
            </button>
            <button
              className={`manage-tab ${activeTab === 'delete' ? 'active' : ''}`}
              onClick={() => { setActiveTab('delete'); setDeleteStatus(null) }}
            >
              <span>🗑️</span> Изтрий растение
            </button>
          </div>
        </div>

      
        {activeTab === 'add' && (
          <div className="manage-add fade-up">

            <div className="manage-section-header">
              <h2>Добави ново растение</h2>
              <p>Попълни полетата по-долу и добави растение в онтологията чрез FIPA агент.</p>
            </div>

            <div className="manage-form">

              <div className="manage-form-group">
                <div className="manage-group-label">📋 Основна информация</div>
                <div className="manage-form-grid">
                  {FIELD_META.map(f => (
                    <div key={f.key} className="manage-field">
                      <label className="manage-label">
                        {f.label}
                        {f.required && <span className="manage-required"> *</span>}
                      </label>
                      <input
                        type="text"
                        placeholder={f.placeholder}
                        value={addForm[f.key]}
                        onChange={e => setAddForm(prev => ({ ...prev, [f.key]: e.target.value }))}
                        className={f.required && !addForm[f.key] ? 'field-empty' : ''}
                      />
                    </div>
                  ))}
                </div>
              </div>

              <div className="manage-form-group">
                <div className="manage-group-label">📝 Описание и дозировка</div>
                <div className="manage-field">
                  <label className="manage-label">Описание</label>
                  <textarea
                    placeholder="Кратко описание на растението..."
                    rows={3}
                    value={addForm.description}
                    onChange={e => setAddForm(prev => ({ ...prev, description: e.target.value }))}
                  />
                </div>
                <div className="manage-field" style={{ marginTop: 14 }}>
                  <label className="manage-label">Препоръчителна доза</label>
                  <textarea
                    placeholder="Напр. 1–2 чаени лъжички на чаша, 2–3 пъти дневно"
                    rows={2}
                    value={addForm.dosage}
                    onChange={e => setAddForm(prev => ({ ...prev, dosage: e.target.value }))}
                  />
                </div>
              </div>

              <div className="manage-form-footer">
                {addStatus && (
                  <div className={`manage-result ${addStatus.ok ? 'manage-result-ok' : 'manage-result-err'}`}>
                    {addStatus.ok ? '✅' : '❌'} {addStatus.message}
                  </div>
                )}
                <div className="manage-form-actions">
                  <button
                    className="btn-secondary"
                    onClick={() => { setAddForm(EMPTY_FORM); setAddStatus(null) }}
                    disabled={addLoading}
                  >
                    Изчисти
                  </button>
                  <button
                    className="btn-primary manage-submit-btn"
                    onClick={handleAdd}
                    disabled={addLoading || !addForm.name.trim()}
                  >
                    {addLoading
                      ? <><span className="manage-spinner" /> Добавяне...</>
                      : '➕ Добави в онтологията'
                    }
                  </button>
                </div>
              </div>

            </div>

            <div className="manage-info-card">
              <div className="manage-info-header">
                <span>ℹ️</span>
                <h3>Как работи системата</h3>
              </div>
              <hr className="divider" />
              <ul className="manage-info-list">
                <li>Промените се записват на диска автоматично</li>
                <li>Растенията се запазват след рестарт на сървъра</li>
                <li>Агентите комуникират чрез FIPA ACL съобщения</li>
                <li>Операциите се записват в историята на търсенията</li>
              </ul>
            </div>

          </div>
        )}

        
        {activeTab === 'delete' && (
          <div className="manage-delete fade-up">

            <div className="manage-section-header">
              <h2>Изтрий растение</h2>
              <p>Намери растението в списъка и го премахни от онтологията. Действието е необратимо.</p>
            </div>

           
            <div className="manage-filter">
              <span className="manage-filter-icon">🔍</span>
              <input
                type="text"
                placeholder="Търси растение за изтриване..."
                value={filter}
                onChange={e => { setFilter(e.target.value); setConfirmDel(null) }}
              />
              {filter && (
                <button className="manage-filter-clear" onClick={() => setFilter('')}>✕</button>
              )}
            </div>

            {deleteStatus && (
              <div className={`manage-result ${deleteStatus.ok ? 'manage-result-ok' : 'manage-result-err'}`}
                style={{ marginBottom: 16 }}>
                {deleteStatus.ok ? '✅' : '❌'} {deleteStatus.message}
              </div>
            )}

           
            {plantsLoading ? (
              <div className="manage-empty">
                <div className="manage-empty-icon">🌿</div>
                <p>Зареждане на растенията...</p>
              </div>
            ) : filteredPlants.length === 0 ? (
              <div className="manage-empty">
                <div className="manage-empty-icon">{filter ? '🔍' : '🌿'}</div>
                <p>{filter ? `Няма растения за „${filter}"` : 'Няма растения в каталога'}</p>
              </div>
            ) : (
              <div className="manage-plant-list">
                <p className="manage-list-count">{filteredPlants.length} растения</p>

                {filteredPlants.map(plant => (
                  <div key={plant.name} className="manage-plant-row">

                    {/* Thumbnail */}
                    <div className="manage-plant-media">
                      {plant.imageUrl
                        ? <img src={plant.imageUrl} alt={plant.name}
                            onError={e => { e.target.style.display = 'none' }} />
                        : <span>🌿</span>
                      }
                    </div>

                    
                    <div className="manage-plant-info">
                      <p className="manage-plant-name">{plant.name}</p>
                      {plant.latinName && (
                        <p className="manage-plant-latin">{plant.latinName}</p>
                      )}
                    </div>

                    {plant.familyName && (
                      <span className="badge manage-plant-badge">{plant.familyName}</span>
                    )}

                    
                    {confirmDel === plant.name ? (
                      <div className="manage-confirm">
                        <span className="manage-confirm-label">Сигурен ли си?</span>
                        <button
                          className="btn-danger manage-confirm-btn"
                          onClick={() => handleDelete(plant.name)}
                          disabled={deleteLoading === plant.name}
                        >
                          {deleteLoading === plant.name
                            ? <><span className="manage-spinner manage-spinner-sm" /> Изтриване...</>
                            : 'Да, изтрий'
                          }
                        </button>
                        <button
                          className="btn-secondary manage-confirm-btn"
                          onClick={() => setConfirmDel(null)}
                          disabled={deleteLoading === plant.name}
                        >
                          Отказ
                        </button>
                      </div>
                    ) : (
                      <button
                        className="manage-delete-btn"
                        onClick={() => setConfirmDel(plant.name)}
                        title="Изтрий"
                        disabled={!!deleteLoading}
                      >
                        🗑️
                      </button>
                    )}

                  </div>
                ))}
              </div>
            )}

          </div>
        )}

      </div>
    </div>
  )
}