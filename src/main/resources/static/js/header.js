/**
 * Управление header
 */
class HeaderManager {
  constructor() {
    this.init();
  }

  async init() {
    await this.updateUserInfo();
    this.setupMenuToggle();
  }

  async updateUserInfo() {
    const loginLinkEl = document.getElementById("loginLink");
    const userMenuEl = document.getElementById("userMenu");
    const userNameEl = document.getElementById("userName");
    const adminLinkEl = document.getElementById("adminLink");

    if (!authManager.isAuthenticated()) {
      userMenuEl?.classList.add("hidden");
      loginLinkEl?.classList.remove("hidden");
      return;
    }

    try {
      let user = authManager.getCurrentUser();

      if (!user) {
        await authManager.checkAuth();
        user = authManager.getCurrentUser();
      }

      if (!user) {
        userMenuEl?.classList.add("hidden");
        loginLinkEl?.classList.remove("hidden");
        return;
      }

      userNameEl.textContent = user.fullName || user.phoneNumber;

      userMenuEl?.classList.remove("hidden");
      loginLinkEl?.classList.add("hidden");

      if (adminLinkEl && authManager.isAdmin()) {
        adminLinkEl.classList.remove("hidden");
      }
    } catch (e) {
      console.error(e);
      userMenuEl?.classList.add("hidden");
      loginLinkEl?.classList.remove("hidden");
    }
  }

  setupMenuToggle() {
    const toggle = document.getElementById("menuToggle");
    const nav = document.getElementById("headerNav");

    if (toggle && nav) {
      toggle.addEventListener("click", () => {
        nav.classList.toggle("header__nav--open");
      });
    }
  }

  async logout() {
    await authManager.logout();
  }
}

const headerManager = new HeaderManager();
