import { ErrorBoundary } from './components/ErrorBoundary'
import { Admin } from './admin/Admin'
import { Reservation } from './reservation/Reservation'
import { Menu } from './menu/Menu'
import { BrowserRouter, Link, Navigate, Route, Routes } from 'react-router'

const Header = () => {
  return (
    <header className="club-header">
      <Link className="club-logo" to="/">
        ONE MORE CLUB
      </Link>
    </header>
  )
}
const Home = () => (
  <>
    <Header />
    <Reservation />
    {/* сбой в меню не должен ронять форму бронирования */}
    <ErrorBoundary fallback={null}>
      <Menu />
    </ErrorBoundary>
  </>
)

export const App = () => (
  <ErrorBoundary>
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/admin-console" element={<Admin />} />
        {/* любой неизвестный путь перенаправляем на главную */}
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </BrowserRouter>
  </ErrorBoundary>
)
