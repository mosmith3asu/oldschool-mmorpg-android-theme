"""Source for the 32x32 item icons. Each function draws one icon from scratch.

Run `python3 design/tools/build.py` to export PNGs + catalog.json.
To hand-redraw an icon instead: paint the PNG in Aseprite/LibreSprite, save it over
art/icons/items/<id>.png, set "source": "hand" for it in ITEMS below, and bump
its version. The build then keeps the hand-drawn file.
"""

from pixelkit import Sprite

C = "android.intent.category."


def companions_banner():
    s = Sprite()
    s.thick(5, 5, 27, 5, 2, "wood", 2, "cyl_h")                     # rod
    s.ellipse(4.5, 5, 2, 2, "gold", 2)                               # finials
    s.ellipse(27.5, 5, 2, 2, "gold", 2)
    s.poly([(8, 6), (24, 6), (24, 27), (16, 21), (8, 27)], "blue", 2)  # swallowtail cloth
    s.rect(8, 6, 24, 7, "gold", 1, "flat", selout=False)            # gold hem
    s.ellipse(13, 12.5, 2.5, 2.5, "parchment", 3)                    # two companions
    s.ellipse(19.5, 12.5, 2.5, 2.5, "parchment", 3)
    s.poly([(9, 20), (10, 16), (16, 15), (17, 20)], "parchment", 3)
    s.poly([(15.5, 20), (16.5, 16), (23, 15), (23.5, 20)], "parchment", 2)
    return s


def brass_horn():
    s = Sprite()
    s.thick(9, 24, 21, 27, 1, "hide", 2, "flat", selout=False)       # strap
    s.poly([(3, 23), (5, 21), (13, 17), (20, 9), (24, 18), (15, 22), (6, 25)], "gold", 2, "cyl_h")
    s.ellipse(24.5, 13, 3.5, 7, "gold", 2, "cyl_v")                  # bell rim
    s.ellipse(25.5, 13, 1.6, 5, "gold", 0, "flat", selout=False)     # bell mouth
    s.rect(2, 22, 4, 25, "iron", 2)                                   # mouthpiece
    s.rect(11, 17, 12, 23, "iron", 3, "flat")                         # band
    return s


