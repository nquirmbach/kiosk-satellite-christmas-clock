import subprocess
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SDK = ROOT / ".ks-sdk"
REVISION = "0c60d5fd3828d70b85b074fb0848c23528b01f57"
REPOSITORY = "https://github.com/jxlarrea/kiosk-satellite-plugins.git"


def ensure_sdk():
    if not SDK.exists():
        subprocess.run(["git", "init", "--quiet", SDK], check=True)
        subprocess.run(["git", "-C", SDK, "fetch", "--depth=1", REPOSITORY, REVISION], check=True)
        subprocess.run(["git", "-C", SDK, "checkout", "--quiet", "--detach", REVISION], check=True)
    head = subprocess.check_output(["git", "-C", SDK, "rev-parse", "HEAD"], text=True).strip()
    if head != REVISION:
        raise SystemExit(f"Expected Kiosk Satellite SDK checkout at {REVISION}, found {head}")


if __name__ == "__main__":
    ensure_sdk()
