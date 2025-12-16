/**
 * Управление мероприятиями
 */
class EventManager {
  constructor() {
    this.events = [];
    this.filters = {
      searchQuery: "",
      gameId: null,
      roomId: null,
      status: null,
      from: null,
      to: null,
    };
    this.currentPage = 0;
    this.pageSize = 12;
    this.init();
  }

  async init() {
    await this.loadGames();
    await this.loadRooms();
    await this.loadEvents();
    this.setupEventListeners();
  }

  setupEventListeners() {
    // Поиск с задержкой
    let searchTimeout;
    document.getElementById("searchInput")?.addEventListener("input", (e) => {
      clearTimeout(searchTimeout);
      searchTimeout = setTimeout(() => {
        this.filters.searchQuery = e.target.value;
        this.currentPage = 0;
        this.loadEvents();
      }, 500);
    });

    // Фильтры
    document.getElementById("gameFilter")?.addEventListener("change", (e) => {
      this.filters.gameId = e.target.value || null;
    });

    document.getElementById("roomFilter")?.addEventListener("change", (e) => {
      this.filters.roomId = e.target.value ? parseInt(e.target.value) : null;
    });

    document.getElementById("statusFilter")?.addEventListener("change", (e) => {
      this.filters.status = e.target.value || null;
    });

    document.getElementById("dateFrom")?.addEventListener("change", (e) => {
      this.filters.from = e.target.value
        ? new Date(e.target.value).toISOString()
        : null;
    });

    document.getElementById("dateTo")?.addEventListener("change", (e) => {
      this.filters.to = e.target.value
        ? new Date(e.target.value).toISOString()
        : null;
    });
  }

  async loadGames() {
    try {
      const games = await api.getGames({ page: 0, size: 1000 });
      const gameSelect = document.getElementById("gameFilter");
      if (gameSelect && games.content) {
        games.content.forEach((game) => {
          const option = document.createElement("option");
          option.value = game.gameId;
          option.textContent = game.title;
          gameSelect.appendChild(option);
        });
      }
    } catch (error) {
      console.error("Error loading games:", error);
    }
  }

  async loadRooms() {
    try {
      const rooms = await api.getRooms();
      const roomSelect = document.getElementById("roomFilter");
      if (roomSelect && Array.isArray(rooms)) {
        rooms.forEach((room) => {
          const option = document.createElement("option");
          option.value = room.roomId;
          option.textContent = room.name;
          roomSelect.appendChild(option);
        });
      }
    } catch (error) {
      console.error("Error loading rooms:", error);
    }
  }

  async loadEvents() {
    try {
      const params = {
        page: this.currentPage,
        size: this.pageSize,
        searchQuery: this.filters.searchQuery || undefined,
        gameId: this.filters.gameId || undefined,
        roomId: this.filters.roomId || undefined,
        status: this.filters.status || undefined,
        from: this.filters.from || undefined,
        to: this.filters.to || undefined,
      };

      // Удаляем undefined значения
      Object.keys(params).forEach(
        (key) => params[key] === undefined && delete params[key]
      );

      const response = await api.getEvents(params);
      this.events = response.content || [];
      await this.renderEvents();
      this.renderPagination(response.totalPages || 0);
    } catch (error) {
      console.error("Error loading events:", error);
      this.showError("Ошибка загрузки мероприятий");
    }
  }

