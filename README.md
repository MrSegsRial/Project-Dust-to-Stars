# Project Dust to Stars · The Great Port

**0.3.0A development checkpoint** · Minecraft 1.20.1 · Forge 47.3.0 · Java 17

Use a fresh test world. This branch has the first survival path through bronze assembly. For the complete 1.12.2 game, use [Industrial Apex](https://github.com/MrSegsRial/Project-Dust-to-Stars/tree/e3a20e2627dd23b9b1d4549f738b3b13dfac4214). Keep 1.12.2 saves separate. There is no save conversion.

## First test run

Download the [0.3.0A development artifact](https://github.com/MrSegsRial/Project-Dust-to-Stars/actions/runs/49293464508/artifacts/16755150016) from Actions, extract `dusttostars-0.3.0A.jar` and place it in a clean Forge 47.3.0 mods folder. No other mods are required.

1. Craft a stone hammer with cobblestone in the first and third columns of the top two rows and three sticks down the center. Upgrade with iron ingots or diamonds in place of cobblestone.
2. Use the hammer on vanilla copper ore or deepslate copper ore and on Dust to Stars tin ore. Each block yields 1–3 dust with 50%, 40% and 10% odds. A pickaxe preserves normal ore drops. You can also combine an ingot with the hammer in a crafting grid for one dust at four durability per craft.
3. Craft three copper dust with one tin dust and smelt the four bronze dust. Copper uses vanilla ingots. There is only one source of copper world generation.
4. Sneak and right-click a vanilla anvil with an ingot. Left-click with the hammer. Stone takes eight hits at least 14 ticks apart, iron takes six at 10 ticks and diamond takes three at six ticks. Left-click without a hammer to retrieve the unfinished ingot. The anvil holds one job per position in each dimension.
5. Surround a bronze plate with four ingots in a cross for a gear. Put plates above and below an empty center with ingots on both sides for two bearings. For a piston put three plates across the top, an ingot in the middle and a bearing below. Finally place a gear above the piston, bearings left and right and a plate underneath. Eight plates around an empty center make a bronze machine casing.

Tin, lead, tungsten and sulfur use biome modifiers in new Overworld stone. Veins start at Y 5–48, 5–32, 5–16 and 8–48 respectively. Copper uses vanilla placement. Tin and lead ore can be smelted. Tungsten and sulfur are reserved for their later machines.

## Build and verify

Run with a Java 17 JDK. On Windows use gradlew.bat.

```sh
./gradlew build runGameTestServer -x downloadAssets
python3 tools/check_port.py build/libs/dusttostars-0.3.0A.jar
./gradlew runClient
```

The GameTest suite exercises actual recipe lookup, hammer loot, normal pickaxe drops, crafting wear, placed feature registration, anvil NBT and assembly output. The package check covers model references, 16×16 textures, translations and exclusion of test fixtures. Manual checks still include multiplayer interactions, natural vein distribution, creative tab appearance and performance on integrated graphics.

## Remaining migration

* **Steam** — boiler, water, cached transport, machines, steelmaking, automation and their interfaces.
* **Industrial** — power, petroleum, fabrication, universal tanks and quarry operation.
* **Computing** — rated parts, data networks, servers, research, Atlas progression and JEI integration.
* **Integration** — port the relevant regressions, exercise a dedicated server and client, then benchmark the combined system.

The [legacy sources and handbook](legacy/1.12.2/) are reference material excluded from the Java 17 build. No Tier 3 content is included.

[Forge GameTests and stress results](PORT-TESTS.md)
