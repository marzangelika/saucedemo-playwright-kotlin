# Claude.md - Project Development Guidelines

## Project Overview
Playwright + Kotlin E2E test automation framework for SauceDemo using Page Object Model pattern.

---

## Architecture Principles

### 1. Directory Structure
```
kotlin/
├── base/       → Infrastructure only (BaseTest)
├── data/       → Constants only (Pages, Users, Messages, TestData)
├── pages/      → Page Objects only (interactions, selectors)
└── tests/      → Test files only (assertions, flows)
```

**Separation of Concerns:**
- ✅ `base/` - Browser lifecycle, test infrastructure
- ✅ `data/` - All constants (zero logic)
- ✅ `pages/` - Page interactions (zero assertions)
- ✅ `tests/` - Assertions and test flows (zero selectors)

### 2. Naming Conventions

**Constants:**
- ❌ `Routes` - backend term (Spring, Express routing)
- ✅ `Pages` - frontend/E2E term (browser pages)
- ✅ `ErrorMessages` - user-facing error text constants

**Files:**
- Page Objects: `LoginPage.kt`, `ProductsPage.kt`
- Tests: `AuthTests.kt`, `ProductTests.kt`
- Constants: `Pages.kt`, `Users.kt`, `Messages.kt`, `TestData.kt`

---

## Page Object Model (POM) Rules

### Page Class Template
```kotlin
package pages

import data.Pages
import com.microsoft.playwright.Page

class ExamplePage(private val page: Page) {

    // Selectors (private)
    private val selector = "#example"

    // Actions (public)
    fun doSomething(): String {
        return page.textContent(selector) ?: ""
    }
}
```

### POM Do's ✅
- Selectors ONLY in Page classes (private)
- Use ID selectors when available: `#user-name`
- Use data-test attributes: `[data-test='error']`
- Fall back to CSS classes: `.inventory_item`
- Return data from methods (String, Int, List<String>)
- Use Playwright auto-wait (fill, click, textContent)

### POM Don'ts ❌
- ❌ NEVER put selectors in test files
- ❌ NEVER use Thread.sleep() - only Playwright auto-wait
- ❌ NEVER put assertions in Page classes
- ❌ NEVER use XPath (brittle and slow)

### Example Violations
```kotlin
// ❌ BAD - selector in test
@Test
fun test() {
    page.click("#login-button")  // WRONG!
}

// ✅ GOOD - selector in Page Object
class LoginPage(private val page: Page) {
    private val loginButton = "#login-button"
    fun clickLogin() { page.click(loginButton) }
}
```

---

## Test Writing Principles

### 1. Setup Pattern
```kotlin
class SomeTests : BaseTest() {

    private lateinit var somePage: SomePage

    @BeforeEach
    fun setUp() {
        somePage = SomePage(page)
        // Common setup for all tests
    }

    @Test
    fun testName() {
        // Test body
    }
}
```

**Rules:**
- Use `@BeforeEach` for per-test setup (NOT `@BeforeAll`)
- Initialize Page Objects in setUp()
- Each test gets fresh browser instance (isolation)

### 2. Clean Test Bodies

**❌ BAD - unnecessary variables:**
```kotlin
@Test
fun test() {
    loginPage.loginAs("user", "pass")

    val errorMessage = loginPage.getErrorMessage()  // ❌ unnecessary
    assertEquals(ErrorMessages.USER_LOCKED, errorMessage)
}
```

**✅ GOOD - direct assertions:**
```kotlin
@Test
fun test() {
    loginPage.loginAs("user", "pass")

    assertEquals(ErrorMessages.USER_LOCKED, loginPage.getErrorMessage())
}
```

### 3. Assertion Patterns

**❌ BAD - partial match:**
```kotlin
assertTrue(errorMessage.contains("locked"))  // weak
```

**✅ GOOD - exact match:**
```kotlin
assertEquals(ErrorMessages.USER_LOCKED, loginPage.getErrorMessage())
```

