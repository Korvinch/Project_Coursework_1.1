/**
 * Управление админ панелью
 */
class AdminManager {
    constructor() {
        this.currentPage = 'events';
    }

    async loadPage(page) {
        this.currentPage = page;
        const content = document.getElementById('adminContent');

        switch (page) {
            case 'events':
                await this.loadEventsPage();
                break;
            case 'games':
                await this.loadGamesPage();
                break;
            case 'categories':
                await this.loadCategoriesPage();
                break;
            case 'rooms':
                await this.loadRoomsPage();
                break;
            case 'users':
                await this.loadUsersPage();
                break;
            default:
                content.innerHTML = '<h2>Страница не найдена</h2>';
        }
    }

    async loadEventsPage() {
        await this.loadEventsList();
    }

    async loadEventsList() {
        const content = document.getElementById('adminContent');
        try {
            const events = await api.getEvents({ page: 0, size: 100 });
            const eventsList = events.content || [];

            // Загружаем игры и помещения для отображения
            const gamesMap = new Map();
            const roomsMap = new Map();

            try {
                const games = await api.getGames({ page: 0, size: 1000 });
                if (games.content) {
                    games.content.forEach(game => {
                        gamesMap.set(game.gameId, game.title);
                    });
                }
            } catch (error) {
                console.error('Error loading games:', error);
            }

            try {
                const rooms = await api.getRooms();
                if (Array.isArray(rooms)) {
                    rooms.forEach(room => {
                        roomsMap.set(room.roomId, room.name);
                    });
                }
            } catch (error) {
                console.error('Error loading rooms:', error);
            }

            content.innerHTML = `
                <div class="admin-content__header">
                    <h2 class="admin-content__title">Мероприятия</h2>
                    <button class="button" onclick="adminManager.openEventForm()">Добавить мероприятие</button>
                </div>
                <table class="table">
                    <thead>
                        <tr>
                            <th>Игра</th>
                            <th>Помещение</th>
                            <th>Дата начала</th>
                            <th>Дата окончания</th>
                            <th>Статус</th>
                            <th>Места</th>
                            <th>Действия</th>
                        </tr>
                    </thead>
                    <tbody>
                        ${eventsList.map(event => {
                            const gameTitle = gamesMap.get(event.gameId) || `Игра #${event.gameId.substring(0, 8)}`;
                            const roomName = roomsMap.get(event.roomId) || `Помещение #${event.roomId}`;
                            return `
                            <tr>
                                <td>${this.escapeHtml(gameTitle)}</td>
                                <td>${this.escapeHtml(roomName)}</td>
                                <td>${this.formatDate(event.startDate)}</td>
                                <td>${this.formatDate(event.endDate)}</td>
                                <td>${this.getStatusText(event.status)}</td>
                                <td>${event.availableSeats}</td>
                                <td>
                                    <button class="button button--small" onclick="adminManager.editEvent('${event.eventId}')">Редактировать</button>
                                    <button class="button button--small button--danger" onclick="adminManager.deleteEvent('${event.eventId}')">Удалить</button>
                                </td>
                            </tr>
                        `;
                        }).join('')}
                    </tbody>
                </table>
            `;
        } catch (error) {
            content.innerHTML = `<p>Ошибка загрузки: ${error.message}</p>`;
        }
    }

    async loadGamesPage() {
        const content = document.getElementById('adminContent');
        try {
            const games = await api.getGames({ page: 0, size: 100 });
            const gamesList = games.content || [];

            content.innerHTML = `
                <div class="admin-content__header">
                    <h2 class="admin-content__title">Игры</h2>
                    <button class="button" onclick="adminManager.openGameForm()">Добавить игру</button>
                </div>
                <table class="table">
                    <thead>
                        <tr>
                            <th>Название</th>
                            <th>Мин. игроков</th>
                            <th>Макс. игроков</th>
                            <th>Возраст</th>
                            <th>Действия</th>
                        </tr>
                    </thead>
                    <tbody>
                        ${gamesList.map(game => `
                            <tr>
                                <td>${this.escapeHtml(game.title)}</td>
                                <td>${game.minPlayers}</td>
                                <td>${game.maxPlayers}</td>
                                <td>${game.ageLimit || '-'}</td>
                                <td>
                                    <button class="button button--small" onclick="adminManager.editGame('${game.gameId}')">Редактировать</button>
                                    <button class="button button--small button--danger" onclick="adminManager.deleteGame('${game.gameId}')">Удалить</button>
                                </td>
                            </tr>
                        `).join('')}
                    </tbody>
                </table>
            `;
        } catch (error) {
            content.innerHTML = `<p>Ошибка загрузки: ${error.message}</p>`;
        }
    }

    async loadCategoriesPage() {
        const content = document.getElementById('adminContent');
        try {
            const categories = await api.getCategories();

            content.innerHTML = `
                <div class="admin-content__header">
                    <h2 class="admin-content__title">Категории</h2>
                    <button class="button" onclick="adminManager.openCategoryForm()">Добавить категорию</button>
                </div>
                <table class="table">
                    <thead>
                        <tr>
                            <th>Название</th>
                            <th>Описание</th>
                            <th>Действия</th>
                        </tr>
                    </thead>
                    <tbody>
                        ${categories.map(category => `
                            <tr>
                                <td>${this.escapeHtml(category.name)}</td>
                                <td>${this.escapeHtml(category.description || '-')}</td>
                                <td>
                                    <button class="button button--small" onclick="adminManager.editCategory('${category.gameCategoryId}')">Редактировать</button>
                                    <button class="button button--small button--danger" onclick="adminManager.deleteCategory('${category.gameCategoryId}')">Удалить</button>
                                </td>
                            </tr>
                        `).join('')}
                    </tbody>
                </table>
            `;
        } catch (error) {
            content.innerHTML = `<p>Ошибка загрузки: ${error.message}</p>`;
        }
    }

    async loadRoomsPage() {
        const content = document.getElementById('adminContent');
        try {
            const rooms = await api.getRooms();

            content.innerHTML = `
                <div class="admin-content__header">
                    <h2 class="admin-content__title">Помещения</h2>
                    <button class="button" onclick="adminManager.openRoomForm()">Добавить помещение</button>
                </div>
                <table class="table">
                    <thead>
                        <tr>
                            <th>Название</th>
                            <th>Вместимость</th>
                            <th>Описание</th>
                            <th>Действия</th>
                        </tr>
                    </thead>
                    <tbody>
                        ${rooms.map(room => `
                            <tr>
                                <td>${this.escapeHtml(room.name)}</td>
                                <td>${room.capacity}</td>
                                <td>${this.escapeHtml(room.description || '-')}</td>
                                <td>
                                    <button class="button button--small" onclick="adminManager.editRoom(${room.roomId})">Редактировать</button>
                                    <button class="button button--small button--danger" onclick="adminManager.deleteRoom(${room.roomId})">Удалить</button>
                                </td>
                            </tr>
                        `).join('')}
                    </tbody>
                </table>
            `;
        } catch (error) {
            content.innerHTML = `<p>Ошибка загрузки: ${error.message}</p>`;
        }
    }

    async loadUsersPage() {
        const content = document.getElementById('adminContent');
        try {
            const users = await api.getAllUsers();

            content.innerHTML = `
                <div class="admin-content__header">
                    <h2 class="admin-content__title">Пользователи</h2>
                </div>
                <table class="table">
                    <thead>
                        <tr>
                            <th>ФИО</th>
                            <th>Телефон</th>
                            <th>Дата рождения</th>
                            <th>Роль</th>
                        </tr>
                    </thead>
                    <tbody>
                        ${users.map(user => `
                            <tr>
                                <td>${this.escapeHtml(user.fullName)}</td>
                                <td>${this.escapeHtml(user.phoneNumber)}</td>
                                <td>${user.birthDate ? new Date(user.birthDate).toLocaleDateString('ru-RU') : '-'}</td>
                                <td>${this.escapeHtml(user.role)}</td>
                            </tr>
                        `).join('')}
                    </tbody>
                </table>
            `;
        } catch (error) {
            content.innerHTML = `<p>Ошибка загрузки: ${error.message}</p>`;
        }
    }

    // Методы для работы с событиями
    async editEvent(id) {
        await AdminForms.openEventForm(id);
    }

    async deleteEvent(id) {
        if (!confirm('Вы уверены, что хотите удалить это мероприятие?')) return;
        try {
            await api.deleteEvent(id);
            await this.loadEventsList();
        } catch (error) {
            alert(error.message || 'Ошибка удаления');
        }
    }

    // Методы для работы с играми
    editGame(id) {
        AdminForms.openGameForm(id);
    }

    async deleteGame(id) {
        if (!confirm('Вы уверены, что хотите удалить эту игру?')) return;
        try {
            await api.deleteGame(id);
            await this.loadGamesPage();
        } catch (error) {
            alert(error.message || 'Ошибка удаления');
        }
    }

    // Методы для работы с категориями
    editCategory(id) {
        AdminForms.openCategoryForm(id);
    }

    async deleteCategory(id) {
        if (!confirm('Вы уверены, что хотите удалить эту категорию?')) return;
        try {
            await api.deleteCategory(id);
            await this.loadCategoriesPage();
        } catch (error) {
            alert(error.message || 'Ошибка удаления');
        }
    }

    // Методы для работы с помещениями
    editRoom(id) {
        AdminForms.openRoomForm(id);
    }

    async deleteRoom(id) {
        if (!confirm('Вы уверены, что хотите удалить это помещение?')) return;
        try {
            await api.deleteRoom(id);
            await this.loadRoomsPage();
        } catch (error) {
            alert(error.message || 'Ошибка удаления');
        }
    }

    // Вспомогательные методы
    formatDate(dateString) {
        const date = new Date(dateString);
        return date.toLocaleString('ru-RU');
    }

    getStatusText(status) {
        const statusMap = {
            'OPEN': 'Открыто',
            'CLOSED': 'Закрыто',
            'CANCELLED': 'Отменено'
        };
        return statusMap[status] || status;
    }

    escapeHtml(text) {
        const div = document.createElement('div');
        div.textContent = text;
        return div.innerHTML;
    }

    openEventForm() {
        AdminForms.openEventForm();
    }

    openGameForm() {
        AdminForms.openGameForm();
    }

    openCategoryForm() {
        AdminForms.openCategoryForm();
    }

    openRoomForm() {
        AdminForms.openRoomForm();
    }
}

const adminManager = new AdminManager();

