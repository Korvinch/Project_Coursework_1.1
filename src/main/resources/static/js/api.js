/**
 * API клиент для работы с HTTP запросами
 */
class ApiClient {
    constructor(baseURL = '/api') {
        this.baseURL = baseURL;
        this.token = localStorage.getItem('accessToken');
    }

    /**
     * Установка токена
     */
    setToken(token) {
        this.token = token;
        if (token) {
            localStorage.setItem('accessToken', token);
        } else {
            localStorage.removeItem('accessToken');
        }
    }

    /**
     * Получение токена
     */
    getToken() {
        return this.token || localStorage.getItem('accessToken');
    }

    /**
     * Базовый метод для выполнения запросов
     */
    async request(endpoint, options = {}) {
        const url = `${this.baseURL}${endpoint}`;
        const config = {
            headers: {
                'Content-Type': 'application/json',
                ...options.headers,
            },
            ...options,
        };

        // Добавляем токен если есть
        const token = this.getToken();
        if (token) {
            config.headers['Authorization'] = `Bearer ${token}`;
        }

        try {
            const response = await fetch(url, config);
            
            // Обработка пустого ответа
            let data = {};
            const contentType = response.headers.get('content-type');
            if (contentType && contentType.includes('application/json')) {
                data = await response.json().catch(() => ({}));
            }

            if (!response.ok) {
                // Обработка 401 - неавторизован
                if (response.status === 401) {
                    this.setToken(null);
                    if (window.location.pathname !== '/login.html') {
                        window.location.href = '/login.html';
                    }
                }
                
                throw new ApiError(
                    data.message || data.error || `HTTP error! status: ${response.status}`,
                    response.status,
                    data
                );
            }

            return data;
        } catch (error) {
            if (error instanceof ApiError) {
                throw error;
            }
            throw new ApiError(error.message, 0, {});
        }
    }

    /**
     * GET запрос
     */
    async get(endpoint, params = {}) {
        const queryString = new URLSearchParams(params).toString();
        const url = queryString ? `${endpoint}?${queryString}` : endpoint;
        return this.request(url, { method: 'GET' });
    }

    /**
     * POST запрос
     */
    async post(endpoint, data = {}) {
        return this.request(endpoint, {
            method: 'POST',
            body: JSON.stringify(data),
        });
    }

    /**
     * PUT запрос
     */
    async put(endpoint, data = {}) {
        return this.request(endpoint, {
            method: 'PUT',
            body: JSON.stringify(data),
        });
    }

    /**
     * PATCH запрос
     */
    async patch(endpoint, data = {}) {
        return this.request(endpoint, {
            method: 'PATCH',
            body: JSON.stringify(data),
        });
    }

    /**
     * DELETE запрос
     */
    async delete(endpoint) {
        return this.request(endpoint, { method: 'DELETE' });
    }

    // Auth методы
    async register(data) {
        return this.post('/auth/register', data);
    }

    async login(data) {
        const response = await this.post('/auth/login', data);
        if (response.accessToken) {
            this.setToken(response.accessToken);
        }
        return response;
    }

    async refresh(data) {
        const response = await this.post('/auth/refresh', data);
        if (response.accessToken) {
            this.setToken(response.accessToken);
        }
        return response;
    }

    async logout() {
        await this.post('/auth/logout');
        this.setToken(null);
    }

    // Events методы
    async getEvents(params = {}) {
        return this.get('/events', params);
    }

    async getEvent(id) {
        return this.get(`/events/${id}`);
    }

    async createEvent(data) {
        return this.post('/events', data);
    }

    async updateEvent(id, data) {
        return this.put(`/events/${id}`, data);
    }

    async deleteEvent(id) {
        return this.delete(`/events/${id}`);
    }

    async updateEventStatus(id, status) {
        return this.patch(`/events/${id}/status`, { status });
    }

    // Games методы
    async getGames(params = {}) {
        return this.get('/games', params);
    }

    async getGame(id) {
        return this.get(`/games/${id}`);
    }

    async createGame(data) {
        return this.post('/games', data);
    }

    async updateGame(id, data) {
        return this.put(`/games/${id}`, data);
    }

    async deleteGame(id) {
        return this.delete(`/games/${id}`);
    }

    // Categories методы
    async getCategories() {
        return this.get('/categories');
    }

    async getCategory(id) {
        return this.get(`/categories/${id}`);
    }

    async createCategory(data) {
        return this.post('/categories', data);
    }

    async updateCategory(id, data) {
        return this.put(`/categories/${id}`, data);
    }

    async deleteCategory(id) {
        return this.delete(`/categories/${id}`);
    }

    // Rooms методы
    async getRooms() {
        return this.get('/rooms');
    }

    async getRoom(id) {
        return this.get(`/rooms/${id}`);
    }

    async createRoom(data) {
        return this.post('/rooms', data);
    }

    async updateRoom(id, data) {
        return this.put(`/rooms/${id}`, data);
    }

    async deleteRoom(id) {
        return this.delete(`/rooms/${id}`);
    }

    // Registrations методы
    async registerForEvent(eventId, data) {
        return this.post(`/events/${eventId}/registrations`, data);
    }

    async updateRegistration(eventId, registrationId, data) {
        return this.put(`/events/${eventId}/registrations/${registrationId}`, data);
    }

    async cancelRegistration(eventId, registrationId) {
        return this.delete(`/events/${eventId}/registrations/${registrationId}`);
    }

    async getEventRegistrations(eventId) {
        return this.get(`/events/${eventId}/registrations`);
    }

    async getMyRegistrations() {
        return this.get('/users/me/registrations');
    }

    // User методы
    async getCurrentUser() {
        return this.get('/users/me');
    }

    async getAllUsers() {
        return this.get('/users');
    }
}

/**
 * Класс ошибки API
 */
class ApiError extends Error {
    constructor(message, status, data) {
        super(message);
        this.name = 'ApiError';
        this.status = status;
        this.data = data;
    }
}

// Создаем глобальный экземпляр API клиента
const api = new ApiClient();

