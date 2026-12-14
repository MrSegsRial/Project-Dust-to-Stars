"""Read the 1.20.1 GameTest server's saved Overworld region files without loading chunks.

Counts full chunks containing ore palette entries, not ore block counts or veins.
Run only once the GameTest server has stopped and flushed the region files.
"""
from collections import Counter
from pathlib import Path
import zlib


def string_field(key, value):
    return b"\x08" + len(key).to_bytes(2, "big") + key + len(value).to_bytes(2, "big") + value


ores = ("dusttostars:tin_ore", "dusttostars:lead_ore", "dusttostars:tungsten_ore",
        "dusttostars:sulfur_ore", "minecraft:copper_ore")
seen = Counter()
full = 0
for path in Path("run/gameTestServer/world/region").glob("*.mca"):
    region = path.read_bytes()
    for offset in range(0, 4096, 4):
        start = int.from_bytes(region[offset:offset + 3], "big") * 4096
        if not start:
            continue
        length = int.from_bytes(region[start:start + 4], "big")
        if region[start + 4] != 2:
            raise ValueError(f"Unexpected compression in {path} at {start}")
        chunk = zlib.decompress(region[start + 5:start + 4 + length])
        if string_field(b"Status", b"minecraft:full") not in chunk:
            continue
        full += 1
        for ore in ores:
            if string_field(b"Name", ore.encode()) in chunk:
                seen[ore] += 1

print(f"Checked {full} full chunks")
for ore in ores:
    print(f"{ore} in {seen[ore]} chunks")
    assert seen[ore], f"No evidence of {ore} in this test world"
