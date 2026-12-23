"""Generate the editable Blender source and offline GLB for the Hunter body map."""
from __future__ import annotations

import argparse
import json
import math
import sys
from pathlib import Path

import bpy


def reset_scene() -> None:
    bpy.ops.object.select_all(action="SELECT")
    bpy.ops.object.delete(use_global=False)
    for block in (bpy.data.meshes, bpy.data.curves, bpy.data.materials, bpy.data.images):
        for item in list(block):
            if item.users == 0:
                block.remove(item)


def make_grid_image(target: Path):
    size = 128
    image = bpy.data.images.new("ReticulaCuadrada", width=size, height=size, alpha=True)
    pixels = [0.0] * (size * size * 4)
    for y in range(size):
        for x in range(size):
            edge = min(x, y, size - 1 - x, size - 1 - y)
            glow = max(0.0, 1.0 - edge / 4.0)
            base = (0.018, 0.055, 0.12)
            line = (0.10, 0.78, 1.0)
            i = (y * size + x) * 4
            pixels[i:i + 4] = [
                base[0] + (line[0] - base[0]) * glow,
                base[1] + (line[1] - base[1]) * glow,
                base[2] + (line[2] - base[2]) * glow,
                1.0,
            ]
    image.pixels.foreach_set(pixels)
    image.filepath_raw = str(target)
    image.file_format = "PNG"
    image.save()
    image.pack()
    return image


def make_material(image):
    material = bpy.data.materials.new("Holograma_Azul_Reticula_Cuadrada")
    material.use_nodes = True
    material.diffuse_color = (0.018, 0.07, 0.16, 1.0)
    nodes = material.node_tree.nodes
    links = material.node_tree.links
    for node in list(nodes):
        nodes.remove(node)
    out = nodes.new("ShaderNodeOutputMaterial")
    shader = nodes.new("ShaderNodeBsdfPrincipled")
    texture = nodes.new("ShaderNodeTexImage")
    texture.image = image
    texture.interpolation = "Closest"
    texture.extension = "REPEAT"
    links.new(texture.outputs["Color"], shader.inputs["Base Color"])
    emission = shader.inputs.get("Emission Color") or shader.inputs.get("Emission")
    if emission:
        links.new(texture.outputs["Color"], emission)
    strength = shader.inputs.get("Emission Strength")
    if strength:
        strength.default_value = 0.48
    shader.inputs["Metallic"].default_value = 0.25
    shader.inputs["Roughness"].default_value = 0.48
    links.new(shader.outputs["BSDF"], out.inputs["Surface"])
    return material


def scale_uv(mesh, dimensions, spacing=0.070) -> None:
    if not mesh.uv_layers.active:
        return
    circumference = math.pi * (dimensions[0] + dimensions[1]) * 0.5
    turns_u = max(2.0, circumference / spacing)
    turns_v = max(2.0, dimensions[2] / spacing)
    for loop in mesh.uv_layers.active.data:
        loop.uv.x *= turns_u
        loop.uv.y *= turns_v


def add_part(name, part, location, scale, material, side="center", surface_mode="front_back",
             rotation=(0.0, 0.0, 0.0), segments=24, rings=16):
    bpy.ops.mesh.primitive_uv_sphere_add(segments=segments, ring_count=rings, location=location,
                                         rotation=rotation)
    obj = bpy.context.object
    obj.name = name
    obj.scale = scale
    bpy.ops.object.transform_apply(location=False, rotation=False, scale=True)
    scale_uv(obj.data, obj.dimensions)
    obj.data.materials.append(material)
    obj["selectable"] = True
    obj["part"] = part
    obj["side"] = side
    obj["surface_mode"] = surface_mode
    for polygon in obj.data.polygons:
        polygon.use_smooth = True
    return obj


