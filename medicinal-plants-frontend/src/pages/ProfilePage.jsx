import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { getMyProfile, getMyHistory, getMyReviews } from '../api/api'
import './ProfilePage.css'

const TABS = [
  { key: 'info',    label: 'Профил',    icon: '👤' },
  { key: 'history', label: 'История',   icon: '🔎' },
  { key: 'reviews', label: 'Коментари', icon: '💬' },
]

const HISTORY_TYPES = [
  { key: null,        label: 'Всички',    icon: '📋' },
  { key: 'DISEASE',   label: 'Болест',    icon: '🏥' },
  { key: 'SYMPTOM',   label: 'Симптом',   icon: '🩺' },
  { key: 'PROPERTY',  label: 'Свойство',  icon: '💊' },
  { key: 'REGION',    label: 'Регион',    icon: '📍' },
  { key: 'RECOMMEND', label: 'Препоръки', icon: '🤖' },
]

function timeAgoLabel(dateStr) {
  return new Date(dateStr).toLocaleDateString('bg-BG', {
    day: 'numeric', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit',
  })
}

export default function ProfilePage() {
  const [activeTab, setActiveTab] = useState('info')

  const [profile, setProfile]         = useState(null)
  const [profileLoading, setProfileLoading] = useState(true)

  const [historyType, setHistoryType] = useState(null)
  const [history, setHistory]         = useState([])
  const [historyLoading, setHistoryLoading] = useState(false)

  const [reviews, setReviews]         = useState([])
  const [reviewsLoading, setReviewsLoading] = useState(false)

  useEffect(() => {
    getMyProfile()
      .then(res => setProfile(res.data))
      .catch(console.error)
      .finally(() => setProfileLoading(false))
  }, [])

  useEffect(() => {
    if (activeTab !== 'history') return
    setHistoryLoading(true)
    getMyHistory(historyType)
      .then(res => setHistory(res.data))
      .catch(console.error)
      .finally(() => setHistoryLoading(false))
  }, [activeTab, historyType])

  useEffect(() => {
    if (activeTab !== 'reviews') return
    setReviewsLoading(true)
    getMyReviews()
      .then(res => setReviews(res.data))
      .catch(console.error)
      .finally(() => setReviewsLoading(false))
  }, [activeTab])

  return (
    <div className="fade-up">

      <div className="profile-hero">
        <div className="profile-hero-inner">
          <div className="profile-hero-eyebrow">
            <span className="profile-hero-dot" />
            Твоят профил
          </div>
          <h1>Здравей,<br /><em>{profile?.username || '...'}</em></h1>
          <p>Прегледай информацията за акаунта си, историята на търсенията и коментарите си.</p>
        </div>
      </div>

      <div className="profile-page">

        <div className="profile-tabs-wrap">
          <div className="profile-tabs">
            {TABS.map(t => (
              <button
                key={t.key}
                className={`profile-tab ${activeTab === t.key ? 'active' : ''}`}
                onClick={() => setActiveTab(t.key)}
              >
                <span>{t.icon}</span> {t.label}
              </button>
            ))}
          </div>
        </div>

        {activeTab === 'info' && (
          <div className="profile-info fade-up">
            {profileLoading ? (
              <div className="profile-empty">
                <div className="profile-empty-icon">👤</div>
                <p>Зареждане...</p>
              </div>
            ) : profile && (
              <div className="profile-info-card">
                <div className="profile-avatar">👤</div>
                <div className="profile-info-body">
                  <h2>{profile.username}</h2>
                  <p className="profile-email">{profile.email}</p>
                  <div className="profile-badges">
                    <span className={`badge ${profile.role === 'ADMIN' ? 'badge-gold' : 'badge-green'}`}>
                      {profile.role === 'ADMIN' ? '⚙️ Администратор' : '👤 Потребител'}
                    </span>
                    <span className="badge">
                      📅 Член от {timeAgoLabel(profile.createdAt)}
                    </span>
                  </div>
                </div>
              </div>
            )}
          </div>
        )}

        {activeTab === 'history' && (
          <div className="profile-history fade-up">

            <div className="profile-filter-pills">
              {HISTORY_TYPES.map(t => (
                <button
                  key={t.label}
                  className={`profile-filter-pill ${historyType === t.key ? 'active' : ''}`}
                  onClick={() => setHistoryType(t.key)}
                >
                  {t.icon} {t.label}
                </button>
              ))}
            </div>

            {historyLoading ? (
              <div className="profile-empty">
                <div className="profile-empty-icon">🔎</div>
                <p>Зареждане...</p>
              </div>
            ) : history.length === 0 ? (
              <div className="profile-empty">
                <div className="profile-empty-icon">🔎</div>
                <p>Няма записана история за този филтър</p>
              </div>
            ) : (
              <div className="profile-history-list">
                {history.map(h => (
                  <div key={h.id} className="profile-history-row">
                    <span className="profile-history-type-badge">{h.searchType}</span>
                    <div className="profile-history-info">
                      <p className="profile-history-query">{h.queryText}</p>
                      <p className="profile-history-date">{timeAgoLabel(h.createdAt)}</p>
                    </div>
                    <span className="profile-history-count">{h.resultsCount} рез.</span>
                  </div>
                ))}
              </div>
            )}
          </div>
        )}

        {activeTab === 'reviews' && (
          <div className="profile-reviews fade-up">
            {reviewsLoading ? (
              <div className="profile-empty">
                <div className="profile-empty-icon">💬</div>
                <p>Зареждане...</p>
              </div>
            ) : reviews.length === 0 ? (
              <div className="profile-empty">
                <div className="profile-empty-icon">💬</div>
                <p>Все още нямаш добавени коментари</p>
              </div>
            ) : (
              <div className="profile-reviews-list">
                {reviews.map(r => (
                  <Link
                    key={r.id}
                    to={`/plants/${encodeURIComponent(r.plantName)}`}
                    className="profile-review-card"
                  >
                    <div className="profile-review-header">
                      <span className="profile-review-plant">{r.plantName}</span>
                      <span className="profile-review-stars">{'⭐'.repeat(r.rating)}</span>
                    </div>
                    <p className="profile-review-comment">{r.comment}</p>
                    <p className="profile-review-date">{timeAgoLabel(r.createdAt)}</p>
                  </Link>
                ))}
              </div>
            )}
          </div>
        )}

      </div>
    </div>
  )
}