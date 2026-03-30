import React from 'react';
import './TransactionForm.css';

const TransactionForm = ({ userId, onTransactionSubmit, isLoading }) => {
  const [formData, setFormData] = React.useState({
    amount: 5000,
    merchantCategory: 'RESTAURANT',
    location: 'Bhopal',
    country: 'India',
    transactionType: 'POS',
  });

  const merchantCategories = [
    'GROCERY', 'RESTAURANT', 'CLOTHING', 'ELECTRONICS', 
    'FUEL', 'GAMBLING', 'CRYPTO', 'WIRE_TRANSFER', 'JEWELRY', 
    'FOREX', 'UTILITIES', 'TRANSPORT', 'ONLINE_SHOPPING', 'ATM_WITHDRAWAL'
  ];

  const transactionTypes = ['POS', 'ONLINE', 'ATM', 'WIRE_TRANSFER'];

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: name === 'amount' ? parseFloat(value) : value
    }));
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    onTransactionSubmit({
      userId,
      ...formData
    });
  };

  if (!userId) {
    return <div className="transaction-form-container">Please create a user profile first.</div>;
  }

  return (
    <div className="transaction-form-container">
      <h2>Submit Transaction</h2>
      <form onSubmit={handleSubmit}>
        <div className="form-group">
          <label>Amount (₹):</label>
          <input type="number" name="amount" value={formData.amount} onChange={handleChange} required />
        </div>
        <div className="form-group">
          <label>Merchant Category:</label>
          <select name="merchantCategory" value={formData.merchantCategory} onChange={handleChange} required>
            {merchantCategories.map(cat => (
              <option key={cat} value={cat}>{cat}</option>
            ))}
          </select>
        </div>
        <div className="form-row">
          <div className="form-group">
            <label>Location:</label>
            <input type="text" name="location" value={formData.location} onChange={handleChange} required />
          </div>
          <div className="form-group">
            <label>Country:</label>
            <input type="text" name="country" value={formData.country} onChange={handleChange} required />
          </div>
        </div>
        <div className="form-group">
          <label>Transaction Type:</label>
          <select name="transactionType" value={formData.transactionType} onChange={handleChange} required>
            {transactionTypes.map(type => (
              <option key={type} value={type}>{type}</option>
            ))}
          </select>
        </div>
        <button type="submit" className="btn btn-submit" disabled={isLoading}>
          {isLoading ? 'Analyzing...' : 'Submit Transaction'}
        </button>
      </form>
    </div>
  );
};

export default TransactionForm;
