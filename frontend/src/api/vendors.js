import api from './axios';

export const vendorApi = {
  getAll: (params) => api.get('/api/v1/vendors', { params }),
  getById: (id) => api.get(`/api/v1/vendors/${id}`),
  create: (data) => api.post('/api/v1/vendors', data),
  update: (id, data) => api.put(`/api/v1/vendors/${id}`, data),
  delete: (id) => api.delete(`/api/v1/vendors/${id}`),
  updateStatus: (id, status) => api.patch(`/api/v1/vendors/${id}/status`, { status }),
  getRiskSummary: () => api.get('/api/v1/vendors/risk-summary'),
  getRiskTrend: () => api.get('/api/v1/vendors/risk-trend'),
  getExpiringContracts: (daysAhead = 90) =>
    api.get('/api/v1/vendors/expiring-contracts', { params: { daysAhead } }),
  search: (query, params) => api.get('/api/v1/vendors/search', { params: { query, ...params } }),
  getByRiskCategory: (category, params) =>
    api.get('/api/v1/vendors/by-risk-category', { params: { category, ...params } }),

  getIncidents: (vendorId, params) =>
    api.get(`/api/v1/vendors/${vendorId}/incidents`, { params }),
  reportIncident: (vendorId, data) =>
    api.post(`/api/v1/vendors/${vendorId}/incidents`, data),
  resolveIncident: (incidentId, resolutionNotes) =>
    api.patch(`/api/v1/incidents/${incidentId}/resolve`, { resolutionNotes }),
  getAllIncidents: (params) => api.get('/api/v1/incidents', { params }),
};
