package pages

import com.microsoft.playwright.Page

class CartPage(private val page: Page) {

    private val cartItemNames = ".inventory_item_name"
    private val checkoutButton = "#checkout"

    fun getItemNames(): List<String> {
        return page.locator(cartItemNames).allTextContents()
    }

    fun proceedToCheckout() {
        page.click(checkoutButton)
    }
}
