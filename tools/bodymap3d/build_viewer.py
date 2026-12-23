"""Embed the GLB and anatomy registry into a single offline HTML viewer."""
from __future__ import annotations

import argparse
import base64
import json
import re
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
    # Same renderer, served as an allowlisted external script by Android WebView.
    match = re.search(r"<script>\n(.*?)\n</script>", html, re.S)
    assert match
    (args.out.parent / "hunter-body-map-native.js").write_text(match[1]+"\n", encoding="utf-8")
    native = html[:match.start()]+'<script src="native.js"></script>'+html[match.end():]
    native = native.replace("script-src 'unsafe-inline'", "script-src 'self'")
    (args.out.parent / "hunter-body-map-native.html").write_text(native, encoding="utf-8")
    print(json.dumps({"html": str(args.out), "bytes": args.out.stat().st_size,
                      "regions": len(regions["regions"])}, ensure_ascii=False))


if __name__ == "__main__":
    main()
