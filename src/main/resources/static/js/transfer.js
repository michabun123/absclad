'use strict';

/*
 * Report file: export one report with its photos to a .json file and import it back, on this or another installation.
 *  - An import always creates a NEW DRAFT. It never overwrites a report, and a closed report comes back as a draft.
 *  - The server checks an imported report and every photo exactly like typed ones (same endpoints).
 *  - Photos are sent one by one, so a report with many photos stays below the upload limits of the server.
 * Loaded before app.js; uses its helpers ($, API, api, t, snack, current, readForm, fillForm, loadList) at call time.
 */
const FILE_FORMAT = 'sclad-tally-report';
const FILE_VERSION = 1;

const toDataUrl = blob => new Promise((resolve, reject) => {
    const r = new FileReader();
    r.onload = () => resolve(r.result);
    r.onerror = () => reject(r.error);
    r.readAsDataURL(blob);
});

function dataUrlToBlob(url) {
    const m = /^data:(image\/(?:jpeg|png));base64,(.+)$/.exec(url ?? '');
    if (!m) throw new Error(t('importBad'));
    return new Blob([Uint8Array.from(atob(m[2]), c => c.charCodeAt(0))], {type: m[1]});
}

/** The report is already saved (shareReport), so the form and the server agree. */
async function exportReportFile() {
    snack(t('preparing'));
    try {
        const list = await api(`${API}/${current.id}/photos`);
        const images = [];
        for (const p of list) {
            const res = await fetch(`${API}/${current.id}/photos/${p.id}/image`, {credentials: 'same-origin'});
            if (!res.ok) throw new Error(`HTTP ${res.status}`);          // never write a file with a photo missing
            images.push({lineNo: p.lineNo, caption: p.caption, data: await toDataUrl(await res.blob())});
        }
        const content = {format: FILE_FORMAT, version: FILE_VERSION, exportedAt: new Date().toISOString(),
            source: {id: current.id, status: current.status, createdBy: current.createdBy}, report: readForm(), photos: images};
        const name = (current.containerNumber || 'report').replace(/[^A-Za-z0-9_-]/g, '_');
        downloadFile(new File([JSON.stringify(content, null, 2)], `tally-${name}-${current.id}.json`, {type: 'application/json'}));
        snack(t('downloaded'));
    } catch (e) { snack(e.message, true); }
}

async function importReportFile(file) {
    let content;
    try { content = JSON.parse(await file.text()); } catch (e) { content = null; }
    if (content?.format !== FILE_FORMAT || content.version !== FILE_VERSION || typeof content.report !== 'object' || !content.report) {
        return snack(t('importBad'), true);
    }
    snack(t('importing'));
    try {
        const body = JSON.stringify(content.report);
        const created = await api(API, {method: 'POST', body});
        // creating fills empty fields (start time, storekeeper) with "now" and "me": put the file's own values back
        const saved = await api(`${API}/${created.id}`, {method: 'PUT', body});
        let failed = 0;
        for (const p of Array.isArray(content.photos) ? content.photos : []) {
            try { await uploadImported(saved.id, p); } catch (e) { failed++; }
        }
        fillForm(saved);
        closeDrawerOnMobile();
        await loadList().catch(() => {});
        failed ? snack(t('importPhotos', failed), true) : snack(t('imported'));
    } catch (e) { snack(e.message, true); }
}

async function uploadImported(reportId, photo) {
    const fd = new FormData();
    fd.append('file', dataUrlToBlob(photo.data), 'photo');
    if (photo.lineNo) fd.append('lineNo', photo.lineNo);
    if (photo.caption) fd.append('caption', photo.caption);
    const res = await fetch(`${API}/${reportId}/photos`, {method: 'POST', body: fd, credentials: 'same-origin',
        headers: {'X-XSRF-TOKEN': decodeURIComponent(csrfToken() ?? ''), 'Accept-Language': lang}});
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
}

function initTransfer() {
    const input = $('#importFile');
    $('#btnImport').onclick = () => input.click();
    input.addEventListener('change', async () => {
        const file = input.files[0];
        input.value = '';                                     // the same file can be chosen again
        if (file) await importReportFile(file);
    });
}
