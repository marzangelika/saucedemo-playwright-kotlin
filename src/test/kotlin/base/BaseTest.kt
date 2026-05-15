package base

import com.microsoft.playwright.*
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach

abstract class BaseTest {
    protected lateinit var page: Page
    private lateinit var browser: Browser
    private lateinit var context: BrowserContext
    private lateinit var playwright: Playwright

    @BeforeEach
    fun setup() {
        playwright = Playwright.create()
        val headless = System.getenv("HEADLESS")?.toBoolean() ?: true

        browser = playwright.chromium().launch(
            BrowserType.LaunchOptions()
                .setHeadless(headless)
        )

        context = browser.newContext()
        page = context.newPage()
    }

    @AfterEach
    fun teardown() {
        page.close()
        context.close()
        browser.close()
        playwright.close()
    }
}
