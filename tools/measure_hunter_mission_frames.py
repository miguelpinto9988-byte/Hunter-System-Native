#!/usr/bin/env python3
"""Measure a QA emulator already seeded and showing 'Ver rutina de hoy'.

Run once per theme/orientation with app and OS animations enabled. No settings,
assets, or application files are modified. UI dumps run outside timed windows.
"""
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

def capture_failure():
    try:
        (out / "failure.png").write_bytes(subprocess.check_output(
            adb + ["exec-out", "screencap", "-p"], timeout=15))
    except Exception as error:
        print(f"Captura no disponible: {error}")
    try:
        shell("uiautomator", "dump", "/sdcard/hunter-frame-failure.xml")
        (out / "failure.xml").write_text(shell("cat", "/sdcard/hunter-frame-failure.xml"), encoding="utf-8")
    except Exception as error:
        print(f"Árbol Android no disponible: {error}")

try:
    dashboard, mission = "Ver rutina de hoy", "MISIÓN SELECCIONADA"
    for _ in range(12):
        if locate(dashboard, 20) is not None:
            break
        size = re.findall(r"(\d+)x(\d+)", shell("wm", "size"))[-1]
        width, height = map(int, size)
        shell("input", "swipe", str(width // 4), str(height * 7 // 10),
              str(width // 4), str(height * 6 // 10), "400")
    else:
        require(dashboard, 20)
    for setting in ("animator_duration_scale", "transition_animation_scale"):
        if shell("settings", "get", "global", setting).strip() in {"0", "0.0"}:
            raise SystemExit("Las animaciones Android están desactivadas; la medición no sería válida.")

    results = []
    reset()
    time.sleep(10)
    results.append(sample("panel-idle"))
    for index in range(1, 6):
        hit = require(dashboard, 20)
        reset()
        print(f"open-{index}: adb tap {hit}", flush=True)
        shell("input", "tap", *map(str, hit))
        time.sleep(1.1)
        results.append(sample(f"open-{index}"))
        require(mission)
        if index == 1:
            reset()
            time.sleep(10)
            results.append(sample("mission-idle-comets"))
            (out / "mission.png").write_bytes(subprocess.check_output(
                adb + ["exec-out", "screencap", "-p"], timeout=15))
        reset()
        print(f"close-{index}: adb back", flush=True)
        shell("input", "keyevent", "KEYCODE_BACK")
        time.sleep(1.1)
        results.append(sample(f"close-{index}"))
        require(dashboard, 20)
        if locate(mission) is not None:
            raise SystemExit("La ventana sigue abierta tras regresar.")
    summary = json.dumps(results, ensure_ascii=False, indent=2)
    (out / "summary.json").write_text(summary + "\n", encoding="utf-8")
    print(summary)
except (Exception, SystemExit):
    capture_failure()
    raise
