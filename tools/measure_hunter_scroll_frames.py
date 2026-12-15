#!/usr/bin/env python3
"""Measure identical gestures in Panel and Misiones on a seeded QA emulator."""
import argparse
import csv
import json
import pathlib
import re
import statistics
import subprocess
import time
import xml.etree.ElementTree as ET

p = argparse.ArgumentParser(description=__doc__)
p.add_argument("label", help="e.g. oscuro-vertical")
p.add_argument("--serial")
p.add_argument("--output", type=pathlib.Path, default=pathlib.Path("hunter-frame-results"))
args = p.parse_args()
if not re.fullmatch(r"[A-Za-z0-9_-]+", args.label):
    p.error("label must contain only letters, numbers, underscores or hyphens")
pkg = "com.huntersystem.app.progressqa"
adb = ["adb"] + (["-s", args.serial] if args.serial else [])
out = args.output / args.label
out.mkdir(parents=True, exist_ok=True)

def shell(*command):
    return subprocess.check_output(adb + ["shell", *command], text=True, timeout=25)

def locate(label, min_height=1):
    shell("uiautomator", "dump", "/sdcard/hunter-frame-qa.xml")
    tree = ET.fromstring(shell("cat", "/sdcard/hunter-frame-qa.xml"))
    for node in tree.iter("node"):
        if node.get("package") == pkg and label in node.get("text", ""):
            bounds = list(map(int, re.findall(r"\d+", node.get("bounds", ""))))
            if len(bounds) == 4 and bounds[2] > bounds[0] and bounds[3] - bounds[1] >= min_height:
                return (bounds[0] + bounds[2]) // 2, (bounds[1] + bounds[3]) // 2
    return None

def require(label, min_height=1):
    # The accessibility snapshot can precede the app's updated semantics even
    # after frames are rendered. Keep these retries outside measured windows.
    for _ in range(5):
        try:
            result = locate(label, min_height)
            if result is not None:
                return result
        except (subprocess.SubprocessError, ET.ParseError):
            pass
        time.sleep(.35)
    raise SystemExit(f"No se encontró {label!r}; revisar fixture y área visible.")

def reset():
    shell("dumpsys", "gfxinfo", pkg, "reset")

def sample(name):
    raw = shell("dumpsys", "gfxinfo", pkg, "framestats")
    (out / f"{name}.txt").write_text(raw, encoding="utf-8")
    frames, missed = {}, set()
    columns = None
    for line in raw.splitlines():
        if line.startswith("Flags,"):
            columns = next(csv.reader([line]))
            continue
        if line.strip() == "---PROFILEDATA---":
            columns = None
            continue
        if columns is None or not re.match(r"^\d+,", line):
            continue
        row = dict(zip(columns, next(csv.reader([line]))))
        try:
            if int(row["Flags"]) != 0:
                continue
            start, done = int(row["IntendedVsync"]), int(row["FrameCompleted"])
            if not (0 < start < done < 2**63 - 1):
                continue
        except (KeyError, ValueError):
            continue
        frames[start] = max(frames.get(start, 0), (done - start) / 1_000_000)
        if row.get("FrameDeadline", "").isdigit() and start < int(row["FrameDeadline"]) < done:
            missed.add(start)
    times = sorted(frames.values())
    return {"name": name, "frames": len(times),
            "median_ms": round(statistics.median(times), 2) if times else None,
            "p95_ms": round(times[-1 - (len(times) - 1) // 20], 2) if times else None,
            "missed_deadlines_observed": len(missed)}

def assert_screen(expected):
    for _ in range(4):
        shell("uiautomator", "dump", "/sdcard/hunter-scroll-qa.xml")
        xml = shell("cat", "/sdcard/hunter-scroll-qa.xml")
        (out / (expected + ".xml")).write_text(xml, encoding="utf-8")
        for node in ET.fromstring(xml).iter("node"):
            if node.get("package") == pkg and node.get("content-desc") == expected + ", seleccionada":
                return
        time.sleep(.35)
    raise SystemExit("No se confirmó la pestaña: " + expected)

def manifest():
    raw = shell("wm", "size")
    width, height = map(int, re.findall(r"(\d+)x(\d+)", raw)[-1])
    if height <= width:
        raise SystemExit("Use el emulador vertical para esta muestra")
    return width, height

def signature(name):
    shell("uiautomator", "dump", "/sdcard/hunter-scroll-qa.xml")
    xml = shell("cat", "/sdcard/hunter-scroll-qa.xml")
    (out / (name + ".xml")).write_text(xml, encoding="utf-8")
    return [(node.get("text"), node.get("bounds")) for node in ET.fromstring(xml).iter("node")
            if node.get("package") == pkg and node.get("text")]

def verify_motion(name):
    before = signature(name + "-before")
    shell("input", "swipe", str(width // 3), str(height * 74 // 100),
          str(width // 3), str(height * 46 // 100), "350")
    after = signature(name + "-after")
    if not before or not after or before == after:
        raise SystemExit("No se observó movimiento de contenido: " + name)
    shell("input", "swipe", str(width // 3), str(height * 46 // 100),
          str(width // 3), str(height * 74 // 100), "350")

def baseline(name):
    reset()
    time.sleep(5)
    return sample(name + "-idle")

def swipe_set(name):
    x = str(width // 3)
    high, low = str(height * 46 // 100), str(height * 74 // 100)
    reset()
    for start, end in ((low, high), (low, high), (high, low), (high, low)):
        shell("input", "swipe", x, start, x, end, "350")
        time.sleep(.25)
    return sample(name)

width, height = manifest()
assert_screen("Panel")
verify_motion("panel")
results = [baseline("panel")]
for _ in range(3):
    results.append(swipe_set("panel-scroll-" + str(_ + 1)))
shell("uiautomator", "dump", "/sdcard/hunter-scroll-qa.xml")
root = ET.fromstring(shell("cat", "/sdcard/hunter-scroll-qa.xml"))
tab = next((n for n in root.iter("node") if n.get("package") == pkg and n.get("content-desc") == "Misiones"), None)
if tab is None:
    raise SystemExit("No se encontró Misiones en la navegación")
x0, y0, x1, y1 = map(int, re.findall(r"\d+", tab.get("bounds")))
shell("input", "tap", str((x0 + x1) // 2), str((y0 + y1) // 2))
assert_screen("Misiones")
verify_motion("misiones")
results.append(baseline("misiones"))
for _ in range(3):
    results.append(swipe_set("misiones-scroll-" + str(_ + 1)))
report = {"viewport": [width, height], "gesture_ms": 350, "gestures_per_sample": 4,
          "idle_seconds": 5, "scope": "gfxinfo frame history, not CPU or touch latency", "samples": results}
(out / "summary.json").write_text(json.dumps(report, ensure_ascii=False, indent=2), encoding="utf-8")
print(json.dumps(report, ensure_ascii=False, indent=2))
