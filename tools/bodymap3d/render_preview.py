"""Render a deterministic front preview from the editable Blender source."""
from __future__ import annotations

import argparse
import math
import sys

import bpy


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--out", required=True)
    argv = sys.argv[sys.argv.index("--") + 1:] if "--" in sys.argv else sys.argv[1:]
    args = parser.parse_args(argv)
    scene = bpy.context.scene
    scene.render.engine = "BLENDER_EEVEE_NEXT"
    scene.render.resolution_x = 720
    scene.render.resolution_y = 900
    scene.render.resolution_percentage = 100
    scene.render.image_settings.file_format = "PNG"
    scene.render.film_transparent = False
    scene.world.color = (0.003, 0.008, 0.02)
    bpy.ops.object.camera_add(location=(0, -3.65, 0.93), rotation=(math.radians(90), 0, 0))
    camera = bpy.context.object
    direction = mathutils.Vector((0, 0, 0.93)) - camera.location
    camera.rotation_euler = direction.to_track_quat("-Z", "Y").to_euler()
    camera.data.lens = 62
    scene.camera = camera
    bpy.ops.object.light_add(type="AREA", location=(-1.4, -2.1, 2.4))
    key = bpy.context.object
    key.data.energy = 780
    key.data.color = (0.15, 0.72, 1.0)
    key.data.shape = "DISK"
    key.data.size = 3.0
    bpy.ops.object.light_add(type="AREA", location=(1.4, 0.8, 1.3))
    rim = bpy.context.object
    rim.data.energy = 950
    rim.data.color = (0.05, 0.32, 1.0)
    rim.data.size = 2.0
    scene.render.filepath = args.out
    bpy.ops.render.render(write_still=True)


if __name__ == "__main__":
    import mathutils
    main()
