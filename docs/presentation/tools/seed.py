"""Seed a clean LOCAL sclad instance with realistic demo data for the documentation screenshots.
Usage: python seed.py <base-url> <he|en>   (local test admin only: admin / admin1234)"""
import json, sys, http.cookiejar, urllib.request

BASE, LANG = sys.argv[1], sys.argv[2]
jar = http.cookiejar.CookieJar()
op = urllib.request.build_opener(urllib.request.HTTPCookieProcessor(jar))


def call(method, path, body=None):
    xsrf = next((c.value for c in jar if c.name == 'XSRF-TOKEN'), '')
    req = urllib.request.Request(BASE + path, method=method,
                                 data=None if body is None else json.dumps(body).encode(),
                                 headers={'Content-Type': 'application/json', 'X-XSRF-TOKEN': xsrf,
                                          'Accept-Language': LANG})
    with op.open(req) as r:
        txt = r.read().decode()
        return json.loads(txt) if txt else None


call('GET', '/api/auth/me')
call('POST', '/api/auth/login', {'username': 'admin', 'password': 'admin1234'})

H = LANG == 'he'
T = lambda he, en: he if H else en

# ---- users
users = call('GET', '/api/v1/users')
admin = next(u for u in users if u['username'] == 'admin')
call('PUT', f"/api/v1/users/{admin['id']}", {'fullName': T('רונית אדלר', 'Ronit Adler'), 'role': 'ADMIN', 'enabled': True})
for u, he, en, role, on in [('yossi', 'יוסי לוי', 'Yossi Levi', 'CLERK', True),
                            ('dana', 'דנה כהן', 'Dana Cohen', 'CLERK', True),
                            ('avi', 'אבי מזרחי', 'Avi Mizrahi', 'ADMIN', True),
                            ('moshe', 'משה פרץ', 'Moshe Peretz', 'CLERK', False)]:
    nu = call('POST', '/api/v1/users', {'username': u, 'fullName': T(he, en), 'role': role, 'password': 'demo-pass-1'})
    if not on:
        call('PUT', f"/api/v1/users/{nu['id']}", {'fullName': T(he, en), 'role': role, 'enabled': False})


def counts(qty, n, tail=()):
    return [qty] * n + list(tail)


def report(**kw):
    base = dict(direction='IMPORT', pageNumber=1, pageCount=1, lines=[], remarks=[])
    base.update(kw)
    return base


