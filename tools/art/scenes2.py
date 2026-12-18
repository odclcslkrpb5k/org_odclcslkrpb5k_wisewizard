# Backgrounds, draft 2: painted (Disney Afternoon): soft gradients, atmospheric depth (far things
# paler and bluer), light from the upper left, no ink outlines (the outlined wizard and the
# things she makes stand out from the painted world). The layout every scene keeps: a tray band at
# the bottom (y 820-1000), the wizard's place on the left third (his feet near y 800), the target
# centre-right. 1600 x 1000 (16:10).
import math, random
import wiz
W, H = 1600, 1000
INK = "#1B1430"
_ids = [0]

def lin(stops, x1=0, y1=0, x2=0, y2=1):
    _ids[0] += 1
    i = f"g{_ids[0]}"
    s = "".join(f'<stop offset="{o}" stop-color="{c}" stop-opacity="{a}"/>' for (o, c, a) in stops)
    return f'<linearGradient id="{i}" x1="{x1}" y1="{y1}" x2="{x2}" y2="{y2}">{s}</linearGradient>', f"url(#{i})"

def rad(stops):
    _ids[0] += 1
    i = f"r{_ids[0]}"
    s = "".join(f'<stop offset="{o}" stop-color="{c}" stop-opacity="{a}"/>' for (o, c, a) in stops)
    return f'<radialGradient id="{i}" cx="0.5" cy="0.5" r="0.5">{s}</radialGradient>', f"url(#{i})"

class Scene:
    def __init__(self):
        self.defs, self.body = "", ""
    def grad(self, pair):
        d, ref = pair
        self.defs += d
        return ref
    def add(self, s):
        self.body += s
    def glow(self, x, y, r, color, a=0.8):
        ref = self.grad(rad([(0, color, a), (0.5, color, a * 0.35), (1, color, 0)]))
        self.add(f'<circle cx="{x}" cy="{y}" r="{r}" fill="{ref}"/>')
    def svg(self):
        return f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {W} {H}" width="{W}" height="{H}"><defs>{wiz.DEFS[6:-7]}{self.defs}</defs>{self.body}</svg>'

def wave(y0, amp, seed, n=6, rough=0.5):
    r = random.Random(seed)
    pts = [(-40, y0 - r.uniform(0, amp))] + [(W * i / n, y0 - r.uniform(rough, 1) * amp) for i in range(1, n)] + [(W + 40, y0 - r.uniform(0, amp))]
    d = f"M-40 {H} L{pts[0][0]} {pts[0][1]:.0f} "
    for (x0, a), (x1, b) in zip(pts, pts[1:]):
        d += f"C{x0 + (x1-x0)*0.4:.0f} {a:.0f} {x0 + (x1-x0)*0.6:.0f} {b:.0f} {x1:.0f} {b:.0f} "
    return d + f"L{W+40} {H} Z"

def tree_line(s, y, color, light, seed, scale=1.0):
    r = random.Random(seed)
    x = -40
    while x < W + 40:
        rr = r.uniform(30, 55) * scale
        s.add(f'<circle cx="{x:.0f}" cy="{y - rr*0.4:.0f}" r="{rr:.0f}" fill="{color}"/>')
        s.add(f'<circle cx="{x - rr*0.25:.0f}" cy="{y - rr*0.7:.0f}" r="{rr*0.45:.0f}" fill="{light}"/>')
        x += rr * 1.2
    s.add(f'<rect x="-40" y="{y-10}" width="{W+80}" height="{H}" fill="{color}"/>')

def wizard_at(s, x, y, sc=0.62, pose="idle"):
    # His feet at (x, y).
    s.add(f'<g transform="translate({x - 180*sc:.0f} {y - 540*sc:.0f}) scale({sc})">{wiz.pose(pose)}</g>')

def tray(s, items):
    # The tray band: parchment, a gilt edge; letter crystals or rune pebbles sit on it.
    ref = s.grad(lin([(0, "#F6E7C4", 1), (1, "#E2C994", 1)]))
    s.add(f'<path d="M0 836 C400 822 1200 822 1600 836 L1600 1000 L0 1000 Z" fill="{ref}"/>')
    s.add(f'<path d="M0 836 C400 822 1200 822 1600 836" fill="none" stroke="#B8862B" stroke-width="8"/>')
    s.add(items)

def crystal_letter(x, y, ch, color="#7FD8FF", shade="#3BA8D8"):
    return (f'<g stroke="{INK}" stroke-width="5" stroke-linejoin="round">'
            f'<path d="M{x} {y-56} L{x+40} {y-14} L{x+28} {y+44} L{x-28} {y+44} L{x-40} {y-14} Z" fill="{color}"/>'
            f'<path d="M{x} {y-56} L{x+40} {y-14} L{x+28} {y+44} L{x+4} {y+44} Z" fill="{shade}" stroke="none"/>'
            f'<path d="M{x-22} {y-20} L{x-10} {y-34}" stroke="#FFFFFF" stroke-width="5"/></g>'
            f'<text x="{x}" y="{y+22}" text-anchor="middle" font-family="DejaVu Sans" font-weight="bold" font-size="52" fill="#FFFFFF" stroke="{INK}" stroke-width="6" paint-order="stroke">{ch}</text>')

def slots(n, x0, y, w=74):
    out = ""
    for i in range(n):
        x = x0 + i * (w + 14)
        out += f'<rect x="{x}" y="{y}" width="{w}" height="{w}" rx="14" fill="#FFF8E6" fill-opacity="0.55" stroke="#FFE27A" stroke-width="5" stroke-dasharray="10 8"/>'
    return out

