/** API functions for authentication endpoints */
import api from './axios';

export const authAPI = {
  login: (data) => api.post('/auth/login', data),
  register: (data) => api.post('/auth/register', data),
  changePassword: (data) => api.put('/auth/change-password', data),
};

export const patientAPI = {
  getDashboard: () => api.get('/patient/dashboard'),
  getProfile: () => api.get('/patient/profile'),
  updateProfile: (data) => api.put('/patient/profile', data),
  uploadProfileImage: (data) => api.put('/patient/profile/image', data),
  getAppointments: () => api.get('/patient/appointments'),
  bookAppointment: (data) => api.post('/patient/appointments', data),
  cancelAppointment: (id) => api.put(`/patient/appointments/${id}/cancel`),
  getPayments: () => api.get('/patient/payments'),
  createRazorpayOrder: (appointmentId) => api.post(`/patient/payments/${appointmentId}/create-order`),
  verifyRazorpayPayment: (data) => api.post('/patient/payments/verify', data),
  getPrescriptions: () => api.get('/patient/prescriptions'),
};

export const doctorAPI = {
  getDashboard: () => api.get('/doctor/dashboard'),
  getAppointments: () => api.get('/doctor/appointments'),
  getTodayAppointments: () => api.get('/doctor/appointments/today'),
  updateAppointmentStatus: (id, data) => api.put(`/doctor/appointments/${id}/status`, data),
  updateProfile: (data) => api.put('/doctor/profile', data),
  getAvailability: () => api.get('/doctor/availability'),
  addAvailability: (data) => api.post('/doctor/availability', data),
  updateAvailability: (id, data) => api.put(`/doctor/availability/${id}`, data),
  deleteAvailability: (id) => api.delete(`/doctor/availability/${id}`),
  addPrescription: (data) => api.post('/doctor/prescriptions', data),
  getPatientHistory: (patientId) => api.get(`/doctor/patients/${patientId}/history`),
};

export const adminAPI = {
  getDashboard: () => api.get('/admin/dashboard'),
  getDoctors: () => api.get('/admin/doctors'),
  addDoctor: (data) => api.post('/admin/doctors', data),
  updateDoctor: (id, data) => api.put(`/admin/doctors/${id}`, data),
  deleteDoctor: (id) => api.delete(`/admin/doctors/${id}`),
  removeDoctor: (id) => api.delete(`/admin/doctors/${id}/remove`),
  uploadDoctorImage: (id, data) => api.put(`/admin/doctors/${id}/image`, data),
  getDepartments: () => api.get('/admin/departments'),
  addDepartment: (data) => api.post('/admin/departments', data),
  updateDepartment: (id, data) => api.put(`/admin/departments/${id}`, data),
  deleteDepartment: (id) => api.delete(`/admin/departments/${id}`),
  getPatients: () => api.get('/admin/patients'),
  togglePatientStatus: (id) => api.put(`/admin/patients/${id}/status`),
  getAppointments: () => api.get('/admin/appointments'),
  getPayments: () => api.get('/admin/payments'),
  getReports: () => api.get('/admin/reports'),
};

export const publicAPI = {
  getDoctors: (params) => api.get('/public/doctors', { params }),
  getDoctor: (id) => api.get(`/public/doctors/${id}`),
  getDepartments: () => api.get('/public/departments'),
  getDoctorAvailability: (id, params) => api.get(`/public/doctors/${id}/availability`, { params }),
  getQueueStatus: (id, date) => api.get(`/public/doctors/${id}/queue-status?date=${date}`),
};