  async renderEvents() {
    const container = document.getElementById("eventsContainer");
    const emptyState = document.getElementById("emptyState");

    if (!container) return;

    if (this.events.length === 0) {
      container.classList.add("hidden");
      emptyState?.classList.remove("hidden");
      return;
    }

    container.classList.remove("hidden");
    emptyState?.classList.add("hidden");

    // Загружаем данные игр и помещений для отображения
    const gamesMap = new Map();
    const roomsMap = new Map();

    try {
      const games = await api.getGames({ page: 0, size: 1000 });
      if (games.content) {
        games.content.forEach((game) => {
          gamesMap.set(game.gameId, game);
        });
      }
    } catch (error) {
      console.error("Error loading games:", error);
    }

    try {
      const rooms = await api.getRooms();
      if (Array.isArray(rooms)) {
        rooms.forEach((room) => {
          roomsMap.set(room.roomId, room.name);
        });
      }
    } catch (error) {
      console.error("Error loading rooms:", error);
    }

    container.innerHTML = this.events
      .map((event) => {
        const game = gamesMap.get(event.gameId);
        const gameTitle =
          game?.title || `Игра #${event.gameId.substring(0, 8)}`;
        const ageLimit = game?.ageLimit;
        const roomName =
          roomsMap.get(event.roomId) || `Помещение #${event.roomId}`;

        return `
                <div class="card event-card" onclick="window.location.href='/event.html?id=${
                  event.eventId
                }'">
                    <div class="card__header">
                        <h3 class="card__title">${this.escapeHtml(
                          gameTitle
                        )}</h3>
                        <div class="event-card__header-right">
                            ${
                              ageLimit
                                ? `<span class="event-card__age">${ageLimit}+</span>`
                                : ""
                            }
                            <span class="event-card__status event-card__status--${event.status.toLowerCase()}">
                                ${this.getStatusText(event.status)}
                            </span>
                        </div>
                    </div>
                    <div class="card__body">
                        <div class="event-card__info">
                            <div class="event-card__info-item">
                                <span>📅</span>
                                <span>${this.formatDate(event.startDate)}</span>
                            </div>
                            <div class="event-card__info-item">
                                <span>📍</span>
                                <span>${this.escapeHtml(roomName)}</span>
                            </div>
                            <div class="event-card__info-item">
                                <span>👥</span>
                                <span>${event.availableSeats} мест</span>
                            </div>
                        </div>
                    </div>
                </div>
            `;
      })
      .join("");
  }

  renderPagination(totalPages) {
    const pagination = document.getElementById("pagination");
    if (!pagination || totalPages <= 1) {
      pagination.innerHTML = "";
      return;
    }

    const pages = [];
    for (let i = 0; i < totalPages; i++) {
      pages.push(`
                <button class="pagination__button ${
                  i === this.currentPage ? "pagination__button--active" : ""
                }"
                        onclick="eventManager.goToPage(${i})">
                    ${i + 1}
                </button>
            `);
    }

    pagination.innerHTML = `
            <button class="pagination__button" 
                    onclick="eventManager.goToPage(${this.currentPage - 1})"
                    ${this.currentPage === 0 ? "disabled" : ""}>
                Назад
            </button>
            ${pages.join("")}
            <button class="pagination__button"
                    onclick="eventManager.goToPage(${this.currentPage + 1})"
                    ${this.currentPage >= totalPages - 1 ? "disabled" : ""}>
                Вперед
            </button>
        `;
  }

  goToPage(page) {
    this.currentPage = page;
    this.loadEvents();
    window.scrollTo({ top: 0, behavior: "smooth" });
  }

  applyFilters() {
    this.currentPage = 0;
    this.loadEvents();
  }

  resetFilters() {
    this.filters = {
      searchQuery: "",
      gameId: null,
      roomId: null,
      status: null,
      from: null,
      to: null,
    };
    document.getElementById("searchInput").value = "";
    document.getElementById("gameFilter").value = "";
    document.getElementById("roomFilter").value = "";
    document.getElementById("statusFilter").value = "";
    document.getElementById("dateFrom").value = "";
    document.getElementById("dateTo").value = "";
    this.currentPage = 0;
    this.loadEvents();
  }

  formatDate(dateString) {
    const date = new Date(dateString);
    return date.toLocaleString("ru-RU", {
      day: "2-digit",
      month: "2-digit",
      year: "numeric",
      hour: "2-digit",
      minute: "2-digit",
    });
  }

  getStatusText(status) {
    const statusMap = {
      OPEN: "Открыто",
      CLOSED: "Закрыто",
      CANCELLED: "Отменено",
    };
    return statusMap[status] || status;
  }

  escapeHtml(text) {
    const div = document.createElement("div");
    div.textContent = text;
    return div.innerHTML;
  }

  showError(message) {
    // Можно добавить уведомление об ошибке
    console.error(message);
  }
}

const eventManager = new EventManager();
