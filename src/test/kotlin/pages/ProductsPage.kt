package pages

import com.microsoft.playwright.Page

class ProductsPage(private val page: Page) {

    private val pageTitle = ".title"
    private val sortDropdown = ".product_sort_container"
    private val inventoryItems = ".inventory_item"
    private val inventoryItemNames = ".inventory_item_name"
    private val inventoryItemPrices = ".inventory_item_price"
    private val cartBadge = ".shopping_cart_badge"
    private val cartLink = ".shopping_cart_link"

    fun getPageTitle(): String {
        return page.textContent(pageTitle) ?: ""
    }

    fun sortBy(option: String) {
        page.selectOption(sortDropdown, option)
    }

    fun addFirstItemToCart() = addItemToCartAt(0)

    fun addItemToCartAt(index: Int) {
        page.locator(inventoryItems).nth(index).locator("button[id^='add-to-cart']").click()
    }

    fun removeFirstItemFromCart() {
        page.locator(inventoryItems).first().locator("button[id^='remove']").click()
    }

    fun getFirstItemName(): String {
        return page.locator(inventoryItemNames).first().textContent() ?: ""
    }

    fun getAllItemNames(): List<String> {
        return page.locator(inventoryItemNames).allTextContents()
    }

    fun getAllItemPrices(): List<Double> {
        return page.locator(inventoryItemPrices)
            .allTextContents()
            .map { it.removePrefix("$").toDouble() }
    }

    fun getCartCount(): Int {
        val badge = page.locator(cartBadge)
        return if (badge.count() > 0) badge.textContent()?.toIntOrNull() ?: 0 else 0
    }

    fun openCart() {
        page.click(cartLink)
    }
}
