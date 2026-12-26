# The fork's own texts in other languages. In the code every text is str("Russian", "English"),
# assets/veil_lang/<code>.json has the rest, keyed by the English one.
# Usage: python langs.py          what is there and what is missing
#        python langs.py --list   the English texts, one per line
import json
import re
import sys
from pathlib import Path

MAIN = Path(__file__).parent / "src/TMessagesProj/src/main"
CODES = ("uk", "be", "de", "es", "fr")
LITERAL = r'"((?:[^"\\]|\\.)*)"'
PAIR = re.compile(rf"\bstr\(\s*{LITERAL}\s*,\s*{LITERAL}\s*\)", re.S)

pairs = {}
for file in sorted((MAIN / "java/it/belloworld/mercurygram").rglob("*")):
    if file.suffix in (".java", ".kt"):
        for ru, en in PAIR.findall(file.read_text("utf-8")):
            pairs[json.loads(f'"{en}"')] = json.loads(f'"{ru}"')
# The names of the themes are arguments of an enum.
themes = (MAIN / "java/it/belloworld/mercurygram/MgThemes.java").read_text("utf-8")
for ru, en in re.findall(r'\("veil_\w+", \w+, "([^"]+)", "([^"]+)"', themes):
    pairs[en] = ru

if "--list" in sys.argv:
    print("\n".join(pairs))
    raise SystemExit
bad = 0
for code in CODES:
    file = MAIN / f"assets/veil_lang/{code}.json"
    have = json.loads(file.read_text("utf-8")) if file.exists() else {}
    missing = [en for en in pairs if not have.get(en)]
    extra = [en for en in have if en not in pairs]
    # Placeholders have to survive the translation.
    broken = [en for en in have if en in pairs and sorted(re.findall(r"%\d?\$?[sd]", en)) != sorted(re.findall(r"%\d?\$?[sd]", have[en]))]
    print(code, len(have), "texts, missing", len(missing), "extra", len(extra), "broken", len(broken))
    for en in (missing + extra + broken)[:12]:
        print("   ", en[:100])
    bad += len(missing) + len(broken)
raise SystemExit(bool(bad))
