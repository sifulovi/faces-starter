package com.sio.starter.web;

import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Named;

import com.sio.starter.security.Permission;

/**
 * The sidebar. Add a page here and its label to both message files.
 * The permission only hides the entry; AccessFilter protects the page.
 */
@Named("navigation")
@ApplicationScoped
public class NavigationBean {

    private final List<NavItem> items = List.of(
            NavItem.link("nav.dashboard", "pi-home", "/dashboard"),
            NavItem.section("nav.employees", "pi-users", "/employees/list", "/employees/", Permission.EMPLOYEE_VIEW),
            NavItem.group("nav.admin", "pi-shield",
                    NavItem.section("nav.users", null, "/admin/users", "/admin/user", Permission.USER_MANAGE),
                    NavItem.section("nav.roles", null, "/admin/roles", "/admin/role", Permission.ROLE_MANAGE)),
            NavItem.group("nav.components", "pi-th-large",
                    NavItem.link("nav.forms", null, "/samples/forms"),
                    NavItem.link("nav.tables", null, "/samples/tables"),
                    NavItem.link("nav.buttons", null, "/samples/buttons"),
                    NavItem.link("nav.dialogs", null, "/samples/dialogs"),
                    NavItem.link("nav.messages", null, "/samples/messages"),
                    NavItem.link("nav.omnifaces", null, "/samples/omnifaces")),
            NavItem.group("nav.pages", "pi-file",
                    NavItem.link("nav.forbidden", null, "/error/403"),
                    NavItem.link("nav.notFound", null, "/error/404"),
                    NavItem.link("nav.serverError", null, "/error/500"),
                    NavItem.link("nav.expired", null, "/error/expired")),
            NavItem.link("nav.theme", "pi-palette", "/settings/theme"));

    public List<NavItem> getItems() {
        return items;
    }
}