**Why?**
- Catches unintended message changes
- More precise validation
- Tests what user actually sees

### 4. Avoid Redundant Assertions

**❌ BAD - double check:**
```kotlin
assertTrue(errorMessage.isNotEmpty())       // ❌ unnecessary
assertTrue(errorMessage.contains("error"))   // this is enough
```

**✅ GOOD - single assertion:**
```kotlin
assertEquals(ErrorMessages.SOME_ERROR, errorMessage)
```

---

## Constants Management

### data/ package structure — 4 files grouped by domain

| File | Contents |
|---|---|
| `Pages.kt` | URLs and page titles |
| `Users.kt` | Test user credentials |
| `Messages.kt` | All UI text: `ErrorMessages` + `SuccessMessages` |
| `TestData.kt` | Form data + sort options (`TestData.Sort`) |

**Grouping rule:** one file = one domain, not one file = one data type.

### Pages.kt
```kotlin
object Pages {
    const val BASE_URL = "https://www.saucedemo.com"
    const val LOGIN_URL = "https://www.saucedemo.com/"
    const val INVENTORY = "/inventory.html"
    const val PRODUCTS_TITLE = "Products"
}
```

### Users.kt
```kotlin
object Users {
    const val STANDARD_USERNAME = "standard_user"
    const val LOCKED_USERNAME = "locked_out_user"
    const val PASSWORD = "secret_sauce"
}
```

SauceDemo credentials are public (shown on the homepage) — store them as constants, not env variables.

### Messages.kt — two objects in one file
```kotlin
object ErrorMessages {
    const val USERNAME_REQUIRED = "Epic sadface: Username is required"
    const val USER_LOCKED = "Epic sadface: Sorry, this user has been locked out."
    // ...
}

object SuccessMessages {
    const val ORDER_CONFIRMATION = "Thank you for your order!"
}
```

**Rule:** errors and confirmations are separate objects but the same file — both are UI text.

### TestData.kt — form inputs + sort options
```kotlin
object TestData {
    const val FIRST_NAME = "John"
    const val LAST_NAME = "Doe"
    const val POSTAL_CODE = "12345"
    const val INVALID_PASSWORD = "wrong_password"

    object Sort {
        const val NAME_A_TO_Z = "az"
        const val NAME_Z_TO_A = "za"
        const val PRICE_LOW_TO_HIGH = "lohi"
        const val PRICE_HIGH_TO_LOW = "hilo"
    }
}
```

**General rules:**
- Store FULL error message text (not partial)
- One constant per unique message
- Use in tests with assertEquals (not contains)
- Never hardcode strings in tests — every literal belongs in `data/`

**Note on "Epic sadface:"**
- SauceDemo uses `Epic sadface:` with a **colon** (not emoticon `:(`),
- All error messages verified against actual application output
- Tests use exact text matching - any deviation causes test failure

---

## Browser Configuration

### BaseTest.kt
```kotlin
@BeforeEach
fun setup() {
    playwright = Playwright.create()
    val headless = System.getenv("HEADLESS")?.toBoolean() ?: true
    val slowMo = System.getenv("SLOW_MO")?.toDouble() ?: 0.0

    browser = playwright.chromium().launch(
        BrowserType.LaunchOptions()
            .setHeadless(headless)
            .setSlowMo(slowMo)
    )

    context = browser.newContext()
    page = context.newPage()
}
```

**Env variables:**
- `HEADLESS=false` — run browser in headed mode
- Default: headless=true (full speed in CI)

**Why @BeforeEach not @BeforeAll?**
- ✅ Test isolation (each test = fresh browser)
- ✅ No cookie/localStorage pollution
- ✅ Tests can run in any order
- ✅ Parallel execution possible (future)
- ❌ Trade-off: ~1-2s overhead per test (acceptable)

---

## Code Style Guidelines

