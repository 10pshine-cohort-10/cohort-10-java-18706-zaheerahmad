import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import ChangePasswordModal from '../components/ChangePasswordModal'
import { useAuth } from '../context/useAuth'

export default function ProfilePage() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const [showChangePassword, setShowChangePassword] = useState(false)
  const [notice, setNotice] = useState('')

  function handleLogout() {
    logout()
    navigate('/login', { replace: true })
  }

  function handlePasswordChanged() {
    setShowChangePassword(false)
    setNotice('Your password has been changed.')
  }

  return (
    <section className="card">
      <h1>Profile</h1>
      {notice && (
        <p className="success-banner" role="status">
          {notice}
        </p>
      )}
      <dl className="profile-details">
        <dt>Name</dt>
        <dd>{user.firstName} {user.lastName}</dd>
        <dt>Email</dt>
        <dd>{user.email ?? '—'}</dd>
        <dt>Phone</dt>
        <dd>{user.phoneNumber ?? '—'}</dd>
      </dl>
      <div className="profile-actions">
        <button type="button" onClick={() => { setNotice(''); setShowChangePassword(true) }}>
          Change password
        </button>
        <button type="button" className="secondary" onClick={handleLogout}>
          Log out
        </button>
      </div>

      {showChangePassword && (
        <ChangePasswordModal onClose={() => setShowChangePassword(false)}
          onChanged={handlePasswordChanged} />
      )}
    </section>
  )
}
