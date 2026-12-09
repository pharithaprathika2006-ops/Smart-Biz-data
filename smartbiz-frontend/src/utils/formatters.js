import { API_BASE_URL, isLocalhostUrl } from '../services/apiClient';

export function formatCurrency(amount) {
  const num = Number(amount || 0);
  return new Intl.NumberFormat('en-US', {
    style: 'currency',
    currency: 'USD',
    maximumFractionDigits: 2,
  }).format(num);
}

export function formatDate(value) {
  if (!value) return '—';
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return String(value);
  return date.toLocaleDateString('en-US', {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
  });
}

export function formatDateTime(value) {
  if (!value) return '—';
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return String(value);
  return date.toLocaleString('en-US', {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  });
}

export function extractErrorMessage(err) {
  if (err?.response?.data?.validationErrors) {
    const first = Object.values(err.response.data.validationErrors)[0];
    if (first) return String(first);
  }
  if (err?.response?.data?.message) {
    return err.response.data.message;
  }
  if (err?.message === 'Network Error' || (!err?.response && err?.code === 'ERR_NETWORK')) {
    const isRemoteHttpsPreview =
      typeof window !== 'undefined' &&
      window.location?.protocol === 'https:' &&
      window.location?.hostname !== 'localhost' &&
      window.location?.hostname !== '127.0.0.1';

    if (isRemoteHttpsPreview && isLocalhostUrl(API_BASE_URL)) {
      return `Cannot connect to SmartBiz backend API (${API_BASE_URL}). Google AI Studio preview runs over HTTPS and cannot reach localhost:8080; expose Spring Boot over a public HTTPS URL and set VITE_API_BASE_URL.`;
    }
    const originHint = typeof window !== 'undefined' && window.location?.origin
      ? ` and allows CORS for ${window.location.origin}`
      : '';
    return `Cannot connect to SmartBiz backend API at ${API_BASE_URL}. Ensure Spring Boot is running, reachable over HTTPS${originHint}.`;
  }
  return err?.message || 'An unexpected error occurred.';
}

export function statusClassName(status) {
  const val = String(status || '').toUpperCase();
  if (['ACTIVE', 'WON', 'COMPLETED', 'CONVERTED', 'LOW'].includes(val)) {
    return 'sb-status sb-status-nominal';
  }
  if (['IN_PROGRESS', 'QUALIFIED', 'PROPOSAL', 'NEGOTIATION', 'NEW', 'MEDIUM', 'REVIEW'].includes(val)) {
    return 'sb-status sb-status-info';
  }
  if (['ON_LEAVE', 'ON_HOLD', 'CONTACTED', 'HIGH', 'PROSPECT', 'PLANNED'].includes(val)) {
    return 'sb-status sb-status-warn';
  }
  if (['TERMINATED', 'LOST', 'CANCELLED', 'URGENT', 'INACTIVE'].includes(val)) {
    return 'sb-status sb-status-danger';
  }
  return 'sb-status sb-status-muted';
}
