import { useState } from 'react';
import { authApi } from '../../services/smartbizApi';
import { useAuth } from '../../hooks/useAuth';
import { useToast } from '../../hooks/useToast';
import { extractErrorMessage, formatDateTime } from '../../utils/formatters';

export default function ProfilePage() {
  const { user, refreshProfile } = useAuth();
  const { showToast } = useToast();

  const [fullName, setFullName] = useState(user?.fullName || '');
  const [phone, setPhone] = useState('');
  const [savingProfile, setSavingProfile] = useState(false);

  const [passwords, setPasswords] = useState({ currentPassword: '', newPassword: '' });
  const [savingPassword, setSavingPassword] = useState(false);

  const handleUpdateProfile = async (e) => {
    e.preventDefault();
    setSavingProfile(true);
    try {
      await authApi.updateProfile({ fullName, phone });
      await refreshProfile();
      showToast('Profile updated.');
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setSavingProfile(false);
    }
  };

  const handleChangePassword = async (e) => {
    e.preventDefault();
    if (passwords.newPassword.length < 8) {
      showToast('New password must be at least 8 characters.', 'error');
      return;
    }
    setSavingPassword(true);
    try {
      const res = await authApi.changePassword(passwords);
      setPasswords({ currentPassword: '', newPassword: '' });
      showToast(res.message);
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setSavingPassword(false);
    }
  };

  return (
    <div className="sb-grid-2">
      <div className="sb-card">
        <div className="sb-card-header">
          <h2 className="sb-card-title">User Profile</h2>
        </div>
        <div style={{ fontSize: 13.5, color: '#475569', marginBottom: 16 }}>
          <div><strong>Email:</strong> {user?.email}</div>
          <div><strong>Role:</strong> {user?.role} · <strong>Employee Code:</strong> {user?.employeeCode || 'Not linked'}</div>
          <div><strong>Last Login:</strong> {formatDateTime(user?.lastLoginAt)}</div>
        </div>
        <form onSubmit={handleUpdateProfile} style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
          <div className="sb-form-field">
            <label className="sb-label">Full Name *</label>
            <input className="sb-input" required value={fullName} onChange={(e) => setFullName(e.target.value)} />
          </div>
          <div className="sb-form-field">
            <label className="sb-label">Phone (updates linked employee record)</label>
            <input className="sb-input" value={phone} onChange={(e) => setPhone(e.target.value)} />
          </div>
          <div>
            <button type="submit" className="sb-btn sb-btn-primary" disabled={savingProfile}>
              {savingProfile ? 'Saving...' : 'Save Profile'}
            </button>
          </div>
        </form>
      </div>

      <div className="sb-card">
        <div className="sb-card-header">
          <h2 className="sb-card-title">Change Password</h2>
        </div>
        <form onSubmit={handleChangePassword} style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
          <div className="sb-form-field">
            <label className="sb-label">Current Password *</label>
            <input
              type="password"
              className="sb-input"
              required
              value={passwords.currentPassword}
              onChange={(e) => setPasswords({ ...passwords, currentPassword: e.target.value })}
            />
          </div>
          <div className="sb-form-field">
            <label className="sb-label">New Password (min 8 characters) *</label>
            <input
              type="password"
              className="sb-input"
              required
              value={passwords.newPassword}
              onChange={(e) => setPasswords({ ...passwords, newPassword: e.target.value })}
            />
          </div>
          <div>
            <button type="submit" className="sb-btn sb-btn-primary" disabled={savingPassword}>
              {savingPassword ? 'Updating...' : 'Update Password'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
