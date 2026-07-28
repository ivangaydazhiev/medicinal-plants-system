import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { getAllPlants } from '../api/api'
import './PlantsPage.css'

function SkeletonCard() {
  return (
    <div className="skeleton-card">
      <div className="skeleton-image" />
      <div className="skeleton-body">
        <div className="skeleton-line medium" />
        <div className="skeleton-line short" />
        <div className="skeleton-badge" />
      </div>
    </div>
  )
}

function PlantsPage() {
  const [plants, setPlants] = useState([])
  const [loading, setLoading] = useState(true)
  const [search, setSearch] = useState('')

  useEffect(() => {
    getAllPlants()
      .then(res => setPlants(res.data))
      .catch(console.error)
      .finally(() => setLoading(false))
  }, [])

  const filtered = plants.filter(p =>
    p.name?.toLowerCase().includes(search.toLowerCase()) ||
    p.latinName?.toLowerCase().includes(search.toLowerCase())
  )

  return (
    <div className="fade-up">

      <div className="plants-page-hero">
        <div className="plants-hero-inner">
          <div className="plants-hero-eyebrow">
            <span className="plants-hero-dot" />
            Каталог
          </div>
          <h1>Каталог с лечебни<br /><em>растения</em></h1>
          <p>Разгледай всички лечебни растения с подробна информация и свойства</p>
          <div className="plants-search-bar">
            <input
              type="text"
              placeholder="Търси по име или латинско наименование..."
              value={search}
              onChange={e => setSearch(e.target.value)}
            />
          </div>
        </div>
      </div>

      <div className="plants-page">

        {loading ? (
          <div className="plants-loading-grid">
            {Array.from({ length: 8 }).map((_, i) => <SkeletonCard key={i} />)}
          </div>
        ) : (
          <>
            <p className="plants-count">
              {search
                ? `${filtered.length} резултата за „${search}"`
                : `${plants.length} растения в каталога`}
            </p>

            {filtered.length === 0 ? (
              <div className="plants-empty">
                <div className="plants-empty-icon">🌿</div>
                <p>Няма намерени растения за „{search}"</p>
              </div>
            ) : (
              <div className="plants-grid">
                {filtered.map(plant => (
                  <Link
                    key={plant.name}
                    to={`/plants/${encodeURIComponent(plant.name)}`}
                    className="plant-card-link"
                  >
                    <div className="plant-card">
                      {plant.imageUrl ? (
                        <img
                          src={plant.imageUrl}
                          alt={plant.name}
                          className="plant-card-image"
                          onError={e => { e.target.style.display = 'none' }}
                        />
                      ) : (
                        <div className="plant-card-placeholder">🌿</div>
                      )}
                      <div className="plant-card-body">
                        <h3 className="plant-card-name">{plant.name}</h3>
                        {plant.latinName && (
                          <p className="plant-card-latin">{plant.latinName}</p>
                        )}
                        <div className="plant-card-footer">
                          {plant.familyName && (
                            <span className="badge">{plant.familyName}</span>
                          )}
                          {plant.conservationStatus && (
                            <span className="badge badge-gold">{plant.conservationStatus}</span>
                          )}
                        </div>
                      </div>
                    </div>
                  </Link>
                ))}
              </div>
            )}
          </>
        )}

      </div>
    </div>
  )
}

export default PlantsPage