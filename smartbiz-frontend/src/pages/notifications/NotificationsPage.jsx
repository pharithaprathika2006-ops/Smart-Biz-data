import { useCallback, useEffect, useState } from 'react';
import { FiCheck, FiCheckCircle, FiTrash2 } from 'react-icons/fi';
import { notificationApi } from '../../services/smartbizApi';
import { useToast } from '../../hooks/useToast';
import { extractErrorMessage, formatDateTime } from '../../utils/formatters';

export default function NotificationsPage() {
  const { showToast } = useToast();
  const [items, setItems] = useState([]);
  const [unreadCount, setUnreadCount] = useState(0);
  const [loading, setLoading] = useState(true);

  const load = useCallback(async () => {
    setLoading(true);
    try {
      const [listRes, countRes] = await Promise.all([
        notificationApi.list({ page: 0, size: 50 }),
        notificationApi.unreadCount(),
      ]);
      setItems(listRes.content || []);
      setUnreadCount(countRes.unreadCount || 0);
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setLoading(false);
    }
  }, [showToast]);

  useEffect(() => {
    load();
  }, [load]);

  const handleMarkRead = async (id) => {
    try {
      await notificationApi.markRead(id);
      load();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleMarkAllRead = async () => {
    try {
      await notificationApi.markAllRead();
      showToast('All notifications marked as read.');
      load();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleDelete = async (id) => {
    try {
      await notificationApi.remove(id);
      showToast('Notification deleted.');
      load();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  return (
    <div className="sb-card">
      <div className="sb-card-header">
        <div>
          <h2 className="sb-card-title">Notifications Center</h2>
          <div style={{ fontSize: 13, color: '#64748b' }}>
            {unreadCount} unread alert{unreadCount === 1 ? '' : 's'}
          </div>
        </div>
        <button type="button" className="sb-btn sb-btn-secondary" onClick={handleMarkAllRead} disabled={unreadCount === 0}>
          <FiCheckCircle size={15} /> Mark All Read
        </button>
      </div>

      {loading ? (
        <p style={{ color: '#64748b' }}>Loading notifications...</p>
      ) : items.length === 0 ? (
        <div className="sb-empty-state">
          <h3 style={{ fontSize: '1rem', marginBottom: 4 }}>No notifications</h3>
          <p style={{ margin: 0, fontSize: 14 }}>Task assignments, deadline warnings, and deal updates will appear here.</p>
        </div>
      ) : (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
          {items.map((n) => (
            <div
              key={n.id}
              style={{
                display: 'flex',
                justifyContent: 'space-between',
                alignItems: 'flex-start',
                gap: 16,
                padding: 14,
                borderRadius: 8,
                border: '1px solid #e2e8f0',
                background: n.isRead ? '#ffffff' : '#eff6ff',
              }}
            >
              <div>
                <div style={{ fontWeight: 600, fontSize: 14.5 }}>
                  {n.title} · <span style={{ fontSize: 12, color: '#64748b' }}>{n.type}</span>
                </div>
                <div style={{ color: '#334155', fontSize: 13.5, marginTop: 4 }}>{n.message}</div>
                <div style={{ color: '#64748b', fontSize: 12, marginTop: 6 }}>{formatDateTime(n.createdAt)}</div>
              </div>
              <div style={{ display: 'flex', gap: 6, flexShrink: 0 }}>
                {!n.isRead ? (
                  <button type="button" className="sb-btn sb-btn-secondary sb-btn-icon" onClick={() => handleMarkRead(n.id)} title="Mark as read">
                    <FiCheck size={14} />
                  </button>
                ) : null}
                <button type="button" className="sb-btn sb-btn-danger sb-btn-icon" onClick={() => handleDelete(n.id)} title="Delete">
                  <FiTrash2 size={14} />
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
