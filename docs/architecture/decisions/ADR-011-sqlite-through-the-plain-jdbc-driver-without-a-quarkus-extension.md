# ADR-011: Connect SQLite through the plain JDBC driver and Hibernate's community dialect, without a Quarkus extension

**Status:** Accepted
**Date:** 2026-11-30
**Requirements:** C-002, C-001, NFR-019

## Context

C-002 asks for a single embedded, file-based database without a separate database server, and NFR-019
for an OCI image that needs nothing but that file and environment variables. SQLite meets both and
holds the production data today; the Flyway migrations are written in its dialect (`AUTOINCREMENT`,
`strftime`).

Until now SQLite was wired up by the Quarkiverse extension `io.quarkiverse.jdbc:quarkus-jdbc-sqlite`.
Its release 3.0.11 — the latest — fails on Quarkus 4 (C-001) because it uses the build item
`DevServicesDatasourceConfigurationHandlerBuildItem`, which Quarkus 4 removed. The extension is
itself built against Quarkus 3.18, and its Quarkus upgrades have stayed open for months. Everything
it contributes is small: it brings the xerial driver and `hibernate-community-dialects` onto the
class path, registers the driver class under the database kind `sqlite`, and silences two Agroal
warnings.

## Decision

The application depends directly on `org.xerial:sqlite-jdbc` (version pinned in `pom.xml`, tracked
by Dependabot), on `org.hibernate.orm:hibernate-community-dialects` (version from the Quarkus BOM)
and on `quarkus-agroal`, and configures the data source as

```properties
quarkus.datasource.db-kind=other
quarkus.datasource.jdbc.driver=org.sqlite.JDBC
quarkus.hibernate-orm.dialect=org.hibernate.community.dialect.SQLiteDialect
```

No Quarkus extension for SQLite is used.

## Consequences

- A Quarkus upgrade no longer waits for a third-party extension; the driver and the dialect are
  maintained by the xerial project and the Hibernate team.
- The database file, the JDBC URL (`QUARKUS_DATASOURCE_JDBC_URL`) and the migrations stay unchanged;
  no data migration is needed.
- Agroal logs one warning at start that it cannot detect a broken connection for database kind
  `other`. It is harmless for an embedded database.
- The SQLite dialect lives in Hibernate's community module, which Hibernate tests less than its core
  dialects. The `@QuarkusTest` suite runs against a real SQLite file and is the check for that.
- Native-image builds would need the driver's native library registered by hand; the application is
  built and shipped as a JVM image only.
- **Alternatives considered:** H2 in file mode through the core extension `quarkus-jdbc-h2` — best
  Quarkus support, but every migration would have to be rewritten, the production data exported and
  imported, and H2 has broken its file format between major versions; Apache Derby — retired by the
  Apache Software Foundation; waiting for a Quarkus 4 release of the extension — keeps the application
  on Quarkus 3 for an unknown time.
