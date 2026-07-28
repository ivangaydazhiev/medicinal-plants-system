import { Routes, Route } from 'react-router-dom'
import Navbar from './components/Navbar'
import Footer from './components/Footer'
import HomePage from './pages/HomePage'
import PlantsPage from './pages/PlantsPage'
import PlantDetailPage from './pages/PlantDetailPage'
import SearchPage from './pages/SearchPage'
import ManagePage from './pages/ManagePage'
import RecommendPage from './pages/RecommendPage'

function App() {
  return (
    <div style={{ display: 'flex', flexDirection: 'column', minHeight: '100vh' }}>
      <Navbar />

      <main style={{ flex: 1 }}>
        <Routes>
          <Route path="/"             element={<HomePage />} />
          <Route path="/plants"       element={<PlantsPage />} />
          <Route path="/plants/:name" element={<PlantDetailPage />} />
          <Route path="/search"       element={<SearchPage />} />
          <Route path="/manage"       element={<ManagePage />} />
          <Route path="/recommend"    element={<RecommendPage />} />
        </Routes>
      </main>

      <Footer />
    </div>
  )
}

export default App