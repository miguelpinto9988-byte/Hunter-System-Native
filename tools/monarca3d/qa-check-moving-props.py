"""QA-only exact GLB reconstruction and independent audible-free movement tracks."""
import hashlib
import json
import struct
import sys
import zipfile

def sha(data):
    return hashlib.sha256(data).hexdigest()

MODELS = {'gym-dead-bb23-tempo23': '1b32ea5acb1b340152b90847bfa70261f43d2b996ad086b60bfe34ca747edf32', 'gym-dead-bb23-pause23': '1b32ea5acb1b340152b90847bfa70261f43d2b996ad086b60bfe34ca747edf32', 'gym-dead-bb23': '1b32ea5acb1b340152b90847bfa70261f43d2b996ad086b60bfe34ca747edf32', 'gym-sumo-bb23-tempo23': '34d0750ef5d6b1bf6adeb703fd8f8442cb87f27fcd2ae32e5d1cb30b227454f9', 'gym-sumo-bb23-pause23': '34d0750ef5d6b1bf6adeb703fd8f8442cb87f27fcd2ae32e5d1cb30b227454f9', 'gym-sumo-bb23': '34d0750ef5d6b1bf6adeb703fd8f8442cb87f27fcd2ae32e5d1cb30b227454f9'}
TIMING = {'gym-dead-bb23-tempo23': {'end': 7.38666667, 'phases': [0.68, 2.07, 3.8], 'cadence': {'hold': 0, 'ret': 90}, 'pauseStarts': [], 'sideTimes': [0], 'returnStart': 2.21, 'returnEnd': 5.21, 'completeAt': 5.4}, 'gym-dead-bb23-pause23': {'end': 7.44666667, 'phases': [0.68, 2.7, 4.6], 'cadence': {'hold': 60, 'ret': 0}, 'pauseStarts': [1.99], 'sideTimes': [0], 'returnStart': 3.99, 'returnEnd': 5.27, 'completeAt': 5.45}, 'gym-dead-bb23': {'end': 5.66666667, 'phases': [0.68, 2.07, 3.17], 'cadence': {'hold': 0, 'ret': 0}, 'pauseStarts': [], 'sideTimes': [0], 'returnStart': 2.21, 'returnEnd': 3.49, 'completeAt': 4.35}, 'gym-sumo-bb23-tempo23': {'end': 7.38666667, 'phases': [0.68, 2.07, 3.8], 'cadence': {'hold': 0, 'ret': 90}, 'pauseStarts': [], 'sideTimes': [0], 'returnStart': 2.21, 'returnEnd': 5.21, 'completeAt': 5.4}, 'gym-sumo-bb23-pause23': {'end': 7.44666667, 'phases': [0.68, 2.7, 4.6], 'cadence': {'hold': 60, 'ret': 0}, 'pauseStarts': [1.99], 'sideTimes': [0], 'returnStart': 3.99, 'returnEnd': 5.27, 'completeAt': 5.45}, 'gym-sumo-bb23': {'end': 5.66666667, 'phases': [0.68, 2.07, 3.17], 'cadence': {'hold': 0, 'ret': 0}, 'pauseStarts': [], 'sideTimes': [0], 'returnStart': 2.21, 'returnEnd': 3.49, 'completeAt': 4.35}}

def verify(read):
    index = json.loads(read("monarca3d/index.json"))
    assert len(index) == 748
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

        sumo = exercise.startswith("gym-sumo-bb23")
        stem = "sumo_deadlift_bar" if sumo else "deadlift_bar"
        nodes = rig["nodes"]
        bp, = [i for i, node in enumerate(nodes) if node["name"] == stem]
        original_root, = [i for i,node in enumerate(nodes) if node["name"] == "root"]
        assert any({bp, original_root} <= set(n.get("children", [])) for n in nodes), "prop must not be attached to body root or wrist"
        meshes = [n for n in nodes if "mesh" in n and n["name"].startswith(("Barra eje", "Aro disco jade", "Aro seguro", "Disco visible"))]
        assert len(meshes) == 7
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
        assert abs(ranges[1] - (.626 if sumo else .681)) < .025 and ranges[0] < .010 and .145 < ranges[2] < .166, (exercise, ranges)
        root_translation, = [c for c in anim["channels"] if c["target"] == {"node":original_root, "path":"translation"}]
        root_raw = accessor(anim["samplers"][root_translation["sampler"]]["output"])
        assert sha(raw) != sha(root_raw)
        timing=TIMING[exercise]
        assert abs(times[-1] - timing["end"]) < .04
        if timing["cadence"]["hold"]:
            start = timing["pauseStarts"][0]
            actual = [pt for sec,pt in zip(times,xyz) if start+.1 <= sec <= start+1.9]
            assert len(actual) > 30 and max(abs(a[1]-actual[0][1]) for a in actual) < .004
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
