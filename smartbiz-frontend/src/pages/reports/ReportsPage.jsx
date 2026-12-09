import { useEffect, useState } from 'react';
import { FiDownload } from 'react-icons/fi';
import { departmentApi, reportApi } from '../../services/smartbizApi';
import { useToast } from '../../hooks/useToast';
import { extractErrorMessage, formatCurrency } from '../../utils/formatters';

const REPORT_MODULES = [
  { id: 'revenue', label: 'Recognized Revenue Report (WON Deals)' },
  { id: 'sales', label: 'Sales & Deal Pipeline Report' },
  { id: 'employees', label: 'Employee Directory & Salary Report' },
  { id: 'customers', label: 'Customer CRM Report' },
  { id: 'leads', label: 'Lead Scoring & Pipeline Report' },
  { id: 'projects', label: 'Project Portfolio Report' },
  { id: 'tasks', label: 'Task Execution & Deadlines Report' },
];

export default function ReportsPage() {
  const { showToast } = useToast();
  const [departments, setDepartments] = useState([]);
  const [module, setModule] = useState('revenue');
  const [departmentId, setDepartmentId] = useState('');
  const [startDate, setStartDate] = useState('');
  const [endDate, setEndDate] = useState('');
  const [downloading, setDownloading] = useState(false);

  const [revenueRows, setRevenueRows] = useState([]);
  const [employeePerf, setEmployeePerf] = useState([]);

  useEffect(() => {
    departmentApi.getAll().then(setDepartments).catch(() => {});
    reportApi.revenue().then(setRevenueRows).catch(() => {});
    reportApi.employees().then(setEmployeePerf).catch(() => {});
  }, []);

  const handleExport = async (format) => {
    setDownloading(true);
    try {
      const blob = await reportApi.exportFile({
        module,
        format,
        departmentId: departmentId || undefined,
        startDate: startDate || undefined,
        endDate: endDate || undefined,
      });
      const ext = format === 'excel' ? 'xlsx' : 'pdf';
      const url = window.URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.download = `smartbiz-${module}-report.${ext}`;
      document.body.appendChild(link);
      link.click();
      link.remove();
      window.URL.revokeObjectURL(url);
      showToast(`Exported ${module} report as ${ext.toUpperCase()}.`);
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setDownloading(false);
    }
  };

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 24 }}>
      <div className="sb-card">
        <div className="sb-card-header">
          <div>
            <h2 className="sb-card-title">Generate &amp; Export Business Reports</h2>
            <p style={{ margin: '4px 0 0', fontSize: 13.5, color: '#64748b' }}>
              Select a module and optional filters to download formatted PDF or Excel (.xlsx) reports from live MySQL data.
            </p>
          </div>
        </div>

        <div className="sb-form-grid" style={{ marginBottom: 20 }}>
          <div className="sb-form-field">
            <label className="sb-label">Report Module</label>
            <select className="sb-select" value={module} onChange={(e) => setModule(e.target.value)}>
              {REPORT_MODULES.map((m) => (
                <option key={m.id} value={m.id}>{m.label}</option>
              ))}
            </select>
          </div>
          <div className="sb-form-field">
            <label className="sb-label">Department Filter (Optional)</label>
            <select className="sb-select" value={departmentId} onChange={(e) => setDepartmentId(e.target.value)}>
              <option value="">All Departments</option>
              {departments.map((d) => <option key={d.id} value={d.id}>{d.name}</option>)}
            </select>
          </div>
          <div className="sb-form-field">
            <label className="sb-label">Start Date</label>
            <input type="date" className="sb-input" value={startDate} onChange={(e) => setStartDate(e.target.value)} />
          </div>
          <div className="sb-form-field">
            <label className="sb-label">End Date</label>
            <input type="date" className="sb-input" value={endDate} onChange={(e) => setEndDate(e.target.value)} />
          </div>
        </div>

        <div style={{ display: 'flex', gap: 12, flexWrap: 'wrap' }}>
          <button type="button" className="sb-btn sb-btn-primary" disabled={downloading} onClick={() => handleExport('pdf')}>
            <FiDownload size={15} /> Export PDF
          </button>
          <button type="button" className="sb-btn sb-btn-secondary" disabled={downloading} onClick={() => handleExport('excel')}>
            <FiDownload size={15} /> Export Excel (.xlsx)
          </button>
        </div>
      </div>

      <div className="sb-grid-2">
        <div className="sb-card">
          <div className="sb-card-header">
            <h3 className="sb-card-title">Monthly Recognized Revenue Summary</h3>
          </div>
          <div className="sb-table-wrap">
            <table className="sb-table">
              <thead><tr><th>Month</th><th>WON Deals</th><th className="sb-text-right">Revenue</th></tr></thead>
              <tbody>
                {revenueRows.length === 0 ? (
                  <tr><td colSpan={3} style={{ color: '#64748b' }}>No WON deal revenue recorded yet.</td></tr>
                ) : (
                  revenueRows.map((r) => (
                    <tr key={r.month}>
                      <td className="mono">{r.month}</td>
                      <td className="tabular-nums">{r.dealCount}</td>
                      <td className="sb-text-right tabular-nums">{formatCurrency(r.revenue)}</td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </div>

        <div className="sb-card">
          <div className="sb-card-header">
            <h3 className="sb-card-title">Employee Task Completion Summary</h3>
          </div>
          <div className="sb-table-wrap">
            <table className="sb-table">
              <thead><tr><th>Employee</th><th>Completed</th><th>Total</th><th className="sb-text-right">Rate</th></tr></thead>
              <tbody>
                {employeePerf.length === 0 ? (
                  <tr><td colSpan={4} style={{ color: '#64748b' }}>No task metrics available.</td></tr>
                ) : (
                  employeePerf.map((e) => (
                    <tr key={e.employeeId}>
                      <td>{e.employeeName}</td>
                      <td className="tabular-nums">{e.completedTasks}</td>
                      <td className="tabular-nums">{e.totalTasks}</td>
                      <td className="sb-text-right mono">{e.completionRate}%</td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
  );
}
