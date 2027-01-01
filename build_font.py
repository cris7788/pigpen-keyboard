import math
from fontTools.fontBuilder import FontBuilder
from fontTools.pens.ttGlyphPen import TTGlyphPen

UPM = 1000
HW = 22          # half stroke width
BOX = (200, 800) # x0,x1 and y0,y1 square
CX, CY = 500, 500

def signed_area(pts):
    s = 0
    for i in range(len(pts)):
        x0, y0 = pts[i]
        x1, y1 = pts[(i + 1) % len(pts)]
        s += x0 * y1 - x1 * y0
    return s / 2

def cw(pts):
    return pts if signed_area(pts) < 0 else list(reversed(pts))

def rect_stroke(p0, p1, hw=HW):
    (x0, y0), (x1, y1) = p0, p1
    dx, dy = x1 - x0, y1 - y0
    length = math.hypot(dx, dy)
    ux, uy = dx / length, dy / length
    px, py = -uy, ux  # perpendicular unit vector
    pts = [
        (x0 + px * hw, y0 + py * hw),
        (x1 + px * hw, y1 + py * hw),
        (x1 - px * hw, y1 - py * hw),
        (x0 - px * hw, y0 - py * hw),
    ]
    return cw(pts)

def circle(cx, cy, r, n=20):
    pts = [
        (cx + r * math.cos(2 * math.pi * i / n), cy + r * math.sin(2 * math.pi * i / n))
        for i in range(n)
    ]
    return cw(pts)

def draw_grid_letter(pen, idx9, dot):
    r, c = divmod(idx9, 3)
    x0, x1 = BOX
    y0, y1 = BOX
    contours = []
    if r > 0:
        contours.append(rect_stroke((x0, y1), (x1, y1)))  # top
    if r < 2:
        contours.append(rect_stroke((x0, y0), (x1, y0)))  # bottom
    if c > 0:
        contours.append(rect_stroke((x0, y0), (x0, y1)))  # left
    if c < 2:
        contours.append(rect_stroke((x1, y0), (x1, y1)))  # right
    if dot:
        contours.append(circle(CX, CY, 34))
    emit(pen, contours)

def draw_x_letter(pen, quad, dot):
    x0, x1 = BOX
    y0, y1 = BOX
    TL, TR, BR, BL = (x0, y1), (x1, y1), (x1, y0), (x0, y0)
    C = (CX, CY)
    pairs = {0: (TL, TR), 1: (TR, BR), 2: (BR, BL), 3: (BL, TL)}
    a, b = pairs[quad]
    contours = [rect_stroke(C, a), rect_stroke(C, b)]
    if dot:
        dot_pos = {0: (CX, CY + 120), 1: (CX + 120, CY), 2: (CX, CY - 120), 3: (CX - 120, CY)}[quad]
        contours.append(circle(dot_pos[0], dot_pos[1], 34))
    emit(pen, contours)

def emit(pen, contours):
    for contour in contours:
        pen.moveTo(contour[0])
        for pt in contour[1:]:
            pen.lineTo(pt)
        pen.closePath()

glyphs = {}
advance = {}
glyph_order = [".notdef", "space"]

notdef_pen = TTGlyphPen(None)
glyphs[".notdef"] = notdef_pen.glyph()
advance[".notdef"] = (UPM, 0)

space_pen = TTGlyphPen(None)
glyphs["space"] = space_pen.glyph()
advance["space"] = (500, 0)

cmap = {0x20: "space"}

PUA_BASE = 0xE000
for i, letter in enumerate("ABCDEFGHIJKLMNOPQRSTUVWXYZ"):
    name = "pigpen%s" % letter
    glyph_order.append(name)
    pen = TTGlyphPen(None)
    if i < 18:
        draw_grid_letter(pen, i % 9, dot=(i >= 9))
    else:
        s = i - 18
        draw_x_letter(pen, quad=s % 4, dot=(s >= 4))
    glyphs[name] = pen.glyph()
    advance[name] = (UPM, 150)
    cmap[PUA_BASE + i] = name

fb = FontBuilder(UPM, isTTF=True)
fb.setupGlyphOrder(glyph_order)
fb.setupCharacterMap(cmap)
fb.setupGlyf(glyphs)
fb.setupHorizontalMetrics(advance)
fb.setupHorizontalHeader(ascent=900, descent=-100)
fb.setupNameTable({"familyName": "Pigpen", "styleName": "Regular"})
fb.setupOS2(sTypoAscender=900, sTypoDescender=-100, usWinAscent=900, usWinDescent=100)
fb.setupPost()

fb.save("/home/claude/pigpen.ttf")
print("saved", len(glyph_order), "glyphs")