def sparkle(x, y, r, c="#FFF6C8"):
    return wiz.sparkle(x, y, r, c).replace('stroke-width="3"', f'stroke="{INK}" stroke-width="3"')

# ---- 1. The gorge (BRIDGE), redrawn to the third review ---------------------------------------
# A high three-quarter view down a canyon winding away to the horizon; its floor is never seen, its
# walls fading into haze. Her plateau (left) and the far one (right) are ground she stands on.
# Light from the upper left: the canyon's left wall faces away (cool shadow), its right wall faces
# the light (warm ochre). A broken bridge's posts on both lips; the ghost bridge's planks are the
# letter slots, glowing over the dark gorge.
import math as _m
s = Scene()
s.add(f'<rect width="{W}" height="{H}" fill="{s.grad(lin([(0, "#8FD3FF", 1), (0.3, "#CFEFFF", 1), (0.4, "#FFE9C8", 1), (1, "#FFE9C8", 1)]))}"/>')
s.glow(180, 70, 340, "#FFF6D8", 0.6)
def cloud(cx, cy, w, h):
    # cumulus: a cool violet underside, warm lit lobes up and to the left
    lobes = [(-0.38, 0.1, 0.32), (-0.12, -0.18, 0.4), (0.16, -0.08, 0.36), (0.38, 0.12, 0.28), (0, 0.2, 0.42)]
    for (dx, dy, r) in lobes:
        s.add(f'<circle cx="{cx + dx*w + 6:.0f}" cy="{cy + dy*h + 8:.0f}" r="{r*h*1.15:.0f}" fill="#C9C8EE"/>')
    for (dx, dy, r) in lobes:
        s.add(f'<circle cx="{cx + dx*w - 4:.0f}" cy="{cy + dy*h - 6:.0f}" r="{r*h:.0f}" fill="{s.grad(rad([(0, "#FFFFFF", 1), (1, "#FFF3DD", 1)]))}"/>')
cloud(980, 140, 360, 150)
cloud(1380, 220, 260, 110)
# far ranges: flat-topped and pale; the nearer with snow lit on the left
s.add('<path d="M-40 420 L60 330 L160 360 L260 300 L380 350 L520 290 L640 340 L760 300 L900 350 L1040 300 L1180 330 L1320 280 L1460 320 L1640 290 L1640 470 L-40 470 Z" fill="#B7C2EE"/>')
s.add('<path d="M-40 460 L120 380 L240 420 L360 360 L480 410 L620 370 L760 420 L860 390 L960 430 L1120 380 L1240 420 L1400 370 L1640 420 L1640 500 L-40 500 Z" fill="#9DB0E2"/>')
for (x, y) in [(120, 380), (360, 360), (620, 370), (1120, 380), (1400, 370)]:
    s.add(f'<path d="M{x} {y} L{x-26} {y+22} L{x-8} {y+18} L{x+4} {y+26} L{x+20} {y+16} Z" fill="#F4F7FF"/><path d="M{x} {y} L{x+20} {y+16} L{x+4} {y+26} Z" fill="#D5DDF4"/>')
# the castle on a far crag, at the end of a winding road
s.add('<path d="M1210 470 C1240 410 1270 380 1300 376 C1340 372 1380 400 1420 470 Z" fill="#A3B2E0"/><path d="M1330 376 C1360 390 1390 420 1420 470 L1370 470 C1356 430 1346 400 1330 376 Z" fill="#8E9FD3"/>')
for (x, w, h) in [(1262, 30, 70), (1398, 30, 70)]:
    s.add(f'<rect x="{x}" y="{376-h}" width="{w}" height="{h}" fill="#C6CEEE"/><rect x="{x+w*0.55:.0f}" y="{376-h}" width="{w*0.45:.0f}" height="{h}" fill="#AEB8E2"/><path d="M{x-5} {376-h} L{x+w/2} {376-h-40} L{x+w+5} {376-h} Z" fill="#8E7CD6"/>')
