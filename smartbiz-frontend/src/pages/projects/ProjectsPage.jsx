import { useCallback, useEffect, useState } from 'react';
import { FiEdit2, FiPlus, FiTrash2, FiUsers } from 'react-icons/fi';
import DataTable from '../../components/DataTable';
import Modal from '../../components/Modal';
import ConfirmDialog from '../../components/ConfirmDialog';
import { customerApi, employeeApi, projectApi } from '../../services/smartbizApi';
import { useAuth } from '../../hooks/useAuth';
import { useToast } from '../../hooks/useToast';
import { extractErrorMessage, formatCurrency, formatDate, statusClassName } from '../../utils/formatters';

const EMPTY_FORM = {
  name: '',
  description: '',
  customerId: '',
  managerId: '',
  startDate: new Date().toISOString().slice(0, 10),
  endDate: '',
  budget: '',
  completionPercentage: 0,
  status: 'PLANNED',
};

export default function ProjectsPage() {
  const { user } = useAuth();
  const { showToast } = useToast();
  const canManage = user?.role === 'ADMIN' || user?.role === 'MANAGER';
  const canDelete = user?.role === 'ADMIN';

  const [rows, setRows] = useState([]);
  const [employees, setEmployees] = useState([]);
  const [customers, setCustomers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(1);
  const [totalElements, setTotalElements] = useState(0);
  const [search, setSearch] = useState('');
  const [status, setStatus] = useState('');

  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState(EMPTY_FORM);
  const [saving, setSaving] = useState(false);
  const [deleteTarget, setDeleteTarget] = useState(null);
  const [deleting, setDeleting] = useState(false);

  const [teamProject, setTeamProject] = useState(null);
  const [memberEmployeeId, setMemberEmployeeId] = useState('');
  const [memberRole, setMemberRole] = useState('ENGINEER');

  const loadProjects = useCallback(async () => {
    setLoading(true);
    try {
      const res = await projectApi.search({ search: search || undefined, status: status || undefined, page, size: 10 });
      setRows(res.content || []);
      setTotalPages(res.totalPages || 1);
      setTotalElements(res.totalElements || 0);
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setLoading(false);
    }
  }, [search, status, page, showToast]);

  useEffect(() => {
    loadProjects();
  }, [loadProjects]);

  useEffect(() => {
    employeeApi.search({ page: 0, size: 100 }).then((r) => setEmployees(r.content || [])).catch(() => {});
    customerApi.search({ page: 0, size: 100 }).then((r) => setCustomers(r.content || [])).catch(() => {});
  }, []);

  const openCreate = () => {
    setEditing(null);
    setForm({ ...EMPTY_FORM, managerId: employees[0]?.id ? String(employees[0].id) : '' });
    setModalOpen(true);
  };

  const openEdit = (p) => {
    setEditing(p);
    setForm({
      name: p.name,
      description: p.description || '',
      customerId: p.customerId ? String(p.customerId) : '',
      managerId: String(p.managerId),
      startDate: p.startDate,
      endDate: p.endDate || '',
      budget: p.budget != null ? String(p.budget) : '',
      completionPercentage: p.completionPercentage ?? 0,
      status: p.status,
    });
    setModalOpen(true);
  };

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      const payload = {
        ...form,
        customerId: form.customerId ? Number(form.customerId) : null,
        managerId: Number(form.managerId),
        endDate: form.endDate || null,
        budget: form.budget ? Number(form.budget) : null,
        completionPercentage: Number(form.completionPercentage || 0),
      };
      if (editing) {
        await projectApi.update(editing.id, payload);
        showToast('Project updated.');
      } else {
        await projectApi.create(payload);
        showToast('Project created.');
      }
      setModalOpen(false);
      loadProjects();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setSaving(false);
    }
  };

  const handleAssignMember = async (e) => {
    e.preventDefault();
    if (!teamProject || !memberEmployeeId) return;
    try {
      const updated = await projectApi.assignMember(teamProject.id, {
        employeeId: Number(memberEmployeeId),
        projectRole: memberRole,
      });
      setTeamProject(updated);
      setMemberEmployeeId('');
      showToast('Team member assigned.');
      loadProjects();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleRemoveMember = async (employeeId) => {
    if (!teamProject) return;
    try {
      const updated = await projectApi.removeMember(teamProject.id, employeeId);
      setTeamProject(updated);
      showToast('Member removed.');
      loadProjects();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleDelete = async () => {
    if (!deleteTarget) return;
    setDeleting(true);
    try {
      await projectApi.remove(deleteTarget.id);
      showToast('Project deleted.');
      setDeleteTarget(null);
      loadProjects();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setDeleting(false);
    }
  };

  const columns = [
    { key: 'projectCode', header: 'Code', render: (r) => <span className="mono">{r.projectCode}</span> },
    {
      key: 'name',
      header: 'Project',
      render: (r) => (
        <div>
          <div style={{ fontWeight: 600 }}>{r.name}</div>
          <div style={{ fontSize: 12, color: '#64748b' }}>Manager: {r.managerName}</div>
        </div>
      ),
    },
    { key: 'dates', header: 'Timeline', render: (r) => <span className="tabular-nums">{formatDate(r.startDate)} – {formatDate(r.endDate)}</span> },
    { key: 'budget', header: 'Budget', align: 'right', render: (r) => <span className="tabular-nums">{r.budget ? formatCurrency(r.budget) : '—'}</span> },
    { key: 'completionPercentage', header: 'Progress', render: (r) => <span className="mono">{r.completionPercentage}% ({r.completedTasks}/{r.totalTasks})</span> },
    { key: 'status', header: 'Status', render: (r) => <span className={statusClassName(r.status)}>{r.status}</span> },
    {
      key: 'actions',
      header: 'Actions',
      align: 'right',
      render: (r) => (
        <div style={{ display: 'inline-flex', gap: 6 }}>
          <button type="button" className="sb-btn sb-btn-secondary sb-btn-icon" onClick={() => setTeamProject(r)} title="Team Members">
            <FiUsers size={14} />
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
            placeholder="Search project name or code..."
            value={search}
            onChange={(e) => { setPage(0); setSearch(e.target.value); }}
          />
          <select className="sb-select sb-filter-select" value={status} onChange={(e) => { setPage(0); setStatus(e.target.value); }}>
            <option value="">All Statuses</option>
            {['PLANNED', 'IN_PROGRESS', 'ON_HOLD', 'COMPLETED', 'CANCELLED'].map((s) => <option key={s} value={s}>{s}</option>)}
          </select>
        </div>
        {canManage ? (
          <button type="button" className="sb-btn sb-btn-primary" onClick={openCreate}>
            <FiPlus size={16} /> New Project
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
        title={editing ? 'Edit Project' : 'Create Project'}
        onClose={() => setModalOpen(false)}
        footer={
          <>
            <button type="button" className="sb-btn sb-btn-secondary" onClick={() => setModalOpen(false)}>Cancel</button>
            <button type="submit" form="project-form" className="sb-btn sb-btn-primary" disabled={saving}>
              {saving ? 'Saving...' : 'Save Project'}
            </button>
          </>
        }
      >
        <form id="project-form" onSubmit={handleSave} className="sb-form-grid">
          <div className="sb-form-field full">
            <label className="sb-label">Project Name *</label>
            <input className="sb-input" required value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} />
          </div>
          <div className="sb-form-field">
            <label className="sb-label">Project Manager *</label>
            <select className="sb-select" required value={form.managerId} onChange={(e) => setForm({ ...form, managerId: e.target.value })}>
              <option value="">Select manager</option>
              {employees.map((e) => <option key={e.id} value={e.id}>{e.fullName}</option>)}
            </select>
          </div>
          <div className="sb-form-field">
            <label className="sb-label">Client (Optional)</label>
            <select className="sb-select" value={form.customerId} onChange={(e) => setForm({ ...form, customerId: e.target.value })}>
              <option value="">Internal Project</option>
              {customers.map((c) => <option key={c.id} value={c.id}>{c.customerName}</option>)}
            </select>
          </div>
          <div className="sb-form-field">
            <label className="sb-label">Start Date *</label>
            <input type="date" className="sb-input" required value={form.startDate} onChange={(e) => setForm({ ...form, startDate: e.target.value })} />
          </div>
          <div className="sb-form-field">
            <label className="sb-label">End Date</label>
            <input type="date" className="sb-input" value={form.endDate} onChange={(e) => setForm({ ...form, endDate: e.target.value })} />
          </div>
          <div className="sb-form-field">
            <label className="sb-label">Status</label>
            <select className="sb-select" value={form.status} onChange={(e) => setForm({ ...form, status: e.target.value })}>
              {['PLANNED', 'IN_PROGRESS', 'ON_HOLD', 'COMPLETED', 'CANCELLED'].map((s) => <option key={s} value={s}>{s}</option>)}
            </select>
          </div>
          <div className="sb-form-field">
            <label className="sb-label">Completion (%)</label>
            <input type="number" min="0" max="100" className="sb-input" value={form.completionPercentage} onChange={(e) => setForm({ ...form, completionPercentage: e.target.value })} />
          </div>
          <div className="sb-form-field full">
            <label className="sb-label">Budget ($)</label>
            <input type="number" step="0.01" min="0" className="sb-input" value={form.budget} onChange={(e) => setForm({ ...form, budget: e.target.value })} />
          </div>
          <div className="sb-form-field full">
            <label className="sb-label">Description</label>
            <textarea className="sb-textarea" rows={3} value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} />
          </div>
        </form>
      </Modal>

      <Modal
        open={Boolean(teamProject)}
        title={`Project Team: ${teamProject?.name || ''}`}
        onClose={() => setTeamProject(null)}
      >
        {teamProject ? (
          <div>
            {canManage ? (
              <form onSubmit={handleAssignMember} style={{ display: 'flex', gap: 8, marginBottom: 16, flexWrap: 'wrap' }}>
                <select className="sb-select" style={{ flex: 1 }} value={memberEmployeeId} onChange={(e) => setMemberEmployeeId(e.target.value)} required>
                  <option value="">Select employee to assign...</option>
                  {employees.map((e) => <option key={e.id} value={e.id}>{e.fullName} ({e.designation})</option>)}
                </select>
                <input className="sb-input" style={{ width: 140 }} value={memberRole} onChange={(e) => setMemberRole(e.target.value)} placeholder="Role" />
                <button type="submit" className="sb-btn sb-btn-primary">Assign</button>
              </form>
            ) : null}

            {teamProject.members?.length ? (
              <div className="sb-table-wrap">
                <table className="sb-table">
                  <thead><tr><th>Employee</th><th>Role</th><th className="sb-text-right">Action</th></tr></thead>
                  <tbody>
                    {teamProject.members.map((m) => (
                      <tr key={m.id}>
                        <td>{m.fullName} ({m.employeeCode})</td>
                        <td>{m.projectRole}</td>
                        <td className="sb-text-right">
                          {canManage ? (
                            <button type="button" className="sb-btn sb-btn-danger sb-btn-icon" onClick={() => handleRemoveMember(m.employeeId)}>
                              <FiTrash2 size={14} />
                            </button>
                          ) : null}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            ) : (
              <p style={{ color: '#64748b', margin: 0 }}>No team members assigned yet.</p>
            )}
          </div>
        ) : null}
      </Modal>

      <ConfirmDialog
        open={Boolean(deleteTarget)}
        title="Delete Project"
        message={`Delete project ${deleteTarget?.name || ''}?`}
        loading={deleting}
        onConfirm={handleDelete}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  );
}
