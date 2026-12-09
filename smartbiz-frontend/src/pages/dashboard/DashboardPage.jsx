import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import KpiCard from '../../components/KpiCard';
import ChartCard from '../../components/ChartCard';
import { dashboardApi, notificationApi } from '../../services/smartbizApi';
import { useToast } from '../../hooks/useToast';
import { extractErrorMessage, formatCurrency, formatDate, formatDateTime, statusClassName } from '../../utils/formatters';

export default function DashboardPage() {
  const { showToast } = useToast();
  const [loading, setLoading] = useState(true);
  const [summary, setSummary] = useState(null);
  const [revenue, setRevenue] = useState([]);
  const [sales, setSales] = useState([]);
  const [leads, setLeads] = useState([]);
  const [employees, setEmployees] = useState([]);
  const [deadlines, setDeadlines] = useState([]);
  const [activities, setActivities] = useState([]);
  const [notifications, setNotifications] = useState([]);

  useEffect(() => {
    let active = true;
    setLoading(true);
    Promise.all([
      dashboardApi.summary(),
      dashboardApi.revenue(),
      dashboardApi.sales(),
      dashboardApi.leads(),
      dashboardApi.employees(),
      dashboardApi.upcomingDeadlines(),
      dashboardApi.recentActivities(),
      notificationApi.list({ page: 0, size: 5 }),
    ])
      .then(([sum, rev, sal, lds, emp, dl, act, notif]) => {
        if (!active) return;
        setSummary(sum);
        setRevenue(rev);
        setSales(sal);
        setLeads(lds);
        setEmployees(emp);
        setDeadlines(dl);
        setActivities(act);
        setNotifications(notif.content || []);
      })
      .catch((err) => {
        if (active) showToast(extractErrorMessage(err), 'error');
      })
      .finally(() => {
        if (active) setLoading(false);
      });

    return () => {
      active = false;
    };
  }, [showToast]);

  const revenueChartData = {
    labels: revenue.map((r) => r.month),
    datasets: [
      {
        label: 'Recognized Revenue (WON)',
        data: revenue.map((r) => Number(r.revenue || 0)),
        borderColor: '#2563eb',
        backgroundColor: 'rgba(37, 99, 235, 0.12)',
        fill: true,
        tension: 0.3,
      },
    ],
  };

  const salesChartData = {
    labels: sales.map((s) => s.stage),
    datasets: [
      {
        label: 'Pipeline Value ($)',
        data: sales.map((s) => Number(s.totalValue || 0)),
        backgroundColor: ['#93c5fd', '#60a5fa', '#3b82f6', '#16a34a', '#ef4444'],
      },
    ],
  };

  const leadChartData = {
    labels: leads.map((l) => l.label),
    datasets: [
      {
        label: 'Leads',
        data: leads.map((l) => l.count),
        backgroundColor: ['#94a3b8', '#38bdf8', '#2563eb', '#6366f1', '#16a34a', '#dc2626'],
      },
    ],
  };

  const employeeChartData = {
    labels: employees.slice(0, 6).map((e) => e.employeeName),
    datasets: [
      {
        label: 'Completed Tasks',
        data: employees.slice(0, 6).map((e) => e.completedTasks),
        backgroundColor: '#2563eb',
      },
      {
        label: 'Total Assigned',
        data: employees.slice(0, 6).map((e) => e.totalTasks),
        backgroundColor: '#cbd5e1',
      },
    ],
  };

  return (
    <div>
      <div className="sb-kpi-grid">
        <KpiCard
          label="Total Recognized Revenue"
          value={loading ? '...' : formatCurrency(summary?.totalRecognizedRevenue)}
          meta={`${summary?.wonDeals || 0} WON deals of ${summary?.totalDeals || 0} total`}
        />
        <KpiCard
          label="Active Workforce &amp; Clients"
          value={loading ? '...' : `${summary?.totalEmployees || 0} / ${summary?.totalCustomers || 0}`}
          meta="Employees / Customers"
        />
        <KpiCard
          label="Lead Pipeline &amp; Conversion"
          value={loading ? '...' : `${summary?.totalLeads || 0} (${summary?.leadConversionRate || 0}%)`}
          meta={`${summary?.convertedLeads || 0} converted to customers`}
        />
        <KpiCard
          label="Projects &amp; Task Progress"
          value={loading ? '...' : `${summary?.completedTasks || 0} / ${(summary?.pendingTasks || 0) + (summary?.completedTasks || 0)}`}
          meta={`${summary?.totalProjects || 0} projects · ${summary?.overdueTasks || 0} overdue tasks`}
        />
      </div>

      <div className="sb-grid-2">
        <ChartCard
          title="Monthly Recognized Revenue"
          subtitle="Calculated strictly from WON deals"
          type="line"
          data={revenueChartData}
        />
        <ChartCard
          title="Sales Pipeline by Stage"
          subtitle="Deal value distribution across stages"
          type="bar"
          data={salesChartData}
        />
        <ChartCard
          title="Lead Conversion Breakdown"
          subtitle="Lead count by current qualification stage"
          type="doughnut"
          data={leadChartData}
        />
        <ChartCard
          title="Employee Task Performance"
          subtitle="Completed vs assigned tasks"
          type="bar"
          data={employeeChartData}
        />
      </div>

      <div className="sb-grid-2">
        <div className="sb-card">
          <div className="sb-card-header">
            <h3 className="sb-card-title">Upcoming &amp; Overdue Task Deadlines</h3>
            <Link to="/tasks" style={{ fontSize: 13, color: '#2563eb', textDecoration: 'none' }}>
              View all
            </Link>
          </div>
          {deadlines.length === 0 ? (
            <p style={{ color: '#64748b', fontSize: 14, margin: 0 }}>No upcoming deadlines within 7 days.</p>
          ) : (
            <div className="sb-table-wrap">
              <table className="sb-table">
                <thead>
                  <tr>
                    <th>Task</th>
                    <th>Assignee</th>
                    <th>Due Date</th>
                    <th>Priority</th>
                  </tr>
                </thead>
                <tbody>
                  {deadlines.map((t) => (
                    <tr key={t.id}>
                      <td>{t.title}</td>
                      <td>{t.assignedToName}</td>
                      <td className="tabular-nums">{formatDate(t.dueDate)}</td>
                      <td>
                        <span className={statusClassName(t.overdue ? 'URGENT' : t.priority)}>
                          {t.overdue ? 'OVERDUE' : t.priority}
                        </span>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>

        <div className="sb-card">
          <div className="sb-card-header">
            <h3 className="sb-card-title">Recent System Activity &amp; Alerts</h3>
            <Link to="/notifications" style={{ fontSize: 13, color: '#2563eb', textDecoration: 'none' }}>
              Notifications
            </Link>
          </div>
          {notifications.length > 0 ? (
            <div style={{ display: 'flex', flexDirection: 'column', gap: 10, marginBottom: 16 }}>
              {notifications.map((n) => (
                <div
                  key={n.id}
                  style={{
                    paddingBottom: 8,
                    borderBottom: '1px solid #e2e8f0',
                    fontSize: 13.5,
                  }}
                >
                  <div style={{ fontWeight: 600 }}>{n.title}</div>
                  <div style={{ color: '#475569' }}>{n.message}</div>
                  <div style={{ fontSize: 12, color: '#64748b' }}>{formatDateTime(n.createdAt)}</div>
                </div>
              ))}
            </div>
          ) : null}
          {activities.length > 0 ? (
            <div style={{ fontSize: 13, color: '#475569' }}>
              {activities.slice(0, 4).map((a) => (
                <div key={a.id} style={{ padding: '6px 0', borderBottom: '1px solid #f1f5f9' }}>
                  <strong>{a.moduleName}</strong> · {a.description}
                </div>
              ))}
            </div>
          ) : (
            <p style={{ color: '#64748b', fontSize: 14, margin: 0 }}>No recent audit activity recorded.</p>
          )}
        </div>
      </div>
    </div>
  );
}
