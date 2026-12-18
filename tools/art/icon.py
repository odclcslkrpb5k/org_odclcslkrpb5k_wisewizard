# Writes the launcher icon from the wizard's own hat and owl (wiz.hat): his patched, crooked hat
# with the owl in its brim, on warm gold. SVG paths and circles become VectorDrawable paths; the
# owl's translate becomes a group. Run from tools/art: python3 icon.py <res/drawable dir>
import sys, xml.etree.ElementTree as ET
import wiz

INK = wiz.INK
SCALE, CX, CY = 0.28, 185, 97

def circle_d(cx, cy, r):
    return f"M{cx - r},{cy} a{r},{r} 0 1,0 {2 * r},0 a{r},{r} 0 1,0 {-2 * r},0 Z"

def attrs(e, inherited):
    a = dict(inherited)
    a.update({k: v for k, v in e.attrib.items() if k in ("fill", "stroke", "stroke-width", "fill-opacity", "stroke-linejoin", "stroke-linecap")})
    return a

def vector_path(d, a):
    out = f'        <path android:pathData="{d}"'
    fill = a.get("fill", "#000000")
    out += f' android:fillColor="{fill if fill != "none" else "#00000000"}"'
    if a.get("stroke", "none") != "none":
        out += f' android:strokeColor="{a["stroke"]}" android:strokeWidth="{a.get("stroke-width", "1")}"'
        out += f' android:strokeLineJoin="{a.get("stroke-linejoin", "miter")}" android:strokeLineCap="{a.get("stroke-linecap", "butt")}"'
    return out + " />\n"

def walk(e, inherited, out, indent=""):
    for c in e:
        a = attrs(c, inherited)
        tag = c.tag
        if tag == "path":
            out.append(vector_path(c.attrib["d"], a))
        elif tag == "circle":
            out.append(vector_path(circle_d(float(c.attrib["cx"]), float(c.attrib["cy"]), float(c.attrib["r"])), a))
        elif tag == "g":
            t = c.attrib.get("transform", "")
            tx, ty = (t[len("translate("):-1].split() + ["0", "0"])[:2] if t.startswith("translate(") else ("0", "0")
            out.append(f'        <group android:translateX="{tx}" android:translateY="{ty}">\n')
            walk(c, a, out)
            out.append("        </group>\n")

frag = f'<g stroke="{INK}" stroke-width="5" stroke-linejoin="round" stroke-linecap="round" fill="#000000">{wiz.hat("calm")}</g>'
root = ET.fromstring(frag)
items = []
walk(root, attrs(root, {}), items)
head = ('<?xml version="1.0" encoding="utf-8"?>\n<!-- Wise Wizard\'s icon: the wizard\'s own patched hat with his owl in its brim'
        ' (written by tools/art/icon.py from the art). -->\n<vector xmlns:android="http://schemas.android.com/apk/res/android"\n'
        '    android:width="108dp"\n    android:height="108dp"\n    android:viewportWidth="108"\n    android:viewportHeight="108">\n')
tx, ty = 54 - CX * SCALE, 54 - CY * SCALE
body = f'    <group android:scaleX="{SCALE}" android:scaleY="{SCALE}" android:translateX="{tx:.2f}" android:translateY="{ty:.2f}">\n' + "".join(items) + "    </group>\n"
open(sys.argv[1] + "/ic_launcher_foreground.xml", "w").write(head + body + "</vector>\n")
mono = "".join(items)
import re
mono = re.sub(r'android:fillColor="#[0-9A-Fa-f]{6,8}"', 'android:fillColor="#FFFFFFFF"', mono)
mono = re.sub(r'android:strokeColor="#[0-9A-Fa-f]{6,8}"', 'android:strokeColor="#00000000"', mono)
open(sys.argv[1] + "/ic_launcher_monochrome.xml", "w").write(head + f'    <group android:scaleX="{SCALE}" android:scaleY="{SCALE}" android:translateX="{tx:.2f}" android:translateY="{ty:.2f}">\n' + mono + "    </group>\n</vector>\n")
open(sys.argv[1] + "/ic_launcher_background.xml", "w").write(
    '<?xml version="1.0" encoding="utf-8"?>\n<vector xmlns:android="http://schemas.android.com/apk/res/android"\n'
    '    android:width="108dp"\n    android:height="108dp"\n    android:viewportWidth="108"\n    android:viewportHeight="108">\n'
    '    <path android:fillColor="#FFFFD978" android:pathData="M0,0 h108 v108 h-108 Z" />\n'
    '    <path android:fillColor="#FFFFE9A8" android:pathData="M54,14 a40,40 0 1,0 0.01,0 Z" />\n</vector>\n')
print("icon written")
