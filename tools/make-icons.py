# Puts the Veilgram logo in place of the upstream one: launcher, notifications, settings, the first screen.
# Needs pillow and the pictures drawn by render-logo.ps1. Usage: python make-icons.py <folder with the pictures>
import sys
from pathlib import Path

from PIL import Image

RES = Path(__file__).parent / "src/TMessagesProj/src/main/res"
ART = Path(sys.argv[1])
RIGHT = ("M398,128C408.5,128 415,138.8 410.3,148.2L296.5,375.8C279.8,409.2 232.2,409.2 215.5,375.8L201.2,347.2"
         "C196.6,338 196.8,327.1 201.7,318L292.4,149.5C299.4,136.3 313,128 328,128Z")
LEFT = ("M114,128C103.5,128 97,138.8 101.7,148.2L215.5,375.8C223.8,392.5 239.9,400.85 256,400.85C264,400.85 271.3,398.8 277.8,395"
        "L219.2,149.5C212.3,136.3 198.6,128 183.7,128Z")
HEAD = ('<?xml version="1.0" encoding="utf-8"?>\n<vector xmlns:android="http://schemas.android.com/apk/res/android"\n'
        '    xmlns:aapt="http://schemas.android.com/aapt"\n    android:width="{0}dp"\n    android:height="{0}dp"\n'
        '    android:viewportWidth="{1}"\n    android:viewportHeight="{1}">\n')


def gradient(x1, y1, x2, y2, *stops):
    items = "".join(f'                <item android:offset="{o}" android:color="{c}"/>\n' for o, c in stops)
    return ('        <aapt:attr name="android:fillColor">\n            <gradient android:type="linear"\n'
            f'                android:startX="{x1}" android:startY="{y1}" android:endX="{x2}" android:endY="{y2}">\n{items}'
            "            </gradient>\n        </aapt:attr>\n")


def group(size, scale, body):
    # The logo is drawn on a 512 field, its middle is a little below the middle of the field.
    shift = size / 2 - 256 * scale
    return (f'  <group android:scaleX="{scale}" android:scaleY="{scale}" android:translateX="{shift:.3f}" '
            f'android:translateY="{shift - 8 * scale:.3f}">\n{body}  </group>\n')


def save(path, text):
    (RES / path).write_text(text, "utf-8", newline="\n")
    print(path)


save("drawable-v24/ic_launcher_background.xml", HEAD.format(108, 108)
     + '    <path android:pathData="M0,0h108v108h-108z">\n'
     + gradient(15, 5, 93, 103, (0, "#FF8B6CFF"), (0.55, "#FF5B3DF0"), (1, "#FF34209E")) + "    </path>\n</vector>\n")
save("drawable/ic_launcher_foreground.xml", HEAD.format(108, 108) + group(108, 0.155,
     f'    <path android:pathData="{RIGHT}">\n' + gradient(396, 128, 236, 392, (0, "#C8FFFFFF"), (1, "#80C9BAFF")) + "    </path>\n"
     f'    <path android:pathData="{LEFT}">\n' + gradient(118, 138, 270, 392, (0, "#FFFFFFFF"), (1, "#FFE4DCFF")) + "    </path>\n") + "</vector>\n")


def plain(size, field, scale):
    return HEAD.format(size, field) + group(field, scale, f'    <path android:pathData="{RIGHT}" android:fillColor="#99FFFFFF"/>\n'
                                            f'    <path android:pathData="{LEFT}" android:fillColor="#FFFFFFFF"/>\n') + "</vector>\n"


save("drawable/veil_monochrome.xml", plain(108, 108, 0.155))
save("drawable/mg_settings.xml", plain(24, 24, 0.062))
for name in ("ic_launcher", "ic_launcher_round"):
    file = RES / f"mipmap-anydpi-v26/{name}.xml"
    data = file.read_text("utf-8")
    new = data.replace('<monochrome android:drawable="@drawable/ic_launcher_foreground"/>', '<monochrome android:drawable="@drawable/veil_monochrome"/>')
    assert "veil_monochrome" in new, name
    file.write_text(new, "utf-8", newline="\n")

square, circle, mark = (Image.open(ART / f"{n}.png").convert("RGBA") for n in ("square", "round", "mark"))
mark = mark.crop(mark.getbbox())


def fit(size, share):
    field = Image.new("RGBA", size, (0, 0, 0, 0))
    k = share * min(size[0] / mark.width, size[1] / mark.height)
    small = mark.resize((max(1, round(mark.width * k)), max(1, round(mark.height * k))), Image.LANCZOS)
    field.alpha_composite(small, ((size[0] - small.width) // 2, (size[1] - small.height) // 2))
    return field


for folder in sorted(RES.glob("mipmap-*dpi")):
    for name, art in (("ic_launcher", square), ("ic_launcher_round", circle)):
        file = folder / f"{name}.png"
        if file.exists():
            with Image.open(file) as old:
                size = old.size
            art.resize(size, Image.LANCZOS).save(file)
for name, share in (("notification", 0.86), ("intro_tg_plane", 0.72)):
    for file in sorted(RES.glob(f"drawable-*/{name}.webp")):
        with Image.open(file) as old:
            size = old.size
        fit(size, share).save(file, lossless=True)
        print(file.parent.name, name, size)
