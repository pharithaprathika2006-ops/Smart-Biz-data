import { useCallback, useEffect, useState } from 'react';
import { FiBell, FiEdit2, FiPlus, FiTrash2 } from 'react-icons/fi';
import DataTable from '../../components/DataTable';
import Modal from '../../components/Modal';
import ConfirmDialog from '../../components/ConfirmDialog';
import { employeeApi, projectApi, taskApi } from '../../services/smartbizApi';
import { useAuth } from '../../hooks/useAuth';
import { useToast } from '../../hooks/useToast';
import { extractErrorMessage, formatDate, statusClassName } from '../../utils/formatters';

const EMPTY_FORM = {
  title: '',
  description: '',
  projectId: '',
  assignedToId: '',
  status: 'TODO',
  priority: 'MEDIUM',
  dueDate: new Date().toISOString().slice(0, 10),
};

export default function TasksPage() {
  const { user } = useAuth();
  const { showToast } = useToast();
  const canManage = user?.role === 'ADMIN' || user?.role === 'MANAGER';

  const [rows, setRows] = useState([]);
  const [projects, setProjects] = useState([]);
  const [employees, setEmployees] = useState([]);
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(1);
  const [totalElements, setTotalElements] = useState(0);

  const [search, setSearch] = useState('');
  const [status, setStatus] = useState('');
  const [priority, setPriority] = useState('');
  const [overdueOnly, setOverdueOnly] = useState(false);

  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState(EMPTY_FORM);
  const [saving, setSaving] = useState(false);
  const [deleteTarget, setDeleteTarget] = useState(null);
  const [deleting, setDeleting] = useState(false);

  const loadTasks = useCallback(async () => {
    setLoading(true);
    try {
      const res = await taskApi.search({
        search: search || undefined,
        status: status || undefined,
        priority: priority || undefined,
        overdueOnly,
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
  }, [search, status, priority, overdueOnly, page, showToast]);

  useEffect(() => {
    loadTasks();
  }, [loadTasks]);

  useEffect(() => {
    projectApi.search({ page: 0, size: 100 }).then((r) => setProjects(r.content || [])).catch(() => {});
    employeeApi.search({ page: 0, size: 100 }).then((r) => setEmployees(r.content || [])).catch(() => {});
  }, []);

  const openCreate = () => {
    setEditing(null);
    setForm({
      ...EMPTY_FORM,
      projectId: projects[0]?.id ? String(projects[0].id) : '',
      assignedToId: employees[0]?.id ? String(employees[0].id) : '',
    });
    setModalOpen(true);
  };

  const openEdit = (t) => {
    setEditing(t);
    setForm({
      title: t.title,
      description: t.description || '',
      projectId: String(t.projectId),
      assignedToId: String(t.assignedToId),
      status: t.status,
      priority: t.priority,
      dueDate: t.dueDate,
    });
    setModalOpen(true);
  };

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      const payload = {
        ...form,
        projectId: Number(form.projectId),
        assignedToId: Number(form.assignedToId),
      };
      if (editing) {
        await taskApi.update(editing.id, payload);
        showToast('Task updated.');
      } else {
        await taskApi.create(payload);
        showToast('Task created and assigned.');
      }
      setModalOpen(false);
      loadTasks();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setSaving(false);
    }
  };

  const handleQuickStatus = async (task, nextStatus) => {
    try {
      await taskApi.update(task.id, {
        title: task.title,
        description: task.description,
        projectId: task.projectId,
        assignedToId: task.assignedToId,
        status: nextStatus,
        priority: task.priority,
        dueDate: task.dueDate,
      });
      showToast(`Task moved to ${nextStatus}.`);
      loadTasks();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleCheckDeadlines = async () => {
    try {
      const res = await taskApi.checkDeadlines();
      showToast(res.message);
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleDelete = async () => {
    if (!deleteTarget) return;
    setDeleting(true);
    try {
      await taskApi.remove(deleteTarget.id);
      showToast('Task deleted.');
      setDeleteTarget(null);
      loadTasks();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setDeleting(false);
    }
  };

  const columns = [
    { key: 'taskCode', header: 'Code', render: (r) => <span className="mono">{r.taskCode}</span> },
    {
      key: 'title',
      header: 'Task',
      render: (r) => (
        <div>
          <div style={{ fontWeight: 600 }}>{r.title}</div>
          <div style={{ fontSize: 12, color: '#64748b' }}>{r.projectName}</div>
        </div>
      ),
    },
    { key: 'assignedToName', header: 'Assignee' },
    { key: 'priority', header: 'Priority', render: (r) => <span className={statusClassName(r.priority)}>{r.priority}</span> },
    {
      key: 'dueDate',
      header: 'Deadline',
      render: (r) => (
        <span className={r.overdue ? 'sb-status sb-status-danger tabular-nums' : 'tabular-nums'}>
          {formatDate(r.dueDate)} {r.overdue ? '(Overdue)' : ''}
        </span>
      ),
    },
    {
      key: 'status',
      header: 'Status',
      render: (r) => (
        <select
          className="sb-select"
          style={{ width: 138, padding: '5px 8px', fontSize: 12.5 }}
          value={r.status}
          onChange={(e) => handleQuickStatus(r, e.target.value)}
        >
          {['TODO', 'IN_PROGRESS', 'REVIEW', 'COMPLETED'].map((s) => <option key={s} value={s}>{s}</option>)}
        </select>
      ),
    },
    {
      key: 'actions',
      header: 'Actions',
      align: 'right',
      render: (r) => (
        <div style={{ display: 'inline-flex', gap: 6 }}>
          {canManage ? (
            <>
              <button type="button" className="sb-btn sb-btn-secondary sb-btn-icon" onClick={() => openEdit(r)} title="Edit">
                <FiEdit2 size={14} />
              </button>
              <button type="button" className="sb-btn sb-btn-danger sb-btn-icon" onClick={() => setDeleteTarget(r)} title="Delete">
                <FiTrash2 size={14} />
              </button>
            </>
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
            placeholder="Search task title or code..."
            value={search}
            onChange={(e) => { setPage(0); setSearch(e.target.value); }}
          />
          <select className="sb-select sb-filter-select" value={status} onChange={(e) => { setPage(0); setStatus(e.target.value); }}>
            <option value="">All Statuses</option>
            {['TODO', 'IN_PROGRESS', 'REVIEW', 'COMPLETED'].map((s) => <option key={s} value={s}>{s}</option>)}
          </select>
          <select className="sb-select sb-filter-select" value={priority} onChange={(e) => { setPage(0); setPriority(e.target.value); }}>
            <option value="">All Priorities</option>
            {['LOW', 'MEDIUM', 'HIGH', 'URGENT'].map((p) => <option key={p} value={p}>{p}</option>)}
          </select>
          <label style={{ display: 'inline-flex', alignItems: 'center', gap: 6, fontSize: 13.5 }}>
            <input type="checkbox" checked={overdueOnly} onChange={(e) => { setPage(0); setOverdueOnly(e.target.checked); }} />
            Overdue only
          </label>
        </div>

        <div style={{ display: 'flex', gap: 8 }}>
          {canManage ? (
            <>
              <button type="button" className="sb-btn sb-btn-secondary" onClick={handleCheckDeadlines}>
                <FiBell size={15} /> Trigger Deadline Alerts
              </button>
              <button type="button" className="sb-btn sb-btn-primary" onClick={openCreate}>
                <FiPlus size={16} /> New Task
              </button>
            </>
          ) : null}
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

      <Modal
        open={modalOpen}
        title={editing ? 'Edit Task' : 'Create Task'}
        onClose={() => setModalOpen(false)}
        footer={
          <>
            <button type="button" className="sb-btn sb-btn-secondary" onClick={() => setModalOpen(false)}>Cancel</button>
            <button type="submit" form="task-form" className="sb-btn sb-btn-primary" disabled={saving}>
              {saving ? 'Saving...' : 'Save Task'}
            </button>
          </>
        }
      >
        <form id="task-form" onSubmit={handleSave} className="sb-form-grid">
          <div className="sb-form-field full">
            <label className="sb-label">Task Title *</label>
            <input className="sb-input" required value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} />
          </div>
          <div className="sb-form-field">
            <label className="sb-label">Project *</label>
            <select className="sb-select" required value={form.projectId} onChange={(e) => setForm({ ...form, projectId: e.target.value })}>
              <option value="">Select project</option>
              {projects.map((p) => <option key={p.id} value={p.id}>{p.name}</option>)}
            </select>
          </div>
          <div className="sb-form-field">
            <label className="sb-label">Assign To *</label>
            <select className="sb-select" required value={form.assignedToId} onChange={(e) => setForm({ ...form, assignedToId: e.target.value })}>
              <option value="">Select employee</option>
              {employees.map((e) => <option key={e.id} value={e.id}>{e.fullName}</option>)}
            </select>
          </div>
          <div className="sb-form-field">
            <label className="sb-label">Priority</label>
            <select className="sb-select" value={form.priority} onChange={(e) => setForm({ ...form, priority: e.target.value })}>
              {['LOW', 'MEDIUM', 'HIGH', 'URGENT'].map((p) => <option key={p} value={p}>{p}</option>)}
            </select>
          </div>
          <div className="sb-form-field">
            <label className="sb-label">Status</label>
            <select className="sb-select" value={form.status} onChange={(e) => setForm({ ...form, status: e.target.value })}>
              {['TODO', 'IN_PROGRESS', 'REVIEW', 'COMPLETED'].map((s) => <option key={s} value={s}>{s}</option>)}
            </select>
          </div>
          <div className="sb-form-field full">
            <label className="sb-label">Due Date *</label>
            <input type="date" className="sb-input" required value={form.dueDate} onChange={(e) => setForm({ ...form, dueDate: e.target.value })} />
          </div>
          <div className="sb-form-field full">
            <label className="sb-label">Description</label>
            <textarea className="sb-textarea" rows={3} value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} />
          </div>
        </form>
      </Modal>

      <ConfirmDialog
        open={Boolean(deleteTarget)}
        title="Delete Task"
        message={`Delete task ${deleteTarget?.title || ''}?`}
        loading={deleting}
        onConfirm={handleDelete}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  );
}
