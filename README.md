# MobileAutomationSkeletonFramework

Skeleton for mobile UI automation on Android and iOS: Appium java-client, Java 21, Maven, Cucumber + TestNG, Page Object Model, Allure reports.

## Layout

| Path | Purpose |
|---|---|
| `src/test/resources/features/` | Gherkin feature files |
| `com.framework.steps` | Step definitions; call page objects only |
| `com.framework.pages` | Page objects; `BasePage` holds explicit-wait actions |
| `com.framework.driver.DriverManager` | ThreadLocal Appium driver (UiAutomator2 / XCUITest) |
| `com.framework.hooks.Hooks` | Start driver; screenshot to Allure on failure; quit |
| `com.framework.config.Config` | `config.properties`, overridable with `-Dkey=value` |
| `com.framework.runners.TestRunner` | TestNG Cucumber runner |

## Prerequisites

- JDK 21+, Maven
- Appium server 3+ with drivers: `appium driver install uiautomator2` / `appium driver install xcuitest` (iOS needs macOS + Xcode)
- An emulator, simulator or real device

## Before the first run

1. Fill every `TODO_FILL_FROM_SOURCE_*` value in `src/test/resources/config.properties` (device, app path) and in `LoginPage` (accessibility ids).
2. Set the password as an environment variable, never in code: `APP_PASSWORD=...`

## Run

```bash
appium                                        # start the server (default http://127.0.0.1:4723)
mvn test                                      # Android (default)
mvn test -Dplatform=ios                       # iOS
mvn test -Dcucumber.filter.tags=@smoke        # by tag
mvn test -Dcucumber.execution.dry-run=true    # check step glue without a device
```

## Report

```bash
mvn allure:serve     # build and open the report
mvn allure:report    # writes target/site/allure-maven-plugin/index.html
```
