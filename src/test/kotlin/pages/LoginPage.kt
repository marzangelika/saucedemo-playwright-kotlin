package pages

import data.Pages
import com.microsoft.playwright.Page

class LoginPage(private val page: Page) {

    private val usernameInput = "#user-name"
    private val passwordInput = "#password"
    private val loginButton = "#login-button"
    private val errorMessage = "[data-test='error']"

    fun navigate() {
        page.navigate(Pages.BASE_URL)
    }

    fun fillUsername(username: String) {
        page.fill(usernameInput, username)
    }

    private fun fillPassword(password: String) {
        page.fill(passwordInput, password)
    }

    fun clickLogin() {
        page.click(loginButton)
    }

    fun getErrorMessage(): String {
        return page.textContent(errorMessage) ?: ""
    }

    fun loginAs(username: String, password: String) {
        fillUsername(username)
        fillPassword(password)
        clickLogin()
    }
}