def sealed_letter():
    s = Sprite()
    s.rect(3, 8, 28, 24, "parchment", 3)
    for i in range(13):                                               # flap folds
        s.px(3 + i, 8 + i * 9 // 13, "parchment", 1)
        s.px(28 - i, 8 + i * 9 // 13, "parchment", 1)
    s.line(4, 23, 12, 17, "parchment", 2)
    s.line(27, 23, 19, 17, "parchment", 2)
    s.ellipse(16, 18, 4, 4, "red", 2)                                 # wax seal
    s.pxs([(15, 17), (16, 18), (17, 17), (16, 16)], "red", 1)
    return s


def wax_scroll():
    s = Sprite()
    s.rect(7, 9, 24, 23, "parchment", 3)
    s.rect(3, 7, 7, 25, "parchment", 2, "cyl_v")
    s.rect(24, 7, 28, 25, "parchment", 2, "cyl_v")
    s.rect(4, 6, 6, 6, "parchment", 1, "flat")
    s.rect(25, 6, 27, 6, "parchment", 1, "flat")
    s.rect(4, 26, 6, 26, "parchment", 1, "flat")
    s.rect(25, 26, 27, 26, "parchment", 1, "flat")
    for y in (12, 15, 18):                                            # writing
        s.line(10, y, 21, y, "parchment", 1)
    s.rect(14, 9, 17, 23, "red", 2, "cyl_v")                          # ribbon
    s.ellipse(15.5, 21, 3.5, 3.5, "gold", 2)                          # seal
    s.px(15, 21, "gold", 0)
    return s


def scrying_lens():
    s = Sprite()
    s.rect(20, 6, 25, 9, "iron", 2)                                   # shutter knob
    s.rect(3, 9, 28, 26, "wood", 2)                                   # box
    s.line(5, 11, 26, 11, "wood", 4)
    s.ellipse(15.5, 18, 7.5, 7.5, "gold", 2, "bevel")                 # brass ring
    s.ellipse(15.5, 18, 5, 5, "blue", 1, "sphere")                    # glass
    s.pxs([(13, 15), (14, 15), (13, 16)], "blue", 4)
    s.rect(5, 13, 7, 15, "ember", 2, "flat")                          # lamp
    return s


def framed_painting():
    s = Sprite()
    s.rect(6, 8, 25, 23, "blue", 3, "flat", selout=False)            # sky
    s.ellipse(20, 12, 2.5, 2.5, "gold", 3, "flat", selout=False)     # sun
    hills = s.ellipse(11, 24, 9, 7, "green", 2, "flat", selout=False)
    hills2 = s.ellipse(22, 25, 8, 9, "green", 1, "flat", selout=False)
    s.erase([(x, y) for x in range(32) for y in range(32)
             if s.shape[y][x] in (hills, hills2) and not (6 <= x <= 25 and 8 <= y <= 23)])
    for r in ((3, 5, 28, 7), (3, 24, 28, 26), (3, 8, 5, 23), (26, 8, 28, 23)):
        s.rect(*r, "gold", 2, "flat")
    s.line(3, 5, 28, 5, "gold", 4)
    s.line(3, 5, 3, 26, "gold", 3)
    s.line(4, 26, 28, 26, "gold", 0)
    s.line(28, 6, 28, 25, "gold", 1)
    s.line(5, 23, 25, 23, "gold", 3)
    s.line(5, 8, 25, 8, "gold", 0)
    return s


def treasure_map():
    s = Sprite()
    s.poly([(3, 7), (11, 5), (19, 7), (28, 4), (29, 25), (21, 27), (12, 25), (4, 27)], "parchment", 3)
    s.line(11, 5, 12, 25, "parchment", 1)
    s.line(19, 7, 21, 27, "parchment", 2)
    s.ellipse(9, 13, 3.5, 3, "green", 2, "flat", selout=False)
    for (x, y) in [(8, 19), (10, 20), (12, 19), (14, 18), (16, 19), (18, 20), (20, 19)]:
        s.px(x, y, "wood", 1)
    for d in range(-2, 3):
        s.px(23 + d, 17 + d, "red", 2)
        s.px(23 + d, 17 - d, "red", 2)
    return s


def hourglass():
    s = Sprite()
    s.poly([(9, 6), (23, 6), (17, 16), (23, 26), (9, 26), (15, 16)], "iron", 4, "flat")
    s.poly([(11, 8), (21, 8), (16, 15)], "gold", 3, "flat", selout=False)
    s.poly([(16, 20), (21, 25), (11, 25)], "gold", 2, "flat", selout=False)
    s.rect(16, 15, 16, 21, "gold", 3, "flat", selout=False)
    s.rect(6, 3, 25, 6, "wood", 2)
    s.rect(6, 26, 25, 29, "wood", 2)
    s.rect(7, 7, 8, 25, "wood", 3, "cyl_v")
    s.rect(23, 7, 24, 25, "wood", 2, "cyl_v")
    return s


def almanac():
    s = Sprite()
    s.rect(24, 5, 27, 27, "parchment", 3, "flat")
    for y in range(6, 27, 2):
        s.px(26, y, "parchment", 1)
    s.rect(5, 4, 25, 28, "red", 2)
    s.rect(5, 4, 8, 28, "red", 1, "cyl_v")
    s.rect(11, 9, 22, 20, "parchment", 3)
    for x in (14, 17, 20):
        s.line(x, 10, x, 19, "parchment", 1)
    for y in (12, 15, 18):
        s.line(12, y, 21, y, "parchment", 1)
    s.px(18, 16, "red", 2)
    s.px(19, 16, "red", 2)
    for x, y in ((22, 4), (22, 28)):
        s.rect(x, y - (0 if y == 4 else 2), x + 3, y + (2 if y == 4 else 0), "gold", 3, "flat")
    return s


def hammer_wrench():
    s = Sprite()
    # wrench (behind)
    s.thick(25, 26, 11, 12, 3.2, "iron", 2)
    s.ring(9, 10, 5.5, 2.2, "iron", 2, "bevel")
    s.erase([(x, y) for x in range(3, 11) for y in range(3, 11) if abs((x - y)) <= 1 and x + y < 18])
    # hammer (front)
    s.thick(6, 26, 19, 13, 3, "wood", 2)
    s.poly([(15, 9), (21, 3), (28, 10), (22, 16)], "iron", 3)
    s.poly([(21, 3), (24, 1), (30, 7), (28, 10)], "iron", 2)
    return s


def crystal_orb():
    s = Sprite()
    s.poly([(9, 28), (11, 22), (21, 22), (23, 28)], "gold", 2)
    s.rect(8, 27, 24, 29, "wood", 2)
    s.ellipse(16, 13, 10, 10, "teal", 2, "sphere")
    s.pxs([(18, 15), (19, 14), (17, 16), (14, 17), (15, 17), (20, 12)], "teal", 4)
    s.pxs([(11, 8), (12, 8), (11, 9)], "teal", 4)
    return s


def lute():
    s = Sprite()
    s.thick(16, 17, 25, 6, 3, "wood", 1, "cyl_v")                     # neck
    s.poly([(24, 3), (28, 1), (30, 4), (27, 7)], "wood", 2)            # pegbox
    s.pxs([(26, 3), (28, 3)], "parchment", 3)
    s.ellipse(12, 21, 9, 8, "wood", 3, "sphere")                       # body
    s.ellipse(12, 19.5, 2.3, 2.3, "wood", 0, "flat", selout=False)     # rose
    s.rect(7, 24, 12, 25, "wood", 1, "flat", selout=False)             # bridge
    s.line(9, 24, 26, 5, "parchment", 4)
    s.line(10, 25, 27, 6, "parchment", 3)
    return s


def merchant_scales():
    s = Sprite()
    s.rect(15, 6, 16, 26, "gold", 2, "cyl_v")
    s.poly([(10, 29), (12, 25), (19, 25), (21, 29)], "wood", 2)
    s.rect(4, 7, 27, 8, "gold", 2, "cyl_h")
    s.ellipse(15.5, 5, 2, 2, "gold", 3)
    for (a, b) in ((5, 3), (5, 8), (26, 23), (26, 29)):
        s.thick(a, 9, b, 18, 1, "iron", 3, "flat", selout=False)
    s.poly([(1, 18), (10, 18), (8, 22), (3, 22)], "gold", 2)
    s.poly([(21, 18), (31, 18), (29, 22), (23, 22)], "gold", 2)
    s.ellipse(5.5, 16.5, 2, 1.5, "gold", 3)                            # a coin on the left pan
    return s


def abacus():
    s = Sprite()
    s.rect(3, 4, 28, 27, "wood", 2)
    s.rect(6, 7, 25, 24, "leather", 1, "flat", selout=False)
    colours = ["red", "blue", "gold", "green"]
    for i, y in enumerate((9, 13, 17, 21)):
        s.rect(6, y, 25, y, "iron", 3, "flat", selout=False)
        start = [7, 12, 9, 15][i]
        for b in range(3):
            bx = start + b * 3
            s.rect(bx, y - 1, bx + 2, y + 1, colours[i], 2, "sphere")
    return s


def weather_vane():
    s = Sprite()
    s.ellipse(25, 6, 4, 3, "bone", 3, "sphere")                        # cloud
    s.ellipse(22, 7, 3, 2.5, "bone", 3, "sphere")
    s.rect(15, 8, 16, 28, "iron", 2, "cyl_v")
    s.thick(4, 12, 25, 12, 2, "iron", 2, "cyl_h")
    s.poly([(24, 9), (29, 12.5), (24, 16)], "iron", 3)
    s.poly([(3, 9), (7, 9), (8, 12), (7, 16), (3, 16), (5, 12.5)], "red", 2)
    s.thick(10, 20, 21, 20, 1.6, "iron", 1, "flat")
    s.ellipse(9.5, 20.5, 1.6, 1.6, "gold", 3)
    s.ellipse(21.5, 20.5, 1.6, 1.6, "gold", 3)
    s.ellipse(15.5, 7, 2, 2, "gold", 3)
    s.rect(12, 27, 19, 29, "stone", 2)
    return s


def quill_parchment():
    s = Sprite()
    s.poly([(4, 6), (22, 4), (24, 27), (6, 29)], "parchment", 3)
    for i, y in enumerate((10, 14, 18, 22)):
        s.line(8, y, 19 - (i % 2) * 3, y - 1, "parchment", 1)
    s.poly([(12, 25), (27, 4), (30, 3), (29, 8), (15, 25)], "bone", 3)
    s.line(13, 24, 28, 5, "bone", 1)
    s.thick(9, 28, 13, 24, 1.4, "ink", 0, "flat")
    return s


def iron_chest():
    s = Sprite()
    s.rect(3, 14, 28, 28, "wood", 2)
    s.poly([(3, 15), (4, 9), (8, 6), (23, 6), (27, 9), (28, 15)], "wood", 3)
    s.rect(3, 14, 28, 15, "iron", 2, "flat")
    for x in (7, 23):
        s.rect(x, 6, x + 2, 28, "iron", 2, "cyl_v")
    s.rect(13, 13, 18, 19, "gold", 2)
    s.rect(15, 16, 16, 17, "gold", 0, "flat", selout=False)
    return s


def coin_purse():
    s = Sprite()
    s.ellipse(14, 18, 10, 9, "hide", 2, "sphere")
    s.poly([(9, 10), (11, 6), (17, 6), (19, 10)], "hide", 3)
    s.rect(9, 10, 19, 11, "red", 2, "flat")
    s.thick(19, 10, 23, 7, 1, "red", 3, "flat")
    s.ellipse(22, 23, 5, 5, "gold", 2)
    s.ellipse(25.5, 18, 4, 4, "gold", 2)
    s.pxs([(22, 22), (22, 23), (22, 24)], "gold", 1)
    return s


def leather_boots():
    s = Sprite()
    s.poly([(13, 4), (21, 4), (21, 19), (28, 21), (29, 26), (13, 26)], "hide", 2)
    s.rect(12, 4, 22, 7, "hide", 3)
    s.rect(13, 26, 29, 27, "wood", 0, "flat")
    s.poly([(4, 7), (12, 7), (12, 21), (19, 23), (20, 28), (4, 28)], "hide", 1)
    s.rect(3, 7, 13, 10, "hide", 3)
    s.rect(4, 28, 20, 29, "wood", 0, "flat")
    s.pxs([(9, 13), (9, 16), (9, 19)], "gold", 3)
    return s


def bone_dice():
    s = Sprite()

    def die(ox, oy, k):
        s.poly([(ox, oy + 4), (ox + 7, oy), (ox + 14, oy + 4), (ox + 7, oy + 8)], "bone", 4, "flat")
        s.poly([(ox, oy + 4), (ox + 7, oy + 8), (ox + 7, oy + 17), (ox, oy + 13)], "bone", 2, "flat")
        s.poly([(ox + 7, oy + 8), (ox + 14, oy + 4), (ox + 14, oy + 13), (ox + 7, oy + 17)], "bone", 1, "flat")
        s.px(ox + 7, oy + 4, "red", 2)
        for dx, dy in k:
            s.px(ox + dx, oy + dy, "ink", 0)

    die(2, 3, [(2, 8), (5, 12), (3, 10)])
    die(15, 11, [(9, 8), (12, 7), (9, 12), (12, 11)])
    return s


def lantern():
    s = Sprite()
    s.ring(16, 4, 3, 1.5, "iron", 2)
    s.poly([(9, 9), (12, 6), (20, 6), (23, 9)], "iron", 2)
    s.rect(10, 9, 22, 24, "ember", 3, "flat")
    s.ellipse(16, 18, 3, 5, "ember", 4, "flat", selout=False)
    s.ellipse(16, 20, 1.5, 2.5, "gold", 4, "flat", selout=False)
    for x in (9, 15, 22):
        s.rect(x, 9, x + 1, 24, "iron", 1, "cyl_v")
    s.rect(8, 24, 24, 27, "iron", 2)
    return s


def open_book():
    s = Sprite()
    s.poly([(2, 10), (15, 8), (17, 8), (30, 10), (30, 26), (17, 25), (15, 25), (2, 26)], "green", 1)
    s.poly([(4, 8), (15, 6), (15, 23), (4, 24)], "parchment", 4, "flat")
    s.poly([(17, 6), (28, 8), (28, 24), (17, 23)], "parchment", 3, "flat")
    s.rect(15, 6, 17, 24, "parchment", 1, "flat", selout=False)
    for y in (11, 14, 17, 20):
        s.line(6, y - 1, 13, y - 2, "parchment", 2)
        s.line(19, y - 2, 26, y - 1, "parchment", 1)
    s.rect(21, 5, 22, 13, "red", 2, "flat")
    return s


def hand_mirror():
    s = Sprite()
    s.thick(21, 21, 28, 28, 3, "wood", 2)
    s.ellipse(14, 13, 10, 10, "gold", 2, "bevel")
    s.ellipse(14, 13, 7.5, 7.5, "blue", 3, "sphere")
    s.pxs([(10, 9), (11, 9), (10, 10), (12, 8)], "blue", 4)
    s.ellipse(24, 24, 1.5, 1.5, "gold", 3)
    return s


def iron_key():
    s = Sprite()
    s.ring(9, 9, 6.5, 3, "iron", 2)
    s.thick(13, 13, 27, 27, 2.6, "iron", 2)
    s.rect(21, 24, 23, 28, "iron", 2)
    s.rect(24, 21, 28, 23, "iron", 2)
    s.ellipse(9, 9, 1.5, 1.5, "red", 2, "flat", selout=False)
    return s


def brass_bell():
    s = Sprite()
    s.ring(16, 4, 2.6, 1.2, "iron", 2)
    s.poly([(11, 8), (16, 6), (21, 8), (23, 20), (27, 25), (5, 25), (9, 20)], "gold", 2, "cyl_v")
    s.rect(4, 24, 28, 26, "gold", 1, "cyl_h")
    s.ellipse(16, 28, 2.5, 2.5, "iron", 2)
    s.line(13, 10, 11, 20, "gold", 4)
    return s


def gold_ingots():
    s = Sprite()

    def ingot(ox, oy):
        s.poly([(ox, oy + 7), (ox + 3, oy), (ox + 13, oy), (ox + 16, oy + 7)], "gold", 2)
        s.rect(ox + 4, oy + 1, ox + 12, oy + 2, "gold", 4, "flat", selout=False)

    ingot(1, 21)
    ingot(15, 21)
    ingot(8, 13)
    ingot(8, 5)
    return s


def notice_board():
    s = Sprite()
    s.rect(6, 20, 7, 29, "wood", 1, "cyl_v")
    s.rect(24, 20, 25, 29, "wood", 1, "cyl_v")
    s.rect(2, 4, 29, 21, "wood", 3)
    s.poly([(1, 5), (16, 1), (30, 5)], "wood", 1, "flat")
    s.rect(5, 7, 14, 18, "parchment", 4, "flat")
    s.rect(17, 8, 26, 16, "parchment", 3, "flat")
    for y in (10, 12, 14):
        s.line(7, y, 12, y, "parchment", 1)
    s.line(19, 11, 24, 11, "parchment", 1)
    s.line(19, 13, 23, 13, "parchment", 1)
    s.pxs([(9, 7), (21, 8)], "red", 2)
    return s


def potion(liquid):
    def draw():
        s = Sprite()
        s.ellipse(16, 20.5, 9, 9, liquid, 2, "sphere")
        s.rect(13, 6, 18, 12, "iron", 3, "cyl_v")                     # glass neck
        s.rect(12, 5, 19, 6, "iron", 2, "flat")
        s.rect(13, 1, 18, 4, "wood", 3)                               # cork
        s.erase([(x, y) for x in range(7, 26) for y in range(12, 15) if abs(x - 15.5) > 3 + (y - 12) * 2.5])
        s.rect(9, 14, 22, 15, liquid, 4, "flat", selout=False)        # liquid surface
        s.pxs([(11, 18), (11, 19), (12, 17)], "bone", 4)              # glint
        return s
    return draw


# ------------------------------------------------------------------ catalog
# id, label, group, draw fn, suggestFor (intent categories, package hints)
ITEMS = [
    ("companions_banner", "Companions banner", "gear", companions_banner,
     [C + "APP_CONTACTS"], ["com.google.android.contacts", "com.samsung.android.app.contacts"]),
    ("brass_horn", "Brass horn", "gear", brass_horn,
     [], ["com.google.android.dialer", "com.samsung.android.dialer"]),
    ("sealed_letter", "Sealed letter", "scrolls", sealed_letter,
     [C + "APP_MESSAGING"], ["com.google.android.apps.messaging", "com.samsung.android.messaging"]),
    ("wax_scroll", "Wax-sealed scroll", "scrolls", wax_scroll,
     [C + "APP_EMAIL"], ["com.google.android.gm", "com.samsung.android.email.provider"]),
    ("scrying_lens", "Scrying lens", "tools", scrying_lens,
     [], ["com.google.android.GoogleCamera", "com.sec.android.app.camera"]),
    ("framed_painting", "Framed painting", "treasures", framed_painting,
     [C + "APP_GALLERY"], ["com.google.android.apps.photos", "com.sec.android.gallery3d"]),
    ("treasure_map", "Treasure map", "scrolls", treasure_map,
     [C + "APP_MAPS"], ["com.google.android.apps.maps"]),
    ("hourglass", "Hourglass", "tools", hourglass,
     [], ["com.google.android.deskclock", "com.sec.android.app.clockpackage"]),
    ("almanac", "Almanac", "scrolls", almanac,
     [C + "APP_CALENDAR"], ["com.google.android.calendar", "com.samsung.android.calendar"]),
    ("hammer_wrench", "Hammer and wrench", "tools", hammer_wrench,
     [], ["com.android.settings"]),
    ("crystal_orb", "Crystal orb", "treasures", crystal_orb,
     [C + "APP_BROWSER"], ["com.android.chrome", "org.mozilla.firefox", "com.sec.android.app.sbrowser"]),
    ("lute", "Lute", "gear", lute,
     [C + "APP_MUSIC"], ["com.google.android.apps.youtube.music"]),
    ("merchant_scales", "Merchant's scales", "tools", merchant_scales,
     [C + "APP_MARKET"], ["com.android.vending", "com.sec.android.app.samsungapps"]),
    ("abacus", "Abacus", "tools", abacus,
     [C + "APP_CALCULATOR"], ["com.google.android.calculator", "com.sec.android.app.popupcalculator"]),
    ("weather_vane", "Weather vane", "tools", weather_vane,
     [C + "APP_WEATHER"], ["com.google.android.apps.weather", "com.sec.android.daemonapp"]),
    ("quill_parchment", "Quill and parchment", "scrolls", quill_parchment,
     [], ["com.google.android.keep", "com.samsung.android.app.notes"]),
    ("iron_chest", "Iron-bound chest", "treasures", iron_chest,
     [C + "APP_FILES"], ["com.google.android.apps.nbu.files", "com.sec.android.app.myfiles"]),
    ("coin_purse", "Coin purse", "treasures", coin_purse,
     [], ["com.google.android.apps.walletnfcrel", "com.samsung.android.spay"]),
    ("leather_boots", "Leather boots", "gear", leather_boots,
     [C + "APP_FITNESS"], ["com.google.android.apps.fitness", "com.sec.android.app.shealth"]),
    ("bone_dice", "Bone dice", "gear", bone_dice,
     [], ["com.google.android.play.games"]),
    ("lantern", "Lantern", "tools", lantern, [], []),
    ("open_book", "Open book", "scrolls", open_book, [], ["com.google.android.apps.books"]),
    ("hand_mirror", "Hand mirror", "treasures", hand_mirror, [], []),
    ("iron_key", "Iron key", "tools", iron_key, [], []),
    ("brass_bell", "Brass bell", "tools", brass_bell, [], []),
    ("gold_ingots", "Gold ingots", "treasures", gold_ingots, [], []),
    ("notice_board", "Notice board", "scrolls", notice_board, [], ["com.google.android.apps.magazines"]),
    ("potion_red", "Red potion", "potions", potion("red"), [], []),
    ("potion_blue", "Blue potion", "potions", potion("blue"), [], []),
    ("potion_green", "Green potion", "potions", potion("green"), [], []),
    ("potion_violet", "Violet potion", "potions", potion("violet"), [], []),
]
