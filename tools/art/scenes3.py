# The forest (words on wisps), the tavern (orders spelled on the board), the sky islands (words on
# clouds) and the garden, redrawn to the fourth review. Scenery painted, no ink; creatures inked at
# the wizard's line weight and in files of their own, so they move; what she earns (the lit path,
# the rainbow) is a file of its own too. Light from the upper left. --show composes samples to look at.
import math, os, random, sys
import wiz
from things import p, c, e, rr, sh, eye, star, blush, T as THINGS
_src = open("scenes2.py").read()
exec(compile(_src[:_src.index("# ---- 1. The gorge")], "scenes2-helpers", "exec"))
os.makedirs("out", exist_ok=True)
def ink(x, y, k, body): return f'<g transform="translate({x} {y}) scale({k})" stroke-linejoin="round" stroke-linecap="round">{body}</g>'
def save(name, s): open(f"out/{name}.svg", "w").write(s.svg())
def piece(name, w, h, body, defs=""):
    open(f"out/{name}.svg", "w").write(f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {w} {h}" width="{w}" height="{h}"><defs>{defs}</defs><g stroke-linejoin="round" stroke-linecap="round">{body}</g></svg>')
def show(name, s, parts):
    s.add(parts); open(f"show-{name}.svg", "w").write(s.svg())
def cumulus(s, cx, cy, w, h, top="#FFFFFF", under="#C9D4F2", a=1):
    # a full cloud on a flat base: a hull, lobes well overlapped, one gradient from lit to shaded
    g = s.grad(lin([(0, top, a), (0.55, top, a), (1, under, a)]))
    x0, x1, y1 = cx - w/2, cx + w/2, cy + h*0.42
    s.add(f'<path d="M{x0+h*0.2:.0f} {y1:.0f} C{x0-h*0.15:.0f} {y1:.0f} {x0-h*0.1:.0f} {cy-h*0.05:.0f} {x0+w*0.14:.0f} {cy:.0f} C{x0+w*0.14:.0f} {cy-h*0.5:.0f} {x0+w*0.4:.0f} {cy-h*0.62:.0f} {x0+w*0.47:.0f} {cy-h*0.3:.0f} C{x0+w*0.56:.0f} {cy-h*0.55:.0f} {x0+w*0.8:.0f} {cy-h*0.42:.0f} {x0+w*0.8:.0f} {cy-h*0.06:.0f} C{x1+h*0.08:.0f} {cy-h*0.12:.0f} {x1+h*0.12:.0f} {y1:.0f} {x1-h*0.2:.0f} {y1:.0f} Z" fill="{g}"/>')

# ---- The creatures: ink about 5 here, drawn at about 0.7, as the wizard's ----------------------
def fur(pts, d=9):
    """An outline through [pts] with little tufts at each."""
    out = f"M{pts[0][0]} {pts[0][1]}"
    for (x0, y0), (x1, y1) in zip(pts, pts[1:] + pts[:1]):
        mx, my = (x0+x1)/2, (y0+y1)/2; dx, dy = x1-x0, y1-y0; L = math.hypot(dx, dy) or 1
        out += f" Q{mx + dy/L*d*1.8:.0f} {my - dx/L*d*1.8:.0f} {x1} {y1}"
    return out + " Z"
RU, RUS, RUL, CR, BLU = "#B5583A", "#8A3D28", "#CF7350", "#F6E6C6", "#8FA6BE"
owlbear = ('<ellipse cx="220" cy="502" rx="180" ry="20" fill="#1B3A2C" fill-opacity="0.4"/>'
  + e(138, 478, 62, 34, RU, 5) + e(300, 478, 62, 34, RU, 5) + "".join(e(x, 486, 9, 10, "#F0B9A0", 0) for x in (106, 132, 158, 270, 296, 322)) + "".join(p(f"M{x-7} 500 L{x} 510 L{x+7} 500", "#F6E6C6", 3.5) for x in (100, 126, 152, 274, 300, 326))
  + p(fur([(96, 250), (150, 214), (290, 214), (344, 250), (380, 330), (372, 420), (330, 474), (220, 488), (110, 474), (66, 420), (60, 330)]), RU, 5) + sh("M318 236 C384 300 384 430 300 476 C340 410 346 310 318 236 Z", RUS)
  + p(fur([(156, 300), (220, 284), (284, 300), (298, 380), (272, 446), (220, 458), (168, 446), (142, 380)], 6), CR, 4)
  + p("M330 262 C392 284 410 360 376 420 C350 440 326 420 330 390 C338 350 326 320 310 300 Z", RU, 5) + p("M350 416 l-4 14 M364 414 l2 14 M376 406 l8 11", sw=4)
  + p("M104 268 C70 250 44 206 40 150 C44 120 86 116 96 146 C104 190 128 214 150 226 Z", RU, 5) + e(64, 132, 38, 36, RU, 5) + e(62, 138, 17, 14, "#F0B9A0", 0) + "".join(e(x, y, 7, 7, "#F0B9A0", 0) for (x, y) in ((42, 116), (62, 108), (82, 116))) + p("M34 104 L28 90 L44 96 M58 95 L60 80 L70 94 M84 102 L96 92 L94 108", CR, 3.5)
  + c(104, 66, 28, RU, 5) + c(336, 66, 28, RU, 5) + c(106, 68, 14, "#F0B9A0", 0) + c(334, 68, 14, "#F0B9A0", 0)
  + p(fur([(118, 80), (160, 40), (220, 28), (280, 40), (322, 80), (334, 140), (300, 196), (220, 220), (140, 196), (106, 140)], 6), RU, 5) + sh("M296 58 C338 104 324 176 262 206 C294 160 308 106 296 58 Z", RUS)
  + p("M148 46 L138 8 L180 34 M292 46 L302 8 L260 34", BLU, 4) + p("M220 60 C196 40 140 58 140 118 C140 170 190 190 220 158 C250 190 300 170 300 118 C300 58 244 40 220 60 Z", CR, 4) + p("M220 62 C206 82 206 104 220 118 C234 104 234 82 220 62 Z", BLU, 3.5)
  + c(178, 116, 28, "#FFFFFF", 4) + c(262, 116, 28, "#FFFFFF", 4) + eye(170, 120, 16) + eye(254, 120, 16) + p("M148 104 Q176 78 206 102 M234 102 Q264 78 292 104", sw=5, stroke=INK)
  + p("M196 146 C206 130 234 130 244 146 C238 160 230 166 220 170 C210 166 202 160 196 146 Z", "#FFC83D", 4) + p("M200 164 Q220 196 240 164 Q220 176 200 164 Z", "#8A2F3C", 4) + e(150, 160, 14, 8, "#FF9AA2", 0) + e(290, 160, 14, 8, "#FF9AA2", 0)
  + p("M136 204 L150 232 L166 212 L184 240 L202 218 L220 246 L238 218 L256 240 L274 212 L290 232 L304 204 C262 226 178 226 136 204 Z", BLU, 4))
piece("owlbear", 430, 530, owlbear)

GB, GBS, EAR = "#8FC25E", "#6A9A45", "#F2A6A0"
goblin = (p("M96 214 C54 232 34 290 30 340 L330 340 C326 290 306 232 264 214 Z", "#F6EEDC", 5) + sh("M262 218 C300 236 318 290 322 336 L276 336 C286 290 280 250 262 218 Z", "#D9CCB2")
  + p("M128 206 L128 262 L232 262 L232 206", sw=5) + p("M126 250 L234 250 L246 340 L114 340 Z", "#4F8FBF", 5) + p("M156 280 L204 280 L200 312 L160 312 Z", "#3F78A5", 4) + p("M258 210 C292 214 300 262 288 300 L262 296 C268 262 262 236 246 222 Z", "#FFFFFF", 4) + p("M264 284 L290 288", sw=4, stroke="#D94A5A")
  + p("M78 118 C40 92 14 52 10 20 C44 24 88 52 104 84 Z", GB, 5) + p("M76 104 C52 82 34 56 28 38 C52 46 78 64 90 84 Z", EAR, 0) + p("M282 118 C320 92 346 52 350 20 C334 22 326 34 322 30 C296 40 270 62 256 84 Z", GB, 5) + p("M284 104 C308 82 326 56 332 38 C308 46 282 64 270 84 Z", EAR, 0)
  + p("M180 46 C244 46 278 84 272 134 C266 188 226 220 180 220 C134 220 94 188 88 134 C82 84 116 46 180 46 Z", GB, 5) + sh("M236 62 C282 96 274 180 212 210 C246 168 254 110 236 62 Z", GBS)
  + p("M104 72 C82 32 116 2 148 18 C164 -10 210 -8 220 18 C254 4 284 34 258 72 C214 56 146 56 104 72 Z", "#FFFFFF", 5) + p("M104 72 C146 56 214 56 258 72 L254 92 C214 76 146 76 108 92 Z", "#FFFFFF", 5)
  + c(142, 126, 22, "#FFFFFF", 4) + c(214, 126, 22, "#FFFFFF", 4) + eye(134, 130, 12) + eye(206, 130, 12)
  + p("M116 166 C140 200 220 200 244 166 C216 178 144 178 116 166 Z", "#7A2E3E", 4) + p("M124 170 C150 180 210 180 236 170 L228 180 C206 188 154 188 132 180 Z", "#FFFFFF", 0)
  + p("M170 128 C150 150 140 164 156 172 C176 178 200 172 196 156 C194 146 190 138 188 128", GB, 5) + sh("M186 134 C196 150 198 166 176 172 C184 160 186 148 186 134 Z", GBS) + e(112, 160, 14, 8, "#FF9AA2", 0) + e(250, 160, 14, 8, "#FF9AA2", 0))
piece("goblin", 360, 354, f'<g transform="translate(0 14)">{goblin}</g>')
hands = "".join(p(f"M{x-24} 34 C{x-30} 8 {x+30} 8 {x+24} 34 Z", GB, 5) + p(f"M{x-8} 20 L{x-8} 34 M{x+8} 20 L{x+8} 34", sw=3.5) for x in (60, 300))

GO, GOS, GOL = "#E8A53C", "#C07F22", "#F6C873"
griffin = ('<ellipse cx="190" cy="352" rx="140" ry="16" fill="#2F6A34" fill-opacity="0.45"/>'
  + p("M292 316 C350 318 366 262 340 214", sw=17) + p("M292 316 C350 318 366 262 340 214", sw=8, stroke=GO) + p("M340 218 C318 200 322 172 344 150 C366 170 368 200 350 220 Z", "#8A5420", 4)
  + e(228, 270, 86, 74, GO, 5) + sh("M276 212 C330 246 318 326 246 342 C288 306 292 258 276 212 Z", GOS) + e(262, 332, 44, 24, GO, 5) + p("M284 340 l0 12 M268 344 l0 11", sw=4) + e(176, 342, 34, 17, GO, 5)
  + '<g transform="translate(205 226) scale(1.2) translate(-218 -222)">' + p("M218 222 C226 150 290 92 366 84 C350 100 356 112 338 120 C348 134 330 146 318 146 C322 164 302 176 288 172 C284 204 250 236 218 222 Z", "#FFFFFF", 5) + sh("M352 92 C344 104 348 112 334 118 C344 132 328 142 314 143 C318 160 300 172 284 168 C280 194 258 214 236 220 C290 190 318 130 352 92 Z", "#D9DEEC") + p("M240 206 C254 176 276 156 300 144 M236 194 C250 160 286 128 322 116", sw=3.5, stroke="#AEB7CE") + '</g>'
  + p("M80 206 C62 256 78 304 120 310 C166 314 200 286 204 214 Z", GOL, 5) + p("M92 262 q9 12 18 0 M116 274 q9 12 18 0 M140 262 q9 12 18 0", sw=3.5, stroke=GOS)
  + p("M104 290 C102 300 104 320 100 338 M134 290 C136 300 138 322 140 338", sw=27) + p("M104 292 C102 300 104 320 100 336 M134 292 C136 300 138 322 140 336", sw=18, stroke="#FFC83D") + p("M84 352 L100 334 L116 352 M100 334 L100 354 M124 352 L140 334 L156 352 M140 334 L140 354", sw=9) + p("M86 351 L100 336 L114 351 M100 336 L100 352 M126 351 L140 336 L154 351 M140 336 L140 352", sw=4, stroke="#FFC83D")
  + p("M66 192 L84 232 L98 212 L114 248 L132 218 L150 250 L164 216 L186 236 L188 186 Z", CR, 5)
  + p("M150 52 C176 20 214 14 232 22 C216 34 214 44 220 50 C204 52 200 62 206 70 C190 70 176 84 168 96 Z", GOS, 5) + p("M124 36 C194 34 214 92 198 146 C186 196 136 218 96 206 C48 192 34 140 46 96 C56 56 90 38 124 36 Z", GOL, 5) + sh("M172 60 C208 110 194 184 126 204 C166 164 178 112 172 60 Z", GO)
  + sh("M100 84 C66 84 50 110 52 146 C58 182 92 198 122 186 C150 172 156 140 144 114 C136 94 120 84 100 84 Z", "#FFF3D6") + p("M66 118 C40 112 14 122 12 146 C12 160 22 164 30 158 C30 170 44 172 60 166 C74 160 78 148 76 136 Z", "#FFC83D", 5) + p("M26 158 C40 150 56 152 72 160 C82 164 90 160 94 152", sw=4.5) + p("M36 132 l6 3", sw=4)
  + c(112, 118, 27, "#FFFFFF", 4) + eye(105, 121, 17) + c(110, 113, 6, "#FFFFFF", 0) + e(120, 160, 14, 8, "#FF9AA2", 0))
piece("griffin", 410, 372, griffin)

# the wisp and the answer cloud (the game writes the word on them in ink)
wg = rad([(0, "#FFF6C4", 0.95), (0.62, "#FFE98A", 0.5), (1, "#FFE27A", 0)])
wb = lin([(0, "#FFFDEB", 1), (1, "#FFE48A", 1)])
wisp = (f'<ellipse cx="140" cy="140" rx="138" ry="110" fill="{wg[1]}"/>'
  + f'<path d="M140 226 C70 226 26 194 30 148 C33 116 60 104 66 74 C84 82 92 94 92 108 C104 84 104 52 128 14 C140 44 168 58 170 98 C178 86 180 72 176 56 C206 74 206 98 222 114 C240 128 252 140 250 160 C246 202 200 226 140 226 Z" fill="{wb[1]}" stroke="{INK}" stroke-width="5"/>'
  + p("M118 104 q7 -10 14 0 M150 104 q7 -10 14 0", sw=5) + e(108, 114, 8, 5, "#FFB59A", 0) + e(174, 114, 8, 5, "#FFB59A", 0))
piece("wisp", 280, 250, wisp, wg[0] + wb[0])
cb = lin([(0, "#FFFFFF", 1), (0.5, "#FFFFFF", 1), (1, "#C6DBF6", 1)])
CL = "M44 142 C4 142 6 88 44 88 C44 40 100 24 118 56 C142 22 202 40 198 84 C240 82 246 142 202 142 Z"
step = f'<path d="{CL}" fill="none" stroke="#FFD54F" stroke-width="15" stroke-opacity="0.75"/><path d="{CL}" fill="{cb[1]}" stroke="{INK}" stroke-width="5"/>'
piece("cloud", 248, 168, step, cb[0])

# ---- The forest ------------------------------------------------------------------------------
s = Scene(); r = random.Random(11)
s.add(f'<rect width="{W}" height="{H}" fill="{s.grad(lin([(0, "#CFF0D2", 1), (0.5, "#A3D9B6", 1), (1, "#3F7F68", 1)]))}"/>')
s.glow(300, 60, 660, "#FFF6C8", 0.95); s.glow(880, 380, 420, "#F4FFE6", 0.75)
def trunk(x, w, base, lit, dark, lean=0, branch=0, moss=None):
    g = s.grad(lin([(0, lit, 1), (0.45, lit, 1), (1, dark, 1)], 0, 0, 1, 0)); h = w/2
    if branch: s.add(f'<path d="M{x+h*0.4*branch+lean*0.6} 270 C{x+branch*w} 230 {x+branch*w*1.7} 190 {x+branch*w*2.5} 50 L{x+branch*w*2.8} 54 C{x+branch*w*2.1} 214 {x+branch*w*1.3} 270 {x+h*0.4*branch+lean*0.6} 330 Z" fill="{lit}"/>')
    s.add(f'<path d="M{x-h} -10 C{x-h+lean} {base-330} {x-h*1.05} {base-120} {x-h*1.5} {base-40} C{x-h*2} {base-14} {x-h*2.6} {base-6} {x-h*3} {base+6} C{x-h*1.6} {base+2} {x-h} {base+16} {x-h*0.2} {base+4} C{x+h*0.7} {base+18} {x+h*1.8} {base} {x+h*2.9} {base+8} C{x+h*2.2} {base-10} {x+h*1.7} {base-24} {x+h*1.4} {base-60} C{x+h} {base-130} {x+h+lean} {base-330} {x+h} -10 Z" fill="{g}"/>')
    if moss: s.add(f'<path d="M{x-h*2.8} {base+10} C{x-h} {base-20} {x} {base+4} {x+h} {base-12} C{x+h*2} {base-6} {x+h*2.6} {base+4} {x+h*3} {base+14} Z" fill="{moss}"/>')
def canopy(y, col, light, seed, R=(60, 110)):
    q = random.Random(seed); x = -60
    while x < W + 80:
        a = q.uniform(*R); yy = y + q.uniform(-30, 30)
        s.add(f'<circle cx="{x:.0f}" cy="{yy:.0f}" r="{a:.0f}" fill="{col}"/><path d="M{x-a*0.8:.0f} {yy-a*0.1:.0f} C{x-a*0.7:.0f} {yy-a*0.9:.0f} {x+a*0.3:.0f} {yy-a*0.9:.0f} {x+a*0.4:.0f} {yy-a*0.3:.0f} C{x:.0f} {yy-a*0.6:.0f} {x-a*0.5:.0f} {yy-a*0.4:.0f} {x-a*0.8:.0f} {yy-a*0.1:.0f} Z" fill="{light}"/>')
        for k in range(4):
            t = q.uniform(0.15, 0.85) * math.pi; lx, ly = x + math.cos(t)*a*0.96, yy + math.sin(t)*a*0.96
            s.add(f'<path d="M{lx-13:.0f} {ly-12:.0f} Q{lx+q.uniform(-10, 10):.0f} {ly+34:.0f} {lx+13:.0f} {ly-12:.0f} Z" fill="{col}"/>')
        x += a * q.uniform(0.9, 1.3)
for (x, w, le) in [(70, 30, 8), (178, 46, -10), (420, 34, 12), (520, 26, -6), (1150, 30, 10), (1236, 44, -12), (1452, 32, 6)]: trunk(x, w, 588, "#BFE3C6", "#9CCBAB", le)
s.add(f'<path d="{wave(604, 34, 5, 6)}" fill="#8CC79C"/>')
for (x, w, le, b) in [(300, 72, 14, 1), (610, 58, -12, -1), (1380, 84, 16, -1)]: trunk(x, w, 652, "#8DB98E", "#587E68", le, b, "#7DB884")
canopy(-14, "#7DBE8C", "#A0D8A4", 3)
s.add(f'<path d="M-40 1000 L-40 676 C200 640 420 668 700 650 C1000 632 1260 650 1640 640 L1640 1000 Z" fill="{s.grad(lin([(0, "#7CC068", 1), (0.35, "#569E54", 1), (1, "#2E6B45", 1)]))}"/>')
# the path, unlit: from her feet to under the owlbear's, tapering; cut in three for the three rounds
top = lambda x: 742 - 34*math.sin((x-250)/1040*math.pi*1.5) + (x-250)*0.012
half = lambda x: 44 - (x-250)/1040*20
def ribbon(x0, x1, inset=0):
    xs = [x0 + (x1-x0)*k/16 for k in range(17)]
    end = f" Q{x1+half(x1)*1.5:.0f} {top(x1):.0f} {x1:.0f} {top(x1)+half(x1)-inset:.0f}"
    start = f" Q{x0-half(x0)*2:.0f} {top(x0):.0f} {x0:.0f} {top(x0)-half(x0)+inset:.0f}" if x0 <= 232 else ""
    return "M" + " L".join(f"{x:.0f} {top(x)-half(x)+inset:.0f}" for x in xs) + end + " L" + " L".join(f"{x:.0f} {top(x)+half(x)-inset:.0f}" for x in reversed(xs)) + start + " Z"
s.add(f'<path d="{ribbon(232, 1300, -5)}" fill="#86A085"/><path d="{ribbon(232, 1300)}" fill="#6F8A72"/>')
for (x0, x1, y1) in [(150, 330, 770), (330, 560, 750)]:
    s.add(f'<path d="M{x0} -20 L{x0+90} -20 L{x1+120} {y1} L{x1-40} {y1} Z" fill="{s.grad(lin([(0, "#FFF8D6", 0.5), (1, "#FFF8D6", 0)]))}"/>')
trunk(6, 150, 850, "#7A6856", "#3A3029", 10); trunk(1590, 130, 850, "#6A5A4A", "#2E2620", -8); canopy(-66, "#3E8454", "#5DAA68", 12)
def shroom(t, x, y, k, cap, lit=None):
    if lit: t.glow(x, y - 34*k, 100*k, lit, 0.8)
    t.add(f'<path d="M{x-9*k} {y} C{x-6*k} {y-20*k} {x-7*k} {y-26*k} {x-7*k} {y-34*k} L{x+7*k} {y-34*k} C{x+7*k} {y-26*k} {x+7*k} {y-20*k} {x+10*k} {y} Z" fill="{"#F9EFD8" if lit else "#B9C4AE"}"/><path d="M{x-34*k} {y-30*k} C{x-30*k} {y-70*k} {x+30*k} {y-70*k} {x+34*k} {y-30*k} C{x+16*k} {y-24*k} {x-16*k} {y-24*k} {x-34*k} {y-30*k} Z" fill="{cap}"/><ellipse cx="{x-12*k}" cy="{y-50*k}" rx="{8*k}" ry="{5*k}" fill="#FFFFFF" fill-opacity="{0.8 if lit else 0.35}"/>')
CUT = [(232, 590), (590, 945), (945, 1300)]
MUSH = [(500, 800, 0.85, "#5FC7D8", "#8FF0FF"), (800, 796, 0.95, "#B77CFF", "#D9B8FF"), (1100, 812, 0.85, "#FF8FB8", "#FFC3DA")]
for (x, y, k, cap, lit) in MUSH: shroom(s, x, y, k, "#7F9C8E")
for (x, y) in [(150, 700), (420, 690), (640, 672), (880, 690), (1120, 684), (180, 812), (660, 818), (960, 814), (1420, 812), (1250, 690)]:
    s.add(f'<path d="M{x} {y} q-6 -16 -12 -20 M{x} {y} q0 -18 2 -26 M{x} {y} q6 -14 13 -18" stroke="#8CCB74" stroke-width="4" fill="none" stroke-linecap="round"/>')
tray(s, ""); save("bg-forest", s); f_show = s.body
f_lit = ""
for k, (x0, x1) in enumerate(CUT):
    t = Scene(); g = t.grad(lin([(0, "#FFF1C2", 1), (1, "#F2CE84", 1)]))
    t.glow((x0+x1)/2, top((x0+x1)/2), 210, "#FFE9A0", 0.6); t.add(f'<path d="{ribbon(x0, x1)}" fill="{g}"/>'); shroom(t, *MUSH[k])
    t.defs += '<clipPath id="ground"><path d="M0 0 L1600 0 L1600 822 L0 822 Z"/></clipPath>'; t.body = f'<g clip-path="url(#ground)">{t.body}</g>'; save(f"forest-lit-{k}", t)
    if k < 2: s.defs += t.defs; f_lit += t.body
WISPS = [(620, 370), (880, 200), (980, 480)]
def label(x, y, t, size=50): return f'<text x="{x}" y="{y}" text-anchor="middle" font-family="DejaVu Sans" font-weight="bold" font-size="{size}" fill="{INK}">{t}</text>'
s.defs += wg[0] + wb[0]
show("forest", s, f_lit + ink(1130, 352, 0.82, owlbear) + "".join(ink(x-140, y-140, 1, wisp) + label(x, y+36, t) for (x, y), t in zip(WISPS, ["said", "there", "come"])) + f'<g transform="translate({300-180*0.66} {780-540*0.66}) scale(0.66)">{wiz.pose("cast")}</g>')

# ---- The tavern ------------------------------------------------------------------------------
s = Scene()
s.add(f'<rect width="{W}" height="{H}" fill="{s.grad(lin([(0, "#5B4650", 1), (1, "#7E5F58", 1)]))}"/>')
for k in range(11):
    x = k*150 + 10; near = x < 480
    s.add(f'<rect x="{x}" y="60" width="144" height="640" fill="{["#A3754E", "#AA7C54", "#9C6E49"][k%3] if near else ["#74585A", "#7A5E5F", "#6F5456"][k%3]}"/>')
s.glow(250, 240, 260, "#FFF0C0", 0.75)
s.add(f'<circle cx="250" cy="240" r="132" fill="#6E4629"/><circle cx="244" cy="234" r="126" fill="#A06C44"/><circle cx="250" cy="240" r="104" fill="{s.grad(lin([(0, "#8FD3FF", 1), (0.65, "#FFE3B8", 1), (1, "#BFE0A0", 1)]))}"/><path d="M160 292 C200 262 230 280 262 268 C300 254 326 276 342 286 C322 326 290 344 250 344 C212 344 180 328 160 292 Z" fill="#86C77A"/><rect x="243" y="134" width="14" height="212" fill="#A06C44"/><rect x="144" y="233" width="212" height="14" fill="#A06C44"/>')
s.add('<rect x="0" y="0" width="1600" height="70" fill="#4A3128"/><rect x="0" y="0" width="1600" height="16" fill="#7A5236"/><rect x="456" y="0" width="54" height="700" fill="#5E4032"/><rect x="456" y="0" width="18" height="700" fill="#8E6A4C"/><path d="M456 200 L366 70 L406 70 L456 142 Z" fill="#4A3128"/>')
# the fireplace: a chimney breast to the beam, a mantel, a hearth, crossed logs, its light on the floor
st = s.grad(lin([(0, "#A69BA8", 1), (1, "#6E6472", 1)], 0, 0, 1, 0))
s.add(f'<path d="M1320 70 L1540 70 L1540 420 L1320 420 Z" fill="{st}"/><path d="M1284 700 L1284 420 L1576 420 L1576 700 Z" fill="{st}"/>')
for (x, y, w, h, col) in [(1334, 96, 70, 40, "#B8ADBA"), (1424, 90, 84, 44, "#8E8492"), (1340, 170, 88, 44, "#A298A5"), (1448, 176, 74, 40, "#7F7583"), (1332, 250, 66, 46, "#B0A5B2"), (1420, 246, 92, 44, "#887E8C"), (1346, 330, 84, 44, "#A298A5"), (1450, 326, 72, 46, "#7A707E"), (1290, 480, 40, 44, "#B8ADBA"), (1290, 570, 34, 50, "#A298A5"), (1534, 490, 36, 46, "#776D7B"), (1540, 584, 30, 46, "#80768A")]: s.add(f'<rect x="{x}" y="{y}" width="{w}" height="{h}" rx="12" fill="{col}"/>')
s.add('<path d="M1342 700 L1342 540 C1342 470 1524 470 1524 540 L1524 700 Z" fill="#241618"/><rect x="1262" y="404" width="336" height="30" rx="8" fill="#6E4629"/><rect x="1262" y="404" width="336" height="11" rx="5" fill="#A06C44"/>')
s.add(f'<path d="M0 696 L1600 696 L1600 1000 L0 1000 Z" fill="{s.grad(lin([(0, "#9A6846", 1), (1, "#5E3B24", 1)]))}"/>')
for k in range(-9, 11): s.add(f'<path d="M{800 + k*110} 696 L{800 + k*230} 850" stroke="#5E3B24" stroke-width="4" stroke-opacity="0.5"/>')
s.add(f'<path d="M120 250 L390 250 L640 830 L150 830 Z" fill="{s.grad(lin([(0, "#FFE9B0", 0.34), (1, "#FFE9B0", 0.16)]))}"/><ellipse cx="370" cy="792" rx="250" ry="42" fill="#FFE9B0" fill-opacity="0.28"/>')
s.add('<path d="M1268 690 L1592 690 L1612 716 L1248 716 Z" fill="#8E8492"/><path d="M1248 716 L1612 716 L1612 732 L1248 732 Z" fill="#5F5663"/>'); s.glow(1433, 640, 230, "#FF9F3C", 0.75); s.add(f'<ellipse cx="1420" cy="776" rx="220" ry="40" fill="{s.grad(rad([(0, "#FFB45C", 0.6), (1, "#FFB45C", 0)]))}"/>')
s.add('<path d="M1376 686 C1360 636 1394 616 1398 560 C1424 594 1420 552 1436 510 C1462 560 1452 594 1476 584 C1500 628 1494 668 1484 686 Z" fill="#FF8A2B"/><path d="M1402 686 C1392 650 1414 636 1422 600 C1440 626 1442 604 1450 590 C1468 630 1466 660 1460 686 Z" fill="#FFD54F"/><path d="M1364 668 L1496 694 L1492 712 L1360 686 Z" fill="#6E4320"/><path d="M1496 664 L1368 694 L1372 712 L1500 682 Z" fill="#8E5C34"/>')
# a shelf of bottles in the gap, a barrel, the hanging d20 lamp clear of the board
s.add('<rect x="524" y="560" width="96" height="12" fill="#A06C44"/><path d="M536 560 L536 520 L544 508 L544 496 L554 496 L554 508 L562 520 L562 560 Z" fill="#6E9A8A"/><path d="M572 560 L572 528 L580 518 L580 508 L590 508 L590 518 L598 528 L598 560 Z" fill="#A3667C"/>')
def barrel(x, y): s.add(f'<ellipse cx="{x}" cy="{y+68}" rx="70" ry="14" fill="#2E1C14" fill-opacity="0.5"/><path d="M{x-46} {y-70} C{x-66} {y-20} {x-66} {y+20} {x-46} {y+66} L{x+46} {y+66} C{x+66} {y+20} {x+66} {y-20} {x+46} {y-70} Z" fill="{s.grad(lin([(0, "#C08A56", 1), (0.5, "#B07A48", 1), (1, "#7E5230", 1)], 0, 0, 1, 0))}"/><path d="M{x-57} {y-34} C{x-20} {y-24} {x+20} {y-24} {x+57} {y-34} L{x+59} {y-20} C{x+20} {y-10} {x-20} {y-10} {x-59} {y-20} Z M{x-60} {y+20} C{x-20} {y+30} {x+20} {y+30} {x+60} {y+20} L{x+58} {y+34} C{x+20} {y+44} {x-20} {y+44} {x-58} {y+34} Z" fill="#6A6674"/><ellipse cx="{x}" cy="{y-70}" rx="46" ry="11" fill="#D6A26E"/>')
barrel(70, 650); s.glow(1250, 150, 130, "#FFD98A", 0.7)
s.add('<path d="M1248 60 L1252 60 L1252 108 L1248 108 Z" fill="#2E1C14"/>' + ink(1250, 150, 0.8, p("M0 -52 L45 -26 L45 26 L0 52 L-45 26 L-45 -26 Z", "#FFE27A", 5) + p("M0 -30 L26 16 L-26 16 Z M0 -52 L0 -30 M45 -26 L0 -30 L-45 -26 M45 26 L26 16 L45 -26 M-45 26 L-26 16 L-45 -26 M26 16 L0 52 L-26 16", sw=3.5)))
s.add(ink(0, 0, 1, p("M640 70 L640 232 M1130 70 L1130 232", sw=5) + rr(530, 230, 700, 176, 18, "#A06C44", 4.5) + rr(550, 250, 660, 136, 10, "#2F4A42", 4)))
tray(s, ""); save("bg-tavern", s); t_show = s
cg = lin([(0, "#D9A66C", 1), (0.7, "#C08A56", 1), (1, "#8E5F3B", 1)], 0, 0, 1, 0)
counter = '<ellipse cx="320" cy="190" rx="340" ry="22" fill="#2A1A10" fill-opacity="0.45"/>' + p("M24 44 L616 44 L616 188 L24 188 Z", cg[1], 4.5) + "".join(rr(x, 66, 126, 100, 8, "none", 3.5) for x in (46, 190, 334, 478)) + rr(0, 12, 640, 38, 12, "#EBBE85", 4.5) + '<ellipse cx="110" cy="26" rx="84" ry="11" fill="#D94A5A" stroke="none"/><ellipse cx="110" cy="24" rx="66" ry="7" fill="#F3EBDD" stroke="none"/>'
piece("tavern-counter", 640, 214, counter, cg[0])
bub = 'M22 96 C22 34 74 14 128 14 C184 14 234 36 234 96 C234 152 186 176 130 176 C112 176 96 174 82 168 C66 186 42 196 18 196 C32 182 38 168 40 150 C28 136 22 118 22 96 Z'
piece("bubble", 250, 210, p(bub, "#FFFDF4", 5))
s = t_show; s.defs += cg[0]
SL = "".join(f'<rect x="{x-42:.0f}" y="268" width="84" height="100" rx="14" fill="#FFF3B0" fill-opacity="0.2" stroke="#FFD54F" stroke-width="5" stroke-dasharray="12 8"/>' for x in [880 + (i-3)*95 for i in range(7)])
show("tavern", s, ink(810, 418, 0.68, goblin) + ink(620, 620, 1, counter) + ink(810, 602, 0.68, hands) + ink(646, 470, 0.86, THINGS["cat"]) + ink(1052, 414, 0.8, p(bub, "#FFFDF4", 5)) + ink(1086, 430, 0.62, THINGS["pumpkin"]) + SL + f'<g transform="translate({330-180*0.66} {790-540*0.66}) scale(0.66)">{wiz.pose("idle")}</g>')
piece("goblin-hands", 360, 40, hands)

# ---- The sky islands -------------------------------------------------------------------------
def island(s, cx, top, w, h, seed):
    q = random.Random(seed); g = s.grad(lin([(0, "#D2A574", 1), (0.5, "#9C6E4A", 1), (1, "#5F4034", 1)], 0.1, 0, 0.9, 1))
    low = [(cx-w, top)] + [(cx + w*t, top + h*(1-abs(t+0.08)**1.5)*q.uniform(0.78, 1.05)) for t in (-0.82, -0.6, -0.4, -0.22, -0.02, 0.16, 0.36, 0.56, 0.8)] + [(cx+w, top)]
    s.add('<path d="M' + " L".join(f"{x:.0f} {y:.0f}" for x, y in low) + f' Z" fill="{g}"/>')
    for (t0, t1, d, col) in [(-0.86, -0.56, 0.4, "#E3BC8C"), (-0.4, -0.14, 0.62, "#C4946A"), (0.02, 0.28, 0.56, "#8A5F42"), (0.42, 0.7, 0.36, "#6E4A38")]:
        s.add(f'<path d="M{cx+w*t0:.0f} {top+8:.0f} L{cx+w*t1:.0f} {top+10:.0f} L{cx+w*(t0*0.3+t1*0.7):.0f} {top+h*d:.0f} L{cx+w*(t0*0.7+t1*0.3):.0f} {top+h*d*0.8:.0f} Z" fill="{col}" fill-opacity="0.8"/>')
    lip = f"M{cx-w-6} {top-4} "; n = 14
    for k in range(n): x1 = cx - w + 2*w*(k+1)/n; lip += f"Q{x1 - w/n:.0f} {top + q.uniform(22, 46):.0f} {x1:.0f} {top + q.uniform(2, 14):.0f} "
    s.add(f'<path d="{lip} L{cx+w+6} {top-4} Z" fill="#5FAE4C"/><ellipse cx="{cx}" cy="{top-4}" rx="{w+6}" ry="{h*0.15:.0f}" fill="{s.grad(lin([(0, "#B4EA8C", 1), (1, "#7CC95E", 1)]))}"/>')
s = Scene()
s.add(f'<rect width="{W}" height="{H}" fill="{s.grad(lin([(0, "#5FB4F2", 1), (0.5, "#A6DBFF", 1), (0.8, "#FFE6D0", 1), (1, "#FFD3C0", 1)]))}"/>'); s.glow(170, 60, 480, "#FFF8DC", 0.95)
for (x, y, w, h) in [(480, 110, 250, 74), (1500, 90, 220, 66), (90, 430, 210, 64), (870, 60, 190, 50)]: cumulus(s, x, y, w, h, "#DCEBFF", "#B9CDF0", 0.8)
save_isl = (1370, 590, 220, 250); island(s, *save_isl, 4); island(s, 270, 764, 290, 220, 8)
# a pale castle seated in the grass at the back, a path from its gate
s.add('<path d="M1484 560 C1470 584 1420 586 1330 596 L1346 606 C1440 600 1506 590 1512 562 Z" fill="#F2E2B8"/><rect x="1470" y="400" width="62" height="160" fill="#E4E2F6"/><rect x="1504" y="400" width="28" height="160" fill="#C2C2E4"/><path d="M1460 404 L1501 330 L1542 404 Z" fill="#E6A9C4"/><path d="M1501 330 L1542 404 L1510 404 Z" fill="#C987A8"/><rect x="1530" y="456" width="42" height="106" fill="#E4E2F6"/><rect x="1554" y="456" width="18" height="106" fill="#C2C2E4"/><path d="M1524 460 L1551 408 L1578 460 Z" fill="#E6A9C4"/><path d="M1551 408 L1578 460 L1556 460 Z" fill="#C987A8"/><path d="M1486 562 L1486 530 C1486 512 1514 512 1514 530 L1514 562 Z" fill="#8A7AB4"/><rect x="1494" y="436" width="14" height="24" rx="7" fill="#FFF1B8"/><path d="M1462 566 q8 -14 14 0 q8 -16 16 0 M1516 566 q8 -14 14 0 q8 -16 16 0 q8 -14 16 0 q6 -10 12 0" fill="none" stroke="#6BB852" stroke-width="7" stroke-linecap="round"/>')
STEPS = [(640, 722), (830, 680), (1020, 632)]
for (x, y) in STEPS: s.add(f'<g transform="translate({x-81} {y-50}) scale(0.65)"><path d="{CL}" fill="#FFFFFF" fill-opacity="0.25" stroke="#FFFFFF" stroke-width="7" stroke-dasharray="2 17" stroke-linecap="round"/></g>')
for (x, y, w, h) in [(560, 850, 420, 110), (1010, 860, 460, 110), (1480, 850, 380, 110), (60, 880, 300, 90)]: cumulus(s, x, y, w, h, "#EAF2FF", "#C3D0F0")
tray(s, ""); save("bg-sky", s)
rb = Scene()
for i, col in enumerate(["#FF8A8A", "#FFC078", "#FFF08A", "#A6E89A", "#7FB8FF", "#C3A6FF"]):
    R = 500 - i*19; pts = [(850 - R*math.cos(t), 740 - (R-60)*math.sin(t)) for t in [0.02 + k*(math.pi - 0.44)/60 for k in range(61)]]; dd = "M" + " L".join(f"{x:.0f} {y:.0f}" for x, y in pts)
    rb.add(f'<path d="{dd}" fill="none" stroke="#FFFFFF" stroke-width="22" stroke-opacity="0.8"/><path d="{dd}" fill="none" stroke="{col}" stroke-width="20" stroke-opacity="0.85"/>')
save("sky-rainbow", rb)
s.defs += cb[0]
CLOUDS = [(600, 330), (850, 250), (1100, 330)]
show("sky", s, ink(1190, 352, 0.68, griffin) + ink(STEPS[0][0]-81, STEPS[0][1]-50, 0.65, step) + "".join(ink(x-124, y-90, 1, step) + label(x, y+28, t, 56) for (x, y), t in zip(CLOUDS, ["go", "me", "there"])) + f'<g transform="translate({270-180*0.66} {768-540*0.66}) scale(0.66)">{wiz.pose("cheer")}</g>')

# ---- The garden: a sunny lawn for whatever she has made --------------------------------------
s = Scene()
s.add(f'<rect width="{W}" height="{H}" fill="{s.grad(lin([(0, "#7CCBFF", 1), (0.5, "#D6F0FF", 1), (1, "#D6F0FF", 1)]))}"/>'); s.glow(190, 80, 420, "#FFF8DC", 0.95)
for (x, y, w, h) in [(620, 120, 300, 90), (1260, 170, 260, 80)]: cumulus(s, x, y, w, h)
s.add(f'<path d="{wave(400, 90, 3, 4)}" fill="#A9D8B8"/><path d="{wave(440, 60, 6, 5)}" fill="#8CCB8E"/>')
for x in range(-10, 1640, 62): s.add(f'<path d="M{x} 470 L{x} 392 L{x+17} 372 L{x+34} 392 L{x+34} 470 Z" fill="#FFFDF2"/><path d="M{x+22} 380 L{x+34} 392 L{x+34} 470 L{x+22} 470 Z" fill="#DCD6E2"/>')
s.add('<rect x="-10" y="408" width="1640" height="13" fill="#F1ECE4"/><rect x="-10" y="444" width="1640" height="13" fill="#E4DEDC"/>')
s.add(f'<path d="M0 462 C400 448 1200 448 1600 462 L1600 1000 L0 1000 Z" fill="{s.grad(lin([(0, "#A6E07E", 1), (1, "#5DAE4B", 1)]))}"/>')
q = random.Random(4)
for k in range(46):
    x, y = q.uniform(20, 1580), q.uniform(500, 980); z = 0.5 + (y-480)/700
    if k % 3 == 0: s.add("".join(f'<circle cx="{x + math.cos(a)*8*z:.0f}" cy="{y + math.sin(a)*8*z:.0f}" r="{6*z:.1f}" fill="{["#FFFFFF", "#FFC3DA", "#FFF0A0"][k//3 % 3]}"/>' for a in [i*math.pi*2/5 for i in range(5)]) + f'<circle cx="{x:.0f}" cy="{y:.0f}" r="{5*z:.1f}" fill="#FFB52E"/>')
    else: s.add(f'<path d="M{x:.0f} {y:.0f} q-5 -14 -10 -18 M{x:.0f} {y:.0f} q0 -16 2 -22 M{x:.0f} {y:.0f} q5 -12 11 -16" stroke="#7FCB62" stroke-width="{3.5*z:.1f}" fill="none" stroke-linecap="round"/>')
save("bg-garden", s); show("garden", s, "".join(ink(x, y, k, THINGS[w]) for (w, x, y, k) in [("tree", 1180, 330, 1.7), ("castle", 180, 340, 1.5), ("cat", 620, 600, 1), ("frog", 900, 720, 1), ("star", 780, 160, 0.8)]))
print("three scenes and the garden drawn:", len(os.listdir("out")), "files")