s.add('<rect x="1290" y="330" width="110" height="46" fill="#C6CEEE"/><rect x="1350" y="330" width="50" height="46" fill="#AEB8E2"/>')
s.add("".join(f'<rect x="{1290 + k*14}" y="322" width="8" height="10" fill="#C6CEEE"/>' for k in range(8)))
s.add('<path d="M1334 376 L1334 356 C1334 344 1356 344 1356 356 L1356 376 Z" fill="#7C6BB8"/>')
s.add('<rect x="1316" y="250" width="56" height="82" fill="#C6CEEE"/><rect x="1346" y="250" width="26" height="82" fill="#AEB8E2"/><path d="M1310 250 L1344 196 L1378 250 Z" fill="#8E7CD6"/><path d="M1344 196 L1344 176 L1366 184 L1344 190" fill="#FF8FA8"/>')
s.add('<rect x="1338" y="280" width="10" height="14" rx="5" fill="#FFF1B8"/>')
s.add('<path d="M1300 470 C1260 486 1200 482 1170 500 C1140 518 1170 536 1150 560" fill="none" stroke="#E9DFC4" stroke-width="10" stroke-linecap="round"/>')
# the canyon: two walls between the rims; the far reach paler, the depths lost in haze
gap = "M960 440 L1020 440 C1060 480 1100 540 1150 590 C1190 640 1220 680 1230 700 L1270 840 L580 840 L620 700 C660 640 700 600 760 560 C820 520 900 470 960 440 Z"
left_wall = "M960 440 L992 444 C980 520 960 620 940 840 L580 840 L620 700 C660 640 700 600 760 560 C820 520 900 470 960 440 Z"
right_wall = "M992 444 L1020 440 C1060 480 1100 540 1150 590 C1190 640 1220 680 1230 700 L1270 840 L940 840 C960 620 980 520 992 444 Z"
s.add(f'<path d="{left_wall}" fill="{s.grad(lin([(0, "#7C6CA0", 1), (0.55, "#4A3B6A", 1), (1, "#1A1228", 1)], 0, 0, 1, 0))}"/>')
s.add(f'<path d="{right_wall}" fill="{s.grad(lin([(0, "#2A1810", 1), (0.3, "#8A5430", 1), (0.7, "#D9985A", 1), (1, "#F4CC8E", 1)], 0, 0, 1, 0))}"/>')
# rock: streaks running down each wall towards the crevice, and a few short ledges by the rims
for k in range(9):
    t = (k + 0.5) / 9
    rx_, ry_ = 960 - t * 380, 440 + t * 400          # along her (left) rim
    s.add(f'<path d="M{rx_:.0f} {ry_:.0f} C{rx_ + 40:.0f} {ry_ + 30:.0f} {rx_ + 90 + t*40:.0f} {ry_ + 70:.0f} {960 - t*30:.0f} {840:.0f}" fill="none" stroke="#1E1630" stroke-opacity="0.22" stroke-width="{4 + t*6:.0f}"/>')
    qx, qy = 1020 + t * 250, 440 + t * 400           # along the far (right) rim
    s.add(f'<path d="M{qx:.0f} {qy:.0f} C{qx - 30:.0f} {qy + 30:.0f} {qx - 80 - t*40:.0f} {qy + 70:.0f} {975 + t*20:.0f} {840:.0f}" fill="none" stroke="#7A4524" stroke-opacity="0.28" stroke-width="{4 + t*6:.0f}"/>')
for (x, y, w) in [(800, 545, 46), (700, 640, 60), (1110, 560, 40), (1180, 650, 56)]:
    side = 1 if x < 980 else -1
    col = "#8C7CB0" if side > 0 else "#F8D49A"
    s.add(f'<path d="M{x} {y} L{x + side*w} {y + 14} L{x + side*w} {y + 22} L{x} {y + 10} Z" fill="{col}" fill-opacity="0.8"/>')
s.add('<path d="M992 444 C980 520 960 620 940 840" fill="none" stroke="#120C1E" stroke-width="10" stroke-opacity="0.7"/>')
# scale: tiny pines on ledges, a hair-thin waterfall down the far right wall, two birds far below
def pine(x, y, h, c="#1F3A3A"):
    return f'<path d="M{x} {y-h} L{x+h*0.32:.1f} {y-h*0.45:.1f} L{x+h*0.18:.1f} {y-h*0.45:.1f} L{x+h*0.42:.1f} {y} L{x-h*0.42:.1f} {y} L{x-h*0.18:.1f} {y-h*0.45:.1f} L{x-h*0.32:.1f} {y-h*0.45:.1f} Z" fill="{c}"/>'
s.add(pine(760, 650, 22) + pine(772, 652, 16) + pine(1100, 620, 20, "#4A3A2A") + pine(900, 560, 14, "#3A3358"))
s.add('<path d="M1068 488 C1066 510 1062 540 1056 572" fill="none" stroke="#F2FBFF" stroke-width="6" stroke-opacity="0.9" stroke-linecap="round"/>')
s.glow(1056, 580, 22, "#FFFFFF", 0.6)
s.add('<path d="M872 680 l6 -5 l4 5 l4 -5 l6 5 M924 700 l5 -4 l4 4 l4 -4 l5 4" fill="none" stroke="#2B2140" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"/>')
# distance haze over the far reach, and mist filling the depths (feathered, inside the gap only)
s.add(f'<path d="{gap}" fill="{s.grad(lin([(0, "#DCE4FF", 0.75), (0.25, "#DCE4FF", 0.15), (0.5, "#EAF2FF", 0), (0.78, "#EAF2FF", 0.55), (1, "#EEF4FF", 0.92)]))}"/>')
# her plateau: a lit top surface receding to the back; the lip along the canyon's left rim
s.add(f'<path d="M-40 500 C200 488 600 470 900 452 L960 440 C900 470 820 520 760 560 C700 600 660 640 620 700 L580 840 L-40 840 Z" fill="{s.grad(lin([(0, "#9EDB78", 1), (1, "#6BB24E", 1)]))}"/>')
s.add('<path d="M960 442 C900 472 820 522 760 562 C700 602 660 642 622 702 L584 836" fill="none" stroke="#C8F09E" stroke-width="5" stroke-linecap="round"/>')
s.add('<path d="M-40 790 L580 790 L572 840 L-40 840 Z" fill="#5E4A3A" fill-opacity="0.5"/>')
# the far plateau: its top, its near edge with a lit rim, its cool face below
s.add(f'<path d="M1020 440 C1200 452 1440 470 1640 476 L1640 690 L1230 700 C1220 680 1190 640 1150 590 C1100 540 1060 480 1020 440 Z" fill="{s.grad(lin([(0, "#A6DE84", 1), (1, "#74BB56", 1)]))}"/>')
s.add('<path d="M1230 700 L1640 690 L1640 840 L1270 840 Z" fill="#6E5A6E"/><path d="M1230 700 L1640 690" fill="none" stroke="#D6F5A8" stroke-width="5"/>')
s.add('<path d="M1022 442 C1062 482 1102 542 1152 592 C1192 642 1222 682 1232 702" fill="none" stroke="#C8F09E" stroke-width="4" stroke-linecap="round"/>')
# paths: hers worn to the lip; the far one on towards the castle road
s.add('<path d="M240 520 C320 560 420 570 520 590 C600 604 650 606 692 612" fill="none" stroke="#D9C49A" stroke-width="26" stroke-linecap="round" stroke-opacity="0.85"/>')
s.add('<path d="M1172 592 C1210 560 1170 540 1150 560 M1172 592 C1240 570 1300 560 1380 560" fill="none" stroke="#D9C49A" stroke-width="18" stroke-linecap="round" stroke-opacity="0.85"/>')
# the broken bridge: weathered posts on both lips (painted), runestones at their feet, snapped ropes
def post(x, top, bottom):
    return (f'<path d="M{x-8} {bottom} L{x-7} {top+4} C{x-6} {top-2} {x+6} {top-2} {x+7} {top+4} L{x+8} {bottom} Z" fill="#9A6A3E"/>'
            f'<path d="M{x+1} {top} C{x+6} {top} {x+7} {top+4} {x+7} {top+4} L{x+8} {bottom} L{x+1} {bottom} Z" fill="#6E4628"/>')
