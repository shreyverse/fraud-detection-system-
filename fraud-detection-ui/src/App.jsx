import React, { useState } from 'react';
import UserForm from './components/UserForm';
import TransactionForm from './components/TransactionForm';
import AlertList from './components/AlertList';
import TransactionResult from './components/TransactionResult';
import { userAPI, transactionAPI, alertAPI } from './api/fraudDetectionAPI';
import './App.css';

function App() {
  const [currentUser, setCurrentUser] = useState(null);
  const [alerts, setAlerts] = useState([]);
  const [transactionResult, setTransactionResult] = useState(null);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState(null);

  const handleUserCreated = async (userData) => {
    try {
      setError(null);
      const response = await userAPI.createUser(userData);
      setCurrentUser(response.data);
      setAlerts([]);
      setTransactionResult(null);
    } catch (err) {
      setError('Failed to create user: ' + (err.response?.data?.error || err.message));
    }
  };

  const handleTransactionSubmit = async (transactionData) => {
    try {
      setError(null);
      setIsLoading(true);
      const response = await transactionAPI.analyzeTransaction(transactionData);
      setTransactionResult(response.data);
      
      // Refresh alerts
      const alertsResponse = await alertAPI.getAllAlerts();
      setAlerts(alertsResponse.data);
    } catch (err) {
      setError('Failed to process transaction: ' + (err.response?.data?.error || err.message));
    } finally {
      setIsLoading(false);
    }
  };

  const handleUpdateAlertStatus = async (alertId, status) => {
    try {
      setError(null);
      await alertAPI.updateAlertStatus(alertId, status);
      
      // Refresh alerts
      const alertsResponse = await alertAPI.getAllAlerts();
      setAlerts(alertsResponse.data);
    } catch (err) {
      setError('Failed to update alert: ' + (err.response?.data?.error || err.message));
    }
  };

  return (
    <div className="App">
      <header className="app-header">
        <div className="header-content">
          <h1>🏦 Advanced Fraud Detection System</h1>
          <p>Real-time transaction fraud detection with AI-powered risk scoring</p>
        </div>
      </header>

      <main className="app-main">
        <div className="container">
          {error && (
            <div className="error-banner">
              <span>{error}</span>
              <button onClick={() => setError(null)}>×</button>
            </div>
          )}

          <div className="dashboard-grid">
            <div className="left-column">
              <UserForm onUserCreated={handleUserCreated} />
              
              {currentUser && (
                <div className="user-info">
                  <h3>Current User: {currentUser.name}</h3>
                  <p>ID: {currentUser.userId}</p>
                  <p>Location: {currentUser.homeCity}, {currentUser.homeCountry}</p>
                  <p>Monthly Budget: ₹{currentUser.averageMonthlySpend.toLocaleString()}</p>
                </div>
              )}

              <TransactionForm 
                userId={currentUser?.userId}
                onTransactionSubmit={handleTransactionSubmit}
                isLoading={isLoading}
              />
            </div>

            <div className="right-column">
              <AlertList 
                alerts={alerts}
                onUpdateStatus={handleUpdateAlertStatus}
              />
            </div>
          </div>
        </div>
      </main>

      <TransactionResult 
        result={transactionResult}
        onClose={() => setTransactionResult(null)}
      />
    </div>
  );
}

export default App;
