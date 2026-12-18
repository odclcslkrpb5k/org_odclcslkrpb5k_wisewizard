import wiz as P
W, H = 1900, 760
svg = f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {W} {H}" width="{W}" height="{H}">{P.DEFS}<rect width="100%" height="100%" fill="#FFF8EA"/>'
svg += '<text x="40" y="54" font-family="DejaVu Sans" font-weight="bold" font-size="34" fill="#1B1430">Wise Wizard: the wizard and his owl (model sheet, draft 2)</text>'
names = [("idle", "idle"), ("cast", "casting"), ("cheer", "a right answer!"), ("fizzle", "a fizzle (wrong)"), ("think", "thinking")]
for i, (n, label) in enumerate(names):
    x = 20 + i * 370
    svg += P.pose(n, x, 140)
    svg += f'<text x="{x + 180}" y="{H - 20}" text-anchor="middle" font-family="DejaVu Sans" font-size="24" fill="#1B1430">{label}</text>'
sw = [(P.BLUE, "robe"), (P.BLUE_SH, "shade"), (P.GOLD, "gold trim"), (P.SKIN, "skin"), (P.BEARD, "beard"), ("#7E3FC0", "slippers"), (P.PATCH1, "patch"), (P.PATCH2, "patch"), (P.OWL, "owl"), (P.CRYSTAL, "crystal"), (P.INK, "ink")]
for i, (c, n) in enumerate(sw):
    svg += f'<rect x="{40 + i * 150}" y="74" width="34" height="34" rx="6" fill="{c}" stroke="#1B1430" stroke-width="3"/><text x="{82 + i * 150}" y="98" font-family="DejaVu Sans" font-size="17" fill="#1B1430">{n}</text>'
open('sheet2.svg', 'w').write(svg + '</svg>')