reports = [
    # closed, export
    (report(direction='EXPORT', vesselName='ZIM HAIFA', workManager=T('דני כהן', 'Danny Cohen'),
            containerNumber='TGHU5550001', storekeeperName=T('דנה כהן', 'Dana Cohen'), containerSize="40'",
            customer=T('שטראוס גרופ', 'Strauss Group'), forkliftOperators=T('אבי, משה', 'Avi, Moshe'),
            seal1='Z-771203', seal2='Z-771204', workers='4', manifest='E-2026-0412', gush='A-03',
            unloadingDate='2026-12-06', startTime='07:30', endTime='09:10',
            signature=T('דנה כהן', 'Dana Cohen'), closedByName=T('דנה כהן', 'Dana Cohen'), closedDate='2026-12-06',
            cleaningDone=True, hazmatLabelsRemoved=True, weighed=True, sorted=True,
            lines=[dict(lineNo=1, packageType='PAL', marks='STRAUSS/EXP 1-20', qtyPerLoad=20, counts=counts(20, 8), pallets=8),
                   dict(lineNo=2, packageType='CASE', marks='ELITE COFFEE 1-90', qtyPerLoad=15, counts=counts(15, 6), pallets=3)]),
     True),
    # closed, import
    (report(vesselName='COSCO SHIPPING ARIES', workManager=T('אלון שגיא', 'Alon Sagi'),
            containerNumber='CSNU6620194', storekeeperName=T('יוסי לוי', 'Yossi Levi'), containerSize="40' HC",
            customer=T('איקאה ישראל', 'IKEA Israel'), forkliftOperators=T('רמי', 'Rami'),
            seal1='C-552019', workers='5', manifest='M-2026-1170', gush='B-07',
            unloadingDate='2026-12-07', startTime='06:45', endTime='09:20',
            signature=T('יוסי לוי', 'Yossi Levi'), closedByName=T('יוסי לוי', 'Yossi Levi'), closedDate='2026-12-07',
            cleaningDone=True, hazmatLabelsRemoved=False, weighed=True, sorted=True,
            lines=[dict(lineNo=1, packageType='CASE', marks='IKEA/HLN 0042-0281', qtyPerLoad=24, counts=counts(24, 10), pallets=10),
                   dict(lineNo=2, packageType='CAGE', marks='IKEA/HW-PARTS', qtyPerLoad=6, counts=[6, 6, 4], pallets=3)],
            remarks=[dict(lineNo=1, damageRemark=T('קרטון אחד קרוע בשורה 1', 'One torn carton on line 1'),
                          quantityRemark=T('תואם למצהר', 'Matches the manifest'))]),
     True),
    # draft, export
    (report(direction='EXPORT', vesselName='ZIM SHANGHAI', workManager=T('דני כהן', 'Danny Cohen'),
            containerNumber='ZIMU3318820', storekeeperName=T('דנה כהן', 'Dana Cohen'), containerSize="20'",
            customer=T('טבע תעשיות', 'Teva Industries'), seal1='Z-880121', workers='3', manifest='E-2026-0431',
            unloadingDate='2026-12-08', startTime='08:05',
            lines=[dict(lineNo=1, packageType='PAL', marks='TEVA/PH 1-12', qtyPerLoad=12, counts=counts(12, 5), pallets=5)]),
     False),
    # draft, import (small)
    (report(vesselName='MAERSK KENTUCKY', workManager=T('אלון שגיא', 'Alon Sagi'),
            containerNumber='MRKU2290457', storekeeperName=T('יוסי לוי', 'Yossi Levi'), containerSize="40'",
            customer=T('שופרסל', 'Shufersal'), seal1='ML-449021', workers='4', manifest='M-2026-1192', gush='C-02',
            unloadingDate='2026-12-08', startTime='09:40',
            lines=[dict(lineNo=1, packageType='CASE', marks='SHUF/DRY 1-300', qtyPerLoad=30, counts=counts(30, 4), pallets=4)]),
     False),
    # the main demo report: draft, import, rich
    (report(vesselName='MSC AURORA', workManager=T('דני כהן', 'Danny Cohen'),
            containerNumber='MSKU8841207', storekeeperName=T('יוסי לוי', 'Yossi Levi'), containerSize="40' HC",
            customer=T('אלקטרה בע"מ', 'Electra Ltd'), forkliftOperators=T('אבי, משה', 'Avi, Moshe'),
            seal1='S-448812', seal2='S-448813', workers='3', manifest='M-2026-1187', gush='B-12',
            unloadingDate='2026-12-08', startTime='10:15',
            lines=[dict(lineNo=1, packageType='CASE', marks='ELECTRA/TLV 1-180', qtyPerLoad=15, counts=counts(15, 12), pallets=12),
                   dict(lineNo=2, packageType='PAL', marks='ELECTRA/AC-UNITS', qtyPerLoad=25, counts=counts(25, 3, [20]), pallets=4),
                   dict(lineNo=3, packageType='CAGE', marks='SPARE PARTS', qtyPerLoad=8, counts=[8, 8, 6], pallets=2)],
            remarks=[dict(lineNo=1, damageRemark=T('קרטון מעוך בשורה 1 — צולם', 'Crushed carton on line 1 — photographed'),
                          quantityRemark=T('בשורה 2 העמסה אחרונה 20 במקום 25', 'Line 2: last load 20 instead of 25'))]),
     False),
]

for body, close in reports:
    r = call('POST', '/api/v1/tally-reports', body)
    if close:
        call('POST', f"/api/v1/tally-reports/{r['id']}/close")
    print(r['id'], body['containerNumber'], 'CLOSED' if close else 'DRAFT')
