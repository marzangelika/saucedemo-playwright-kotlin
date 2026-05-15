package tests

import base.BaseTest
import data.ErrorMessages
import data.SuccessMessages
import data.TestData
import data.Users
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import pages.LoginPage
import pages.ProductsPage
import pages.CartPage
import pages.CheckoutPage
import org.junit.jupiter.api.Assertions.*

class CheckoutTests : BaseTest() {

    private lateinit var loginPage: LoginPage
    private lateinit var productsPage: ProductsPage
    private lateinit var cartPage: CartPage
    private lateinit var checkoutPage: CheckoutPage

    @BeforeEach
    fun setUp() {
        loginPage = LoginPage(page)
        productsPage = ProductsPage(page)
        cartPage = CartPage(page)
        checkoutPage = CheckoutPage(page)

        loginPage.navigate()
        loginPage.loginAs(Users.STANDARD_USERNAME, Users.PASSWORD)
    }

    @Test
    fun completeFullCheckoutFlow() {
        productsPage.addFirstItemToCart()
        productsPage.openCart()
        cartPage.proceedToCheckout()
        checkoutPage.fillInfo(TestData.FIRST_NAME, TestData.LAST_NAME, TestData.POSTAL_CODE)
        checkoutPage.clickContinue()
        checkoutPage.clickFinish()

        assertEquals(SuccessMessages.ORDER_CONFIRMATION, checkoutPage.getConfirmationHeader())
    }

    @Test
    fun checkoutRequiresFirstName() {
        productsPage.addFirstItemToCart()
        productsPage.openCart()
        cartPage.proceedToCheckout()
        checkoutPage.fillInfo("", TestData.LAST_NAME, TestData.POSTAL_CODE)
        checkoutPage.clickContinue()

        assertEquals(ErrorMessages.FIRST_NAME_REQUIRED, checkoutPage.getErrorMessage())
    }

    @Test
    fun cartContainsAddedItem() {
        val itemName = productsPage.getFirstItemName()
        productsPage.addFirstItemToCart()
        productsPage.openCart()

        assertEquals(listOf(itemName), cartPage.getItemNames())
    }
}
