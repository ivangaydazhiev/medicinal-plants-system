import { useEffect, useLayoutEffect, useRef, useState } from 'react'
import { createPortal } from 'react-dom'
import { Link } from 'react-router-dom'
import {
  getAllSymptoms,
  getAllDiseases,
  getAllProperties,
  getPlantsBySymptom,
  getPlantsByDisease,
  getPlantsByProperty,
  getPlantsByRegion,
  getPlantsBySymptomAndDisease,
  getPlantsByConservationStatus,
  getToxicPlants,
} from '../api/api'
import './SearchPage.css'

const REGIONS = [
  'BalkanMountains', 'Rhodopes', 'Rila', 'Pirin', 'ThracianPlain', 'DunabaiPlain',
]

const REGION_LABELS = {
  BalkanMountains: 'Стара планина',
  Rhodopes: 'Родопи',
  Rila: 'Рила',
  Pirin: 'Пирин',
  ThracianPlain: 'Тракийска низина',
  DunabaiPlain: 'Дунавска равнина',
}

const CONSERVATION_STATUSES = [
  { value: 'NotProtected', label: 'Незащитен' },
  { value: 'Protected', label: 'Защитен' },
  { value: 'Rare', label: 'Рядък' },
]

const RIGHT_TABS = [
  { key: 'property', label: 'Свойство', icon: '💊' },
  { key: 'region', label: 'Регион', icon: '📍' },
  { key: 'conservation', label: 'Статут', icon: '🛡️' },
  { key: 'toxic', label: 'Токсичност', icon: '☠️' },
]

function FilterableDropdown({ label, options, value, onChange, placeholder }) {
  const [isOpen, setIsOpen] = useState(false)
  const [filterText, setFilterText] = useState('')
  const [panelStyle, setPanelStyle] = useState({})
  const containerRef = useRef(null)
  const panelRef = useRef(null)
  const inputRef = useRef(null) // NEW

  useEffect(() => {
    const handleClickOutside = (e) => {
      const clickedInsideTrigger = containerRef.current && containerRef.current.contains(e.target)
      const clickedInsidePanel = panelRef.current && panelRef.current.contains(e.target)
      if (!clickedInsideTrigger && !clickedInsidePanel) {
        setIsOpen(false)
        setFilterText('')
      }
    }
    document.addEventListener('mousedown', handleClickOutside)
    return () => document.removeEventListener('mousedown', handleClickOutside)
  }, [])

  useLayoutEffect(() => {
    if (!isOpen || !containerRef.current) return

    const updatePosition = () => {
      const rect = containerRef.current.getBoundingClientRect()
      const panelWidth = Math.min(680, Math.max(rect.width, window.innerWidth * 0.5))
      let left = rect.left
      if (left + panelWidth > window.innerWidth - 16) {
        left = window.innerWidth - panelWidth - 16
      }
      if (left < 16) left = 16

      setPanelStyle({
        position: 'fixed',
        top: rect.bottom + 6,
        left,
        width: panelWidth,
      })
    }

    updatePosition()
    
    inputRef.current?.focus({ preventScroll: true })

    window.addEventListener('resize', updatePosition)
    window.addEventListener('scroll', updatePosition, true)
    return () => {
      window.removeEventListener('resize', updatePosition)
      window.removeEventListener('scroll', updatePosition, true)
    }
  }, [isOpen])

  const filteredOptions = options.filter(opt =>
    opt.toLowerCase().includes(filterText.toLowerCase())
  )

  const handleSelect = (opt) => {
    onChange(opt === value ? '' : opt)
    setIsOpen(false)
    setFilterText('')
  }

  return (
    <div className="dropdown-field" ref={containerRef}>
      <label className="manage-label" style={{ marginBottom: 6, display: 'block' }}>{label}</label>

      <button
        type="button"
        className={`dropdown-trigger ${isOpen ? 'open' : ''}`}
        onClick={() => setIsOpen(prev => !prev)}
      >
        <span className={value ? 'dropdown-trigger-value' : 'dropdown-trigger-placeholder'}>
          {value || placeholder || 'Избери...'}
        </span>
        <span className="dropdown-trigger-icon">{isOpen ? '▲' : '▼'}</span>
      </button>

      {isOpen && createPortal(
        <div className="dropdown-panel dropdown-panel-portal" ref={panelRef} style={panelStyle}>
          <div className="search-filter-input" style={{ marginBottom: 8 }}>
            <span>🔍</span>
            <input
              ref={inputRef}
              type="text"
              placeholder="Филтрирай..."
              value={filterText}
              onChange={e => setFilterText(e.target.value)}
            />
            {filterText && (
              <button
                type="button"
                className="search-filter-clear"
                onClick={() => setFilterText('')}
              >
                ✕
              </button>
            )}
          </div>

          <div className="dropdown-options">
            {filteredOptions.length === 0 ? (
              <p className="search-no-options">Няма съвпадения</p>
            ) : (
              filteredOptions.map(opt => (
                <button
                  key={opt}
                  type="button"
                  className={`dropdown-option ${value === opt ? 'active' : ''}`}
                  onClick={() => handleSelect(opt)}
                >
                  {opt}
                  {value === opt && <span className="pill-check">✓</span>}
                </button>
              ))
            )}
          </div>
        </div>,
        document.body
      )}
    </div>
  )
}

