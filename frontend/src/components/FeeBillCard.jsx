import React, { useState } from 'react';

const STATUS_LABEL = {
  PENDING: 'Pending',
  PARTIALLY_PAID: 'Partially Paid',
  PAID: 'Paid',
  OVERDUE: 'Overdue',
};

function formatCurrency(value) {
  return new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 2 }).format(value);
}

export default function FeeBillCard({ bill, onPay, payingDisabled }) {
  const [amount, setAmount] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [localError, setLocalError] = useState(null);

  const isSettled = bill.status === 'PAID';
  const balanceDue = Number(bill.balanceDue);

  const handlePay = async (e) => {
    e.preventDefault();
    setLocalError(null);

    const numericAmount = Number(amount);
    if (!amount || Number.isNaN(numericAmount) || numericAmount <= 0) {
      setLocalError('Enter a valid amount greater than zero.');
      return;
    }
    if (numericAmount > balanceDue) {
      setLocalError(`Amount cannot exceed the balance due (${formatCurrency(balanceDue)}).`);
      return;
    }

    setSubmitting(true);
    try {
      await onPay(bill.id, numericAmount);
      setAmount('');
    } catch (err) {
      setLocalError(err.friendlyMessage || 'Payment failed. Please try again.');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="card">
      <div className="card-header">
        <div>
          <h3>{bill.billTitle}</h3>
          <div className="muted">Due {bill.dueDate}</div>
        </div>
        <span className={`status-pill status-${bill.status}`}>{STATUS_LABEL[bill.status] || bill.status}</span>
      </div>

      <div className="amount-grid">
        <div className="amount-box">
          <div className="label">Total</div>
          <div className="value">{formatCurrency(bill.totalAmount)}</div>
        </div>
        <div className="amount-box">
          <div className="label">Paid</div>
          <div className="value">{formatCurrency(bill.amountPaid)}</div>
        </div>
        <div className="amount-box">
          <div className="label">Balance Due</div>
          <div className="value">{formatCurrency(bill.balanceDue)}</div>
        </div>
      </div>

      {!isSettled && !payingDisabled && (
        <form className="pay-form" onSubmit={handlePay}>
          <input
            type="number"
            step="0.01"
            min="0.01"
            max={balanceDue}
            placeholder={`Up to ${formatCurrency(balanceDue)}`}
            value={amount}
            onChange={(e) => setAmount(e.target.value)}
            disabled={submitting}
          />
          <button className="btn btn-primary" type="submit" disabled={submitting}>
            {submitting ? 'Processing…' : 'Pay Instalment'}
          </button>
          <button
            type="button"
            className="btn btn-secondary"
            disabled={submitting}
            onClick={() => setAmount(String(balanceDue))}
          >
            Pay Full Balance
          </button>
        </form>
      )}

      {localError && <div className="alert alert-error" style={{ marginTop: '0.75rem' }}>{localError}</div>}

      {bill.payments && bill.payments.length > 0 && (
        <div style={{ marginTop: '0.9rem' }}>
          <div className="muted" style={{ marginBottom: '0.3rem' }}>Payment history</div>
          {bill.payments.map((p) => (
            <div className="payment-row" key={p.id}>
              <span>{new Date(p.paidAt).toLocaleString()} &middot; {p.transactionReference}</span>
              <strong>{formatCurrency(p.amount)}</strong>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
