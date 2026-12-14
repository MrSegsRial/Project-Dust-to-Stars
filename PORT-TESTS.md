# Forge 1.20.1 · 0.3.0A verification

[GitHub Actions](https://github.com/MrSegsRial/Project-Dust-to-Stars/actions/runs/49293464508) built the checkpoint and passed five required Forge GameTests. The local Java 17 build also passed the same five tests, then seven with the opt-in load profile enabled. Later test harness and documentation changes leave the shipped gameplay unchanged.

## Reproduce locally

From the project root with Java 17 and Python 3.9 or later, run the following in order. Let the test server finish saving before inspecting its region files.

```sh
./gradlew build runGameTestServer -x downloadAssets -PfoundationsStress
python3 tools/check_port.py build/libs/dusttostars-0.3.0A.jar
python3 tools/check_test_world.py
```

The headless run skips client asset downloads. The JAR check passed for 27 inventory models and 110 JSON resources including references to 16×16 textures. The test classes and empty test room are excluded from the artifact.

## Load profile

Linux, Corretto 17.0.21, Forge 47.3.0, AMD EPYC 9V74 host, two CPU quota and 8 GiB container limit. These synchronous batches execute inside Forge GameTest. The measurements are elapsed batch times. They cannot predict game tick rate or client FPS.

* 64 waves of 4,096 concurrent anvil orders at distinct signed coordinates. Each wave compressed the half-finished orders to NBT in memory and restored them. Tests covered duplicate insert, cooldown after restore, early completion, cancellation, double collection and leftover orders.
* 262,144 ingots reserved, 229,376 plates produced and 32,768 ingots returned. Zero missing or extra outputs. Total 1.931 s. The 64 compressed NBT round trips took 17.27 ms median, 37.69 ms p95 and 50.83 ms maximum. The largest burst exceeded one 50 ms tick budget. The measurement includes synchronous test compression and decompression of the entire batch.
* 65,536 Forge loot evaluations across copper, deepslate copper and tin plus 65,536 crafting lookups, result and remainder checks. 1,024 stone hammers exhausted after exactly 64 crafting uses each. One, two and three dust drops occurred 32,931, 26,081 and 6,524 times. Total 13.803 s. The fixture reuses a crafting grid and supplies ingredients independently. Loot evaluations do not simulate player block breaking or tool wear.
* After the server stopped, the region scan found 662 full Overworld chunks. Tin occurred in 662 chunk palettes, lead in 657, tungsten in 387, sulfur in 661 and vanilla copper in 662. The scan checks saved names, not vein counts or precise heights. Expect seed-dependent results.

## Still to verify

Client rendering, actual mouse interactions, multiplayer, and laptop performance need separate checks. The tests use anvil job data and real Forge recipes and loot tables. They do not simulate thousands of players. The old industrial benchmark depends on the steam, electrical, computing and logistics implementations that still need porting.
