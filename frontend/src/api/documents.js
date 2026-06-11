import api from './axios';

export const documentApi = {
  upload: (formData) =>
    api.post('/api/v1/documents/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    }),
  getById: (id) => api.get(`/api/v1/documents/${id}`),
  getByVendor: (vendorId, params) =>
    api.get(`/api/v1/documents/vendor/${vendorId}`, { params }),
  getDownloadUrl: (id) => api.get(`/api/v1/documents/${id}/download-url`),
  getExpiring: (daysAhead = 30) =>
    api.get('/api/v1/documents/expiring', { params: { daysAhead } }),
  updateStatus: (id, status) =>
    api.patch(`/api/v1/documents/${id}/status`, { status }),
  delete: (id) => api.delete(`/api/v1/documents/${id}`),
};
