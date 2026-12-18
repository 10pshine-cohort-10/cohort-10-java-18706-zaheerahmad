import { useState } from 'react'
import { createContact, updateContact } from '../api/contacts'
import { CONTACT_LABELS, formatLabel } from '../constants'
import FormField from './FormField'
import Modal from './Modal'

let nextRowKey = 0
const newRow = (values) => ({ key: ++nextRowKey, label: 'WORK', ...values })

function toForm(contact) {
  return {
    firstName: contact?.firstName ?? '',
    lastName: contact?.lastName ?? '',
    title: contact?.title ?? '',
    emails: (contact?.emails ?? []).map((e) => newRow({ email: e.email, label: e.label })),
    phones: (contact?.phones ?? []).map((p) =>
      newRow({ phoneNumber: p.phoneNumber, label: p.label }),
    ),
  }
}

function RowsEditor({ legend, itemLabel, listName, valueField, inputType, rows, errors,
  onChange, onAdd, onRemove }) {
  return (
    <fieldset className="rows">
      <legend>{legend}</legend>
      {rows.map((row, index) => {
        const error =
          errors[`${listName}[${index}].${valueField}`] ?? errors[`${listName}[${index}].label`]
        const errorId = `${listName}-${row.key}-error`
        const describedBy = error ? errorId : undefined
        return (
          <div key={row.key} className="row-editor">
            <div className="row-controls">
              <input
                type={inputType}
                value={row[valueField]}
                aria-label={`${itemLabel} ${index + 1}`}
                aria-invalid={Boolean(error)}
                aria-describedby={describedBy}
                onChange={(event) => onChange(row.key, { [valueField]: event.target.value })}
                required
              />
              <select
                value={row.label}
                aria-label={`${itemLabel} ${index + 1} label`}
                aria-invalid={Boolean(error)}
                aria-describedby={describedBy}
                onChange={(event) => onChange(row.key, { label: event.target.value })}
              >
                {CONTACT_LABELS.map((label) => (
                  <option key={label} value={label}>
                    {formatLabel(label)}
                  </option>
                ))}
              </select>
              <button type="button" className="link-button" onClick={() => onRemove(row.key)}>
                Remove
              </button>
            </div>
            {error && (
              <p className="field-error" id={errorId}>
                {error}
              </p>
            )}
          </div>
        )
      })}
      <button type="button" className="link-button" onClick={onAdd}>
        + Add {itemLabel.toLowerCase()}
      </button>
    </fieldset>
  )
}

export default function ContactFormModal({ contact, onClose, onSaved }) {
  const isEdit = Boolean(contact)
  const [form, setForm] = useState(() => toForm(contact))
  const [errors, setErrors] = useState({})
  const [error, setError] = useState('')
  const [saving, setSaving] = useState(false)

  const setField = (name, value) => setForm((previous) => ({ ...previous, [name]: value }))

  const updateRow = (listName, key, changes) =>
    setForm((previous) => ({
      ...previous,
      [listName]: previous[listName].map((row) => (row.key === key ? { ...row, ...changes } : row)),
    }))

  const addRow = (listName, values) =>
    setForm((previous) => ({ ...previous, [listName]: [...previous[listName], newRow(values)] }))

  const removeRow = (listName, key) =>
    setForm((previous) => ({
      ...previous,
      [listName]: previous[listName].filter((row) => row.key !== key),
    }))

  async function handleSubmit(event) {
    event.preventDefault()
    setSaving(true)
    setError('')
    setErrors({})

    const payload = {
      firstName: form.firstName.trim(),
      lastName: form.lastName.trim(),
      title: form.title.trim() || null,
      emails: form.emails.map(({ email, label }) => ({ email: email.trim(), label })),
      phones: form.phones.map(({ phoneNumber, label }) => ({
        phoneNumber: phoneNumber.trim(),
        label,
      })),
    }

    try {
      if (isEdit) {
        await updateContact(contact.id, payload)
      } else {
        await createContact(payload)
      }
      onSaved()
    } catch (err) {
      setErrors(err.fieldErrors ?? {})
      setError(err.fieldErrors ? '' : err.message)
      setSaving(false)
    }
  }

  return (
    <Modal title={isEdit ? 'Update contact' : 'New contact'} onClose={onClose}>
      <form onSubmit={handleSubmit}>
        {error && (
          <p className="error-banner" role="alert">
            {error}
          </p>
        )}
        <FormField id="contact-firstName" label="First name" value={form.firstName}
          onChange={(event) => setField('firstName', event.target.value)}
          error={errors.firstName} maxLength={100} required />
        <FormField id="contact-lastName" label="Last name" value={form.lastName}
          onChange={(event) => setField('lastName', event.target.value)}
          error={errors.lastName} maxLength={100} required />
        <FormField id="contact-title" label="Title" value={form.title}
          onChange={(event) => setField('title', event.target.value)}
          error={errors.title} maxLength={100} />

        <RowsEditor legend="Email addresses" itemLabel="Email address" listName="emails"
          valueField="email" inputType="email" rows={form.emails} errors={errors}
          onChange={(key, changes) => updateRow('emails', key, changes)}
          onAdd={() => addRow('emails', { email: '' })}
          onRemove={(key) => removeRow('emails', key)} />

        <RowsEditor legend="Phone numbers" itemLabel="Phone number" listName="phones"
          valueField="phoneNumber" inputType="tel" rows={form.phones} errors={errors}
          onChange={(key, changes) => updateRow('phones', key, changes)}
          onAdd={() => addRow('phones', { phoneNumber: '' })}
          onRemove={(key) => removeRow('phones', key)} />

        <div className="modal-actions">
          <button type="button" className="secondary" onClick={onClose} disabled={saving}>
            Cancel
          </button>
          <button type="submit" disabled={saving}>
            {saving ? 'Saving…' : 'Save'}
          </button>
        </div>
      </form>
    </Modal>
  )
}