### 0. Language
- All code, comments, variable names, and test names must be written in **English**
- No Polish (or any other language) in source files

### 1. Remove Boilerplate
**❌ BAD - repetitive:**
```kotlin
@Test
fun test1() {
    val loginPage = LoginPage(page)
    loginPage.navigate()
    loginPage.loginAs(...)
}

@Test
fun test2() {
    val loginPage = LoginPage(page)  // duplicated
    loginPage.navigate()              // duplicated
    loginPage.loginAs(...)
}
```

**✅ GOOD - DRY:**
```kotlin
private lateinit var loginPage: LoginPage

@BeforeEach
fun setUp() {
    loginPage = LoginPage(page)
    loginPage.navigate()
}

@Test
fun test1() {
    loginPage.loginAs(...)
}
```

### 2. Minimal Line Count
Each test should be **2-3 lines** maximum (excluding comments):
```kotlin
@Test
fun loginWithLockedUser() {
    loginPage.loginAs("locked_out_user", "secret_sauce")
    assertEquals(ErrorMessages.USER_LOCKED, loginPage.getErrorMessage())
}
```

### 3. No Unnecessary Comments
**❌ BAD:**
```kotlin
// Verify exact error message  ❌ unnecessary comment
assertEquals(ErrorMessages.USER_LOCKED, loginPage.getErrorMessage())
```

**✅ GOOD:**
```kotlin
assertEquals(ErrorMessages.USER_LOCKED, loginPage.getErrorMessage())
```

Comment only if logic is non-obvious.

---

## Testing Strategy

### Test Isolation
- Each test runs independently
- No shared state between tests
- Tests can run in any order
- Fresh browser per test (@BeforeEach)

### Test Coverage Goals
- **Auth**: Login success, failures (locked, wrong password), empty fields, logout, session invalidation
- **Products**: Page load, all 4 sort options (A-Z, Z-A, price low/high), cart badge (add, add multiple, remove)
- **Checkout**: Full flow, form validation, cart contents verification

### Running Tests
```bash
# All tests
./gradlew test

# Specific suite
./gradlew test --tests "tests.AuthTests"

# Headed mode (visible browser)
HEADLESS=false ./gradlew test

# Single test
./gradlew test --tests "tests.AuthTests.successfulLogin"
```

---

## Common Mistakes to Avoid

### 1. Selectors in Tests
```kotlin
// ❌ WRONG
@Test
fun test() {
    page.click("#login-button")  // selector in test — wrong!
}

// ✅ CORRECT
@Test
fun test() {
    loginPage.clickLogin()  // selector stays in LoginPage
}
```

### 2. Hardcoded Strings
```kotlin
// ❌ WRONG
assertTrue(page.url().contains("/inventory.html"))
loginPage.loginAs("standard_user", "secret_sauce")

// ✅ CORRECT
assertTrue(page.url().contains(Pages.INVENTORY))
loginPage.loginAs(Users.STANDARD_USERNAME, Users.PASSWORD)
```
Dotyczy wszystkiego: URL-e, credentials, dane formularzy, teksty UI.

### 3. Partial Assertions
```kotlin
// ❌ WRONG
assertTrue(error.contains("required"))

// ✅ CORRECT
assertEquals(ErrorMessages.USERNAME_REQUIRED, error)
```

### 4. Weak Sort Assertion — verify the full list
```kotlin
// ❌ WRONG — checks only first and last element
assertTrue(allNames.first() > allNames.last())

// ✅ CORRECT — verifies entire list
assertEquals(allNames.sortedDescending(), allNames)
```

### 5. Intermediate Variables
```kotlin
// ❌ WRONG
val title = productsPage.getPageTitle()
assertEquals("Products", title)

// ✅ CORRECT
assertEquals(Pages.PRODUCTS_TITLE, productsPage.getPageTitle())
```

