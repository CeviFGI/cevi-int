# Project context

This project follows the AI Unified Process. Before making product, domain, or architecture decisions, read:

- the use case or test case you work on, under `docs/use_cases/` and `docs/test_cases/`
- only the `FR-*`, `NFR-*`, and `C-*` rows of `docs/requirements.md` that the use case links on its
  `**Requirements:**` line, never the whole catalog
- `docs/entity_model.md`, and `docs/glossary.md` when it exists
- the accepted architecture decision records under `docs/architecture/decisions/`
- `docs/architecture/stack.md` when the project combines layer plugins
- `docs/open_questions.md` when it exists
- `docs/vision.md` and the whole `docs/requirements.md` only when you work on the requirements themselves

## Workflow rules

1. Derive requirements from the product vision.
2. Reconcile the entity model and use case diagram when requirements change.
3. Do not implement a use case before its `UC-*.md` specification exists and its `**Status:**` is `Approved`.
4. Keep requirement, use case, and test case identifiers stable and traceable in code and tests.
5. Build and test with the installed plugins: with layer plugins, run `/use-case-implement` and `/use-case-test`,
   which follow the layers in `docs/architecture/stack.md` (set it up with `/stack`); with a combined stack plugin,
   run its `/implement` and test skills.
6. Review and preserve the conventions already established in the codebase.
7. Record a gap or contradiction in a specification with `/open-questions` instead of assuming an answer.
8. Follow the accepted architecture decision records; record a new architecture decision with
   `/architecture-decision`, linked to the non-functional requirement or constraint it serves.

## Verification

Run the project's documented build, static analysis, and test commands after implementation. Report any verification
that could not be completed.

## Tooling

All build and test commands must be run via `tooling/docker.sh` — never call `mvn`, `./mvnw` or
`java` directly. The wrapper runs everything inside a JDK 25 container — the same major version CI
provisions and the level the build targets — so no local JDK, Maven or browser installation is
needed (C-016, NFR-032).

| Command | Effect |
|---|---|
| `tooling/docker.sh build` | `./mvnw package` |
| `tooling/docker.sh test` | unit tests only |
| `tooling/docker.sh verify` | unit tests + Playwright e2e tests + the 80 % coverage gate |
| `tooling/docker.sh dev` | Quarkus dev mode on http://localhost:8080 (`--network host`) |
| `tooling/docker.sh docker-image` | `package` + build the `quarkus/international-jvm` image |
| `tooling/docker.sh mvn <args>` | arbitrary Maven goals |

The toolchain image (`tooling/Dockerfile.maven`) is built on first use and carries the system
libraries Playwright's Chromium needs. The container runs as the invoking host user, so everything
it writes into `target/` stays owned by that user. `~/.m2` and the downloaded browser live in the
named volume `cevi-int-tooling-home`, *not* in the host's `~/.m2` — the host settings.xml mirrors
artifacts through an internal Nexus that is unreachable elsewhere. Reset with
`docker volume rm cevi-int-tooling-home`; rebuild the image with `docker rmi cevi-int-tooling`.

The plain `./mvnw ...` invocations below still work if a local JDK 25 is present, and are what CI
runs — they are kept as the reference for what each wrapper command does.

## Commands

### Development
```shell
./mvnw compile quarkus:dev
```
Starts the app with hot reload at http://localhost:8080. Dev UI at http://localhost:8080/q/dev/. On first start with an empty DB, demo events and offers are inserted automatically (`DemoData.java`, excluded from the `prod` profile). The administrator account is created separately by `AdminAccountBootstrap` from `application.admin.username`/`application.admin.password` — `admin`/`admin` in dev and test, a deployment secret in production.

### Run tests
```shell
./mvnw test
```

### Run a single test class
```shell
./mvnw test -Dtest=EventUpcomingTest
```

### Run tests including Playwright e2e tests
```shell
./mvnw verify
```
Runs the unit tests plus the browser-based e2e tests (`*E2ETest.java`, see Testing section below). The first run downloads a Chromium binary via the Playwright Maven plugin execution.

### Run a single e2e test class
```shell
./mvnw verify -Dit.test=LoginE2ETest
```

### Build über-jar
```shell
./mvnw package -Dquarkus.package.jar.type=uber-jar
```