for (x, t, b) in [(670, 560, 615), (705, 570, 625), (1150, 545, 595), (1185, 555, 605)]:
    s.add(post(x, t, b))
    s.add(f'<ellipse cx="{x+14}" cy="{b-2}" rx="12" ry="8" fill="#8D93A8"/><path d="M{x+10} {b-4} l4 -3 l4 3" fill="none" stroke="#C9B76A" stroke-width="2"/>')
s.add('<path d="M672 566 C690 590 684 620 700 640 C706 650 700 660 692 662 M707 576 C720 606 712 630 726 650" fill="none" stroke="#8A6A4A" stroke-width="4" stroke-linecap="round"/>')
s.add('<path d="M1150 552 C1140 580 1144 610 1134 630 M1134 630 L1118 664 L1132 670 L1148 636 Z" fill="#9A6A3E" stroke="#8A6A4A" stroke-width="4" stroke-linejoin="round"/>')
# the ghost bridge: dashed gold guide ropes, and six planks that are the letter slots
def along(t):
    x = 705 + t * (1150 - 705)
    y = 600 + t * (585 - 600) + 32 * _m.sin(_m.pi * t)
    return x, y
rope1 = " ".join(f"{'M' if k == 0 else 'L'}{670 + k*(1150-670)/24:.0f} {560 + k*(545-560)/24 + 40*_m.sin(_m.pi*k/24):.0f}" for k in range(25))
s.add(f'<path d="{rope1}" fill="none" stroke="#FFD54F" stroke-width="5" stroke-dasharray="14 10" stroke-linecap="round"/>')
s.glow(928, 610, 260, "#FFE9A0", 0.25)
for i in range(6):
    t = (i + 0.5) / 6
    x, y = along(t)
    x2, y2 = along(min(1, t + 0.02))
    a = _m.degrees(_m.atan2(y2 - y, x2 - x))
    if i == 0:
        # one plank already made: wood, ink-outlined, the letter carved; its runestone lit
        s.add(f'<g transform="translate({x:.0f} {y:.0f}) rotate({a:.1f})"><rect x="-33" y="-37" width="66" height="74" rx="10" fill="#C99059" stroke="{INK}" stroke-width="5"/>'
              f'<rect x="4" y="-37" width="29" height="74" rx="8" fill="#A8723F"/><rect x="-33" y="-37" width="66" height="74" rx="10" fill="none" stroke="{INK}" stroke-width="5"/>'
              f'<text x="0" y="16" text-anchor="middle" font-family="DejaVu Sans" font-weight="bold" font-size="46" fill="#6B4A28" stroke="#F3D6A4" stroke-width="2">B</text></g>')
        s.glow(684, 613, 30, "#FFD54F", 0.9)
    else:
        s.add(f'<g transform="translate({x:.0f} {y:.0f}) rotate({a:.1f})"><rect x="-33" y="-37" width="66" height="74" rx="10" fill="#FFF3B0" fill-opacity="0.28"/>'
              f'<rect x="-33" y="-37" width="66" height="74" rx="10" fill="none" stroke="#6B4A12" stroke-width="8" stroke-dasharray="12 8"/>'
              f'<rect x="-33" y="-37" width="66" height="74" rx="10" fill="none" stroke="#FFD54F" stroke-width="5" stroke-dasharray="12 8"/></g>')
# a sign behind her showing a little bridge (painted); the reward on the far side
s.add('<rect x="466" y="500" width="10" height="70" fill="#7A5434"/><path d="M430 470 L512 470 L512 512 L430 512 Z" fill="#C79559"/><path d="M440 500 C458 486 484 486 502 500 M444 500 L444 492 M498 500 L498 492" fill="none" stroke="#5A3C22" stroke-width="4" stroke-linecap="round"/>')
s.glow(1360, 586, 80, "#FFE27A", 0.45)
s.add('<ellipse cx="1372" cy="628" rx="70" ry="12" fill="#2E3A2A" fill-opacity="0.35"/>')
s.add(f'<g stroke="{INK}" stroke-width="5" stroke-linejoin="round"><rect x="1310" y="568" width="104" height="58" rx="6" fill="#8A6A8E"/><path d="M1310 568 C1310 540 1414 540 1414 568 Z" fill="#9E7CA2"/>'
      f'<path d="M1310 586 L1414 586 M1310 608 L1414 608" fill="none" stroke="#5E5A66" stroke-width="7"/><path d="M1310 586 L1414 586 M1310 608 L1414 608" fill="none" stroke="#B8BCC8" stroke-width="3"/>'
      f'<path d="M1362 566 L1378 576 L1378 596 L1362 606 L1346 596 L1346 576 Z" fill="#FFD54F" stroke-width="4"/><path d="M1362 566 L1370 588 L1354 588 Z" fill="none" stroke-width="2.5"/></g>')
