"""QA-only exact GLB reconstruction and independent audible-free movement tracks."""
import hashlib
import json
import struct
import sys
import zipfile

def sha(data):
    return hashlib.sha256(data).hexdigest()

MODELS = {'dbsumo': 'd2a2ca29aa2c87d2b257b96c4580e3c648f0abbc27032743225fa68ddbef65f3', 'dbsumo_pause': 'd2a2ca29aa2c87d2b257b96c4580e3c648f0abbc27032743225fa68ddbef65f3', 'dbsumo_slow': 'd2a2ca29aa2c87d2b257b96c4580e3c648f0abbc27032743225fa68ddbef65f3', 'new46-overheadsquat': '8937ab553a68aa2d31693e4e35e5e715c14f159be22dd1e9484729eb98e0cb98'}

def verify(read):
    index = json.loads(read("monarca3d/index.json"))
    assert len(index) == 699
    assert len(json.loads(read("monarca3d/retired.json"))) == 133
    assert len(json.loads(read("catalog.json"))) == 1214
    results = {}
    cached = {}
    for exercise, expected in MODELS.items():
        row = index[exercise]
        blob = json.loads(read("monarca3d/models/" + row["file"]))
        header = blob["json"].encode()
        rig = json.loads(header)
        packs = []
        for item in blob["pack"]:
            if item not in cached:
                data = read(f"monarca3d/chunks/{item}.bin")
                assert sha(data) == item
                cached[item] = data
            packs.append(cached[item])
        body = bytearray(blob["bytes"])
        for dst, group, offset, count in blob["parts"]:
            assert 0 <= group < len(packs) and 0 <= offset <= len(packs[group]) - count
            assert 0 <= dst <= len(body) - count
            body[dst:dst+count] = packs[group][offset:offset+count]
        glb = struct.pack("<4sII", b"glTF", 2, 28+len(header)+len(body)) + struct.pack("<I4s", len(header), b"JSON") + header + struct.pack("<I4s", len(body), b"BIN\0") + body
        assert sha(glb) == expected, exercise

        def accessor(i):
            a = rig["accessors"][i]
            assert a["componentType"] == 5126 and a["type"] in ("SCALAR", "VEC3")
            v = rig["bufferViews"][a["bufferView"]]
            size = 4 * (1 if a["type"] == "SCALAR" else 3)
            stride = v.get("byteStride", size)
            off = v.get("byteOffset", 0) + a.get("byteOffset", 0)
            return b"".join(body[off+n*stride:off+n*stride+size] for n in range(a["count"]))

        overhead = exercise == "new46-overheadsquat"
        stem = "ohs_bar" if overhead else "dbsumo_load"
        nodes = rig["nodes"]
        bp, = [i for i, node in enumerate(nodes) if node["name"] == stem]
        original_root, = [i for i,node in enumerate(nodes) if node["name"] == "root"]
        assert any({bp, original_root} <= set(n.get("children", [])) for n in nodes), "prop must not be attached to body root or wrist"
        meshes = [n for n in nodes if "mesh" in n and n["name"].startswith("Barra " if overhead else "Carga Sumo")]
        assert len(meshes) == (9 if overhead else 4)
        assert all("mesh" in n and bp in rig["skins"][n["skin"]]["joints"] for n in meshes)
        anim, = [a for a in rig["animations"] if a["name"] == row["clip"]]
        path = {c["target"]["path"]:c for c in anim["channels"] if c["target"]["node"] == bp}
        assert set(path) == {"translation", "rotation", "scale"}
        sample = anim["samplers"][path["translation"]["sampler"]]
        assert sample.get("interpolation", "LINEAR") == "LINEAR"
        times = [t for t, in struct.iter_unpack("<f", accessor(sample["input"]))]
        raw = accessor(sample["output"])
        xyz = list(struct.iter_unpack("<fff", raw))
        axes = list(zip(*xyz))
        ranges = [max(axis) - min(axis) for axis in axes]
        assert len(xyz) == len(times) >= 40 and all(a < b for a,b in zip(times,times[1:]))
        assert .25 < ranges[1] < .41 and ranges[0] < .025 and ranges[2] < (.025 if overhead else .075), (exercise, ranges)
        assert max(abs(a-b) for a,b in zip(xyz[0],xyz[-1])) < .005, exercise
        results[exercise] = {"reconstructedGlb":expected, "clip":row["clip"], "track":stem,
            "translationSha256":sha(raw), "translationRangeM":ranges, "keyframes":len(xyz), "equipmentPieces":len(meshes)}
    return results

if __name__ == "__main__":
    if len(sys.argv) == 3 and sys.argv[1] == "--assets-directory":
        from pathlib import Path
        root = Path(sys.argv[2])
        results = verify(lambda path: (root/path).read_bytes())
    else:
        with zipfile.ZipFile(sys.argv[1]) as apk:
            results = verify(lambda path: apk.read("assets/" + path))
    print(json.dumps(results, indent=2, ensure_ascii=False))
