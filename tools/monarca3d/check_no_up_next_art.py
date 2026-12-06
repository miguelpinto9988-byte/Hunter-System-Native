#!/usr/bin/env python3
"""Verify neither the generated exercise pictures nor their index ship in the APK."""

import argparse
import zipfile


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("apk")
    apk = parser.parse_args().apk
    root = "assets/monarca3d/up-next"
    with zipfile.ZipFile(apk) as archive:
        found = [
            name
            for name in archive.namelist()
            if name == root or name.startswith(root + "/")
        ]
    if found:
        parser.exit(1, f"Found {len(found)} removed generated up-next resources: {found[:5]}\n")
    print("0 generated up-next resources in APK.")


if __name__ == "__main__":
    main()
