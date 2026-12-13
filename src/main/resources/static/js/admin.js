'use strict';

/*
 * Admin dialog: employees (עובדים), job roles (תפקידים), package types (סוגי אריזה) and app users.
 * Loaded before app.js; uses its helpers ($, api, t, snack, renderUsers, refreshSettings) only at call time.
 */

const ROLE_FIELDS = ['WORK_MANAGER', 'STOREKEEPER', 'FORKLIFT_OPERATORS', 'WORKERS'];
const FIELD_LABEL = {WORK_MANAGER: 'workManager', STOREKEEPER: 'storekeeperName', FORKLIFT_OPERATORS: 'forkliftOperators', WORKERS: 'workers'};
const ICONS = ['forklift', 'engineering', 'warehouse', 'construction', 'fact_check', 'badge', 'person', 'groups',
    'supervisor_account', 'support_agent', 'handyman', 'security', 'cleaning_services', 'local_shipping',
    'directions_boat', 'directions_car', 'inventory_2', 'pallet', 'grid_on', 'package_2', 'deployed_code', 'shelves',
    'propane_tank', 'oil_barrel', 'crib', 'view_in_ar', 'widgets', 'category', 'luggage', 'conveyor_belt', 'scale', 'label',
    'work', 'star', 'bolt'];

let adminTab = 'employees';
let empFilter = null;          // role id or null
let editingEmployee = null;    // employee being edited, null = new

async function openUsers(tab = 'employees') {
    closeMenus();
    await loadDirectory();
    switchTab(tab);
    if (!$('#usersDialog').open) $('#usersDialog').showModal();
}

function switchTab(tab) {
    adminTab = tab;
    document.querySelectorAll('#usersDialog [role=tab]').forEach(b => b.setAttribute('aria-selected', String(b.dataset.tab === tab)));
    document.querySelectorAll('#usersDialog .tab-panel').forEach(p => p.hidden = p.dataset.panel !== tab);
    ({employees: renderEmployees, roles: renderRoles, types: renderTypes, contacts: () => renderContacts(), users: () => renderUsers().catch(e => snack(e.message, true))})[tab]();
}

/** After any change: reload the lists the form uses (people pickers, package types). */
async function directoryChanged() {
    await loadDirectory();
    await refreshSettings();
    renderAllPeople();
}

// ---------------------------------------------------------------- icon picker
function iconButton(icon, fallback) {
    const b = document.createElement('button');
    b.type = 'button';
    b.className = 'icon-choose';
    b.title = t('chooseIcon');
    b.dataset.icon = icon ?? '';
    b.innerHTML = `<span class="msr"></span>`;
    b.firstElementChild.textContent = icon || fallback;
    b.onclick = e => { e.stopPropagation(); openIconPicker(b, fallback); };
    return b;
}

function openIconPicker(button, fallback) {
    const picker = $('#iconPicker');
    picker.innerHTML = '';
    ICONS.forEach(name => {
        const b = document.createElement('button');
        b.type = 'button';
        b.title = name;
        b.className = name === button.dataset.icon ? 'selected' : '';
        b.innerHTML = `<span class="msr">${name}</span>`;
        b.onclick = () => {
            button.dataset.icon = name;
            button.firstElementChild.textContent = name || fallback;
            picker.hidden = true;
        };
        picker.appendChild(b);
    });
    const r = button.getBoundingClientRect();
    picker.hidden = false;
    const top = Math.min(r.bottom + 4, innerHeight - picker.offsetHeight - 8);
    const start = document.dir === 'rtl' ? r.right - picker.offsetWidth : r.left;     // open towards the text
    const left = Math.max(8, Math.min(start, innerWidth - picker.offsetWidth - 8));
    picker.style.top = `${top}px`;
    picker.style.left = `${left}px`;
    // the picker must sit above the modal dialog: move it into the open dialog
    $('#usersDialog').appendChild(picker);
}

