package com.sio.starter.web;

import java.util.List;

import com.sio.starter.security.CurrentUser;
import com.sio.starter.security.Permission;

/**
 * One entry of the sidebar.
 *
 * @param key      message key of the label
 * @param icon     PrimeIcons class, null for nested entries
 * @param page     view id without .xhtml, null for a group
 * @param section  path prefix that marks the entry as current, e.g. {@code /employees/}
 * @param permission needed to see the entry, null if everyone can
 * @param children nested entries, empty for a link
 */
public record NavItem(String key, String icon, String page, String section, Permission permission,
        List<NavItem> children) {

    static NavItem link(String key, String icon, String page) {
        return new NavItem(key, icon, page, page + ".xhtml", null, List.of());
    }

    static NavItem section(String key, String icon, String page, String section, Permission permission) {
        return new NavItem(key, icon, page, section, permission, List.of());
    }

    static NavItem group(String key, String icon, NavItem... children) {
        return new NavItem(key, icon, null, null, null, List.of(children));
    }

    public boolean isGroup() {
        return !children.isEmpty();
    }

    public boolean isVisible(CurrentUser user) {
        return isGroup() ? children.stream().anyMatch(c -> c.isVisible(user)) : permission == null || user.can(permission);
    }

    public boolean isCurrent(String viewId) {
        return isGroup() ? children.stream().anyMatch(c -> c.isCurrent(viewId)) : viewId.startsWith(section);
    }
}
