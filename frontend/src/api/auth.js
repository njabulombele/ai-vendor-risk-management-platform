import api from './axios';

export const authApi = {
  login: (email, password) =>
    api.post('/api/v1/auth/login', { email, password }),
  register: (data) =>
    api.post('/api/v1/auth/register', data),
};
