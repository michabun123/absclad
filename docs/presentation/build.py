"""Builds the Tally Report system documents (Hebrew + English) as HTML, then PDF via headless Chrome.

    python docs/presentation/build.py

Screenshots in img/he and img/en are real captures of the running application (same build as production),
filled with fictional demo data. Text lives in content_he.py / content_en.py.
"""
import html
import pathlib
import subprocess
import sys

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import content_en  # noqa: E402
import content_he  # noqa: E402

CHROME = [r"C:\Program Files\Google\Chrome\Application\chrome.exe",
          r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe"]

CSS = """
@page { size: A4; margin: 16mm 15mm 18mm 15mm;
  @bottom-center { content: counter(page) " / " counter(pages); font: 9pt 'Segoe UI', Arial, sans-serif; color: #6b7280; }
  @bottom-left { content: "%(footer_l)s"; font: 8pt 'Segoe UI', Arial, sans-serif; color: #9ca3af; }
  @bottom-right { content: "%(footer_r)s"; font: 8pt 'Segoe UI', Arial, sans-serif; color: #9ca3af; } }
@page :first { margin: 0; @bottom-center { content: none } @bottom-left { content: none } @bottom-right { content: none } }
* { box-sizing: border-box; }
html { -webkit-print-color-adjust: exact; print-color-adjust: exact; }
body { margin: 0; font-family: 'Segoe UI', Arial, sans-serif; font-size: 10.5pt; line-height: 1.55; color: #1f2937; }
h1, h2, h3, h4 { color: #0b2f6b; line-height: 1.25; margin: 0; }
h1.part { font-size: 22pt; padding: 0 0 6pt; margin: 0 0 12pt; border-bottom: 3pt solid #0b57d0; break-before: page; }
h2 { font-size: 14pt; margin: 16pt 0 6pt; }
h3 { font-size: 12pt; margin: 12pt 0 4pt; color: #0b57d0; }
p { margin: 0 0 7pt; }
ul { margin: 0 0 8pt; padding-inline-start: 18pt; }
li { margin: 0 0 3pt; }
b, strong { color: #111827; }
.lead { font-size: 11.5pt; color: #374151; }

/* cover */
.cover { height: 297mm; width: 210mm; position: relative; color: #fff; overflow: hidden;
  background: radial-gradient(circle at 85%% 10%%, #3b82f6 0, transparent 45%%), linear-gradient(160deg, #0b57d0 0%%, #0842a0 55%%, #062e70 100%%); }
.cover .in { position: absolute; inset: 34mm 22mm auto 22mm; }
.cover .logo { width: 30mm; height: 30mm; border-radius: 7mm; background: #fff; padding: 4mm; box-shadow: 0 6mm 14mm rgba(0,0,0,.25); }
.cover h1 { color: #fff; font-size: 38pt; margin: 14mm 0 3mm; }
.cover .sub { font-size: 15pt; opacity: .92; }
.cover .tag { display: inline-block; margin-top: 10mm; padding: 2.5mm 5mm; border: .4mm solid rgba(255,255,255,.6); border-radius: 20mm; font-size: 10.5pt; }
.cover .shot { position: absolute; inset-inline: 22mm; bottom: 34mm; border-radius: 4mm; overflow: hidden; box-shadow: 0 8mm 20mm rgba(0,0,0,.35); border: .6mm solid rgba(255,255,255,.4); }
.cover .shot img { display: block; width: 100%%; }
.cover .meta { position: absolute; inset-inline: 22mm; bottom: 14mm; font-size: 9.5pt; opacity: .85; display: flex; justify-content: space-between; }

/* toc */
.toc { break-before: page; }
.toc ol { list-style: none; padding: 0; margin: 8pt 0 0; counter-reset: t; }
.toc li { display: flex; gap: 8pt; padding: 7pt 0; border-bottom: .3mm dotted #c7cdd8; font-size: 11.5pt; }
.toc li .n { color: #0b57d0; font-weight: 700; min-width: 22pt; }
.toc li .d { color: #6b7280; font-size: 9.5pt; margin-inline-start: auto; }

/* boxes */
.box { border-radius: 3mm; padding: 9pt 11pt; margin: 8pt 0 10pt; break-inside: avoid; }
.box.blue { background: #eef4ff; border-inline-start: 1.4mm solid #0b57d0; }
.box.green { background: #ecfdf3; border-inline-start: 1.4mm solid #16a34a; }
.box.amber { background: #fff8e6; border-inline-start: 1.4mm solid #d97706; }
.box.gray { background: #f3f4f6; border-inline-start: 1.4mm solid #6b7280; }
.box h4 { font-size: 10.5pt; margin-bottom: 4pt; }
.grid2 { display: grid; grid-template-columns: 1fr 1fr; gap: 8pt; }
.grid3 { display: grid; grid-template-columns: repeat(3, 1fr); gap: 7pt; }
.card { border: .3mm solid #d6dce6; border-radius: 3mm; padding: 8pt 10pt; break-inside: avoid; background: #fff; }
.card h4 { font-size: 10.5pt; margin-bottom: 3pt; color: #0b2f6b; }
.card p { font-size: 9.5pt; margin: 0; color: #374151; }
.kpi { text-align: center; background: #0b57d0; color: #fff; border-radius: 3mm; padding: 8pt; }
.kpi b { color: #fff; display: block; font-size: 17pt; }
.kpi span { font-size: 9pt; opacity: .9; }

table.t { width: 100%%; border-collapse: collapse; margin: 6pt 0 10pt; font-size: 9.5pt; break-inside: auto; }
table.t th { background: #0b57d0; color: #fff; text-align: start; padding: 5pt 7pt; font-weight: 600; }
table.t td { padding: 5pt 7pt; border-bottom: .3mm solid #e5e7eb; vertical-align: top; }
table.t tr:nth-child(even) td { background: #f8fafc; }
table.t tr { break-inside: avoid; }

.badge { display: inline-block; padding: 0 6pt; border-radius: 10pt; font-size: 8.5pt; font-weight: 700; white-space: nowrap; }
.b-ok { background: #dcfce7; color: #166534; }
.b-cfg { background: #fef3c7; color: #92400e; }
.b-plan { background: #e0e7ff; color: #3730a3; }

/* screens */
.screen { margin: 10pt 0 14pt; }
.screen .head { break-after: avoid; }
.shotbox, .grid3 { break-inside: avoid; }
h2, h3 { break-after: avoid; }
[dir=ltr] { unicode-bidi: isolate; direction: ltr; }
.screen .head { display: flex; align-items: center; gap: 8pt; margin-bottom: 5pt; }
.screen .num { background: #0b57d0; color: #fff; font-weight: 700; border-radius: 2mm; padding: 1pt 7pt; font-size: 10pt; }
.screen .head h3 { margin: 0; }
.shotbox { border: .3mm solid #cfd6e3; border-radius: 2.5mm; overflow: hidden; background: #f5f7fb; box-shadow: 0 1mm 3mm rgba(15,23,42,.08); }
.shotbox img { display: block; width: 100%%; }
.cap { font-size: 8.5pt; color: #6b7280; margin: 3pt 0 6pt; }
.side { display: grid; grid-template-columns: %(side_cols)s; gap: 11pt; align-items: start; }
.side.mobile { grid-template-columns: %(mobile_cols)s; }
.expl h4 { font-size: 10pt; margin: 6pt 0 2pt; color: #0b57d0; }
.expl ul { font-size: 9.5pt; }
.expl p { font-size: 9.8pt; }
.flow { display: flex; flex-wrap: wrap; gap: 5pt; align-items: center; margin: 6pt 0 10pt; }
.flow .s { background: #eef4ff; border: .3mm solid #b9cdf5; color: #0b2f6b; border-radius: 2.5mm; padding: 5pt 8pt; font-size: 9.2pt; font-weight: 600; }
.flow .a { color: #0b57d0; font-weight: 700; }

/* architecture diagram */
.arch { border: .3mm solid #d6dce6; border-radius: 3mm; padding: 10pt; background: #fbfcfe; break-inside: avoid; }
.arch .row { display: flex; gap: 8pt; align-items: stretch; justify-content: center; }
.arch .node { border-radius: 2.5mm; padding: 7pt 9pt; font-size: 9pt; text-align: center; flex: 1; }
.arch .node b { display: block; font-size: 10pt; margin-bottom: 2pt; }
.arch .client { background: #e0f2fe; border: .3mm solid #7dd3fc; }
.arch .edge { background: #ede9fe; border: .3mm solid #c4b5fd; }
.arch .app { background: #dbeafe; border: .4mm solid #3b82f6; }
.arch .data { background: #dcfce7; border: .3mm solid #86efac; }
.arch .ext { background: #fef3c7; border: .3mm solid #fcd34d; }
.arch .down { text-align: center; color: #0b57d0; font-size: 13pt; line-height: 1; margin: 3pt 0; }
.arch .lbl { text-align: center; font-size: 8pt; color: #6b7280; margin-top: -2pt; }
.arch .inner { display: grid; grid-template-columns: repeat(4, 1fr); gap: 5pt; margin-top: 5pt; }
.arch .inner span { background: #fff; border: .3mm solid #93c5fd; border-radius: 2mm; padding: 3pt; font-size: 8.2pt; }
.avoid { break-inside: avoid; }
.pb { break-before: page; }
"""


def esc(s):
    return html.escape(s, quote=True)


def render(c, lang):
    rtl = lang == 'he'
    css = CSS % {
        'footer_l': c.FOOTER_LEFT if not rtl else c.FOOTER_RIGHT,
        'footer_r': c.FOOTER_RIGHT if not rtl else c.FOOTER_LEFT,
        'side_cols': '1.25fr 1fr',
        'mobile_cols': '0.62fr 1fr',
    }
    body = [c.cover(f'img/{lang}'), c.toc()]
    for part in c.PARTS:
        body.append(part(f'img/{lang}'))
    return f"""<!DOCTYPE html><html lang="{lang}" dir="{'rtl' if rtl else 'ltr'}"><head><meta charset="utf-8">
<title>{esc(c.TITLE)}</title><style>{css}</style></head><body>{''.join(body)}</body></html>"""


def main():
    chrome = next((p for p in CHROME if pathlib.Path(p).exists()), None)
    for lang, c in (('he', content_he), ('en', content_en)):
        page = HERE / f'tally-report-system-{lang}.html'
        page.write_text(render(c, lang), encoding='utf-8')
        pdf = HERE / c.PDF_NAME
        if chrome:
            subprocess.run([chrome, '--headless=new', '--disable-gpu', '--no-pdf-header-footer',
                            f'--print-to-pdf={pdf}', '--virtual-time-budget=8000', page.as_uri()],
                           check=True, capture_output=True, timeout=180)
            print(pdf, pdf.stat().st_size)
        else:
            print('No Chrome/Edge found; open', page, 'and print to PDF')


if __name__ == '__main__':
    main()
