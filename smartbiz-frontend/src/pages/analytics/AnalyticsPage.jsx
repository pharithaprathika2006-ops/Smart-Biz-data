import { useCallback, useEffect, useState } from 'react';
import ChartCard from '../../components/ChartCard';
import KpiCard from '../../components/KpiCard';
import { analyticsApi, departmentApi } from '../../services/smartbizApi';
import { useToast } from '../../hooks/useToast';
import { extractErrorMessage, formatCurrency } from '../../utils/formatters';

export default function AnalyticsPage() {
  const { showToast } = useToast();
  const [departments, setDepartments] = useState([]);
  const [departmentId, setDepartmentId] = useState('');
  const [startDate, setStartDate] = useState('');
  const [endDate, setEndDate] = useState('');

  const [revenue, setRevenue] = useState([]);
  const [sales, setSales] = useState([]);
  const [customers, setCustomers] = useState([]);
  const [projects, setProjects] = useState([]);
  const [tasks, setTasks] = useState([]);
  const [deptHeadcount, setDeptHeadcount] = useState([]);

  const loadAnalytics = useCallback(async () => {
    try {
      const params = {
        departmentId: departmentId || undefined,
        startDate: startDate || undefined,
        endDate: endDate || undefined,
      };
      const [rev, sal, cust, proj, tsk, dept] = await Promise.all([
        analyticsApi.revenue(params),
        analyticsApi.sales(),
        analyticsApi.customers(),
        analyticsApi.projects(),
        analyticsApi.tasks(),
        analyticsApi.departments(),
      ]);
      setRevenue(rev);
      setSales(sal);
      setCustomers(cust);
      setProjects(proj);
      setTasks(tsk);
      setDeptHeadcount(dept);
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  }, [departmentId, startDate, endDate, showToast]);

  useEffect(() => {
    departmentApi.getAll().then(setDepartments).catch(() => {});
  }, []);

  useEffect(() => {
    loadAnalytics();
  }, [loadAnalytics]);

  const totalFilteredRevenue = revenue.reduce((acc, r) => acc + Number(r.revenue || 0), 0);
  const wonDealsCount = revenue.reduce((acc, r) => acc + Number(r.dealCount || 0), 0);

  return (
    <div>
      <div className="sb-toolbar">
        <div className="sb-filters">
          <select className="sb-select sb-filter-select" value={departmentId} onChange={(e) => setDepartmentId(e.target.value)}>
            <option value="">All Departments</option>
            {departments.map((d) => <option key={d.id} value={d.id}>{d.name}</option>)}
          </select>
          <input type="date" className="sb-input" style={{ width: 165 }} value={startDate} onChange={(e) => setStartDate(e.target.value)} aria-label="Start date" />
          <input type="date" className="sb-input" style={{ width: 165 }} value={endDate} onChange={(e) => setEndDate(e.target.value)} aria-label="End date" />
          <button
            type="button"
            className="sb-btn sb-btn-secondary"
            onClick={() => { setDepartmentId(''); setStartDate(''); setEndDate(''); }}
          >
            Reset Filters
          </button>
        </div>
      </div>

      <div className="sb-kpi-grid" style={{ gridTemplateColumns: 'repeat(3, minmax(0, 1fr))' }}>
        <KpiCard label="Filtered Recognized Revenue" value={formatCurrency(totalFilteredRevenue)} meta="WON deals within filter window" />
        <KpiCard label="Closed Won Deals" value={wonDealsCount} meta="Matched transactions" />
        <KpiCard label="Tracked Departments" value={deptHeadcount.length} meta="Active organizational units" />
      </div>

      <div className="sb-grid-2">
        <ChartCard
          title="Monthly Revenue Trend"
          type="line"
          data={{
            labels: revenue.map((r) => r.month),
            datasets: [{
              label: 'Revenue ($)',
              data: revenue.map((r) => Number(r.revenue || 0)),
              borderColor: '#2563eb',
              backgroundColor: 'rgba(37,99,235,0.12)',
              fill: true,
            }],
          }}
        />
        <ChartCard
          title="Sales Comparison by Stage"
          type="bar"
          data={{
            labels: sales.map((s) => s.stage),
            datasets: [{
              label: 'Stage Value ($)',
              data: sales.map((s) => Number(s.totalValue || 0)),
              backgroundColor: '#3b82f6',
            }],
          }}
        />
        <ChartCard
          title="Customer Growth Over Time"
          type="bar"
          data={{
            labels: customers.map((c) => c.label),
            datasets: [{
              label: 'New Customers',
              data: customers.map((c) => c.count),
              backgroundColor: '#16a34a',
            }],
          }}
        />
        <ChartCard
          title="Project Completion Statistics"
          type="doughnut"
          data={{
            labels: projects.map((p) => p.label),
            datasets: [{
              label: 'Projects',
              data: projects.map((p) => p.count),
              backgroundColor: ['#94a3b8', '#2563eb', '#d97706', '#16a34a', '#dc2626'],
            }],
          }}
        />
        <ChartCard
          title="Task Status Breakdown"
          type="doughnut"
          data={{
            labels: tasks.map((t) => t.label),
            datasets: [{
              label: 'Tasks',
              data: tasks.map((t) => t.count),
              backgroundColor: ['#94a3b8', '#2563eb', '#6366f1', '#16a34a'],
            }],
          }}
        />
        <ChartCard
          title="Department Headcount"
          type="bar"
          data={{
            labels: deptHeadcount.map((d) => d.label),
            datasets: [{
              label: 'Employees',
              data: deptHeadcount.map((d) => d.count),
              backgroundColor: '#1d4ed8',
            }],
          }}
        />
      </div>
    </div>
  );
}
