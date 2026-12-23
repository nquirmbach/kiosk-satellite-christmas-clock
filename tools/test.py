import json
import subprocess

from sdk import ROOT, ensure_sdk


if __name__ == "__main__":
    manifest = json.loads((ROOT / "kiosk-satellite-plugin.json").read_bytes())
    if manifest["capabilities"] != ["screensaver"]:
        raise SystemExit("Unexpected plugin capabilities")
    for key in ("showDate", "stacked"):
        if not any(s["key"] == key and s["default"] is False for s in manifest["settings"]):
            raise SystemExit(f"{key} must be opt-in")
    ensure_sdk()
    subprocess.run(["mvn", "-B", "-ntp", "test"], cwd=ROOT, check=True)
