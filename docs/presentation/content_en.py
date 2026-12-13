"""English content of the system document."""
from common import arch, badge, flow, screen, table

TITLE = 'Digital Tally Report — System Overview'
PDF_NAME = 'Tally-Report-System-Overview-EN.pdf'
FOOTER_LEFT = 'Digital Tally Report · System Overview'
FOOTER_RIGHT = 'MN&J Labs · December 2026'

OK, CFG, PLAN = (lambda t='Working': badge('ok', t)), (lambda t='Ready, needs configuration': badge('cfg', t)), \
    (lambda t='Planned': badge('plan', t))


def cover(img):
    return f"""
<section class="cover"><div class="in">
  <img class="logo" src="../../src/main/resources/static/icons/icon-512.png">
  <h1>Digital Tally Report</h1>
  <div class="sub">Counting, recording and sharing container cargo in a bonded warehouse —<br>from the paper form to a live, shared digital report</div>
  <div class="tag">System overview · Architecture · Screen-by-screen walkthrough · Business value</div>
</div>
<div class="shot"><img src="{img}/02-main.jpg"></div>
<div class="meta"><span>Version 1.0 · December 2026</span><span>Live at https://sclad.mnjlabs.com</span></div>
</section>"""


def toc():
    items = [('1', 'Project overview', 'Purpose, problems today, the gap, our solution, value'),
             ('2', 'System architecture and logic', 'Components, data, business rules, roles, workflows'),
             ('3', 'Detailed system walkthrough', '24 real screens in the order of the user journey'),
             ('4', 'Business value', 'Efficiency, transparency, reliability, control, differentiation'),
             ('5', 'Summary', 'Capabilities, status and next steps'),
             ('A', 'Appendix', 'Feature status table, glossary, technical facts')]
    li = ''.join(f'<li><span class="n">{n}</span><span>{t}</span><span class="d">{d}</span></li>' for n, t, d in items)
    return f"""<section class="toc"><h1 class="part" style="break-before:auto">Contents</h1>
<p class="lead">This document describes the Digital Tally Report system as it works today. Every screenshot was taken
from the real running application (the same version that is live in production), filled with fictional demo data.
Each capability is marked {OK()}, {CFG()} or {PLAN()} so the reader always knows what exists now.</p>
<ol>{li}</ol>
<div class="box gray"><h4>How to read the status labels</h4>
{OK()} the feature is built, tested and running in production.<br>
{CFG()} the feature is built, but is switched on only after a setting (for example an e-mail account) is added.<br>
{PLAN()} a proposed next step; it does not exist in the system yet.</div>
</section>"""


