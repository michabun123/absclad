'use strict';

/*
 * Calculator. Remembers the form field the clerk last tapped (a count cell, pallets, qty per load, …) and can put
 * the result straight into it. The expression is parsed by a small recursive-descent parser — never eval().
 * Loaded before app.js; uses its helpers ($, t, snack, form) only at call time.
 */

let calcTarget = null;
let calcExpr = '';

const CALC_KEYS = ['C', '⌫', '(', ')', '7', '8', '9', '÷', '4', '5', '6', '×', '1', '2', '3', '−', '0', '.', '=', '+'];
const CALC_OPS = {'÷': '/', '×': '*', '−': '-', '+': '+'};

/** Evaluates + − × ÷ and brackets with the usual precedence; returns NaN on a malformed expression. */
function calculate(expr) {
    const tokens = expr.replace(/[÷×−]/g, c => CALC_OPS[c]).match(/\d*\.?\d+|[-+*/()]/g) ?? [];
    let i = 0;
    const peek = () => tokens[i];
    const next = () => tokens[i++];
    function primary() {
        const tok = next();
        if (tok === '-') return -primary();
        if (tok === '+') return primary();
        if (tok === '(') {
            const v = sum();
            if (next() !== ')') throw new Error('bracket');
            return v;
        }
        const n = Number(tok);
        if (tok === undefined || Number.isNaN(n)) throw new Error('number');
        return n;
    }
    function product() {
        let v = primary();
        while (peek() === '*' || peek() === '/') v = next() === '*' ? v * primary() : v / primary();
        return v;
    }
    function sum() {
        let v = product();
        while (peek() === '+' || peek() === '-') v = next() === '+' ? v + product() : v - product();
        return v;
    }
    try {
        if (!tokens.length) return 0;
        const v = sum();
        return i === tokens.length && Number.isFinite(v) ? Math.round(v * 1e9) / 1e9 : NaN;
    } catch (e) {
        return NaN;
    }
}

const formatNumber = v => Number.isNaN(v) ? t('calcError') : v.toLocaleString('en-US', {maximumFractionDigits: 6});

function renderCalc() {
    $('#calcExpr').textContent = calcExpr || ' ';
    $('#calcResult').textContent = formatNumber(calculate(calcExpr));
    const name = targetName(calcTarget);
    $('#calcTarget').textContent = name ? t('insertInto', name) : t('noTarget');
    $('#btnCalcInsert').disabled = !calcTarget || form.classList.contains('readonly') || Number.isNaN(calculate(calcExpr));
}

/** "Line 3 · column 2", "Pallets · line 1", or the field's own label. */
function targetName(el) {
    if (!el) return '';
    const tr = el.closest('tr[data-line]');
    if (el.dataset.c !== undefined) return `${t('lineShort')} ${tr.dataset.line} · #${Number(el.dataset.c) + 1}`;
    if (el.dataset.f && tr) return `${t(el.dataset.f)} · ${t('lineShort')} ${tr.dataset.line}`;
    return el.closest('.field')?.querySelector('label')?.textContent ?? el.getAttribute('aria-label') ?? '';
}

function calcPress(key) {
    if (key === 'C') calcExpr = '';
    else if (key === '⌫') calcExpr = calcExpr.slice(0, -1);
    else if (key === '=') {
        const v = calculate(calcExpr);
        if (!Number.isNaN(v)) calcExpr = String(v);
    } else calcExpr += key;
    renderCalc();
}

function openCalc() {
    const v = calcTarget?.value?.trim();
    calcExpr = v && !Number.isNaN(Number(v)) ? v : '';
    renderCalc();
    $('#calcDialog').showModal();
}

function insertCalcResult() {
    const v = calculate(calcExpr);
    if (!calcTarget || Number.isNaN(v) || form.classList.contains('readonly')) return;
    calcTarget.value = calcTarget.type === 'number' && !calcTarget.step ? Math.round(v) : v;
    calcTarget.dispatchEvent(new Event('input', {bubbles: true}));      // totals / pallets update as if typed
    calcTarget.dispatchEvent(new Event('change', {bubbles: true}));
    $('#calcDialog').close();
    calcTarget.focus();
    snack(t('inserted'));
}

function initCalc() {
    const keys = $('#calcKeys');
    CALC_KEYS.forEach(k => {
        const b = document.createElement('button');
        b.type = 'button';
        b.textContent = k;
        b.className = 'calc-key' + (CALC_OPS[k] || k === '(' || k === ')' ? ' op' : '')
            + (k === '=' ? ' eq' : '') + (k === 'C' || k === '⌫' ? ' fn' : '');
        b.onclick = () => calcPress(k);
        keys.appendChild(b);
    });
    // the last editable form field the user touched becomes the target
    form.addEventListener('focusin', e => {
        if (e.target.matches('input:not([type=hidden]):not([type=radio]):not([type=checkbox]):not([type=date]):not([type=time]):not(.people-input)')) {
            calcTarget = e.target;
        }
    });
    $('#btnCalc').onclick = openCalc;
    $('#btnCalcClose').onclick = () => $('#calcDialog').close();
    $('#btnCalcInsert').onclick = insertCalcResult;
    $('#calcDialog').addEventListener('keydown', e => {
        const map = {'*': '×', '/': '÷', '-': '−', '+': '+', Enter: '=', '=': '=', Backspace: '⌫', Delete: 'C', c: 'C'};
        const key = /^[0-9.()]$/.test(e.key) ? e.key : map[e.key];
        if (!key) return;
        e.preventDefault();
        calcPress(key);
    });
}
