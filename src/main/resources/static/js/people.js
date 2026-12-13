'use strict';

/*
 * People pickers for מנהל עבודה / מחסנאי / מלגזנים / פועלים.
 * Each field shows the chosen names as chips. Typing suggests employees whose job role fills that field (then all
 * other employees); any free text can be added too. The names are stored as plain text ("Avi, Moshe") in a hidden
 * input, so reports never change when an employee is renamed or deleted later.
 * Loaded before app.js; uses its helpers ($, api, t, snack, me) only at call time.
 */

/** Job roles + employees, cached for offline use. */
let directory = JSON.parse(localStorage.getItem('sclad.directory') || 'null') ?? {roles: [], employees: []};

async function loadDirectory() {
    try {
        const [roles, employees] = await Promise.all([api('/api/v1/job-roles'), api('/api/v1/employees')]);
        directory = {roles, employees};
        localStorage.setItem('sclad.directory', JSON.stringify(directory));
    } catch (e) { /* offline: keep the cached copy */ }
}

const PEOPLE_LIMIT = {WORK_MANAGER: 200, STOREKEEPER: 200, FORKLIFT_OPERATORS: 500, WORKERS: 500};
const splitNames = v => (v ?? '').split(',').map(s => s.trim()).filter(Boolean);
const sameName = (a, b) => a.localeCompare(b, undefined, {sensitivity: 'base'}) === 0;
const roleById = id => directory.roles.find(r => r.id === id);

/** Employees for a report field: those with a matching active role first, then everybody else who is active. */
function peopleCandidates(field) {
    const fieldRoles = new Set(directory.roles.filter(r => r.active && r.reportField === field).map(r => r.id));
    const active = directory.employees.filter(e => e.active);
    const matching = active.filter(e => e.roleIds.some(id => fieldRoles.has(id)));
    return {matching, others: active.filter(e => !matching.includes(e))};
}

/** The icon of the employee's role for this field (else any role, else a plain person). */
function personIcon(name, field) {
    const emp = directory.employees.find(e => sameName(e.fullName, name));
    if (!emp) return 'person';
    const roles = emp.roleIds.map(roleById).filter(Boolean);
    return (roles.find(r => r.reportField === field) ?? roles[0])?.icon || 'person';
}

function getPeople(box) {
    return splitNames($('input[type=hidden]', box).value);
}

function setPeople(box, names) {
    const max = Number(box.dataset.max) || 0;
    let list = [];
    names.forEach(n => { if (!list.some(x => sameName(x, n))) list.push(n); });
    if (max && list.length > max) list = list.slice(-max);       // single-person field: the new name replaces the old one
    const value = list.join(', ');
    if (value.length > (PEOPLE_LIMIT[box.dataset.field] ?? 500)) {
        snack(t('tooManyNames'), true);
        return false;
    }
    $('input[type=hidden]', box).value = value;
    renderPeopleChips(box);
    return true;
}

function addPerson(box, raw) {
    const name = (raw ?? '').replace(/,/g, ' ').replace(/\s+/g, ' ').trim();
    const input = $('.people-input', box);
    input.value = '';
    if (name) setPeople(box, [...getPeople(box), name]);
    renderPeopleMenu(box);
}

function renderPeopleChips(box) {
    const wrap = $('.people-chips', box);
    wrap.innerHTML = '';
    getPeople(box).forEach(name => {
        const chip = document.createElement('span');
        chip.className = 'person-chip';
        chip.innerHTML = `<span class="msr"></span><span class="nm"></span>
            <button type="button" class="chip-x"><span class="msr">close</span></button>`;
        chip.firstElementChild.textContent = personIcon(name, box.dataset.field);
        $('.nm', chip).textContent = name;
        const x = $('.chip-x', chip);
        x.title = x.ariaLabel = t('removePerson', name);
        x.onclick = e => {
            e.stopPropagation();
            setPeople(box, getPeople(box).filter(n => n !== name));
            $('.people-input', box).focus();
        };
        wrap.appendChild(chip);
    });
    box.classList.toggle('has-people', wrap.children.length > 0);
}

