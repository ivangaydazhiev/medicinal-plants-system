import { useEffect, useState, useRef } from 'react'
import {
  getAllPlants, addPlant, deletePlant,
  getPropertyOptions, getDiseaseOptions, getSymptomOptions,
  getPreparationOptions, getCompoundOptions, getPlantPartOptions,
  getConservationStatusOptions, getRegionOptions, getHabitatOptions,
} from '../api/api'
import './ManagePage.css'

const EMPTY_FORM = {
  name: '', latinName: '', familyName: '',
  description: '', bloomingPeriod: '', dosage: '', imageUrl: '',
  conservationStatus: '',
  plantParts: [], properties: [], diseases: [], symptoms: [],
  preparations: [], compounds: [], regions: [], habitats: [],
}

const FIELD_META = [
  { key: 'name',           label: 'Име на български',      placeholder: 'Напр. Риган',            required: true },
  { key: 'latinName',      label: 'Латинско наименование', placeholder: 'Напр. Origanum vulgare'  },
  { key: 'familyName',     label: 'Семейство',             placeholder: 'Напр. Lamiaceae'         },
  { key: 'bloomingPeriod', label: 'Период на цъфтеж',      placeholder: 'Напр. Юни – Август'      },
  { key: 'imageUrl',       label: 'URL на изображение',    placeholder: 'https://...'             },
]

// --- Преизползваем компонент: dropdown с филтриращ multi-select, по модела на SearchPage ---
// options: [{ value, label }], selected: [value, value, ...]
function FilterableMultiSelect({ label, options, selected, onToggle, placeholder }) {
  const [open, setOpen] = useState(false)
  const [filterText, setFilterText] = useState('')
  const wrapperRef = useRef(null)

  useEffect(() => {
    const handleClickOutside = (e) => {
      if (wrapperRef.current && !wrapperRef.current.contains(e.target)) {
        setOpen(false)
        setFilterText('')
      }
    }
    document.addEventListener('mousedown', handleClickOutside)
    return () => document.removeEventListener('mousedown', handleClickOutside)
  }, [])

  const filteredOptions = options.filter(opt =>
    opt.label.toLowerCase().includes(filterText.toLowerCase())
  )

  const findLabel = (value) => options.find(o => o.value === value)?.label || value

  const removeChip = (e, value) => {
    e.stopPropagation()
    onToggle(value)
  }

  return (
    <div className="manage-field manage-dropdown-wrap" style={{ marginTop: 14 }} ref={wrapperRef}>
      <label className="manage-label">
        {label}
        {selected.length > 0 && (
          <span className="manage-selected-count"> ({selected.length} избрани)</span>
        )}
      </label>

      <button
        type="button"
        className={`manage-dropdown-trigger ${open ? 'open' : ''}`}
        onClick={() => setOpen(prev => !prev)}
      >
        {selected.length === 0 ? (
          <span className="manage-dropdown-placeholder">
            {placeholder || `— избери ${label.toLowerCase()} —`}
          </span>
        ) : (
          <div className="manage-chip-row" style={{ margin: 0 }}>
            {selected.map(val => (
              <span key={val} className="manage-chip active" onClick={(e) => removeChip(e, val)}>
                {findLabel(val)} ✕
              </span>
            ))}
          </div>
        )}
        <span className="manage-dropdown-arrow">{open ? '▲' : '▼'}</span>
      </button>

      {open && (
        <div className="manage-dropdown-panel">
          <div className="manage-filter-input">
            <span>🔍</span>
            <input
              type="text"
              autoFocus
              placeholder="Търси..."
              value={filterText}
              onChange={e => setFilterText(e.target.value)}
            />
            {filterText && (
              <button
                type="button"
                className="manage-filter-clear"
                onClick={() => setFilterText('')}
              >
                ✕
              </button>
            )}
          </div>

          <div className="manage-option-pills">
            {filteredOptions.length === 0 ? (
              <p className="manage-no-options">Няма съвпадения</p>
            ) : (
              filteredOptions.map(opt => (
                <button
                  key={opt.value}
                  type="button"
                  className={`manage-option-pill ${selected.includes(opt.value) ? 'active' : ''}`}
                  onClick={() => onToggle(opt.value)}
                >
                  {opt.label}
                  {selected.includes(opt.value) && <span className="pill-check">✓</span>}
                </button>
              ))
            )}
          </div>
        </div>
      )}
    </div>
  )
}

