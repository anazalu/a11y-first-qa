# a11y-first-qa

An accessibility-first, mobile-first test automation framework for web sites with real online services
(forms, authentication, personal accounts, payments).

Gradle 9 · Java 25 · Cucumber 8 (JUnit Platform) · RestAssured · Playwright · Appium · axe-core · Woodpecker

Cucumber is the test runner for every module except `core`, and it produces the reports.
`core` keeps a few plain JUnit unit tests for the framework code itself.

## Modules

The system under test has two sides: **buyer** (the shop) and **staff** (the staff portal). Each module tests one side
through one kind of interface; `e2e` tests both sides together.

| Module | Main code (`src/main`) | Steps and hooks (`src/testFixtures`, shared)              | Runner + features (`src/test`) |
|----------|-------------------------------------------------|-----------------------------------------------------------|--------------------------------|
| `core`   | Config, test data                               | Cucumber stack, `CucumberSettings`, `CoreHooks`, `CurrentScenario` | – (JUnit unit tests only) |
| `web-core` | Playwright manager, device profiles, `BasePage`, axe | –                                          | – |
| `buyer-api` | RestAssured clients, models                     | `ApiSteps`, `ApiHooks`, `ApiWorld`, `UserWorld`           | `RunApiCucumberTest`, `@api` features |
| `buyer-web` | Buyer pages                                     | `WebSteps`, `LoginSteps`, `AccessibilitySteps`, `WebHooks`, `WebWorld`  | `RunWebCucumberTest`, `@web` features |
| `buyer-mobile` | Appium driver factory, mobile pages       | `MobileSteps`, `MobileHooks`, `MobileWorld`               | `RunMobileCucumberTest`, `@real-device` features |
| `staff-api` | no code yet | | |
| `staff-web` | no code yet | | |
| `e2e`    | –                                               | –                                                         | `RunCucumberTest`, journey steps, `@e2e` features |

How it fits together:
- **A scenario belongs to the module of what it checks, not of what it uses.** A browser scenario that creates its
  user through the API is still a web scenario. `e2e` is only for checking that several parts work together.
- Dependencies only go one way: `e2e -> buyer-*, staff-* -> core`. UI modules never depend on each other;
  the browser code they share is in `web-core`. A module may
  depend on an API module for test setup, for example `staff-api -> buyer-api`: only a buyer can place an order.
- Every module has its own step definitions. In the buyer and staff modules they live in
  `src/testFixtures/.../steps` (Gradle test fixtures), so `e2e` can reuse them. Steps that combine
  several modules live in `e2e/src/test/.../e2e/steps`.
- A module's runner uses the core hooks + its own steps; the `e2e` runner uses the steps of every module
  plus its own journey steps. The package names are constants in `CucumberSettings`.
- `core` holds only generic hooks (scenario logging, environment checks) in `core.hooks`. Browser, device and
  test-data hooks stay in their modules, because `core` must not depend on them.
- Each scenario gets fresh state: Guice (`cucumber-guice`) creates `@ScenarioScoped` classes once per scenario.
- Step texts must be unique across modules, otherwise the `e2e` runner reports duplicate step definitions.
- All versions live in `gradle/libs.versions.toml`.

### Hook order

Before: `CoreHooks.start` (0) -> environment checks (1).
After (higher runs first): `WebHooks` / `MobileHooks` (100, screenshot + close) -> `ApiHooks` (10, delete test data) -> `CoreHooks.finish` (0).

### Tags

| Tag            | Meaning                                  | Needs                       |
|----------------|------------------------------------------|-----------------------------|
| `@api`         | API scenario                             | `api.base.url`              |
| `@web`         | Browser scenario                         | `base.url`                  |
| `@api-setup`   | UI scenario that creates its data through the API | `api.base.url`     |
| `@e2e`         | Journey across several parts             | `base.url`, `api.base.url`  |
| `@real-device` | Real phone through Appium                | `base.url`, `appium.url`    |
| `@smoke`       | Fast subset for pull requests            | –                           |

If a needed setting is missing, the scenario is **skipped**, not failed, so a fresh clone builds green.

## Getting started

1. Install any JDK 17 or newer to run Gradle. The build itself uses Java 25: Gradle uses an installed JDK 25
   or downloads one automatically (toolchain + foojay resolver).
2. Open the folder in VS Code (Extension Pack for Java + Cucumber extension) or IntelliJ.
3. Run `./gradlew build`. The first build downloads Gradle, JDK 25 and the dependencies; the first Playwright
   run downloads the browsers.
4. Set the environment in `core/src/main/resources/config/test.properties` (`base.url`, `api.base.url`), or pass values on the command line.

## Configuration

Each setting is read in this order: `-Dkey=value`, then the environment variable (`base.url` -> `BASE_URL`),
then `config/<env>.properties`. Choose the environment with `-Denv=staging` or `TEST_ENV=staging`.
Keep passwords and tokens out of the properties files; pass them as CI secrets.

## Running tests

`./gradlew test` (and `./gradlew build`) runs only the fast, self-contained suites: `core` unit tests
and the API and web scenarios. Journeys and real devices have their own tasks:

