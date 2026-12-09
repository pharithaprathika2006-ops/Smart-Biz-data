import apiClient from './apiClient';

export const authApi = {
  register: (data) => apiClient.post('/auth/register', data).then((r) => r.data),
  login: (data) => apiClient.post('/auth/login', data).then((r) => r.data),
  forgotPassword: (data) => apiClient.post('/auth/forgot-password', data).then((r) => r.data),
  resetPassword: (data) => apiClient.post('/auth/reset-password', data).then((r) => r.data),
  me: () => apiClient.get('/auth/me').then((r) => r.data),
  updateProfile: (data) => apiClient.put('/auth/profile', data).then((r) => r.data),
  changePassword: (data) => apiClient.put('/auth/change-password', data).then((r) => r.data),
};

export const departmentApi = {
  getAll: () => apiClient.get('/departments').then((r) => r.data),
  create: (data) => apiClient.post('/departments', data).then((r) => r.data),
  update: (id, data) => apiClient.put(`/departments/${id}`, data).then((r) => r.data),
  remove: (id) => apiClient.delete(`/departments/${id}`),
};

export const employeeApi = {
  search: (params) => apiClient.get('/employees', { params }).then((r) => r.data),
  getById: (id) => apiClient.get(`/employees/${id}`).then((r) => r.data),
  getDesignations: () => apiClient.get('/employees/designations').then((r) => r.data),
  getTasks: (id) => apiClient.get(`/employees/${id}/tasks`).then((r) => r.data),
  create: (data) => apiClient.post('/employees', data).then((r) => r.data),
  update: (id, data) => apiClient.put(`/employees/${id}`, data).then((r) => r.data),
  remove: (id) => apiClient.delete(`/employees/${id}`),
};

export const customerApi = {
  search: (params) => apiClient.get('/customers', { params }).then((r) => r.data),
  getById: (id) => apiClient.get(`/customers/${id}`).then((r) => r.data),
  create: (data) => apiClient.post('/customers', data).then((r) => r.data),
  update: (id, data) => apiClient.put(`/customers/${id}`, data).then((r) => r.data),
  remove: (id) => apiClient.delete(`/customers/${id}`),
  getInteractions: (id) => apiClient.get(`/customers/${id}/interactions`).then((r) => r.data),
  addInteraction: (id, data) => apiClient.post(`/customers/${id}/interactions`, data).then((r) => r.data),
  getLinkedLeads: (id) => apiClient.get(`/customers/${id}/leads`).then((r) => r.data),
  getLinkedDeals: (id) => apiClient.get(`/customers/${id}/deals`).then((r) => r.data),
};

export const leadApi = {
  search: (params) => apiClient.get('/leads', { params }).then((r) => r.data),
  getById: (id) => apiClient.get(`/leads/${id}`).then((r) => r.data),
  create: (data) => apiClient.post('/leads', data).then((r) => r.data),
  update: (id, data) => apiClient.put(`/leads/${id}`, data).then((r) => r.data),
  remove: (id) => apiClient.delete(`/leads/${id}`),
  assign: (id, employeeId) => apiClient.put(`/leads/${id}/assign`, { employeeId }).then((r) => r.data),
  updateStatus: (id, status) => apiClient.put(`/leads/${id}/status`, { status }).then((r) => r.data),
  convert: (id, data) => apiClient.post(`/leads/${id}/convert`, data || {}).then((r) => r.data),
  getActivities: (id) => apiClient.get(`/leads/${id}/activities`).then((r) => r.data),
  addActivity: (id, data) => apiClient.post(`/leads/${id}/activities`, data).then((r) => r.data),
};

export const dealApi = {
  search: (params) => apiClient.get('/deals', { params }).then((r) => r.data),
  getById: (id) => apiClient.get(`/deals/${id}`).then((r) => r.data),
  create: (data) => apiClient.post('/deals', data).then((r) => r.data),
  update: (id, data) => apiClient.put(`/deals/${id}`, data).then((r) => r.data),
  remove: (id) => apiClient.delete(`/deals/${id}`),
};

export const projectApi = {
  search: (params) => apiClient.get('/projects', { params }).then((r) => r.data),
  getById: (id) => apiClient.get(`/projects/${id}`).then((r) => r.data),
  create: (data) => apiClient.post('/projects', data).then((r) => r.data),
  update: (id, data) => apiClient.put(`/projects/${id}`, data).then((r) => r.data),
  remove: (id) => apiClient.delete(`/projects/${id}`),
  assignMember: (id, data) => apiClient.post(`/projects/${id}/members`, data).then((r) => r.data),
  removeMember: (id, employeeId) => apiClient.delete(`/projects/${id}/members/${employeeId}`).then((r) => r.data),
};

export const taskApi = {
  search: (params) => apiClient.get('/tasks', { params }).then((r) => r.data),
  getById: (id) => apiClient.get(`/tasks/${id}`).then((r) => r.data),
  create: (data) => apiClient.post('/tasks', data).then((r) => r.data),
  update: (id, data) => apiClient.put(`/tasks/${id}`, data).then((r) => r.data),
  remove: (id) => apiClient.delete(`/tasks/${id}`),
  checkDeadlines: () => apiClient.post('/tasks/check-deadlines').then((r) => r.data),
};

export const dashboardApi = {
  summary: () => apiClient.get('/dashboard/summary').then((r) => r.data),
  revenue: (params) => apiClient.get('/dashboard/revenue', { params }).then((r) => r.data),
  sales: () => apiClient.get('/dashboard/sales').then((r) => r.data),
  leads: () => apiClient.get('/dashboard/leads').then((r) => r.data),
  employees: () => apiClient.get('/dashboard/employees').then((r) => r.data),
  upcomingDeadlines: () => apiClient.get('/dashboard/upcoming-deadlines').then((r) => r.data),
  recentActivities: () => apiClient.get('/dashboard/recent-activities').then((r) => r.data),
};

export const analyticsApi = {
  revenue: (params) => apiClient.get('/analytics/revenue', { params }).then((r) => r.data),
  sales: () => apiClient.get('/analytics/sales').then((r) => r.data),
  customers: () => apiClient.get('/analytics/customers').then((r) => r.data),
  projects: () => apiClient.get('/analytics/projects').then((r) => r.data),
  tasks: () => apiClient.get('/analytics/tasks').then((r) => r.data),
  departments: () => apiClient.get('/analytics/departments').then((r) => r.data),
  employees: () => apiClient.get('/analytics/employees').then((r) => r.data),
};

export const reportApi = {
  revenue: (params) => apiClient.get('/reports/revenue', { params }).then((r) => r.data),
  employees: () => apiClient.get('/reports/employees').then((r) => r.data),
  projects: () => apiClient.get('/reports/projects').then((r) => r.data),
  sales: () => apiClient.get('/reports/sales').then((r) => r.data),
  exportFile: (params) =>
    apiClient.get('/reports/export', { params, responseType: 'blob' }).then((r) => r.data),
};

export const notificationApi = {
  list: (params) => apiClient.get('/notifications', { params }).then((r) => r.data),
  unreadCount: () => apiClient.get('/notifications/unread-count').then((r) => r.data),
  markRead: (id) => apiClient.put(`/notifications/${id}/read`).then((r) => r.data),
  markAllRead: () => apiClient.put('/notifications/read-all').then((r) => r.data),
  remove: (id) => apiClient.delete(`/notifications/${id}`),
};

export const auditApi = {
  search: (params) => apiClient.get('/audit-logs', { params }).then((r) => r.data),
};