def add_limb(name, part, start, end, radius_a, radius_b, material, side, surface_mode="front_back"):
    midpoint = tuple((a + b) * 0.5 for a, b in zip(start, end))
    vector = mathutils.Vector(end) - mathutils.Vector(start)
    length = vector.length
    obj = add_part(name, part, midpoint, ((radius_a + radius_b) * 0.5,) * 2 + (length * 0.52,),
                   material, side=side, surface_mode=surface_mode, segments=20, rings=12)
    obj.rotation_mode = "QUATERNION"
    obj.rotation_quaternion = mathutils.Vector((0, 0, 1)).rotation_difference(vector.normalized())
    bpy.context.view_layer.objects.active = obj
    bpy.ops.object.transform_apply(location=False, rotation=True, scale=False)
    return obj


def add_fingers(material, side, hand_x):
    sign = -1 if side == "left" else 1
    labels = ("thumb", "index", "middle", "ring", "little")
    for index, label in enumerate(labels):
        offsets = (0.054, 0.026, 0.007, -0.013, -0.032)
        x = hand_x + sign * offsets[index]
        y = -0.006
        z = 0.785 + (0.006 if label == "middle" else 0)
        rotation = (0.0, sign * (0.38 if label == "thumb" else 0.02), sign * 0.08)
        add_part(f"finger_{label}_{side}", "finger", (x, y, z),
                 (0.011 if label != "thumb" else 0.014, 0.011, 0.052 if label != "thumb" else 0.045),
                 material, side=side, surface_mode="palm_dorsal", rotation=rotation, segments=16, rings=10)


def add_toes(material, side, foot_x):
    sign = -1 if side == "left" else 1
    for index in range(5):
        x = foot_x + sign * (index - 2) * 0.013
        add_part(f"toe_{index + 1}_{side}", "toes", (x, -0.185 + index * 0.003, 0.047),
                 (0.014 + (4 - index) * 0.002, 0.040 - index * 0.002, 0.017),
                 material, side=side, surface_mode="dorsal_plantar", segments=14, rings=8)


def build_model(material):
    # Neutral adult figure, 1.78 m, facing Blender -Y (glTF +Z).
    add_part("head", "head", (0, -0.005, 1.675), (0.088, 0.102, 0.13), material)
    add_part("jaw", "jaw", (0, -0.018, 1.585), (0.075, 0.083, 0.062), material,
             surface_mode="left_right_front")
    add_part("neck", "neck", (0, 0, 1.49), (0.052, 0.055, 0.08), material)
    add_part("chest", "chest", (0, 0, 1.345), (0.19, 0.105, 0.19), material)
    add_part("abdomen", "abdomen", (0, 0.005, 1.19), (0.14, 0.09, 0.145), material)
    add_part("pelvis", "pelvis", (0, 0.012, 1.045), (0.16, 0.105, 0.13), material,
             surface_mode="pelvis_back")

    for side, sign in (("left", -1), ("right", 1)):
        add_part(f"shoulder_{side}", "shoulder", (sign * 0.225, 0, 1.395),
                 (0.074, 0.08, 0.086), material, side=side)
        add_limb(f"upper_arm_{side}", "upper_arm", (sign * 0.26, 0, 1.36),
                 (sign * 0.36, 0, 1.19), 0.056, 0.048, material, side)
        add_part(f"elbow_{side}", "elbow", (sign * 0.375, 0, 1.15),
                 (0.052, 0.052, 0.052), material, side=side)
        add_limb(f"forearm_{side}", "forearm", (sign * 0.385, 0, 1.13),
                 (sign * 0.445, 0, 0.98), 0.048, 0.037, material, side)
        add_part(f"wrist_{side}", "wrist", (sign * 0.45, 0, 0.95),
                 (0.036, 0.03, 0.038), material, side=side, surface_mode="palm_dorsal")
        add_part(f"hand_{side}", "hand", (sign * 0.46, 0, 0.875),
                 (0.049, 0.026, 0.078), material, side=side, surface_mode="palm_dorsal")
        add_fingers(material, side, sign * 0.46)

        add_part(f"hip_{side}", "hip", (sign * 0.12, 0.015, 0.98),
                 (0.092, 0.105, 0.105), material, side=side, surface_mode="hip_glute")
        add_limb(f"thigh_{side}", "thigh", (sign * 0.115, 0.01, 0.91),
                 (sign * 0.12, 0.0, 0.60), 0.082, 0.066, material, side)
        add_part(f"knee_{side}", "knee", (sign * 0.13, -0.002, 0.535),
                 (0.065, 0.063, 0.065), material, side=side)
        add_limb(f"lower_leg_{side}", "lower_leg", (sign * 0.13, 0, 0.47),
                 (sign * 0.13, 0, 0.19), 0.063, 0.045, material, side)
        add_part(f"ankle_{side}", "ankle", (sign * 0.13, 0, 0.14),
                 (0.044, 0.045, 0.05), material, side=side)
        add_part(f"heel_{side}", "heel", (sign * 0.13, 0.035, 0.072),
                 (0.049, 0.058, 0.042), material, side=side, surface_mode="heel")
        add_part(f"foot_{side}", "foot", (sign * 0.13, -0.055, 0.06),
                 (0.061, 0.135, 0.041), material, side=side, surface_mode="dorsal_plantar")
        add_toes(material, side, sign * 0.13)


