# The wizard, draft 2: Disney Afternoon. An old, kindly, slightly goofy wizard: a long droopy nose,
# round spectacles, a flowing beard ending in a curl, bushy brows; a patched, crooked blue hat whose
# bent tip droops, an owl nesting in its brim; a blue robe with gold trim. Cel shading: light from
# the upper left, a hard-edged shade shape on each form's right, small highlights.
# Box 360 x 560, his feet at y 540, his middle at x 180.
import math
INK = "#1B1430"
BLUE, BLUE_SH, BLUE_HI = "#3A62E0", "#243F9E", "#6E90F2"
GOLD, GOLD_SH = "#FFC83D", "#D99A12"
SKIN, SKIN_SH, CHEEK = "#F9CFA6", "#DFA57A", "#F08C8C"
BEARD, BEARD_SH = "#FFFFFF", "#C9D3E3"
WOOD, WOOD_SH = "#A26A36", "#6E4320"
CRYSTAL, CRYSTAL_SH = "#6FE6FF", "#22A9D0"
PATCH1, PATCH2 = "#7B5CC9", "#3FAE6A"
OWL, OWL_SH, OWL_BELLY = "#B07A45", "#7E5229", "#F2D9B0"

SHOULDER_Y = 262

def hand_at(side, angle, length=92):
    a = math.radians(angle)
    return 180 + side * 50 + side * math.sin(a) * length, SHOULDER_Y + math.cos(a) * length

def staff_pose(side, angle, tilt, grip):
    """The staff's top and its turn, so that it passes through the hand (top leaning outward)."""
    hx, hy = hand_at(side, angle)
    t = math.radians(tilt)
    top = (hx + side * math.sin(t) * grip, hy - math.cos(t) * grip)
    return top, side * tilt   # rotate(side * tilt) carries (0, 1) to (-side sin t, cos t)

def through_hand(side, angle, tilt, grip):
    (tx, ty), rot = staff_pose(side, angle, tilt, grip)
    r = math.radians(rot)
    px, py = tx - math.sin(r) * grip, ty + math.cos(r) * grip
    hx, hy = hand_at(side, angle)
    return math.hypot(px - hx, py - hy)

def staff(side, angle, tilt, grip, glow=1.0):
    (x, y), rot = staff_pose(side, angle, tilt, grip)
    return f'''<g transform="translate({x:.1f} {y:.1f}) rotate({rot:.1f})">
  <circle r="{56*glow:.0f}" fill="url(#glow)" stroke="none"/>
  <path d="M-4 30 C-9 90 5 140 -3 200 C-8 260 4 320 0 380" fill="none" stroke="{INK}" stroke-width="19"/>
  <path d="M-4 30 C-9 90 5 140 -3 200 C-8 260 4 320 0 380" fill="none" stroke="{WOOD}" stroke-width="11"/>
  <path d="M1 34 C-3 90 9 140 2 200 C-2 260 8 320 4 378" fill="none" stroke="{WOOD_SH}" stroke-width="4"/>
  <path d="M-6 32 C-24 20 -26 2 -16 -6 M6 32 C22 18 22 0 12 -8" fill="none" stroke-width="6"/>
  <path d="M0 -34 L18 -2 L0 34 L-18 -2 Z" fill="{CRYSTAL}"/>
  <path d="M0 -34 L18 -2 L0 34 Z" fill="{CRYSTAL_SH}" stroke="none"/>
  <path d="M-9 -14 L-5 -6" stroke="#FFFFFF" stroke-width="4"/>
</g>'''

