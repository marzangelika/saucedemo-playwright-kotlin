package pages

import com.microsoft.playwright.Page

class CheckoutPage(private val page: Page) {

    private val firstNameInput = "#first-name"
    private val lastNameInput = "#last-name"
    private val postalCodeInput = "#postal-code"
    private val continueButton = "#continue"
    private val finishButton = "#finish"
    private val confirmationHeader = ".complete-header"
    private val errorMessage = "[data-test='error']"

    fun fillInfo(firstName: String, lastName: String, zip: String) {
        page.fill(firstNameInput, firstName)
        page.fill(lastNameInput, lastName)
        page.fill(postalCodeInput, zip)
    }

    fun clickContinue() {
        page.click(continueButton)
    }

    fun clickFinish() {
        page.click(finishButton)
    }

    fun getConfirmationHeader(): String {
        return page.textContent(confirmationHeader) ?: ""
    }

    fun getErrorMessage(): String {
        return page.textContent(errorMessage) ?: ""
    }
}
