'use strict';

/*
 * "Send by e-mail" with the address book (secretary, office, customs agent…).
 *  - Server mail configured (settings.mailEnabled): the server sends the PDF / Word as an attachment.
 *  - Otherwise: the phone's share sheet (Gmail / Outlook) with the file attached and the addresses copied to the
 *    clipboard; on a computer the file is downloaded and the mail app opens with the addresses filled in.
 * Loaded before app.js; uses its helpers ($, api, API, t, snack, current, settings, fetchExport…) at call time.
 */

let mailContacts = JSON.parse(localStorage.getItem('sclad.mailContacts') || '[]');
const EMAIL_RE = /^[^\s@,;]+@[^\s@,;]+\.[^\s@,;]+$/;

async function loadMailContacts() {
    try {
        mailContacts = await api('/api/v1/mail-contacts');
        localStorage.setItem('sclad.mailContacts', JSON.stringify(mailContacts));
    } catch (e) { /* offline: cached list */ }
}

async function openMailDialog() {
    await loadMailContacts();
    const f = $('#mailForm');
    f.reset();
    f.querySelectorAll('.field.invalid').forEach(x => x.classList.remove('invalid'));
    $('#mailReport').innerHTML = '<span class="msr">description</span><span></span>';
    $('#mailReport').lastElementChild.textContent = shareText().split('\n').slice(0, 2).join(' · ');

    const box = $('#mailContacts');
    box.innerHTML = '';
    mailContacts.filter(c => c.active).forEach(c => {
        const label = document.createElement('label');
        label.className = 'mail-chip';
        label.innerHTML = `<input type="checkbox" name="contact"><span class="msr">person</span>
            <span class="mc-text"><span class="mc-name"></span><span class="mc-mail" dir="ltr"></span></span>`;
        label.firstElementChild.value = c.email;
        label.firstElementChild.checked = c.defaultSelected;
        $('.mc-name', label).textContent = c.note ? `${c.name} · ${c.note}` : c.name;
        $('.mc-mail', label).textContent = c.email;
        box.appendChild(label);
    });
    box.hidden = box.children.length === 0;
    $('#mailMode').textContent = t(settings.mailEnabled ? 'mailViaServer' : 'mailViaApp');
    $('#mailMode').className = 'mail-mode ' + (settings.mailEnabled ? 'server' : 'app');
    $('#mailDialog').showModal();
}

function chosenAddresses() {
    const ticked = [...document.querySelectorAll('#mailContacts input:checked')].map(i => i.value);
    const typed = $('#mailForm').elements.to.value.split(/[,;\s]+/).map(s => s.trim()).filter(Boolean);
    return {list: [...new Set([...ticked, ...typed].map(a => a.toLowerCase()))], bad: typed.find(a => !EMAIL_RE.test(a))};
}

async function sendMail(ev) {
    ev.preventDefault();
    const f = ev.target.elements;
    const {list: to, bad} = chosenAddresses();
    const toField = f.to.closest('.field');
    toField.classList.remove('invalid');
    if (bad) { toField.classList.add('invalid'); snack(t('badEmail', bad), true); return; }
    if (!to.length) { toField.classList.add('invalid'); snack(t('chooseRecipient'), true); return; }
    if (to.length > 10) { snack(t('badEmail', to.slice(10).join(', ')), true); return; }
    const format = f.format.value;
    const submit = ev.target.querySelector('[type=submit]');
    submit.disabled = true;
    try {
        if (settings.mailEnabled) {
            await api(`${API}/${current.id}/email`, {method: 'POST', body: JSON.stringify({to, message: f.message.value, format})});
            $('#mailDialog').close();
            snack(t('emailSent'));
            return;
        }
        // no server mail: hand the file to the phone / computer mail app
        snack(t('preparing'));
        const file = await fetchExport(format);
        const subject = `${t('appTitle')} ${current.containerNumber}`;
        const text = [f.message.value.trim(), shareText()].filter(Boolean).join('\n\n');
        $('#mailDialog').close();
        if (navigator.canShare?.({files: [file]})) {
            await navigator.clipboard?.writeText(to.join(', ')).catch(() => {});
            snack(t('addressesCopied'));
            try { await navigator.share({files: [file], title: subject, text}); } catch (e) { /* closed */ }
            return;
        }
        downloadFile(file);
        location.href = `mailto:${to.map(encodeURIComponent).join(',')}?subject=${encodeURIComponent(subject)}`
            + `&body=${encodeURIComponent(text)}`;
        snack(t('attachHint'));
    } catch (e) {
        snack(e.message, true);
    } finally {
        submit.disabled = false;
    }
}

// ---------------------------------------------------------------- admin tab "אנשי קשר למייל"
async function renderContacts() {
    await loadMailContacts();
    const body = $('#contactsBody');
    body.innerHTML = '';
    [...mailContacts, null].forEach(c => {
        const tr = document.createElement('tr');
        if (!c) tr.className = 'new-row';
        tr.innerHTML = `
            <td><input data-f="name" maxlength="100"></td>
            <td><input data-f="email" maxlength="254" dir="ltr" type="email" inputmode="email"></td>
            <td><input data-f="note" maxlength="100"></td>
            <td class="center"><input type="checkbox" data-f="defaultSelected"></td>
            <td class="center"><input type="checkbox" data-f="active"></td>
            <td class="acts"></td>`;
        $('[data-f=name]', tr).value = c?.name ?? '';
        $('[data-f=name]', tr).placeholder = c ? '' : t('addContact');
        $('[data-f=email]', tr).value = c?.email ?? '';
        $('[data-f=email]', tr).placeholder = c ? '' : 'office@example.com';
        $('[data-f=note]', tr).value = c?.note ?? '';
        $('[data-f=defaultSelected]', tr).checked = c?.defaultSelected ?? false;
        $('[data-f=active]', tr).checked = c?.active ?? true;
        const acts = $('.acts', tr);
        acts.appendChild(actionButton(c ? 'save' : 'add', c ? t('save') : t('addContact'), () => saveContact(c, tr), !c));
        if (c) acts.appendChild(actionButton('delete', t('delete'), () => deleteContact(c)));
        body.appendChild(tr);
    });
}

async function saveContact(c, tr) {
    const body = {
        name: $('[data-f=name]', tr).value.trim(),
        email: $('[data-f=email]', tr).value.trim(),
        note: $('[data-f=note]', tr).value.trim() || null,
        defaultSelected: $('[data-f=defaultSelected]', tr).checked,
        active: $('[data-f=active]', tr).checked
    };
    if (!body.name) { $('[data-f=name]', tr).focus(); return; }
    if (!EMAIL_RE.test(body.email)) { snack(t('badEmail', body.email), true); $('[data-f=email]', tr).focus(); return; }
    try {
        await (c ? api(`/api/v1/mail-contacts/${c.id}`, {method: 'PUT', body: JSON.stringify(body)})
            : api('/api/v1/mail-contacts', {method: 'POST', body: JSON.stringify(body)}));
        snack(t('contactSaved'));
        renderContacts();
    } catch (e) { snack(e.message, true); }
}

async function deleteContact(c) {
    if (!confirm(t('confirmDeleteContact', c.name))) return;
    try {
        await api(`/api/v1/mail-contacts/${c.id}`, {method: 'DELETE'});
        snack(t('contactDeleted'));
        renderContacts();
    } catch (e) { snack(e.message, true); }
}

function initMail() {
    $('#mailForm').addEventListener('submit', sendMail);
    $('#btnMailClose').onclick = () => $('#mailDialog').close();
    $('#btnMailCancel').onclick = () => $('#mailDialog').close();
}