function ResultsGrid({ results, loading, searched, queryLabel }) {
  if (loading) {
    return (
      <div className="search-loading">
        <div className="search-loading-inner">
          {[0, 1, 2, 3].map(i => (
            <div key={i} className="search-skeleton">
              <div className="skeleton-image" />
              <div className="skeleton-body">
                <div className="skeleton-line medium" />
                <div className="skeleton-line short" />
              </div>
            </div>
          ))}
        </div>
      </div>
    )
  }

  if (!searched) return null

  return (
    <div className="search-results fade-up">
      <div className="search-results-header">
        <div>
          <h2>{results.length > 0 ? `${results.length} растения` : 'Няма резултати'}</h2>
          <p className="search-results-sub">за „{queryLabel}"</p>
        </div>
        {results.length > 0 && (
          <div className="search-results-count-badge">{results.length}</div>
        )}
      </div>

      {results.length > 0 ? (
        <div className="search-grid">
          {results.map((plant, i) => (
            <Link
              key={plant.name}
              to={`/plants/${encodeURIComponent(plant.name)}`}
              className="search-card-link"
              style={{ animationDelay: `${i * 50}ms` }}
            >
              <div className="search-card">
                <div className="search-card-media">
                  {plant.imageUrl ? (
                    <img
                      src={plant.imageUrl}
                      alt={plant.name}
                      className="search-card-image"
                      onError={e => { e.target.style.display = 'none' }}
                    />
                  ) : (
                    <div className="search-card-placeholder">🌿</div>
                  )}
                  <div className="search-card-overlay" />
                </div>
                <div className="search-card-body">
                  <h3>{plant.name}</h3>
                  {plant.latinName && <p className="search-card-latin">{plant.latinName}</p>}
                  {plant.properties?.length > 0 && (
                    <div className="search-card-tags">
                      {plant.properties.slice(0, 3).map(p => (
                        <span key={p} className="badge badge-gold">{p}</span>
                      ))}
                    </div>
                  )}
                </div>
                <div className="search-card-footer">
                  <span className="search-card-cta">Виж детайли →</span>
                </div>
              </div>
            </Link>
          ))}
        </div>
      ) : (
        <div className="search-empty">
          <div className="search-empty-icon">🌿</div>
          <p>Няма намерени растения за „{queryLabel}"</p>
        </div>
      )}
    </div>
  )
}

