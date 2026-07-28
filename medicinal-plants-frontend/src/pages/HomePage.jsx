import { useEffect, useState } from 'react'
import { useNavigate, Link } from 'react-router-dom'
import { getAllPlants } from '../api/api'
import './HomePage.css'

function HomePage() {
  const navigate = useNavigate()
  const [plants, setPlants] = useState([])

  useEffect(() => {
    getAllPlants()
      .then(res => setPlants(res.data.slice(0, 4)))
      .catch(console.error)
  }, [])

  return (
    <div className="home-container">

     
      <div className="hero">

        <div className="hero-content fade-up">

          
          <div className="hero-text">
            <div className="hero-eyebrow">
              <span className="hero-eyebrow-dot" />
              Семантична Онтология · България
            </div>

            <h1 className="hero-title">
              Лечебни
              <span className="hero-title-accent">Растения</span>
            </h1>

            <p className="hero-subtitle">
              Открий природните лечебни свойства на българската флора —
              идентификация по симптом, болест или регион чрез интелигентен агент.
            </p>

            <div className="hero-buttons">
              <button className="hero-btn-primary" onClick={() => navigate('/plants')}>
                Разгледай каталога
              </button>
              <button className="hero-btn-secondary" onClick={() => navigate('/search')}>
                Търси по симптом
              </button>
            </div>
          </div>
        </div>
      </div>

      <div className="cards-section">
        <div className="section-header">
          <div className="section-eyebrow">Функционалност</div>
          <h2 className="section-title">
            Какво можеш да <em>направиш</em>
          </h2>
        </div>

        <div className="cards-grid">
          <div className="feature-card">
            <div className="card-icon-wrap">🔍</div>
            <h3 className="card-title">Идентификация</h3>
            <p className="card-text">
              Намери лечебно растение по симптом,
              болест или регион в България.
            </p>
            <button className="card-btn" onClick={() => navigate('/search')}>
              Търси
            </button>
          </div>

          <div className="feature-card">
            <div className="card-icon-wrap">📋</div>
            <h3 className="card-title">Каталог</h3>
            <p className="card-text">
              Разгледай всички лечебни растения
              с подробна информация и свойства.
            </p>
            <button className="card-btn" onClick={() => navigate('/plants')}>
              Каталог
            </button>
          </div>

          <div className="feature-card">
            <div className="card-icon-wrap">🤖</div>
            <h3 className="card-title">Препоръки</h3>
            <p className="card-text">
              Получи препоръки от интелигентен агент
              базирани на твоите симптоми.
            </p>
            <button className="card-btn" onClick={() => navigate('/recommend')}>
              Препоръки
            </button>
          </div>

          <div className="feature-card">
            <div className="card-icon-wrap">⚙️</div>
            <h3 className="card-title">Управление</h3>
            <p className="card-text">
              Добави или изтрий растения
              от онтологията в реално време.
            </p>
            <button className="card-btn" onClick={() => navigate('/manage')}>
              Управление
            </button>
          </div>
        </div>
      </div>

  
      {plants.length > 0 && (
        <>
          <div className="section-divider">
            <hr className="divider" />
          </div>

          <div className="featured-section">
            <div className="featured-header">
              <div className="featured-header-left">
                <div className="featured-eyebrow">Из каталога</div>
                <h2 className="featured-title">Избрани растения</h2>
              </div>
              <Link to="/plants" className="view-all">
                Виж всички
              </Link>
            </div>

            <div className="plants-grid">
              {plants.map(plant => (
                <Link
                  key={plant.name}
                  to={`/plants/${encodeURIComponent(plant.name)}`}
                  className="plant-link"
                >
                  <div className="plant-card">
                    {plant.imageUrl ? (
                      <img
                        src={plant.imageUrl}
                        alt={plant.name}
                        className="plant-image"
                        onError={e => { e.target.style.display = 'none' }}
                      />
                    ) : (
                      <div className="plant-placeholder">🌿</div>
                    )}
                    <div className="plant-info">
                      <h3 className="plant-name">{plant.name}</h3>
                      {plant.latinName && (
                        <p className="plant-latin">{plant.latinName}</p>
                      )}
                      {plant.familyName && (
                        <span className="plant-badge">{plant.familyName}</span>
                      )}
                    </div>
                  </div>
                </Link>
              ))}
            </div>
          </div>
        </>
      )}

    </div>
  )
}

export default HomePage