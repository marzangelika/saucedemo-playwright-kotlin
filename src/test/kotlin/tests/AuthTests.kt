package tests

import base.BaseTest
import data.ErrorMessages
import data.Pages
import data.Users
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import pages.LoginPage
import pages.MenuPage
import org.junit.jupiter.api.Assertions.*

class AuthTests : BaseTest() {

    private lateinit var loginPage: LoginPage
    private lateinit var menuPage: MenuPage

    @BeforeEach
    fun setUp() {
        loginPage = LoginPage(page)
        menuPage = MenuPage(page)
        loginPage.navigate()
    }

    @Test
    fun successfulLogin() {
        loginPage.loginAs(Users.STANDARD_USERNAME, Users.PASSWORD)

        assertTrue(page.url().contains(Pages.INVENTORY))
    }

    @Test
    fun loginWithLockedUser() {
        loginPage.loginAs(Users.LOCKED_USERNAME, Users.PASSWORD)

        assertEquals(ErrorMessages.USER_LOCKED, loginPage.getErrorMessage())
    }

    @Test
    fun loginWithWrongPassword() {
        loginPage.loginAs(Users.STANDARD_USERNAME, Users.INVALID_PASSWORD)

        assertEquals(ErrorMessages.CREDENTIALS_MISMATCH, loginPage.getErrorMessage())
    }

    @Test
    fun loginWithEmptyFields() {
        loginPage.clickLogin()

        assertEquals(ErrorMessages.USERNAME_REQUIRED, loginPage.getErrorMessage())
    }

    @Test
    fun loginWithEmptyPassword() {
        loginPage.fillUsername(Users.STANDARD_USERNAME)
        loginPage.clickLogin()

        assertEquals(ErrorMessages.PASSWORD_REQUIRED, loginPage.getErrorMessage())
    }

    @Test
    fun successfulLogout() {
        loginPage.loginAs(Users.STANDARD_USERNAME, Users.PASSWORD)
        menuPage.logout()

        assertEquals(Pages.LOGIN_URL, page.url())
    }

    @Test
    fun cannotAccessInventoryAfterLogout() {
        loginPage.loginAs(Users.STANDARD_USERNAME, Users.PASSWORD)
        menuPage.logout()
        page.navigate(Pages.BASE_URL + Pages.INVENTORY)

        assertEquals(Pages.LOGIN_URL, page.url())
    }
}
