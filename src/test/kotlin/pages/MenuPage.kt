package pages

import com.microsoft.playwright.Page

class MenuPage(private val page: Page) {

    private val burgerButton = "#react-burger-menu-btn"
    private val logoutLink = "#logout_sidebar_link"

    private fun open() {
        page.click(burgerButton)
    }

    fun logout() {
        open()
        page.click(logoutLink)
    }
}
