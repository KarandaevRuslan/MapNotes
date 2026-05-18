#!/usr/bin/env python3
# -*- coding: utf-8 -*-

import os
import sys
import shutil
import subprocess
from pathlib import Path


# =========================================================
# CONFIG
# This script should be placed in the Gradle project root.
# Example:
#
# proj/
#   android_sign_cli.py
#   settings.gradle
#   build.gradle
#   gradlew.bat
#   app/
# =========================================================

PROJECT_ROOT = Path(__file__).resolve().parent

# ---------------------------------------------------------
# Explicit tool paths
# Change these paths for your machine.
# ---------------------------------------------------------

GRADLEW = PROJECT_ROOT / "gradlew.bat"

ZIPALIGN = Path(
    r"C:\Users\secre\AppData\Local\Android\Sdk\build-tools\36.0.0\zipalign.exe"
)

APKSIGNER = Path(
    r"C:\Users\secre\AppData\Local\Android\Sdk\build-tools\36.0.0\apksigner.bat"
)

KEYTOOL = "keytool"

# ---------------------------------------------------------
# Gradle build config
# ---------------------------------------------------------

GRADLE_TASK = ":app:assembleUnsignedRelease"

RUN_CLEAN_BEFORE_BUILD = False

# If empty, the script will try to find the newest APK after Gradle build.
# Example:
# INPUT_APK_TO_SIGN = PROJECT_ROOT / "app/build/outputs/apk/release/app-release-unsigned.apk"
INPUT_APK_TO_SIGN = PROJECT_ROOT / "app" / "build" / "outputs" / "apk" / "unsignedRelease" / "app-unsignedRelease-unsigned.apk"

APK_SEARCH_DIRS = [
    PROJECT_ROOT / "app" / "build" / "outputs" / "apk",
    PROJECT_ROOT / "build" / "outputs" / "apk",
]

# ---------------------------------------------------------
# Output config
# ---------------------------------------------------------

OUTPUT_DIR = PROJECT_ROOT / "build_out"
OLD_KEYS_DIR = OUTPUT_DIR / "old_keys"

ALIGNED_APK_NAME = "app-aligned.apk"
SIGNED_APK_NAME = "app-signed.apk"

# ---------------------------------------------------------
# Keystore config
# ---------------------------------------------------------

KEYSTORE_FILE = OUTPUT_DIR / "release.keystore"

KEY_ALIAS = "proj_release"
KEYSTORE_PASS = "mAvJTuXutGsjM5jLJ7vir3*a"
KEY_PASS = "mAvJTuXutGsjM5jLJ7vir3*a"

KEY_DNAME = "CN=Proj Release,O=Ruslan Karandaev,OU=Android,C=US"

KEY_ALG = "RSA"
KEY_SIZE = 2048
KEY_VALIDITY = 10000

# If True, existing keystore is moved to old_keys before creating a new one.
# It is never overwritten.
BACKUP_EXISTING_KEYSTORE_ON_GENERATE = True

# ---------------------------------------------------------
# Signing config
# ---------------------------------------------------------

DO_VERIFY_AFTER_SIGN = True


# =========================================================
# HELPERS
# =========================================================

def is_windows():
    return os.name == "nt"


def print_header(title):
    print()
    print("=" * 60)
    print(title)
    print("=" * 60)


def ensure_dirs():
    OUTPUT_DIR.mkdir(parents=True, exist_ok=True)
    OLD_KEYS_DIR.mkdir(parents=True, exist_ok=True)


def resolve_tool(tool):
    """
    Resolves either a full path or a command from PATH.
    """
    if isinstance(tool, Path):
        if tool.exists():
            return str(tool)
        return None

    tool_path = Path(str(tool))
    if tool_path.exists():
        return str(tool_path)

    found = shutil.which(str(tool))
    if found:
        return found

    return None


