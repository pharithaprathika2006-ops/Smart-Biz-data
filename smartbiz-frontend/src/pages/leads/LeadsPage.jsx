import { useCallback, useEffect, useState } from 'react';
import { FiEdit2, FiPlus, FiRepeat, FiTrash2 } from 'react-icons/fi';
import DataTable from '../../components/DataTable';
import Modal from '../../components/Modal';
import ConfirmDialog from '../../components/ConfirmDialog';
import { employeeApi, leadApi } from '../../services/smartbizApi';
import { useAuth } from '../../hooks/useAuth';
import { useToast } from '../../hooks/useToast';
import { extractErrorMessage, formatCurrency, formatDate, statusClassName } from '../../utils/formatters';

const EMPTY_FORM = {
  leadName: '',
  email: '',
  phone: '',
  companyName: '',
  source: 'WEBSITE',
  status: 'NEW',
  priority: 'MEDIUM',
  estimatedBudget: '',
  engagementScore: 20,
  budgetScore: 15,
  interestScore: 15,
  followUpDate: '',
  assignedToId: '',
  notes: '',
};

export default function LeadsPage() {
  const { user } = useAuth();
  const { showToast } = useToast();
  const canManage = user?.role === 'ADMIN' || user?.role === 'MANAGER';
  const canDelete = user?.role === 'ADMIN';

  const [rows, setRows] = useState([]);
  const [employees, setEmployees] = useState([]);
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(1);
  const [totalElements, setTotalElements] = useState(0);

  const [search, setSearch] = useState('');
  const [status, setStatus] = useState('');
  const [priority, setPriority] = useState('');

  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState(EMPTY_FORM);
  const [saving, setSaving] = useState(false);
  const [deleteTarget, setDeleteTarget] = useState(null);
  const [deleting, setDeleting] = useState(false);

  const [convertTarget, setConvertTarget] = useState(null);
  const [convertForm, setConvertForm] = useState({ customerType: 'SMB', createDeal: true, dealTitle: '', dealValue: '' });

  const loadLeads = useCallback(async () => {
    setLoading(true);
    try {
      const res = await leadApi.search({
        search: search || undefined,
        status: status || undefined,
        priority: priority || undefined,
        page,
        size: 10,
      });
      setRows(res.content || []);
      setTotalPages(res.totalPages || 1);
      setTotalElements(res.totalElements || 0);
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setLoading(false);
    }
  }, [search, status, priority, page, showToast]);

  useEffect(() => {
    loadLeads();
  }, [loadLeads]);

  useEffect(() => {
    employeeApi.search({ page: 0, size: 100 }).then((r) => setEmployees(r.content || [])).catch(() => {});
  }, []);

  const openCreate = () => {
    setEditing(null);
    setForm(EMPTY_FORM);
    setModalOpen(true);
  };

  const openEdit = (l) => {
    setEditing(l);
    setForm({
      leadName: l.leadName,
      email: l.email,
      phone: l.phone || '',
      companyName: l.companyName || '',
      source: l.source || 'WEBSITE',
      status: l.status,
      priority: l.priority,
      estimatedBudget: l.estimatedBudget != null ? String(l.estimatedBudget) : '',
      engagementScore: l.engagementScore ?? 0,
      budgetScore: l.budgetScore ?? 0,
      interestScore: l.interestScore ?? 0,
      followUpDate: l.followUpDate || '',
      assignedToId: l.assignedToId ? String(l.assignedToId) : '',
      notes: l.notes || '',
    });
    setModalOpen(true);
  };

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      const payload = {
        ...form,
        estimatedBudget: form.estimatedBudget ? Number(form.estimatedBudget) : null,
        engagementScore: Number(form.engagementScore),
        budgetScore: Number(form.budgetScore),
        interestScore: Number(form.interestScore),
        followUpDate: form.followUpDate || null,
        assignedToId: form.assignedToId ? Number(form.assignedToId) : null,
      };
      if (editing) {
        await leadApi.update(editing.id, payload);
        showToast('Lead updated.');
      } else {
        await leadApi.create(payload);
        showToast('Lead created.');
      }
      setModalOpen(false);
      loadLeads();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setSaving(false);
    }
  };

  const handleConvert = async (e) => {
    e.preventDefault();
    if (!convertTarget) return;
    try {
      await leadApi.convert(convertTarget.id, {
        customerType: convertForm.customerType,
        createDeal: convertForm.createDeal,
        dealTitle: convertForm.dealTitle || undefined,
        dealValue: convertForm.dealValue ? Number(convertForm.dealValue) : undefined,
      });
      showToast('Lead converted to customer successfully.');
      setConvertTarget(null);
      loadLeads();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleDelete = async () => {
    if (!deleteTarget) return;
    setDeleting(true);
    try {
      await leadApi.remove(deleteTarget.id);
      showToast('Lead deleted.');
      setDeleteTarget(null);
      loadLeads();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setDeleting(false);
    }
  };

  const totalPreviewScore =
    Number(form.engagementScore || 0) + Number(form.budgetScore || 0) + Number(form.interestScore || 0);

  const columns = [
    {
      key: 'leadName',
      header: 'Lead',
      render: (r) => (
        <div>
          <div style={{ fontWeight: 600 }}>{r.leadName}</div>
          <div style={{ fontSize: 12, color: '#64748b' }}>{r.companyName || r.email}</div>
        </div>
      ),
    },
    { key: 'totalScore', header: 'Score', render: (r) => <span className="mono">{r.totalScore}/100</span> },
    { key: 'estimatedBudget', header: 'Est. Budget', align: 'right', render: (r) => <span className="tabular-nums">{r.estimatedBudget ? formatCurrency(r.estimatedBudget) : '—'}</span> },
    { key: 'assignedToName', header: 'Assigned To', render: (r) => r.assignedToName || 'Unassigned' },
    { key: 'followUpDate', header: 'Follow-Up', render: (r) => <span className="tabular-nums">{formatDate(r.followUpDate)}</span> },
    { key: 'priority', header: 'Priority', render: (r) => <span className={statusClassName(r.priority)}>{r.priority}</span> },
    { key: 'status', header: 'Status', render: (r) => <span className={statusClassName(r.status)}>{r.status}</span> },
    {
      key: 'actions',
      header: 'Actions',
      align: 'right',
      render: (r) => (
        <div style={{ display: 'inline-flex', gap: 6 }}>
          {canManage && r.status !== 'CONVERTED' && r.status !== 'LOST' ? (
            <button
              type="button"
              className="sb-btn sb-btn-secondary sb-btn-icon"
              onClick={() => {
                setConvertTarget(r);
                setConvertForm({
                  customerType: 'SMB',
                  createDeal: Boolean(r.assignedToId),
                  dealTitle: `${r.companyName || r.leadName} Opportunity`,
                  dealValue: r.estimatedBudget ? String(r.estimatedBudget) : '',
                });
              }}
              title="Convert to Customer"
            >
              <FiRepeat size={14} />
            </button>
          ) : null}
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
      <div className="sb-toolbar">
        <div className="sb-filters">
          <input
            type="search"
            className="sb-input sb-filter-input"
            placeholder="Search lead, company, email..."
            value={search}
            onChange={(e) => { setPage(0); setSearch(e.target.value); }}
          />
          <select className="sb-select sb-filter-select" value={status} onChange={(e) => { setPage(0); setStatus(e.target.value); }}>
            <option value="">All Statuses</option>
            {['NEW', 'CONTACTED', 'QUALIFIED', 'PROPOSAL', 'CONVERTED', 'LOST'].map((s) => (
              <option key={s} value={s}>{s}</option>
            ))}
          </select>
          <select className="sb-select sb-filter-select" value={priority} onChange={(e) => { setPage(0); setPriority(e.target.value); }}>
            <option value="">All Priorities</option>
            {['LOW', 'MEDIUM', 'HIGH', 'URGENT'].map((p) => (
              <option key={p} value={p}>{p}</option>
            ))}
          </select>
        </div>
        {canManage ? (
          <button type="button" className="sb-btn sb-btn-primary" onClick={openCreate}>
            <FiPlus size={16} /> Add Lead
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
        emptyTitle="No leads found"
        emptyAction={canManage ? <button type="button" className="sb-btn sb-btn-primary" onClick={openCreate}>Add Lead</button> : null}
      />

      <Modal
        open={modalOpen}
        title={editing ? 'Edit Lead & Score' : 'Create Lead'}
        onClose={() => setModalOpen(false)}
        footer={
          <>
            <button type="button" className="sb-btn sb-btn-secondary" onClick={() => setModalOpen(false)}>Cancel</button>
            <button type="submit" form="lead-form" className="sb-btn sb-btn-primary" disabled={saving}>
              {saving ? 'Saving...' : 'Save Lead'}
            </button>
          </>
        }
      >
        <form id="lead-form" onSubmit={handleSave} className="sb-form-grid">
          <div className="sb-form-field">
            <label className="sb-label">Lead Name *</label>
            <input className="sb-input" required value={form.leadName} onChange={(e) => setForm({ ...form, leadName: e.target.value })} />
          </div>
          <div className="sb-form-field">
            <label className="sb-label">Email *</label>
            <input type="email" className="sb-input" required value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />
          </div>
          <div className="sb-form-field">
            <label className="sb-label">Phone</label>
            <input className="sb-input" value={form.phone} onChange={(e) => setForm({ ...form, phone: e.target.value })} />
          </div>
          <div className="sb-form-field">
            <label className="sb-label">Company</label>
            <input className="sb-input" value={form.companyName} onChange={(e) => setForm({ ...form, companyName: e.target.value })} />
          </div>
          <div className="sb-form-field">
            <label className="sb-label">Status</label>
            <select className="sb-select" value={form.status} onChange={(e) => setForm({ ...form, status: e.target.value })}>
              {['NEW', 'CONTACTED', 'QUALIFIED', 'PROPOSAL', 'CONVERTED', 'LOST'].map((s) => <option key={s} value={s}>{s}</option>)}
            </select>
          </div>
          <div className="sb-form-field">
            <label className="sb-label">Priority</label>
            <select className="sb-select" value={form.priority} onChange={(e) => setForm({ ...form, priority: e.target.value })}>
              {['LOW', 'MEDIUM', 'HIGH', 'URGENT'].map((p) => <option key={p} value={p}>{p}</option>)}
            </select>
          </div>
          <div className="sb-form-field">
            <label className="sb-label">Assigned Employee</label>
            <select className="sb-select" value={form.assignedToId} onChange={(e) => setForm({ ...form, assignedToId: e.target.value })}>
              <option value="">Unassigned</option>
              {employees.map((e) => <option key={e.id} value={e.id}>{e.fullName}</option>)}
            </select>
          </div>
          <div className="sb-form-field">
            <label className="sb-label">Follow-up Date</label>
            <input type="date" className="sb-input" value={form.followUpDate} onChange={(e) => setForm({ ...form, followUpDate: e.target.value })} />
          </div>
          <div className="sb-form-field">
            <label className="sb-label">Estimated Budget ($)</label>
            <input type="number" step="0.01" min="0" className="sb-input" value={form.estimatedBudget} onChange={(e) => setForm({ ...form, estimatedBudget: e.target.value })} />
          </div>
          <div className="sb-form-field">
            <label className="sb-label">Computed Lead Score</label>
            <div className="sb-input mono" style={{ background: '#f8fafc' }}>{totalPreviewScore} / 100</div>
          </div>
          <div className="sb-form-field">
            <label className="sb-label">Engagement (0–40)</label>
            <input type="number" min="0" max="40" className="sb-input" value={form.engagementScore} onChange={(e) => setForm({ ...form, engagementScore: e.target.value })} />
          </div>
          <div className="sb-form-field">
            <label className="sb-label">Budget Fit (0–35)</label>
            <input type="number" min="0" max="35" className="sb-input" value={form.budgetScore} onChange={(e) => setForm({ ...form, budgetScore: e.target.value })} />
          </div>
          <div className="sb-form-field">
            <label className="sb-label">Business Interest (0–25)</label>
            <input type="number" min="0" max="25" className="sb-input" value={form.interestScore} onChange={(e) => setForm({ ...form, interestScore: e.target.value })} />
          </div>
          <div className="sb-form-field">
            <label className="sb-label">Source</label>
            <input className="sb-input" value={form.source} onChange={(e) => setForm({ ...form, source: e.target.value })} />
          </div>
        </form>
      </Modal>

      <Modal
        open={Boolean(convertTarget)}
        title={`Convert Lead: ${convertTarget?.leadName || ''}`}
        onClose={() => setConvertTarget(null)}
        small
        footer={
          <>
            <button type="button" className="sb-btn sb-btn-secondary" onClick={() => setConvertTarget(null)}>Cancel</button>
            <button type="submit" form="convert-form" className="sb-btn sb-btn-primary">Convert Lead</button>
          </>
        }
      >
        <form id="convert-form" onSubmit={handleConvert} style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
          <div className="sb-form-field">
            <label className="sb-label">Customer Type</label>
            <select className="sb-select" value={convertForm.customerType} onChange={(e) => setConvertForm({ ...convertForm, customerType: e.target.value })}>
              <option value="INDIVIDUAL">INDIVIDUAL</option>
              <option value="SMB">SMB</option>
              <option value="ENTERPRISE">ENTERPRISE</option>
            </select>
          </div>
          <label style={{ display: 'flex', alignItems: 'center', gap: 8, fontSize: 13.5 }}>
            <input type="checkbox" checked={convertForm.createDeal} onChange={(e) => setConvertForm({ ...convertForm, createDeal: e.target.checked })} />
            Also create a sales deal opportunity
          </label>
          {convertForm.createDeal ? (
            <>
              <div className="sb-form-field">
                <label className="sb-label">Deal Title</label>
                <input className="sb-input" value={convertForm.dealTitle} onChange={(e) => setConvertForm({ ...convertForm, dealTitle: e.target.value })} />
              </div>
              <div className="sb-form-field">
                <label className="sb-label">Deal Value ($)</label>
                <input type="number" step="0.01" min="0" className="sb-input" value={convertForm.dealValue} onChange={(e) => setConvertForm({ ...convertForm, dealValue: e.target.value })} />
              </div>
            </>
          ) : null}
        </form>
      </Modal>

      <ConfirmDialog
        open={Boolean(deleteTarget)}
        title="Delete Lead"
        message={`Delete lead ${deleteTarget?.leadName || ''}?`}
        loading={deleting}
        onConfirm={handleDelete}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  );
}
