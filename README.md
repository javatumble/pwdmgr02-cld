# Vault (Spring MVC 5 + JSP + Tiles)

A small password / URL vault. Same features as the Node version: login, entries (add / edit / delete / view / search),
categories, CSV and plain-text export and import, mobile-friendly pages.

| Part | Technology |
|------|-----------|
| Language | Java 1.8 |
| Web framework | Spring MVC 5.3 (Java config, no XML beans) |
| Views | JSP + JSTL + Spring form tags, page layouts with Apache Tiles 3.0.8 |
| Data access | Spring `JdbcTemplate` + HikariCP |
| Database | H2 file database by default (nothing to install); MySQL 8 by changing 3 settings |
| Build | Maven 3.x |
| Tests | JUnit 5.10 + Spring TestContext + MockMvc |

The vault passwords are stored as plain text (as requested). The **login** password is stored as a salted PBKDF2 hash.

## Run it

You need **JDK 8 or newer** and **Maven 3.x**.

```bash
mvn test            # run the tests
mvn jetty:run       # start the app, then open http://localhost:8080
```

The first visit shows "Create your account". Data is kept in the `data/` folder next to where you start the app.

## Use MySQL instead of H2

1. `mysql -u root -p < docs/mysql-setup.sql`
2. Copy `vault.properties.example` to `vault.properties` (same folder you run Maven from). Edit user and password.
3. Start again with `mvn jetty:run`. The tables are created automatically.

(Or edit `src/main/resources/application.properties`. `-Dvault.config=/path/file.properties` loads the file from elsewhere.)

## Deploy to Tomcat

```bash
mvn clean package            # builds target/vault.war
```

Copy `target/vault.war` into the `webapps` folder of **Tomcat 9** (Tomcat 10+ uses `jakarta.*` and will not run
Spring 5). Put `vault.properties` in Tomcat's working directory, or start Tomcat with
`-Dvault.config=/full/path/vault.properties`. If you use HTTPS, also set `<secure>true</secure>` inside
`<cookie-config>` in `web.xml`.

## Folder map

```
pom.xml                                    Maven build
src/main/java/com/example/vault/
  config/    RootConfig (database, services), WebConfig (MVC, Tiles, interceptors)
  model/     Entry, Category, UserAccount, ImportResult
  dao/       EntryDao, CategoryDao, UserDao  (all SQL lives here)
  service/   VaultService, TransferService, AuthService, PasswordHasher, LoginAttemptTracker
  transfer/  CSV and text readers/writers (plain Java, no Spring)
  web/       controllers, interceptors, validator, error handling
src/main/resources/                        application.properties, db/schema.sql
src/main/webapp/WEB-INF/                   web.xml, tiles/tiles.xml, views/*.jsp
src/main/webapp/static/                    css/style.css, js/app.js
src/test/java/                             JUnit 5 tests
```

## Tests

`mvn test` runs: transfer (CSV/text) unit tests, password hasher and lock-out tests, DAO and service tests against an
in-memory H2 database, and MockMvc tests that drive login, CSRF, CRUD, import and export through the real controllers.
