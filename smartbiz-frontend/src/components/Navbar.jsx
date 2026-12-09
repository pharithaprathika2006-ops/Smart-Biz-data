import { useEffect, useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { FiBell, FiLogOut, FiMenu } from 'react-icons/fi';
import { useAuth } from '../hooks/useAuth';
import { notificationApi } from '../services/smartbizApi';

const ROUTE_TITLES = {
  '/dashboard': 'Executive Dashboard',
  '/employees': 'Employee Management',
  '/customers': 'Customer CRM',
  '/leads': 'Lead Pipeline & Scoring',
  '/sales': 'Sales & Deal Management',
  '/projects': 'Project Portfolio',
  '/tasks': 'Task Execution',
  '/analytics': 'Business Analytics',
  '/reports': 'Reports & Exports',
  '/notifications': 'Notifications',
  '/profile': 'My Profile',
  '/settings': 'Workspace Settings',
  '/audit-logs': 'System Audit Logs',
};

export default function Navbar({ onOpenSidebar }) {
  const { user, logout } = useAuth();
  const location = useLocation();
  const navigate = useNavigate();
  const [unreadCount, setUnreadCount] = useState(0);

  const pageTitle = ROUTE_TITLES[location.pathname] || 'SmartBiz';

  useEffect(() => {
    let active = true;
    notificationApi
      .unreadCount()
      .then((res) => {
        if (active) setUnreadCount(res.unreadCount || 0);
      })
      .catch(() => {});
    return () => {
      active = false;
    };
  }, [location.pathname]);

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <header className="sb-topbar">
      <div className="sb-topbar-left">
        <button
          type="button"
          className="sb-btn sb-btn-secondary sb-btn-icon sb-mobile-toggle"
          onClick={onOpenSidebar}
          aria-label="Open navigation menu"
        >
          <FiMenu size={18} />
        </button>
        <h1 className="sb-page-title">{pageTitle}</h1>
      </div>

      <div className="sb-topbar-right">
        <Link
          to="/notifications"
          className="sb-btn sb-btn-secondary"
          aria-label="View notifications"
        >
          <FiBell size={15} />
          <span className="tabular-nums">{unreadCount} unread</span>
        </Link>

        <Link
          to="/profile"
          style={{
            textDecoration: 'none',
            color: '#0f172a',
            fontSize: '13.5px',
            fontWeight: 500,
            whiteSpace: 'nowrap',
          }}
        >
          {user?.fullName} · <span style={{ color: '#2563eb' }}>{user?.role}</span>
        </Link>

        <button
          type="button"
          className="sb-btn sb-btn-secondary"
          onClick={handleLogout}
        >
          <FiLogOut size={15} />
          <span>Sign out</span>
        </button>
      </div>
    </header>
  );
}