# her: on her plateau, near the path
wizard_at(s, 330, 640, 0.6)
# framing: a cool dark rock and ferns at the bottom right, a shadowed trunk at the left edge
s.add('<path d="M1460 840 L1470 740 C1490 690 1540 660 1600 650 L1640 650 L1640 840 Z" fill="#2E3A4E"/>')
for (x, y, a) in [(1480, 720, -40), (1520, 690, -20), (1570, 680, 0)]:
    s.add(f'<path d="M{x} {y+60} C{x-10} {y+20} {x+10} {y-30} {x+40} {y-50} C{x+20} {y-10} {x+14} {y+30} {x+10} {y+60} Z" fill="#33503F" transform="rotate({a} {x} {y+60})"/>')
# the tray: the letters centred, a button to hear the word again at the left
def speaker(x, y):
    return (f'<g stroke="{INK}" stroke-width="5" stroke-linejoin="round"><circle cx="{x}" cy="{y}" r="44" fill="#7FD8FF"/>'
            f'<path d="M{x-20} {y-10} L{x-8} {y-10} L{x+6} {y-24} L{x+6} {y+24} L{x-8} {y+10} L{x-20} {y+10} Z" fill="#FFFFFF" stroke-width="4"/>'
            f'<path d="M{x+14} {y-12} C{x+22} {y-6} {x+22} {y+6} {x+14} {y+12} M{x+22} {y-22} C{x+36} {y-10} {x+36} {y+10} {x+22} {y+22}" fill="none" stroke-width="4"/></g>')
tray(s, speaker(110, 916) + "".join(crystal_letter(x, 916, ch) for x, ch in [(525, "G"), (635, "E"), (745, "I"), (855, "R"), (965, "D"), (1075, "T")]))
open("scene2-gorge.svg", "w").write(s.svg())

# ---- 2. The crystal cavern (number magic: 3 + 4 = 7), redrawn to the third review ------------
# Daylight from a crack at the upper left falls on the wizard; a deep blue-teal back wall of rock
# faces in three tones; a warm stone door with runes on its arch band, 7 shown as five dots over
# two, two sockets shaped like the pebbles; sandstone pebbles 3, 4, 5, 6 (only 3 + 4 makes 7).
s = Scene()
s.add(f'<rect width="{W}" height="{H}" fill="{s.grad(lin([(0, "#173048", 1), (0.55, "#22476A", 1), (1, "#142338", 1)]))}"/>')
r = random.Random(31)
# the back wall: rock masses, each a lit face (upper left), a mid face and a shadow face
for (cx, cy, rw, rh) in [(120, 300, 220, 200), (420, 250, 260, 220), (760, 210, 280, 200), (1340, 230, 300, 220), (1560, 340, 200, 240), (300, 560, 260, 200), (1500, 580, 240, 200)]:
    p = [(cx - rw, cy + rh*0.3), (cx - rw*0.6, cy - rh*0.6), (cx + rw*0.1, cy - rh), (cx + rw*0.8, cy - rh*0.5), (cx + rw, cy + rh*0.4), (cx + rw*0.2, cy + rh*0.8), (cx - rw*0.5, cy + rh*0.7)]
    d = "M" + " L".join(f"{x:.0f} {y:.0f}" for x, y in p) + " Z"
    s.add(f'<path d="{d}" fill="#22476A"/>')
    s.add(f'<path d="M{p[0][0]:.0f} {p[0][1]:.0f} L{p[1][0]:.0f} {p[1][1]:.0f} L{p[2][0]:.0f} {p[2][1]:.0f} L{cx:.0f} {cy:.0f} Z" fill="#2F5E86"/>')
    s.add(f'<path d="M{p[3][0]:.0f} {p[3][1]:.0f} L{p[4][0]:.0f} {p[4][1]:.0f} L{p[5][0]:.0f} {p[5][1]:.0f} L{cx:.0f} {cy:.0f} Z" fill="#183450"/>')
# stalactites: grouped, varied; the far layer paler and smaller
for (x0, x1, n, far) in [(60, 460, 6, True), (560, 820, 4, True), (1150, 1580, 6, True), (20, 380, 4, False), (640, 760, 2, False), (1260, 1600, 4, False)]:
    for k in range(n):
        x = x0 + (x1 - x0) * (k + r.uniform(0.2, 0.8)) / n
        h = r.uniform(50, 110) if far else r.uniform(110, 210)
        w = r.uniform(14, 22) if far else r.uniform(24, 38)
        lit, shade = ("#2C4E70", "#22405E") if far else ("#122436", "#0B1826")
        s.add(f'<path d="M{x-w:.0f} -10 L{x+w:.0f} -10 L{x+3:.0f} {h:.0f} Z" fill="{lit}"/><path d="M{x+2:.0f} -10 L{x+w:.0f} -10 L{x+3:.0f} {h:.0f} Z" fill="{shade}"/>')
