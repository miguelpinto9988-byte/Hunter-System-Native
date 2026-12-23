"""Structural and offline checks for the Hunter body-map delivery."""
from __future__ import annotations

import argparse
import base64
from hashlib import sha256
import json
from pathlib import Path
import re
import struct
import subprocess
import tempfile


def parse_glb(path: Path):
    raw = path.read_bytes()
    assert raw[:4] == b"glTF"
    version, length = struct.unpack_from("<II", raw, 4)
    assert version == 2 and length == len(raw)
    offset = 12
    chunks = {}
    while offset < len(raw):
        size, kind = struct.unpack_from("<I4s", raw, offset)
        offset += 8
        chunks[kind] = raw[offset:offset + size]
        offset += size
    assert b"JSON" in chunks and b"BIN\0" in chunks
    return raw, json.loads(chunks[b"JSON"])


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--glb", required=True, type=Path)
    parser.add_argument("--blend", required=True, type=Path)
    parser.add_argument("--regions", required=True, type=Path)
    parser.add_argument("--html", required=True, type=Path)
    args = parser.parse_args()
    raw, gltf = parse_glb(args.glb)
    assert args.blend.read_bytes()[:7] == b"BLENDER"
    assert gltf.get("animations") and any(a.get("name") == "Holograma_Idle" for a in gltf["animations"])
    assert len(gltf.get("materials", [])) == 1
    material = gltf["materials"][0]
    assert material["name"] == "Holograma_Azul_Reticula_Cuadrada"
    assert material["pbrMetallicRoughness"].get("baseColorTexture")
    assert gltf.get("images") and all("uri" not in image for image in gltf["images"])
    assert all("uri" not in buffer for buffer in gltf["buffers"])
    selectable = [node for node in gltf["nodes"] if node.get("extras", {}).get("selectable") is True]
    assert len(selectable) == 52
    required_parts = {"head", "jaw", "neck", "chest", "abdomen", "pelvis", "shoulder",
                      "upper_arm", "elbow", "forearm", "wrist", "hand", "finger", "hip",
                      "thigh", "knee", "lower_leg", "ankle", "heel", "foot", "toes"}
    assert required_parts == {node["extras"]["part"] for node in selectable}
    assert all(node["extras"]["side"] in {"left", "right", "center"} for node in selectable)
    registry = json.loads(args.regions.read_text(encoding="utf-8"))
    rows = registry["regions"]
    assert len(rows) == 70 and len({row["id"] for row in rows}) == 70
    assert required_parts == {row["part"] for row in rows}
    for part in required_parts - {"head", "jaw", "neck", "chest", "abdomen", "pelvis"}:
        if part not in {"shoulder", "upper_arm", "elbow", "forearm", "wrist", "hand", "finger",
                        "hip", "thigh", "knee", "lower_leg", "ankle", "heel", "foot", "toes"}:
            continue
        assert {row.get("side") for row in rows if row["part"] == part} >= {"left", "right"}
    html = args.html.read_text(encoding="utf-8")
    assert not re.search(r"(?:src|href)=[\"']https?://", html, re.I)
    encoded = re.search(r'const GLB_BASE64="([A-Za-z0-9+/=]+)";', html).group(1)
    embedded = base64.b64decode(encoded)
    assert sha256(embedded).digest() == sha256(raw).digest()
    assert "__BODY_MAP_" not in html and "WebGL 2" in html and "pointerdown" in html
    script = html.split("<script>", 1)[1].split("</script>", 1)[0]
    with tempfile.NamedTemporaryFile("w", suffix=".js", encoding="utf-8") as handle:
        handle.write(script)
        handle.flush()
        subprocess.run(["node", "--check", handle.name], check=True)
    print(json.dumps({
        "result": "OK",
        "glb_sha256": sha256(raw).hexdigest(),
        "glb_bytes": len(raw),
        "selectable_surfaces": len(selectable),
        "regions": len(rows),
        "offline_html_bytes": args.html.stat().st_size,
        "external_resources": 0,
    }, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
