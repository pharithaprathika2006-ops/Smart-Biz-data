import { useCallback, useEffect, useState } from 'react';
import { FiPlus, FiTrash2 } from 'react-icons/fi';
import { departmentApi } from '../../services/smartbizApi';
import { useAuth } from '../../hooks/useAuth';
import { useToast } from '../../hooks/useToast';
import { extractErrorMessage } from '../../utils/formatters';

export default function SettingsPage() {
  const { user } = useAuth();
  const { showToast } = useToast();
  const isAdmin = user?.role === 'ADMIN';

  const [departments, setDepartments] = useState([]);
  const [form, setForm] = useState({ code: '', name: '', description: '' });

  const loadDepartments = useCallback(async () => {
    try {
      const list = await departmentApi.getAll();
      setDepartments(list);
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  }, [showToast]);

  useEffect(() => {
    loadDepartments();
  }, [loadDepartments]);

  const handleCreateDept = async (e) => {
    e.preventDefault();
    try {
      await departmentApi.create(form);
      setForm({ code: '', name: '', description: '' });
      showToast('Department added.');
      loadDepartments();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleDeleteDept = async (id) => {
    try {
      await departmentApi.remove(id);
      showToast('Department deleted.');
      loadDepartments();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 20 }}>
      <div className="sb-card">
        <div className="sb-card-header">
          <h2 className="sb-card-title">Departments Configuration</h2>
        </div>

        {isAdmin ? (
          <form onSubmit={handleCreateDept} style={{ display: 'flex', gap: 10, marginBottom: 16, flexWrap: 'wrap' }}>
            <input
              className="sb-input"
              style={{ width: 120 }}
              placeholder="Code (ENG)"
              required
              value={form.code}
              onChange={(e) => setForm({ ...form, code: e.target.value })}
            />
            <input
              className="sb-input"
              style={{ width: 200 }}
              placeholder="Department Name"
              required
              value={form.name}
              onChange={(e) => setForm({ ...form, name: e.target.value })}
            />
            <input
              className="sb-input"
              style={{ flex: 1, minWidth: 180 }}
              placeholder="Description"
              value={form.description}
              onChange={(e) => setForm({ ...form, description: e.target.value })}
            />
            <button type="submit" className="sb-btn sb-btn-primary">
              <FiPlus size={15} /> Add Department
            </button>
          </form>
        ) : null}

        <div className="sb-table-wrap">
          <table className="sb-table">
            <thead>
              <tr><th>Code</th><th>Name</th><th>Description</th>{isAdmin ? <th className="sb-text-right">Action</th> : null}</tr>
            </thead>
            <tbody>
              {departments.map((d) => (
                <tr key={d.id}>
                  <td className="mono">{d.code}</td>
                  <td><strong>{d.name}</strong></td>
                  <td>{d.description || '—'}</td>
                  {isAdmin ? (
                    <td className="sb-text-right">
                      <button type="button" className="sb-btn sb-btn-danger sb-btn-icon" onClick={() => handleDeleteDept(d.id)}>
                        <FiTrash2 size={14} />
                      </button>
                    </td>
                  ) : null}
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      <div className="sb-card">
        <div className="sb-card-header">
          <h2 className="sb-card-title">Lead Scoring Weights Policy</h2>
        </div>
        <p style={{ margin: 0, fontSize: 14, color: '#475569' }}>
          Lead scores are computed server-side out of 100 points using configurable backend properties
          (<code>smartbiz.lead-scoring</code>): Engagement (0–40 pts) + Budget Fit (0–35 pts) + Business Interest (0–25 pts).
        </p>
      </div>
    </div>
  );
}