# the crack of daylight at the upper left, and its shaft falling on the wizard, dust in it
s.add('<path d="M170 -10 L230 26 L260 8 L320 40 L360 14 L420 -10 Z" fill="#FFF6DA"/>')
s.add(f'<path d="M170 0 L420 0 L700 790 L230 790 Z" fill="{s.grad(lin([(0, "#FFF6DA", 0.45), (1, "#FFF6DA", 0.06)]))}"/>')
for k in range(14):
    s.add(f'<circle cx="{r.uniform(260, 600):.0f}" cy="{r.uniform(120, 720):.0f}" r="{r.uniform(1.5, 3.5):.1f}" fill="#FFF6DA" fill-opacity="0.7"/>')
# the floor, and a rune circle under the door
s.add(f'<path d="M-40 1000 L-40 720 C300 700 600 712 900 704 C1200 696 1400 710 1640 700 L1640 1000 Z" fill="{s.grad(lin([(0, "#2E4A66", 1), (1, "#162638", 1)]))}"/>')
s.add('<ellipse cx="1080" cy="770" rx="270" ry="46" fill="none" stroke="#8FD8FF" stroke-width="6" opacity="0.6"/><ellipse cx="1080" cy="770" rx="220" ry="34" fill="none" stroke="#8FD8FF" stroke-width="3" stroke-dasharray="14 10" opacity="0.6"/>')
# crystal clusters, painted (no ink), glowing; the ceiling ones rooted in rock off the top edge
def cluster(x, y, c, d, glowc, sc=1.0, flip=1):
    s.glow(x, y - 70 * sc * flip, 150 * sc, glowc, 0.5)
    for (dx, h, w) in [(-34, 120, 26), (0, 170, 32), (36, 100, 24), (-60, 70, 18), (60, 64, 18)]:
        X = x + dx * sc
        s.add(f'<path d="M{X-w*sc} {y-6*sc*flip} L{X-w*sc*0.7} {y-h*sc*0.75*flip} L{X} {y-h*sc*flip} L{X+w*sc*0.7} {y-h*sc*0.75*flip} L{X+w*sc} {y-6*sc*flip} Z" fill="{c}"/>'
              f'<path d="M{X} {y-h*sc*flip} L{X+w*sc*0.7} {y-h*sc*0.75*flip} L{X+w*sc} {y-6*sc*flip} L{X+3} {y-6*sc*flip} Z" fill="{d}"/>'
              f'<path d="M{X-w*sc*0.45} {y-h*sc*0.55*flip} L{X-w*sc*0.2} {y-h*sc*0.8*flip}" stroke="#FFFFFF" stroke-width="4" stroke-opacity="0.8"/>')
    base = f'M{x-90*sc} {y+4*flip} C{x-70*sc} {y-24*sc*flip} {x+70*sc} {y-24*sc*flip} {x+90*sc} {y+4*flip} C{x+60*sc} {y+18*flip} {x-60*sc} {y+18*flip} {x-90*sc} {y+4*flip} Z'
    s.add(f'<path d="{base}" fill="#1A3048"/>')
def rooted(x, w, h):
    s.add(f'<path d="M{x-w} -20 L{x+w} -20 L{x+w*0.9} {h*0.7:.0f} C{x+w*0.5} {h} {x-w*0.4} {h} {x-w*0.9} {h*0.75:.0f} Z" fill="#132638"/>')
cluster(80, 722, "#6FE6FF", "#22A9D0", "#6FE6FF", 0.8)
cluster(1520, 712, "#FF8BE0", "#D04BB0", "#FF8BE0", 1.0)
cluster(1420, 64, "#7CFF9B", "#33C764", "#7CFF9B", 0.7, -1)
rooted(1420, 110, 74)
cluster(640, 58, "#FF8BE0", "#D04BB0", "#FF8BE0", 0.55, -1)
rooted(640, 80, 66)
# the rune door: warm stone, a shadowed jamb on the right, a contact shadow; runes on its arch band
s.add('<ellipse cx="1090" cy="744" rx="250" ry="20" fill="#0A1420" fill-opacity="0.55"/>')
door = s.grad(lin([(0, "#D8C6A4", 1), (1, "#9C8A6C", 1)]))
s.add(f'<g stroke="{INK}" stroke-width="6" stroke-linejoin="round">'
      f'<path d="M860 740 L860 380 C860 200 1300 200 1300 380 L1300 740 Z" fill="{door}"/>'
      f'<path d="M920 740 L920 400 C920 280 1240 280 1240 400 L1240 740 Z" fill="#4E3E30"/></g>')
s.add('<path d="M1240 400 C1240 330 1220 300 1196 290 C1216 330 1218 360 1218 400 L1218 740 L1240 740 Z" fill="#2E2218"/>')
s.add(f'<path d="M1080 300 L1080 740" fill="none" stroke="{INK}" stroke-width="5"/>')
def bez(t, p0, p1, p2, p3):
    u = 1 - t
    return u*u*u*p0 + 3*u*u*t*p1 + 3*u*t*t*p2 + t*t*t*p3