export default function SearchPage() {
  const [symptoms, setSymptoms] = useState([])
  const [diseases, setDiseases] = useState([])
  const [properties, setProperties] = useState([])

  const [selectedSymptom, setSelectedSymptom] = useState('')
  const [selectedDisease, setSelectedDisease] = useState('')
  const [leftResults, setLeftResults] = useState([])
  const [leftLoading, setLeftLoading] = useState(false)
  const [leftSearched, setLeftSearched] = useState(false)

  const [rightTab, setRightTab] = useState('property')
  const [selectedRight, setSelectedRight] = useState('')
  const [rightResults, setRightResults] = useState([])
  const [rightLoading, setRightLoading] = useState(false)
  const [rightSearched, setRightSearched] = useState(false)

  useEffect(() => {
    getAllSymptoms().then(res => setSymptoms(res.data)).catch(console.error)
    getAllDiseases().then(res => setDiseases(res.data)).catch(console.error)
    getAllProperties().then(res => setProperties(res.data)).catch(console.error)
  }, [])

  const runLeftSearch = () => {
    if (!selectedSymptom && !selectedDisease) return
    setLeftLoading(true)
    setLeftSearched(false)

    let call
    if (selectedSymptom && selectedDisease) {
      call = () => getPlantsBySymptomAndDisease(selectedSymptom, selectedDisease)
    } else if (selectedSymptom) {
      call = () => getPlantsBySymptom(selectedSymptom)
    } else {
      call = () => getPlantsByDisease(selectedDisease)
    }

    call()
      .then(res => setLeftResults(res.data))
      .catch(console.error)
      .finally(() => { setLeftLoading(false); setLeftSearched(true) })
  }

  const leftQueryLabel = [selectedSymptom, selectedDisease].filter(Boolean).join(' + ') || '—'

  const handleRightTabChange = (tab) => {
    setRightTab(tab)
    setSelectedRight('')
    setRightResults([])
    setRightSearched(false)
  }

  const runRightSearch = (value) => {
    setSelectedRight(value)
    setRightLoading(true)
    setRightSearched(false)

    let call
    if (rightTab === 'property') call = () => getPlantsByProperty(value)
    else if (rightTab === 'region') {
      const localName = Object.entries(REGION_LABELS).find(([, v]) => v === value)?.[0] || value
      call = () => getPlantsByRegion(localName)
    } else if (rightTab === 'toxic') {
      call = () => getToxicPlants()
    } else {
      const statusValue = CONSERVATION_STATUSES.find(s => s.label === value)?.value || value
      call = () => getPlantsByConservationStatus(statusValue)
    }

    call()
      .then(res => setRightResults(res.data))
      .catch(console.error)
      .finally(() => { setRightLoading(false); setRightSearched(true) })
  }

  const handleRightDropdownSelect = (value) => {
    if (!value) {
      setSelectedRight('')
      setRightResults([])
      setRightSearched(false)
      return
    }
    runRightSearch(value)
  }

  const getRightOptions = () => {
    if (rightTab === 'property') return properties
    if (rightTab === 'region') return REGIONS.map(r => REGION_LABELS[r] || r)
    if (rightTab === 'toxic') return []
    return CONSERVATION_STATUSES.map(s => s.label)
  }

  return (
    <div className="fade-up">

      <div className="search-page-hero">
        <div className="search-hero-inner">
          <div className="search-hero-eyebrow">
            <span className="search-hero-dot" />
            Семантично търсене
          </div>
          <h1>Намери лечебно<br /><em>растение</em></h1>
          <p>Комбинирай симптом и болест, или търси по свойство, регион, статут и токсичност</p>
        </div>
      </div>

      <div className="search-page search-page-split">

        <div className="search-column search-column-narrow">
          <div className="search-panel">
            <div className="search-column-header">
              <span className="search-column-icon">🩺</span>
              <div>
                <h3>Медицинско търсене</h3>
                <p>Избери симптом, болест, или и двете — резултатите съвпадат с всички избрани критерии</p>
              </div>
            </div>

            <div className="search-options-wrap search-options-wrap-wide">
              <FilterableDropdown
                label="Болест"
                options={diseases}
                value={selectedDisease}
                onChange={setSelectedDisease}
                placeholder="Избери болест..."
              />

              <FilterableDropdown
                label="Симптом"
                options={symptoms}
                value={selectedSymptom}
                onChange={setSelectedSymptom}
                placeholder="Избери симптом..."
              />

              <button
                className="btn-primary search-wide-submit"
                onClick={runLeftSearch}
                disabled={!selectedSymptom && !selectedDisease}
              >
                🔍 Търси
              </button>
            </div>
          </div>

          <ResultsGrid
            results={leftResults}
            loading={leftLoading}
            searched={leftSearched}
            queryLabel={leftQueryLabel}
          />
        </div>

        <div className="search-column search-column-side">
          <div className="search-panel search-panel-compact">
            <div className="search-column-header search-column-header-compact">
              <span className="search-column-icon">💊</span>
              <h3>Търсене по свойства</h3>
            </div>

            <div className="search-tabs search-tabs-grid">
              {RIGHT_TABS.map(t => (
                <button
                  key={t.key}
                  className={`search-tab ${rightTab === t.key ? 'active' : ''}`}
                  onClick={() => handleRightTabChange(t.key)}
                >
                  <span className="search-tab-icon">{t.icon}</span>
                  <span className="search-tab-label">{t.label}</span>
                </button>
              ))}
            </div>

            <div className="search-options-wrap">
              {rightTab === 'toxic' ? (
                <button
                  className="btn-primary"
                  style={{ width: '100%', justifyContent: 'center' }}
                  onClick={() => runRightSearch('Токсични растения')}
                >
                  ☠️ Покажи токсичните растения
                </button>
              ) : (
                <FilterableDropdown
                  label={RIGHT_TABS.find(t => t.key === rightTab)?.label}
                  options={getRightOptions()}
                  value={selectedRight}
                  onChange={handleRightDropdownSelect}
                  placeholder={`Избери ${RIGHT_TABS.find(t => t.key === rightTab)?.label.toLowerCase()}...`}
                />
              )}
            </div>
          </div>

          <ResultsGrid
            results={rightResults}
            loading={rightLoading}
            searched={rightSearched}
            queryLabel={selectedRight}
          />
        </div>
      </div>
    </div>
  )
}