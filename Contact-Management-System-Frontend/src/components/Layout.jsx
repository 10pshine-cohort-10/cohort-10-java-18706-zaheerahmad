import { NavLink, Outlet } from 'react-router-dom'
import { useAuth } from '../context/useAuth'

export default function Layout() {
  const { user } = useAuth()

  return (
    <div className="layout">
      <header className="topbar">
        <span className="brand">Contact Manager</span>
        <nav aria-label="Main">
          <NavLink to="/contacts">Contacts</NavLink>
          <NavLink to="/profile">Profile</NavLink>
        </nav>
        <span className="topbar-user">{user.firstName}</span>
      </header>
      <main className="content">
        <Outlet />
      </main>
    </div>
  )
}
