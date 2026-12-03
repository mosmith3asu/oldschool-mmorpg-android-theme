"""Source for the 26x26 tab icons (panels and actions). See items.py for how to redraw by hand."""

from pixelkit import Sprite


def T():
    return Sprite(26, 26)


def swords():                        # Quick settings: crossed swords
    s = T()
    for flip in (False, True):
        f = (lambda x: 25 - x) if flip else (lambda x: x)
        s.thick(f(4), 3, f(17), 16, 3, "iron", 3, "flat")              # blade
        s.thick(f(5), 4, f(16), 15, 1, "iron", 4, "flat", selout=False)  # edge light
        s.thick(f(13), 20, f(20), 13, 2, "gold", 3, "flat")            # crossguard
        s.thick(f(18), 18, f(22), 22, 2, "wood", 2, "flat")            # grip
        s.ellipse(f(22.5) + (1 if flip else 0), 22.5, 1.6, 1.6, "gold", 2, "flat")  # pommel
    return s


def chart():                         # Stats: three bars on an axis
    s = T()
    s.rect(4, 11, 9, 22, "red", 2, "cyl_v")
    s.rect(10, 3, 15, 22, "green", 2, "cyl_v")
    s.rect(16, 14, 21, 22, "blue", 2, "cyl_v")
    s.rect(2, 2, 3, 23, "iron", 1, "flat")
    s.rect(2, 22, 23, 23, "iron", 1, "flat")
    return s


def compass():                       # Quests: a compass rose on a pale disc
    s = T()
    import math
    s.ellipse(13, 13, 11.5, 11.5, "blue", 1, "flat")
    s.ellipse(13, 13, 10, 10, "bone", 4, "flat")
    pts = []
    for i in range(16):
        a = i * math.pi / 8 - math.pi / 2
        r = 9 if i % 4 == 0 else (6 if i % 2 == 0 else 2.6)
        pts.append((13 + r * math.cos(a), 13 + r * math.sin(a)))
    s.poly(pts, "blue", 2, "flat")
    s.line(13, 5, 13, 21, "blue", 3)
    s.line(5, 13, 21, 13, "blue", 3)
    s.ellipse(13, 13, 1.6, 1.6, "bone", 4, "flat", selout=False)
    return s


def backpack():                      # Inventory: a leather rucksack with a buckled flap
    s = T()
    s.thick(8, 5, 18, 5, 3, "hide", 0, "flat")                         # carry loop
    s.ellipse(13, 15, 10, 9.5, "hide", 2, "sphere")                    # body
    s.poly([(4, 10), (13, 5), (22, 10), (21, 15), (13, 17), (5, 15)], "hide", 3)  # flap
    s.line(5, 15, 13, 17, "hide", 0)                                    # flap edge
    s.line(13, 17, 21, 15, "hide", 0)
    s.thick(17.5, 10, 17.5, 15, 1.4, "hide", 1, "flat", selout=False)   # strap
    s.rect(16, 13, 19, 16, "gold", 3, "flat")                          # buckle
    s.px(17, 14, "gold", 0)
    s.px(18, 15, "gold", 1)
    s.line(6, 19, 9, 22, "hide", 1)
    return s


def figure():                        # Wallpaper (appearance): a figure in plate armour
    s = T()
    s.rect(9, 12, 11, 23, "iron", 2)                                   # legs
    s.rect(14, 12, 16, 23, "iron", 2)
    s.rect(8, 6, 17, 14, "iron", 3)                                    # torso
    s.thick(7, 7, 3, 15, 2.6, "iron", 3)                               # arms
    s.thick(18, 7, 22, 15, 2.6, "iron", 3)
    s.ellipse(12.5, 4.2, 3, 3, "iron", 4, "sphere")                    # helm
    s.line(11, 4, 14, 4, "iron", 0)
    s.line(12, 8, 12, 13, "iron", 1)
    return s


def star():                          # Notifications: a pale four-point star
    s = T()
    s.poly([(13, 1), (15.5, 10.5), (25, 13), (15.5, 15.5), (13, 25), (10.5, 15.5), (1, 13), (10.5, 10.5)], "teal", 3, "sphere")
    s.poly([(13, 6), (14.3, 11.7), (20, 13), (14.3, 14.3), (13, 20), (11.7, 14.3), (6, 13), (11.7, 11.7)], "teal", 4, "flat", selout=False)
    s.px(12, 12, "bone", 4)
    s.px(13, 12, "bone", 4)
    return s


def book():                          # Spellbook: a worn leather book, pages showing
    s = T()
    s.poly([(5, 6), (20, 3), (23, 18), (8, 22)], "parchment", 3, "flat")   # page block
    s.poly([(3, 5), (18, 2), (21, 17), (6, 21)], "wood", 3)               # cover
    s.thick(4, 6, 7, 20, 2, "wood", 1, "flat")                            # spine
    s.ellipse(13.5, 11, 3, 3, "gold", 2, "sphere", selout=False)       # clasp emblem
    s.px(13, 10, "gold", 4)
    return s


