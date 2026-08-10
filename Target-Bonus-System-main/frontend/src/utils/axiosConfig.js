import axios from 'axios';

const api = axios.create({
  baseURL: process.env.REACT_APP_API_URL || 'http://localhost:8081',
});

// Attach JWT token to every request
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    config.headers = config.headers || {};
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

/**
 * RULE: Only trigger logout when ALL of these are true:
 *  1. Response status is 401
 *  2. The URL is NOT the sign-in endpoint
 *  3. The URL is NOT a public endpoint (/api/public/**)
 *
 * Public endpoints never require auth by design.
 * If a public endpoint returns 401, it is a backend misconfiguration.
 * Show a graceful error — do NOT destroy the user's session.
 *
 * This prevents the recurring "localStorage cleared on page load" bug
 * that happens when a new page calls a public endpoint that is not yet
 * properly registered or permitted on the backend.
 */
api.interceptors.response.use(
  (response) => response,
  (error) => {
    const status = error.response?.status;
    const url = error.config?.url || '';

    const isSignIn = url.includes('/api/auth/signin');
    const isPublic = url.includes('/api/public/');

    if (status === 401 && !isSignIn && !isPublic) {
      console.warn(
        `[Session expired] 401 on ${error.config?.method?.toUpperCase()} ${url}. ` +
        `Clearing session. Server: ${JSON.stringify(error.response?.data)}`
      );
      // window.location.href below does a full page reload, so an in-memory
      // toast wouldn't survive — stash the message for the login page to
      // read on mount instead.
      sessionStorage.setItem('flashMessage', 'Your session expired. Please sign in again.');
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      window.location.href = '/login';
    } else if (status === 401 && isPublic) {
      console.error(
        `[Backend config error] Public endpoint returned 401: ${url}. ` +
        `Check Spring Security permitAll() rules. User session preserved.`
      );
    }

    return Promise.reject(error);
  }
);

export default api;