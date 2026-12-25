# Splits the approved scenes into what the game moves: backgrounds (no wizard, no pieces, an empty
# tray), his five poses, and the pieces. Runs scenes2.py with its piece-drawing lines changed, each
# change asserted, so a scene that is redrawn cannot silently lose or keep a piece.
import re, wiz
src = open("scenes2.py").read()
def cut(a, b=""):
    global src
    assert src.count(a) == 1, (src.count(a), a[:80])
    src = src.replace(a, b)
def lines(start, end, new=""):
    """From the line starting [start] up to the line starting [end]."""
    global src
    i = src.index("\n" + start) + 1; j = src.index("\n" + end, i) + 1
    src = src[:i] + new + src[j:]
assert src.count("\nwizard_at(s, ") == 3
src = re.sub(r"\nwizard_at\(s, [^\n]*", "", src)
src, n = re.subn(r"\ntray\(s, [^\n]*", "\ntray(s, '')", src); assert n == 3, n
lines("for i in range(6):", "# a sign behind her")                       # the gorge's planks
lines("s.glow(1080, 400, 130", "# two sockets shaped like the pebbles")  # the door's plaque and dots
lines("for x in (990, 1170):", "# the shy mimic")                        # its sockets and +
lines("for i, (c, dd) in enumerate([(\"#FF4D6D\"", "for x, y, c in [(1460")  # the gems
for a, b in [("scene2-gorge", "bg-gorge"), ("scene2-cavern", "bg-cavern"), ("scene2-hall", "bg-hall")]:
    cut(f'open("{a}.svg"', f'open("out/{b}.svg"')
import os; os.makedirs("out", exist_ok=True)
exec(compile(src, "scenes2-layers", "exec"), {"__name__": "layers"})

def save(name, w, h, body, defs=""):
    open(f"out/{name}.svg", "w").write(f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {w} {h}" width="{w}" height="{h}">{defs}{body}</svg>')
# his poses, all on one 620 x 740 sheet with his feet at (240, 700), so they swap in place
for p in ("idle", "cast", "cheer", "fizzle", "think"):
    save(f"wizard-{p}", 620, 740, wiz.pose(p, 60, 160), wiz.DEFS)
print("layers written:", len(os.listdir("out")))
