'use strict';
/* Up / down arrows: one tap to the top or the bottom of a long page. Hidden when the page fits the screen. */
(() => {
    const box = document.getElementById('scrollArrows'), up = document.getElementById('btnTop'), down = document.getElementById('btnBottom');
    const page = document.documentElement, NEAR = 120;             // closer than this to an end: the arrow has nothing to do
    const look = () => {
        up.disabled = window.scrollY <= NEAR;
        down.disabled = page.scrollHeight - window.innerHeight - window.scrollY <= NEAR;
        box.hidden = up.disabled && down.disabled;
    };
    const go = top => window.scrollTo({top, behavior: window.matchMedia('(prefers-reduced-motion: reduce)').matches ? 'auto' : 'smooth'});
    up.addEventListener('click', () => go(0));
    down.addEventListener('click', () => go(page.scrollHeight));
    window.addEventListener('scroll', look, {passive: true});
    window.addEventListener('resize', look);
    new ResizeObserver(look).observe(document.body);               // another report, a longer table
    look();
})();
