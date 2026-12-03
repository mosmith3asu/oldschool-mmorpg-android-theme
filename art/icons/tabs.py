"""Source for the 26x26 tab icons (panels and actions). See items.py for how to redraw by hand."""

from pixelkit import Sprite


def T():
    return Sprite(26, 26)


def satchel():                       # Inventory panel
    s = T()
    s.thick(5, 9, 9, 3, 2, "hide", 1, "flat")
    s.thick(21, 9, 17, 3, 2, "hide", 1, "flat")
    s.thick(9, 3, 17, 3, 2, "hide", 1, "flat")
    s.rect(3, 9, 22, 23, "hide", 2)
    s.poly([(3, 9), (22, 9), (21, 16), (4, 16)], "hide", 3)
    s.rect(11, 13, 14, 17, "gold", 3)
    s.px(12, 15, "gold", 0)
    return s


def tome():                          # Spellbook panel
    s = T()
    s.rect(19, 4, 21, 23, "parchment", 3, "flat")
    s.rect(4, 3, 20, 23, "violet", 1)
    s.rect(4, 3, 6, 23, "violet", 0, "cyl_v")
    s.ellipse(13, 13, 4, 4, "teal", 2, "sphere")
    s.ring(13, 13, 5.5, 4, "gold", 3, "flat")
    for x, y in ((8, 3), (8, 23), (18, 3), (18, 23)):
        s.px(x, y, "gold", 3)
    return s


def stats():                         # Stats panel: a heraldic shield with level bars
    s = T()
    s.poly([(3, 3), (23, 3), (23, 13), (13, 24), (3, 13)], "iron", 2)
    s.rect(7, 13, 9, 17, "green", 3, "flat", selout=False)
    s.rect(12, 9, 14, 17, "gold", 3, "flat", selout=False)
    s.rect(17, 6, 19, 17, "red", 3, "flat", selout=False)
    return s


def companions():                    # Companions panel: two hooded figures
    s = T()
    s.ellipse(17, 8, 4, 4.5, "green", 2)
    s.poly([(10, 23), (12, 13), (22, 13), (24, 23)], "green", 1)
    s.ellipse(9, 10, 4, 4.5, "blue", 2)
    s.poly([(2, 24), (4, 15), (14, 15), (16, 24)], "blue", 1)
    s.pxs([(8, 10), (10, 10)], "ink", 0)
    s.pxs([(16, 8), (18, 8)], "ink", 0)
    return s


def quests():                        # Quests panel: rolled scroll with a red mark
    s = T()
    s.rect(5, 5, 20, 21, "parchment", 3)
    s.rect(3, 3, 22, 6, "parchment", 2, "cyl_h")
    s.rect(3, 20, 22, 23, "parchment", 2, "cyl_h")
    s.rect(12, 8, 13, 14, "red", 2, "flat")
    s.rect(12, 16, 13, 17, "red", 2, "flat")
    return s


def drum():                          # Music panel
    s = T()
    s.rect(4, 8, 21, 20, "red", 2, "cyl_v")
    s.ellipse(12.5, 8, 9, 3.5, "bone", 3, "flat")
    s.ellipse(12.5, 20.5, 9, 3, "red", 1, "flat")
    for x in (6, 10, 14, 18):
        s.line(x, 11, x + 2, 18, "gold", 3)
    s.thick(15, 2, 21, 7, 1.6, "wood", 3, "flat")
    return s


def cog():                           # Options panel
    s = T()
    import math
    pts = []
    for i in range(16):
        a = i * math.pi / 8
        r = 11 if i % 2 == 0 else 8
        pts.append((13 + r * math.cos(a), 13 + r * math.sin(a)))
    s.poly(pts, "iron", 2)
    s.ellipse(13, 13, 6, 6, "iron", 3, "bevel")
    s.ellipse(13, 13, 2.6, 2.6, "iron", 0, "flat", selout=False)
    return s


