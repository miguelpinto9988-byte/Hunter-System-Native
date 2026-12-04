"""QA-only exact GLB reconstruction and independent audible-free movement tracks."""
import hashlib
import json
import struct
import sys
import zipfile
import math

def sha(data):
    return hashlib.sha256(data).hexdigest()

MODELS = {'home-walking-lunge23': '3712631e606dc54a57c591005874711d5884466439498756c1a4ce53aa417e96', 'home-walking-lunge23-pause23': '3712631e606dc54a57c591005874711d5884466439498756c1a4ce53aa417e96', 'home-walking-lunge23-tempo23': '3712631e606dc54a57c591005874711d5884466439498756c1a4ce53aa417e96', 'squatstep_short': '568a4fc666eb6a859588741ae0ae37777f7e2cc1831ac55c1205ef8684a4a6f0', 'new46-toewalk': '096377ebbf030ee210bc4c5c0adb7df28e6e3edaae10611a1df97964567fd5b2', 'new46-heelwalk': '170958dce45ddbfd97f2ee7ca05324f01933724a8a457349ab3da41ff001bbb8'}
TIMING = {'home-walking-lunge23': {'end': 8.133333333333333, 'phases': [1.7333333333333334, 4.4, 6.266666666666667], 'cadence': {'hold': 0, 'ret': 49, 'down': 45, 'stage': 94, 'finish': 243}}, 'home-walking-lunge23-pause23': {'end': 12.133333333333333, 'phases': [2.7333333333333334, 6.4, 9.266666666666667], 'cadence': {'hold': 60, 'ret': 49, 'down': 45, 'stage': 154, 'finish': 363}}, 'home-walking-lunge23-tempo23': {'end': 10.866666666666667, 'phases': [1.7333333333333334, 5.766666666666667, 7.633333333333334], 'cadence': {'hold': 0, 'ret': 90, 'down': 45, 'stage': 135, 'finish': 325}}, 'squatstep_short': {'end': 16.0, 'phases': [1.06, 2.32, 6.32], 'cadence': {'hold': 0, 'ret': 0}, 'pauseStarts': [], 'coeff': 1, 'cycles': 2}, 'new46-toewalk': {'end': 5.466666666666667, 'phases': [0.79, 2.17, 4.3], 'cadence': {'hold': 0, 'ret': 0}, 'pauseStarts': [], 'sideTimes': [0.28, 1.2, 2.12, 3.04, 3.96]}, 'new46-heelwalk': {'end': 5.466666666666667, 'phases': [0.79, 2.17, 4.3], 'cadence': {'hold': 0, 'ret': 0}, 'pauseStarts': [], 'sideTimes': [0.28, 1.2, 2.12, 3.04, 3.96]}}
def verify(read):
    index = json.loads(read("monarca3d/index.json"))
    assert len(index) == 716
    assert len(json.loads(read("monarca3d/retired.json"))) == 133
    assert len(json.loads(read("catalog.json"))) == 1214
    results, foot_comparison = {}, {}
    assert "squatstep" not in index and "squatstep_easy" not in index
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
            assert a["componentType"] == 5126 and a["type"] in ("SCALAR", "VEC3", "VEC4")
            v = rig["bufferViews"][a["bufferView"]]
            size = 4 * {"SCALAR":1, "VEC3":3, "VEC4":4}[a["type"]]
            stride = v.get("byteStride", size)
            off = v.get("byteOffset", 0) + a.get("byteOffset", 0)
            return b"".join(body[off+n*stride:off+n*stride+size] for n in range(a["count"]))

        animations = rig["animations"]
        animation, = [a for a in animations if a["name"] == row["clip"]]
        tracks = {}
        for channel in animation["channels"]:
            target = channel["target"]
            name = rig["nodes"][target["node"]]["name"]
            sampler = animation["samplers"][channel["sampler"]]
            tracks[name, target["path"]] = sampler
        def data(name, channel, fmt):
            track = tracks[name, channel]
            time = list(struct.iter_unpack("<f", accessor(track["input"])))
            raw = accessor(track["output"])
            values = list(struct.iter_unpack(fmt, raw))
            assert len(time) == len(values) and all(a < b for a,b in zip(time,time[1:]))
            return time,values,sha(raw)
        times,positions,phash = data("root", "translation", "<fff")
        delta = [b-a for a,b in zip(positions[0],positions[-1])]
        distance = math.dist(positions[0],positions[-1])
        target = .54 if exercise.startswith("home-walking") else .96 if exercise.endswith("walk") else 0
        assert abs(distance-target) < .012 and abs(times[-1][0] - TIMING[exercise]["end"]) < .05
        two_cycles = []
        if exercise == "squatstep_short":
            assert times[-1][0] == 16
            for k in (0,8):
                values = [x[0] for t,x in zip(times,positions) if k <= t[0] <= k+8]
                travel = max(values)-min(values)
                assert .19 < travel < .22
                two_cycles.append(travel)
        feet = {}
        for side in ("L", "R"):
            a,b,h = data("foot."+side,"rotation","<ffff")
            assert len(b)>100 and max(math.dist(b[0], v) for v in b)>.05
            toe, v, th = data("toe1-1."+side, "rotation","<ffff")
            if exercise in ("new46-toewalk","new46-heelwalk"):
                assert len(toe) == (165 if exercise == "new46-toewalk" else 2)
                foot_comparison.setdefault(side,{})[exercise] = v[0]
            feet[side] = {"footRotationSha256":h,"footKeys":len(a),"toeRotationSha256":th,"toeKeys":len(toe)}
        results[exercise] = {"reconstructedGlb":expected,"exactClip":row["clip"],"durationSec":times[-1][0],
                             "rootEndDelta":delta,"traveledM":distance,"rootTrackSha256":phash,
                             "lateralCyclesM":two_cycles,"footTracks":feet}
    for side,tracks in foot_comparison.items():
        a,b=tracks["new46-toewalk"],tracks["new46-heelwalk"]
        dot=abs(sum(x*y for x,y in zip(a,b)))/(math.sqrt(sum(x*x for x in a))*math.sqrt(sum(x*x for x in b)))
        delta=math.degrees(2*math.acos(min(1,dot)))
        assert delta>10,(side,delta)
        results["new46-toewalk"]["footTracks"][side]["toeAngleVsHeelDegrees"]=delta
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
