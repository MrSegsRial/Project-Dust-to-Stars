# Project Dust to Stars v0.0.9

Minecraft 1.12.2 · Forge 14.23.5.2847 · Java 8

In Creative mode, look for the Project Dust to Stars tab with the primitive steam boiler icon. It contains all the mod’s blocks, tools and materials.

The first three rows group tools and resources, steam equipment, then mechanical parts and steelmaking. Below them, items are grouped by metal in processing order. Tungsten is grouped last for late Tier 2. In JEI, search `@dusttostars` to browse the mod. No JEI dependency is required.

## Steam machines

Run bronze pipes from a boiler or a completed steam tank controller to any machine face. Use at least one pipe. Sneak while placing a pipe against a machine. Right-click the machine and put metal in the left slot. Collect the result on the right.

| Machine | One input | Output | Steam per job | Time |
| --- | --- | --- | ---: | ---: |
| Steam Press | Ingot | 1 plate | 200 mB | 2 s |
| Steam Crusher | Ore | 2 dusts | 300 mB | 3 s |
| Steam Crusher | Ingot | 1 dust | 300 mB | 3 s |
| Steam Roller | Ingot | 2 rods | 200 mB | 2 s |
| Steam Roller | Plate | 1 sheet | 200 mB | 2 s |
| Steam Wire Cutter | Rod | 2 wires | 100 mB | 1 s |

The machines process iron, gold, copper, tin, lead, bronze, tungsten and steel. Bronze and steel have no ore blocks. Smelt each dust into one ingot. Crushing tungsten ore now gives a route to tungsten ingots. Make your first steel ingots in the steel smelter.

The orange arrow shows job progress. The vertical gauge on the left shows the 2,000 mB internal steam reserve. Connected machines draw up to 200 mB per second even while idle, until full. A charged machine can keep working after disconnecting the pipe. Each running machine needs 100 mB per second, the output of one continuously boiling boiler. If steam runs out or the output slot is blocked, progress pauses. Replacing the input with another material resets progress. Each machine has its own working sound. Every completed job releases a white puff and a hiss from the front. Breaking a machine drops its items and loses buffered steam and progress.

### Mechanical parts and machine recipes

Use the manual anvil for your first plates. These parts need no steam.

- **Gear** — surround a matching plate with four ingots in a cross. Works with all eight metals.
- **Bearing** — put plates above and below the empty center and ingots on the left and right. Makes two. Use iron or bronze throughout.
- **Piston** — place three plates along the top, an ingot in the middle and a bearing below it. Use iron or bronze throughout.
- **Bronze machine casing** — surround an empty center with eight bronze plates.

For each steam machine, place a bronze machine casing in the center, bronze pipes on either side and bronze plates in all four corners. Fill the remaining two positions as follows.

| Machine | Top center | Bottom center |
| --- | --- | --- |
| Steam Press | Bronze piston | Iron plate |
| Steam Crusher | Iron gear | Iron piston |
| Steam Roller | Bronze gear | Bronze bearing |
| Steam Wire Cutter | Shears | Iron bearing |

## Coke and steel

Build two hollow 3×3×3 cubes. Each needs 25 wall blocks and one controller. Leave the central block empty and put the controller in the center of a vertical face. Place it from outside so the front faces you. Right-click it to see progress, remaining time and missing requirements.

| Structure | Walls | Input | Output | Time |
| --- | --- | --- | --- | --- |
| Coke Oven | Brick blocks | 1 coal | 1 coke | 15 s |
| Steel Smelter | Refractory bricks | 1 iron ingot + 1 coke | 1 steel ingot | 30 s |

Craft the coke oven controller by surrounding a furnace with eight brick blocks. Use regular coal, not charcoal.

For the smelter, crush stone or cobblestone into crushed stone and coal into coal dust in the Steam Crusher. Mix one clay ball, one crushed stone and one coal dust anywhere on the crafting grid for four fireclay. Fire each fireclay in a furnace for one refractory brick block. Eight batches yield 32 blocks, enough for the shell and controller.

Craft the steel smelter controller with a furnace in the center, four refractory bricks in the corners, iron gears above and below, and iron pistons on the left and right. Neither structure requires steam. Ingredients are consumed only when a job finishes. Incomplete walls, missing ingredients or blocked output pause the timer.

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

Run `gradle build` with Gradle 4.9 and Java 8. Install `build/libs/dusttostars-0.0.9.jar` in the Minecraft mods folder.
