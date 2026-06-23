import api from './axios';

export const aiApi = {
  analyzeDocument: (data) => api.post('http://localhost:8084/api/v1/analysis/document', data),
  assessVendor: (data) => api.post('http://localhost:8084/api/v1/analysis/vendor', data),
  batchAssess: (vendors, notifyServices = true) =>
    api.post('http://localhost:8084/api/v1/analysis/batch', { vendors, notify_services: notifyServices }),
  extractKeywords: (text) =>
    api.post('http://localhost:8084/api/v1/analysis/keywords', { text }),
  getRiskKeywords: () => api.get('http://localhost:8084/api/v1/analysis/risk-keywords'),
};