def part1(img):
    return f"""
<h1 class="part">1. Project overview</h1>
<h2>1.1 What is the purpose of the system?</h2>
<p class="lead">The Digital Tally Report replaces the paper <b>TALLY REPORT</b> form used in bonded cargo warehouses
(for example at Ashdod port) when a container is unloaded (import) or loaded (export).</p>
<p>During unloading, a tally clerk stands next to the container and counts every load that the forklift brings out:
how many packages of each type (cases, pallets, cages), with which marks and numbers, how many terminal pallets were used,
and what was damaged or missing. That count is the legal and commercial record of what physically entered or left the
warehouse. It is used by the warehouse, the customer, the shipping agent and customs.</p>
<p>The system lets the clerk fill that same form on a phone, tablet or computer, while the system does the arithmetic,
keeps the report safe in the cloud, locks it when the tally is closed, and produces a PDF or Word copy that can be sent
by WhatsApp or e-mail in seconds.</p>

<h2>1.2 What problems exist today?</h2>
<div class="grid2">
  <div class="card"><h4>Manual arithmetic</h4><p>Totals per line, grand totals and pallet counts are added up by hand,
  usually at the end of a long shift. One wrong sum changes the official quantity.</p></div>
  <div class="card"><h4>Handwriting and paper</h4><p>Forms get wet, torn or lost on the quay. Handwriting is hard to read,
  especially container numbers and marks, which leads to disputes and re-checks.</p></div>
  <div class="card"><h4>Slow delivery of information</h4><p>The customer and the office see the result only after the paper
  is brought back, scanned or retyped. A photo in WhatsApp is often the "official" copy.</p></div>
  <div class="card"><h4>No status and no control</h4><p>Nobody knows which tallies are still open, which are finished,
  and whether a finished form was changed afterwards.</p></div>
  <div class="card"><h4>No search and no history</h4><p>Finding a tally from last month means searching binders by
  container number, vessel or customer.</p></div>
  <div class="card"><h4>Mixed-language workforce</h4><p>Clerks and forklift operators speak Hebrew, Russian or English;
  a single-language paper form slows them down.</p></div>
</div>

<h2>1.3 What is missing in current solutions and work processes?</h2>
<ul>
  <li><b>Large warehouse systems (WMS / ERP) are heavy</b>: they need training, desktop terminals and integration projects.
  They do not model the paper tally form that clerks and customs already know, line by line and load by load.</li>
  <li><b>Generic form apps</b> (spreadsheets, form builders) do not understand loads: they cannot "add a load of 15" with
  one tap, grow the columns automatically, or lock the form after closing.</li>
  <li><b>Photos of paper</b> are not data: they cannot be searched, summed or validated.</li>
  <li><b>No single source of truth</b>: the paper, the scan, the retyped Excel file and the WhatsApp photo can all differ.</li>
</ul>

<h2>1.4 How does our system solve these problems?</h2>
{table(['Problem', 'How the system solves it', 'Status'], [
    ['Manual arithmetic', 'Every total, the grand total, the loads count and the pallets count are calculated live as the clerk counts.', OK()],
    ['Counting is slow', 'One tap on an empty cell adds a full load (default 15). The <b>+</b> button adds the next load; <b>− / +</b> change the quantity per load (e.g. 25).', OK()],
    ['Handwriting', 'Typed fields, fixed lists for package type and container size, container number required and checked.', OK()],
    ['Lost paper', 'Reports are saved on the server (AWS cloud, PostgreSQL database) and visible from any device.', OK()],
    ['Changes after closing', '"Close tally" locks the report permanently; the server refuses any later change or deletion.', OK()],
    ['Slow delivery', 'PDF and Word copies in the layout of the paper form; WhatsApp and e-mail buttons on the report.', OK()],
    ['No overview', 'A searchable list of all reports with status (Draft / Closed) and direction (Import / Export).', OK()],
    ['Several languages', 'Hebrew, English and Russian, switchable at any moment with a flag; right-to-left for Hebrew.', OK()],
    ['Bad reception on the quay', 'Installs like an app; opens and shows saved reports without network. Saving needs a connection.', OK()],
])}

<h2>1.5 What value does it provide?</h2>
<div class="grid3">
  <div class="kpi"><b>0</b><span>manual additions — all totals are automatic</span></div>
  <div class="kpi"><b>1 tap</b><span>per load instead of writing a number</span></div>
  <div class="kpi"><b>Seconds</b><span>from closing the tally to sending the PDF</span></div>
</div>
<ul style="margin-top:8pt">
  <li><b>For the tally clerk:</b> faster counting, fewer mistakes, no end-of-shift sums, works in their own language.</li>
  <li><b>For the warehouse manager:</b> sees every open and closed tally, who did it and when, from anywhere.</li>
  <li><b>For the customer and the agent:</b> receives a clean, readable PDF right after unloading.</li>
  <li><b>For the organization:</b> a reliable, locked record that can be searched and shown to customs or in a dispute.</li>
</ul>
"""


ARCH_L = dict(phone='Phone', phone_d='tally clerk on the quay', tablet='Tablet', tablet_d='forklift area / office',
              pc='Computer', pc_d='warehouse office', https='HTTPS (encrypted) · installable web app (PWA)',
              edge='AWS Application Load Balancer', edge_d='certificate for sclad.mnjlabs.com · HTTP → HTTPS redirect',
              app='Tally Report server (Java 21 · Spring Boot 3) on AWS ECS Fargate',
              app_d='one container image, health-checked and restarted automatically',
              modules=['Sign-in & roles', 'Tally reports API', 'Business rules & validation', 'PDF / Word export',
                       'User management', 'Translations he / en / ru', 'E-mail sending (optional)', 'Health & logs'],
              db='PostgreSQL (AWS RDS)', db_d='reports, lines, remarks, users',
              secrets='AWS Secrets Manager', secrets_d='database and admin passwords',
              logs='AWS CloudWatch', logs_d='application logs, 30 days',
              mail='E-mail / WhatsApp', mail_d='from the device; server SMTP optional')


