import { Link } from 'react-router-dom'
import './Footer.css'

function Footer() {
  return (
    <footer className="footer">
      <div className="footer-watermark">🌿</div>
      <div className="footer-inner">

        <div className="footer-top">

         
          <div className="footer-brand">
            <div>
              <div className="footer-brand-name">🌿 Лечебни Растения</div>
              <div className="footer-brand-tagline">Botanical Atlas · България</div>
            </div>
            <p className="footer-brand-desc">
              Интелигентна система за откриване и изследване на лечебни растения
              в България чрез онтология и семантично търсене.
            </p>
            <div className="footer-tech-badges">
              <span className="footer-badge">React</span>
              <span className="footer-badge">Spring Boot</span>
              <span className="footer-badge">OWL Ontology</span>
              <span className="footer-badge">Apache Jena</span>
            </div>
          </div>
          <div>
            <p className="footer-col-title">Навигация</p>
            <ul className="footer-links">
              <li><Link to="/">Начало</Link></li>
              <li><Link to="/plants">Каталог</Link></li>
              <li><Link to="/search">Търсене</Link></li>
              <li><Link to="/recommend">Препоръки</Link></li>
            </ul>
          </div>
          <div>
            <p className="footer-col-title">Система</p>
            <ul className="footer-links">
              <li><Link to="/manage">Управление</Link></li>
              <li><Link to="/plants">Всички растения</Link></li>
              <li><Link to="/search">Търси по симптом</Link></li>
            </ul>
          </div>

        </div>

        <hr className="footer-divider" />

        <div className="footer-bottom">
          <div className="footer-copy">
            © {new Date().getFullYear()} <strong>Лечебни Растения</strong>
          </div>
        </div>

      </div>
    </footer>
  )
}

export default Footer