# Guidelines

Rules for adding to this project. `README.md` explains how to run it. When in doubt, copy the employee pages: they follow
everything below.

## Add a feature

Example: orders.

1. **Table:** add `db/migration/V3__orders.sql`. Include `version integer not null default 0`. Never edit a migration that
   has already run; add a new one.
2. **Code:** make a package `order` with an entity (`@Version` included), repository, service, list bean and form bean.
3. **Permissions:** add them to `Permission`, add their codes to `@DeclareRoles` in `SecurityConfig`, and add
   `permission.<NAME>` labels to both message files. If editing needs viewing, add that to `Permission.complete`.
4. **Protection:** add the page paths to `PAGES` in `AccessFilter`, the longest path first, because the first match wins.
   Put `@RequiresPermission` on every public service method.
5. **Pages:** `orders/list.xhtml` and `orders/form.xhtml`, using `/WEB-INF/templates/main.xhtml`.
6. **Menu:** add the page to `NavigationBean` and its label to both message files.

## Security

- Hiding a button or menu entry is not protection. Always do step 4 as well.
- A page missing from `AccessFilter` is open to every signed-in user.
- Keep `FORWARD` in `AccessFilter` and `FACES_VIEWS_FILTER_AFTER_DECLARED_FILTERS` in `web.xml`. They make sure addresses
  such as `/employees/form/3` are checked too.
- In pages, check access with `#{user.can('order.edit')}`.
- Changes are always form posts (`p:commandButton`), never plain links or view actions. GlassFish does not send `SameSite`
  on the session cookie, so a link that changes data could be triggered from another site.
- Never build a query from user input. Use parameters, and a fixed list for sort fields, as in `EmployeeService`.
- Never log passwords or put real ones in `pom.xml`.

## Pages

- Start with `app:pageHeader`. Its main action, such as "Add employee", goes inside it.
- Put content in `.panel`. Lists use `panel table-panel`, forms use `panel form`.
- To show one record, use `<dl class="panel details">`, as in `employees/view.xhtml`. Names in lists link to it.
- Forms: one `.form-field` per input inside `.form-grid`, each with `p:outputLabel`, the input and `p:message`. Do not use
  PrimeFlex's `.field`.
- For dates use `app:datePicker`, not `p:datePicker`. It has the date format built in and closes once a date is chosen.
- Form buttons go in `.form-actions`: the main one first, then Cancel.
- After saving, go back to the list and show a message: `messages.keepForRedirect()`, then `messages.info(...)`.
- Catch save conflicts with `Conflicts.isConflict`, so nobody overwrites someone else's change unnoticed.
- For a record that does not exist, call `Responses.error(404)`.
- In this PrimeFaces version, components use `ref`, not `widgetVar`. Scripts still find them with `PF('name')`.

### Loading data and addresses

- Load a page's data with a view action, not `@PostConstruct`:
  `<f:metadata><o:viewAction action="#{orderList.load}"/></f:metadata>` inside `<ui:define name="metadata">`. The method is
  public. `@PostConstruct` is only for setup that belongs to no page, as in `LocaleBean` and `Passwords`.
- For beans that live as long as the page, use `org.omnifaces.cdi.ViewScoped`, not `jakarta.faces.view.ViewScoped`. With the
  standard one, opening several pages at once right after signing in can lose the loaded data.
- Record ids go in the address: `/orders/view/3`. Link with `<o:pathParam value="#{o.id}"/>` inside `h:link` or
  `p:linkButton`, and read it with `@Inject @Param(pathIndex = 0) String pathId` and `PathId.parse(pathId)`.
- To make an address readable, add the name after the id: `<o:pathParam value="#{fmt.slug(o.name)}"/>`. Only the id counts.
  OmniFaces' own `o:prettyURL` drops Bangla letters, so do not use it for names.
- Leave addresses without `.xhtml`. Keep `FACES_VIEWS_SCAN_PATHS` in `web.xml` as one pattern: listing folders separately
  causes endless redirects.
- OmniFaces has more functions, such as `o:formatBytes` and `o:abbreviate`; see the OmniFaces page under Components.
- After a failed save, the first wrong field gets the focus and its label turns red. The templates do this for every form.

### Tables

- Use `lazy="true"` when a table can grow large, and always sort by `id` last so rows do not repeat between pages.
- Set `reflow="true"`. At 640 px and below, each row becomes a card: the first column is its title, `.cell-actions` sits beside it,
  and the other columns become small label-and-value pairs. So put the name first, and keep to about six columns.
- Wrap two-line values in `.cell`, with the second line in `.cell-sub`.
- Put search and filters in a `.filters` panel above the table.
- Numbers and money use `styleClass="number"`.
- Icon-only buttons need both `title` and `ariaLabel`, including the record's name.

### Buttons

| Use | Style class |
|---|---|
| Main action, one per area | none |
| Cancel, edit, clear | `p-button-secondary p-button-flat` |
| Delete in a table | `p-button-danger p-button-flat` |

### Dialogs

- Use a dialog for a confirmation or something short. Use a page for a full form.
- Always set `modal="true"`, `responsive="true"`, `draggable="false"` and `resizable="false"`.
- Ask before deleting with `p:confirm`; the shared dialog is already in the template. Name the record in the message. Its
  button says "Delete", so set `yesButtonLabel` for anything else.
- The background behind a dialog covers the whole page, including the sidebar, with a light blur. This is set once in
  `app.css`; do not style it per page.

## Styles

- All styles go in `resources/app/css/app.css`. No inline colors.
- Use theme variables (`--p-primary-color`, `--p-content-background`, `--p-text-muted-color`), so pages follow the chosen
  theme and dark mode. If light and dark need different values, use `light-dark()`.
- Use `margin-inline`, `padding-inline-start` and similar instead of left and right, for right-to-left languages.
- Layers, lowest first. Nothing that belongs to the page may reach 1000, or it will show above dialogs.

| Layer | `z-index` |
|---|---|
| Top bar | 900 |
| Background behind the phone menu | 940 |
| Sidebar | 950 |
| PrimeFaces dialogs and lists | 1000 and up |
| Theme panel | 1150 |
| Skip link | 1200 |

## Text and languages

- No text directly in pages or beans. Add each key to both `messages.properties` and `messages_bn.properties`.
- For Bangla, use the terms and style in [GLOSSARY.md](GLOSSARY.md).
- Use `#{msg['key']}` in pages and `messages.info("key", value)` in beans.
- Messages shown from beans need a doubled apostrophe: `can''t`.
- Show numbers, money and dates with `fmt` (`#{fmt.money(e.salary)}`), which also gives Bangla digits.
- Name keys `<feature>.<name>`, such as `order.add`. Reuse `action.*` for common buttons.

## Before you commit

There are no automated tests, so check by hand:

- [ ] `mvn package` succeeds.
- [ ] The page works at phone (375 px), tablet (768 px) and desktop (1280 px) widths, without sideways scrolling.
- [ ] It works in English and Bangla, and in light and dark mode.
- [ ] Required fields, wrong values and an empty list show a clear message.
- [ ] A user without the permission sees no button or menu entry, and gets "No access" when opening the address directly.
- [ ] The browser console shows no errors.