def arm(side, angle, hand="open", length=92, part="both"):
    sx = 180 + side * 50
    # A wide wizard's sleeve, then a four-finger cartoon hand (or a fist round the staff).
    if hand == "fist":
        h = (f'<path d="M-16 {length-14} C-20 {length+6} -6 {length+18} 8 {length+14} C22 {length+10} 22 {length-12} 8 {length-16} C0 {length-18} -12 {length-20} -16 {length-14} Z" fill="{SKIN}"/>'
             f'<path d="M-10 {length-4} C-2 {length-2} 8 {length-2} 16 {length-6} M-10 {length+6} C-2 {length+8} 8 {length+8} 16 {length+4}" fill="none" stroke-width="3.5"/>')
    elif hand == "spread":
        fingers = "".join(f'<path d="M0 {length} L{math.sin(math.radians(a))*26:.1f} {length + math.cos(math.radians(a))*26:.1f}" fill="none" stroke="{INK}" stroke-width="13"/><path d="M0 {length} L{math.sin(math.radians(a))*26:.1f} {length + math.cos(math.radians(a))*26:.1f}" fill="none" stroke="{SKIN}" stroke-width="6"/>' for a in (-50, -18, 14, 46))
        h = fingers + f'<circle cy="{length}" r="15" fill="{SKIN}"/>'
    else:
        h = (f'<path d="M-15 {length-12} C-22 {length+8} -12 {length+26} 2 {length+26} C16 {length+26} 22 {length+10} 18 {length-10} C10 {length-18} -8 {length-20} -15 {length-12} Z" fill="{SKIN}"/>'
             f'<path d="M-5 {length+8} L-5 {length+22} M4 {length+8} L4 {length+24} M12 {length+6} L12 {length+20}" fill="none" stroke-width="3"/>'
             f'<path d="M-15 {length-6} C-26 {length+2} -24 {length+12} -16 {length+12}" fill="{SKIN}" stroke-width="4"/>')
    sleeve = f'''
  <path d="M-22 -14 C-24 20 -26 50 -30 {length-18} C-14 {length-8} 18 {length-8} 32 {length-20} C26 50 22 20 20 -14 Z" fill="{BLUE}"/>
  <path d="M8 -12 C12 20 18 50 32 {length-20} C24 {length-14} 16 {length-12} 10 {length-12} C10 50 4 20 -2 -12 Z" fill="{BLUE_SH}" stroke="none"/>
  <path d="M-30 {length-22} C-14 {length-12} 18 {length-12} 33 {length-24} L36 {length-12} C20 {length+2} -14 {length+2} -32 {length-10} Z" fill="{GOLD}" stroke-width="4"/>'''
    inner = {"sleeve": sleeve, "hand": h, "both": sleeve + h}[part]
    return f'<g transform="translate({sx} {SHOULDER_Y}) rotate({-side*angle})">{inner}</g>'

def body():
    return f'''
  <path d="M132 524 C112 526 96 516 92 500 C104 506 118 504 128 498 L168 504 C170 520 158 528 132 524 Z" fill="#7E3FC0"/>
  <path d="M110 494 C102 486 98 478 100 470" fill="none" stroke-width="5"/>
  <path d="M232 524 C252 526 270 518 276 500 C264 506 250 504 240 498 L198 504 C196 520 208 528 232 524 Z" fill="#7E3FC0"/>
  <path d="M136 256 C116 330 98 420 84 502 C112 512 134 498 158 506 C178 514 196 500 216 508 C240 516 262 504 282 502 C268 420 250 330 228 256 Z" fill="{BLUE}"/>
  <path d="M204 262 C222 330 238 420 248 508 C260 508 272 504 282 502 C268 420 250 330 228 256 Z" fill="{BLUE_SH}" stroke="none"/>
  <path d="M150 300 C142 340 132 380 126 420" fill="none" stroke="{BLUE_HI}" stroke-width="5"/>
  <path d="M88 480 C114 490 134 478 158 486 C178 494 196 480 216 488 C240 496 262 484 280 482 L282 502 C262 504 240 516 216 508 C196 500 178 514 158 506 C134 498 112 512 84 502 Z" fill="{GOLD}"/>
  <path d="M120 360 C160 372 204 372 244 360 L248 384 C206 396 158 396 116 384 Z" fill="#6E4320"/>
  <rect x="168" y="358" width="30" height="30" rx="6" fill="{GOLD}" stroke-width="4"/>
  <rect x="176" y="366" width="14" height="14" rx="3" fill="#6E4320" stroke-width="3"/>
  <path d="M122 382 C114 402 118 422 134 426 C150 428 156 410 152 388 Z" fill="#C08548"/>
  <path d="M124 392 L150 390 M136 402 L142 414" fill="none" stroke-width="3.5"/>'''

