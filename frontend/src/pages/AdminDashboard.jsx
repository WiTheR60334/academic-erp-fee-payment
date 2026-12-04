import React, { useEffect, useState, useCallback } from 'react';
import api from '../services/api';

const emptyForm = { rollNumber: '', billTitle: '', totalAmount: '', dueDate: '' };

export default function AdminDashboard() {
  const [bills, setBills] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [successMsg, setSuccessMsg] = useState(null);
  const [form, setForm] = useState(emptyForm);
  const [editingId, setEditingId] = useState(null);
  const [submitting, setSubmitting] = useState(false);

  const fetchBills = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await api.get('/api/admin/fees');
      setBills(res.data);
    } catch (err) {
      setError(err.friendlyMessage || 'Could not load fee bills.');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    fetchBills();
  }, [fetchBills]);

  const resetForm = () => {
    setForm(emptyForm);
    setEditingId(null);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(null);
    setSuccessMsg(null);
    setSubmitting(true);

    const payload = {
      rollNumber: form.rollNumber.trim(),
      billTitle: form.billTitle.trim(),
      totalAmount: Number(form.totalAmount),
      dueDate: form.dueDate,
    };

    try {
      if (editingId) {
        await api.put(`/api/admin/fees/${editingId}`, payload);
        setSuccessMsg('Fee bill updated.');
      } else {
        await api.post('/api/admin/fees', payload);
        setSuccessMsg('Fee bill created.');
      }
      resetForm();
      await fetchBills();
    } catch (err) {
      setError(err.friendlyMessage || 'Could not save the fee bill.');
    } finally {
      setSubmitting(false);
    }
  };

  const handleEdit = (bill) => {
    setEditingId(bill.id);
    setForm({
      rollNumber: bill.rollNumber,
      billTitle: bill.billTitle,
      totalAmount: String(bill.totalAmount),
      dueDate: bill.dueDate,
    });
    setSuccessMsg(null);
    setError(null);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Delete this fee bill? This cannot be undone.')) return;
    setError(null);
    setSuccessMsg(null);
    try {
      await api.delete(`/api/admin/fees/${id}`);
      setSuccessMsg('Fee bill deleted.');
      await fetchBills();
    } catch (err) {
      setError(err.friendlyMessage || 'Could not delete this fee bill.');
    }
  };

  return (
    <div className="container">
      <h2 style={{ marginBottom: '0.25rem' }}>Fee Bill Management</h2>
      <p className="muted" style={{ marginTop: 0 }}>
        Create, update and delete student fee bills (Accounts department).
      </p>

      {successMsg && <div className="alert alert-success">{successMsg}</div>}
      {error && <div className="alert alert-error">{error}</div>}

      <div className="card">
        <h3>{editingId ? `Edit Bill #${editingId}` : 'Create New Fee Bill'}</h3>
        <form onSubmit={handleSubmit}>
          <div className="form-grid">
            <label>
              Student Roll Number
              <input
                required
                disabled={!!editingId}
                value={form.rollNumber}
                onChange={(e) => setForm({ ...form, rollNumber: e.target.value })}
                placeholder="e.g. MT2024001"
              />
            </label>
            <label>
              Bill Title
              <input
                required
                value={form.billTitle}
                onChange={(e) => setForm({ ...form, billTitle: e.target.value })}
                placeholder="e.g. Tuition Fee - Semester 1"
              />
            </label>
            <label>
              Total Amount (INR)
              <input
                required
                type="number"
                min="0.01"
                step="0.01"
                value={form.totalAmount}
                onChange={(e) => setForm({ ...form, totalAmount: e.target.value })}
              />
            </label>
            <label>
              Due Date
              <input
                required
                type="date"
                value={form.dueDate}
                onChange={(e) => setForm({ ...form, dueDate: e.target.value })}
              />
            </label>
          </div>
          <div style={{ marginTop: '0.9rem', display: 'flex', gap: '0.6rem' }}>
            <button className="btn btn-primary" type="submit" disabled={submitting}>
              {submitting ? 'Saving…' : editingId ? 'Update Bill' : 'Create Bill'}
            </button>
            {editingId && (
              <button type="button" className="btn btn-secondary" onClick={resetForm} disabled={submitting}>
                Cancel
              </button>
            )}
          </div>
        </form>
      </div>

      <div className="card">
        <h3>All Fee Bills</h3>
        {loading ? (
          <div className="spinner-wrap">Loading…</div>
        ) : bills.length === 0 ? (
          <div className="empty-state">No fee bills have been created yet.</div>
        ) : (
          <div style={{ overflowX: 'auto' }}>
            <table className="admin-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Student</th>
                  <th>Roll No.</th>
                  <th>Title</th>
                  <th>Total</th>
                  <th>Paid</th>
                  <th>Due</th>
                  <th>Status</th>
                  <th>Due Date</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {bills.map((bill) => (
                  <tr key={bill.id}>
                    <td>{bill.id}</td>
                    <td>{bill.studentName}</td>
                    <td>{bill.rollNumber}</td>
                    <td>{bill.billTitle}</td>
                    <td>{bill.totalAmount}</td>
                    <td>{bill.amountPaid}</td>
                    <td>{bill.balanceDue}</td>
                    <td><span className={`status-pill status-${bill.status}`}>{bill.status}</span></td>
                    <td>{bill.dueDate}</td>
                    <td style={{ display: 'flex', gap: '0.4rem' }}>
                      <button className="btn btn-secondary" onClick={() => handleEdit(bill)}>Edit</button>
                      <button className="btn btn-danger" onClick={() => handleDelete(bill.id)}>Delete</button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
