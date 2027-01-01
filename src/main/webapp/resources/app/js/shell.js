/* Sidebar and light/dark button. Loaded in the head: the part up to DOMContentLoaded runs before the first paint. */
(() => {
    const KEY = 'starter.sidebar';
    const root = document.documentElement;
    const desktop = window.matchMedia('(min-width: 992px)');

    const read = () => { try { return localStorage.getItem(KEY); } catch { return null; } };
    const write = value => { try { localStorage.setItem(KEY, value); } catch { /* private mode */ } };

    root.classList.toggle('sidebar-collapsed', read() === 'collapsed');

    document.addEventListener('DOMContentLoaded', () => {
        const toggle = document.querySelector('[data-sidebar-toggle]');
        const sidebar = document.getElementById('sidebar');

        const isOpen = () => desktop.matches
            ? !root.classList.contains('sidebar-collapsed')
            : root.classList.contains('sidebar-open');
        const sync = () => toggle.setAttribute('aria-expanded', String(isOpen()));

        const setCollapsed = collapsed => {
            root.classList.toggle('sidebar-collapsed', collapsed);
            write(collapsed ? 'collapsed' : 'expanded');
            sync();
        };
        const setDrawer = open => {
            root.classList.toggle('sidebar-open', open);
            document.querySelector('.shell-main').inert = open;
            sync();
            (open ? sidebar.querySelector('.current, a') : toggle).focus();
        };

        toggle.addEventListener('click', () => desktop.matches ? setCollapsed(isOpen()) : setDrawer(!isOpen()));
        document.querySelector('[data-sidebar-close]').addEventListener('click', () => setDrawer(false));
        document.addEventListener('keydown', e => {
            if (e.key === 'Escape' && root.classList.contains('sidebar-open')) {
                setDrawer(false);
            }
        });
        desktop.addEventListener('change', () => {
            root.classList.remove('sidebar-open');
            document.querySelector('.shell-main').inert = false;
            sync();
        });

        sidebar.addEventListener('click', e => {
            const group = e.target.closest('[data-nav-group]');
            if (!group) {
                return;
            }
            // Only icons are visible: show the whole sidebar with this group open.
            if (desktop.matches && root.classList.contains('sidebar-collapsed')) {
                setCollapsed(false);
                group.setAttribute('aria-expanded', 'true');
            } else {
                group.setAttribute('aria-expanded', String(group.getAttribute('aria-expanded') !== 'true'));
            }
        });
        sync();

        const scheme = document.querySelector('[data-scheme-toggle]');
        const systemDark = window.matchMedia('(prefers-color-scheme: dark)');
        const isDark = () => {
            const chosen = window.PrimeFacesTheme.load().scheme;
            return chosen ? chosen === 'dark' : systemDark.matches;
        };
        const showScheme = () => {
            scheme.querySelector('.pi').className = isDark() ? 'pi pi-sun' : 'pi pi-moon';
        };
        scheme.addEventListener('click', () => {
            const settings = window.PrimeFacesTheme.load();
            settings.scheme = isDark() ? 'light' : 'dark';
            window.PrimeFacesTheme.save(settings);
            document.dispatchEvent(new CustomEvent('p-theme-change'));
        });
        document.addEventListener('p-theme-change', showScheme);
        systemDark.addEventListener('change', showScheme);
        showScheme();
    });
})();
