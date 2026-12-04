"""QA-only verifier of exact reconstructed GLB and two garment weight/morph payloads."""
import hashlib
import json
import struct
import sys
import zipfile

def sha(data):
    return hashlib.sha256(data).hexdigest()

MODELS = {
    "squat": "15c86afdf41dbaadd1aa0dfb8bbffe2a9cd337b6bdc53ad886dc1c09eaf934e4",
    "squat-control18": "84e40afd80270434791a49b3102b69bc0d48b81b55ef66349698ce21ecb04b8c",
    "squathold": "84e40afd80270434791a49b3102b69bc0d48b81b55ef66349698ce21ecb04b8c",
    "squat-15-19": "2fcaf71bf3dd33847372443f29055fed76085e1cd9632915bb033cc721b8d89f",
    "home-squatpulse30": "170f2115208be4589dce2e46ab1f160936513a4adb20b3c4d47f96ef336f5997",
    "home-squatpulse30-hold30": "170f2115208be4589dce2e46ab1f160936513a4adb20b3c4d47f96ef336f5997",
    "home-squatpulse30-ecc30": "170f2115208be4589dce2e46ab1f160936513a4adb20b3c4d47f96ef336f5997",
}

def verify(read):
    index = json.loads(read("monarca3d/index.json"))
    assert len(index) == 695
    assert len(json.loads(read("monarca3d/retired.json"))) == 133
    assert len(json.loads(read("catalog.json"))) == 1214
    ref, results = None, {}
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

        anim, = [a for a in rig["animations"] if a["name"] == row["clip"]]
        channels = {}
        geom = {}
        for channel in anim["channels"]:
            if channel["target"]["path"] != "weights":
                continue
            node = rig["nodes"][channel["target"]["node"]]
            assert node["name"] not in channels
            track = anim["samplers"][channel["sampler"]]
            assert track.get("interpolation", "LINEAR") == "LINEAR"
            times = [x[0] for x in struct.iter_unpack("<f", accessor(track["input"]))]
            weights = [x[0] for x in struct.iter_unpack("<f", accessor(track["output"]))]
            assert len(times) == len(weights) and all(a < b for a,b in zip(times,times[1:]))
            assert max(weights) >= 0.95 and weights[0] < 0.06 and weights[-1] < 0.06 
            mesh = rig["meshes"][node["mesh"]]
            assert mesh["extras"]["targetNames"] == ["Caída al descender"]
            assert node["skin"] == 0
            def morph_attrs(value):
                return {axis:sha(accessor(i)) for axis,i in value.items() if axis in ("POSITION","NORMAL")}
            geom[node["name"]] = [
                [morph_attrs(p["attributes"]), morph_attrs(p["targets"][0])] for p in mesh["primitives"]
            ]
            channels[node["name"]] = {"keyframes":len(weights),"range":[min(weights),max(weights)],
                                      "keyframeHash":sha(accessor(track["output"]))}
        assert set(channels) == {"Polo deportivo", "Buzo deportivo"}
        if ref is None:
            ref = geom
        else:
            assert geom == ref, f"Garment geometry/deltas differ from approved squat: {exercise}"
        results[exercise] = {"reconstructedGlb":expected, "clip":row["clip"], "channels":channels}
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
