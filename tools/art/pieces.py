# The small things she touches: blank crystals, stones, tiles and planks (the game writes on them),
# the buttons, a gem, a lock and a star.
import os
from things import p, c, e, rr, sh, star, INK
os.makedirs("out", exist_ok=True)
def piece(name, w, h, body):
    open(f"out/{name}.svg", "w").write(f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {w} {h}" width="{w}" height="{h}"><g stroke-linejoin="round" stroke-linecap="round">{body}</g></svg>')
piece("crystal", 100, 116, p("M50 6 L94 50 L80 110 L20 110 L6 50 Z", "#7FD8FF", 5) + sh("M50 6 L94 50 L80 110 L56 110 Z", "#3BA8D8") + p("M50 6 L94 50 L80 110 L20 110 L6 50 Z", sw=5) + p("M24 46 L38 30", sw=6, stroke="#FFFFFF"))
piece("plank", 100, 116, rr(6, 6, 88, 104, 14, "#C99059", 5) + sh("M56 9 L82 9 Q91 9 91 20 L91 96 Q91 107 82 107 L56 107 Z", "#A8723F") + p("M18 24 q10 6 22 0 M22 92 q12 -6 24 0", sw=3, stroke="#8A5A30") + c(18, 100, 3, INK, 0) + c(82, 16, 3, INK, 0))
piece("chalk", 100, 116, rr(6, 6, 88, 104, 14, "#FFF6DC", 5) + sh("M12 92 Q50 104 88 92 L88 98 Q88 107 80 107 L20 107 Q12 107 12 98 Z", "#E6D3A4"))
piece("stone", 148, 128, e(74, 64, 68, 58, "#E8C48A", 5) + sh("M84 8 C136 22 152 86 116 110 C104 84 104 44 84 8 Z", "#C49A5C") + e(74, 64, 68, 58, "none", 5) + p("M26 44 Q34 28 50 22", sw=6, stroke="#FFF1D2"))
piece("tile", 120, 120, rr(6, 6, 108, 108, 22, "#FFF3D0", 5) + sh("M12 92 Q60 104 108 92 Q108 111 92 111 L28 111 Q12 111 12 92 Z", "#E8D09A"))
for n, a, b in [("gem-a", "#FF5C7A", "#C92A4C"), ("gem-b", "#5FD8FF", "#2399C9")]:
    piece(n, 60, 68, p("M30 5 L55 34 L30 63 L5 34 Z", a, 5) + sh("M30 5 L55 34 L30 63 Z", b) + p("M30 5 L55 34 L30 63 L5 34 Z", sw=5) + p("M18 28 L25 19", sw=4, stroke="#FFFFFF"))
piece("speaker", 100, 100, c(50, 50, 45, "#7FD8FF", 5) + p("M28 40 L40 40 L55 26 L55 74 L40 60 L28 60 Z", "#FFFFFF", 5) + p("M64 38 C72 44 72 56 64 62 M71 28 C86 40 86 60 71 72", sw=5))
piece("home", 100, 100, c(50, 50, 45, "#FFD54F", 5) + p("M24 34 L40 26 L60 34 L76 26 L76 66 L60 74 L40 66 L24 74 Z", "#FFFDF0", 4.5) + p("M40 26 L40 66 M60 34 L60 74", sw=3.5) + p("M30 58 q8 -14 18 -6 t18 -10", sw=4, stroke="#E5393F"))
piece("lock", 80, 96, p("M22 44 L22 30 C22 2 58 2 58 30 L58 44", sw=14) + p("M22 44 L22 30 C22 2 58 2 58 30 L58 44", sw=5, stroke="#C9CFDA") + rr(8, 42, 64, 48, 10, "#FFC83D", 5) + c(40, 62, 7, INK, 0) + p("M40 64 L40 76", sw=6))
piece("star", 100, 100, star(50, 53, 44, 20, "#FFD54F", 5) + sh("M50 11 L60 38 L90 41 L68 59 L74 88 L53 75 C62 56 60 32 50 11 Z", "#F5B82E") + star(50, 53, 44, 20, "none", 5))
print("pieces drawn")
