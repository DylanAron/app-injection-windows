import { showError } from './utils';
import axios from 'axios';
import i18n from '../i18n';

export const API = axios.create({
  baseURL: import.meta.env.REACT_APP_SERVER ? import.meta.env.REACT_APP_SERVER : '',
  timeout: 0, // 0 = no timeout, let browser handle it
  maxBodyLength: Infinity, // allow large file uploads
  maxContentLength: Infinity,
  withCredentials: true, // Send cookies for authentication
});

API.interceptors.request.use((config) => {
  config.headers['Accept-Language'] = i18n.language;
  // Disable timeout for FormData requests (file uploads)
  if (config.data instanceof FormData) {
    config.timeout = 0;
  }
  return config;
});

API.interceptors.response.use(
  (response) => response,
  (error) => {
    showError(error);
    return Promise.reject(error);
  },
);
