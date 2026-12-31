#!/usr/bin/env python3
"""Builds app/src/main/assets/body/body.bin from BodyParts3D STL files.

Source: https://github.com/Kevin-Mattheus-Moerman/BodyParts3D (assets/BodyParts3D_data)
Usage:  python3 tools/build_body_model.py <BodyParts3D_data dir>
Needs:  numpy, fast-simplification
"""
import json
import re
import struct
import sys
from pathlib import Path

import fast_simplification
import numpy as np

# key -> part names; "{s}" becomes "right" and "left".
MUSCLES = {
    "trap_upper": ["descending part of {s} trapezius"],
    "trap_middle": ["transverse part of {s} trapezius"],
    "trap_lower": ["ascending part of {s} trapezius"],
    "delt_front": ["clavicular part of {s} deltoid"],
    "delt_side": ["acromial part of {s} deltoid"],
    "delt_rear": ["spinal part of {s} deltoid"],
    "pec_upper": ["clavicular part of {s} pectoralis major"],
    "pec_mid": ["sternocostal part of {s} pectoralis major"],
    "pec_lower": ["abdominal part of {s} pectoralis major"],
    "biceps_long": ["long head of {s} biceps brachii"],
    "biceps_short": ["short head of {s} biceps brachii"],
    "brachialis": ["{s} brachialis"],
    "triceps_long": ["long head of {s} triceps brachii"],
    "triceps_lateral": ["lateral head of {s} triceps brachii"],
    "triceps_medial": ["medial head of {s} triceps brachii"],
    "brachioradialis": ["{s} brachioradialis"],
    "wrist_flexor": ["{s} flexor carpi radialis"],
    "wrist_extensor": ["{s} extensor carpi radialis longus", "{s} extensor digitorum"],
    "lats": ["{s} latissimus dorsi"],
    "teres_major": ["{s} teres major"],
    "infraspinatus": ["{s} infraspinatus muscle"],
    "rhomboid": ["{s} rhomboid major"],
    "erector": ["{s} longissimus thoracis", "{s} iliocostalis thoracis"],
    "serratus": ["{s} serratus anterior"],
    "abs": ["{s} rectus abdominis"],
    "obliques": ["{s} external oblique"],
    "neck": ["{s} sternocleidomastoid"],
    "glute_max": ["{s} gluteus maximus"],
    "glute_med": ["{s} gluteus medius"],
    "tfl": ["{s} tensor fasciae latae"],
    "sartorius": ["{s} sartorius"],
    "rectus_femoris": ["{s} rectus femoris"],
    "vastus_lateral": ["{s} vastus lateralis"],
    "vastus_medial": ["{s} vastus medialis"],
    "adductor_long": ["{s} adductor longus"],
    "adductor_magnus": ["{s} adductor magnus"],
    "gracilis": ["{s} gracilis"],
    "biceps_femoris": ["long head of {s} biceps femoris", "short head of {s} biceps femoris"],
    "semitendinosus": ["{s} semitendinosus"],
    "semimembranosus": ["{s} semimembranosus"],
    "gastroc_medial": ["medial head of {s} gastrocnemius"],
    "gastroc_lateral": ["lateral head of {s} gastrocnemius"],
    "soleus": ["{s} soleus"],
    "tibialis": ["{s} tibialis anterior"],
    "fibularis": ["{s} fibularis longus"],
}
# Drawn for context only; not selectable.
BONES = re.compile(
    r"\b(humerus|radius|ulna|femur|tibia|fibula|patella|hip bone|sacrum|clavicle|scapula|mandible|"
    r"body of sternum|frontal bone|parietal bone|occipital bone|temporal bone|maxilla|zygomatic bone|"
    r"metacarpal bone|metatarsal bone|thoracic vertebra|lumbar vertebra|cervical vertebra|rib|"
    r"calcaneus|talus|cuboid bone|scaphoid|capitate|hamate|lunate)$|^(proximal|middle|distal) phalanx of"
)


def read_stl(path):
    data = path.read_bytes()
    count = struct.unpack_from("<I", data, 80)[0]
    assert len(data) == 84 + count * 50, f"{path} is not a binary STL"
    triangles = np.frombuffer(data, dtype=np.dtype([("n", "<f4", 3), ("v", "<f4", 9), ("a", "<u2")]), offset=84)
    points = triangles["v"].reshape(-1, 3)
    vertices, index = np.unique(points, axis=0, return_inverse=True)
    return vertices.astype(np.float32), index.reshape(-1, 3).astype(np.int32)


def merge(meshes):
    offset, vertices, faces = 0, [], []
    for v, f in meshes:
        vertices.append(v)
        faces.append(f + offset)
        offset += len(v)
    return np.concatenate(vertices), np.concatenate(faces)


def main(source):
    source = Path(source)
    rows = [line.rstrip("\n").split("\t") for line in (source / "parts_list_e.txt").open()][1:]
    files = {name: source / "stl" / f"{part}.stl" for part, name in rows if (source / "stl" / f"{part}.stl").exists()}

    def part(name, budget):
        v, f = read_stl(files[name])
        if len(f) > budget:
            v, f = fast_simplification.simplify(v, f, 1 - budget / len(f))
        return v, f

    meshes = []
    for key, patterns in MUSCLES.items():
        meshes.append((key, merge([part(p.format(s=s), 1400) for p in patterns for s in ("right", "left")])))
    meshes.append(("bone", merge([part(n, 350) for n in sorted(files) if BONES.search(n)])))

    everything = np.concatenate([m[1][0] for m in meshes])
    low, high = everything.min(0), everything.max(0)
    centre = (low + high) / 2
    scale = (high - low).max() / 2
    header, body = [], bytearray()
    for key, (v, f) in meshes:
        v = (v - centre) / scale
        # Source axes are Z up and -Y forward; WebGL wants Y up and +Z forward.
        v = np.stack([v[:, 0], v[:, 2], -v[:, 1]], axis=1)
        # Split so every chunk can use 16-bit indices.
        step = 20000
        for start in range(0, len(f), step):
            faces = f[start:start + step]
            used, local = np.unique(faces, return_inverse=True)
            positions = np.round(v[used] * 32767).astype("<i2").tobytes()
            indices = local.reshape(-1).astype("<u2").tobytes()
            header.append({"key": key, "vertices": len(used), "indices": faces.size, "offset": len(body)})
            body += positions + b"\0" * (len(positions) % 4)
            body += indices + b"\0" * (len(indices) % 4)
    head = json.dumps(header, separators=(",", ":")).encode()
    head += b" " * (-len(head) % 4)
    out = Path(__file__).resolve().parent.parent / "app/src/main/assets/body/body.bin"
    out.write_bytes(struct.pack("<I", len(head)) + head + body)
    triangles = sum(h["indices"] for h in header) // 3
    print(f"{out}: {out.stat().st_size / 1e6:.2f} MB, {triangles} triangles, {len(meshes) - 1} muscles")


if __name__ == "__main__":
    main(sys.argv[1])
