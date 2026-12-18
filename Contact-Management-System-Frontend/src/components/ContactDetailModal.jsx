import { formatLabel } from '../constants'
import Modal from './Modal'

export default function ContactDetailModal({ contact, onClose }) {
  return (
    <Modal title={`${contact.firstName} ${contact.lastName}`} onClose={onClose}>
      {contact.title && <p className="muted">{contact.title}</p>}

      <h3>Email addresses</h3>
      {contact.emails.length === 0 ? (
        <p className="muted">None</p>
      ) : (
        <ul className="detail-list">
          {contact.emails.map((item) => (
            <li key={item.id}>
              <span className="tag">{formatLabel(item.label)}</span> {item.email}
            </li>
          ))}
        </ul>
      )}

      <h3>Phone numbers</h3>
      {contact.phones.length === 0 ? (
        <p className="muted">None</p>
      ) : (
        <ul className="detail-list">
          {contact.phones.map((item) => (
            <li key={item.id}>
              <span className="tag">{formatLabel(item.label)}</span> {item.phoneNumber}
            </li>
          ))}
        </ul>
      )}

      <div className="modal-actions">
        <button type="button" onClick={onClose}>
          Close
        </button>
      </div>
    </Modal>
  )
}