def head(mood):
    # A round head turned a little to our left; a long droopy nose; spectacles; a beard flowing
    # down to a curl; a droopy moustache; bushy brows.
    face = f'''
  <path d="M136 186 C132 150 156 128 182 128 C210 128 230 150 228 186 C226 214 210 230 182 232 C156 232 138 214 136 186 Z" fill="{SKIN}"/>
  <path d="M212 140 C226 154 230 174 226 196 C222 216 208 228 190 232 C210 214 218 186 212 140 Z" fill="{SKIN_SH}" stroke="none"/>
  <path d="M138 180 C126 176 122 192 132 200 C136 202 140 200 142 196 Z" fill="{SKIN}"/>'''
    beard = f'''
  <path d="M134 196 C122 236 124 290 146 330 C160 356 182 368 196 360 C214 372 238 352 232 328 C246 296 246 240 228 196 C214 218 196 214 182 220 C166 214 148 220 134 196 Z" fill="{BEARD}"/>
  <path d="M182 220 C196 214 214 218 228 196 C246 240 246 296 232 328 C238 352 214 372 196 360 C212 330 214 270 182 220 Z" fill="{BEARD_SH}" stroke="none"/>
  <path d="M196 360 C190 376 200 392 214 386 C222 382 222 372 214 370" fill="none" stroke-width="5"/>
  <path d="M156 262 C164 276 172 280 180 278 M170 300 C178 314 188 318 196 314 M200 266 C206 280 214 282 220 278" fill="none" stroke="#AEB9CC" stroke-width="3.5"/>'''
    mouths = {
        "calm": f'<path d="M168 240 C176 246 190 246 198 240" fill="none" stroke-width="4"/>',
        "joy": f'<path d="M160 236 C166 262 200 262 206 236 Z" fill="#B23A48"/><path d="M168 250 C176 256 190 256 198 250 C192 246 174 246 168 250 Z" fill="#F07D8A" stroke="none"/>',
        "focus": f'<path d="M172 240 C178 236 188 236 194 240" fill="none" stroke-width="4"/>',
        "fizzle": f'<path d="M166 244 C172 236 180 248 186 240 C192 232 198 244 204 238" fill="none" stroke-width="4"/>',
        "think": f'<path d="M176 242 C182 240 190 242 194 246" fill="none" stroke-width="4"/>',
    }
    moustache = f'''
  <path d="M182 228 C170 218 152 222 146 232 C140 240 132 238 128 230 C126 244 140 252 152 246 C164 240 174 238 182 236 C190 238 200 240 212 246 C224 252 238 244 236 230 C232 238 224 240 218 232 C212 222 194 218 182 228 Z" fill="{BEARD}"/>
  <path d="M182 236 C190 238 200 240 212 246 C224 252 238 244 236 230 C230 240 214 236 200 232 C192 230 186 232 182 236 Z" fill="{BEARD_SH}" stroke="none"/>'''
    nose = f'''
  <path d="M174 190 C170 204 166 214 170 222 C176 232 194 232 198 222 C202 212 194 200 188 188 Z" fill="{SKIN}"/>
  <path d="M188 188 C194 200 202 212 198 222 C196 228 190 230 184 230 C192 220 194 206 188 188 Z" fill="{SKIN_SH}" stroke="none"/>
  <ellipse cx="176" cy="214" rx="3.5" ry="2.5" fill="#FFFFFF" stroke="none"/>'''
    eyes_open = lambda dx, dy, sq=1.0: f'''
  <ellipse cx="160" cy="184" rx="9" ry="{11*sq:.0f}" fill="#FFFFFF"/><ellipse cx="204" cy="184" rx="9" ry="{11*sq:.0f}" fill="#FFFFFF"/>
  <circle cx="{161+dx}" cy="{186+dy}" r="5" fill="{INK}" stroke="none"/><circle cx="{205+dx}" cy="{186+dy}" r="5" fill="{INK}" stroke="none"/>
  <circle cx="{163+dx}" cy="{183+dy}" r="1.8" fill="#FFFFFF" stroke="none"/><circle cx="{207+dx}" cy="{183+dy}" r="1.8" fill="#FFFFFF" stroke="none"/>'''
    eyes = {
        "calm": eyes_open(0, 0),
        "focus": eyes_open(3, -1, 0.8),
        "think": eyes_open(-2, -4),
        "joy": f'<path d="M150 188 C154 176 166 176 170 188" fill="none" stroke-width="5"/><path d="M194 188 C198 176 210 176 214 188" fill="none" stroke-width="5"/>',
        "fizzle": f'<path d="M152 180 L168 190 M168 180 L152 190" fill="none" stroke-width="4"/><path d="M196 180 L212 190 M212 180 L196 190" fill="none" stroke-width="4"/>',
    }
    specs = f'''
  <circle cx="160" cy="185" r="16" fill="#E8F4FF" fill-opacity="0.35" stroke-width="4"/>
  <circle cx="204" cy="185" r="16" fill="#E8F4FF" fill-opacity="0.35" stroke-width="4"/>
  <path d="M176 185 C180 180 184 180 188 185" fill="none" stroke-width="4"/>
  <path d="M152 176 L158 172" stroke="#FFFFFF" stroke-width="3"/><path d="M196 176 L202 172" stroke="#FFFFFF" stroke-width="3"/>'''
    lift = {"calm": 0, "focus": 6, "think": -6, "joy": -8, "fizzle": -10}[mood]
    brows = f'''
  <path d="M140 {164+lift} C146 {150+lift} 166 {148+lift} 176 {160+lift} C168 {160+lift} 160 {162+lift} 154 {168+lift} C150 {164+lift} 144 {166+lift} 140 {164+lift} Z" fill="{BEARD}"/>
  <path d="M224 {164-lift if mood=='think' else 164+lift} C218 {150+lift} 198 {148+lift} 188 {160+lift} C196 {160+lift} 204 {162+lift} 210 {168+lift} C214 {164+lift} 220 {166+lift} 224 {164-lift if mood=='think' else 164+lift} Z" fill="{BEARD}"/>'''
    frizz = ""
    if mood == "fizzle":
        frizz = "".join(f'<path d="M{x} {y} l{dx} {dy}" fill="none" stroke-width="4"/>' for (x, y, dx, dy) in [(132, 260, -14, -6), (128, 300, -16, 4), (238, 260, 14, -6), (242, 300, 16, 4), (150, 352, -10, 12), (226, 346, 12, 10)])
    blush = f'<ellipse cx="148" cy="206" rx="9" ry="6" fill="{CHEEK}" stroke="none" opacity="0.8"/><ellipse cx="214" cy="206" rx="9" ry="6" fill="{CHEEK}" stroke="none" opacity="0.8"/>'
    return face + beard + frizz + mouths[mood] + moustache + blush + eyes[mood] + specs + nose + brows