// ---------------------------------------------------------------- employees
function renderEmployees() {
    const roles = directory.roles;
    // role filter chips
    const filter = $('#empRoleFilter');
    filter.innerHTML = '';
    const chip = (label, icon, count, id) => {
        const b = document.createElement('button');
        b.type = 'button';
        b.className = 'filter-chip' + (empFilter === id ? ' on' : '');
        b.innerHTML = `<span class="msr"></span><span class="fc-l"></span><span class="fc-n"></span>`;
        b.children[0].textContent = icon;
        b.children[1].textContent = label;
        b.children[2].textContent = count;
        b.onclick = () => { empFilter = id; renderEmployees(); };
        filter.appendChild(b);
    };
    chip(t('employees'), 'groups', directory.employees.length, null);
    roles.forEach(r => chip(r.name, r.icon || 'work', directory.employees.filter(e => e.roleIds.includes(r.id)).length, r.id));

    const q = $('#empSearch').value.trim().toLocaleLowerCase();
    const list = directory.employees
        .filter(e => empFilter === null || e.roleIds.includes(empFilter))
        .filter(e => !q || e.fullName.toLocaleLowerCase().includes(q) || (e.phone ?? '').includes(q));
    const ul = $('#empList');
    ul.innerHTML = '';
    if (!list.length) {
        ul.innerHTML = `<li class="emp-empty"><span class="msr">person_search</span><span></span></li>`;
        ul.firstElementChild.lastElementChild.textContent = t('noEmployees');
    }
    list.forEach(e => {
        const li = document.createElement('li');
        li.className = 'emp' + (e.active ? '' : ' inactive');
        li.innerHTML = `
            <span class="emp-avatar"></span>
            <div class="emp-main">
                <div class="emp-name"><span class="nm"></span></div>
                <div class="emp-roles"></div>
            </div>
            <a class="emp-phone" dir="ltr"></a>
            <button type="button" class="icon-btn small-icon emp-edit"><span class="msr">edit</span></button>
            <button type="button" class="icon-btn small-icon emp-del"><span class="msr">delete</span></button>`;
        $('.emp-avatar', li).textContent = e.fullName.split(' ').map(w => w[0]).slice(0, 2).join('');
        $('.nm', li).textContent = e.fullName;
        if (!e.active) $('.emp-name', li).insertAdjacentHTML('beforeend', `<span class="chip off">${t('inactive')}</span>`);
        const rolesBox = $('.emp-roles', li);
        const empRoles = e.roleIds.map(roleById).filter(Boolean);
        if (!empRoles.length) rolesBox.innerHTML = `<span class="role-chip none">${t('noRoles')}</span>`;
        empRoles.forEach(r => {
            const s = document.createElement('span');
            s.className = 'role-chip';
            s.innerHTML = `<span class="msr"></span><span></span>`;
            s.firstElementChild.textContent = r.icon || 'work';
            s.lastElementChild.textContent = r.name;
            rolesBox.appendChild(s);
        });
        const phone = $('.emp-phone', li);
        if (e.phone) { phone.textContent = e.phone; phone.href = `tel:${e.phone.replace(/[^0-9+]/g, '')}`; } else phone.remove();
        $('.emp-edit', li).title = t('edit');
        $('.emp-edit', li).onclick = () => editEmployee(e);
        $('.emp-del', li).title = t('delete');
        $('.emp-del', li).onclick = () => deleteEmployee(e);
        ul.appendChild(li);
    });
}

function editEmployee(e) {
    editingEmployee = e;
    const f = $('#empForm');
    f.hidden = false;
    $('#empFormTitle').textContent = e ? t('editEmployee') : t('addEmployee');
    f.elements.fullName.value = e?.fullName ?? '';
    f.elements.phone.value = e?.phone ?? '';
    f.elements.active.checked = e?.active ?? true;
    f.querySelectorAll('.field.invalid').forEach(x => x.classList.remove('invalid'));
    const box = $('#empRoles');
    box.innerHTML = '';
    directory.roles.filter(r => r.active || e?.roleIds.includes(r.id)).forEach(r => {
        const label = document.createElement('label');
        label.className = 'role-toggle';
        label.innerHTML = `<input type="checkbox"><span class="msr"></span><span></span>`;
        label.firstElementChild.value = r.id;
        label.firstElementChild.checked = e ? e.roleIds.includes(r.id) : r.id === empFilter;
        label.children[1].textContent = r.icon || 'work';
        label.children[2].textContent = r.name;
        box.appendChild(label);
    });
    f.scrollIntoView({block: 'nearest'});
    f.elements.fullName.focus();
}