def add_presentation():
    bpy.ops.object.empty_add(type="PLAIN_AXES", location=(0, 0, 0))
    root = bpy.context.object
    root.name = "HunterBodyMapRoot"
    root["asset"] = "Hunter System / Monarch Eclipse Body Map"
    root["version"] = "1.0.0"
    for obj in list(bpy.context.scene.objects):
        if obj.type == "MESH" and obj is not root:
            obj.parent = root
    root.scale = (1, 1, 1)
    root.keyframe_insert(data_path="scale", frame=1)
    root.scale = (1.004, 1.004, 1.004)
    root.keyframe_insert(data_path="scale", frame=60)
    root.scale = (1, 1, 1)
    root.keyframe_insert(data_path="scale", frame=120)
    if root.animation_data and root.animation_data.action:
        root.animation_data.action.name = "Holograma_Idle"
    bpy.context.scene.frame_start = 1
    bpy.context.scene.frame_end = 120
    bpy.context.scene.render.fps = 30


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--blend", required=True, type=Path)
    parser.add_argument("--glb", required=True, type=Path)
    parser.add_argument("--texture", required=True, type=Path)
    argv = sys.argv[sys.argv.index("--") + 1:] if "--" in sys.argv else sys.argv[1:]
    args = parser.parse_args(argv)
    args.blend.parent.mkdir(parents=True, exist_ok=True)
    args.glb.parent.mkdir(parents=True, exist_ok=True)
    args.texture.parent.mkdir(parents=True, exist_ok=True)
    reset_scene()
    image = make_grid_image(args.texture)
    material = make_material(image)
    build_model(material)
    add_presentation()
    scene = bpy.context.scene
    scene["description"] = "Mapa corporal 3D. Interfaz de selección, sin finalidad diagnóstica."
    scene["grid_style"] = "Retícula UV cuadrada, sin triangulación visual"
    scene["front_axis"] = "-Y Blender / +Z glTF"
    bpy.ops.wm.save_as_mainfile(filepath=str(args.blend))
    bpy.ops.export_scene.gltf(
        filepath=str(args.glb),
        export_format="GLB",
        export_yup=True,
        export_apply=True,
        export_extras=True,
        export_animations=True,
        export_image_format="AUTO",
        export_materials="EXPORT",
        export_cameras=False,
        export_lights=False,
    )
    report = {
        "blend": str(args.blend),
        "glb": str(args.glb),
        "objects": len([x for x in scene.objects if x.type == "MESH"]),
        "triangles": sum(len(x.data.loop_triangles) for x in scene.objects if x.type == "MESH"),
    }
    print(json.dumps(report, ensure_ascii=False))


if __name__ == "__main__":
    import mathutils
    main()
