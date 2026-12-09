import { useState } from 'react';
import { Outlet } from 'react-router-dom';
import Sidebar from '../components/Sidebar';
import Navbar from '../components/Navbar';

export default function AppLayout() {
  const [sidebarOpen, setSidebarOpen] = useState(false);

  return (
    <div className="sb-shell">
      <Sidebar open={sidebarOpen} onClose={() => setSidebarOpen(false)} />
      <div className="sb-main">
        <Navbar onOpenSidebar={() => setSidebarOpen(true)} />
        <main className="sb-content">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
