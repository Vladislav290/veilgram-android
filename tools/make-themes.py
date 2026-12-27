# Builds the Veilgram themes for Android out of the two Material You ones.
# Those name system colours, here the same names get fixed tones, so the themes work on any Android.
# Usage: python make-themes.py
import math
import re
from pathlib import Path

ASSETS = Path(__file__).parent / "src/TMessagesProj/src/main/assets"
TONES = {0: 100, 10: 99, 50: 95, 100: 90, 200: 80, 300: 70, 400: 60, 500: 50, 600: 40, 700: 30, 800: 20, 900: 10, 1000: 0}


def colour(tone, chroma, hue):
    """OKLCH with a CIE tone. The chroma goes down until the colour fits sRGB."""
    if tone in (0, 100):
        return "#ff000000" if tone == 0 else "#ffffffff"
    light = (tone + 16) / 116
    while True:
        a, b = chroma * math.cos(math.radians(hue)), chroma * math.sin(math.radians(hue))
        l = (light + 0.3963377774 * a + 0.2158037573 * b) ** 3
        m = (light - 0.1055613458 * a - 0.0638541728 * b) ** 3
        s = (light - 0.0894841775 * a - 1.2914855480 * b) ** 3
        rgb = (4.0767416621 * l - 3.3077115913 * m + 0.2309699292 * s,
               -1.2684380046 * l + 2.6097574011 * m - 0.3413193965 * s,
               -0.0041960863 * l - 0.7034186147 * m + 1.7076147010 * s)
        if all(-0.0005 <= x <= 1.0005 for x in rgb) or chroma < 0.0005:
            break
        chroma *= 0.94
    out = "#ff"
    for x in rgb:
        x = min(1, max(0, x))
        out += f"{round(255 * (12.92 * x if x <= 0.0031308 else 1.055 * x ** (1 / 2.4) - 0.055)):02x}"
    return out


def palette(hue, accent, second, third_hue, third, neutral):
    out = {"monetRedDark": "#ffff8a8f", "monetRedLight": "#ffc4314b", "monetRedCall": "#ffe5484d", "monetGreenCall": "#ff2fa866"}
    for name, tone in TONES.items():
        out[f"a1_{name}"] = colour(tone, accent, hue)
        out[f"a2_{name}"] = colour(tone, second, hue)
        out[f"a3_{name}"] = colour(tone, third, third_hue)
        out[f"n1_{name}"] = colour(tone, neutral, hue)
        out[f"n2_{name}"] = colour(tone, neutral * 1.4, hue)
    return out


# Material You paints own messages light on a dark theme. Here they are dark and saturated.
OWN = {"n1_900": "a1_50", "n1_800": "n1_0", "n1_1000": "n1_0", "a1_100": "a1_700", "a1_200": "a1_700", "a1_600": "a1_100",
       "n1_400": "a1_300", "n1_500": "a1_200", "a3_500": "a3_50", "a2_500": "a2_200", "n2_600": "a1_300", "n2_400": "a1_500"}
EXACT = {"chat_outBubble": "a1_600", "chat_outBubbleGradient": "a1_600", "chat_outLoader": "a1_100",
         "chat_outLoaderSelected": "a1_100", "chat_outFileBackground": "a1_100"}

LIGHT = {"chat_messageLinkOut": "a3_100", "chat_outSentCheck": "a1_100", "chat_outSentCheckRead": "a1_100", "chat_messageLinkIn": "a3_600"}


def luminance(value):
    r, g, b = (int(value[i:i + 2], 16) / 255 for i in (3, 5, 7))
    r, g, b = (x / 12.92 if x <= 0.04045 else ((x + 0.055) / 1.055) ** 2.4 for x in (r, g, b))
    return 0.2126 * r + 0.7152 * g + 0.0722 * b


def contrast(one, two):
    one, two = sorted((luminance(one), luminance(two)))
    return (two + 0.05) / (one + 0.05)


PAIRS = [("chat_messageTextOut", "chat_outBubble"), ("chat_outTimeText", "chat_outBubble"), ("chat_messageLinkOut", "chat_outBubble"),
         ("chat_outSentCheck", "chat_outBubble"), ("chat_outMediaIcon", "chat_outLoader"), ("chat_messageTextIn", "chat_inBubble"),
         ("chat_messageLinkIn", "chat_inBubble"), ("chat_inTimeText", "chat_inBubble"), ("chats_name", "windowBackgroundWhite"),
         ("chats_message", "windowBackgroundWhite"), ("windowBackgroundWhiteBlackText", "windowBackgroundWhite"),
         ("actionBarDefaultTitle", "actionBarDefault")]


def make(name, base, colours, dark, fixed=()):
    colours = colours | dict(fixed)
    values, lines = {}, []
    for line in (ASSETS / base).read_text("utf-8").splitlines():
        key, sep, value = line.partition("=")
        value = value.strip()
        if sep:
            if dark and re.match(r"chat_(out|messageTextOut|messageLinkOut)", key):
                value = EXACT.get(key, OWN.get(value, value))
            if not dark:
                value = LIGHT.get(key, value)
            if re.match(r"([an]\d_|monet)", value):
                value = colours[value]
            values[key] = value
            line = f"{key}={value}"
        lines.append(line)
    if name in FLOW:
        names = ("chat_wallpaper", "chat_wallpaper_gradient_to", "key_chat_wallpaper_gradient_to2", "key_chat_wallpaper_gradient_to3")
        lines = [line for line in lines if line.partition("=")[0] not in names]
        lines += [f"{key}={value}" for key, value in zip(names, FLOW[name])]
    (ASSETS / f"{name}.attheme").write_text("\n".join(lines) + "\n", "utf-8", newline="\n")
    print(name, values["windowBackgroundWhite"], values["chat_inBubble"], values["chat_outBubble"], values["chat_outBubbleGradient3"])
    for front, back in PAIRS:
        if front in values and back in values and values[front][0] == values[back][0] == "#":
            ratio = contrast(values[front], values[back])
            if ratio < 4.5:
                print(f"  low contrast {ratio:.1f}: {front} on {back}")


# AMOLED is not here: its background stays black.
FLOW = {
    "veil_lavender": ("#ffe9e0ff", "#fff9efff", "#ffdfe6ff", "#ffffeaf3"),
    "veil_violet": ("#ff1a1430", "#ff2a1d4f", "#ff15152c", "#ff34204a"),
    "veil_midnight": ("#ff0c1626", "#ff12304f", "#ff0b1c33", "#ff123a4d"),
    "veil_sunset": ("#ff24131a", "#ff4a2030", "#ff2a1712", "#ff50301f"),
}
VIOLET = palette(292, 0.19, 0.05, 340, 0.12, 0.022)
make("veil_lavender", "monet_light.attheme", VIOLET, False, {"n1_50": "#fffaf7ff", "a2_50": "#ffeee8fb"}.items())
make("veil_violet", "monet_dark.attheme", VIOLET, True)
make("veil_amoled", "monet_dark.attheme", VIOLET, True, {"n1_900": "#ff000000", "n2_800": "#ff17141f", "n1_800": "#ff121018"}.items())
make("veil_midnight", "monet_dark.attheme", palette(255, 0.15, 0.045, 200, 0.10, 0.028), True)
make("veil_sunset", "monet_dark.attheme", palette(22, 0.16, 0.05, 70, 0.11, 0.02), True)