def part2(img):
    return f"""
<h1 class="part">2. System architecture and logic</h1>
<h2>2.1 How the system works — in one paragraph</h2>
<p>The clerk opens the application in a browser (or the installed app icon) on a phone, tablet or computer and signs in.
The screen is the digital version of the paper tally form. Every change is kept on the screen and sent to the server when
the clerk taps <b>Save</b>, exports, shares or closes the tally. The server checks the data, stores it in the database and
returns the saved report. When the clerk taps <b>Close tally</b>, the server fills any missing closing details and locks the
report. Exports (PDF / Word) are produced on the server in the language of the screen.</p>

<h2>2.2 Main components and how they interact</h2>
{arch(ARCH_L)}
<div class="grid2" style="margin-top:8pt">
  <div class="card"><h4>Front end (what the user sees)</h4><p>A single web page with Material Design 3 styling, written in plain
  HTML, CSS and JavaScript. It is a Progressive Web App: it can be installed on the home screen, opens in full screen,
  and keeps the application and the last loaded reports available offline.</p></div>
  <div class="card"><h4>Back end (the server)</h4><p>A Java 21 / Spring Boot 3 application exposing a REST API under
  <code>/api/v1</code>. It holds all business rules, security, validation, translations of messages, and the PDF / Word
  export engine (OpenPDF and Apache POI, with a font that covers Hebrew, Cyrillic and Latin).</p></div>
  <div class="card"><h4>Database</h4><p>PostgreSQL on AWS RDS. The schema is created and upgraded automatically by
  versioned migrations (Flyway), so every release finds the database in the right shape.</p></div>
  <div class="card"><h4>Cloud hosting</h4><p>AWS: a container on ECS Fargate behind the shared Application Load Balancer, HTTPS
  certificate from AWS Certificate Manager, secrets in Secrets Manager, logs in CloudWatch. Address:
  <b>https://sclad.mnjlabs.com</b>.</p></div>
</div>

<h2>2.3 Data model</h2>
{table(['Entity', 'What it holds'], [
    ['<b>Tally report</b>', 'Direction (import / export), page x of y, vessel, work manager, container number and size, storekeeper, customer, forklift operators, seals 1–2, workers, manifest, block, unloading date, start / end time, signature, closed-by name and date, four yes/no checks, status (Draft / Closed), created-by and updated-by.'],
    ['<b>Package line</b> (up to 15)', 'Line number, package type (CASE / PAL / CAGE), marks and numbers, quantity per load, the list of load counts (10 columns by default, growing to 40), terminal pallets / cages. The line total is calculated.'],
    ['<b>Remark</b> (up to 50)', 'Serial number, damage remark, quantity remark.'],
    ['<b>User</b>', 'User name, full name, role (Administrator / Tally clerk), active or not, password (stored only as a secure hash).'],
])}

<h2>2.4 Business logic and rules</h2>
<ul>
  <li><b>Automatic counting.</b> Tapping an empty count cell puts the line's "quantity per load" into it (15 unless changed).
  The <b>+</b> at the end of a line fills the next empty cell. When any line reaches the last column, a new column opens
  automatically, up to 40. Package type and quantity are filled with defaults on the first tap.</li>
  <li><b>Automatic totals.</b> Line total = sum of its loads; grand total; number of loads; total pallets / cages; number of
  used lines. They update on every change and appear in the summary panel at the top.</li>
  <li><b>Automatic details.</b> A new report gets today's date, page 1 of 1, and the signed-in user as storekeeper. The
  start time is set when the first load is counted.</li>
  <li><b>Validation (checked on the server, not only on the screen).</b> Container number is required (max 20 characters);
  page number cannot be larger than page count; line numbers 1–15 and unique; only the configured package types; counts
  cannot be negative; e-mail addresses must be valid.</li>
  <li><b>Closing the tally.</b> Allowed only when the report has at least one package line. Empty closing fields are filled:
  end time = now, closed-by name and signature = the signed-in user, date = today. Status becomes <b>Closed</b>.</li>
  <li><b>Locked after closing.</b> A closed report cannot be edited or deleted — the server rejects the request even if
  someone tries to bypass the screen. Closed reports can still be viewed, printed, exported and shared.</li>
  <li><b>Deleting</b> is possible only for drafts, after a confirmation.</li>
  <li><b>Audit.</b> Each report records who created it and who last changed it; the server log records sign-ins, failed
  sign-ins, creation, updates, closing and deletion with user and time.</li>
</ul>

<h2>2.5 User roles and permissions</h2>
{table(['Action', 'Tally clerk', 'Administrator'], [
    ['Sign in, switch language, install the app', '✔', '✔'],
    ['See and search all reports', '✔', '✔'],
    ['Create and edit draft reports', '✔', '✔'],
    ['Close a tally (lock it)', '✔', '✔'],
    ['Delete a draft report', '✔', '✔'],
    ['Export PDF / Word, print, share by WhatsApp / e-mail', '✔', '✔'],
    ['Edit or delete a closed report', '✘ (nobody)', '✘ (nobody)'],
    ['Manage users: add, change role, deactivate, reset password', '✘', '✔'],
    ['Open the technical API documentation (Swagger)', '✘', '✔'],
])}
<div class="box blue"><h4>Security in short</h4>
Passwords are stored only as BCrypt hashes. Sessions use a secure, HTTP-only cookie; every change is protected against
cross-site request forgery (CSRF token). An administrator cannot disable or demote themselves, so the system always keeps
at least one working administrator. All traffic is HTTPS.</div>

<h2>2.6 Main workflows</h2>
<h3>Import / export tally — from container to customer</h3>
{flow(['Sign in', 'New report', 'Fill shipment details', 'Count loads (tap / +)', 'Remarks', 'Save', 'Close tally', 'PDF / WhatsApp / e-mail'])}
<h3>Report life cycle</h3>
{flow(['Draft — editable, can be deleted', 'Close tally (≥1 line)', 'Closed — locked, view / export / share only'])}
<h3>User administration</h3>
{flow(['Administrator', 'User menu → Users', 'Add user / change role', 'Deactivate or reset password'])}
"""


