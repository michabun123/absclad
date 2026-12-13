"""export.py <base> <lang> <outdir> — download real PDF/DOCX exports from the LOCAL docs instance and render PDF pages."""
import sys, json, http.cookiejar, urllib.request, pathlib
import fitz

BASE, LANG, OUT = sys.argv[1], sys.argv[2], pathlib.Path(sys.argv[3])
jar = http.cookiejar.CookieJar()
op = urllib.request.build_opener(urllib.request.HTTPCookieProcessor(jar))


def req(method, path, body=None, raw=False):
    xsrf = next((c.value for c in jar if c.name == 'XSRF-TOKEN'), '')
    r = urllib.request.Request(BASE + path, method=method, data=None if body is None else json.dumps(body).encode(),
                               headers={'Content-Type': 'application/json', 'X-XSRF-TOKEN': xsrf, 'Accept-Language': LANG})
    with op.open(r) as res:
        data = res.read()
        return data if raw else (json.loads(data) if data else None)


req('GET', '/api/auth/me')
req('POST', '/api/auth/login', {'username': 'admin', 'password': 'admin1234'})
reports = req('GET', '/api/v1/tally-reports?size=50')
items = reports.get('content', reports) if isinstance(reports, dict) else reports
ids = {r['containerNumber']: r['id'] for r in items}
for cn, tag in [('MSKU8841207', 'draft'), ('CSNU6620194', 'closed')]:
    for fmt in ('pdf', 'docx'):
        p = OUT / f'{LANG}-export-{tag}.{fmt}'
        p.write_bytes(req('GET', f'/api/v1/tally-reports/{ids[cn]}/export?format={fmt}', raw=True))
        print(p, p.stat().st_size)
    doc = fitz.open(OUT / f'{LANG}-export-{tag}.pdf')
    pix = doc[0].get_pixmap(dpi=170)
    pix.save(OUT / f'{LANG}-out-pdf-{tag}.png')
    print('pages', doc.page_count)