### 6. Using @BeforeAll
```kotlin
// ❌ WRONG - shared browser state
@BeforeAll
fun setup() { browser = playwright.chromium().launch() }

// ✅ CORRECT - fresh browser per test
@BeforeEach
fun setup() { browser = playwright.chromium().launch() }
```

### 7. Dead Code
- Remove unused constants and public methods
- Mark helper methods called only internally as `private`

---

## Checklist for New Tests

Before adding a new test, verify:

- [ ] Selectors are in Page Object (not in test)
- [ ] Using constants from `data/` package — no hardcoded strings anywhere
- [ ] Credentials via `Users.*`, form data via `TestData.*`, text via `Messages.*`
- [ ] No Thread.sleep() anywhere
- [ ] Using exact text match (assertEquals, not contains)
- [ ] No intermediate variables (direct assertions)
- [ ] Common setup in @BeforeEach
- [ ] Test is 2-3 lines max
- [ ] Each test is independent (can run alone)
- [ ] No assertions in Page Objects
- [ ] Using Playwright auto-wait (fill, click, textContent)
- [ ] Sort assertions verify full list (not just first vs last element)

---

## Checklist for New Page Objects

Before adding a new Page Object, verify:

- [ ] Selectors are private
- [ ] Methods return data (no assertions)
- [ ] Using ID selectors when available
- [ ] Importing `data.Pages` for URLs
- [ ] Constructor takes `Page` parameter
- [ ] No Thread.sleep()
- [ ] Methods use Playwright auto-wait
- [ ] Located in `pages/` package
- [ ] Helper methods called only internally are `private`
- [ ] Every public method is used in at least one test

---

## Technology Stack

- **Language**: Kotlin 1.9.22
- **Build**: Gradle 8.8 (Kotlin DSL)
- **Test Framework**: Playwright 1.59.0
- **Test Runner**: JUnit 5.10.1
- **JVM**: Java 17
- **Pattern**: Page Object Model

---

## Performance Considerations

### Test Execution Time
- Single test: ~2-3 seconds
- Full suite (10 tests): ~1 minute
- Overhead: Fresh browser per test (~1-2s)

### Browser Management
- Chromium auto-downloaded by Playwright (~165MB)
- Location: `~/.cache/ms-playwright/chromium-1217`
- Headless mode default (override with HEADLESS=false)

---

## Future Enhancements

Potential improvements (NOT current requirements):

1. **Parallel Execution**
   ```kotlin
   tasks.test {
       maxParallelForks = Runtime.getRuntime().availableProcessors()
   }
   ```

2. **Screenshot on Failure**
   ```kotlin
   @AfterEach
   fun teardown(testInfo: TestInfo) {
       if (testInfo.exception != null) {
           page.screenshot(...)
       }
   }
   ```

3. **Test Data from Files**
   - Use @ParameterizedTest
   - Load credentials from JSON/CSV

4. **HTML Reports**
   - Allure integration
   - ExtentReports

---

## Summary: Golden Rules

1. **Selectors ONLY in Page classes**
2. **Zero hardcoded strings in tests — wszystko w data/**
3. **No Thread.sleep() - use Playwright auto-wait**
4. **Exact text assertions (not partial)**
5. **No intermediate variables in tests**
6. **@BeforeEach for setup (not @BeforeAll)**
7. **Each test = fresh browser instance**
8. **Page Objects return data, tests assert**
9. **Clean, minimal test bodies (2-3 lines)**
10. **No boilerplate - use setUp() method**
11. **data/ grouped by domain (4 files), not by type**
12. **Sort assertions verify full list, not just edges**
13. **Methods private unless called from tests**
14. **No dead code — unused constants and methods must be removed**

---

## Contact / Maintenance

When making changes, ensure:
- All 18 tests still pass
- New code follows principles above
- README.md is updated if structure changes
- Run `./gradlew test` before committing

**Project Status**: Active ✅ (18 tests: 7 Auth, 8 Products, 3 Checkout)
