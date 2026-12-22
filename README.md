# Guru99 Bank: login and add-customer automation

[![UI tests](https://github.com/momagdinayel/Guru99Task/actions/workflows/tests.yml/badge.svg)](https://github.com/momagdinayel/Guru99Task/actions/workflows/tests.yml)
![Java](https://img.shields.io/badge/Java-21-007396?logo=openjdk&logoColor=white)
![Selenium](https://img.shields.io/badge/Selenium-4.55-43B02A?logo=selenium&logoColor=white)
![Cucumber](https://img.shields.io/badge/Cucumber-8.1-23D96C?logo=cucumber&logoColor=white)
![TestNG](https://img.shields.io/badge/TestNG-runner-FF7F00)

A BDD UI test suite for the [Guru99 Bank demo](https://www.demo.guru99.com/V4/index.php). It checks the manager login (valid and invalid credentials) and the **New Customer** form, including its client-side validation messages.

It was an early practice project and is kept up to date. The suite runs weekly on GitHub Actions, so a change on the demo site shows up as a failing badge.

## What it covers

| # | Feature | Scenario | Intended check (see Notes) |
|---|---------|----------|--------|
| 1 | Login | Valid credentials | The manager home page shows "Manger Id : ..." |
| 2 | Login | Invalid user, valid password | Alert "User or Password is not valid" |
| 3 | Login | Valid user, invalid password | Alert "User or Password is not valid" |
| 4 | Add customer | Valid data | Alert "Customer added" |
| 5 | Add customer | Empty name | "Customer name must not be blank", then the "please fill all fields" alert |
| 6 | Add customer | Empty address | "Address Field must not be blank" |
| 7 | Add customer | PIN shorter than 6 digits | "PIN Code must have 6 Digits" |

The scenarios live in [`F01_Login.feature`](src/main/resources/features/F01_Login.feature) and [`F02_Add_new_Customer.feature`](src/main/resources/features/F02_Add_new_Customer.feature).

## Tech stack

- **Selenium 4** with **Selenium Manager**, so no driver binaries or WebDriverManager are needed
- **Cucumber 8** (Gherkin) run through **TestNG** (`AbstractTestNGCucumberTests`)
- **Page Object Model**: `P01_Login_Page` and `P02_Add_New_Customer_Page`
- An ad-blocking Chrome extension (`app.crx`) loaded into the browser, plus a small helper that removes third-party ad, consent and newsletter overlays that could cover the page
- Reports: Cucumber HTML / JSON / JUnit outputs and **masterthought cucumber-reporting**
- **GitHub Actions** CI with headless Chrome

## Project structure

```
.
├── app.crx                          # Ad-blocking Chrome extension loaded by the Hooks class
├── pom.xml
├── .github/workflows/tests.yml      # CI
└── src
    ├── main/resources/features/     # Gherkin feature files
    └── test/java/org/example
        ├── Pages/                   # Page objects (locators)
        ├── Runner/Runner.java       # Cucumber + TestNG runner and report plugins
        └── StepDefinition/          # Step definitions and browser lifecycle (Hooks)
```

## Run it

You need JDK 21+, Maven 3.9+ and Google Chrome.

```bash
# headed (opens Chrome)
mvn clean verify

# headless, as in CI
mvn clean verify -Dheadless=true

# with a fresh demo account (see Notes)
mvn clean verify -Dheadless=true -Dguru99.user=mngrXXXXXX -Dguru99.pass=XXXXXXX
```

## Reports

| Report | Location |
|--------|----------|
| Cucumber HTML (masterthought) | `target/cucumberReports/reports/cucumber-html-reports/overview-features.html` |
| Cucumber built-in HTML | `target/cucumberReports/cucumber-pretty.html` |
| Cucumber JSON / JUnit XML | `target/cucumberReports/` |

On CI, the reports are uploaded as the **test-reports** artifact of each run.

## Notes

- **The assertions are soft and never evaluated.** Every check uses TestNG `SoftAssert` without a final `assertAll()`, so a wrong text does not fail a scenario. Only missing elements or a missing alert do. On the live site in 2026-12, the "valid data" scenario gets the alert "please fill all fields" instead of "Customer added" (the e-mail `mngr456686` is not a valid address), and the login check expects the fixed ID `mngr456686` instead of the account that logged in. Both still show as passed. The original assertions are kept unchanged here; making them hard asserts is a separate decision.
- **Demo accounts expire.** Guru99 gives out a manager account (User ID and password) for any e-mail address at <https://demo.guru99.com/>, and it is valid for 20 days. The accounts written in the feature files have expired, so five scenarios fail with them: the valid login, which needs a live account, and the four add-customer scenarios, whose Background logs in first. The two invalid-credential scenarios still pass. Pass a fresh account with `-Dguru99.user` and `-Dguru99.pass` (the system properties replace the user and password of the "valid user" login step). The CI workflow registers a new account at the start of every run.
- Guru99 pages load third-party ad and newsletter scripts. The bundled extension blocks most of them, and `Hooks.dismissAdOverlays()` removes any remaining overlay (it never touches Guru99's own elements).
- Headless mode uses `--headless=new --window-size=1920,1080` and skips `maximize()`.

## Changelog

- **2026-12**: modernized to Java 21, Selenium 4.55 and Cucumber 8.1 (TestNG 7.13, cucumber-reporting 5.12, Surefire 3.7). Replaced the abandoned `com.relevantcodes:extentreports` 2.41.2 with `com.aventstack:extentreports` 5.1.2 (the code never used it), removed WebDriverManager in favour of Selenium Manager, replaced the deprecated `implicitlyWait(n, TimeUnit)` with `Duration`, made the alert steps wait for the alert (`WebDriverWait`), added `-Dheadless=true`, an ad-overlay guard, optional demo-account overrides, GitHub Actions CI, and stopped committing `target/` and `.idea/`.
- **2022-11**: first version.
