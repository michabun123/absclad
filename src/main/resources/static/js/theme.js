'use strict';

/*
 * Light / dark theme. Loaded in <head> before the stylesheet, so a dark screen never flashes white.
 * The choice is kept on the device; until the user chooses, the theme follows the device setting.
 */
const THEME_KEY = 'sclad.theme';
const deviceDark = window.matchMedia('(prefers-color-scheme: dark)');
const chosenTheme = () => { const v = localStorage.getItem(THEME_KEY); return v === 'dark' || v === 'light' ? v : null; };
const isDark = () => document.documentElement.dataset.theme === 'dark';

function applyTheme(theme = chosenTheme() ?? (deviceDark.matches ? 'dark' : 'light')) {
    document.documentElement.dataset.theme = theme;
    const meta = document.querySelector('meta[name="theme-color"]');
    if (meta) meta.content = theme === 'dark' ? '#10306e' : '#0842a0';
    document.querySelectorAll('[data-theme-toggle]').forEach(btn => {        // none yet on the first call, from <head>
        btn.querySelector('.msr').textContent = theme === 'dark' ? 'light_mode' : 'dark_mode';
        btn.dataset.i18nTitle = theme === 'dark' ? 'themeLight' : 'themeDark';
        btn.title = t(btn.dataset.i18nTitle);
        btn.setAttribute('aria-label', btn.title);
    });
}

function initTheme() {
    document.querySelectorAll('[data-theme-toggle]').forEach(btn => btn.onclick = () => {
        localStorage.setItem(THEME_KEY, isDark() ? 'light' : 'dark');
        applyTheme();
    });
    deviceDark.addEventListener('change', () => applyTheme());
    window.addEventListener('beforeprint', () => applyTheme('light'));       // paper is white
    window.addEventListener('afterprint', () => applyTheme());
    applyTheme();
}

applyTheme();
