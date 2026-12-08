# -*- coding: utf-8 -*-
"""Vẽ sơ đồ dạng Dia (dg.py) ra PNG không cần draw.io desktop: dựng trang HTML (khối là div, mũi tên là SVG)
rồi chụp bằng Google Chrome headless (profile tạm riêng, không dùng profile của người dùng).

Chỉ hỗ trợ các kiểu mà baove_bosung.py dùng: hình chữ nhật (bo góc), ellipse, rhombus, note, sumEllipse, text;
mũi tên edgeStyle=none đi qua các điểm cho sẵn, đầu block hoặc không đầu, nét liền hoặc nét đứt.
"""
import html as _html
import os
import pathlib
import subprocess

from dg import Dia

CHROME = "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome"


class HDia(Dia):
    """Dia ghi lại thêm dữ liệu từng phần tử để dựng HTML (vẫn xuất được file .drawio như cũ)."""

    def __init__(self, name, w=1200, h=800):
        super().__init__(name, w, h)
        self.items = []
        self.geo = {}

    def box(self, x, y, w, h, label="", style="", html_label=True):
        i = super().box(x, y, w, h, label, style, html_label)
        self.geo[i] = (x, y, w, h)
        self.items.append(("v", i, x, y, w, h, label, "html=1;whiteSpace=wrap;fontFamily=Helvetica;" + style))
        return i

    def edge(self, a, b, label="", style="", pts=None, src_pt=None, tgt_pt=None):
        i = super().edge(a, b, label, style, pts, src_pt, tgt_pt)
        self.items.append(("e", i, a, b, style, list(pts or []), src_pt, tgt_pt))
        return i


def parse(style):
    d = {}
    for part in style.split(";"):
        part = part.strip()
        if not part:
            continue
        if "=" in part:
            k, v = part.split("=", 1)
            d[k] = v
        else:
            d[part] = "1"
    return d


def _num(st, k, default):
    try:
        return float(st.get(k, default))
    except ValueError:
        return float(default)


def _label_div(x, y, w, h, label, st):
    size = _num(st, "fontSize", 11)
    color = st.get("fontColor", "#000000")
    fs = int(_num(st, "fontStyle", 0))
    sp = _num(st, "spacing", 2)
    pl = sp + _num(st, "spacingLeft", 0)
    pr = sp + _num(st, "spacingRight", 0)
    pt = sp + _num(st, "spacingTop", 0)
    pb = sp + _num(st, "spacingBottom", 0)
    al = st.get("align", "center")
    va = {"top": "flex-start", "middle": "center", "bottom": "flex-end"}[st.get("verticalAlign", "middle")]
    css = ("position:absolute;left:%.2fpx;top:%.2fpx;width:%.2fpx;height:%.2fpx;box-sizing:border-box;"
           "display:flex;flex-direction:column;justify-content:%s;padding:%.1fpx %.1fpx %.1fpx %.1fpx;"
           "font-family:Helvetica,Arial,sans-serif;font-size:%.1fpx;line-height:1.2;color:%s;text-align:%s;"
           "font-weight:%s;font-style:%s;text-decoration:%s;white-space:normal;overflow:visible;"
           % (x, y, w, h, va, pt, pr, pb, pl, size, color, al, "bold" if fs & 1 else "normal",
              "italic" if fs & 2 else "normal", "underline" if fs & 4 else "none"))
    return '<div style="%s"><div>%s</div></div>' % (css, label)


def _vertex(x, y, w, h, label, st):
    out = []
    stroke = st.get("strokeColor", "#000000")
    fill = st.get("fillColor", "#FFFFFF")
    if "text" in st:
        stroke = st.get("strokeColor", "none")
        fill = st.get("fillColor", "none")
    sw = _num(st, "strokeWidth", 1)
    dashed = st.get("dashed") == "1"
    shape = st.get("shape", "")
    if "rhombus" in st:
        shape = "rhombus"
    elif "ellipse" in st and not shape:
        shape = "ellipse"
    has_stroke = stroke != "none"
    if shape in ("rhombus", "note", "sumEllipse"):
        m = sw + 2
        f = fill if fill != "none" else "none"
        s = stroke if has_stroke else "none"
        dash = ' stroke-dasharray="6 4"' if dashed else ""
        if shape == "rhombus":
            body = '<polygon points="%.2f,%.2f %.2f,%.2f %.2f,%.2f %.2f,%.2f" fill="%s" stroke="%s" stroke-width="%s"%s/>' % (
                m + w / 2, m, m + w, m + h / 2, m + w / 2, m + h, m, m + h / 2, f, s, sw, dash)
        elif shape == "note":
            z = _num(st, "size", 12)
            body = ('<path d="M%.2f,%.2f L%.2f,%.2f L%.2f,%.2f L%.2f,%.2f L%.2f,%.2f Z" fill="%s" stroke="%s" '
                    'stroke-width="%s"%s/>' % (m, m, m + w - z, m, m + w, m + z, m + w, m + h, m, m + h, f, s, sw, dash))
            body += ('<path d="M%.2f,%.2f L%.2f,%.2f L%.2f,%.2f" fill="none" stroke="%s" stroke-width="%s"/>'
                     % (m + w - z, m, m + w - z, m + z, m + w, m + z, s, sw))
        else:
            r = min(w, h) / 2
            cx, cy = m + w / 2, m + h / 2
            k = r * 0.7071
            body = '<circle cx="%.2f" cy="%.2f" r="%.2f" fill="%s" stroke="%s" stroke-width="%s"/>' % (cx, cy, r, f, s, sw)
            body += ('<line x1="%.2f" y1="%.2f" x2="%.2f" y2="%.2f" stroke="%s" stroke-width="%s"/>'
                     '<line x1="%.2f" y1="%.2f" x2="%.2f" y2="%.2f" stroke="%s" stroke-width="%s"/>'
                     % (cx - k, cy - k, cx + k, cy + k, s, sw, cx - k, cy + k, cx + k, cy - k, s, sw))
        out.append('<svg style="position:absolute;left:%.2fpx;top:%.2fpx;overflow:visible" width="%.2f" height="%.2f">%s</svg>'
                   % (x - m, y - m, w + 2 * m, h + 2 * m, body))
    else:
        css = "position:absolute;box-sizing:border-box;left:%.2fpx;top:%.2fpx;width:%.2fpx;height:%.2fpx;" % (
            x - (sw / 2 if has_stroke else 0), y - (sw / 2 if has_stroke else 0),
            w + (sw if has_stroke else 0), h + (sw if has_stroke else 0))
        if has_stroke:
            css += "border:%spx %s %s;" % (sw, "dashed" if dashed else "solid", stroke)
        if fill != "none":
            css += "background:%s;" % fill
        if shape == "ellipse":
            css += "border-radius:50%;"
        elif st.get("rounded") == "1":
            css += "border-radius:%.2fpx;" % (min(w, h) * _num(st, "arcSize", 15) / 100.0)
        out.append('<div style="%s"></div>' % css)
    if label:
        out.append(_label_div(x, y, w, h, label, st))
    return "".join(out)


