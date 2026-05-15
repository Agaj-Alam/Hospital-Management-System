/**
 * ============================================================
 * AXIOS API INSTANCE
 * ============================================================
 * 
 * Centralized Axios instance with:
 * 1. Base URL pointing to Spring Boot backend
 * 2. Request interceptor — attaches JWT token to every request
 * 3. Response interceptor — handles 401 errors (token expired)
 * 
 * HOW IT WORKS:
 * - Every API call goes through this instance
 * - Before sending, the request interceptor adds "Authorization: Bearer <token>"
 * - If the server returns 401, the response interceptor clears auth and redirects to login
 */
import axios from 'axios';

// Create Axios instance with backend base URL
const api = axios.create({
  baseURL: 'http://localhost:8080/api',
  headers: { 'Content-Type': 'application/json' },
});

/**
 * REQUEST INTERCEPTOR
 * Runs BEFORE every API request.
 * Reads the JWT token from sessionStorage and attaches it
 * as a Bearer token in the Authorization header.
 */
api.interceptors.request.use(
  (config) => {
    const token = sessionStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

/**
 * RESPONSE INTERCEPTOR
 * Runs AFTER every API response.
 * If we get a 401 (Unauthorized), it means the token is
 * invalid or expired. We clear auth data and redirect to login.
 */
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      sessionStorage.removeItem('token');
      sessionStorage.removeItem('user');
      // Only redirect if not already on login page
      if (!window.location.pathname.includes('/login')) {
        window.location.href = '/login';
      }
    }
    return Promise.reject(error);
  }
);

export default api;