async function saveEmployee(ev) {
    ev.preventDefault();
    const f = ev.target;
    const body = {
        fullName: f.elements.fullName.value.trim(),
        phone: f.elements.phone.value.trim() || null,
        active: f.elements.active.checked,
        roleIds: [...$('#empRoles').querySelectorAll('input:checked')].map(i => Number(i.value))
    };
    if (!body.fullName) { f.elements.fullName.closest('.field').classList.add('invalid'); return; }
    try {
        await (editingEmployee
            ? api(`/api/v1/employees/${editingEmployee.id}`, {method: 'PUT', body: JSON.stringify(body)})
            : api('/api/v1/employees', {method: 'POST', body: JSON.stringify(body)}));
        f.hidden = true;
        snack(t('employeeSaved'));
        await directoryChanged();
        renderEmployees();
    } catch (e) {
        Object.keys(e.fields ?? {}).forEach(k => f.elements[k]?.closest('.field')?.classList.add('invalid'));
        snack(e.message, true);
    }
}

async function deleteEmployee(e) {
    if (!confirm(t('confirmDeleteEmployee', e.fullName))) return;
    try {
        await api(`/api/v1/employees/${e.id}`, {method: 'DELETE'});
        snack(t('employeeDeleted'));
        await directoryChanged();
        renderEmployees();
    } catch (err) { snack(err.message, true); }
}

// ---------------------------------------------------------------- job roles
function renderRoles() {
    const body = $('#rolesBody');
    body.innerHTML = '';
    [...directory.roles, null].forEach(r => {
        const tr = document.createElement('tr');
        if (!r) tr.className = 'new-row';
        tr.innerHTML = `
            <td class="c-icon"></td>
            <td><input data-f="name" maxlength="60"></td>
            <td><select data-f="reportField"><option value="">${t('fieldNone')}</option>
                ${ROLE_FIELDS.map(f => `<option value="${f}">${t(FIELD_LABEL[f])}</option>`).join('')}</select></td>
            <td><input type="number" data-f="sortOrder" min="0" max="9999"></td>
            <td class="center"><input type="checkbox" data-f="active"></td>
            <td class="center count"></td>
            <td class="acts"></td>`;
        tr.firstElementChild.appendChild(iconButton(r?.icon, 'work'));
        $('[data-f=name]', tr).value = r?.name ?? '';
        $('[data-f=name]', tr).placeholder = r ? '' : t('addRole');
        $('[data-f=reportField]', tr).value = r?.reportField ?? '';
        $('[data-f=sortOrder]', tr).value = r?.sortOrder ?? '';
        $('[data-f=active]', tr).checked = r?.active ?? true;
        $('.count', tr).textContent = r ? r.employees : '';
        const acts = $('.acts', tr);
        acts.appendChild(actionButton(r ? 'save' : 'add', r ? t('save') : t('addRole'), () => saveRole(r, tr), !r));
        if (r) acts.appendChild(actionButton('delete', t('delete'), () => deleteRole(r)));
        body.appendChild(tr);
    });
}

function actionButton(icon, title, onClick, primary = false) {
    const b = document.createElement('button');
    b.type = 'button';
    b.className = 'icon-btn small-icon' + (primary ? ' primary' : '') + (icon === 'delete' ? ' danger' : '');
    b.title = title;
    b.innerHTML = `<span class="msr">${icon}</span>`;
    b.onclick = onClick;
    return b;
}

async function saveRole(r, tr) {
    const sort = $('[data-f=sortOrder]', tr).value;
    const body = {
        name: $('[data-f=name]', tr).value.trim(),
        icon: $('.icon-choose', tr).dataset.icon || null,
        reportField: $('[data-f=reportField]', tr).value || null,
        sortOrder: sort === '' ? null : Number(sort),
        active: $('[data-f=active]', tr).checked
    };
    if (!body.name) { $('[data-f=name]', tr).focus(); return; }
    try {
        await (r ? api(`/api/v1/job-roles/${r.id}`, {method: 'PUT', body: JSON.stringify(body)})
            : api('/api/v1/job-roles', {method: 'POST', body: JSON.stringify(body)}));
        snack(t('roleSaved'));
        await directoryChanged();
        renderRoles();
    } catch (e) { snack(e.message, true); }
}

async function deleteRole(r) {
    if (!confirm(t('confirmDeleteRole', r.name))) return;
    try {
        await api(`/api/v1/job-roles/${r.id}`, {method: 'DELETE'});
        if (empFilter === r.id) empFilter = null;
        snack(t('roleDeleted'));
        await directoryChanged();
        renderRoles();
    } catch (e) { snack(e.message, true); }
}

