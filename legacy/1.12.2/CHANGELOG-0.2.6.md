# v0.2.6 · Heavy Industry

Minecraft 1.12.2 · Forge 14.23.5.2847 · Java 8 · optional JEI

## Playing the update

- Use the new **Oil Reserve Sensor** on the surface. Unlock it through Underground Oil Surveying. The sensor identifies a column with buried oil and reports depth and remaining volume. It ignores seeps and unloaded terrain. The original Oil Detector still provides a rough bearing.
- Place the two-block Oil Extractor above the field. The controller shows depth, shared remaining oil, rated flow, power, local crude and status. Each completed cycle checks the field again before crediting 500 mB.
- Place the 2 × 2 × 1 Primitive Chemical Processor once. Refine crude, then switch to plastic or synthetic rubber after Synthetic Materials. The dedicated Chemical Processor can still run a separate synthesis line.
- Construct the solid 3 × 4 × 3 P.E.B.F-01 after Tungsten Metallurgy. Connect item and power infrastructure to the controller. [Construction and recipes](INDUSTRIALIZATION.md#tungsten-metallurgy)
- Hover over electrical, data, item and fluid infrastructure for transfer ratings or the limiting endpoint. The tooltips describe design limits. The network monitors report measured activity.
- New machinery uses static directional models with active and inactive faces. The 39 secondary block types have no tile entities. Validation uses the regional revision cache. Unloaded parts awaiting dismantling are recorded per dimension and repaired after their chunk loads.

## Migration and fixes

Back up your save. Replace the mod on both client and server. Use the regular JAR from the build archive.

- Old extractors keep their compact form and use the updated well logic. To use the new pumpjack, drain the buffer and place the machine again with clearance above it. Existing Primitive Oil Processors remain usable. Their recipe and JEI listing are retired.
- Industrial and Advanced SSDs keep their item IDs, stored data and drive behavior. They are absent from recipes, Creative and JEI. Existing HDDs are unchanged.
- Both new technologies follow all earlier entries in the saved research bit order. No research reset is needed.
- Removed tungsten shortcuts through shared ore, dust, steam, manual plate and crafting recipes. Electric processing preserves existing steel and tungsten component selection order. Tungsten gear assembly now checks research.
- Reserved processor fluids return to the correct channel during a mode change. Dismantling a casing preserves the controller inventory. Deferred repairs check the expected part and orientation before changing a block.

## Verification

The local Java 8 Gradle 4.9 build passed. JUnit ran 102 passing tests with the JEI API and 100 passing tests without JEI. Two opt-in load tests were skipped per suite. The separate full-scale industrial simulation was outside this update.

The Forge test world exercised four horizontal rotations, formation and invalidation, 600-tick processing, research locks, inventory NBT, buried oil versus seep-only targets, shared depletion, legacy extractor clearance, both polymer recipes and chunk-boundary cleanup after serialization. Tests checked the 39 secondary block types against Minecraft state mapping, cable labels, hidden items, JEI registration and construction descriptions. The packaged archive passed ZIP integrity checks. All 579 JSON resources parsed and model and texture references resolved.

The targeted cache test repeated validation 72,000 times per orientation on a formed furnace. The 288,000 unchanged checks made zero further block-state reads. These are direct validation calls in a test world. They do not measure client FPS or whole-world tick time.

## In-game checks

A live client and an actual upgraded multiplayer save were not exercised. Check pumpjack movement clearance, vessel silhouettes, furnace seams and indicator contrast under resource packs. Inspect controller and research screens at small GUI scales and JEI descriptions in a real client. Test placement near claims with the server's protection plugins. Use the exposed controller for all automation.
