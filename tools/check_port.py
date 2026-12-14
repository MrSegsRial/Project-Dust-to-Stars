"""Check the actual mod artifact, including resource references the headless server skips."""
import json
import struct
import sys
import zipfile

with zipfile.ZipFile(sys.argv[1]) as jar:
    names = set(jar.namelist())
    assert jar.testzip() is None
    assert "dusttostars/DustToStars.class" in names
    assert "META-INF/mods.toml" in names
    assert not any("FoundationsStress" in n or "FoundationsTest" in n or "empty.nbt" in n or n.startswith("legacy/") for n in names)
    root = "assets/dusttostars/"
    data = "data/dusttostars/"
    objects = {n: json.loads(jar.read(n)) for n in names if n.endswith(".json")}
    translations = objects[root + "lang/en_us.json"]
    models = {p.split("/")[-1][:-5] for p in objects if p.startswith(root + "models/item/")}
    assert "bronze_assembly" in models
    for name in sorted(models):
        state = root + "blockstates/" + name + ".json"
        kind = "block" if state in objects else "item"
        assert f"{kind}.dusttostars.{name}" in translations, name
        if kind == "block":
            assert data + "loot_tables/blocks/" + name + ".json" in objects, name
            assert objects[state]["variants"][""]["model"] == "dusttostars:block/" + name
            assert objects[root + "models/item/" + name + ".json"]["parent"] == "dusttostars:block/" + name
        model = objects[f"{root}models/{kind}/{name}.json"]
        for texture in model["textures"].values():
            path = root + "textures/" + texture.removeprefix("dusttostars:") + ".png"
            assert struct.unpack(">II", jar.read(path)[16:24]) == (16, 16), path
    print(f"Checked {len(models)} inventory models and {len(objects)} JSON resources")
