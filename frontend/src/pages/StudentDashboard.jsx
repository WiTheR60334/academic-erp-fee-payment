import React, { useEffect, useState, useCallback } from 'react';
import api from '../services/api';
import FeeBillCard from '../components/FeeBillCard';

export default function StudentDashboard() {
  const [bills, setBills] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [successMsg, setSuccessMsg] = useState(null);

  const fetchBills = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await api.get('/api/student/fees');
      setBills(res.data);
    } catch (err) {
      setError(err.friendlyMessage || 'Could not load your fee bills.');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    fetchBills();
  }, [fetchBills]);

  const handlePay = async (feeBillId, amount) => {
    setSuccessMsg(null);
    await api.post('/api/student/fees/pay', { feeBillId, amount });
    setSuccessMsg('Payment recorded successfully.');
    await fetchBills();
  };

  const dueBills = bills.filter((b) => b.status !== 'PAID');
  const paidBills = bills.filter((b) => b.status === 'PAID');

  return (
    <div className="container">
      <h2 style={{ marginBottom: '0.25rem' }}>Your Fee Bills</h2>
      <p className="muted" style={{ marginTop: 0 }}>
        Pay a bill in full or in instalments. All payments towards a bill are tracked below it.
      </p>

      {successMsg && <div className="alert alert-success">{successMsg}</div>}
      {error && <div className="alert alert-error">{error}</div>}

      {loading ? (
        <div className="spinner-wrap">Loading your bills…</div>
      ) : bills.length === 0 ? (
        <div className="empty-state">You have no fee bills on record.</div>
      ) : (
        <>
          {dueBills.length > 0 && (
            <>
              <h3>Due</h3>
              {dueBills.map((bill) => (
                <FeeBillCard key={bill.id} bill={bill} onPay={handlePay} />
              ))}
            </>
          )}

          {paidBills.length > 0 && (
            <>
              <h3 style={{ marginTop: '1.5rem' }}>Paid</h3>
              {paidBills.map((bill) => (
                <FeeBillCard key={bill.id} bill={bill} onPay={handlePay} payingDisabled />
              ))}
            </>
          )}
        </>
      )}
    </div>
  );
}
