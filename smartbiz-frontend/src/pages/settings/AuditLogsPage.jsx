import { useCallback, useEffect, useState } from 'react';
import DataTable from '../../components/DataTable';
import { auditApi } from '../../services/smartbizApi';
import { useToast } from '../../hooks/useToast';
import { extractErrorMessage, formatDateTime } from '../../utils/formatters';

export default function AuditLogsPage() {
  const { showToast } = useToast();
  const [rows, setRows] = useState([]);
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(1);
  const [totalElements, setTotalElements] = useState(0);

  const [moduleName, setModuleName] = useState('');
  const [actionType, setActionType] = useState('');
  const [search, setSearch] = useState('');

  const loadLogs = useCallback(async () => {
    setLoading(true);
    try {
      const res = await auditApi.search({
        moduleName: moduleName || undefined,
        actionType: actionType || undefined,
        search: search || undefined,
        page,
        size: 20,
      });
      setRows(res.content || []);
      setTotalPages(res.totalPages || 1);
      setTotalElements(res.totalElements || 0);
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setLoading(false);
    }
  }, [moduleName, actionType, search, page, showToast]);

  useEffect(() => {
    loadLogs();
  }, [loadLogs]);

  const columns = [
    { key: 'createdAt', header: 'Timestamp', render: (r) => <span className="tabular-nums">{formatDateTime(r.createdAt)}</span> },
    { key: 'actorEmail', header: 'User' },
    { key: 'actionType', header: 'Action', render: (r) => <span className="mono">{r.actionType}</span> },
    { key: 'moduleName', header: 'Module', render: (r) => <span className="mono">{r.moduleName}</span> },
    { key: 'recordId', header: 'Record ID', render: (r) => <span className="mono">{r.recordId ?? '—'}</span> },
    { key: 'description', header: 'Description' },
  ];

  return (
    <div>
      <div className="sb-toolbar">
        <div className="sb-filters">
          <input
            type="search"
            className="sb-input sb-filter-input"
            placeholder="Search user email or description..."
            value={search}
            onChange={(e) => { setPage(0); setSearch(e.target.value); }}
          />
          <select className="sb-select sb-filter-select" value={moduleName} onChange={(e) => { setPage(0); setModuleName(e.target.value); }}>
            <option value="">All Modules</option>
            {['AUTH', 'EMPLOYEE', 'CUSTOMER', 'LEAD', 'DEAL', 'PROJECT', 'TASK', 'DEPARTMENT', 'PROFILE'].map((m) => (
              <option key={m} value={m}>{m}</option>
            ))}
          </select>
          <select className="sb-select sb-filter-select" value={actionType} onChange={(e) => { setPage(0); setActionType(e.target.value); }}>
            <option value="">All Actions</option>
            {['LOGIN', 'REGISTER', 'CREATE', 'UPDATE', 'DELETE', 'ASSIGN', 'CONVERT', 'STATUS_CHANGE'].map((a) => (
              <option key={a} value={a}>{a}</option>
            ))}
          </select>
        </div>
      </div>

      <DataTable
        columns={columns}
        rows={rows}
        loading={loading}
        page={page}
        totalPages={totalPages}
        totalElements={totalElements}
        onPageChange={setPage}
      />
    </div>
  );
}