GLYPHS = [
    lambda x, y: f'M{x} {y} m-9 0 a9 9 0 1 1 9 9 a5 5 0 1 1 -2 -6',                       # spiral
    lambda x, y: f'M{x+6} {y-10} a11 11 0 1 0 0 20 a8 8 0 1 1 0 -20',                     # moon
    lambda x, y: f'M{x} {y-11} L{x+3} {y-3} L{x+11} {y-3} L{x+4} {y+2} L{x+7} {y+10} L{x} {y+5} L{x-7} {y+10} L{x-4} {y+2} L{x-11} {y-3} L{x-3} {y-3} Z',  # star
    lambda x, y: f'M{x} {y-11} L{x+11} {y+9} L{x-11} {y+9} Z M{x} {y+3} m-3 0 a3 3 0 1 0 6 0 a3 3 0 1 0 -6 0',  # eye in a triangle
    lambda x, y: f'M{x-11} {y+2} C{x-6} {y-8} {x-2} {y+10} {x+3} {y} C{x+6} {y-8} {x+10} {y+6} {x+12} {y}',  # wave
]
runes = ""
for k in range(7):
    t = (k + 0.5) / 7
    x = (bez(t, 860, 860, 1300, 1300) + bez(t, 920, 920, 1240, 1240)) / 2
    y = (bez(t, 380, 200, 200, 380) + bez(t, 400, 280, 280, 400)) / 2
    runes += f'<path d="{GLYPHS[k % 5](round(x), round(y))}" fill="none"/>'
for k, y in enumerate([480, 600, 700]):
    runes += f'<path d="{GLYPHS[(k + 2) % 5](890, y)}" fill="none"/><path d="{GLYPHS[(k + 4) % 5](1270, y)}" fill="none"/>'
s.add(f'<g stroke="#FFD54F" stroke-width="3.5" stroke-linecap="round" stroke-linejoin="round" opacity="0.95">{runes}</g>')
# the plaque: 7, and seven dots as five over two (the way the pebbles show theirs)
s.glow(1080, 400, 130, "#FFD54F", 0.6)
s.add(f'<circle cx="1080" cy="396" r="78" fill="#FFE9A0" stroke="{INK}" stroke-width="5"/>')
s.add(f'<text x="1080" y="430" text-anchor="middle" font-family="DejaVu Sans" font-weight="bold" font-size="92" fill="#7A4BD0" stroke="{INK}" stroke-width="5" paint-order="stroke">7</text>')
for k in range(7):
    row, col = divmod(k, 5)
    n = 5 if row == 0 else 2
    s.add(f'<circle cx="{1080 - (n-1)*13 + col*26}" cy="{506 + row*28}" r="10" fill="#FFE27A" stroke="{INK}" stroke-width="3.5"/>')
# two sockets shaped like the pebbles, a + between them
for x in (990, 1170):
    s.add(f'<ellipse cx="{x}" cy="644" rx="74" ry="64" fill="#2A2018" stroke="{INK}" stroke-width="6"/><ellipse cx="{x}" cy="644" rx="74" ry="64" fill="none" stroke="#FFD54F" stroke-width="4" stroke-dasharray="12 10"/>')
s.add(f'<text x="1080" y="664" text-anchor="middle" font-family="DejaVu Sans" font-weight="bold" font-size="56" fill="#FFE27A" stroke="{INK}" stroke-width="5" paint-order="stroke">+</text>')
# the shy mimic, peeking, over at the left (out of the goal area)
s.add(f'<g stroke="{INK}" stroke-width="5" stroke-linejoin="round" transform="translate(-1150 22)"><rect x="1360" y="660" width="110" height="64" rx="8" fill="#9A5A2A"/><path d="M1360 660 L1470 660 L1462 628 L1368 628 Z" fill="#B26A33"/><path d="M1370 660 L1380 670 L1390 660 L1400 670 L1410 660 L1420 670 L1430 660 L1440 670 L1450 660 L1460 670" fill="#FFFFFF" stroke-width="3"/><path d="M1400 668 C1396 690 1420 694 1418 670" fill="#FF6F8E" stroke-width="3"/><circle cx="1392" cy="646" r="7" fill="#FFFFFF" stroke-width="3"/><circle cx="1394" cy="647" r="3" fill="{INK}" stroke="none"/><circle cx="1436" cy="646" r="7" fill="#FFFFFF" stroke-width="3"/><circle cx="1438" cy="647" r="3" fill="{INK}" stroke="none"/></g>')
wizard_at(s, 460, 790, 0.6)
def pebble(x, y, n, c="#E8C48A", d="#C49A5C"):
    pips = "".join(f'<circle cx="{x - (min(n,5)-1)*11 + (k%5)*22}" cy="{y+16 + (k//5)*19}" r="9" fill="#7A4BD0" stroke="{INK}" stroke-width="3"/>' for k in range(n))
    return (f'<g stroke="{INK}" stroke-width="5"><ellipse cx="{x}" cy="{y}" rx="66" ry="56" fill="{c}"/><path d="M{x+10} {y-54} C{x+60} {y-40} {x+76} {y+20} {x+40} {y+46} C{x+30} {y+20} {x+30} {y-20} {x+10} {y-54} Z" fill="{d}" stroke="none"/><ellipse cx="{x}" cy="{y}" rx="66" ry="56" fill="none"/></g>'
            f'<text x="{x}" y="{y-6}" text-anchor="middle" font-family="DejaVu Sans" font-weight="bold" font-size="46" fill="#FFFFFF" stroke="{INK}" stroke-width="6" paint-order="stroke">{n}</text>' + pips)
tray(s, pebble(700, 900, 3) + pebble(900, 900, 4) + pebble(1100, 900, 5) + pebble(1300, 900, 6))
open("scene2-cavern.svg", "w").write(s.svg())

