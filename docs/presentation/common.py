"""Layout helpers shared by the Hebrew and English content."""


def screen(num, title, img, expl, cap='', layout='side'):
    """One screen: screenshot + explanation. layout: side | full | mobile."""
    shot = f'<div class="shotbox"><img src="{img}"></div>'
    capd = f'<div class="cap">{cap}</div>' if cap else ''
    if layout == 'full':
        inner = f'{shot}{capd}<div class="expl">{expl}</div>'
    else:
        cls = 'side mobile' if layout == 'mobile' else 'side'
        inner = f'<div class="{cls}"><div>{shot}{capd}</div><div class="expl">{expl}</div></div>'
    return (f'<div class="screen"><div class="head"><span class="num">{num}</span><h3>{title}</h3></div>'
            f'{inner}</div>')


def badge(kind, text):
    return f'<span class="badge b-{kind}">{text}</span>'


def flow(steps):
    out = []
    for i, s in enumerate(steps):
        if i:
            out.append('<span class="a">➜</span>')
        out.append(f'<span class="s">{s}</span>')
    return f'<div class="flow">{"".join(out)}</div>'


def table(headers, rows):
    th = ''.join(f'<th>{h}</th>' for h in headers)
    tr = ''.join('<tr>' + ''.join(f'<td>{c}</td>' for c in r) + '</tr>' for r in rows)
    return f'<table class="t"><thead><tr>{th}</tr></thead><tbody>{tr}</tbody></table>'


def arch(L):
    """Architecture diagram; L = dict of translated labels."""
    inner = ''.join(f'<span>{x}</span>' for x in L['modules'])
    return f"""
<div class="arch">
  <div class="row">
    <div class="node client"><b>{L['phone']}</b>{L['phone_d']}</div>
    <div class="node client"><b>{L['tablet']}</b>{L['tablet_d']}</div>
    <div class="node client"><b>{L['pc']}</b>{L['pc_d']}</div>
  </div>
  <div class="down">▼</div><div class="lbl">{L['https']}</div>
  <div class="row"><div class="node edge"><b>{L['edge']}</b>{L['edge_d']}</div></div>
  <div class="down">▼</div>
  <div class="row"><div class="node app"><b>{L['app']}</b>{L['app_d']}<div class="inner">{inner}</div></div></div>
  <div class="down">▼</div>
  <div class="row">
    <div class="node data"><b>{L['db']}</b>{L['db_d']}</div>
    <div class="node data"><b>{L['secrets']}</b>{L['secrets_d']}</div>
    <div class="node data"><b>{L['logs']}</b>{L['logs_d']}</div>
    <div class="node ext"><b>{L['mail']}</b>{L['mail_d']}</div>
  </div>
</div>"""