def owl(x, y, mood="calm", s=1.0):
    eyes = (f'<circle cx="{-9*s}" cy="{-4*s}" r="{8*s}" fill="#FFFFFF"/><circle cx="{9*s}" cy="{-4*s}" r="{8*s}" fill="#FFFFFF"/>'
            f'<circle cx="{-8*s}" cy="{-3*s}" r="{4*s}" fill="{INK}" stroke="none"/><circle cx="{10*s}" cy="{-3*s}" r="{4*s}" fill="{INK}" stroke="none"/>')
    if mood == "joy":
        eyes = (f'<path d="M{-15*s} {-2*s} C{-12*s} {-10*s} {-6*s} {-10*s} {-3*s} {-2*s}" fill="none" stroke-width="3.5"/>'
                f'<path d="M{3*s} {-2*s} C{6*s} {-10*s} {12*s} {-10*s} {15*s} {-2*s}" fill="none" stroke-width="3.5"/>')
    if mood == "giggle":
        eyes = (f'<path d="M{-15*s} {-6*s} L{-4*s} {-2*s} L{-15*s} {2*s}" fill="none" stroke-width="3.5"/>'
                f'<path d="M{15*s} {-6*s} L{4*s} {-2*s} L{15*s} {2*s}" fill="none" stroke-width="3.5"/>')
    wing = f'<path d="M{-22*s} {6*s} C{-30*s} {16*s} {-26*s} {28*s} {-16*s} {30*s}" fill="{OWL_SH}"/>'
    if mood in ("joy", "giggle"):
        wing = f'<path d="M{-20*s} {4*s} C{-36*s} {-4*s} {-44*s} {-18*s} {-38*s} {-26*s} C{-28*s} {-16*s} {-20*s} {-6*s} {-14*s} {2*s} Z" fill="{OWL_SH}"/>'
    return f'''<g transform="translate({x} {y})">
  <path d="M{-24*s} {20*s} C{-28*s} {-6*s} {-20*s} {-24*s} {-16*s} {-30*s} L{-10*s} {-20*s} C{-4*s} {-22*s} {4*s} {-22*s} {10*s} {-20*s} L{16*s} {-30*s} C{20*s} {-24*s} {28*s} {-6*s} {24*s} {20*s} C{14*s} {34*s} {-14*s} {34*s} {-24*s} {20*s} Z" fill="{OWL}"/>
  <path d="M{-12*s} {8*s} C{-14*s} {24*s} {12*s} {24*s} {12*s} {8*s} C{6*s} {2*s} {-6*s} {2*s} {-12*s} {8*s} Z" fill="{OWL_BELLY}" stroke-width="3"/>
  {wing}
  <path d="M{-18*s} {-12*s} C{-10*s} {-16*s} {10*s} {-16*s} {18*s} {-12*s} C{18*s} {4*s} {-18*s} {4*s} {-18*s} {-12*s} Z" fill="{OWL_BELLY}" stroke-width="3"/>
  {eyes}
  <path d="M{-3*s} {2*s} L{3*s} {2*s} L0 {8*s} Z" fill="{GOLD}" stroke-width="2.5"/>
</g>'''

