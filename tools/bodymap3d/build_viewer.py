"""Embed the GLB and anatomy registry into a single offline HTML viewer."""
from __future__ import annotations

import argparse
import base64
import json
from pathlib import Path


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--template", required=True, type=Path)
    parser.add_argument("--glb", required=True, type=Path)
    parser.add_argument("--regions", required=True, type=Path)
    parser.add_argument("--poster", type=Path)
    parser.add_argument("--out", required=True, type=Path)
    args = parser.parse_args()
    regions = json.loads(args.regions.read_text(encoding="utf-8"))
    assert len(regions["regions"]) == len({row["id"] for row in regions["regions"]})
    html = args.template.read_text(encoding="utf-8")
    poster = args.poster.read_bytes() if args.poster else b""
    html = html.replace("__BODY_MAP_POSTER__", base64.b64encode(poster).decode("ascii"))
    html = html.replace("__BODY_MAP_GLB__", base64.b64encode(args.glb.read_bytes()).decode("ascii"))
    html = html.replace("__BODY_MAP_REGIONS__", json.dumps(regions, ensure_ascii=False, separators=(",", ":")))
    assert "__BODY_MAP_" not in html
    args.out.parent.mkdir(parents=True, exist_ok=True)
    args.out.write_text(html, encoding="utf-8")
    print(json.dumps({"html": str(args.out), "bytes": args.out.stat().st_size,
                      "regions": len(regions["regions"])}, ensure_ascii=False))


if __name__ == "__main__":
    main()
