import axios from '../utils/axios';

export const authService = {
  // Register
  register: async (name, email, password, confirmPassword) => {
    const response = await axios.post('/api/auth/register', {
      name,
      email,
      password,
      confirmPassword
    });
    return response.data;
  },

  // Login
  login: async (email, password) => {
    const response = await axios.post('/api/auth/login', {
      email,
      password,
    });
    if (response.data.success) {
      localStorage.setItem('token', response.data.data.token);
      localStorage.setItem('user', JSON.stringify(response.data.data.user));
    }
    return response.data;
  },

  // Logout
  logout: () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
  },

  // Get current user
  getCurrentUser: () => {
    const user = localStorage.getItem('user');
    return user ? JSON.parse(user) : null;
  },

  // Check if logged in
  isAuthenticated: () => {
    return !!localStorage.getItem('token');
  },
};