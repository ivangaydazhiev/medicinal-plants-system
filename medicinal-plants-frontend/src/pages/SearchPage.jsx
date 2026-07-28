import { useEffect, useState } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import {
  getAllSymptoms,
  getAllDiseases,
  getAllProperties,
  getPlantsBySymptom,
  getPlantsByDisease,
  getPlantsByProperty,
  getPlantsByRegion,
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

const TABS = [
  { key: 'symptom', label: 'Симптом', icon: '🩺' },
  { key: 'disease', label: 'Болест', icon: '🏥' },
  { key: 'property', label: 'Свойство', icon: '💊' },
  { key: 'region', label: 'Регион', icon: '📍' },
]

function SearchPage() {
  const [searchParams, setSearchParams] = useSearchParams()
  const tab = searchParams.get('tab') || 'symptom'
  const selected = searchParams.get('value') || ''

  const [symptoms, setSymptoms] = useState([])
  const [diseases, setDiseases] = useState([])
  const [properties, setProperties] = useState([])
  const [results, setResults] = useState([])
  const [loading, setLoading] = useState(false)
  const [searched, setSearched] = useState(false)
  const [filterSearch, setFilterSearch] = useState('')

  useEffect(() => {
    getAllSymptoms().then(res => setSymptoms(res.data)).catch(console.error)
    getAllDiseases().then(res => setDiseases(res.data)).catch(console.error)
    getAllProperties().then(res => setProperties(res.data)).catch(console.error)
  }, [])

  useEffect(() => {
    if (selected) doSearch(tab, selected)
  }, [])

  const doSearch = (currentTab, value) => {
    if (!value) return
    setLoading(true)
    setSearched(false)

    const searchValue = currentTab === 'region'
      ? Object.entries(REGION_LABELS).find(([, v]) => v === value)?.[0] || value
      : value

    const call = {
      symptom: () => getPlantsBySymptom(searchValue),
      disease: () => getPlantsByDisease(searchValue),
      property: () => getPlantsByProperty(searchValue),
      region: () => getPlantsByRegion(searchValue),
    }[currentTab]

    call()
      .then(res => setResults(res.data))
      .catch(console.error)
      .finally(() => { setLoading(false); setSearched(true) })
  }

  const handleTabChange = (newTab) => {
    setSearchParams({ tab: newTab })
    setResults([])
    setSearched(false)
    setFilterSearch('')
  }

  const handleOptionSelect = (value) => {
    setSearchParams({ tab, value })
    doSearch(tab, value)
  }

  const getRawOptions = () => {
    if (tab === 'symptom') return symptoms
    if (tab === 'disease') return diseases
    if (tab === 'property') return properties
    if (tab === 'region') return REGIONS.map(r => REGION_LABELS[r] || r)
    return []
  }

  const filteredOptions = getRawOptions().filter(opt =>
    opt.toLowerCase().includes(filterSearch.toLowerCase())
  )

  return (
    <div className="fade-up">

      <div className="search-page-hero">
        <div className="search-hero-inner">
          <div className="search-hero-eyebrow">
            <span className="search-hero-dot" />
            Семантично търсене
          </div>
          <h1>Намери лечебно<br /><em>растение</em></h1>
          <p>Търси по симптом, болест, свойство или регион</p>
        </div>
      </div>

      <div className="search-page">

       
        <div className="search-panel">

          
          <div className="search-tabs">
            {TABS.map(t => (
              <button
                key={t.key}
                className={`search-tab ${tab === t.key ? 'active' : ''}`}
                onClick={() => handleTabChange(t.key)}
              >
                <span className="search-tab-icon">{t.icon}</span>
                <span className="search-tab-label">{t.label}</span>
                {tab === t.key && <span className="search-tab-dot" />}
              </button>
            ))}
          </div>

        
          <div className="search-options-wrap">
            <div className="search-filter-input">
              <span>🔍</span>
              <input
                type="text"
                placeholder={`Филтрирай ${TABS.find(t2 => t2.key === tab)?.label.toLowerCase()}и...`}
                value={filterSearch}
                onChange={e => setFilterSearch(e.target.value)}
              />
              {filterSearch && (
                <button onClick={() => setFilterSearch('')} className="search-filter-clear">✕</button>
              )}
            </div>

            <div className="search-option-pills">
              {filteredOptions.length === 0 ? (
                <p className="search-no-options">Няма съвпадения</p>
              ) : (
                filteredOptions.map(opt => (
                  <button
                    key={opt}
                    className={`search-option-pill ${selected === opt ? 'active' : ''}`}
                    onClick={() => handleOptionSelect(opt)}
                  >
                    {opt}
                    {selected === opt && <span className="pill-check">✓</span>}
                  </button>
                ))
              )}
            </div>
          </div>
        </div>

       
        {loading && (
          <div className="search-loading">
            <div className="search-loading-inner">
              {[0, 1, 2, 3, 4, 5].map(i => (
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
        )}

        
        {!loading && searched && (
          <div className="search-results fade-up">

            <div className="search-results-header">
              <div>
                <h2>
                  {results.length > 0
                    ? `${results.length} растения`
                    : 'Няма резултати'}
                </h2>
                <p className="search-results-sub">за „{selected}"</p>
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
                        {plant.latinName && (
                          <p className="search-card-latin">{plant.latinName}</p>
                        )}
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
                <p>Няма намерени растения за „{selected}"</p>
              </div>
            )}
          </div>
        )}

      </div>
    </div>
  )
}

export default SearchPage