# Moves the tree in src from one upstream tag to another, keeping the fork's edits.
# Files we never touched are replaced, in the edited ones only the upstream changes are applied.
# Nothing is written unless every file merges. Usage: python update-base.py <old tag> <new tag> [--write]
import difflib
import hashlib
import json
import sys
import urllib.parse
import urllib.request
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

REPO = "Mercurygram/Mercurygram"
SRC = Path(__file__).parent / "src"
old, new = sys.argv[1:3]


def get(url):
    for attempt in range(3):
        try:
            with urllib.request.urlopen(urllib.request.Request(url, headers={"User-Agent": "update-base"}), timeout=20) as r:
                return r.read()
        except OSError:
            if attempt == 2:
                raise


def tree(tag):
    data = json.loads(get(f"https://api.github.com/repos/{REPO}/git/trees/{tag}?recursive=1"))
    assert not data["truncated"]
    return {x["path"]: x["sha"] for x in data["tree"] if x["type"] == "blob"}


def raw(tag, path):
    return get(f"https://raw.githubusercontent.com/{REPO}/{tag}/{urllib.parse.quote(path)}")


def blob(data):
    return hashlib.sha1(b"blob %d\0" % len(data) + data).hexdigest()


def find(lines, part):
    return [i for i in range(len(lines) - len(part) + 1) if lines[i:i + len(part)] == part]


def merge(path, base, theirs, ours):
    crlf = b"\r\n" in ours
    base, theirs, ours = (x.decode("utf-8").replace("\r\n", "\n").split("\n") for x in (base, theirs, ours))
    groups = list(difflib.SequenceMatcher(None, base, theirs, autojunk=False).get_grouped_opcodes(0))
    for group in reversed(groups):
        i1, i2, j1, j2 = group[0][1], group[-1][2], group[0][3], group[-1][4]
        # The smallest context that makes the place unique.
        for context in range(1, 40):
            top, bottom = max(0, i1 - context), min(len(base), i2 + context)
            places = find(ours, base[top:bottom])
            if len(places) == 1:
                at = places[0]
                ours[at:at + bottom - top] = base[top:i1] + theirs[j1:j2] + base[i2:bottom]
                break
            if not places:
                raise SystemExit(f"conflict in {path}, line {i1 + 1} of {old}")
        else:
            raise SystemExit(f"no unique place in {path}, line {i1 + 1} of {old}")
    print("merged", path, len(groups), "changes")
    return ("\r\n" if crlf else "\n").join(ours).encode("utf-8")


with ThreadPoolExecutor(8) as pool:
    a, b = pool.map(tree, (old, new))
    changed = sorted(p for p in a.keys() | b.keys() if a.get(p) != b.get(p))
    theirs = dict(zip(changed, pool.map(lambda p: raw(new, p) if p in b else None, changed)))
result = {}
for path in changed:
    file = SRC / path
    ours = file.read_bytes() if file.exists() else None
    if path not in b:
        print("removed upstream, left here:", path)
        continue
    assert blob(theirs[path]) == b[path], path
    if ours is None and path in a:
        print("not in this tree, skipped:", path)
    elif ours is None or blob(ours) == a[path]:
        result[path] = theirs[path]
    elif blob(ours) != b[path]:
        result[path] = merge(path, raw(old, path), theirs[path], ours)
print(len(changed), "changed upstream,", len(result), "to write")
if "--write" in sys.argv:
    for path, data in result.items():
        (SRC / path).parent.mkdir(parents=True, exist_ok=True)
        (SRC / path).write_bytes(data)
    print("written")
