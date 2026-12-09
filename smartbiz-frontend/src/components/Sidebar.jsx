import { NavLink } from 'react-router-dom';
import {
  FiActivity,
  FiBarChart2,
  FiBell,
  FiBriefcase,
  FiCheckSquare,
  FiDollarSign,
  FiFileText,
  FiFolder,
  FiHome,
  FiSettings,
  FiShield,
  FiTarget,
  FiUser,
  FiUsers,
  FiX,
} from 'react-icons/fi';
import { useAuth } from '../hooks/useAuth';

const NAV_ITEMS = [
  { to: '/dashboard', label: 'Dashboard', icon: FiHome, roles: ['ADMIN', 'MANAGER', 'EMPLOYEE'] },
  { to: '/employees', label: 'Employees', icon: FiUsers, roles: ['ADMIN', 'MANAGER', 'EMPLOYEE'] },
  { to: '/customers', label: 'Customers', icon: FiBriefcase, roles: ['ADMIN', 'MANAGER', 'EMPLOYEE'] },
  { to: '/leads', label: 'Leads', icon: FiTarget, roles: ['ADMIN', 'MANAGER', 'EMPLOYEE'] },
  { to: '/sales', label: 'Sales & Deals', icon: FiDollarSign, roles: ['ADMIN', 'MANAGER', 'EMPLOYEE'] },
  { to: '/projects', label: 'Projects', icon: FiFolder, roles: ['ADMIN', 'MANAGER', 'EMPLOYEE'] },
  { to: '/tasks', label: 'Tasks', icon: FiCheckSquare, roles: ['ADMIN', 'MANAGER', 'EMPLOYEE'] },
  { to: '/analytics', label: 'Analytics', icon: FiBarChart2, roles: ['ADMIN', 'MANAGER'] },
  { to: '/reports', label: 'Reports', icon: FiFileText, roles: ['ADMIN', 'MANAGER'] },
  { to: '/notifications', label: 'Notifications', icon: FiBell, roles: ['ADMIN', 'MANAGER', 'EMPLOYEE'] },
  { to: '/profile', label: 'Profile', icon: FiUser, roles: ['ADMIN', 'MANAGER', 'EMPLOYEE'] },
  { to: '/settings', label: 'Settings', icon: FiSettings, roles: ['ADMIN', 'MANAGER', 'EMPLOYEE'] },
  { to: '/audit-logs', label: 'Audit Logs', icon: FiShield, roles: ['ADMIN'] },
];

export default function Sidebar({ open, onClose }) {
  const { user } = useAuth();
  const role = user?.role || 'EMPLOYEE';

  const visibleItems = NAV_ITEMS.filter((item) => item.roles.includes(role));

  return (
    <>
      <div
        className={`sb-sidebar-backdrop ${open ? 'open' : ''}`}
        onClick={onClose}
        aria-hidden="true"
      />
      <aside className={`sb-sidebar ${open ? 'open' : ''}`} aria-label="Primary Navigation">
        <div className="sb-sidebar-brand">
          <NavLink to="/dashboard" className="sb-brand-wordmark" onClick={onClose}>
            <FiActivity style={{ marginRight: 8, verticalAlign: '-2px' }} />
            SmartBiz
          </NavLink>
          <button
            type="button"
            className="sb-btn sb-btn-secondary sb-btn-icon sb-mobile-toggle"
            onClick={onClose}
            aria-label="Close navigation menu"
          >
            <FiX size={16} />
          </button>
        </div>

        <nav className="sb-nav">
          <div className="sb-nav-section">Workspace</div>
          {visibleItems.map((item) => {
            const Icon = item.icon;
            return (
              <NavLink
                key={item.to}
                to={item.to}
                onClick={onClose}
                className={({ isActive }) => `sb-nav-link ${isActive ? 'active' : ''}`}
              >
                <Icon size={16} />
                <span>{item.label}</span>
              </NavLink>
            );
          })}
        </nav>
      </aside>
    </>
  );
}