def _edge(points, st):
    stroke = st.get("strokeColor", "#000000")
    sw = _num(st, "strokeWidth", 1)
    dash = ""
    if st.get("dashed") == "1":
        dash = ' stroke-dasharray="%s"' % st.get("dashPattern", "6 4").replace(" ", ",")
    pts = [tuple(map(float, p)) for p in points]
    arrow = st.get("endArrow", "classic") not in ("none",)
    head = ""
    if arrow and len(pts) >= 2:
        (x1, y1), (x2, y2) = pts[-2], pts[-1]
        dx, dy = x2 - x1, y2 - y1
        ln = (dx * dx + dy * dy) ** 0.5 or 1.0
        ux, uy = dx / ln, dy / ln
        size = _num(st, "endSize", 6)
        L = size * 1.5 + sw * 0.6
        hw = size * 0.62 + sw * 0.35
        bx, by = x2 - ux * L, y2 - uy * L
        head = '<polygon points="%.2f,%.2f %.2f,%.2f %.2f,%.2f" fill="%s" stroke="%s" stroke-width="1"/>' % (
            x2, y2, bx - uy * hw, by + ux * hw, bx + uy * hw, by - ux * hw, stroke, stroke)
        pts[-1] = (x2 - ux * L * 0.85, y2 - uy * L * 0.85)
    line = '<polyline points="%s" fill="none" stroke="%s" stroke-width="%s" stroke-linejoin="miter"%s/>' % (
        " ".join("%.2f,%.2f" % p for p in pts), stroke, sw, dash)
    return line + head


def to_html(dia, margin=12):
    geo = dia.geo
    edges_pts = {}
    xs, ys = [], []
    for it in dia.items:
        if it[0] == "v":
            _, i, x, y, w, h, label, style = it
            xs += [x, x + w]
            ys += [y, y + h]
        else:
            _, i, a, b, style, pts, sp, tp = it
            st = parse(style)
            if a:
                x, y, w, h = geo[a]
                sp = (x + _num(st, "exitX", 0.5) * w, y + _num(st, "exitY", 0.5) * h)
            if b:
                x, y, w, h = geo[b]
                tp = (x + _num(st, "entryX", 0.5) * w, y + _num(st, "entryY", 0.5) * h)
            P = [sp] + list(pts) + [tp]
            edges_pts[i] = P
            xs += [p[0] for p in P]
            ys += [p[1] for p in P]
    minx, miny = min(xs) - margin, min(ys) - margin
    W = int(round(max(xs) - minx + margin))
    H = int(round(max(ys) - miny + margin))
    parts = []
    for it in dia.items:
        if it[0] == "v":
            _, i, x, y, w, h, label, style = it
            parts.append(_vertex(x - minx, y - miny, w, h, label, parse(style)))
        else:
            i, style = it[1], it[4]
            P = [(p[0] - minx, p[1] - miny) for p in edges_pts[i]]
            parts.append('<svg style="position:absolute;left:0;top:0;overflow:visible" width="%d" height="%d">%s</svg>'
                         % (W, H, _edge(P, parse(style))))
    page = ('<!DOCTYPE html><html><head><meta charset="utf-8"><title>%s</title><style>html,body{margin:0;padding:0;'
            'background:#FFFFFF;}#c{position:relative;width:%dpx;height:%dpx;overflow:hidden;}</style></head>'
            '<body><div id="c">%s</div></body></html>' % (_html.escape(dia.name), W, H, "".join(parts)))
    return page, W, H


def render(dia, html_path, png_path, profile_dir, scale=2):
    page, W, H = to_html(dia)
    with open(html_path, "w", encoding="utf-8") as f:
        f.write(page)
    os.makedirs(profile_dir, exist_ok=True)
    cmd = [CHROME, "--headless=new", "--disable-gpu", "--hide-scrollbars", "--no-first-run",
           "--no-default-browser-check", "--disable-extensions", "--user-data-dir=" + profile_dir,
           "--force-device-scale-factor=%d" % scale, "--window-size=%d,%d" % (W, H),
           "--screenshot=" + png_path, pathlib.Path(html_path).resolve().as_uri()]
    subprocess.run(cmd, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL, check=True, timeout=120)
    return W, H
