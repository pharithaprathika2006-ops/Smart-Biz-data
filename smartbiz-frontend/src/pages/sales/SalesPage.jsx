import { useCallback, useEffect, useState } from 'react';
import { FiEdit2, FiPlus, FiTrash2 } from 'react-icons/fi';
import DataTable from '../../components/DataTable';
import Modal from '../../components/Modal';
import ConfirmDialog from '../../components/ConfirmDialog';
import KpiCard from '../../components/KpiCard';
import { customerApi, dashboardApi, dealApi, employeeApi, leadApi } from '../../services/smartbizApi';
import { useAuth } from '../../hooks/useAuth';
import { useToast } from '../../hooks/useToast';
import { extractErrorMessage, formatCurrency, formatDate, statusClassName } from '../../utils/formatters';

const EMPTY_FORM = {
  title: '',
  customerId: '',
  leadId: '',
  salesRepId: '',
  stage: 'NEW',
  dealValue: '',
  expectedCloseDate: '',
  notes: '',
};

export default function SalesPage() {
  const { user } = useAuth();
  const { showToast } = useToast();
  const canManage = user?.role === 'ADMIN' || user?.role === 'MANAGER';
  const canDelete = user?.role === 'ADMIN';

  const [rows, setRows] = useState([]);
  const [customers, setCustomers] = useState([]);
  const [employees, setEmployees] = useState([]);
  const [leads, setLeads] = useState([]);
  const [summary, setSummary] = useState(null);
  const [loading, setLoading] = useState(true);

  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(1);
  const [totalElements, setTotalElements] = useState(0);
  const [search, setSearch] = useState('');
  const [stage, setStage] = useState('');

  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState(EMPTY_FORM);
  const [saving, setSaving] = useState(false);
  const [deleteTarget, setDeleteTarget] = useState(null);
  const [deleting, setDeleting] = useState(false);

  const loadDeals = useCallback(async () => {
    setLoading(true);
    try {
      const [res, sum] = await Promise.all([
        dealApi.search({ search: search || undefined, stage: stage || undefined, page, size: 10 }),
        dashboardApi.summary(),
      ]);
      setRows(res.content || []);
      setTotalPages(res.totalPages || 1);
      setTotalElements(res.totalElements || 0);
      setSummary(sum);
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setLoading(false);
    }
  }, [search, stage, page, showToast]);

  useEffect(() => {
    loadDeals();
  }, [loadDeals]);

  useEffect(() => {
    customerApi.search({ page: 0, size: 100 }).then((r) => setCustomers(r.content || [])).catch(() => {});
    employeeApi.search({ page: 0, size: 100 }).then((r) => setEmployees(r.content || [])).catch(() => {});
    leadApi.search({ page: 0, size: 100 }).then((r) => setLeads(r.content || [])).catch(() => {});
  }, []);

  const openCreate = () => {
    setEditing(null);
    setForm({
      ...EMPTY_FORM,
      customerId: customers[0]?.id ? String(customers[0].id) : '',
      salesRepId: employees[0]?.id ? String(employees[0].id) : '',
    });
    setModalOpen(true);
  };

  const openEdit = (d) => {
    setEditing(d);
    setForm({
      title: d.title,
      customerId: String(d.customerId),
      leadId: d.leadId ? String(d.leadId) : '',
      salesRepId: String(d.salesRepId),
      stage: d.stage,
      dealValue: String(d.dealValue),
      expectedCloseDate: d.expectedCloseDate || '',
      notes: d.notes || '',
    });
    setModalOpen(true);
  };

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      const payload = {
        ...form,
        customerId: Number(form.customerId),
        leadId: form.leadId ? Number(form.leadId) : null,
        salesRepId: Number(form.salesRepId),
        dealValue: Number(form.dealValue || 0),
        expectedCloseDate: form.expectedCloseDate || null,
      };
      if (editing) {
        await dealApi.update(editing.id, payload);
        showToast('Deal updated.');
      } else {
        await dealApi.create(payload);
        showToast('Deal created.');
      }
      setModalOpen(false);
      loadDeals();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async () => {
    if (!deleteTarget) return;
    setDeleting(true);
    try {
      await dealApi.remove(deleteTarget.id);
      showToast('Deal deleted.');
      setDeleteTarget(null);
      loadDeals();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setDeleting(false);
    }
  };

  const columns = [
    { key: 'dealCode', header: 'Code', render: (r) => <span className="mono">{r.dealCode}</span> },
    { key: 'title', header: 'Deal Title', render: (r) => <strong>{r.title}</strong> },
    { key: 'customerName', header: 'Customer' },
    { key: 'salesRepName', header: 'Sales Rep' },
    { key: 'dealValue', header: 'Value', align: 'right', render: (r) => <span className="tabular-nums">{formatCurrency(r.dealValue)}</span> },
    { key: 'expectedCloseDate', header: 'Expected Close', render: (r) => <span className="tabular-nums">{formatDate(r.expectedCloseDate)}</span> },
    { key: 'stage', header: 'Stage', render: (r) => <span className={statusClassName(r.stage)}>{r.stage}</span> },
    {
      key: 'actions',
      header: 'Actions',
      align: 'right',
      render: (r) => (
        <div style={{ display: 'inline-flex', gap: 6 }}>
          {canManage ? (
            <button type="button" className="sb-btn sb-btn-secondary sb-btn-icon" onClick={() => openEdit(r)} title="Edit">
              <FiEdit2 size={14} />
            </button>
          ) : null}
          {canDelete ? (
            <button type="button" className="sb-btn sb-btn-danger sb-btn-icon" onClick={() => setDeleteTarget(r)} title="Delete">
              <FiTrash2 size={14} />
            </button>
          ) : null}
        </div>
      ),
    },
  ];

  return (
    <div>
      <div className="sb-kpi-grid" style={{ gridTemplateColumns: 'repeat(3, minmax(0, 1fr))' }}>
        <KpiCard
          label="Recognized Revenue (WON Only)"
          value={formatCurrency(summary?.totalRecognizedRevenue)}
          meta="Pending and lost deals excluded"
        />
        <KpiCard label="Won Deals" value={summary?.wonDeals || 0} meta="Closed successful transactions" />
        <KpiCard label="Total Pipeline Deals" value={summary?.totalDeals || 0} meta="Across all sales stages" />
      </div>

      <div className="sb-toolbar">
        <div className="sb-filters">
          <input
            type="search"
            className="sb-input sb-filter-input"
            placeholder="Search deal, code, customer..."
            value={search}
            onChange={(e) => { setPage(0); setSearch(e.target.value); }}
          />
          <select className="sb-select sb-filter-select" value={stage} onChange={(e) => { setPage(0); setStage(e.target.value); }}>
            <option value="">All Stages</option>
            {['NEW', 'NEGOTIATION', 'PROPOSAL', 'WON', 'LOST'].map((s) => <option key={s} value={s}>{s}</option>)}
          </select>
        </div>
        {canManage ? (
          <button type="button" className="sb-btn sb-btn-primary" onClick={openCreate}>
            <FiPlus size={16} /> New Deal
          </button>
        ) : null}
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

      <Modal
        open={modalOpen}
        title={editing ? 'Update Sales Deal' : 'Create Sales Deal'}
        onClose={() => setModalOpen(false)}
        footer={
          <>
            <button type="button" className="sb-btn sb-btn-secondary" onClick={() => setModalOpen(false)}>Cancel</button>
            <button type="submit" form="deal-form" className="sb-btn sb-btn-primary" disabled={saving}>
              {saving ? 'Saving...' : 'Save Deal'}
            </button>
          </>
        }
      >
        <form id="deal-form" onSubmit={handleSave} className="sb-form-grid">
          <div className="sb-form-field full">
            <label className="sb-label">Deal Title *</label>
            <input className="sb-input" required value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} />
          </div>
          <div className="sb-form-field">
            <label className="sb-label">Customer *</label>
            <select className="sb-select" required value={form.customerId} onChange={(e) => setForm({ ...form, customerId: e.target.value })}>
              <option value="">Select customer</option>
              {customers.map((c) => <option key={c.id} value={c.id}>{c.customerName}</option>)}
            </select>
          </div>
          <div className="sb-form-field">
            <label className="sb-label">Sales Representative *</label>
            <select className="sb-select" required value={form.salesRepId} onChange={(e) => setForm({ ...form, salesRepId: e.target.value })}>
              <option value="">Select sales rep</option>
              {employees.map((e) => <option key={e.id} value={e.id}>{e.fullName}</option>)}
            </select>
          </div>
          <div className="sb-form-field">
            <label className="sb-label">Deal Stage</label>
            <select className="sb-select" value={form.stage} onChange={(e) => setForm({ ...form, stage: e.target.value })}>
              {['NEW', 'NEGOTIATION', 'PROPOSAL', 'WON', 'LOST'].map((s) => <option key={s} value={s}>{s}</option>)}
            </select>
          </div>
          <div className="sb-form-field">
            <label className="sb-label">Deal Value ($) *</label>
            <input type="number" step="0.01" min="0" className="sb-input" required value={form.dealValue} onChange={(e) => setForm({ ...form, dealValue: e.target.value })} />
          </div>
          <div className="sb-form-field">
            <label className="sb-label">Linked Lead (Optional)</label>
            <select className="sb-select" value={form.leadId} onChange={(e) => setForm({ ...form, leadId: e.target.value })}>
              <option value="">None</option>
              {leads.map((l) => <option key={l.id} value={l.id}>{l.leadName}</option>)}
            </select>
          </div>
          <div className="sb-form-field">
            <label className="sb-label">Expected Close Date</label>
            <input type="date" className="sb-input" value={form.expectedCloseDate} onChange={(e) => setForm({ ...form, expectedCloseDate: e.target.value })} />
          </div>
          <div className="sb-form-field full">
            <label className="sb-label">Notes</label>
            <textarea className="sb-textarea" rows={3} value={form.notes} onChange={(e) => setForm({ ...form, notes: e.target.value })} />
          </div>
        </form>
      </Modal>

      <ConfirmDialog
        open={Boolean(deleteTarget)}
        title="Delete Deal"
        message={`Delete deal ${deleteTarget?.title || ''}?`}
        loading={deleting}
        onConfirm={handleDelete}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  );
}
