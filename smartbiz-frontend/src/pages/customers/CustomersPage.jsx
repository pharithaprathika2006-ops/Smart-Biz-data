import { useCallback, useEffect, useState } from 'react';
import { FiEdit2, FiEye, FiPlus, FiTrash2 } from 'react-icons/fi';
import DataTable from '../../components/DataTable';
import Modal from '../../components/Modal';
import ConfirmDialog from '../../components/ConfirmDialog';
import { customerApi, employeeApi } from '../../services/smartbizApi';
import { useAuth } from '../../hooks/useAuth';
import { useToast } from '../../hooks/useToast';
import { extractErrorMessage, formatCurrency, formatDateTime, statusClassName } from '../../utils/formatters';

const EMPTY_FORM = {
  customerName: '',
  email: '',
  phone: '',
  companyName: '',
  address: '',
  customerType: 'SMB',
  status: 'ACTIVE',
  accountManagerId: '',
};

export default function CustomersPage() {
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
  const [customerType, setCustomerType] = useState('');
  const [status, setStatus] = useState('');

  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState(EMPTY_FORM);
  const [saving, setSaving] = useState(false);
  const [deleteTarget, setDeleteTarget] = useState(null);
  const [deleting, setDeleting] = useState(false);

  const [detailCustomer, setDetailCustomer] = useState(null);
  const [interactions, setInteractions] = useState([]);
  const [linkedLeads, setLinkedLeads] = useState([]);
  const [linkedDeals, setLinkedDeals] = useState([]);
  const [newInteraction, setNewInteraction] = useState({ activityType: 'CALL', subject: '', description: '' });

  const loadCustomers = useCallback(async () => {
    setLoading(true);
    try {
      const res = await customerApi.search({
        search: search || undefined,
        customerType: customerType || undefined,
        status: status || undefined,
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
  }, [search, customerType, status, page, showToast]);

  useEffect(() => {
    loadCustomers();
  }, [loadCustomers]);

  useEffect(() => {
    employeeApi.search({ page: 0, size: 100 }).then((r) => setEmployees(r.content || [])).catch(() => {});
  }, []);

  const openCreate = () => {
    setEditing(null);
    setForm(EMPTY_FORM);
    setModalOpen(true);
  };

  const openEdit = (c) => {
    setEditing(c);
    setForm({
      customerName: c.customerName,
      email: c.email,
      phone: c.phone,
      companyName: c.companyName || '',
      address: c.address || '',
      customerType: c.customerType,
      status: c.status,
      accountManagerId: c.accountManagerId ? String(c.accountManagerId) : '',
    });
    setModalOpen(true);
  };

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      const payload = {
        ...form,
        accountManagerId: form.accountManagerId ? Number(form.accountManagerId) : null,
      };
      if (editing) {
        await customerApi.update(editing.id, payload);
        showToast('Customer updated.');
      } else {
        await customerApi.create(payload);
        showToast('Customer created.');
      }
      setModalOpen(false);
      loadCustomers();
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
      await customerApi.remove(deleteTarget.id);
      showToast('Customer deleted.');
      setDeleteTarget(null);
      loadCustomers();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setDeleting(false);
    }
  };

  const openProfile = async (c) => {
    setDetailCustomer(c);
    try {
      const [ints, lds, dls] = await Promise.all([
        customerApi.getInteractions(c.id),
        customerApi.getLinkedLeads(c.id),
        customerApi.getLinkedDeals(c.id),
      ]);
      setInteractions(ints);
      setLinkedLeads(lds);
      setLinkedDeals(dls);
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleAddInteraction = async (e) => {
    e.preventDefault();
    if (!detailCustomer || !newInteraction.subject.trim()) return;
    try {
      const created = await customerApi.addInteraction(detailCustomer.id, newInteraction);
      setInteractions((prev) => [created, ...prev]);
      setNewInteraction({ activityType: 'CALL', subject: '', description: '' });
      showToast('Interaction logged.');
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const columns = [
    { key: 'customerCode', header: 'ID', render: (r) => <span className="mono">{r.customerCode}</span> },
    {
      key: 'customerName',
      header: 'Customer',
      render: (r) => (
        <div>
          <div style={{ fontWeight: 600 }}>{r.customerName}</div>
          <div style={{ fontSize: 12, color: '#64748b' }}>{r.email}</div>
        </div>
      ),
    },
    { key: 'companyName', header: 'Company', render: (r) => r.companyName || '—' },
    { key: 'customerType', header: 'Type' },
    { key: 'accountManagerName', header: 'Account Manager', render: (r) => r.accountManagerName || 'Unassigned' },
    { key: 'status', header: 'Status', render: (r) => <span className={statusClassName(r.status)}>{r.status}</span> },
    {
      key: 'actions',
      header: 'Actions',
      align: 'right',
      render: (r) => (
        <div style={{ display: 'inline-flex', gap: 6 }}>
          <button type="button" className="sb-btn sb-btn-secondary sb-btn-icon" onClick={() => openProfile(r)} title="Customer 360">
            <FiEye size={14} />
          </button>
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
            placeholder="Search customer, company, email..."
            value={search}
            onChange={(e) => { setPage(0); setSearch(e.target.value); }}
          />
          <select className="sb-select sb-filter-select" value={customerType} onChange={(e) => { setPage(0); setCustomerType(e.target.value); }}>
            <option value="">All Types</option>
            <option value="INDIVIDUAL">INDIVIDUAL</option>
            <option value="SMB">SMB</option>
            <option value="ENTERPRISE">ENTERPRISE</option>
          </select>
          <select className="sb-select sb-filter-select" value={status} onChange={(e) => { setPage(0); setStatus(e.target.value); }}>
            <option value="">All Statuses</option>
            <option value="ACTIVE">ACTIVE</option>
            <option value="PROSPECT">PROSPECT</option>
            <option value="INACTIVE">INACTIVE</option>
          </select>
        </div>
        {canManage ? (
          <button type="button" className="sb-btn sb-btn-primary" onClick={openCreate}>
            <FiPlus size={16} /> Add Customer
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
        emptyTitle="No customers found"
        emptyAction={canManage ? <button type="button" className="sb-btn sb-btn-primary" onClick={openCreate}>Add Customer</button> : null}
      />

      <Modal
        open={modalOpen}
        title={editing ? 'Edit Customer' : 'Add Customer'}
        onClose={() => setModalOpen(false)}
        footer={
          <>
            <button type="button" className="sb-btn sb-btn-secondary" onClick={() => setModalOpen(false)}>Cancel</button>
            <button type="submit" form="customer-form" className="sb-btn sb-btn-primary" disabled={saving}>
              {saving ? 'Saving...' : 'Save Customer'}
            </button>
          </>
        }
      >
        <form id="customer-form" onSubmit={handleSave} className="sb-form-grid">
          <div className="sb-form-field">
            <label className="sb-label">Customer Name *</label>
            <input className="sb-input" required value={form.customerName} onChange={(e) => setForm({ ...form, customerName: e.target.value })} />
          </div>
          <div className="sb-form-field">
            <label className="sb-label">Email *</label>
            <input type="email" className="sb-input" required value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />
          </div>
          <div className="sb-form-field">
            <label className="sb-label">Phone *</label>
            <input className="sb-input" required value={form.phone} onChange={(e) => setForm({ ...form, phone: e.target.value })} />
          </div>
          <div className="sb-form-field">
            <label className="sb-label">Company Name</label>
            <input className="sb-input" value={form.companyName} onChange={(e) => setForm({ ...form, companyName: e.target.value })} />
          </div>
          <div className="sb-form-field">
            <label className="sb-label">Customer Type</label>
            <select className="sb-select" value={form.customerType} onChange={(e) => setForm({ ...form, customerType: e.target.value })}>
              <option value="INDIVIDUAL">INDIVIDUAL</option>
              <option value="SMB">SMB</option>
              <option value="ENTERPRISE">ENTERPRISE</option>
            </select>
          </div>
          <div className="sb-form-field">
            <label className="sb-label">Status</label>
            <select className="sb-select" value={form.status} onChange={(e) => setForm({ ...form, status: e.target.value })}>
              <option value="ACTIVE">ACTIVE</option>
              <option value="PROSPECT">PROSPECT</option>
              <option value="INACTIVE">INACTIVE</option>
            </select>
          </div>
          <div className="sb-form-field full">
            <label className="sb-label">Account Manager</label>
            <select className="sb-select" value={form.accountManagerId} onChange={(e) => setForm({ ...form, accountManagerId: e.target.value })}>
              <option value="">Unassigned</option>
              {employees.map((emp) => <option key={emp.id} value={emp.id}>{emp.fullName} ({emp.designation})</option>)}
            </select>
          </div>
          <div className="sb-form-field full">
            <label className="sb-label">Address</label>
            <input className="sb-input" value={form.address} onChange={(e) => setForm({ ...form, address: e.target.value })} />
          </div>
        </form>
      </Modal>

      <Modal
        open={Boolean(detailCustomer)}
        title={detailCustomer ? `${detailCustomer.customerName} (${detailCustomer.customerCode})` : ''}
        onClose={() => setDetailCustomer(null)}
      >
        {detailCustomer ? (
          <div style={{ display: 'flex', flexDirection: 'column', gap: 18 }}>
            <div style={{ fontSize: 13.5, color: '#475569' }}>
              <div><strong>Company:</strong> {detailCustomer.companyName || '—'} · <strong>Type:</strong> {detailCustomer.customerType}</div>
              <div><strong>Contact:</strong> {detailCustomer.email} · {detailCustomer.phone}</div>
            </div>

            <div>
              <h4 style={{ fontSize: 14, marginBottom: 8 }}>Linked Sales Deals ({linkedDeals.length})</h4>
              {linkedDeals.length === 0 ? (
                <div style={{ fontSize: 13, color: '#64748b' }}>No linked deals.</div>
              ) : (
                linkedDeals.map((d) => (
                  <div key={d.id} style={{ fontSize: 13, padding: '6px 0', borderBottom: '1px solid #f1f5f9' }}>
                    <span className="mono">{d.dealCode}</span> · {d.title} · <strong>{formatCurrency(d.dealValue)}</strong> ({d.stage})
                  </div>
                ))
              )}
            </div>

            <div>
              <h4 style={{ fontSize: 14, marginBottom: 8 }}>Converted Leads ({linkedLeads.length})</h4>
              {linkedLeads.length === 0 ? (
                <div style={{ fontSize: 13, color: '#64748b' }}>Not linked to any converted lead.</div>
              ) : (
                linkedLeads.map((l) => (
                  <div key={l.id} style={{ fontSize: 13, padding: '4px 0' }}>
                    {l.leadName} · Score {l.totalScore}/100 · Source: {l.source}
                  </div>
                ))
              )}
            </div>

            <div>
              <h4 style={{ fontSize: 14, marginBottom: 8 }}>Log Interaction</h4>
              <form onSubmit={handleAddInteraction} style={{ display: 'flex', gap: 8, marginBottom: 12, flexWrap: 'wrap' }}>
                <select
                  className="sb-select"
                  style={{ width: 130 }}
                  value={newInteraction.activityType}
                  onChange={(e) => setNewInteraction({ ...newInteraction, activityType: e.target.value })}
                >
                  <option value="CALL">CALL</option>
                  <option value="EMAIL">EMAIL</option>
                  <option value="MEETING">MEETING</option>
                  <option value="NOTE">NOTE</option>
                </select>
                <input
                  className="sb-input"
                  style={{ flex: 1, minWidth: 160 }}
                  placeholder="Interaction summary..."
                  required
                  value={newInteraction.subject}
                  onChange={(e) => setNewInteraction({ ...newInteraction, subject: e.target.value })}
                />
                <button type="submit" className="sb-btn sb-btn-primary">Log</button>
              </form>
              {interactions.map((i) => (
                <div key={i.id} style={{ fontSize: 13, padding: '6px 0', borderBottom: '1px solid #f1f5f9' }}>
                  <strong>{i.activityType}</strong> · {i.subject} <span style={{ color: '#64748b' }}>({formatDateTime(i.activityDate)})</span>
                </div>
              ))}
            </div>
          </div>
        ) : null}
      </Modal>

      <ConfirmDialog
        open={Boolean(deleteTarget)}
        title="Delete Customer"
        message={`Delete customer ${deleteTarget?.customerName || ''}?`}
        loading={deleting}
        onConfirm={handleDelete}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  );
}