def part3(img):
    s = []
    s.append(f"""<h1 class="part">3. Detailed system walkthrough</h1>
<p class="lead">The screens are shown in the order a tally clerk meets them during a real shift: sign in, find or create
a report, fill it, count, close and send — followed by the administrator's screens, offline use and the phone layout.</p>
{flow(['Sign in', 'Main screen', 'Report list', 'New report', 'Details & counting', 'Close', 'Export & share', 'Admin', 'Mobile'])}""")

    s.append(screen(1, 'Sign-in screen', f'{img}/01-login.jpg', f"""
<p><b>Purpose:</b> lets only known users into the system. {OK()}</p>
<h4>What the user can do</h4>
<ul><li>Enter user name and password and tap <b>Sign in</b>.</li>
<li>Choose the language with the flags at the bottom (Hebrew, English, Russian) before signing in.</li></ul>
<h4>Value</h4>
<p>Every report is linked to a real person. The session stays open on the device, so the clerk signs in once per shift.</p>"""))

    s.append(screen(2, 'Wrong user name or password', f'{img}/23-loginerr.jpg', f"""
<p>A wrong password shows a clear message in the selected language, without saying which of the two was wrong. {OK()}</p>
<p>Failed attempts are written to the server log with the user name and address, so an administrator can see repeated
attempts.</p>""", layout='mobile'))

    s.append(screen(3, 'Main screen — the digital tally form', f'{img}/02-main.jpg', f"""
<p><b>Purpose:</b> the working screen of the clerk. It mirrors the paper TALLY REPORT, so no retraining is needed. {OK()}</p>
<h4>Areas of the screen</h4>
<ul><li><b>Top bar:</b> menu (report list), app name, the report status chip ("Draft #5"), language flag, full screen,
print and the user menu.</li>
<li><b>Report list</b> (side panel): all reports, newest first, with search.</li>
<li><b>Summary panel:</b> container number, direction, vessel, customer and live totals.</li>
<li><b>Form cards:</b> shipment details, package counting, remarks, closing.</li>
<li><b>Action bar</b> (always visible at the bottom): delete, PDF, Word, WhatsApp, e-mail, close tally, save.</li></ul>""",
        layout='full'))

    s.append(screen(4, 'Report list and search', f'{img}/09-drawer.jpg', f"""
<p><b>Purpose:</b> find any report quickly. {OK()}</p>
<ul><li><b>New report</b> button at the top.</li>
<li>Each report shows the container number, a <b>Draft</b> (blue) or <b>Closed</b> (green) label, direction icon
(↙ import, ↗ export), vessel, customer and date.</li>
<li>Tapping a report opens it in the form.</li></ul>
<h4>Value</h4><p>The manager sees at a glance which tallies are still open and which are finished.</p>""", layout='mobile'))

    s.append(screen(5, 'Search results', f'{img}/19-search.jpg', f"""
<p>Typing in the search field filters the list by <b>container number, vessel or customer</b>. Here "ZIM" finds the draft
export on ZIM SHANGHAI and the closed export on ZIM HAIFA. {OK()}</p>
<p>No more searching through binders: any past tally is found in seconds.</p>""", layout='mobile'))

    s.append(screen(6, 'New report — filled in automatically', f'{img}/10-new.jpg', f"""
<p><b>Purpose:</b> start a tally for a new container with as little typing as possible. {OK()}</p>
<ul><li>Direction is <b>Import</b> by default (one tap to switch to Export).</li>
<li>Page <b>1 / 1</b>, today's <b>unloading date</b> and the signed-in user as <b>storekeeper</b> are already filled.</li>
<li>The start time is recorded automatically when the first load is counted.</li></ul>""", layout='full'))

    s.append(screen(7, 'Summary panel — live totals', f'{img}/03-hero.jpg', f"""
<p>The top of the report always shows the container number, direction, vessel, customer, container size and date, and four live
figures: <b>total packages</b> (297), <b>loads</b> (19), <b>pallets / cages</b> (18) and <b>lines</b> (3). They change
the moment a load is added or a number is corrected. {OK()}</p>
<p><b>Value:</b> the clerk and the manager see the result while counting, not after adding up the paper.</p>""",
        layout='full'))

    s.append(screen(8, 'Shipment details', f'{img}/04-shipment.jpg', f"""
<p><b>Purpose:</b> the header of the paper form. {OK()}</p>
<ul><li><b>Import / Export</b> switch and <b>page x / y</b>.</li>
<li>Vessel, work manager, <b>container number (required)</b>, storekeeper, container size (20', 40', 40' HC, 45'),
customer, forklift operators, seal 1, seal 2, workers, manifest, block, unloading date.</li>
<li>Codes such as container number, seals and manifest are always typed left-to-right, even in the Hebrew screen.</li></ul>""",
        layout='full'))

    s.append(screen(9, 'Package counting — the heart of the system', f'{img}/05-lines.jpg', f"""
<p><b>Purpose:</b> count every load that comes out of (or goes into) the container. {OK()}</p>
<h4>How the clerk works</h4>
<ul><li>Choose the <b>package type</b> (CASE / PAL / CAGE) and type the <b>marks and numbers</b>.</li>
<li><b>Quantity per load</b> starts at 15. The <b>−</b> and <b>+</b> buttons change it (hold to change fast), e.g. 25 for line 2.</li>
<li><b>Tap an empty cell</b> → it is filled with the quantity per load. <b>Tap the + at the end of the line</b> → the next
load is added. Any cell can still be corrected by typing (line 2, last load = 20).</li>
<li>Columns start at 10 like the paper form and <b>open automatically</b> when a line is full (here 13 columns, up to 40).</li>
<li><b>Total</b> per line and <b>terminal pallets / cages</b> per line; the bottom row shows the grand totals (297 / 18).</li>
<li>Up to 15 lines per report, like the paper form.</li></ul>
<h4>Value</h4><p>A full container is counted with taps instead of handwriting, and the totals are always right.</p>""",
        layout='full'))

    s.append(screen(10, 'Remarks', f'{img}/06-remarks.jpg', f"""
<p><b>Purpose:</b> record damage and quantity differences, exactly where the paper form has them. {OK()}</p>
<ul><li>Two columns: <b>damage remarks</b> and <b>quantity remarks</b>, with a serial number.</li>
<li><b>Add row</b> adds more rows; the ✕ removes a row.</li></ul>
<p>These remarks appear in the PDF and Word copies and protect the warehouse in a claim.</p>""", layout='full'))

    s.append(screen(11, 'Finish and closing', f'{img}/07-closing.jpg', f"""
<p><b>Purpose:</b> the bottom of the paper form. {OK()}</p>
<ul><li>Start time, end time, signature, "closed by" name, date.</li>
<li>Four yes / no checks: <b>cleaning done</b>, <b>hazmat labels removed</b>, <b>weighed</b>, <b>sorted</b>.</li>
<li>Fields left empty are filled automatically when the tally is closed.</li></ul>""", layout='full'))

    s.append(screen(12, 'Action bar', f'{img}/08-actions.jpg', f"""
<p>Always visible at the bottom of the screen, so the clerk never has to scroll to save. {OK()}</p>
{table(['Button', 'What it does'], [
    ['<b>Save</b>', 'Sends the report to the server; a short message confirms "Report saved".'],
    ['<b>Close tally</b>', 'Asks for confirmation, saves, then locks the report (see screen 14).'],
    ['<b>PDF</b> / <b>Word</b>', 'Saves and downloads the report as a PDF or an editable Word file.'],
    ['<b>WhatsApp</b> / <b>E-mail</b>', 'On a phone: opens the share sheet with the PDF attached. On a computer: downloads the PDF and opens WhatsApp Web / the mail program with a summary.'],
    ['<b>Delete</b>', 'Deletes a draft after confirmation (hidden for closed reports).'],
])}""", layout='full'))

    s.append(screen(13, 'Validation — mistakes are caught immediately', f'{img}/11-validation.jpg', f"""
<p>Saving a report without a container number marks the field in red and shows "Container number is required". The same
rules are checked again on the server, so wrong data cannot enter the database from any device. {OK()}</p>
<p>This screenshot also shows the automatic counting: one tap on the first cell of line 1 filled <b>15</b>, set the
package type to <b>CASE</b>, recorded the start time and updated the totals.</p>""", layout='full'))

    s.append(screen(14, 'Closed report — locked', f'{img}/12-closed-top.jpg', f"""
<p>After <b>Close tally</b> the status chip turns green (<b>Closed</b>), all fields become read-only, and the Save, Close and
Delete buttons disappear. The report can still be viewed, printed, exported and shared. {OK()}</p>
<p><b>Value:</b> the closed tally is the final, trusted record — nobody can change it later, not even through the API.</p>""",
        layout='full'))

    s.append(screen(15, 'Closed report — closing details filled automatically', f'{img}/13-closed-closing.jpg', f"""
<p>End time, signature, closed-by name and date were completed by the system at closing; the yes / no checks show what was
done. Only the export and share buttons remain. {OK()}</p>""", layout='full'))

    s.append(screen(16, 'PDF export — the official copy', f'{img}/out-pdf-closed.jpg', f"""
<p>One A4 landscape page in the layout of the paper form: blue title bar with status and page, header grid, package table
with totals, remarks, closing details and a footer with the time and user who produced it. {OK()}</p>
<ul><li>Produced in the language of the screen (Hebrew right-to-left, English and Russian left-to-right).</li>
<li>File name is clear: <code>tally-CSNU6620194-2.pdf</code>.</li></ul>""", layout='full'))

    s.append(screen(17, 'Word export — editable copy', f'{img}/out-word-draft.jpg', f"""
<p>The same content as an editable Word (.docx) file, for customers or offices that need to add their own notes. Shown here
as rendered by Microsoft Word. {OK()}</p>
<p class="cap">Known limitation: in Word the footer line moves to a second page; the PDF always fits on one page.</p>""",
        layout='full'))

    s.append(screen(18, 'Sending by e-mail from the server', f'{img}/17-mail.jpg', f"""
<p>When the server has an e-mail account configured, the <b>E-mail</b> button opens this window: recipients (several, separated
by commas), an optional message, and PDF or Word. The server sends the file as an attachment. {CFG()}</p>
<p>Until an e-mail account (for example Amazon SES) is configured, the E-mail button uses the device's own mail app instead,
which already works today.</p>""", layout='mobile'))

    s.append(screen(19, 'Language menu', f'{img}/14-lang.jpg', f"""
<p>The flag in the top bar opens the language menu: <b>Hebrew, English, Russian</b>. The whole interface, the direction of
the page (right-to-left / left-to-right), messages from the server and the exported files switch immediately. The choice is
remembered on the device. {OK()}</p>""", layout='mobile'))

    s.append(screen(20, 'User menu — administrator', f'{img}/15-usermenu.jpg', f"""
<p>Shows who is signed in and their role. An <b>Administrator</b> also sees <b>Users</b>. <b>Sign out</b> ends the session
and clears the saved reports from the device. {OK()}</p>""", layout='mobile'))

    s.append(screen(21, 'User menu — tally clerk', f'{img}/24-clerk.jpg', f"""
<p>A <b>Tally clerk</b> sees only their name and Sign out — user management is not offered, and the server also refuses it
for this role. {OK()}</p>""", layout='mobile'))

    s.append(screen(22, 'User management (administrator only)', f'{img}/16-users.jpg', f"""
<p><b>Purpose:</b> control who can use the system. {OK()}</p>
<ul><li>List of users with user name, full name, role (Administrator / Tally clerk) and Active switch.</li>
<li>Change a role, deactivate a user who left (here "Moshe Peretz"), or type a <b>new password</b> and save the row.</li>
<li><b>Add user</b> form at the bottom (password at least 8 characters).</li>
<li>Protection: an administrator cannot deactivate or demote themselves.</li></ul>""", layout='full'))

    s.append(screen(23, 'Working without network', f'{img}/18-offline.jpg', f"""
<p>When the connection drops, a banner says "You are offline — showing saved data. Saving will work when you reconnect".
The application itself and the reports that were already opened keep working for reading. {OK()}</p>
<p class="cap">Editing offline with automatic upload later is a proposed next step {PLAN()}.</p>""", layout='full'))

    s.append(f"""<div class="screen"><div class="head"><span class="num">24</span><h3>On the phone</h3></div>
<div class="grid3"><div class="shotbox"><img src="{img}/20-mobile-top.jpg"></div>
<div class="shotbox"><img src="{img}/21-mobile-list.jpg"></div>
<div class="shotbox"><img src="{img}/22-mobile-lines.jpg"></div></div>
<div class="expl" style="margin-top:6pt"><p>The same application adapts to a phone screen {OK()}:</p>
<ul><li><b>Left:</b> summary panel and fields stacked; the action bar shows PDF, Word, WhatsApp and E-mail in one row above Save.</li>
<li><b>Middle:</b> the report list slides in from the menu button.</li>
<li><b>Right:</b> the counting table scrolls sideways; − / + and the add-load button are large enough for gloves.</li>
<li>It can be <b>installed</b> on the home screen and opened full screen like a native app.</li></ul></div></div>""")

    s.append(f"""<h2>3.1 How the screens connect</h2>
{table(['From', 'Action', 'To'], [
    ['Sign-in', 'Correct user name and password', 'Main screen with the newest report'],
    ['Report list', 'Tap a report / New report', 'The form (draft or closed)'],
    ['Package counting', 'Tap cell / + / − +', 'Totals and summary panel update'],
    ['Action bar', 'Save', 'Server stores the report; list refreshes'],
    ['Action bar', 'Close tally', 'Closed, read-only report'],
    ['Action bar', 'PDF / Word / WhatsApp / E-mail', 'File download or share sheet'],
    ['User menu', 'Users (administrator)', 'User management window'],
    ['Top bar', 'Flag', 'Whole system in another language'],
])}""")
    return ''.join(s)


