import { useEffect, useState } from 'react'
import { useParams, useNavigate, Link } from 'react-router-dom'
import { getPlantByName, getReviews, addReview } from '../api/api'
import { useAuth } from '../context/AuthContext'
import './PlantDetailPage.css'

function PlantDetailPage() {
  const { name }    = useParams()
  const navigate    = useNavigate()
  const decodedName = decodeURIComponent(name)
  const { isAuthenticated, user } = useAuth()

  const [plant,      setPlant]      = useState(null)
  const [reviews,    setReviews]    = useState([])
  const [loading,    setLoading]    = useState(true)
 
  const [reviewForm, setReviewForm] = useState({ comment: '', rating: 5 })
  const [submitting, setSubmitting] = useState(false)
  const [submitted,  setSubmitted]  = useState(false)
  const [reviewError, setReviewError] = useState(null) 

  useEffect(() => {
    getPlantByName(decodedName)
      .then(res => setPlant(res.data))
      .catch(console.error)
      .finally(() => setLoading(false))

    getReviews(decodedName)
      .then(res => setReviews(res.data))
      .catch(console.error)
  }, [decodedName])

  const handleReviewSubmit = () => {
    if (!reviewForm.comment.trim()) return
    setSubmitting(true)
    setReviewError(null)
    addReview(decodedName, reviewForm.comment.trim(), reviewForm.rating)
      .then(res => {
        setReviews(prev => [res.data, ...prev])
        setReviewForm({ comment: '', rating: 5 })
        setSubmitted(true)
        setTimeout(() => setSubmitted(false), 3000)
      })
      .catch(err => {
        setReviewError(err.response?.data || 'Грешка при добавяне на коментар.')
      })
      .finally(() => setSubmitting(false))
  }

  if (loading) return (
    <div className="detail-loading">
      <div className="detail-spinner">🌿</div>
      <p>Зареждане...</p>
    </div>
  )

  if (!plant) return (
    <div className="detail-not-found">
      <h2>Растението не е намерено</h2>
      <button className="btn-primary" onClick={() => navigate('/plants')}>
        Към каталога
      </button>
    </div>
  )

  const hasImage = !!plant.imageUrl

  return (
    <div className="detail-page fade-up">

      <button className="detail-back btn-secondary" onClick={() => navigate(-1)}>
        ← Назад
      </button>

      <div className="detail-hero">
        {hasImage ? (
          <div className="detail-image-wrap">
            <img
              src={plant.imageUrl}
              alt={plant.name}
              className="detail-image"
              onError={e => { e.target.parentElement.style.display = 'none' }}
            />
          </div>
        ) : (
          <div className="detail-hero-no-image">🌿</div>
        )}

        <div className="detail-hero-info">
          <h1 className="detail-name">{plant.name}</h1>
          {plant.latinName && (
            <p className="detail-latin">{plant.latinName}</p>
          )}
          <div className="detail-badges">
            {plant.familyName && (
              <span className="badge">{plant.familyName}</span>
            )}
            {plant.conservationStatus && (
              <span className="badge badge-gold">{plant.conservationStatus}</span>
            )}
            {plant.bloomingPeriod && (
              <span className="badge badge-green">🌸 {plant.bloomingPeriod}</span>
            )}
          </div>
          {plant.description && (
            <p className="detail-description">{plant.description}</p>
          )}
        </div>
      </div>

      <div className="detail-grid">
        {plant.properties?.length > 0 && (
          <div className="detail-section">
            <h3>💊 Лечебни свойства</h3>
            <hr className="divider" />
            <div className="detail-tags">
              {plant.properties.map(p => (
                <span key={p} className="badge badge-gold">{p}</span>
              ))}
            </div>
          </div>
        )}

        {plant.diseases?.length > 0 && (
          <div className="detail-section">
            <h3>🏥 Лекува заболявания</h3>
            <hr className="divider" />
            <div className="detail-tags">
              {plant.diseases.map(d => (
                <span key={d} className="badge">{d}</span>
              ))}
            </div>
          </div>
        )}

        {plant.symptoms?.length > 0 && (
          <div className="detail-section">
            <h3>🩺 Облекчава симптоми</h3>
            <hr className="divider" />
            <div className="detail-tags">
              {plant.symptoms.map(s => (
                <span key={s} className="badge">{s}</span>
              ))}
            </div>
          </div>
        )}

        {plant.preparations?.length > 0 && (
          <div className="detail-section">
            <h3>🍵 Начини на приготвяне</h3>
            <hr className="divider" />
            <div className="detail-tags">
              {plant.preparations.map(p => (
                <span key={p} className="badge badge-green">{p}</span>
              ))}
            </div>
          </div>
        )}

        {plant.compounds?.length > 0 && (
          <div className="detail-section">
            <h3>🧪 Химични съединения</h3>
            <hr className="divider" />
            <div className="detail-tags">
              {plant.compounds.map(c => (
                <span key={c} className="badge">{c}</span>
              ))}
            </div>
          </div>
        )}

        {plant.regions?.length > 0 && (
          <div className="detail-section">
            <h3>📍 Региони в България</h3>
            <hr className="divider" />
            <div className="detail-tags">
              {plant.regions.map(r => (
                <span key={r} className="badge badge-green">{r}</span>
              ))}
            </div>
          </div>
        )}

        {plant.dosage && (
          <div className="detail-section detail-section-full">
            <h3>💉 Препоръчителна доза</h3>
            <hr className="divider" />
            <p className="detail-dosage">{plant.dosage}</p>
          </div>
        )}
      </div>

      <div className="detail-reviews">
        <div className="detail-reviews-header">
          <h2>💬 Коментари</h2>
          {reviews.length > 0 && (
            <span className="detail-reviews-count">{reviews.length}</span>
          )}
        </div>
        <hr className="divider" />

    
        {isAuthenticated ? (
          <div className="review-form">
            <h3>Добави коментар</h3>
            <p style={{ fontSize: 13, color: 'var(--text-muted)', marginBottom: 12 }}>
            Коментираш като <strong>{user.username}</strong>
            </p>
            <div className="review-form-fields">
              <textarea
                placeholder="Вашият коментар..."
                rows={3}
                value={reviewForm.comment}
                onChange={e => setReviewForm(prev => ({ ...prev, comment: e.target.value }))}
              />
              <div className="review-rating">
                <label>Оценка:</label>
                <select
                  value={reviewForm.rating}
                  onChange={e => setReviewForm(prev => ({ ...prev, rating: Number(e.target.value) }))}
                >
                  {[5, 4, 3, 2, 1].map(r => (
                    <option key={r} value={r}>{'⭐'.repeat(r)} ({r})</option>
                  ))}
                </select>
              </div>

              {reviewError && (
                <p className="chat-error" style={{ margin: 0 }}>❌ {reviewError}</p>
              )}

              <button
                className="btn-primary"
                onClick={handleReviewSubmit}
                disabled={submitting || !reviewForm.comment.trim()}
              >
                {submitting ? 'Изпращане...' : 'Изпрати'}
              </button>
              {submitted && (
                <p className="review-success">✅ Коментарът е добавен!</p>
              )}
            </div>
          </div>
        ) : (
          
          <div className="review-form" style={{ textAlign: 'center' }}>
            <p style={{ marginBottom: 14 }}>
              Влез в профила си, за да оставиш коментар и оценка.
            </p>
            <Link to="/login" className="btn-primary" style={{ display: 'inline-flex' }}>
              Вход
            </Link>
          </div>
        )}

        {reviews.length === 0 ? (
          <p className="reviews-empty">Все още няма коментари. Бъди първият!</p>
        ) : (
          <div className="reviews-list">
            {reviews.map(r => (
              <div key={r.id} className="review-card">
                <div className="review-header">
                  
                  <span className="review-author">{r.username}</span>
                  <span className="review-stars">{'⭐'.repeat(r.rating)}</span>
                </div>
                <p className="review-comment">{r.comment}</p>
                <p className="review-date">
                  {new Date(r.createdAt).toLocaleDateString('bg-BG')}
                </p>
              </div>
            ))}
          </div>
        )}
      </div>

    </div>
  )
}

export default PlantDetailPage