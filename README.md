# Project Dust to Stars v0.0.4

Minecraft 1.12.2 · Forge 14.23.5.2847 · Java 8

## Primitive Steam Boiler

Place a furnace in the middle of the crafting grid and surround it with eight bronze plates. Make plates with the manual anvil.

1. Right-click the boiler with a water bucket to add 1,000 mB. It holds four buckets.
2. Right-click with an empty hand to see water, heat, steam, three fuel slots and an ash output. Hover over either tank for exact amounts.
3. Load solid furnace fuels such as wood, charcoal or coal. Each burning slot adds 2 °C per second, starting at 20 °C. The bars under the slots show stored burn time on hover.
4. At 100 °C, one burner sustains production. Every second, 10 mB of water becomes 100 mB of steam. Unused fuel time stays in the other burners.
5. Collect one ash per fully burned fuel item from the separate ash slot. Fuels that leave a container, such as lava buckets, are excluded.

The boiler pauses if it runs dry, the 8,000 mB steam tank lacks room for a batch, or the ash slot fills. Extract steam with a Forge fluid pipe on any side, or sneak and right-click with an empty hand to vent up to 1,000 mB. Breaking the boiler drops its slotted items and discards stored fluids, heat and partially burned fuel.

## Build

Run `gradle build` with Gradle 4.9 and Java 8. Install `build/libs/dusttostars-0.0.4.jar` in the Minecraft mods folder.