def part4(img):
    return f"""
<h1 class="part">4. Business value</h1>
<h2>4.1 How the system improves the work process</h2>
{table(['Step', 'Before (paper)', 'With the Digital Tally Report'], [
    ['Start a tally', 'Find a blank form, copy the header by hand', 'New report with date, page and storekeeper filled in'],
    ['Count loads', 'Write every number', 'One tap per load; columns open by themselves'],
    ['Totals', 'Add up by hand at the end', 'Calculated live, always correct'],
    ['Damage / shortage', 'Free text in a small box', 'Dedicated remark rows that appear in every copy'],
    ['Finish', 'Sign, carry the paper to the office', 'Close tally: locked, signed by the user, time stamped'],
    ['Send to the customer', 'Scan / photo / retype', 'PDF or Word, WhatsApp or e-mail in seconds'],
    ['Find it later', 'Search binders', 'Search by container, vessel or customer'],
])}
<h2>4.2 Main advantages</h2>
<div class="grid2">
  <div class="card"><h4>Efficiency</h4><p>Less writing, no adding up, no retyping and no scanning. The office receives the result
  at the moment the tally is closed.</p></div>
  <div class="card"><h4>Accuracy</h4><p>Automatic totals, fixed lists and server-side validation remove the most common errors:
  wrong sums, unreadable numbers and missing container numbers.</p></div>
  <div class="card"><h4>Transparency</h4><p>Every report shows its status, who created and last changed it, and when it was
  closed. Managers see open and closed tallies in one list.</p></div>
  <div class="card"><h4>Reliability</h4><p>Data is stored in a managed cloud database, not on one device or one sheet of paper.
  The service is health-checked and restarted automatically.</p></div>
  <div class="card"><h4>Control</h4><p>Closed tallies cannot be changed or deleted; only administrators manage users;
  inactive users cannot sign in.</p></div>
  <div class="card"><h4>Accessibility</h4><p>Three languages, phone / tablet / computer, installable, readable without network,
  large touch targets.</p></div>
</div>
<h2>4.3 What makes our solution different</h2>
<ul>
  <li><b>Built around the real tally form</b> — the screen and the PDF follow the form clerks, customers and customs already
  know, so adoption needs almost no training.</li>
  <li><b>Load-based counting</b> — a concept generic form tools do not have: one tap equals one forklift load, with a
  per-line quantity that can be changed on the spot (15 → 25).</li>
  <li><b>Lock on close</b> — the closed tally becomes an unchangeable record, enforced by the server.</li>
  <li><b>Light and fast to deploy</b> — a web app: no installation project, no special hardware; any phone with a browser.</li>
  <li><b>Hebrew-first, multilingual</b> — correct right-to-left screens and documents, with English and Russian for mixed teams.</li>
</ul>
"""


