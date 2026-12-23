import { useState } from 'react'
import { changePassword } from '../api/auth'
import FormField from './FormField'
import Modal from './Modal'

export default function ChangePasswordModal({ onClose, onChanged }) {
  const [currentPassword, setCurrentPassword] = useState('')
  const [newPassword, setNewPassword] = useState('')
  const [confirmPassword, setConfirmPassword] = useState('')
  const [errors, setErrors] = useState({})
  const [error, setError] = useState('')
  const [saving, setSaving] = useState(false)

  function handleClose() {
    if (!saving) {
      onClose()
    }
  }

  async function handleSubmit(event) {
    event.preventDefault()
    setError('')
    setErrors({})

    if (newPassword !== confirmPassword) {
      setErrors({ confirmPassword: 'Passwords do not match' })
      return
    }

    setSaving(true)
    try {
      await changePassword({ currentPassword, newPassword })
      onChanged()
    } catch (err) {
      setErrors(err.fieldErrors ?? {})
      setError(err.fieldErrors ? '' : err.message)
      setSaving(false)
    }
  }

  return (
    <Modal title="Change password" onClose={handleClose}>
      <form onSubmit={handleSubmit}>
        {error && (
          <p className="error-banner" role="alert">
            {error}
          </p>
        )}
        <FormField id="currentPassword" label="Current password" type="password"
          value={currentPassword} onChange={(event) => setCurrentPassword(event.target.value)}
          error={errors.currentPassword} autoComplete="current-password" required />
        <FormField id="newPassword" label="New password (8 to 72 characters)" type="password"
          value={newPassword} onChange={(event) => setNewPassword(event.target.value)}
          error={errors.newPassword} autoComplete="new-password" minLength={8} required />
        <FormField id="confirmPassword" label="Confirm new password" type="password"
          value={confirmPassword} onChange={(event) => setConfirmPassword(event.target.value)}
          error={errors.confirmPassword} autoComplete="new-password" required />
        <div className="modal-actions">
          <button type="button" className="secondary" onClick={handleClose} disabled={saving}>
            Cancel
          </button>
          <button type="submit" disabled={saving}>
            {saving ? 'Resetting…' : 'Reset password'}
          </button>
        </div>
      </form>
    </Modal>
  )
}
