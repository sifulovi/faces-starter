# Faces Starter

A mobile-responsive admin template: PrimeFaces 17, OmniFaces 5, Jakarta EE 11 and GlassFish 8, in English and Bangla.

It has sign-in through Jakarta Security, users, roles and permissions, PostgreSQL with Flyway migrations, and an
employee example built on Jakarta Data.

This is a preview: it uses a pre-release of PrimeFaces 17, and has no automated tests yet.

## Screenshots

![Dashboard with figures and charts](docs/dashboard.png)

![Employee list in dark mode](docs/employees-dark.png)

<img src="docs/phone-bangla.png" alt="Employee list in Bangla on a phone" width="300">

## Start a new project

Clone this project into a new folder and rename it. This changes the name, Java package, WAR, database and settings:

```bash
git clone https://github.com/sifulovi/faces-starter.git order-desk
cd order-desk
./rename.sh "Order Desk" com.acme.orders "অর্ডার ডেস্ক"    # the Bangla name is optional
```

It shows what it will do and asks first. The `app:` tags and `starterChart` keep their names.

## Run it

You need JDK 21 or later, Maven and PostgreSQL. GlassFish is downloaded on the first run.

```bash
sudo -u postgres psql < setup-database.sql    # once: creates the faces_starter role and database
mvn package cargo:run                         # http://localhost:8080, Ctrl+C stops it
./dev.sh                                      # in a second terminal: apply changes as you save
```

With `dev.sh`, refresh the browser after changing a page, CSS or script. Java and translation changes redeploy the app,
which takes about 10 seconds. To redeploy by hand, run `mvn package cargo:redeploy`.

The first start creates the tables, example employees and the user `admin`. Find its temporary password with:

```bash
grep -r "first user" target/cargo/configurations/glassfish8x/cargo-domain/logs/
```

Or choose it yourself by setting `STARTER_ADMIN_PASSWORD` before the first start. You must change it when you sign in.

For another database, pass `-Ddb.url=... -Ddb.user=... -Ddb.password=...`, or set them in `~/.m2/settings.xml`.

## Where things are

| Path | Contents |
|---|---|
| `src/main/java/.../security` | Sign-in, permissions, page access (`AccessFilter`), first user |
| `src/main/java/.../admin`, `account` | User and role management, password change |
| `src/main/java/.../employee` | The example to copy: entity, repository, service, list and form |
| `src/main/java/.../web`, `i18n` | Sidebar, dashboard, samples; languages and formats |
| `src/main/resources/db/migration` | Flyway migrations; `db/sample` is development only |
| `src/main/resources/.../i18n` | `messages` (interface text) and `faces` (validation), each with a `_bn` file |
| `src/main/webapp/WEB-INF/templates` | `main` (sidebar and top bar), `plain` (login), `error` |
| `src/main/webapp/resources/app` | CSS, scripts, logo and the Hind Siliguri font |

## Add a feature

Follow [GUIDELINES.md](GUIDELINES.md). It has the steps, and the rules for security, pages, styles and languages.

## How access works

- A role is a set of permissions; a user can have several roles. `Administrator` is built in and has everything.
- Nobody can give, or manage users with, access they do not have themselves. Nobody can change their own roles.
- Changing a user's roles, password or status signs them out at their next click.
- Five wrong passwords lock an account for 15 minutes.

## Production

The database password in `pom.xml` and `setup-database.sql` is public and only for development. Use your own database user
and a strong password on a real server.

`mvn package -Pprod` builds `target/faces-starter.war` without example data. The session cookie is then sent over HTTPS
only, so put the server behind HTTPS. On your GlassFish, copy the PostgreSQL driver to the domain's `lib` folder and
create a JDBC connection pool with the JNDI name `jdbc/starter`. The `db.*` settings in `pom.xml` are not in the WAR.

## Theming

PrimeFaces' own theme configurator is used, both as a panel (palette button) and on the Theme settings page. Choices are
kept in the browser. To change the default for everyone, set `primefaces.THEME` in `web.xml`, or copy the CSS the
configurator shows into `app.css`. Use the theme variables (`--p-*`) for colors so pages follow the theme.

## Good to know

- PrimeFaces 17.0.0-M3 is a pre-release. Change `primefaces.version` in `pom.xml` when 17.0.0 is out.
- GlassFish 8.0.5 creates an invalid query when a Jakarta Data method sorts by two fields. `EmployeeService.find` uses
  `EntityManager` for that reason.
- GlassFish 8.0.5 does not send `SameSite` on the session cookie. Forms are protected by the Faces view state, so keep
  every change a form post, never a plain link.
- PrimeFlex has its own `.field` class, so forms here use `.form-field`.
- The theme configurator's labels are English only; PrimeFaces does not offer translations for them.

## License

[MIT](LICENSE): use it in any project, also commercial, and keep the license text. The Hind Siliguri font has its own
license, the [SIL Open Font License](src/main/webapp/resources/app/fonts/OFL.txt).
