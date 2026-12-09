import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../../hooks/useAuth';
import { useToast } from '../../hooks/useToast';
import { extractErrorMessage } from '../../utils/formatters';

const EMAIL_REGEX = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

export default function RegisterPage() {
  const { register, loading } = useAuth();
  const { showToast } = useToast();
  const navigate = useNavigate();

  const [form, setForm] = useState({
    fullName: '',
    email: '',
    password: '',
    confirmPassword: '',
  });
  const [errors, setErrors] = useState({});

  const validate = () => {
    const next = {};
    const trimmedEmail = form.email.trim();
    if (!form.fullName.trim()) next.fullName = 'Full name is required.';
    if (!trimmedEmail) {
      next.email = 'Email is required.';
    } else if (!EMAIL_REGEX.test(trimmedEmail)) {
      next.email = 'Please enter a valid email address.';
    }
    if (!form.password || form.password.length < 8) next.password = 'Password must be at least 8 characters.';
    if (form.password !== form.confirmPassword) next.confirmPassword = 'Passwords do not match.';
    setErrors(next);
    return Object.keys(next).length === 0;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!validate()) return;
    try {
      await register({
        fullName: form.fullName.trim(),
        email: form.email.trim(),
        password: form.password,
      });
      showToast('Account created successfully.');
      navigate('/dashboard');
    } catch (err) {
      const message = extractErrorMessage(err);
      if (err?.response?.status === 409 || err?.response?.data?.validationErrors?.email || /email/i.test(message)) {
        setErrors((prev) => ({ ...prev, email: message }));
      }
      showToast(message, 'error');
    }
  };

  return (
    <div className="sb-auth-page">
      <div className="sb-auth-aside">
        <div>
          <div style={{ fontSize: 18, fontWeight: 700, marginBottom: 48 }}>SmartBiz</div>
          <h1>Join Your Organization Workspace</h1>
          <p style={{ color: '#dbeafe', fontSize: 15, maxWidth: 460 }}>
            New registrations are provisioned with standard employee permissions and automatically
            link to matching employee directory records.
          </p>
        </div>
        <div style={{ fontSize: 13, color: '#bfdbfe' }}>BCrypt Encrypted · JWT Protected</div>
      </div>

      <div className="sb-auth-form-wrap">
        <div className="sb-auth-card">
          <h2 style={{ fontSize: '1.4rem', marginBottom: 6 }}>Create Account</h2>
          <p style={{ margin: '0 0 24px', color: '#64748b', fontSize: 14 }}>
            Register to access SmartBiz modules.
          </p>

          <form onSubmit={handleSubmit} noValidate>
            <div className="sb-form-field" style={{ marginBottom: 14 }}>
              <label className="sb-label" htmlFor="reg-name">Full Name</label>
              <input
                id="reg-name"
                type="text"
                className="sb-input"
                value={form.fullName}
                onChange={(e) => setForm({ ...form, fullName: e.target.value })}
                placeholder="Alex Morgan"
              />
              {errors.fullName ? <span className="sb-error-text">{errors.fullName}</span> : null}
            </div>

            <div className="sb-form-field" style={{ marginBottom: 14 }}>
              <label className="sb-label" htmlFor="reg-email">Email Address</label>
              <input
                id="reg-email"
                type="email"
                className="sb-input"
                value={form.email}
                onChange={(e) => setForm({ ...form, email: e.target.value })}
                placeholder="example@gmail.com"
              />
              {errors.email ? <span className="sb-error-text">{errors.email}</span> : null}
            </div>

            <div className="sb-form-field" style={{ marginBottom: 14 }}>
              <label className="sb-label" htmlFor="reg-password">Password</label>
              <input
                id="reg-password"
                type="password"
                className="sb-input"
                value={form.password}
                onChange={(e) => setForm({ ...form, password: e.target.value })}
                placeholder="Minimum 8 characters"
              />
              {errors.password ? <span className="sb-error-text">{errors.password}</span> : null}
            </div>

            <div className="sb-form-field" style={{ marginBottom: 20 }}>
              <label className="sb-label" htmlFor="reg-confirm">Confirm Password</label>
              <input
                id="reg-confirm"
                type="password"
                className="sb-input"
                value={form.confirmPassword}
                onChange={(e) => setForm({ ...form, confirmPassword: e.target.value })}
                placeholder="Repeat your password"
              />
              {errors.confirmPassword ? <span className="sb-error-text">{errors.confirmPassword}</span> : null}
            </div>

            <button
              type="submit"
              className="sb-btn sb-btn-primary"
              style={{ width: '100%' }}
              disabled={loading}
            >
              {loading ? 'Creating account...' : 'Register'}
            </button>
          </form>

          <p style={{ marginTop: 20, fontSize: 13.5, color: '#64748b', textAlign: 'center' }}>
            Already have an account?{' '}
            <Link to="/login" style={{ color: '#2563eb', fontWeight: 600, textDecoration: 'none' }}>
              Sign in
            </Link>
          </p>
        </div>
      </div>
    </div>
  );
}