def require_tool(tool, name):
    resolved = resolve_tool(tool)

    if not resolved:
        raise RuntimeError(
            f"{name} was not found: {tool}\n"
            f"Set the correct path in the config section."
        )

    return resolved


def run_command(command, cwd=None):
    printable = " ".join(
        f'"{str(x)}"' if " " in str(x) else str(x)
        for x in command
    )

    print(f"> {printable}")

    first = str(command[0]).lower()
    use_shell = is_windows() and (
        first.endswith(".bat") or first.endswith(".cmd")
    )

    if use_shell:
        command_line = subprocess.list2cmdline([str(x) for x in command])
        result = subprocess.run(
            command_line,
            cwd=str(cwd) if cwd else None,
            shell=True,
        )
    else:
        result = subprocess.run(
            [str(x) for x in command],
            cwd=str(cwd) if cwd else None,
            shell=False,
        )

    if result.returncode != 0:
        raise RuntimeError(
            f"Command failed with exit code: {result.returncode}")


def make_non_conflicting_path(directory, filename):
    """
    Returns a path that does not exist.

    Example:
      release.keystore
      release_1.keystore
      release_2.keystore
      release_123.keystore
    """
    original = Path(filename)
    stem = original.stem
    suffix = original.suffix

    candidate = directory / original.name

    if not candidate.exists():
        return candidate

    counter = 1

    while True:
        candidate = directory / f"{stem}_{counter}{suffix}"

        if not candidate.exists():
            return candidate

        counter += 1


def backup_existing_keystore():
    """
    Moves existing keystore to old_keys without overwriting anything.
    """
    if not KEYSTORE_FILE.exists():
        return None

    ensure_dirs()

    backup_path = make_non_conflicting_path(
        OLD_KEYS_DIR,
        KEYSTORE_FILE.name,
    )

    print(f"Existing keystore found: {KEYSTORE_FILE}")
    print(f"Moving old keystore to: {backup_path}")

    shutil.move(str(KEYSTORE_FILE), str(backup_path))

    return backup_path


# =========================================================
# TOOL CHECKS
# =========================================================

def check_tools():
    print_header("Checking tools")

    gradlew = require_tool(GRADLEW, "Gradle wrapper")
    zipalign = require_tool(ZIPALIGN, "zipalign")
    apksigner = require_tool(APKSIGNER, "apksigner")
    keytool = require_tool(KEYTOOL, "keytool")

    print(f"[OK] Gradle wrapper: {gradlew}")
    print(f"[OK] zipalign      : {zipalign}")
    print(f"[OK] apksigner     : {apksigner}")
    print(f"[OK] keytool       : {keytool}")


# =========================================================
# KEYSTORE GENERATION
# =========================================================

def generate_keystore():
    """
    Generates a new keystore.

    If a keystore already exists, it is moved to:
      build_out/old_keys/

    Existing backups are never overwritten.
    Conflicts are resolved by suffix:
      release.keystore
      release_1.keystore
      release_2.keystore
    """
    print_header("Generating keystore")

    ensure_dirs()

    keytool = require_tool(KEYTOOL, "keytool")

    if KEYSTORE_FILE.exists():
        if BACKUP_EXISTING_KEYSTORE_ON_GENERATE:
            backup_existing_keystore()
        else:
            raise RuntimeError(
                f"Keystore already exists: {KEYSTORE_FILE}\n"
                f"Set BACKUP_EXISTING_KEYSTORE_ON_GENERATE = True to move it to old_keys."
            )

    command = [
        keytool,
        "-genkeypair",
        "-v",
        "-keystore", str(KEYSTORE_FILE),
        "-storepass", KEYSTORE_PASS,
        "-alias", KEY_ALIAS,
        "-keypass", KEY_PASS,
        "-keyalg", KEY_ALG,
        "-keysize", str(KEY_SIZE),
        "-validity", str(KEY_VALIDITY),
        "-dname", KEY_DNAME,
    ]

    run_command(command, cwd=PROJECT_ROOT)

    if not KEYSTORE_FILE.exists():
        raise RuntimeError(f"Keystore was not created: {KEYSTORE_FILE}")

    print()
    print("[DONE] Keystore generated successfully.")
    print(f"Keystore: {KEYSTORE_FILE}")