def hat(owl_mood="calm"):
    # A patched, crooked hat: the crown leans left then bends right at a crease, its tip drooping.
    return f'''
  <path d="M96 148 C108 112 120 84 140 60 C152 46 168 36 186 30 L196 58 C214 40 238 34 262 44 C252 50 246 58 244 70 C238 96 248 124 262 148 Z" fill="{BLUE}"/>
  <path d="M196 58 C214 40 238 34 262 44 C252 50 246 58 244 70 C238 96 248 124 262 148 L232 148 C222 124 220 96 226 72 C230 62 222 56 214 58 Z" fill="{BLUE_SH}" stroke="none"/>
  <path d="M186 30 L196 58" fill="none" stroke-width="5"/>
  <path d="M262 44 C276 46 288 58 288 72 C280 66 270 64 262 68" fill="{BLUE_SH}"/>
  <path d="M288 72 C292 82 290 94 282 98" fill="none" stroke-width="5"/>
  <circle cx="282" cy="100" r="8" fill="{GOLD}"/>
  <path d="M124 96 L150 90 L156 114 L128 120 Z" fill="{PATCH1}" stroke-width="4"/>
  <path d="M128 100 l4 -2 M134 116 l4 -2 M150 94 l2 4 M152 110 l2 4" fill="none" stroke-width="2.5"/>
  <path d="M206 92 C214 86 228 88 230 98 C232 110 220 116 210 112 C202 108 200 98 206 92 Z" fill="{PATCH2}" stroke-width="4"/>
  <path d="M208 96 l-3 -3 M226 108 l3 3 M206 108 l-3 3" fill="none" stroke-width="2.5"/>
  <path d="M104 132 C144 142 214 142 256 132 L258 146 C214 156 144 156 102 146 Z" fill="{GOLD}" stroke-width="4"/>
  <path d="M232 136 L240 132 L238 142" fill="none" stroke-width="3"/>
  <path d="M78 152 C90 140 136 140 180 140 C226 140 272 140 284 152 C292 164 250 172 180 172 C112 172 66 166 78 152 Z" fill="{BLUE}"/>
  <path d="M190 170 C240 170 288 164 284 152 C282 158 252 164 200 166 Z" fill="{BLUE_SH}" stroke="none"/>
  <path d="M118 156 C120 150 126 148 130 152" fill="none" stroke-width="3"/>
  {owl(110, 126, owl_mood, 1.0)}
  <path d="M86 148 C96 156 120 158 134 150" fill="#8A6236" stroke-width="4"/>
  <path d="M92 152 l-6 -8 M104 156 l-2 -10 M126 154 l4 -9" fill="none" stroke-width="3"/>'''

DEFS = '''<defs><radialGradient id="glow" cx="0.5" cy="0.5" r="0.5">
  <stop offset="0" stop-color="#E6FCFF" stop-opacity="0.95"/><stop offset="0.45" stop-color="#6FE6FF" stop-opacity="0.45"/>
  <stop offset="1" stop-color="#6FE6FF" stop-opacity="0"/></radialGradient>
  <radialGradient id="spark" cx="0.5" cy="0.5" r="0.5"><stop offset="0" stop-color="#FFFFFF"/>
  <stop offset="0.4" stop-color="#FFE27A" stop-opacity="0.8"/><stop offset="1" stop-color="#FFC83D" stop-opacity="0"/></radialGradient>
  <radialGradient id="smoke" cx="0.5" cy="0.5" r="0.5"><stop offset="0" stop-color="#9A93A8" stop-opacity="0.9"/>
  <stop offset="1" stop-color="#9A93A8" stop-opacity="0"/></radialGradient>
  <radialGradient id="shadow" cx="0.5" cy="0.5" r="0.5"><stop offset="0" stop-color="#1B1430" stop-opacity="0.35"/>
  <stop offset="1" stop-color="#1B1430" stop-opacity="0"/></radialGradient></defs>'''