### Build Docker image
```shell
tooling/docker.sh docker-image
```

### Run via Docker Compose (last published image)
```shell
docker compose up
```

## Architecture

The app follows the Quarkus resource/template pattern:

- **Resources** (`src/main/java/tools/cevi/`) — Quarkus REST endpoints that render Qute templates. Each resource has a nested `@CheckedTemplate` inner class (`Templates`) that maps method names to template files. The stack is Quarkus REST (`quarkus-rest-qute`), not RESTEasy Classic — `quarkus-rest-csrf` is only available there.
- **Entities** — Panache entities (`PanacheEntityBase`) with public fields and static query methods. No separate repository layer.
- **Templates** (`src/main/resources/templates/`) — Qute HTML templates organized by resource class name. `base.qute.html` is the shared layout. Tags in `templates/tags/` are reusable template fragments.
- **DB Migrations** (`src/main/resources/db/migration/`) — Flyway SQL scripts, versioned `V<major>.<minor>.<patch>__<Description>.sql`. Schema uses SQLite. A migration that needs application logic (e.g. deriving Short Names with `Slug`, which SQLite cannot do) is a Flyway Java migration in `src/main/java/db/migration/` (`V1_0_5__VoluntaryServiceSlug`), tested against its own database file in `src/test/java/db/migration/`.

### Packages
| Package | Contents |
|---|---|
| `tools.cevi.event` | `Event` entity + `EventResource` (CRUD for international events at `/anlaesse`) |
| `tools.cevi.voluntary` | `VoluntaryService` entity + `VoluntaryResource` (CRUD at `/voluntary`) |
| `tools.cevi.contact` | `ContactFormEntry` + `ContactResource` (contact form, sends email) |
| `tools.cevi.feed` | `FeedResource` + `FeedItem` (RSS 2.0 News Feed at `/feed.xml`, UC-013; `created`/`lastChange` are set by `@PrePersist`/`@PreUpdate` on the entities) |
| `tools.cevi.auth` | `User` entity (bcrypt passwords, JPA security) + `AuthResource` (login/logout at `/auth`) |
| `tools.cevi.infra` | Cross-cutting: `DemoData` (startup seed), `Slug` (URL slug generator), `ValidationMessage`, exception mappers, `LoggingFilter` |

### Authentication
Form-based auth via Quarkus Security JPA. Only the `admin` role can create/edit/delete. Admin-only endpoints are annotated `@RolesAllowed("admin")`. The login page is at `/auth/login`. Templates ask `inject:currentUser` (a `@Named` request-scoped bean over `SecurityIdentity`) whether to show maintenance links — never the presence of the session cookie, which any visitor can set.

### Security invariants
These are load-bearing; changing them needs a matching change in `docs/requirements.md` and the use case specs:

- **Every state change is a `POST` carrying a CSRF token.** Forms include `<input type="hidden" name="{inject:csrf.parameterName}" value="{inject:csrf.token}"/>`; that includes deleting and signing out. A `GET` never changes data.
- **Descriptions are sanitised before storage**, not before rendering: `HtmlSanitizer.sanitize(...)` in the resource, because `{it.description.raw}` renders them unescaped. The allow-list is documented in `docs/entity_model.md`.
- **No inline `<script>` in templates** — the Content-Security-Policy keeps `script-src 'self'`. Editor setup lives in `META-INF/resources/js/editor-init.js`.
- **Secrets are never in `application.properties`** for the `prod` profile. `ProductionSecurityCheck` and `mount_secrets.sh` abort the start if one is missing.
- The rich-text editor (Jodit, MIT, dependency-free — there is no jQuery in this application) comes from a WebJar and is served under version-less `/webjars/...` URLs by `quarkus-web-dependency-locator`. Do not check frontend libraries into the repository.
- **The editor is loaded by the two form templates only**, never from `base.qute.html`: public pages must not carry it (NFR-036, `EditorAssetsTest`). `base.qute.html` offers `{#insert head}` and `{#insert scripts}` for that.

### Design system

The visual layer is the project's own CSS, no framework (C-020). `css/site.css` is an `@import`
hub; the files behind it are layered tokens → base → layout → components → page-specific.