def heads():                         # Companions: two friendly faces, one helmeted
    s = T()
    s.ellipse(17, 11, 7, 7, "gold", 3, "sphere")
    s.pxs([(15, 10), (19, 10)], "ink", 0)
    s.line(15, 14, 19, 14, "gold", 0)
    s.ellipse(9, 16, 7, 7, "gold", 3, "sphere")
    s.pxs([(7, 15), (11, 15)], "ink", 0)
    s.pxs([(7, 18), (8, 19), (9, 19), (10, 19), (11, 18)], "gold", 0)
    s.poly([(2, 14), (3, 9), (9, 7), (15, 9), (16, 14)], "iron", 2)   # helmet
    s.thick(9, 7, 9, 12, 1.2, "iron", 3, "flat", selout=False)
    return s


def smiley():                        # Search: a cheerful yellow face
    s = T()
    s.ellipse(13, 13, 11, 11, "gold", 3, "sphere")
    s.rect(9, 8, 10, 11, "ink", 0, "flat", selout=False)
    s.rect(16, 8, 17, 11, "ink", 0, "flat", selout=False)
    s.pxs([(7, 15), (8, 17), (9, 18), (10, 19), (11, 19), (12, 19), (13, 19), (14, 19), (15, 19), (16, 18), (17, 17), (18, 15)], "ink", 0)
    return s


def frowny():                        # Lock layout: a cross red face (no changes allowed)
    s = T()
    s.ellipse(13, 13, 11, 11, "red", 2, "sphere")
    s.rect(9, 9, 10, 12, "ink", 0, "flat", selout=False)
    s.rect(16, 9, 17, 12, "ink", 0, "flat", selout=False)
    s.pxs([(7, 8), (8, 8), (18, 8), (19, 8)], "ink", 0)
    s.pxs([(8, 20), (9, 18), (10, 17), (11, 17), (12, 16), (13, 16), (14, 17), (15, 17), (16, 18), (17, 20)], "ink", 0)
    return s


def door():                          # Align Play Now: the gate door in a stone frame
    s = T()
    s.poly([(4, 24.9), (4, 6), (8, 2), (17, 2), (21, 6), (21, 24.9)], "bone", 2)  # stone frame
    for y in (6, 11, 16, 21):
        s.line(5, y, 6, y, "bone", 0)
        s.line(19, y, 20, y, "bone", 0)
    s.rect(7, 6, 18, 24, "wood", 2)                                   # door
    for x in (10, 13, 16):
        s.line(x, 7, x, 23, "wood", 1)
    s.rect(9, 3, 16, 4, "green", 3, "flat", selout=False)             # lit transom
    s.px(16, 16, "gold", 3)
    return s


def wrench():                        # Options: a spanner
    s = T()
    s.thick(6, 20, 18, 8, 3.2, "iron", 3)
    s.ring(20, 6, 5.2, 2.4, "iron", 3)
    s.erase([(x, y) for y in range(0, 8) for x in range(20, 26) if x - 20 + (7 - y) < 7 and y < 5])
    s.ring(5, 21, 4, 1.6, "iron", 3)
    return s


def waver():                         # Toggle labels: a figure waving hello
    s = T()
    s.rect(10, 17, 12, 24, "green", 1)                                 # legs
    s.rect(14, 17, 16, 24, "green", 1)
    s.rect(9, 9, 17, 18, "sand", 2)                                    # tunic
    s.thick(17, 10, 21, 3, 2.4, "sand", 2)                             # raised arm
    s.ellipse(21.5, 2.5, 1.8, 1.8, "hide", 3, "flat")                  # hand
    s.thick(9, 10, 6, 17, 2.4, "sand", 2)                              # other arm
    s.ellipse(13, 5, 3.2, 3.6, "hide", 3, "sphere")                    # head
    s.rect(10, 1, 16, 3, "wood", 1, "flat")                            # hair
    return s


def harp():                          # Music: a small harp
    s = T()
    s.thick(5, 3, 5, 23, 3, "wood", 3)                                 # pillar
    s.thick(5, 3, 21, 9, 3, "wood", 3)                                 # neck
    s.thick(21, 9, 9, 23, 3, "gold", 2)                                # soundboard
    s.thick(5, 23, 10, 23, 3, "wood", 2)
    for x in (8, 11, 14, 17):
        y_top = 3 + (x - 5) * 6 / 16 + 2
        y_bot = 23 - (x - 9) * 14 / 12 - 1 if x > 9 else 22
        s.thick(x, y_top, x, y_bot, 1, "gold", 4, "flat")
    return s


TABS = [
    ("tab_inventory", "Inventory", backpack),
    ("tab_spellbook", "Spellbook", book),
    ("tab_stats", "Stats", chart),
    ("tab_companions", "Companions", heads),
    ("tab_quests", "Quests", compass),
    ("tab_music", "Music", harp),
    ("tab_options", "Options", wrench),
    ("tab_notifications", "Notifications", star),
    ("tab_quick_settings", "Quick settings", swords),
    ("tab_search", "Search", smiley),
    ("tab_wallpaper", "Wallpaper", figure),
    ("tab_align_plaque", "Align Play Now", door),
    ("tab_labels", "Toggle labels", waver),
    ("tab_lock_layout", "Lock layout", frowny),
]