def bell():                          # Open notifications action
    s = T()
    s.poly([(9, 6), (13, 4), (17, 6), (19, 16), (22, 20), (4, 20), (7, 16)], "gold", 2, "cyl_v")
    s.rect(3, 19, 23, 21, "gold", 1, "cyl_h")
    s.ellipse(13, 23, 2, 2, "iron", 2)
    s.ellipse(20, 6, 3, 3, "red", 2)
    return s


def lever():                         # Quick settings action
    s = T()
    s.thick(13, 17, 19, 5, 2.4, "iron", 3)
    s.ellipse(19.5, 4.5, 3, 3, "red", 2)
    s.rect(3, 16, 22, 22, "wood", 2)
    s.rect(6, 18, 19, 19, "wood", 0, "flat", selout=False)
    return s


def spyglass():                      # Search action
    s = T()
    s.thick(3, 22, 8, 17, 3, "wood", 2)                               # eyepiece
    s.thick(7, 18, 13, 12, 5, "gold", 2)
    s.thick(12, 13, 19, 6, 7, "gold", 1)
    s.line(6, 15, 10, 19, "iron", 3)                                  # rings
    s.line(10, 10, 16, 16, "iron", 3)
    s.line(11, 10, 16, 15, "iron", 1)
    s.ellipse(20, 5.5, 3.6, 3.6, "blue", 3, "sphere")                 # lens
    return s


def easel():                         # Wallpaper picker action
    s = T()
    s.thick(6, 24, 11, 3, 1.6, "wood", 2, "flat")
    s.thick(20, 24, 15, 3, 1.6, "wood", 2, "flat")
    s.rect(3, 5, 22, 17, "gold", 2)
    s.rect(5, 7, 20, 15, "blue", 3, "flat", selout=False)
    s.ellipse(9, 16, 6, 4, "green", 2, "flat", selout=False)
    s.erase([(x, 18) for x in range(26)] + [(x, 19) for x in range(26)])
    s.rect(3, 16, 22, 17, "gold", 1, "flat")
    return s


def target():                        # Align Play Now plaque action
    s = T()
    s.ellipse(13, 13, 11, 11, "red", 2, "flat")
    s.ring(13, 13, 8.5, 6, "bone", 3, "flat")
    s.ellipse(13, 13, 3.5, 3.5, "gold", 3, "flat")
    s.thick(13, 0.5, 13, 25.5, 1, "ink", 0, "flat", selout=False)
    s.thick(0.5, 13, 25.5, 13, 1, "ink", 0, "flat", selout=False)
    return s


def tag():                           # Toggle labels action
    s = T()
    s.poly([(3, 12), (11, 4), (23, 4), (23, 21), (11, 21)], "parchment", 3)
    s.ellipse(9, 12.5, 1.8, 1.8, "ink", 0, "flat", selout=False)
    s.line(14, 9, 20, 9, "parchment", 1)
    s.line(14, 13, 20, 13, "parchment", 1)
    s.line(14, 17, 18, 17, "parchment", 1)
    return s


def padlock():                       # Lock layout action
    s = T()
    s.ring(13, 10, 7, 4.5, "iron", 3)
    s.rect(4, 11, 22, 23, "gold", 2)
    s.rect(12, 15, 13, 19, "ink", 0, "flat", selout=False)
    return s


TABS = [
    ("tab_inventory", "Inventory", satchel),
    ("tab_spellbook", "Spellbook", tome),
    ("tab_stats", "Stats", stats),
    ("tab_companions", "Companions", companions),
    ("tab_quests", "Quests", quests),
    ("tab_music", "Music", drum),
    ("tab_options", "Options", cog),
    ("tab_notifications", "Notifications", bell),
    ("tab_quick_settings", "Quick settings", lever),
    ("tab_search", "Search", spyglass),
    ("tab_wallpaper", "Wallpaper", easel),
    ("tab_align_plaque", "Align Play Now", target),
    ("tab_labels", "Toggle labels", tag),
    ("tab_lock_layout", "Lock layout", padlock),
]
