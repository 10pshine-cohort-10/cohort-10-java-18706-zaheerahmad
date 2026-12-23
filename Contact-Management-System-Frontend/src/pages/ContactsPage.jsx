import { useEffect, useState } from 'react'
import { listContacts } from '../api/contacts'
import ConfirmDeleteModal from '../components/ConfirmDeleteModal'
import ContactDetailModal from '../components/ContactDetailModal'
import ContactFormModal from '../components/ContactFormModal'
import { formatLabel } from '../constants'

const PAGE_SIZE = 10

function ContactsTable({ contacts, onView, onEdit, onDelete }) {
  return (
    <div className="table-wrapper">
      <table>
        <thead>
          <tr>
            <th>Name</th>
            <th>Title</th>
            <th>Emails</th>
            <th>Phones</th>
            <th>
              <span className="visually-hidden">Actions</span>
            </th>
          </tr>
        </thead>
        <tbody>
          {contacts.map((contact) => {
            const name = `${contact.firstName} ${contact.lastName}`
            return (
              <tr key={contact.id}>
                <td>
                  {contact.lastName}, {contact.firstName}
                </td>
                <td>{contact.title ?? ''}</td>
                <td>
                  {contact.emails.map((item) => (
                    <div key={item.id}>
                      {item.email} <span className="tag">{formatLabel(item.label)}</span>
                    </div>
                  ))}
                </td>
                <td>
                  {contact.phones.map((item) => (
                    <div key={item.id}>
                      {item.phoneNumber} <span className="tag">{formatLabel(item.label)}</span>
                    </div>
                  ))}
                </td>
                <td className="actions">
                  <button type="button" className="link-button" aria-label={`View ${name}`}
                    onClick={() => onView(contact)}>View</button>
                  <button type="button" className="link-button" aria-label={`Edit ${name}`}
                    onClick={() => onEdit(contact)}>Edit</button>
                  <button type="button" className="link-button danger-link" aria-label={`Delete ${name}`}
                    onClick={() => onDelete(contact)}>Delete</button>
                </td>
              </tr>
            )
          })}
        </tbody>
      </table>
    </div>
  )
}

export default function ContactsPage() {
  const [searchInput, setSearchInput] = useState('')
  const [query, setQuery] = useState('')
  const [page, setPage] = useState(0)
  const [reloadKey, setReloadKey] = useState(0)
  const [data, setData] = useState(null)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(true)
  const [modal, setModal] = useState(null)

  useEffect(() => {
    const timer = setTimeout(() => {
      setQuery(searchInput.trim())
      setPage(0)
    }, 300)
    return () => clearTimeout(timer)
  }, [searchInput])

  useEffect(() => {
    let cancelled = false
    listContacts({ search: query, page, size: PAGE_SIZE })
      .then((result) => {
        if (cancelled) return
        if (result.content.length === 0 && page > 0) {
          // This page no longer exists (after an edit or delete), so go to the last valid one.
          setPage(Math.max(result.totalPages - 1, 0))
          return
        }
        setData(result)
        setError('')
      })
      .catch((err) => {
        if (cancelled) return
        // Drop the old results so the list, the page number and the buttons always agree.
        setData(null)
        setError(err.message)
      })
      .finally(() => {
        if (!cancelled) setLoading(false)
      })
    return () => {
      cancelled = true
    }
  }, [query, page, reloadKey])

  const closeModal = () => setModal(null)

  function reload() {
    setModal(null)
    setReloadKey((key) => key + 1)
  }

  function retry() {
    setError('')
    setLoading(true)
    setReloadKey((key) => key + 1)
  }

  let body = null
  if (loading) {
    body = <p className="status">Loading…</p>
  } else if (data && data.content.length === 0) {
    body = (
      <p className="status">
        {query ? 'No contacts match your search.' : 'No contacts yet. Create your first one.'}
      </p>
    )
  } else if (data) {
    body = (
      <ContactsTable
        contacts={data.content}
        onView={(contact) => setModal({ type: 'view', contact })}
        onEdit={(contact) => setModal({ type: 'edit', contact })}
        onDelete={(contact) => setModal({ type: 'delete', contact })}
      />
    )
  }

  return (
    <section>
      <div className="page-header">
        <h1>Contacts{data ? ` (${data.totalElements})` : ''}</h1>
        <button type="button" onClick={() => setModal({ type: 'create' })}>
          New contact
        </button>
      </div>

      <input
        type="search"
        className="search"
        placeholder="Search by first or last name"
        aria-label="Search contacts"
        value={searchInput}
        onChange={(event) => setSearchInput(event.target.value)}
      />

      {error && (
        <div className="error-banner banner-row" role="alert">
          <span>{error}</span>
          <button type="button" className="secondary" onClick={retry}>
            Retry
          </button>
        </div>
      )}

      {body}

      {data && data.totalPages > 1 && (
        <nav className="pagination" aria-label="Pagination">
          <button type="button" className="secondary" disabled={page === 0}
            onClick={() => setPage(page - 1)}>Previous</button>
          <span>Page {data.page + 1} of {data.totalPages}</span>
          <button type="button" className="secondary" disabled={page >= data.totalPages - 1}
            onClick={() => setPage(page + 1)}>Next</button>
        </nav>
      )}

      {modal?.type === 'view' && <ContactDetailModal contact={modal.contact} onClose={closeModal} />}
      {(modal?.type === 'create' || modal?.type === 'edit') && (
        <ContactFormModal contact={modal.contact} onClose={closeModal} onSaved={reload} />
      )}
      {modal?.type === 'delete' && (
        <ConfirmDeleteModal contact={modal.contact} onClose={closeModal} onDeleted={reload} />
      )}
    </section>
  )
}