export default function ManagePage() {
  const [activeTab,     setActiveTab]     = useState('add')

  const [addForm,       setAddForm]       = useState(EMPTY_FORM)
  const [addStatus,     setAddStatus]     = useState(null)
  const [addLoading,    setAddLoading]    = useState(false)

  const [options, setOptions] = useState({
    properties: [], diseases: [], symptoms: [], preparations: [],
    compounds: [], plantParts: [], conservationStatuses: [],
    regions: [], habitats: [],
  })
  const [optionsLoading, setOptionsLoading] = useState(true)

  const [plants,        setPlants]        = useState([])
  const [plantsLoading, setPlantsLoading] = useState(false)
  const [filter,        setFilter]        = useState('')
  const [confirmDel,    setConfirmDel]    = useState(null)
  const [deleteLoading, setDeleteLoading] = useState(null)
  const [deleteStatus,  setDeleteStatus]  = useState(null)

  useEffect(() => {
    setOptionsLoading(true)
    Promise.all([
      getPropertyOptions(), getDiseaseOptions(), getSymptomOptions(),
      getPreparationOptions(), getCompoundOptions(), getPlantPartOptions(),
      getConservationStatusOptions(), getRegionOptions(), getHabitatOptions(),
    ])
      .then(([props, diseases, symptoms, preps, compounds, parts, statuses, regions, habitats]) => {
        setOptions({
          properties: props.data,
          diseases: diseases.data,
          symptoms: symptoms.data,
          preparations: preps.data,
          compounds: compounds.data,
          plantParts: parts.data,
          conservationStatuses: statuses.data,
          regions: regions.data,
          habitats: habitats.data,
        })
      })
      .catch(console.error)
      .finally(() => setOptionsLoading(false))
  }, [])

  useEffect(() => {
    if (activeTab === 'delete') loadPlants()
  }, [activeTab])

  const loadPlants = () => {
    setPlantsLoading(true)
    getAllPlants()
      .then(res => setPlants(res.data))
      .catch(console.error)
      .finally(() => setPlantsLoading(false))
  }

  const toggleMulti = (field, value) => {
    setAddForm(prev => ({
      ...prev,
      [field]: prev[field].includes(value)
        ? prev[field].filter(v => v !== value)
        : [...prev[field], value],
    }))
  }

  const handleAdd = async () => {
    if (!addForm.name.trim()) return
    setAddLoading(true)
    setAddStatus(null)
    try {
      const payload = {
        ...addForm,
        name: addForm.name.trim(),
        latinName: addForm.latinName.trim(),
        familyName: addForm.familyName.trim(),
        description: addForm.description.trim(),
        bloomingPeriod: addForm.bloomingPeriod.trim(),
        dosage: addForm.dosage.trim(),
        imageUrl: addForm.imageUrl.trim(),
      }
      const res = await addPlant(payload)
      setAddStatus({ ok: true, message: res.data })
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
      const res = await deletePlant(plantName)
      setPlants(prev => prev.filter(p => p.name !== plantName))
      setDeleteStatus({ ok: true, message: res.data })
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
                  <div className="manage-field">
                    <label className="manage-label">Природозащитен статут</label>
                    <select
                      value={addForm.conservationStatus}
                      onChange={e => setAddForm(prev => ({ ...prev, conservationStatus: e.target.value }))}
                    >
                      <option value="">— избери статут —</option>
                      {options.conservationStatuses.map(o => (
                        <option key={o.value} value={o.value}>{o.label}</option>
                      ))}
                    </select>
                  </div>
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

              {optionsLoading ? (
                <p style={{ fontSize: 13, color: 'var(--text-muted)', fontStyle: 'italic', padding: '12px 0' }}>
                  Зареждане на онтологичните опции...
                </p>
              ) : (
                <>
                  <div className="manage-form-group">
                    <div className="manage-group-label">🩺 Медицински връзки</div>

                    <FilterableMultiSelect
                      label="Лечебни свойства"
                      options={options.properties}
                      selected={addForm.properties}
                      onToggle={(v) => toggleMulti('properties', v)}
                      placeholder="Филтрирай свойства..."
                    />
                    <FilterableMultiSelect
                      label="Лекувани заболявания"
                      options={options.diseases}
                      selected={addForm.diseases}
                      onToggle={(v) => toggleMulti('diseases', v)}
                      placeholder="Филтрирай заболявания..."
                    />
                    <FilterableMultiSelect
                      label="Облекчавани симптоми"
                      options={options.symptoms}
                      selected={addForm.symptoms}
                      onToggle={(v) => toggleMulti('symptoms', v)}
                      placeholder="Филтрирай симптоми..."
                    />
                    <FilterableMultiSelect
                      label="Начин на приготвяне"
                      options={options.preparations}
                      selected={addForm.preparations}
                      onToggle={(v) => toggleMulti('preparations', v)}
                      placeholder="Филтрирай..."
                    />
                    <FilterableMultiSelect
                      label="Използвана част от растението"
                      options={options.plantParts}
                      selected={addForm.plantParts}
                      onToggle={(v) => toggleMulti('plantParts', v)}
                      placeholder="Филтрирай..."
                    />
                    <FilterableMultiSelect
                      label="Химични съединения"
                      options={options.compounds}
                      selected={addForm.compounds}
                      onToggle={(v) => toggleMulti('compounds', v)}
                      placeholder="Филтрирай съединения..."
                    />
                  </div>

                  <div className="manage-form-group">
                    <div className="manage-group-label">🗺️ Разпространение</div>
                    <FilterableMultiSelect
                      label="Региони в България"
                      options={options.regions}
                      selected={addForm.regions}
                      onToggle={(v) => toggleMulti('regions', v)}
                      placeholder="Филтрирай региони..."
                    />
                    <FilterableMultiSelect
                      label="Местообитание"
                      options={options.habitats}
                      selected={addForm.habitats}
                      onToggle={(v) => toggleMulti('habitats', v)}
                      placeholder="Филтрирай..."
                    />
                  </div>
                </>
              )}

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
                <li>Агентите комуникират чрез FIPA ACL съобщения (JSON payload)</li>
                <li>Избраните свойства/болести/симптоми стават реални OWL restriction-и</li>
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