# =========================================================
# GRADLE BUILD
# =========================================================

def build_gradle_apk():
    print_header("Building APK with Gradle")

    gradlew = require_tool(GRADLEW, "Gradle wrapper")

    if RUN_CLEAN_BEFORE_BUILD:
        run_command([gradlew, "clean"], cwd=PROJECT_ROOT)

    run_command([gradlew, GRADLE_TASK], cwd=PROJECT_ROOT)

    apk = find_built_apk()

    print()
    print("[DONE] APK build finished.")
    print(f"APK: {apk}")

    return apk


def find_built_apk():
    if INPUT_APK_TO_SIGN:
        apk = Path(INPUT_APK_TO_SIGN)

        if not apk.is_absolute():
            apk = PROJECT_ROOT / apk

        if not apk.exists():
            raise RuntimeError(f"Input APK was not found: {apk}")

        return apk

    all_apks = []

    for search_dir in APK_SEARCH_DIRS:
        if search_dir.exists():
            all_apks.extend(search_dir.rglob("*.apk"))

    if not all_apks:
        raise RuntimeError(
            "No APK file was found after Gradle build.\n"
            "Set INPUT_APK_TO_SIGN manually in the config section."
        )

    unsigned_apks = [
        apk for apk in all_apks
        if "unsigned" in apk.name.lower()
    ]

    if unsigned_apks:
        return max(unsigned_apks, key=lambda p: p.stat().st_mtime)

    newest_apk = max(all_apks, key=lambda p: p.stat().st_mtime)

    print()
    print("[WARN] No APK with 'unsigned' in the file name was found.")
    print(f"[WARN] The newest APK will be used: {newest_apk}")
    print("[WARN] If this APK is already signed by Gradle, signing may fail or produce an unwanted result.")

    return newest_apk


# =========================================================
# APK ALIGNING AND SIGNING
# =========================================================

def align_apk(input_apk):
    print_header("Aligning APK")

    ensure_dirs()

    zipalign = require_tool(ZIPALIGN, "zipalign")
    aligned_apk = OUTPUT_DIR / ALIGNED_APK_NAME

    if aligned_apk.exists():
        aligned_apk.unlink()

    command = [
        zipalign,
        "-p",
        "-f",
        "4",
        str(input_apk),
        str(aligned_apk),
    ]

    run_command(command, cwd=PROJECT_ROOT)

    if not aligned_apk.exists():
        raise RuntimeError(f"Aligned APK was not created: {aligned_apk}")

    print()
    print("[DONE] APK aligned successfully.")
    print(f"Aligned APK: {aligned_apk}")

    return aligned_apk


def sign_apk(input_apk=None):
    """
    Signs an existing APK with the existing keystore.

    This function does not generate a keystore.
    """
    print_header("Signing APK")

    ensure_dirs()

    if not KEYSTORE_FILE.exists():
        raise RuntimeError(
            f"Keystore was not found: {KEYSTORE_FILE}\n"
            f"Generate a keystore first using the menu or:\n"
            f"  python android_sign_cli.py genkey"
        )

    if input_apk is None:
        input_apk = find_built_apk()

    aligned_apk = align_apk(input_apk)

    apksigner = require_tool(APKSIGNER, "apksigner")
    signed_apk = OUTPUT_DIR / SIGNED_APK_NAME

    if signed_apk.exists():
        signed_apk.unlink()

    command = [
        apksigner,
        "sign",
        "--ks", str(KEYSTORE_FILE),
        "--ks-key-alias", KEY_ALIAS,
        "--ks-pass", f"pass:{KEYSTORE_PASS}",
        "--key-pass", f"pass:{KEY_PASS}",
        "--out", str(signed_apk),
        str(aligned_apk),
    ]

    run_command(command, cwd=PROJECT_ROOT)

    if not signed_apk.exists():
        raise RuntimeError(f"Signed APK was not created: {signed_apk}")

    print()
    print("[DONE] APK signed successfully.")
    print(f"Signed APK: {signed_apk}")

    if DO_VERIFY_AFTER_SIGN:
        verify_apk(signed_apk)

    return signed_apk


