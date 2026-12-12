# Project Dust to Stars v0.0.5

Minecraft 1.12.2 · Forge 14.23.5.2847 · Java 8

## Primitive Steam Boiler

Place a furnace in the middle of the crafting grid and surround it with eight bronze plates. Make plates with the manual anvil.

1. Right-click the boiler with a water bucket to add 1,000 mB. A splash confirms each refill. It holds four buckets.
2. Right-click with an empty hand to see water, heat, steam, three fuel slots and an ash output. Hover over either tank for exact amounts.
3. Load solid furnace fuels such as wood, charcoal or coal. Each burning slot adds 1.5 °C per second on average, starting at 20 °C. The bars under the slots show stored burn time on hover.
4. At the 100 °C marker, one burner sustains production and continues heating up to 200 °C. Every second, 10 mB of water becomes 100 mB of steam. Unused fuel time stays in the other burners.
5. Collect one ash per fully burned fuel item from the separate ash slot. Fuels that leave a container, such as lava buckets, are excluded.

The boiler pauses if it runs dry, the 8,000 mB steam tank lacks room for a batch, or the ash slot fills. Extract steam with a Forge fluid pipe on any side, or sneak and right-click with an empty hand to vent up to 1,000 mB. Breaking the boiler drops its slotted items and discards stored fluids, heat and partially burned fuel.

## Bronze pipes and steam tanks

| Craft | Top row | Middle row | Bottom row | Yield |
| --- | --- | --- | --- | --- |
| Bronze Pipe | BBB | ... | BBB | 8 |
| Steam Tank Casing | .B. | BGB | .B. | 4 |
| Steam Tank Controller | .P. | CRC | .P. | 1 |

B = bronze plate, G = glass block, P = bronze pipe, C = casing, R = redstone dust. A dot means an empty slot.

| Tank | Casings | Controllers | Capacity |
| --- | ---: | ---: | ---: |
| Solid 2×2×2 | 7 | 1 | 64,000 mB |
| Hollow 3×3×3 | 25 | 1 | 256,000 mB |

Place the controller anywhere on the outside. Leave the center of the large tank empty. Keep separate tanks from touching face to face. Right-click the controller to check assembly and stored steam.

Sneak while placing a bronze pipe against the boiler. Run at least one pipe from any boiler face to the controller. Pipes connect in all six directions and can branch. Each boiler sends up to 200 mB per second to the nearest available tanks, searching up to 256 loaded pipes. A full tank stops accepting steam. Use Forge fluid extraction on the controller to draw steam out.

A missing casing pauses access without losing steam. Repair the shell to resume. Breaking the controller discards its steam.

## Build

Run `gradle build` with Gradle 4.9 and Java 8. Install `build/libs/dusttostars-0.0.5.jar` in the Minecraft mods folder.
