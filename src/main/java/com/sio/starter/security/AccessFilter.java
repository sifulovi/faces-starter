package com.sio.starter.security;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import jakarta.inject.Inject;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Decides who can open which page. Every page needs a signed-in user unless it is listed as public.
 * Forwarded requests are checked too, because OmniFaces forwards addresses such as /employees/view/3 to their page.
 */
@WebFilter(urlPatterns = "/*", dispatcherTypes = {DispatcherType.REQUEST, DispatcherType.FORWARD})
public class AccessFilter extends HttpFilter {

    private static final long serialVersionUID = 1L;
    private static final String PASSWORD_PAGE = "/account/password";

    private static final List<String> PUBLIC = List.of(
            "/login", "/error/", "/jakarta.faces.resource/", "/webjars/", "/resources/");

    /** The first matching prefix decides; other pages are open to every signed-in user. */
    private static final Map<String, Permission> PAGES = new LinkedHashMap<>();
    static {
        PAGES.put("/employees/form", Permission.EMPLOYEE_EDIT);
        PAGES.put("/employees/", Permission.EMPLOYEE_VIEW);
        PAGES.put("/admin/user", Permission.USER_MANAGE);
        PAGES.put("/admin/role", Permission.ROLE_MANAGE);
    }

    @Inject
    private CurrentUser user;
    @Inject
    private LoginService loginService;

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        String path = request.getServletPath() + (request.getPathInfo() == null ? "" : request.getPathInfo());
        if (PUBLIC.stream().anyMatch(p -> p.endsWith("/") ? path.startsWith(p) : path.equals(p) || path.equals(p + ".xhtml"))) {
            chain.doFilter(request, response);
            return;
        }

        // Pages show personal data: the back button must not bring them up again after signing out.
        response.setHeader("Cache-Control", "no-store");

        Optional<UserPrincipal> principal = user.principal();
        if (principal.isEmpty() || !loginService.isCurrent(principal.get())) {
            if (principal.isPresent()) {
                signOut(request);
            }
            if (isAjax(request)) {
                redirectAjax(request, response, "/error/expired");
            } else if (principal.isPresent() || "POST".equals(request.getMethod())) {
                response.sendRedirect(request.getContextPath() + "/error/expired");
            } else {
                request.authenticate(response); // remembers the page and goes to the login page
            }
            return;
        }

        if (principal.get().isMustChangePassword() && !path.startsWith(PASSWORD_PAGE)) {
            if (isAjax(request)) {
                redirectAjax(request, response, PASSWORD_PAGE);
            } else {
                response.sendRedirect(request.getContextPath() + PASSWORD_PAGE);
            }
            return;
        }

        Optional<Permission> required = PAGES.entrySet().stream()
                .filter(e -> path.startsWith(e.getKey())).map(Map.Entry::getValue).findFirst();
        if (required.isPresent() && !user.can(required.get())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        chain.doFilter(request, response);
    }

    static void signOut(HttpServletRequest request) throws ServletException {
        request.logout();
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    private static boolean isAjax(HttpServletRequest request) {
        return "partial/ajax".equals(request.getHeader("Faces-Request"));
    }

    private static void redirectAjax(HttpServletRequest request, HttpServletResponse response, String page) throws IOException {
        response.setContentType("text/xml");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("<?xml version=\"1.0\" encoding=\"UTF-8\"?><partial-response id=\"j_id1\"><redirect url=\""
                + request.getContextPath() + page + "\"></redirect></partial-response>");
    }
}
