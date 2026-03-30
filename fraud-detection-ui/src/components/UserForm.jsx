import React from 'react';
import './UserForm.css';

const UserForm = ({ onUserCreated }) => {
  const [formData, setFormData] = React.useState({
    userId: 'USR-' + Math.random().toString(36).substr(2, 9).toUpperCase(),
    name: '',
    homeCountry: 'India',
    homeCity: 'Bhopal',
    averageMonthlySpend: 45000,
    maxSingleTransaction: 12000,
  });

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: name.includes('Spend') || name.includes('Transaction') 
        ? parseFloat(value) 
        : value
    }));
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    onUserCreated(formData);
  };

  return (
    <div className="user-form-container">
      <h2>Create User Profile</h2>
      <form onSubmit={handleSubmit}>
        <div className="form-group">
          <label>User ID:</label>
          <input type="text" name="userId" value={formData.userId} onChange={handleChange} disabled />
        </div>
        <div className="form-group">
          <label>Name:</label>
          <input type="text" name="name" value={formData.name} onChange={handleChange} required />
        </div>
        <div className="form-row">
          <div className="form-group">
            <label>Home Country:</label>
            <input type="text" name="homeCountry" value={formData.homeCountry} onChange={handleChange} required />
          </div>
          <div className="form-group">
            <label>Home City:</label>
            <input type="text" name="homeCity" value={formData.homeCity} onChange={handleChange} required />
          </div>
        </div>
        <div className="form-row">
          <div className="form-group">
            <label>Average Monthly Spend (₹):</label>
            <input type="number" name="averageMonthlySpend" value={formData.averageMonthlySpend} onChange={handleChange} required />
          </div>
          <div className="form-group">
            <label>Max Single Transaction (₹):</label>
            <input type="number" name="maxSingleTransaction" value={formData.maxSingleTransaction} onChange={handleChange} required />
          </div>
        </div>
        <button type="submit" className="btn btn-primary">Create Profile</button>
      </form>
    </div>
  );
};

export default UserForm;