# ---- 3. The dragon's hall (counting: how many gems?) ----------------------------------------
s = Scene()
s.add(f'<rect width="{W}" height="{H}" fill="{s.grad(lin([(0, "#6E4A3A", 1), (1, "#9C6A4E", 1)]))}"/>')
# arched windows with light beams, columns
for x in [300, 800, 1300]:
    s.add(f'<path d="M{x-80} 420 L{x-80} 200 C{x-80} 100 {x+80} 100 {x+80} 200 L{x+80} 420 Z" fill="{s.grad(lin([(0, "#FFE9B8", 1), (1, "#F2B866", 1)]))}"/>')
    s.add(f'<path d="M{x-80} 420 L{x+80} 420 L{x+260} 1000 L{x+60} 1000 Z" fill="#FFE2A0" fill-opacity="0.18"/>')
for x in [40, 550, 1050, 1560]:
    s.add(f'<rect x="{x-46}" y="0" width="92" height="760" fill="{s.grad(lin([(0, "#8A6250", 1), (0.5, "#A87A62", 1), (1, "#6E4A3A", 1)], 0, 0, 1, 0))}"/>')
# banners with a d20
for x in [550, 1050]:
    s.add(f'<g stroke="{INK}" stroke-width="5" stroke-linejoin="round"><path d="M{x-60} 120 L{x+60} 120 L{x+60} 380 L{x} 340 L{x-60} 380 Z" fill="#C8324F"/><rect x="{x-60}" y="112" width="120" height="22" fill="#FFC83D"/>'
          f'<path d="M{x} 190 L{x+34} 210 L{x+34} 252 L{x} 272 L{x-34} 252 L{x-34} 210 Z" fill="#FFE27A"/><path d="M{x} 190 L{x+18} 236 L{x-18} 236 Z M{x-34} 210 L{x-18} 236 M{x+34} 210 L{x+18} 236 M{x} 272 L{x-18} 236 M{x} 272 L{x+18} 236" fill="none" stroke-width="3"/></g>')
s.add(f'<path d="M-40 1000 L-40 760 L1640 760 L1640 1000 Z" fill="{s.grad(lin([(0, "#7A5040", 1), (1, "#4E2F24", 1)]))}"/>')
# the hoard: a soft painted mound behind (not for counting)
s.add(f'<path d="M740 790 C800 520 1000 420 1180 420 C1360 420 1540 520 1620 790 Z" fill="{s.grad(lin([(0, "#FFE08A", 1), (1, "#E0A21C", 1)]))}"/>')
r = random.Random(8)
for i in range(40):
    x, y = r.uniform(820, 1560), r.uniform(560, 780)
    s.add(f'<ellipse cx="{x:.0f}" cy="{y:.0f}" rx="16" ry="6" fill="#FFF3B8" fill-opacity="0.55"/>')
# the dragon, redrawn to the review (dragon.py)
import dragon
_dd, _do = dragon.dragon()
s.defs += _dd
s.add(_do)
# the countable set: six gems on a velvet cushion, clearly apart
s.add(f'<g stroke="{INK}" stroke-width="6" stroke-linejoin="round"><path d="M420 744 C420 704 860 704 860 744 L860 772 C860 802 420 802 420 772 Z" fill="#7A2E8E"/><path d="M420 744 C420 704 860 704 860 744 C860 764 420 764 420 744 Z" fill="#9C45B3"/></g>')
for i, (c, dd) in enumerate([("#FF4D6D", "#C22748"), ("#5FE3FF", "#22A9D0"), ("#7CFF9B", "#33C764"), ("#FFD54F", "#D99A12"), ("#B77CFF", "#7E44D6"), ("#FF9F43", "#D46E12")]):
    x = 465 + i * 70
    s.glow(x, 712, 46, c, 0.6)
    s.add(f'<g stroke="{INK}" stroke-width="5" stroke-linejoin="round"><path d="M{x} 684 L{x+26} 712 L{x} 742 L{x-26} 712 Z" fill="{c}"/><path d="M{x} 684 L{x+26} 712 L{x} 742 Z" fill="{dd}" stroke="none"/><path d="M{x-10} 702 L{x-4} 694" stroke="#FFFFFF" stroke-width="4"/></g>')
for x, y, c in [(1460, 300, "#FFB347"), (140, 300, "#FFB347")]:
    s.glow(x, y, 120, c, 0.7)
    s.add(f'<g stroke="{INK}" stroke-width="5" stroke-linejoin="round"><path d="M{x-18} 360 L{x+18} 360 L{x+12} 310 L{x-12} 310 Z" fill="#6E4320"/><path d="M{x} 310 C{x-30} 280 {x-6} 250 {x} 230 C{x+10} 260 {x+28} 280 {x} 310 Z" fill="#FF9F1C"/><path d="M{x} 300 C{x-12} 288 {x-2} 274 {x} 266 C{x+6} 280 {x+12} 290 {x} 300 Z" fill="#FFE27A" stroke="none"/></g>')
wizard_at(s, 260, 800, 0.6, "think")
def numtile(x, y, n):
    return (f'<g stroke="{INK}" stroke-width="5"><rect x="{x-50}" y="{y-50}" width="100" height="100" rx="20" fill="#FFF3D0"/></g>'
            f'<text x="{x}" y="{y+22}" text-anchor="middle" font-family="DejaVu Sans" font-weight="bold" font-size="62" fill="#7A4BD0" stroke="{INK}" stroke-width="5" paint-order="stroke">{n}</text>')
tray(s, numtile(640, 912, 4) + numtile(780, 912, 5) + numtile(920, 912, 6) + numtile(1060, 912, 7))
open("scene2-hall.svg", "w").write(s.svg())
