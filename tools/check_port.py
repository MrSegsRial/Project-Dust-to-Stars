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
for key in ("electric_press", "electric_wire_cutter", "electric_roller", "electric_compressor",
            "electric_ore_washer", "electric_mixer", "component_fabricator", "electronics_assembler",
            "pebf_01", "star_quarry_o1", "star_quarry_k1", "star_quarry_s1", "primitive_computer",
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
                    "primitive_server", "primitive_server_on", "central_research_station",
                    "central_research_station_on", "research_side", "research_top",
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

# Check reachability from the early electrical checkpoint. Repeatable analyses
# supply SD. Server pools may scale horizontally within each architecture.
jobs = objects["dusttostars/bench.json"]
projects = objects["dusttostars/research.json"]
locks = objects["dusttostars/unlocks.json"]
technology_ids = {p["id"] for p in projects if "samples" not in p}
assert set(locks.values()) <= technology_ids, set(locks.values()) - technology_ids
assert all(p["title"].strip() and set(p.get("requires", [])) <= technology_ids for p in projects)
assert max(len(jobs), len(projects)) <= 118  # menu packet uses signed byte values starting at 10
assert len({j["output"] for j in jobs}) == len(jobs)
assert len({p["id"] for p in projects}) == len(projects)
for job in jobs:
    assert job["output"] in models and 0 < len(job["inputs"]) <= 8
    assert all(k in models or k.startswith("minecraft:") for k in job["inputs"])
    assert all(0 < n <= 64 for n in job["inputs"].values())
parts = set(models) - {j["output"] for j in jobs} - {"plastic", "synthetic_rubber"}
for form in ("ingot", "rod", "plate", "sheet", "wire", "gear"):
    parts.discard("tungsten_" + form)
    assert "dusttostars:tungsten_" + form in objects[f"data/forge/tags/items/{form}s/tungsten.json"]["values"]
parts -= {k for k in models if k.startswith(("p16_", "g16_", "die_m16_"))}
bootstrap = {"primitive_server", "server_casing", "central_research_station",
             "primitive_data_cable", "primitive_computer", "computer_casing"}
parts -= bootstrap
platform = {4: {"primitive_motherboard", "primitive_power_supply"},
            8: {"octal_motherboard", "industrial_psu"},
            16: {"word_motherboard", "frontier_psu"}}
tech, sd = set(), set()
while True:
    size = len(parts) + len(tech) + len(sd)
    for job in jobs:
        key = job["output"]
        if key in locks and locks[key] not in tech:
            continue
        if all(i.startswith("minecraft:") or i in parts for i in job["inputs"]):
            parts.add(key)
    for machine, material, result in (
        ("pebf_01", "ore", "ingot"), ("electric_press", "ingot", "plate"),
        ("electric_roller", "ingot", "rod"), ("electric_roller", "plate", "sheet"),
        ("electric_wire_cutter", "rod", "wire"),
    ):
        if {machine, "tungsten_" + material} <= parts:
            parts.add("tungsten_" + result)
    if {"oil_extractor", "heating_tower", "oil_refinery", "primitive_chemical_processor"} <= parts:
        parts.update(("plastic", "synthetic_rubber"))
    if {"primitive_photolithography_machine", "primitive_ion_implanter", "wafer_dicer",
            "photoresist_chemical", "sulfuric_acid", "chip_casing"} <= parts:
        for mask in list(parts):
            if mask.startswith("print_"):
                parts.add(("die_" if "m16_" in mask else "") + mask[6:])
    for device in bootstrap:
        recipe = objects[data + "recipes/" + device + ".json"]
        if all(i["item"].removeprefix("dusttostars:") in parts or i["item"].startswith("minecraft:")
               for i in recipe["key"].values()):
            parts.add(device)
    for project in projects:
        if not set(project.get("requires", [])) <= tech:
            continue
        bits = project.get("bits", 4)
        if not (platform[bits] | {"primitive_server", "central_research_station",
                                  "primitive_data_cable", "fh_01"}) <= parts:
            continue
        if not any(i.startswith(f"p{bits}_") for i in parts):
            continue
        if project.get("gpu") and not any(i.startswith(f"g{bits}_") for i in parts):
            continue
        if not any(i.startswith(f"m{bits}_") for i in parts):
            continue
        if "samples" in project:
            if all(i.startswith("minecraft:") or i in parts for i in project["samples"]):
                sd.update(i for i,n in enumerate(project["sd"]) if n)
        elif all(not n or i in sd for i,n in enumerate(project["sd"])):
            tech.add(project["id"])
    if size == len(parts) + len(tech) + len(sd):
        break
assert {"tungsten_sheet", "advanced_industrial_cable", "tungsten_gear"} <= parts
assert bootstrap <= parts, bootstrap - parts
assert technology_ids <= tech, technology_ids - tech
assert not {j["output"] for j in jobs} - parts, {j["output"] for j in jobs} - parts
print(f"Dependency check reached {len(tech)} technologies and {len(jobs)} bench recipes")
