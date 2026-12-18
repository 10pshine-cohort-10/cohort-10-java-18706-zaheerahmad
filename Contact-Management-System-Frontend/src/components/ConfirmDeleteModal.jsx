import { useState } from 'react'
import { deleteContact } from '../api/contacts'
import Modal from './Modal'

export default function ConfirmDeleteModal({ contact, onClose, onDeleted }) {
  const [deleting, setDeleting] = useState(false)
  const [error, setError] = useState('')

  async function handleConfirm() {
    setDeleting(true)
    setError('')
    try {
      await deleteContact(contact.id)
      onDeleted()
    } catch (err) {
      setError(err.message)
      setDeleting(false)
    }
  }

  return (
    <Modal title="Delete contact" onClose={onClose}>
      <p>
        Delete {contact.firstName} {contact.lastName}? This cannot be undone.
      </p>
      {error && (
        <p className="error-banner" role="alert">
          {error}
        </p>
      )}
      <div className="modal-actions">
        <button type="button" className="secondary" onClick={onClose} disabled={deleting}>
          Cancel
        </button>
        <button type="button" className="danger" onClick={handleConfirm} disabled={deleting}>
          {deleting ? 'Deleting…' : 'Delete'}
        </button>
      </div>
    </Modal>
  )
}