import { useState } from 'react'
import { Link, Navigate } from 'react-router-dom'
import FormField from '../components/FormField'
import { useAuth } from '../context/useAuth'

const EMPTY_FORM = { firstName: '', lastName: '', email: '', phoneNumber: '', password: '' }

export default function RegisterPage() {
  const { user, register } = useAuth()
  const [form, setForm] = useState(EMPTY_FORM)
  const [errors, setErrors] = useState({})
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  if (user) {
    return <Navigate to="/contacts" replace />
  }

  function handleChange(event) {
    setForm((previous) => ({ ...previous, [event.target.name]: event.target.value }))
  }

  async function handleSubmit(event) {
    event.preventDefault()
    setError('')
    setErrors({})
    setSubmitting(true)
    try {
      await register({
        firstName: form.firstName.trim(),
        lastName: form.lastName.trim(),
        email: form.email.trim() || null,
        phoneNumber: form.phoneNumber.trim() || null,
        password: form.password,
      })
    } catch (err) {
      setErrors(err.fieldErrors ?? {})
      setError(err.fieldErrors ? '' : err.message)
      setSubmitting(false)
    }
  }

  return (
    <main className="auth-page">
      <form className="card" onSubmit={handleSubmit}>
        <h1>Register</h1>
        {error && (
          <p className="error-banner" role="alert">
            {error}
          </p>
        )}
        <FormField id="firstName" name="firstName" label="First name" value={form.firstName}
          onChange={handleChange} error={errors.firstName} required />
        <FormField id="lastName" name="lastName" label="Last name" value={form.lastName}
          onChange={handleChange} error={errors.lastName} required />
        <FormField id="email" name="email" label="Email" type="email" value={form.email}
          onChange={handleChange} error={errors.email ?? errors.emailOrPhoneProvided}
          autoComplete="email" />
        <FormField id="phoneNumber" name="phoneNumber" label="Phone number" type="tel"
          value={form.phoneNumber} onChange={handleChange} error={errors.phoneNumber}
          autoComplete="tel" />
        <p className="muted">Provide an email, a phone number, or both.</p>
        <FormField id="password" name="password" label="Password (8 to 72 characters)"
          type="password" value={form.password} onChange={handleChange}
          error={errors.password} autoComplete="new-password" minLength={8} required />
        <button type="submit" disabled={submitting}>
          {submitting ? 'Creating account…' : 'Create account'}
        </button>
        <p className="muted">
          Already registered? <Link to="/login">Log in</Link>
        </p>
      </form>
    </main>
  )
}