def sparkle(x, y, r, c="#FFF6C8"):
    p = f"M{x} {y-r} Q{x} {y} {x+r} {y} Q{x} {y} {x} {y+r} Q{x} {y} {x-r} {y} Q{x} {y} {x} {y-r} Z"
    return f'<circle cx="{x}" cy="{y}" r="{r*1.3}" fill="url(#spark)" stroke="none"/><path d="{p}" fill="{c}" stroke-width="3"/>'

def shadow(y=540, w=120):
    return f'<ellipse cx="180" cy="{y}" rx="{w}" ry="16" fill="url(#shadow)" stroke="none"/>'

POSES = {
    # name: (staff (side, angle, tilt, grip) or None, other arm, mood, owl, lift)
    "idle": ((1, 30, 4, 230), (-1, 18, "open"), "calm", "calm", 0),
    # Casting: held near its foot, pointed up and out (none of it runs back across him).
    "cast": ((1, 112, 32, 300), (-1, 62, "spread"), "focus", "calm", 0),
    "cheer": ((1, 150, 12, 150), (-1, 155, "spread"), "joy", "joy", 30),
    "fizzle": ((1, 26, 6, 220), (-1, 48, "open"), "fizzle", "giggle", 0),
    "think": ((1, 30, 4, 230), (-1, 168, "fist"), "think", "calm", 0),
}

def pose(name, dx=0, dy=0):
    (side, angle, tilt, grip), (oside, oangle, ohand), mood, owl_mood, lift = POSES[name]
    assert through_hand(side, angle, tilt, grip) < 1.0, name
    out = f'<g transform="translate({dx} {dy})">' + shadow(540, 100 if lift else 120) + '</g>'
    out += f'<g transform="translate({dx} {dy - lift})" stroke="{INK}" stroke-width="5" stroke-linejoin="round" stroke-linecap="round">'
    # Depth, back to front, the same in every pose: the robe; both sleeves (behind the beard); his
    # head and hat; the staff (in front of him); his hands (the fist over the staff).
    out += body()
    out += arm(side, angle, "fist", part="sleeve") + arm(oside, oangle, ohand, part="sleeve")
    out += head(mood) + hat(owl_mood)
    out += staff(side, angle, tilt, grip)
    out += arm(side, angle, "fist", part="hand") + arm(oside, oangle, ohand, part="hand")
    (tx, ty), rot = staff_pose(side, angle, tilt, grip)
    if name == "cast":
        # magic streaming out from the crystal, towards where the target will be (our right)
        r = math.radians(rot)
        out += f'<path d="M{tx+10:.0f} {ty:.0f} C{tx+60:.0f} {ty-40:.0f} {tx+110:.0f} {ty+20:.0f} {tx+170:.0f} {ty-10:.0f}" fill="none" stroke="#FFE27A" stroke-width="10" opacity="0.9"/>'
        out += f'<path d="M{tx+10:.0f} {ty:.0f} C{tx+60:.0f} {ty-40:.0f} {tx+110:.0f} {ty+20:.0f} {tx+170:.0f} {ty-10:.0f}" fill="none" stroke="#FFFFFF" stroke-width="4"/>'
        out += sparkle(tx + 70, ty - 30, 14) + sparkle(tx + 130, ty + 6, 18) + sparkle(tx + 176, ty - 12, 12) + sparkle(tx - 10, ty - 30, 9)
    if name == "cheer":
        out += sparkle(40, 160, 14) + sparkle(320, 300, 12) + sparkle(70, 60, 9) + sparkle(30, 330, 8) + sparkle(330, 180, 9)
    if name == "fizzle":
        out += f'<circle cx="{tx}" cy="{ty-10}" r="46" fill="url(#smoke)" stroke="none"/><circle cx="{tx-26}" cy="{ty-40}" r="30" fill="url(#smoke)" stroke="none"/><circle cx="{tx+20}" cy="{ty-56}" r="24" fill="url(#smoke)" stroke="none"/>'
        out += f'<path d="M{tx-6} {ty-20} q6 -10 0 -18 q-6 -8 2 -16" fill="none" stroke="#6E6880" stroke-width="4"/>'
    return out + '</g>'
