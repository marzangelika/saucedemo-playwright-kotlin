# SauceDemo Playwright Kotlin Test Automation

A comprehensive end-to-end test automation framework for the SauceDemo e-commerce application, built with Playwright for JVM, Kotlin, and JUnit 5. This project demonstrates modern test automation practices using the Page Object Model pattern.

## Status: Complete ✅

Full test coverage implemented: **10 tests across 3 modules** (Authentication, Products, Checkout).

## Technology Stack

- **Language**: Kotlin
- **Build Tool**: Gradle (Kotlin DSL)
- **Test Framework**: Playwright 1.59.0
- **Test Runner**: JUnit 5
- **Pattern**: Page Object Model (POM)

## Prerequisites

- Java 17 or higher
- No browser installation required (Playwright automatically downloads Chromium)

## Installation

1. Navigate to project directory:
```bash
cd ~/Documents/dev/saucedemo-playwright-kotlin
```

2. Install Playwright browsers (first-time setup):
```bash
./gradlew test
```

Playwright will automatically download browser binaries on first execution.

## Running Tests

### Run all tests (10 tests):
```bash
./gradlew test
```

### Run specific test suite:
```bash
./gradlew test --tests "tests.AuthTests"       # 4 auth tests
./gradlew test --tests "tests.ProductTests"    # 3 product tests
./gradlew test --tests "tests.CheckoutTests"   # 3 checkout tests
```

### Run specific test:
```bash
./gradlew test --tests "tests.AuthTests.successfulLogin"
./gradlew test --tests "tests.CheckoutTests.completeFullCheckoutFlow"
```

### Run tests in headed mode (visible browser):
```bash
HEADLESS=false ./gradlew test
HEADLESS=false ./gradlew test --tests "tests.CheckoutTests"
```

## Project Structure

| Directory/File | Purpose |
|----------------|---------|
| `src/test/kotlin/base/` | BaseTest class providing browser lifecycle management |
| `src/test/kotlin/data/` | Test constants (Pages, ErrorMessages) |
| `src/test/kotlin/pages/` | Page Object Model classes containing selectors and interactions |
| `src/test/kotlin/tests/` | Test suites organized by feature module |
| `build.gradle.kts` | Gradle build configuration with dependencies |
| `BaseTest.kt` | Base class with @BeforeEach/@AfterEach browser setup |
| `Pages.kt` | URL constants for all pages |
| `ErrorMessages.kt` | Error message text constants |
| `LoginPage.kt` | Login page interactions and selectors |
| `ProductsPage.kt` | Products page interactions (sort, add to cart) |
| `CartPage.kt` | Shopping cart interactions |
| `CheckoutPage.kt` | Checkout form and order completion |
| `AuthTests.kt` | Authentication test scenarios (4 tests) |
| `ProductTests.kt` | Product browsing and cart tests (3 tests) |
| `CheckoutTests.kt` | End-to-end checkout tests (3 tests) |

## Test Coverage (10 tests)

### Authentication Tests (4)
1. **successfulLogin** - Valid credentials lead to products page
2. **loginWithLockedUser** - Locked user account shows error message
3. **loginWithWrongPassword** - Incorrect password shows error message
4. **loginWithEmptyFields** - Empty form submission shows error message

### Product Tests (3)
1. **productsPageLoads** - After login, products page title is "Products"
2. **addItemToCart** - Adding item updates cart badge to "1"
3. **sortProductsZtoA** - Sorting Z→A reverses product order alphabetically

### Checkout Tests (3)
1. **completeFullCheckoutFlow** - Full E2E flow: login → add item → cart → checkout → complete
2. **checkoutRequiresFirstName** - Form validation ensures first name is required
3. **cartContainsAddedItem** - Item added on products page appears in cart by name

## Test Credentials

- **Standard User**: `standard_user / secret_sauce`
- **Locked User**: `locked_out_user / secret_sauce`

## Design Principles

- **Page Object Model**: Separates test logic from page interactions - selectors only in Page classes
- **No Thread.sleep()**: Uses Playwright's built-in auto-waiting mechanisms
- **Test Isolation**: Each test runs with fresh browser instance (@BeforeEach)
- **No Assertions in Pages**: Page classes only return data, tests perform assertions
- **Constants in data/**: All URLs and error messages in centralized constants (Pages.kt, ErrorMessages.kt)
- **Exact Text Matching**: Tests verify full error messages, not partial matches
- **Clean Tests**: No intermediate variables, direct assertions, minimal boilerplate

## License

MIT License - Free to use for learning and portfolio purposes.
