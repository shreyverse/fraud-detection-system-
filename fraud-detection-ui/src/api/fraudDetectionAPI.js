import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

export const userAPI = {
  createUser: (userData) => api.post('/users', userData),
  getUser: (userId) => api.get(`/users/${userId}`),
  getAllUsers: () => api.get('/users'),
  updateUser: (userId, userData) => api.put(`/users/${userId}`, userData),
};

export const transactionAPI = {
  analyzeTransaction: (transactionData) => api.post('/transactions/analyze', transactionData),
};

export const alertAPI = {
  getAllAlerts: () => api.get('/alerts'),
  getUserAlerts: (userId) => api.get(`/alerts/user/${userId}`),
  updateAlertStatus: (alertId, status) => api.put(`/alerts/${alertId}/status`, null, {
    params: { status }
  }),
  clearAlerts: () => api.delete('/alerts'),
};

export default api;