def part5(img):
    return f"""
<h1 class="part">5. Summary</h1>
<p class="lead">The Digital Tally Report turns the paper tally form into a fast, accurate and controlled digital process — from the
first load out of the container to a PDF in the customer's WhatsApp.</p>
<div class="grid3">
  <div class="card"><h4>Capabilities</h4><p>Digital tally form · tap-to-count loads · live totals · remarks · close & lock ·
  PDF / Word · WhatsApp / e-mail · search · roles and users · three languages · phone-ready, installable, offline reading.</p></div>
  <div class="card"><h4>Benefits</h4><p>Fewer errors, faster counting, immediate delivery to customers, one trusted record,
  full visibility of open and closed tallies.</p></div>
  <div class="card"><h4>Status</h4><p>Live in production on AWS at <b>https://sclad.mnjlabs.com</b> with a valid certificate;
  41 automated tests pass on every release.</p></div>
</div>
<h2>Proposed next steps {PLAN()}</h2>
{table(['Next step', 'Why'], [
    ['Turn on server e-mail (Amazon SES)', 'Send PDFs directly from the system to fixed customer lists.'],
    ['Offline editing with automatic upload', 'Count even where the quay has no reception.'],
    ['Photos of damage attached to remarks', 'Visual proof for claims, inside the same report.'],
    ['Hand-drawn signature on the screen', 'Replace the typed name with a real signature.'],
    ['Manager dashboard', 'Daily numbers: containers per day, packages, open tallies, by customer and vessel.'],
    ['Controlled correction of a closed tally', 'An administrator re-opens with a reason, with full change history.'],
    ['Integration with port / customs systems', 'Import manifest data instead of typing it; send results automatically.'],
    ['Pilot on real phones at the warehouse', 'Confirm the phone share sheet (WhatsApp with attached PDF) on the devices in use.'],
])}
"""


