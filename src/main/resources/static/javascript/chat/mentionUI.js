/**
 * Handles mention-related UI interactions
 */

export class MentionUI {

    constructor() {
        this.bellWithDot = this.#getElement("bell-with-dot");
        this.bellNoDot= this.#getElement("bell-no-dot");
        this.noNotifsMessageMenu = this.#getElement("no-notifs-message-menu")
        this.noNotifsMessageDropdown = this.#getElement("no-notifs-message-dropdown")
        this.navbarDot = this.#getElement("navbar-dot")
        this.sideBarDot = this.#getElement("sidebar-dot")
    }

    /**
     * Add a red dot to signal a new notification when there is a new notification
     */
    addNotificationDot() {
        this.bellWithDot.classList.remove("d-none");
        this.bellNoDot.classList.add("d-none");
        this.noNotifsMessageMenu.classList.add("d-none");
        this.noNotifsMessageDropdown.classList.add("d-none");
        this.navbarDot.classList.remove("d-none");
        this.sideBarDot.classList.remove("d-none");
    }

    /**
     * Remove red dot when there are no new notifications
     */
    removeNotificationDot() {
        this.bellWithDot.classList.add("d-none");
        this.bellNoDot.classList.remove("d-none");
        this.noNotifsMessageMenu.classList.remove("d-none");
        this.noNotifsMessageDropdown.classList.remove("d-none");
        this.navbarDot.classList.add("d-none");
    }

    /**
     * Safely retrieves a DOM element by ID.
     *
     * @private
     * @param {string} id - The ID of the element to retrieve.
     * @returns {HTMLElement|null} The found element, or null if not found.
     */
    #getElement(id) {
        const element = document.getElementById(id);
        if (!element) {
            console.error(`Element with ID ${id} not found`);
        }
        return element;
    }
}
