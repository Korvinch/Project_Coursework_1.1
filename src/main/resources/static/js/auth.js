/**
 * Утилиты для аутентификации
 */
class AuthManager {
  constructor() {
    this.currentUser = null;
    this.checkAuth();
  }

  async checkAuth() {
    const token = api.getToken();
    if (token) {
      try {
        this.currentUser = await api.getCurrentUser();
        return true;
      } catch (error) {
        api.setToken(null);
        return false;
      }
    }
    return false;
  }

  isAuthenticated() {
    return !!api.getToken();
  }

  isAdmin() {
    if (!this.currentUser) {
      return false;
    }
    return this.currentUser.role === "ADMIN";
  }

  async login(phoneNumber, password) {
    const response = await api.login({ phoneNumber, password });
    this.currentUser = await api.getCurrentUser();
    return response;
  }

  async register(data) {
    const response = await api.register(data);
    return response;
  }

  async logout() {
    try {
      await api.logout();
    } catch (error) {
      console.error("Logout error:", error);
    }
    this.currentUser = null;
    api.setToken(null);
    window.location.href = "/index.html";
  }

  getCurrentUser() {
    return this.currentUser;
  }
}

const authManager = new AuthManager();
