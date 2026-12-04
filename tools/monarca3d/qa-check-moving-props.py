"""QA-only exact GLB reconstruction and independent audible-free movement tracks."""
import hashlib
import json
import struct
import sys
import zipfile

def sha(data):
    return hashlib.sha256(data).hexdigest()

MODELS = {'elite4120-trap-deadlift': '583a01a39b7b5699ccdbe365398122e4cbfe7a483658f7edebfa1eb6155d0fe7', 'sumodead': 'f095c700b947df135186eff6b35973a8ed68a117ff5eca69bc96f6172a336fb8', 'sumodead_pause': 'f095c700b947df135186eff6b35973a8ed68a117ff5eca69bc96f6172a336fb8', 'sumodead_slow': 'f095c700b947df135186eff6b35973a8ed68a117ff5eca69bc96f6172a336fb8'}
TIMING = {'elite4120-trap-deadlift': {'end': 5.66666667, 'phases': [0.68, 2.07, 3.17], 'cadence': {'hold': 0, 'ret': 0}, 'pauseStarts': [], 'sideTimes': [0], 'returnStart': 2.21, 'returnEnd': 3.49, 'completeAt': 4.35}, 'sumodead': {'end': 5.66666667, 'phases': [0.68, 2.07, 3.17], 'cadence': {'hold': 0, 'ret': 0}, 'pauseStarts': [], 'sideTimes': [0], 'returnStart': 2.21, 'returnEnd': 3.49, 'completeAt': 4.35}, 'sumodead_pause': {'end': 6.66666667, 'phases': [0.68, 1.84, 4.1], 'cadence': {'hold': 30, 'ret': 0}, 'pauseStarts': [1.34], 'sideTimes': [0], 'returnStart': 3.21, 'returnEnd': 4.49, 'completeAt': 4.68}, 'sumodead_slow': {'end': 7.38666667, 'phases': [0.68, 2.07, 3.8], 'cadence': {'hold': 0, 'ret': 90}, 'pauseStarts': [], 'sideTimes': [0], 'returnStart': 2.21, 'returnEnd': 5.21, 'completeAt': 5.4}}

def verify(read):
    index = json.loads(read("monarca3d/index.json"))
    assert len(index) == 752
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

        hexbar = exercise == "elite4120-trap-deadlift"
        stem = "trap_deadlift_bar" if hexbar else "sumo_db_center"
        nodes = rig["nodes"]
        bp, = [i for i, node in enumerate(nodes) if node["name"] == stem]
        original_root, = [i for i,node in enumerate(nodes) if node["name"] == "root"]
        assert any({bp, original_root} <= set(n.get("children", [])) for n in nodes), "prop must not be attached to body root or wrist"
        meshes = [n for n in nodes if "mesh" in n and n["name"].startswith(("Agarre", "Discos", "Manga lateral", "Marco hexagonal", "Pie agarre", "Seguro jade") if hexbar else ("Mancuerna central",))]
        assert len(meshes) == (18 if hexbar else 4)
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
        assert abs(ranges[1] - (.730 if hexbar else .238)) < .02 and ranges[0] < .005 and .018 < ranges[2] < .033, (exercise, ranges)
        root_translation, = [c for c in anim["channels"] if c["target"] == {"node":original_root, "path":"translation"}]
        root_raw = accessor(anim["samplers"][root_translation["sampler"]]["output"])
        assert sha(raw) != sha(root_raw)
        timing=TIMING[exercise]
        assert abs(times[-1] - timing["end"]) < .04
        if timing["cadence"]["hold"]:
            start = timing["pauseStarts"][0]
            length = timing["cadence"]["hold"]/30
            actual = [pt for sec,pt in zip(times,xyz) if start+.1 <= sec <= start+length-.1]
            assert len(actual) > 12 and max(abs(a[1]-actual[0][1]) for a in actual) < .004
        if timing["cadence"]["ret"]:
            assert abs(timing["returnEnd"]-timing["returnStart"]-3.0) < .05
        assert max(abs(a-b) for a,b in zip(xyz[0],xyz[-1])) < .005, exercise
        results[exercise] = {"reconstructedGlb":expected, "clip":row["clip"], "track":stem,
            "translationSha256":sha(raw), "bodyTranslationSha256":sha(root_raw), "duration":times[-1], "cadence":timing["cadence"], "translationRangeM":ranges, "keyframes":len(xyz), "equipmentPieces":len(meshes)}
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
