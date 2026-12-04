import axios from 'axios';

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080',
});

export function setAuthToken(token) {
  if (token) {
    api.defaults.headers.common['Authorization'] = `Bearer ${token}`;
  } else {
    delete api.defaults.headers.common['Authorization'];
  }
}

// Normalize backend error shape into a single readable message,
// so every screen can show expected errors (400/403/404/422) cleanly
// instead of a raw stack trace or "Network Error".
api.interceptors.response.use(
  (response) => response,
  (error) => {
    const serverMessage = error.response?.data?.message;
    const fieldErrors = error.response?.data?.fieldErrors;
    let message = serverMessage || 'Something went wrong. Please try again.';

    if (fieldErrors && Object.keys(fieldErrors).length > 0) {
      message = Object.values(fieldErrors).join(' ');
    }

    if (!error.response) {
      message = 'Could not reach the server. Please check your connection and try again.';
    }

    return Promise.reject({ ...error, friendlyMessage: message });
  }
);

export default api;
