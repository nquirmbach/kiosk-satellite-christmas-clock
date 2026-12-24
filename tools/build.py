import hashlib
import io
import json
import struct
import subprocess
import sys
import zipfile

from sdk import ROOT, SDK, ensure_sdk


def defined_classes(dex):
    def uint(offset):
        return struct.unpack_from("<I", dex, offset)[0]

    strings, types = uint(60), uint(68)
    count, definitions = uint(96), uint(100)
    for i in range(count):
        type_index = uint(definitions + i * 32)
        string_index = uint(types + type_index * 4)
        offset = uint(strings + string_index * 4)
        while dex[offset] & 0x80:
            offset += 1
        yield dex[offset + 1:dex.index(b"\0", offset + 1)]


def verify():
    dist = ROOT / "dist"
    manifest_bytes = (dist / "kiosk-satellite-plugin.json").read_bytes()
    manifest = json.loads(manifest_bytes)
    package = dist / f"{manifest['id']}-{manifest['version']}.zip"
    checksum = hashlib.sha256(package.read_bytes()).hexdigest()
    if package.with_suffix(".zip.sha256").read_text().strip() != f"{checksum}  {package.name}":
        raise SystemExit("Incorrect release checksum")
    with zipfile.ZipFile(package) as archive:
        if sorted(archive.namelist()) != ["LICENSE", "assets/icon.png", "kiosk-satellite-plugin.json", "plugin.jar"]:
            raise SystemExit("Unexpected package contents")
        if manifest.get("icon") != "icon.png":
            raise SystemExit("Manifest must reference icon.png")
        icon = archive.read("assets/icon.png")
        if (len(icon) > 256 * 1024 or not icon.startswith(b"\x89PNG\r\n\x1a\n\x00\x00\x00\rIHDR")
                or icon[16:24] != struct.pack(">II", 256, 256)):
            raise SystemExit("Expected a 256 x 256 PNG icon of at most 256 KiB")
        if archive.read("kiosk-satellite-plugin.json") != manifest_bytes:
            raise SystemExit("Release and packaged manifests differ")
        if max(package.stat().st_size, sum(f.file_size for f in archive.infolist())) > 4 * 1024 * 1024:
            raise SystemExit("Package exceeds 4 MiB")
        with zipfile.ZipFile(io.BytesIO(archive.read("plugin.jar"))) as jar:
            if jar.namelist() != ["classes.dex"]:
                raise SystemExit("Expected a single DEX file")
            classes = set(defined_classes(jar.read("classes.dex")))
            entry = "L" + manifest["entryClass"].replace(".", "/") + ";"
            if entry.encode() not in classes:
                raise SystemExit("Missing plugin entry class")
            if any(name.startswith(b"Lme/jxl/kiosk/") for name in classes):
                raise SystemExit("Kiosk Satellite SDK classes must not be bundled")


if __name__ == "__main__":
    ensure_sdk()
    subprocess.run([sys.executable, SDK / "tools/build.py", ROOT, *sys.argv[1:]], check=True)
    verify()
