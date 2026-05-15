package tests

import base.BaseTest
import data.Pages
import data.TestData
import data.Users
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import pages.LoginPage
import pages.ProductsPage
import org.junit.jupiter.api.Assertions.*

class ProductTests : BaseTest() {

    private lateinit var loginPage: LoginPage
    private lateinit var productsPage: ProductsPage

    @BeforeEach
    fun setUp() {
        loginPage = LoginPage(page)
        productsPage = ProductsPage(page)

        loginPage.navigate()
        loginPage.loginAs(Users.STANDARD_USERNAME, Users.PASSWORD)
    }

    @Test
    fun productsPageLoads() {
        assertEquals(Pages.PRODUCTS_TITLE, productsPage.getPageTitle())
    }

    @Test
    fun addItemToCart() {
        productsPage.addFirstItemToCart()

        assertEquals(1, productsPage.getCartCount())
    }

    @Test
    fun addingTwoItemsShowsCorrectBadgeCount() {
        productsPage.addItemToCartAt(0)
        productsPage.addItemToCartAt(1)

        assertEquals(2, productsPage.getCartCount())
    }

    @Test
    fun removingItemHidesCartBadge() {
        productsPage.addFirstItemToCart()
        productsPage.removeFirstItemFromCart()

        assertEquals(0, productsPage.getCartCount())
    }

    @Test
    fun sortProductsAtoZ() {
        productsPage.sortBy(TestData.Sort.NAME_A_TO_Z)

        val allNames = productsPage.getAllItemNames()
        assertEquals(allNames.sorted(), allNames)
    }

    @Test
    fun sortProductsZtoA() {
        productsPage.sortBy(TestData.Sort.NAME_Z_TO_A)

        val allNames = productsPage.getAllItemNames()
        assertEquals(allNames.sortedDescending(), allNames)
    }

    @Test
    fun sortProductsByPriceLowToHigh() {
        productsPage.sortBy(TestData.Sort.PRICE_LOW_TO_HIGH)

        val prices = productsPage.getAllItemPrices()
        assertEquals(prices.sorted(), prices)
    }

    @Test
    fun sortProductsByPriceHighToLow() {
        productsPage.sortBy(TestData.Sort.PRICE_HIGH_TO_LOW)

        val prices = productsPage.getAllItemPrices()
        assertEquals(prices.sortedDescending(), prices)
    }
}
