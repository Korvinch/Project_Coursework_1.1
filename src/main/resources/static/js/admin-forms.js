/**
 * Формы для админ панели
 */
class AdminForms {
    static async openEventForm(eventId = null) {
        const event = eventId ? await api.getEvent(eventId) : null;
        const [games, rooms] = await Promise.all([
            api.getGames({ page: 0, size: 1000 }),
            api.getRooms()
        ]);

        const modal = this.createModal('Мероприятие', `
            <form id="eventForm" class="admin-form">
                <div class="admin-form__field">
                    <label class="input__label" for="eventGameId">Игра *</label>
                    <select class="select" id="eventGameId" required>
                        <option value="">Выберите игру</option>
                        ${games.content?.map(g => 
                            `<option value="${g.gameId}" ${event?.gameId === g.gameId ? 'selected' : ''}>${this.escapeHtml(g.title)}</option>`
                        ).join('')}
                    </select>
                </div>
                <div class="admin-form__field">
                    <label class="input__label" for="eventRoomId">Помещение *</label>
                    <select class="select" id="eventRoomId" required>
                        <option value="">Выберите помещение</option>
                        ${rooms.map(r => 
                            `<option value="${r.roomId}" ${event?.roomId === r.roomId ? 'selected' : ''}>${this.escapeHtml(r.name)}</option>`
                        ).join('')}
                    </select>
                </div>
                <div class="admin-form__field">
                    <label class="input__label" for="eventStartDate">Дата начала *</label>
                    <input type="datetime-local" class="input" id="eventStartDate" 
                           value="${event ? this.formatDateTimeLocal(event.startDate) : ''}" required>
                </div>
                <div class="admin-form__field">
                    <label class="input__label" for="eventEndDate">Дата окончания *</label>
                    <input type="datetime-local" class="input" id="eventEndDate" 
                           value="${event ? this.formatDateTimeLocal(event.endDate) : ''}" required>
                </div>
                <div class="admin-form__field">
                    <label class="input__label" for="eventAvailableSeats">Доступно мест *</label>
                    <input type="number" class="input" id="eventAvailableSeats" 
                           value="${event?.availableSeats || ''}" min="1" required>
                </div>
                <div class="admin-form__field">
                    <label class="input__label" for="eventStatus">Статус *</label>
                    <select class="select" id="eventStatus" required>
                        <option value="OPEN" ${event?.status === 'OPEN' ? 'selected' : ''}>Открыто</option>
                        <option value="CLOSED" ${event?.status === 'CLOSED' ? 'selected' : ''}>Закрыто</option>
                        <option value="CANCELLED" ${event?.status === 'CANCELLED' ? 'selected' : ''}>Отменено</option>
                    </select>
                </div>
            </form>
        `, async () => {
            const form = document.getElementById('eventForm');
            if (!form.checkValidity()) {
                form.reportValidity();
                return;
            }

            const formData = {
                gameId: document.getElementById('eventGameId').value,
                roomId: parseInt(document.getElementById('eventRoomId').value),
                startDate: new Date(document.getElementById('eventStartDate').value).toISOString(),
                endDate: new Date(document.getElementById('eventEndDate').value).toISOString(),
                availableSeats: parseInt(document.getElementById('eventAvailableSeats').value),
                status: document.getElementById('eventStatus').value
            };

            try {
                if (eventId) {
                    await api.updateEvent(eventId, formData);
                } else {
                    await api.createEvent(formData);
                }
                this.closeModal();
                await adminManager.loadEventsList();
            } catch (error) {
                alert(error.message || 'Ошибка сохранения');
            }
        });
    }

    static async openGameForm(gameId = null) {
        const game = gameId ? await api.getGame(gameId) : null;
        const categories = await api.getCategories();

        const modal = this.createModal('Игра', `
            <form id="gameForm" class="admin-form">
                <div class="admin-form__field">
                    <label class="input__label" for="gameTitle">Название *</label>
                    <input type="text" class="input" id="gameTitle" 
                           value="${game ? this.escapeHtml(game.title) : ''}" required>
                </div>
                <div class="admin-form__field">
                    <label class="input__label" for="gameDescription">Описание</label>
                    <textarea class="textarea" id="gameDescription">${game ? this.escapeHtml(game.description || '') : ''}</textarea>
                </div>
                <div class="admin-form__field">
                    <label class="input__label" for="gameMinPlayers">Мин. игроков *</label>
                    <input type="number" class="input" id="gameMinPlayers" 
                           value="${game?.minPlayers || ''}" min="1" required>
                </div>
                <div class="admin-form__field">
                    <label class="input__label" for="gameMaxPlayers">Макс. игроков *</label>
                    <input type="number" class="input" id="gameMaxPlayers" 
                           value="${game?.maxPlayers || ''}" min="1" required>
                </div>
                <div class="admin-form__field">
                    <label class="input__label" for="gameAgeLimit">Возрастной лимит</label>
                    <input type="number" class="input" id="gameAgeLimit" 
                           value="${game?.ageLimit || ''}" min="0">
                </div>
                <div class="admin-form__field">
                    <label class="input__label" for="gameCategories">Категории</label>
                    <select class="select" id="gameCategories" multiple style="min-height: 100px;">
                        ${categories.map(c => 
                            `<option value="${c.gameCategoryId}" ${game?.categories?.some(gc => gc.gameCategoryId === c.gameCategoryId) ? 'selected' : ''}>${this.escapeHtml(c.name)}</option>`
                        ).join('')}
                    </select>
                    <small style="color: var(--text-light); font-size: 12px;">Удерживайте Ctrl для выбора нескольких категорий</small>
                </div>
            </form>
        `, async () => {
            const form = document.getElementById('gameForm');
            if (!form.checkValidity()) {
                form.reportValidity();
                return;
            }

            const formData = {
                title: document.getElementById('gameTitle').value,
                description: document.getElementById('gameDescription').value || null,
                minPlayers: parseInt(document.getElementById('gameMinPlayers').value),
                maxPlayers: parseInt(document.getElementById('gameMaxPlayers').value),
                ageLimit: document.getElementById('gameAgeLimit').value ? parseInt(document.getElementById('gameAgeLimit').value) : null,
                categoryIds: Array.from(document.getElementById('gameCategories').selectedOptions).map(o => o.value)
            };

            try {
                if (gameId) {
                    await api.updateGame(gameId, formData);
                } else {
                    await api.createGame(formData);
                }
                this.closeModal();
                await adminManager.loadGamesPage();
            } catch (error) {
                alert(error.message || 'Ошибка сохранения');
            }
        });
    }

