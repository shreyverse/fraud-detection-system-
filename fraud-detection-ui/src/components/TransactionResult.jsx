import React from 'react';
import './TransactionResult.css';

const TransactionResult = ({ result, onClose }) => {
  if (!result) return null;

  const getStatusColor = (status) => {
    switch(status) {
      case 'BLOCKED': return '#e74c3c';
      case 'FLAGGED': return '#e67e22';
      case 'MONITORING': return '#3498db';
      case 'APPROVED': return '#27ae60';
      default: return '#95a5a6';
    }
  };

  return (
    <div className="result-overlay" onClick={onClose}>
      <div className="result-modal" onClick={(e) => e.stopPropagation()}>
        <button className="close-btn" onClick={onClose}>×</button>
        
        <div className="result-header" style={{ backgroundColor: getStatusColor(result.status) }}>
          <h2>{result.message}</h2>
        </div>

        <div className="result-body">
          <div className="result-grid">
            <div className="result-item">
              <label>Transaction ID:</label>
              <value>{result.transactionId}</value>
            </div>
            <div className="result-item">
              <label>Status:</label>
              <value>{result.status}</value>
            </div>
            <div className="result-item">
              <label>Risk Score:</label>
              <value>{result.riskScore.toFixed(1)}/100</value>
            </div>
          </div>

          {result.alert && (
            <div className="alert-details">
              <h3>Alert Details</h3>
              <div className="alert-info">
                <p><strong>Alert ID:</strong> {result.alert.alertId}</p>
                <p><strong>Severity:</strong> {result.alert.severity}</p>
                <p><strong>Amount:</strong> {result.alert.amount}</p>
                <p><strong>Location:</strong> {result.alert.location}</p>
                <p><strong>Blocked:</strong> {result.alert.blocked ? 'YES ❌' : 'NO ✅'}</p>
              </div>

              {result.alert.reasons && result.alert.reasons.length > 0 && (
                <div className="reasons-list">
                  <h4>Risk Factors:</h4>
                  <ul>
                    {result.alert.reasons.map((reason, idx) => (
                      <li key={idx}>⚠️ {reason}</li>
                    ))}
                  </ul>
                </div>
              )}
            </div>
          )}
        </div>

        <div className="result-footer">
          <button onClick={onClose} className="btn btn-close">Close</button>
        </div>
      </div>
    </div>
  );
};

export default TransactionResult;
