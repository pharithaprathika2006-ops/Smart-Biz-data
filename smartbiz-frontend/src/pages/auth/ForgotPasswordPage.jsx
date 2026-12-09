import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { authApi } from '../../services/smartbizApi';
import { useToast } from '../../hooks/useToast';
import { extractErrorMessage } from '../../utils/formatters';

const EMAIL_REGEX = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

export default function ForgotPasswordPage() {
  const { showToast } = useToast();
  const navigate = useNavigate();

  const [step, setStep] = useState('request');
  const [email, setEmail] = useState('');
  const [token, setToken] = useState('');
  const [newPassword, setNewPassword] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const handleRequestToken = async (e) => {
    e.preventDefault();
    const trimmedEmail = email.trim();
    if (!trimmedEmail) {
      showToast('Email is required.', 'error');
      return;
    }
    if (!EMAIL_REGEX.test(trimmedEmail)) {
      showToast('Please enter a valid email address.', 'error');
      return;
    }
    setSubmitting(true);
    try {
      const res = await authApi.forgotPassword({ email: trimmedEmail });
      showToast(res.message);
      if (res.resetToken) {
        setToken(res.resetToken);
      }
      setStep('reset');
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setSubmitting(false);
    }
  };

  const handleResetPassword = async (e) => {
    e.preventDefault();
    if (!token.trim() || newPassword.length < 8) {
      showToast('Enter a valid reset token and a new password (min 8 chars).', 'error');
      return;
    }
    setSubmitting(true);
    try {
      const res = await authApi.resetPassword({ token: token.trim(), newPassword });
      showToast(res.message);
      navigate('/login');
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="sb-auth-page">
      <div className="sb-auth-aside">
        <div>
          <div style={{ fontSize: 18, fontWeight: 700, marginBottom: 48 }}>SmartBiz</div>
          <h1>Password Recovery</h1>
          <p style={{ color: '#dbeafe', fontSize: 15, maxWidth: 460 }}>
            Request a one-time time-limited recovery token to securely reset your SmartBiz password.
          </p>
        </div>
        <div style={{ fontSize: 13, color: '#bfdbfe' }}>SHA-256 Token Hashing · 1-Hour Expiry</div>
      </div>

      <div className="sb-auth-form-wrap">
        <div className="sb-auth-card">
          <h2 style={{ fontSize: '1.4rem', marginBottom: 6 }}>
            {step === 'request' ? 'Forgot Password' : 'Reset Password'}
          </h2>
          <p style={{ margin: '0 0 24px', color: '#64748b', fontSize: 14 }}>
            {step === 'request'
              ? 'Enter your email address to generate a password reset token.'
              : 'Paste your reset token and choose a new password.'}
          </p>

          {step === 'request' ? (
            <form onSubmit={handleRequestToken}>
              <div className="sb-form-field" style={{ marginBottom: 20 }}>
                <label className="sb-label" htmlFor="fp-email">Email Address</label>
                <input
                  id="fp-email"
                  type="email"
                  className="sb-input"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  placeholder="example@gmail.com"
                />
              </div>
              <button type="submit" className="sb-btn sb-btn-primary" style={{ width: '100%' }} disabled={submitting}>
                {submitting ? 'Submitting...' : 'Request Reset Token'}
              </button>
            </form>
          ) : (
            <form onSubmit={handleResetPassword}>
              <div className="sb-form-field" style={{ marginBottom: 14 }}>
                <label className="sb-label" htmlFor="fp-token">Reset Token</label>
                <input
                  id="fp-token"
                  type="text"
                  className="sb-input mono"
                  value={token}
                  onChange={(e) => setToken(e.target.value)}
                  placeholder="Paste reset token"
                />
              </div>
              <div className="sb-form-field" style={{ marginBottom: 20 }}>
                <label className="sb-label" htmlFor="fp-newpass">New Password</label>
                <input
                  id="fp-newpass"
                  type="password"
                  className="sb-input"
                  value={newPassword}
                  onChange={(e) => setNewPassword(e.target.value)}
                  placeholder="Minimum 8 characters"
                />
              </div>
              <button type="submit" className="sb-btn sb-btn-primary" style={{ width: '100%' }} disabled={submitting}>
                {submitting ? 'Updating...' : 'Reset Password'}
              </button>
            </form>
          )}

          <p style={{ marginTop: 20, fontSize: 13.5, color: '#64748b', textAlign: 'center' }}>
            <Link to="/login" style={{ color: '#2563eb', fontWeight: 600, textDecoration: 'none' }}>
              Back to Sign In
            </Link>
          </p>
        </div>
      </div>
    </div>
  );
}