    static async openCategoryForm(categoryId = null) {
        const category = categoryId ? await api.getCategory(categoryId) : null;

        const modal = this.createModal('Категория', `
            <form id="categoryForm" class="admin-form">
                <div class="admin-form__field">
                    <label class="input__label" for="categoryName">Название *</label>
                    <input type="text" class="input" id="categoryName" 
                           value="${category ? this.escapeHtml(category.name) : ''}" required>
                </div>
                <div class="admin-form__field">
                    <label class="input__label" for="categoryDescription">Описание</label>
                    <textarea class="textarea" id="categoryDescription">${category ? this.escapeHtml(category.description || '') : ''}</textarea>
                </div>
            </form>
        `, async () => {
            const form = document.getElementById('categoryForm');
            if (!form.checkValidity()) {
                form.reportValidity();
                return;
            }

            const formData = {
                name: document.getElementById('categoryName').value,
                description: document.getElementById('categoryDescription').value || null
            };

            try {
                if (categoryId) {
                    await api.updateCategory(categoryId, formData);
                } else {
                    await api.createCategory(formData);
                }
                this.closeModal();
                await adminManager.loadCategoriesPage();
            } catch (error) {
                alert(error.message || 'Ошибка сохранения');
            }
        });
    }

    static async openRoomForm(roomId = null) {
        const room = roomId ? await api.getRoom(roomId) : null;

        const modal = this.createModal('Помещение', `
            <form id="roomForm" class="admin-form">
                <div class="admin-form__field">
                    <label class="input__label" for="roomName">Название *</label>
                    <input type="text" class="input" id="roomName" 
                           value="${room ? this.escapeHtml(room.name) : ''}" required>
                </div>
                <div class="admin-form__field">
                    <label class="input__label" for="roomCapacity">Вместимость *</label>
                    <input type="number" class="input" id="roomCapacity" 
                           value="${room?.capacity || ''}" min="1" required>
                </div>
                <div class="admin-form__field">
                    <label class="input__label" for="roomDescription">Описание</label>
                    <textarea class="textarea" id="roomDescription">${room ? this.escapeHtml(room.description || '') : ''}</textarea>
                </div>
            </form>
        `, async () => {
            const form = document.getElementById('roomForm');
            if (!form.checkValidity()) {
                form.reportValidity();
                return;
            }

            const formData = {
                name: document.getElementById('roomName').value,
                capacity: parseInt(document.getElementById('roomCapacity').value),
                description: document.getElementById('roomDescription').value || null
            };

            try {
                if (roomId) {
                    await api.updateRoom(roomId, formData);
                } else {
                    await api.createRoom(formData);
                }
                this.closeModal();
                await adminManager.loadRoomsPage();
            } catch (error) {
                alert(error.message || 'Ошибка сохранения');
            }
        });
    }

    static createModal(title, content, onSave) {
        const modal = document.createElement('div');
        modal.className = 'modal modal--open';
        modal.innerHTML = `
            <div class="modal__content">
                <div class="modal__header">
                    <h3 class="modal__title">${title}</h3>
                    <button class="modal__close" onclick="AdminForms.closeModal()">&times;</button>
                </div>
                <div class="modal__body">
                    ${content}
                </div>
                <div class="modal__footer">
                    <button class="button button--outline" onclick="AdminForms.closeModal()">Отмена</button>
                    <button class="button" onclick="AdminForms.saveForm()">Сохранить</button>
                </div>
            </div>
        `;
        document.body.appendChild(modal);
        modal.onSave = onSave;
        
        // Закрытие при клике вне модального окна
        modal.addEventListener('click', (e) => {
            if (e.target === modal) {
                this.closeModal();
            }
        });
        
        return modal;
    }

    static closeModal() {
        const modal = document.querySelector('.modal--open');
        if (modal) {
            modal.remove();
        }
    }

    static saveForm() {
        const modal = document.querySelector('.modal--open');
        if (modal && modal.onSave) {
            modal.onSave();
        }
    }

    static formatDateTimeLocal(dateString) {
        const date = new Date(dateString);
        const year = date.getFullYear();
        const month = String(date.getMonth() + 1).padStart(2, '0');
        const day = String(date.getDate()).padStart(2, '0');
        const hours = String(date.getHours()).padStart(2, '0');
        const minutes = String(date.getMinutes()).padStart(2, '0');
        return `${year}-${month}-${day}T${hours}:${minutes}`;
    }

    static escapeHtml(text) {
        const div = document.createElement('div');
        div.textContent = text;
        return div.innerHTML;
    }
}

