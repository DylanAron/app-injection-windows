// Environment configuration for Sparrow Desktop
// This file helps differentiate between web and desktop modes

export const isDesktop = typeof window !== 'undefined' && window.__TAURI__ !== undefined;

export const API_BASE_URL = isDesktop
  ? 'http://localhost:8195'  // Desktop mode: direct to backend
  : '/api';                  // Web mode: use Vite proxy