def appendix(img):
    return f"""
<h1 class="part">Appendix — feature status</h1>
{table(['Feature', 'Status'], [
    ['Sign-in, sessions, CSRF protection, BCrypt passwords', OK()],
    ['Roles: Administrator and Tally clerk; user management', OK()],
    ['Hebrew / English / Russian, right-to-left support', OK()],
    ['Report list with search and status', OK()],
    ['New report with automatic details', OK()],
    ['Load-based counting, − / + quantity, automatic columns (10 → 40)', OK()],
    ['Live totals and summary panel', OK()],
    ['Remarks (damage / quantity)', OK()],
    ['Close tally with automatic closing details; lock after closing', OK()],
    ['PDF export (A4 landscape, one page)', OK()],
    ['Word export (editable)', OK('Working (footer on page 2)')],
    ['Share via WhatsApp / e-mail from the device', OK('Working (phone share sheet not yet piloted)')],
    ['Send e-mail from the server with attachment', CFG()],
    ['Print from the browser', OK()],
    ['Installable app (PWA), offline reading', OK()],
    ['Offline editing with later upload', PLAN()],
    ['Damage photos, drawn signature, dashboard, integrations', PLAN()],
])}
<h2>Glossary</h2>
{table(['Term', 'Meaning'], [
    ['Tally', 'Counting and recording of the cargo unloaded from / loaded into a container.'],
    ['Load', 'One forklift trip — a fixed number of packages (the "quantity per load").'],
    ['CASE / PAL / CAGE', 'Package types: carton case, pallet, cage.'],
    ['Terminal pallets / cages', 'Warehouse pallets or cages used for the line.'],
    ['Manifest', 'The customs cargo declaration number.'],
    ['Seal', 'The numbered security seal on the container door.'],
    ['Draft / Closed', 'Report status: editable / locked.'],
])}
<h2>Technical facts</h2>
{table(['Item', 'Value'], [
    ['Address', 'https://sclad.mnjlabs.com'],
    ['Server', 'Java 21, Spring Boot 3.5, REST API /api/v1, OpenAPI documentation'],
    ['Database', 'PostgreSQL on AWS RDS, Flyway migrations'],
    ['Hosting', 'AWS ECS Fargate, Application Load Balancer, ACM certificate, Secrets Manager, CloudWatch'],
    ['Front end', 'HTML / CSS / JavaScript, Material Design 3, Progressive Web App'],
    ['Exports', 'OpenPDF (PDF), Apache POI (Word), DejaVu Sans font (Hebrew, Cyrillic, Latin)'],
    ['Quality', '41 automated tests (API, security, export, rules)'],
])}
<p class="cap">All names, companies and numbers in the screenshots are fictional demo data.</p>
"""


PARTS = [part1, part2, part3, part4, part5, appendix]