```bash
./gradlew test                                          # core + API + web scenarios, buyer and staff
./gradlew :buyer-api:test                               # Buyer API scenarios only
./gradlew :buyer-web:test -Dbrowser=webkit -Dheadless=false   # Safari engine, visible browser
./gradlew e2eTest -Dcucumber.filter.tags=@smoke         # Journeys, filtered by tag
./gradlew test -Dcucumber.filter.tags="@smoke and not @wip"
./gradlew mobileTest -Dappium.url=http://127.0.0.1:4723 -Dplatform=android -Dudid=<device id>
./gradlew test e2eTest cucumberReports                  # Run everything except devices and collect the reports
```

Use tags, not `--tests`, to choose scenarios.

## Parallel execution

Scenarios in all modules except `buyer-mobile` run in parallel, 4 at a time by default:

```bash
./gradlew test -Dthreads=8    # more scenarios at once
./gradlew test -Dthreads=1    # one by one, easier to debug
```

- `buyer-mobile` always runs one scenario at a time: each scenario needs a real phone.
- Gradle also builds modules in parallel. The `buyer-web`, `staff-web` and `e2e` test tasks never run at the same time,
  so there are at most `threads` browsers open.
- Parallel runs are safe because nothing is shared between scenarios: each thread has its own Playwright and
  browser, each scenario its own browser context, Guice state and unique test data (`TestData`).
  Keep it that way: no static mutable state in steps or pages, and never reuse test users between scenarios.

## Reports

Cucumber writes the reports for every module to `<module>/build/reports/cucumber/`:
`cucumber.html` (for people), `cucumber.json`, `cucumber.xml` (JUnit XML for CI) and `rerun.txt` (failed scenarios).
`./gradlew cucumberReports` copies them all into `build/reports/cucumber/<module>/`.

After every test task that ran, the `cucumberHtmlReport` task (root `build.gradle`, using the cucumber-reporting
library at build time only) builds an overview report from `cucumber.json`: pie charts for features, scenarios and
steps, a failures page and the screenshots. Open `<module>/build/reports/cucumber/cucumber-html-reports/overview-features.html`;
the build prints the link.

Failed web and device scenarios have a screenshot attached in both HTML reports. Accessibility steps attach the full
list of violations. Failed web scenarios also keep a Playwright trace in `<module>/build/traces/`
(open with `npx playwright show-trace <file>.zip` or at trace.playwright.dev).

Gradle's own test reports are turned off for the Cucumber modules, so there is one source of truth.

## Accessibility

`AccessibilityScanner` runs axe-core with WCAG 2.0, 2.1 and 2.2 A/AA rules. Policy: critical and serious
violations fail the scenario; moderate and minor ones are attached to the report. Add the step
`the page has no serious or critical accessibility violations` to web journeys.

Automated scans find only part of WCAG issues. Keep a manual plan for keyboard use, focus order,
TalkBack + Chrome, VoiceOver + Safari, 200%/400% zoom, reflow and form error messages.

## Real devices (Appium)

- With `appium.start=true` the tests start their own Appium on a free port before the first scenario and stop it
  after the last one (log: `<module>/build/appium/appium.log`). Optional: `appium.js` (Appium's `index.js`),
  `appium.home` (`APPIUM_HOME`, the drivers) and `android.home` (`ANDROID_HOME`, the Android SDK).
  This happens in every `mobileTest` and `e2eTest` run with `appium.start=true`, even if no scenario needs a device.
- Without it the tests use the server at `appium.url`; start it with
  `appium --allow-insecure uiautomator2:chromedriver_autodownload` for Android Chrome.
- Android Chrome needs a Chromedriver matching the device's Chrome major version.
- iOS Safari needs a Mac with Xcode and a signed WebDriverAgent.
- Keep Appium for what emulation can't prove (real rendering, touch, OS keyboard, autofill, screen readers);
  run the bulk of functional coverage in Playwright.

## CI (Woodpecker)

- `.woodpecker/pull-request.yaml`: build, `@smoke` API, web and e2e scenarios on every PR.
- `.woodpecker/nightly.yaml`: full regression on Chromium and WebKit.
- `.woodpecker/real-devices.yaml`: Android Chrome and iOS Safari on the device-lab agent.

Keep the Playwright Docker image tag in the pipelines equal to the `playwright` version in the catalog.

## Adding a scenario

1. Write the `.feature` file in the module's `src/test/resources/features`, with the module tag.
2. Add missing steps to that module's `src/testFixtures/.../steps` (or `e2e/.../steps` if they cross modules).
3. Put page objects and API clients in `src/main`, not in step classes.

## Testing OrderFlow locally

The pages and API clients are written for OrderFlow, a demo web shop. Start it locally (API on port 8000,
frontend on port 3000), then run:

```bash
./gradlew test e2eTest cucumberReports -Denv=local
```

`config/local.properties` points at `http://localhost:3000` and `http://localhost:8000/api`. OrderFlow has no
endpoint to delete users, so test users stay in its database.

Mobile scenarios use an Android emulator (`emulator-5554`); the tests start and stop Appium themselves.
`config/local.properties` is git-ignored (`.gitignore` has `local.properties`), so it can hold this machine's
Appium and Android SDK paths. Inside the emulator `localhost` is the emulator itself, so forward both ports after
each emulator start:

```bash
adb -s emulator-5554 reverse tcp:3000 tcp:3000
adb -s emulator-5554 reverse tcp:8000 tcp:8000
./gradlew mobileTest -Denv=local
```

Your own Appium server for Appium Inspector can keep running (the tests use another port), but close the Inspector
session before running the tests: one session per device.