function renderAllPeople() {
    document.querySelectorAll('.field.people').forEach(renderPeopleChips);
}

function renderPeopleMenu(box) {
    const menu = $('.people-menu', box);
    const input = $('.people-input', box);
    if (document.activeElement !== input || form.classList.contains('readonly')) { menu.hidden = true; return; }
    const q = input.value.trim().toLocaleLowerCase();
    const chosen = getPeople(box);
    const {matching, others} = peopleCandidates(box.dataset.field);
    const fits = e => !chosen.some(n => sameName(n, e.fullName)) && (!q || e.fullName.toLocaleLowerCase().includes(q));
    // without typing: only the people of this role; while typing: everybody who matches
    const list = [...matching.filter(fits), ...(q ? others.filter(fits) : [])].slice(0, 40);

    menu.innerHTML = '';
    const item = (icon, text, sub, onPick, cls = '') => {
        const li = document.createElement('li');
        li.setAttribute('role', 'option');
        li.className = cls;
        li.innerHTML = `<span class="msr"></span><span class="pm-text"><span class="pm-name"></span><span class="pm-sub"></span></span>`;
        li.firstElementChild.textContent = icon;
        $('.pm-name', li).textContent = text;
        $('.pm-sub', li).textContent = sub ?? '';
        li.onclick = onPick;
        menu.appendChild(li);
    };
    if (q && !directory.employees.some(e => sameName(e.fullName, input.value.trim()))) {
        item('person_add', t('addFree', input.value.trim()), '', () => addPerson(box, input.value), 'free');
    }
    list.forEach(e => item(personIcon(e.fullName, box.dataset.field), e.fullName,
        e.roleIds.map(roleById).filter(Boolean).map(r => r.name).join(' · '), () => addPerson(box, e.fullName),
        matching.includes(e) ? '' : 'other'));
    if (me?.role === 'ADMIN') {
        item('manage_accounts', t('manageEmployees'), '', () => { input.blur(); openUsers('employees'); }, 'manage');
    }
    menu.querySelector('li')?.classList.add('hl');
    menu.hidden = menu.children.length === 0;
}

function moveHighlight(menu, step) {
    const items = [...menu.querySelectorAll('li')];
    if (!items.length) return;
    const i = items.findIndex(li => li.classList.contains('hl'));
    items[i]?.classList.remove('hl');
    const next = items[(i + step + items.length) % items.length];
    next.classList.add('hl');
    next.scrollIntoView({block: 'nearest'});
}

function initPeople() {
    document.querySelectorAll('.field.people').forEach(box => {
        const input = $('.people-input', box);
        const menu = $('.people-menu', box);
        input.addEventListener('focus', () => { box.classList.add('focused'); renderPeopleMenu(box); });
        input.addEventListener('input', () => renderPeopleMenu(box));
        input.addEventListener('blur', () => {
            box.classList.remove('focused');
            if (input.value.trim()) addPerson(box, input.value);     // typed but not confirmed: keep it as free text
            menu.hidden = true;
        });
        input.addEventListener('keydown', e => {
            if (e.key === 'Enter' || e.key === ',') {
                e.preventDefault();
                const hl = menu.hidden ? null : $('li.hl', menu);
                if (hl && !hl.classList.contains('manage')) hl.click();
                else addPerson(box, input.value);
            } else if (e.key === 'Backspace' && !input.value) {
                setPeople(box, getPeople(box).slice(0, -1));
            } else if (e.key === 'ArrowDown' || e.key === 'ArrowUp') {
                e.preventDefault();
                moveHighlight(menu, e.key === 'ArrowDown' ? 1 : -1);
            } else if (e.key === 'Escape') {
                menu.hidden = true;
            }
        });
        // picking from the list must not blur the input first
        menu.addEventListener('pointerdown', e => e.preventDefault());
        box.addEventListener('click', e => {
            if (!e.target.closest('.people-menu, .chip-x') && !form.classList.contains('readonly')) input.focus();
        });
    });
}
