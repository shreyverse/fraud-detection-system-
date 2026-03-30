import React from 'react';
import './AlertList.css';

const AlertList = ({ alerts, onUpdateStatus }) => {
  const getSeverityColor = (severity) => {
    switch(severity) {
      case 'CRITICAL': return '#e74c3c';
      case 'HIGH': return '#e67e22';
      case 'MEDIUM': return '#f39c12';
      case 'LOW': return '#3498db';
      default: return '#95a5a6';
    }
  };

  if (alerts.length === 0) {
    return (
      <div className="alert-list-container">
        <h2>Fraud Alerts</h2>
        <div className="no-alerts">No fraud alerts detected.</div>
      </div>
    );
  }

  return (
    <div className="alert-list-container">
      <h2>Fraud Alerts ({alerts.length})</h2>
      <div className="alerts-grid">
        {alerts.map(alert => (
          <div key={alert.alertId} className="alert-card" style={{ borderLeftColor: getSeverityColor(alert.severity) }}>
            <div className="alert-header">
              <span className="alert-id">{alert.alertId}</span>
              <span className="alert-severity" style={{ backgroundColor: getSeverityColor(alert.severity) }}>
                {alert.severity}
              </span>
            </div>
            <div className="alert-body">
              <p><strong>User:</strong> {alert.userId}</p>
              <p><strong>Transaction:</strong> {alert.transactionId}</p>
              <p><strong>Amount:</strong> {alert.amount}</p>
              <p><strong>Location:</strong> {alert.location}</p>
              <p><strong>Category:</strong> {alert.merchantCategory}</p>
              <p><strong>Risk Score:</strong> {alert.riskScore.toFixed(1)}/100</p>
              <p><strong>Status:</strong> {alert.blocked ? '❌ BLOCKED' : '⚠️ FLAGGED'}</p>
            </div>
            <div className="alert-reasons">
              <strong>Reasons:</strong>
              <ul>
                {alert.reasons && alert.reasons.map((reason, idx) => (
                  <li key={idx}>⚠️ {reason}</li>
                ))}
              </ul>
            </div>
            <div className="alert-actions">
              <select 
                defaultValue={alert.status}
                onChange={(e) => onUpdateStatus(alert.alertId, e.target.value)}
                className="status-select"
              >
                <option value="PENDING">PENDING</option>
                <option value="REVIEWED">REVIEWED</option>
                <option value="CONFIRMED_FRAUD">CONFIRMED FRAUD</option>
                <option value="FALSE_POSITIVE">FALSE POSITIVE</option>
              </select>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
};

export default AlertList;
