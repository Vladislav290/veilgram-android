# Collects the public repository in repo: README.md, tools and the files of src that differ from the upstream tag.
# Usage: python make-repo.py <upstream tag>
import hashlib
import json
import re
import shutil
import sys
import urllib.request
from pathlib import Path

ROOT = Path(__file__).parent
SRC, OUT = ROOT / "src", ROOT / "repo"
SKIP_DIRS = {"build", "buildout", ".gradle", ".cxx", ".idea", ".kotlin", "jniLibs", ".git"}
SKIP_FILES = re.compile(r"API_KEYS|FORK\.md|local\.properties|\.env|hs_err.*|.*\.(log|jks|keystore|apk|so|bak|orig)", re.I)
# private.txt is a list of words that must never get out. It stays on the computer.
WORDS = [re.escape(x.strip().encode()) for x in (ROOT / "private.txt").read_text("utf-8").splitlines() if x.strip()]
PRIVATE = re.compile(b"|".join(WORDS + [rb"C:\\+Users\\+|RELEASE_STORE_PASSWORD=(?!android\b)\S|APP_HASH\s*=\s*[\"']?[0-9a-f]{32}"]))

url = f"https://api.github.com/repos/Mercurygram/Mercurygram/git/trees/{sys.argv[1]}?recursive=1"
with urllib.request.urlopen(urllib.request.Request(url, headers={"User-Agent": "make-repo"}), timeout=30) as r:
    tree = json.load(r)
assert not tree["truncated"]
upstream = {x["path"]: x["sha"] for x in tree["tree"] if x["type"] == "blob"}


def blob(data):
    return hashlib.sha1(b"blob %d\0" % len(data) + data).hexdigest()


def walk(folder):
    for item in folder.iterdir():
        if item.is_dir():
            if item.name not in SKIP_DIRS:
                yield from walk(item)
        elif not SKIP_FILES.fullmatch(item.name):
            yield item


# Other projects inside the tree, unchanged.
modules = tuple(x + "/" for x in re.findall(r"path\s*=\s*(\S+)", (SRC / ".gitmodules").read_text()))
changed, private = [], []
for file in walk(SRC):
    path = file.relative_to(SRC).as_posix()
    if path.startswith(modules) or "/assets/tor/" in path:  # copied from the plugin module, see README
        continue
    data = file.read_bytes()
    # The tree may have Windows line ends, that is not a change.
    if upstream.get(path) in (blob(data), blob(data.replace(b"\r\n", b"\n"))):
        continue
    if PRIVATE.search(data):
        private.append(path)
    changed.append((path, data))
if private:
    raise SystemExit("private data in:\n" + "\n".join(private))

for name in ("changes", "tools"):
    shutil.rmtree(OUT / name, ignore_errors=True)
for path, data in changed:
    target = OUT / "changes" / path
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_bytes(data)
(OUT / "tools").mkdir(parents=True)
for name in ("patch-veil.py", "patch-ui.py", "patch-m3.py", "patch-hub.py", "make-icons.py", "render-logo.ps1", "make-themes.py", "make-fonts.py", "langs.py", "split.py", "update-base.py", "make-repo.py"):
    shutil.copy(ROOT / name, OUT / "tools" / name)
shutil.copytree(ROOT / "shots", OUT / "tools/shots")
shutil.copy(SRC / "LICENSE", OUT / "LICENSE")
print(len(changed), "files,", sum(len(d) for _, d in changed) // 1024, "KB")
print("\n".join(p for p, _ in changed if p not in upstream and not p.endswith(".java"))[:3000])
