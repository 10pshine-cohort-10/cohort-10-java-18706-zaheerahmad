export const CONTACT_LABELS = ['WORK', 'HOME', 'PERSONAL', 'OTHER']

export function formatLabel(label) {
  return label.charAt(0) + label.slice(1).toLowerCase()
}