// ---------------------------------------------------------------- package types
async function renderTypes() {
    let types;
    try { types = await api('/api/v1/package-types'); } catch (e) { snack(e.message, true); return; }
    const body = $('#typesBody');
    body.innerHTML = '';
    [...types, null].forEach(p => {
        const tr = document.createElement('tr');
        if (!p) tr.className = 'new-row';
        tr.innerHTML = `
            <td class="c-icon"></td>
            <td class="c-code"></td>
            <td><input data-f="name" maxlength="60" dir="rtl"></td>
            <td><input data-f="nameEn" maxlength="60" dir="ltr"></td>
            <td><input data-f="nameRu" maxlength="60" dir="ltr"></td>
            <td><input type="number" data-f="defaultQty" min="1" max="10000" inputmode="numeric"></td>
            <td><input type="number" data-f="sortOrder" min="0" max="9999"></td>
            <td class="center"><input type="checkbox" data-f="active"></td>
            <td class="acts"></td>`;
        tr.firstElementChild.appendChild(iconButton(p?.icon, 'inventory_2'));
        const code = $('.c-code', tr);
        if (p) {
            code.innerHTML = '<b class="mono"></b>';
            code.firstElementChild.textContent = p.code;
        } else {
            code.innerHTML = '<input data-f="code" maxlength="20" dir="ltr" class="mono">';
            code.firstElementChild.placeholder = 'DRUM';
        }
        $('[data-f=name]', tr).value = p?.name ?? '';
        $('[data-f=name]', tr).placeholder = p ? '' : t('addPackageType');
        $('[data-f=nameEn]', tr).value = p?.nameEn ?? '';
        $('[data-f=nameRu]', tr).value = p?.nameRu ?? '';
        $('[data-f=defaultQty]', tr).value = p?.defaultQty ?? '';
        $('[data-f=defaultQty]', tr).placeholder = String(settings.defaultQtyPerLoad);
        $('[data-f=sortOrder]', tr).value = p?.sortOrder ?? '';
        $('[data-f=active]', tr).checked = p?.active ?? true;
        const acts = $('.acts', tr);
        acts.appendChild(actionButton(p ? 'save' : 'add', p ? t('save') : t('addPackageType'), () => saveType(p, tr), !p));
        if (p) acts.appendChild(actionButton('delete', t('delete'), () => deleteType(p)));
        body.appendChild(tr);
    });
}

async function saveType(p, tr) {
    const num = f => $(`[data-f=${f}]`, tr).value === '' ? null : Number($(`[data-f=${f}]`, tr).value);
    const body = {
        code: p ? p.code : $('[data-f=code]', tr).value.trim().toUpperCase(),
        name: $('[data-f=name]', tr).value.trim() || null,
        nameEn: $('[data-f=nameEn]', tr).value.trim() || null,
        nameRu: $('[data-f=nameRu]', tr).value.trim() || null,
        icon: $('.icon-choose', tr).dataset.icon || null,
        defaultQty: num('defaultQty'),
        sortOrder: num('sortOrder'),
        active: $('[data-f=active]', tr).checked
    };
    if (!body.code) { $('[data-f=code]', tr).focus(); return; }
    try {
        await (p ? api(`/api/v1/package-types/${p.id}`, {method: 'PUT', body: JSON.stringify(body)})
            : api('/api/v1/package-types', {method: 'POST', body: JSON.stringify(body)}));
        snack(t('ptSaved'));
        await directoryChanged();
        renderTypes();
    } catch (e) { snack(e.message, true); }
}

async function deleteType(p) {
    if (!confirm(t('confirmDeletePt', p.code))) return;
    try {
        await api(`/api/v1/package-types/${p.id}`, {method: 'DELETE'});
        snack(t('ptDeleted'));
        await directoryChanged();
        renderTypes();
    } catch (e) { snack(e.message, true); }
}

function initAdmin() {
    document.querySelectorAll('#usersDialog [role=tab]').forEach(b => b.onclick = () => switchTab(b.dataset.tab));
    $('#btnAddEmployee').onclick = () => editEmployee(null);
    $('#btnEmpCancel').onclick = () => { $('#empForm').hidden = true; };
    $('#empForm').addEventListener('submit', saveEmployee);
    $('#empSearch').addEventListener('input', renderEmployees);
    document.addEventListener('click', e => {
        if (!e.target.closest('#iconPicker, .icon-choose')) $('#iconPicker').hidden = true;
    });
    $('#usersDialog').addEventListener('close', () => { $('#iconPicker').hidden = true; $('#empForm').hidden = true; });
    document.addEventListener('languagechange', () => { if ($('#usersDialog').open) switchTab(adminTab); });
}
