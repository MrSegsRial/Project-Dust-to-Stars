"""Validate source resources directly, or check a packaged port when one is requested."""
import json
import struct
import sys
import zipfile
from pathlib import Path

source = Path(sys.argv[1])
if source.is_dir():
    names = {p.relative_to(source).as_posix() for p in source.rglob("*") if p.is_file()}

    def read(name):
        return (source / name).read_bytes()
else:
    jar = zipfile.ZipFile(source)
    names = set(jar.namelist())
    assert jar.testzip() is None and "dusttostars/DustToStars.class" in names
    assert not any("FoundationsStress" in n or "Test" in n or "empty.nbt" in n
                   or n.startswith("legacy/") for n in names)
    read = jar.read

assert "META-INF/mods.toml" in names
root = "assets/dusttostars/"
data = "data/dusttostars/"
objects = {n: json.loads(read(n)) for n in names if n.endswith(".json")}
translations = objects[root + "lang/en_us.json"]
models = {Path(p).stem for p in objects if p.startswith(root + "models/item/")}
assert {"bronze_assembly", "steam_revolution_assembly", "coal_generator",
        "industrial_cable", "industrial_energy_storage"} <= models
for grade in range(1, 5):
    ram = "m16_" + str(16384 << (grade - 1))
    for chip in (ram, f"p16_{grade}00", f"g16_{grade}00"):
        assert all(prefix + chip in models for prefix in ("print_", "printed_", "functional_", ""))
    ingredients = objects[data + "recipes/" + ram + ".json"]["ingredients"]
    assert ingredients.count({"item": "dusttostars:die_" + ram}) == 4
for key in ("star_quarry_o1", "star_quarry_k1", "star_quarry_s1", "primitive_computer",
            "industrial_assembly_machine", "primitive_photolithography_machine",
            "primitive_ion_implanter", "wafer_dicer"):
    variants = objects[root + "blockstates/" + key + ".json"]["variants"]
    assert len(variants) == 12
    assert variants["facing=north,lit=true"]["model"].endswith(key + "_on")
for key in ("primitive_cable", "electric_furnace", "electric_crusher",
            "basic_energy_storage", "primitive_steam_turbine"):
    recipe = objects[data + "recipes/" + key + ".json"]
    assert recipe["result"]["item"] == "dusttostars:" + key
    if key == "primitive_cable":
        assert recipe["key"]["B"] == {"tag": "minecraft:wool"}
        assert recipe["result"]["count"] == 6


def reference(key):
    if key.startswith("dusttostars:"):
        assert root + "models/" + key.split(":")[1] + ".json" in objects, key


for name in sorted(models):
    state = root + "blockstates/" + name + ".json"
    kind = "block" if state in objects else "item"
    assert f"{kind}.dusttostars.{name}" in translations, name
    if kind == "block":
        assert data + "loot_tables/blocks/" + name + ".json" in objects, name
        obj = objects[state]
        variants = list(obj.get("variants", {}).values()) + [v["apply"] for v in obj.get("multipart", [])]
        assert variants
        for v in variants:
            reference(v["model"])
        assert objects[root + "models/item/" + name + ".json"]["parent"] == "dusttostars:block/" + name

for path, model in objects.items():
    if path.startswith(root + "models/"):
        reference(model.get("parent", ""))
        textures = model.get("textures", {})
        for texture in textures.values():
            if texture.startswith("dusttostars:"):
                png = root + "textures/" + texture.split(":")[1] + ".png"
                size = 32 if Path(png).stem in {
                    "obsidian_side", "obsidian_top", "primitive_computer", "primitive_computer_on"
                } else 16
                assert struct.unpack(">II", read(png)[16:24]) == (size, size), png
        for elem in model.get("elements", []):
            assert all(-16 <= a <= b <= 32 for a, b in zip(elem["from"], elem["to"])), path
            for face in elem["faces"].values():
                assert face["texture"].removeprefix("#") in textures, path
    if path.startswith(data + "recipes/"):
        fields = list(model.get("key", {}).values()) + model.get("ingredients", [])
        for value in fields + [model.get("ingredient", {}), model["result"]]:
            key = value if isinstance(value, str) else value.get("item", "")
            if key.startswith("dusttostars:"):
                assert key.split(":")[1] in models, (path, key)

print(f"Checked {len(models)} inventory models and {len(objects)} JSON resources")
