#!/usr/bin/env python3
"""Pulihkan kunci milik pemilik repo; tidak membuat kunci pengganti di runner."""
import base64
import os
from pathlib import Path
import shutil
import subprocess
import sys

REQUIRED = (
    "ANDROID_KEYSTORE_BASE64",
    "ANDROID_KEYSTORE_PASSWORD",
    "ANDROID_KEY_ALIAS",
    "ANDROID_KEY_PASSWORD",
)


def property_value(value):
    """Format ASCII yang dapat dibaca java.util.Properties, termasuk Unicode."""
    result = []
    for character in value:
        code = ord(character)
        if code < 32 or code > 126:
            encoded = character.encode("utf-16-be")
            for offset in range(0, len(encoded), 2):
                result.append("\\u" + encoded[offset:offset + 2].hex())
        elif character in "\\:=#! ":
            result.append("\\" + character)
        else:
            result.append(character)
    return "".join(result)


def main():
    missing = [name for name in REQUIRED if not os.environ.get(name)]
    if missing:
        raise ValueError("Secrets belum lengkap: " + ", ".join(missing)
                         + ". Jalankan scripts/Enable-APK-Automation.ps1 di laptop.")
    data = base64.b64decode(os.environ["ANDROID_KEYSTORE_BASE64"], validate=True)
    if not data:
        raise ValueError("Keystore kosong; pulihkan kunci yang sudah dipakai.")
    keytool = shutil.which("keytool")
    if not keytool:
        raise ValueError("keytool tidak ditemukan. Siapkan JDK 17 terlebih dahulu.")
    directory = Path(os.environ["RUNNER_TEMP"]) / "nusmatika-signing"
    directory.mkdir(mode=0o700, parents=True, exist_ok=True)
    os.chmod(directory, 0o700)
    keystore = directory / "app.keystore"
    keystore.write_bytes(data)
    os.chmod(keystore, 0o600)
    result = subprocess.run([
        keytool, "-list", "-keystore", str(keystore),
        "-storepass:env", "ANDROID_KEYSTORE_PASSWORD",
        "-alias", os.environ["ANDROID_KEY_ALIAS"],
    ], capture_output=True, check=False)
    if result.returncode:
        raise ValueError("Keystore, password atau alias tidak cocok. Rilis dihentikan.")
    properties = {
        "storeFile": keystore.resolve().as_posix(),
        "storePassword": os.environ["ANDROID_KEYSTORE_PASSWORD"],
        "keyAlias": os.environ["ANDROID_KEY_ALIAS"],
        "keyPassword": os.environ["ANDROID_KEY_PASSWORD"],
    }
    path = Path(__file__).resolve().parent.parent / "signing.properties"
    path.write_text("".join(name + "=" + property_value(value) + "\n"
                            for name, value in properties.items()), encoding="ascii")
    os.chmod(path, 0o600)
    print("Kunci tetap siap dipakai. Password dan isi keystore tidak ditampilkan.")


if __name__ == "__main__":
    try:
        main()
    except (ValueError, OSError, KeyError) as error:
        print(str(error), file=sys.stderr)
        sys.exit(1)