def verify_apk(apk):
    print_header("Verifying APK signature")

    apksigner = require_tool(APKSIGNER, "apksigner")

    if not Path(apk).exists():
        raise RuntimeError(f"APK was not found: {apk}")

    command = [
        apksigner,
        "verify",
        "--verbose",
        str(apk),
    ]

    run_command(command, cwd=PROJECT_ROOT)

    print()
    print("[DONE] APK signature verified successfully.")


# =========================================================
# FULL PIPELINE
# =========================================================

def full_build_align_sign():
    """
    Full pipeline:

      Gradle build -> zipalign -> apksigner

    Important:
      This function does not generate a keystore.
      The keystore must already exist.
    """
    print_header("Full pipeline: build -> align -> sign")

    if not KEYSTORE_FILE.exists():
        raise RuntimeError(
            f"Keystore was not found: {KEYSTORE_FILE}\n"
            f"Full pipeline does not generate keys.\n"
            f"Generate a keystore first using:\n"
            f"  python android_sign_cli.py genkey"
        )

    apk = build_gradle_apk()
    signed_apk = sign_apk(apk)

    print_header("DONE")
    print(f"Input APK : {apk}")
    print(f"Keystore  : {KEYSTORE_FILE}")
    print(f"Signed APK: {signed_apk}")


# =========================================================
# MENU
# =========================================================

def print_menu():
    print()
    print("Android Gradle APK Signing CLI")
    print("-" * 45)
    print("1. Check tools")
    print("2. Generate keystore")
    print("3. Build APK with Gradle")
    print("4. Sign existing APK")
    print("5. Full pipeline: build, align and sign")
    print("6. Verify signed APK")
    print("0. Exit")
    print("-" * 45)


def menu_loop():
    while True:
        print_menu()

        choice = input("Select option: ").strip()

        try:
            if choice == "1":
                check_tools()

            elif choice == "2":
                generate_keystore()

            elif choice == "3":
                build_gradle_apk()

            elif choice == "4":
                sign_apk()

            elif choice == "5":
                full_build_align_sign()

            elif choice == "6":
                signed_apk = OUTPUT_DIR / SIGNED_APK_NAME
                verify_apk(signed_apk)

            elif choice == "0":
                print("Exit.")
                return

            else:
                print("Unknown menu option.")

        except Exception as error:
            print()
            print(f"[ERROR] {error}")

        input("\nPress Enter to continue...")


# =========================================================
# CLI ENTRYPOINT
# =========================================================

def main():
    """
    Menu mode:

      python android_sign_cli.py

    Direct commands:

      python android_sign_cli.py check
      python android_sign_cli.py genkey
      python android_sign_cli.py build
      python android_sign_cli.py sign
      python android_sign_cli.py full
      python android_sign_cli.py verify
    """
    if len(sys.argv) <= 1:
        menu_loop()
        return

    command = sys.argv[1].lower().strip()

    try:
        if command == "check":
            check_tools()

        elif command == "genkey":
            generate_keystore()

        elif command == "build":
            build_gradle_apk()

        elif command == "sign":
            sign_apk()

        elif command == "full":
            full_build_align_sign()

        elif command == "verify":
            verify_apk(OUTPUT_DIR / SIGNED_APK_NAME)

        else:
            print(f"Unknown command: {command}")
            sys.exit(1)

    except Exception as error:
        print()
        print(f"[ERROR] {error}")
        sys.exit(1)


if __name__ == "__main__":
    main()
