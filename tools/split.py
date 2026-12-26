# Cuts the universal APK into one per architecture, aligns, signs and checks them all.
# Usage: python split.py <universal.apk> <out folder> <version>
import copy
import os
import subprocess
import sys
import zipfile
from pathlib import Path

ROOT = Path(__file__).parent
DEV = ROOT.parent
source, out, version = Path(sys.argv[1]), Path(sys.argv[2]), sys.argv[3]
ABIS = ["arm64-v8a", "armeabi-v7a", "x86_64", "x86"]
tools = sorted((DEV / "sdk/build-tools").iterdir(), key=lambda p: [int(x) if x.isdigit() else 0 for x in p.name.replace("-", ".").split(".")])[-1]
env = os.environ | {"JAVA_HOME": str(DEV / "jdk21")}
password = (ROOT / "signing.txt").read_text().strip()
out.mkdir(parents=True, exist_ok=True)


def run(*command):
    # The password goes through the input, never through the command line.
    result = subprocess.run([str(x) for x in command], input=f"{password}\n{password}\n", capture_output=True, text=True, env=env)
    if result.returncode:
        raise SystemExit(result.stdout + result.stderr)
    return result.stdout


def signature(name):
    name = name.upper()
    return name.startswith("META-INF/") and name.count("/") == 1 and (name.endswith((".SF", ".RSA", ".DSA", ".EC")) or name == "META-INF/MANIFEST.MF")


with zipfile.ZipFile(source) as apk:
    libs = {abi: sorted(n.rsplit("/", 1)[1] for n in apk.namelist() if n.startswith(f"lib/{abi}/")) for abi in ABIS}
    print(libs)
    assert all(libs[abi] == libs["arm64-v8a"] and libs[abi] for abi in ABIS), "the architectures have different libraries"
    for abi in ABIS + ["universal"]:
        raw, target = out / f"{abi}.tmp", out / f"Veilgram-{version}-{abi}.apk"
        with zipfile.ZipFile(raw, "w") as part:
            for item in apk.infolist():
                if signature(item.filename) or abi != "universal" and item.filename.startswith("lib/") and not item.filename.startswith(f"lib/{abi}/"):
                    continue
                part.writestr(copy.copy(item), apk.read(item), compress_type=item.compress_type, compresslevel=9)
        run(tools / "zipalign.exe", "-f", "-P", "16", "4", raw, target)
        raw.unlink()
        run(DEV / "jdk21/bin/java.exe", "-jar", tools / "lib/apksigner.jar", "sign", "--ks", ROOT / "release.jks",
            "--ks-key-alias", "veilgram", "--ks-pass", "stdin", "--key-pass", "stdin", "--v4-signing-enabled", "false", target)
        run(DEV / "jdk21/bin/java.exe", "-jar", tools / "lib/apksigner.jar", "verify", "--min-sdk-version", "24", target)
        info = run(tools / "aapt2.exe", "dump", "badging", target)
        print(target.name, round(target.stat().st_size / 1e6, 1), "MB |", info.splitlines()[0], "|",
              next((line for line in info.splitlines() if line.startswith("native-code")), "no native code"))
