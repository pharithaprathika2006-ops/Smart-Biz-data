import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../../hooks/useAuth';
import { useToast } from '../../hooks/useToast';
import { extractErrorMessage } from '../../utils/formatters';

const EMAIL_REGEX = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

export default function LoginPage() {
  const { login, loading } = useAuth();
  const { showToast } = useToast();
  const navigate = useNavigate();

  const [form, setForm] = useState({ email: '', password: '' });
  const [errors, setErrors] = useState({});

  const validate = () => {
    const next = {};
    const trimmedEmail = form.email.trim();
    if (!trimmedEmail) {
      next.email = 'Email is required.';
    } else if (!EMAIL_REGEX.test(trimmedEmail)) {
      next.email = 'Please enter a valid email address.';
    }
    if (!form.password) next.password = 'Password is required.';
    setErrors(next);
    return Object.keys(next).length === 0;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!validate()) return;
    try {
      await login({ email: form.email.trim(), password: form.password });
      showToast('Signed in successfully.');
      navigate('/dashboard');
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  return (
    <div className="sb-auth-page">
      <div className="sb-auth-aside">
        <div>
          <div style={{ fontSize: 18, fontWeight: 700, marginBottom: 48 }}>SmartBiz</div>
          <h1>Centralized Business Operations &amp; Analytics</h1>
          <p style={{ color: '#dbeafe', fontSize: 15, maxWidth: 460 }}>
            Manage employees, CRM relationships, lead scoring, deal pipelines, project execution,
            and financial reporting in one unified enterprise workspace.
          </p>
        </div>
        <div style={{ fontSize: 13, color: '#bfdbfe' }}>
          Spring Boot 3 · MySQL 8 · Role-Based Access Control
        </div>
      </div>

      <div className="sb-auth-form-wrap">
        <div className="sb-auth-card">
          <h2 style={{ fontSize: '1.4rem', marginBottom: 6 }}>Sign in to SmartBiz</h2>
          <p style={{ margin: '0 0 24px', color: '#64748b', fontSize: 14 }}>
            Enter your credentials to access your organization workspace.
          </p>

          <form onSubmit={handleSubmit} noValidate>
            <div className="sb-form-field" style={{ marginBottom: 14 }}>
              <label className="sb-label" htmlFor="login-email">Email Address</label>
              <input
                id="login-email"
                type="email"
                className="sb-input"
                value={form.email}
                onChange={(e) => setForm({ ...form, email: e.target.value })}
                placeholder="example@gmail.com"
              />
              {errors.email ? <span className="sb-error-text">{errors.email}</span> : null}
            </div>

            <div className="sb-form-field" style={{ marginBottom: 16 }}>
              <label className="sb-label" htmlFor="login-password">Password</label>
              <input
                id="login-password"
                type="password"
                className="sb-input"
                value={form.password}
                onChange={(e) => setForm({ ...form, password: e.target.value })}
                placeholder="Enter your password"
              />
              {errors.password ? <span className="sb-error-text">{errors.password}</span> : null}
            </div>

            <div style={{ display: 'flex', justifyContent: 'flex-end', marginBottom: 20 }}>
              <Link to="/forgot-password" style={{ fontSize: 13, color: '#2563eb', textDecoration: 'none' }}>
                Forgot password?
              </Link>
            </div>

            <button
              type="submit"
              className="sb-btn sb-btn-primary"
              style={{ width: '100%' }}
              disabled={loading}
            >
              {loading ? 'Signing in...' : 'Sign In'}
            </button>
          </form>

          <p style={{ marginTop: 20, fontSize: 13.5, color: '#64748b', textAlign: 'center' }}>
            Need an account?{' '}
            <Link to="/register" style={{ color: '#2563eb', fontWeight: 600, textDecoration: 'none' }}>
              Create an employee account
            </Link>
          </p>
        </div>
      </div>
    </div>
  );
}