- **`css/tokens.css` is the single source of colour, type size, spacing, radius, shadow and
  motion** (NFR-037). It is the only file that declares `:root` custom properties, and
  `CssBudgetTest` fails the build if a second one starts to. A component that needs a new value
  adds a token there first — never a literal hex value or a `px` font size in a component file.
  The three brand colours are fixed by the Cevi Schweiz Corporate Design Manual (NFR-044) and are
  not open to adjustment.
- **No byte budgets.** Stylesheets, fonts and scripts have no size ceiling (NFR-041 rejected,
  ADR-008 … ADR-010). C-020 alone keeps a CSS framework out; every asset is still served from the
  application's own origin (NFR-042), and a third-party script library is allowed only self-hosted.
- **The quality thresholds are tested, not reviewed.** Seven browser tests under
  `src/test/java/tools/cevi/e2e/` hold the interface to NFR-013, NFR-014 and NFR-038 … NFR-040:
  no page scrolls sideways at any of six widths, no text renders below 14 px, every control is
  44 × 44 on a phone, every focusable element shows a ring, every piece of text reaches its
  contrast threshold, and nothing animates under `prefers-reduced-motion`. Each failure message
  names the element and the measurement. Run them with `tooling/docker.sh verify`.
- **`docs/ux_concept.md` states what the design is and why; `docs/redesign_plan.md` records what
  each phase delivered and what it found.** Read them before changing the visual language.

### Validation Pattern
Resources manually call `validator.validate(entity)` and collect results into `Set<ValidationMessage>`. Violations are returned to the template to render inline error messages. Transactions are managed explicitly with `QuarkusTransaction.begin()/commit()/rollback()`.

### Testing
- Uses `@QuarkusTest` with REST Assured for integration tests.
- `@TestSecurity(user = "admin", roles = {"admin"})` simulates an authenticated admin.
- `EventFixture` and `VoluntaryFixture` in `src/test/java/tools/cevi/fixture/` are registered as `QuarkusTestAfterEachCallback` (via `src/test/resources/META-INF/services/`) to clean up test data after each test.
- **Any test that POSTs a form must go through `Csrf.given()`** (`src/test/java/tools/cevi/fixture/Csrf.java`), which fetches a page first and sends the matching cookie and hidden field. `Csrf.givenWithoutToken()` is for the tests that assert the rejection. CSRF verification stays enabled in the test profile on purpose.
- Tests use a file-based SQLite DB (not `:memory:`), as in-memory SQLite causes test failures with Quarkus.
- JaCoCo enforces ≥80% line coverage (checked during `post-integration-test` phase) against `target/jacoco-merged.exec`, which merges the unit-test run (`jacoco-unit.exec`) with the e2e-test run (`jacoco-it.exec`, produced by Failsafe via `prepare-agent-integration`/`failsafeArgLine`). They're recorded to separate files and merged rather than sharing one file because Quarkus's own coverage dump on JVM shutdown (the `quarkus-jacoco` extension) does not append across JVM sessions — writing both test phases to the same file would silently let the second (much smaller) session overwrite the first's data. Local coverage runs also need a *fresh* `/tmp/international.db` (delete it first) — otherwise `DemoData`'s seed-on-empty-DB logic never re-executes and coverage reads artificially low.
- **e2e tests**: real-browser tests live in `src/test/java/tools/cevi/e2e/`, named `*E2ETest.java` so Failsafe (not Surefire) picks them up — they only run on `./mvnw verify`, not `./mvnw test`. They extend `PlaywrightTestBase`, which boots the same `@QuarkusTest` HTTP server as the REST Assured tests and drives it with a real headless Chromium (Playwright Java, no Node.js/npm involved). Use this layer for behavior that can't be verified over plain HTTP, e.g. the Jodit rich-text editor. Failed tests leave a trace under `target/playwright-traces/` (uploaded as a CI artifact on failure, viewable with the Playwright Trace Viewer).

### Key Configuration (`application.properties`)
- Database: SQLite at `/tmp/international.db` (dev), overridden by `QUARKUS_DATASOURCE_JDBC_URL` in production.
- Mailer is mocked in dev (`quarkus.mailer.mock=true`).
- Locale: `de-CH` (German/Swiss).
- Session encryption key is set in `application.properties` for dev; must be overridden via `QUARKUS_HTTP_AUTH_SESSION_ENCRYPTION_KEY` secret in production.
