# Makes the fonts in res/font: Latin and Cyrillic only, five fixed weights each.
# Everything else (Arabic, Chinese, emoji) Android takes from the phone.
# Needs fonttools. Usage: python make-fonts.py
import urllib.parse
import urllib.request
from io import BytesIO
from pathlib import Path

from fontTools import subset
from fontTools.ttLib import TTFont
from fontTools.varLib import instancer

ROOT = Path(__file__).parent
RES = ROOT / "src/TMessagesProj/src/main/res/font"
LICENSES = ROOT / "src/TMessagesProj/src/main/assets/fonts/licenses"
CACHE = ROOT / "dl/fonts"
FONTS = {"onest": ("onest", "Onest[wght].ttf"), "golos": ("golostext", "GolosText[wght].ttf"),
         "inter": ("inter", "Inter[opsz,wght].ttf"), "rubik": ("rubik", "Rubik[wght].ttf")}
UNICODES = [*range(0x20, 0x250), *range(0x2B0, 0x370), *range(0x400, 0x530), *range(0x1E00, 0x1F00), *range(0x2000, 0x2070),
            *range(0x20A0, 0x20C1), *range(0x2100, 0x2150), *range(0x2190, 0x2200), 0x2212, 0x2248, 0x2260, 0x2264, 0x2265, 0x25CF]

for folder in (RES, LICENSES, CACHE):
    folder.mkdir(parents=True, exist_ok=True)
for name, (folder, file) in FONTS.items():
    data = {}
    for item in (file, "OFL.txt"):
        cached = CACHE / f"{name}-{'font.ttf' if item == file else item}"
        if not cached.exists():
            with urllib.request.urlopen(f"https://raw.githubusercontent.com/google/fonts/main/ofl/{folder}/{urllib.parse.quote(item)}", timeout=40) as r:
                cached.write_bytes(r.read())
        data[item] = cached.read_bytes()
    (LICENSES / f"{name}.txt").write_bytes(data["OFL.txt"])
    variable = TTFont(BytesIO(data[file]))
    axes = {a.axisTag: (a.minValue, a.maxValue) for a in variable["fvar"].axes}
    cyrillic = sum(c in variable.getBestCmap() for c in range(0x410, 0x450))
    assert cyrillic == 64, f"{name} has no full Cyrillic"
    sizes = []
    for weight in (400, 500, 600, 700, 800):
        place = {"wght": min(weight, axes["wght"][1])}
        if "opsz" in axes:
            place["opsz"] = 16
        font = instancer.instantiateVariableFont(TTFont(BytesIO(data[file])), place)
        options = subset.Options()
        options.layout_features = ["kern", "mark", "mkmk", "ccmp", "locl", "liga", "calt"]
        options.hinting = False
        cutter = subset.Subsetter(options)
        cutter.populate(unicodes=UNICODES)
        cutter.subset(font)
        font["OS/2"].usWeightClass = weight
        target = RES / f"veil_{name}_{weight}.ttf"
        font.save(target)
        sizes.append(target.stat().st_size // 1024)
    print(name, axes, "KB:", sizes)
