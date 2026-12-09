import { useCallback, useEffect, useState } from 'react';
import { FiEdit2, FiList, FiPlus, FiTrash2 } from 'react-icons/fi';
import DataTable from '../../components/DataTable';
import Modal from '../../components/Modal';
import ConfirmDialog from '../../components/ConfirmDialog';
import { departmentApi, employeeApi } from '../../services/smartbizApi';
import { useAuth } from '../../hooks/useAuth';
import { useToast } from '../../hooks/useToast';
import { extractErrorMessage, formatCurrency, formatDate, statusClassName } from '../../utils/formatters';

const EMPTY_FORM = {
  employeeCode: '',
  departmentId: '',
  fullName: '',
  email: '',
  phone: '',
  designation: '',
  joiningDate: new Date().toISOString().slice(0, 10),
  salary: '',
  status: 'ACTIVE',
  createLoginAccount: false,
  userRole: 'EMPLOYEE',
  initialPassword: '',
};

export default function EmployeesPage() {
  const { user } = useAuth();
  const { showToast } = useToast();
  const canManage = user?.role === 'ADMIN' || user?.role === 'MANAGER';
  const canDelete = user?.role === 'ADMIN';

  const [rows, setRows] = useState([]);
  const [departments, setDepartments] = useState([]);
  const [designations, setDesignations] = useState([]);
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(1);
  const [totalElements, setTotalElements] = useState(0);

  const [search, setSearch] = useState('');
  const [departmentId, setDepartmentId] = useState('');
  const [designation, setDesignation] = useState('');
  const [status, setStatus] = useState('');

  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState(EMPTY_FORM);
  const [saving, setSaving] = useState(false);

  const [deleteTarget, setDeleteTarget] = useState(null);
  const [deleting, setDeleting] = useState(false);

  const [tasksModalOpen, setTasksModalOpen] = useState(false);
  const [selectedEmployee, setSelectedEmployee] = useState(null);
  const [employeeTasks, setEmployeeTasks] = useState([]);

  const loadEmployees = useCallback(async () => {
    setLoading(true);
    try {
      const res = await employeeApi.search({
        search: search || undefined,
        departmentId: departmentId || undefined,
        designation: designation || undefined,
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
  }, [search, departmentId, designation, status, page, showToast]);

  useEffect(() => {
    loadEmployees();
  }, [loadEmployees]);

  useEffect(() => {
    departmentApi.getAll().then(setDepartments).catch(() => {});
    employeeApi.getDesignations().then(setDesignations).catch(() => {});
  }, []);

  const openCreate = () => {
    setEditing(null);
    setForm({ ...EMPTY_FORM, departmentId: departments[0]?.id ? String(departments[0].id) : '' });
    setModalOpen(true);
  };

  const openEdit = (emp) => {
    setEditing(emp);
    setForm({
      employeeCode: emp.employeeCode,
      departmentId: String(emp.departmentId),
      fullName: emp.fullName,
      email: emp.email,
      phone: emp.phone,
      designation: emp.designation,
      joiningDate: emp.joiningDate,
      salary: String(emp.salary),
      status: emp.status,
      createLoginAccount: false,
      userRole: emp.userRole || 'EMPLOYEE',
      initialPassword: '',
    });
    setModalOpen(true);
  };

  const handleSave = async (e) => {
    e.preventDefault();
    if (!form.fullName.trim() || !form.email.trim() || !form.departmentId || !form.designation.trim()) {
      showToast('Please complete all required employee fields.', 'error');
      return;
    }
    setSaving(true);
    try {
      const payload = {
        ...form,
        departmentId: Number(form.departmentId),
        salary: Number(form.salary || 0),
      };
      if (editing) {
        await employeeApi.update(editing.id, payload);
        showToast('Employee updated successfully.');
      } else {
        await employeeApi.create(payload);
        showToast('Employee added successfully.');
      }
      setModalOpen(false);
      loadEmployees();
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
      await employeeApi.remove(deleteTarget.id);
      showToast('Employee deleted.');
      setDeleteTarget(null);
      loadEmployees();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setDeleting(false);
    }
  };

  const viewEmployeeTasks = async (emp) => {
    setSelectedEmployee(emp);
    setTasksModalOpen(true);
    try {
      const list = await employeeApi.getTasks(emp.id);
      setEmployeeTasks(list);
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const columns = [
    { key: 'employeeCode', header: 'ID', render: (r) => <span className="mono">{r.employeeCode}</span> },
    {
      key: 'fullName',
      header: 'Employee',
      render: (r) => (
        <div>
          <div style={{ fontWeight: 600 }}>{r.fullName}</div>
          <div style={{ fontSize: 12, color: '#64748b' }}>{r.email}</div>
        </div>
      ),
    },
    { key: 'departmentName', header: 'Department' },
    { key: 'designation', header: 'Designation' },
    { key: 'joiningDate', header: 'Joined', render: (r) => <span className="tabular-nums">{formatDate(r.joiningDate)}</span> },
    { key: 'salary', header: 'Salary', align: 'right', render: (r) => <span className="tabular-nums">{formatCurrency(r.salary)}</span> },
    {
      key: 'performance',
      header: 'Tasks',
      render: (r) => <span className="tabular-nums">{r.completedTasks}/{r.totalTasks} done</span>,
    },
    { key: 'status', header: 'Status', render: (r) => <span className={statusClassName(r.status)}>{r.status}</span> },
    {
      key: 'actions',
      header: 'Actions',
      align: 'right',
      render: (r) => (
        <div style={{ display: 'inline-flex', gap: 6 }}>
          <button type="button" className="sb-btn sb-btn-secondary sb-btn-icon" onClick={() => viewEmployeeTasks(r)} title="View Tasks">
            <FiList size={14} />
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
            placeholder="Search name, email, code..."
            value={search}
            onChange={(e) => { setPage(0); setSearch(e.target.value); }}
          />
          <select
            className="sb-select sb-filter-select"
            value={departmentId}
            onChange={(e) => { setPage(0); setDepartmentId(e.target.value); }}
          >
            <option value="">All Departments</option>
            {departments.map((d) => <option key={d.id} value={d.id}>{d.name}</option>)}
          </select>
          <select
            className="sb-select sb-filter-select"
            value={designation}
            onChange={(e) => { setPage(0); setDesignation(e.target.value); }}
          >
            <option value="">All Designations</option>
            {designations.map((d) => <option key={d} value={d}>{d}</option>)}
          </select>
          <select
            className="sb-select sb-filter-select"
            value={status}
            onChange={(e) => { setPage(0); setStatus(e.target.value); }}
          >
            <option value="">All Statuses</option>
            <option value="ACTIVE">ACTIVE</option>
            <option value="ON_LEAVE">ON_LEAVE</option>
            <option value="TERMINATED">TERMINATED</option>
          </select>
        </div>
        {canManage ? (
          <button type="button" className="sb-btn sb-btn-primary" onClick={openCreate}>
            <FiPlus size={16} /> Add Employee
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
        emptyTitle="No employees found"
        emptyAction={canManage ? <button type="button" className="sb-btn sb-btn-primary" onClick={openCreate}>Add Employee</button> : null}
      />

      <Modal
        open={modalOpen}
        title={editing ? 'Edit Employee' : 'Add Employee'}
        onClose={() => setModalOpen(false)}
        footer={
          <>
            <button type="button" className="sb-btn sb-btn-secondary" onClick={() => setModalOpen(false)}>Cancel</button>
            <button type="submit" form="employee-form" className="sb-btn sb-btn-primary" disabled={saving}>
              {saving ? 'Saving...' : 'Save Employee'}
            </button>
          </>
        }
      >
        <form id="employee-form" onSubmit={handleSave} className="sb-form-grid">
          <div className="sb-form-field">
            <label className="sb-label">Full Name *</label>
            <input className="sb-input" required value={form.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} />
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
            <label className="sb-label">Department *</label>
            <select className="sb-select" required value={form.departmentId} onChange={(e) => setForm({ ...form, departmentId: e.target.value })}>
              <option value="">Select department</option>
              {departments.map((d) => <option key={d.id} value={d.id}>{d.name}</option>)}
            </select>
          </div>
          <div className="sb-form-field">
            <label className="sb-label">Designation *</label>
            <input className="sb-input" required value={form.designation} onChange={(e) => setForm({ ...form, designation: e.target.value })} />
          </div>
          <div className="sb-form-field">
            <label className="sb-label">Joining Date *</label>
            <input type="date" className="sb-input" required value={form.joiningDate} onChange={(e) => setForm({ ...form, joiningDate: e.target.value })} />
          </div>
          <div className="sb-form-field">
            <label className="sb-label">Salary *</label>
            <input type="number" step="0.01" min="0" className="sb-input" required value={form.salary} onChange={(e) => setForm({ ...form, salary: e.target.value })} />
          </div>
          <div className="sb-form-field">
            <label className="sb-label">Status</label>
            <select className="sb-select" value={form.status} onChange={(e) => setForm({ ...form, status: e.target.value })}>
              <option value="ACTIVE">ACTIVE</option>
              <option value="ON_LEAVE">ON_LEAVE</option>
              <option value="TERMINATED">TERMINATED</option>
            </select>
          </div>
          {!editing ? (
            <>
              <div className="sb-form-field full">
                <label style={{ display: 'flex', alignItems: 'center', gap: 8, fontSize: 13.5 }}>
                  <input
                    type="checkbox"
                    checked={form.createLoginAccount}
                    onChange={(e) => setForm({ ...form, createLoginAccount: e.target.checked })}
                  />
                  Provision SmartBiz login account for this employee
                </label>
              </div>
              {form.createLoginAccount ? (
                <>
                  <div className="sb-form-field">
                    <label className="sb-label">Role</label>
                    <select className="sb-select" value={form.userRole} onChange={(e) => setForm({ ...form, userRole: e.target.value })}>
                      <option value="EMPLOYEE">EMPLOYEE</option>
                      {user?.role === 'ADMIN' ? <option value="MANAGER">MANAGER</option> : null}
                      {user?.role === 'ADMIN' ? <option value="ADMIN">ADMIN</option> : null}
                    </select>
                  </div>
                  <div className="sb-form-field">
                    <label className="sb-label">Initial Password (min 8 chars)</label>
                    <input type="password" className="sb-input" value={form.initialPassword} onChange={(e) => setForm({ ...form, initialPassword: e.target.value })} />
                  </div>
                </>
              ) : null}
            </>
          ) : null}
        </form>
      </Modal>

      <Modal
        open={tasksModalOpen}
        title={`Tasks Assigned to ${selectedEmployee?.fullName || ''}`}
        onClose={() => setTasksModalOpen(false)}
      >
        {employeeTasks.length === 0 ? (
          <p style={{ color: '#64748b', margin: 0 }}>No tasks currently assigned.</p>
        ) : (
          <div className="sb-table-wrap">
            <table className="sb-table">
              <thead>
                <tr><th>Code</th><th>Title</th><th>Project</th><th>Due</th><th>Status</th></tr>
              </thead>
              <tbody>
                {employeeTasks.map((t) => (
                  <tr key={t.id}>
                    <td className="mono">{t.taskCode}</td>
                    <td>{t.title}</td>
                    <td>{t.projectName}</td>
                    <td className="tabular-nums">{formatDate(t.dueDate)}</td>
                    <td><span className={statusClassName(t.status)}>{t.status}</span></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </Modal>

      <ConfirmDialog
        open={Boolean(deleteTarget)}
        title="Delete Employee"
        message={`Delete employee ${deleteTarget?.fullName || ''}?`}
        loading={deleting}
        onConfirm={handleDelete}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  );
}
