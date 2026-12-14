# Project Dust to Stars · The Great Port

**0.3.0D · Industrial Frontier source checkpoint** · Minecraft 1.20.1 · Forge 47.3.0 · Java 17

Use a fresh test world. This branch has survival progression through the first turbine-powered furnace and crusher. For the complete 1.12.2 game, use [Industrial Apex](https://github.com/MrSegsRial/Project-Dust-to-Stars/tree/e3a20e2627dd23b9b1d4549f738b3b13dfac4214). Keep 1.12.2 saves separate. There is no save conversion.

## First test run

This checkpoint is source-only. The previous 0.3.0A artifact predates both steam and electricity. Use the development client task below to play locally.

1. Craft a stone hammer with cobblestone in the first and third columns of the top two rows and three sticks down the center. Upgrade with iron ingots or diamonds in place of cobblestone.
2. Use the hammer on vanilla copper ore or deepslate copper ore and on Dust to Stars tin ore. Each block yields 1–3 dust with 50%, 40% and 10% odds. A pickaxe preserves normal ore drops. You can also combine an ingot with the hammer in a crafting grid for one dust at four durability per craft.
3. Craft three copper dust with one tin dust and smelt the four bronze dust. Copper uses vanilla ingots. There is only one source of copper world generation.
4. Sneak and right-click a vanilla anvil with an ingot. Left-click with the hammer. Stone takes eight hits at least 14 ticks apart, iron takes six at 10 ticks and diamond takes three at six ticks. Left-click without a hammer to retrieve the unfinished ingot. The anvil holds one job per position in each dimension.
5. Surround a bronze plate with four ingots in a cross for a gear. Put plates above and below an empty center with ingots on both sides for two bearings. For a piston put three plates across the top, an ingot in the middle and a bearing below. Finally place a gear above the piston, bearings left and right and a plate underneath. Eight plates around an empty center make a bronze machine casing.

Tin, lead, tungsten and sulfur use biome modifiers in new Overworld stone. Veins start at Y 5–48, 5–32, 5–16 and 8–48 respectively. Copper uses vanilla placement. Tin and lead ore can be smelted. Tungsten and sulfur are reserved for their later machines.

## Building the first steam line

Surround a furnace with eight bronze plates. Put a bronze pump above a water source and join it to the boiler with bronze pipes, or right-click the boiler with a water bucket. Load solid fuel in up to three slots and empty ash from the separate output. Three burners warm it faster. At 100 °C and above one burner sustains 100 mB/s of steam using 10 mB/s of water. Maximum heat is 200 °C. The water and steam capacities are 4,000 and 8,000 mB.

Run bronze pipe to a steam machine. Steam and water share the line. Right-click a valve to switch both. A charged processor holds 2,000 mB, accepts up to 200 mB/s from the line and uses 100 mB/s while working. A blocked output pauses the job. Full idle processors wake on inventory changes. No machine screen needs to stay open.

| Machine | Input → output | Duration |
|---|---|---:|
| Press | Ingot → plate | 2 s |
| Crusher | Ore or raw metal → 2 dust, ingot → 1 dust | 3 s |
| Roller | Ingot → 2 rods, plate → sheet | 2 s |
| Wire cutter | Rod → 2 wires | 1 s |
| Mixer | 3 copper dust + tin dust → 4 bronze dust | 4 s |
| Compressor | 4 matching iron or steel plates → dense plate | 5 s |
| Steam furnace | A furnace input → its smelting result | 5 s |
| Ore washer | Ore or raw metal + 250 mB water → 3 dust | 4 s |

Use seven tank casings plus one controller for a solid 2×2×2 tank (64,000 mB), or 25 casings and one controller for a hollow 3×3×3 tank (256,000 mB). Do not join the walls of neighboring tanks. Each tank accepts a single Forge fluid at a time. Only plain steam feeds bronze steam consumers.

## Coke, steel and automation

Build a hollow 3×3×3 cube with the controller in the middle of the front wall. Use 25 blocks of the specified wall material and leave the center empty.

| Controller | Walls | Batch |
|---|---|---|
| Coke oven | Bricks | 1 coal → coke and coke residue in 15 s |
| Steel smelter | Refractory bricks | 1 iron ingot + 1 coke → 1 steel ingot in 30 s |
| Improved steel smelter | Reinforced casings | 4 iron ingots + 4 coke → 4 steel ingots in 30 s |

Crush stone or cobblestone and coal separately. Combine crushed stone, coal dust and a clay ball to get four fireclay. Smelt fireclay to make refractory bricks. Craft the Steam Revolution Assembly with two steel assemblies, two mechanical bearings, two copper coils, a valve, a steel rotor and a reinforced casing.

Place extraction against a source crate or machine. Connect primitive item pipe to insertion at the destination. Each extractor moves up to eight items per half-second. For sorting, replace an endpoint with a filter. Click inventory items to copy rules and click samples to remove them. Switch between allow and block, or change direction once the buffer is empty. Connect hatches outside a complete kiln wall. Conveyors move cargo in the direction you face during placement. The crate holds 54 stacks.

## Your first electrical circuit

Run a bronze pipe from the boiler to a Primitive Steam Turbine. Connect the turbine to an Electric Furnace or Electric Crusher through at least one Primitive Cable. Branch a cable off to Basic Energy Storage. Machines connect on all faces and never relay power. A battery on the far side of a machine needs its own cable connection.

| Craft | Top row | Middle row | Bottom row |
|---|---|---|---|
| Primitive Steam Turbine | Pipe, steel rotor, pipe | Coil, Steam Revolution Assembly, coil | Pipe, reinforced casing, pipe |
| 6 Primitive Cables | 3 wool of any color | 3 copper wires | Empty |
| Basic Energy Storage | Lead plate, redstone, lead plate | Coil, reinforced casing, coil | Lead plate, redstone, lead plate |
| Electric Furnace or Crusher | Steel plate, coil, steel plate | Cable, matching steam machine, cable | Steel plate, coil, steel plate |

Use bronze pipes, copper coils and primitive cables in these recipes. The turbine converts 100 mB/s of steam to 200 W. A furnace uses 160 W for three seconds per item. A crusher uses 160 W for two seconds. Both support item pipes and pause when the output is blocked. A single turbine can run one continuously and bank 40 W. Basic storage holds 60,000 J. Each primitive cable shares 400 W across all transfers in a tick. A short route through a narrow cable can still throttle a network with a wider parallel route.

The Coal Generator, Industrial Cable and Industrial Energy Storage are available for creative testing. Their survival recipes await the researched assembly system. Coal gives 15 seconds at 600 W and coke gives 30 seconds. Industrial storage holds 600,000 J. Its transfer limit and the industrial cable limit are 4,800 W.

## 0.3.0D · Fabrication and quarry testing

Use Creative to obtain late-game machines, power infrastructure, material inputs and model prints for this checkpoint. Survival progression still ends at the early electric machines. The Computer currently serves as a quarry controller. The full computing stack, research gates and upstream supply chains are pending.

### Making your first P16

Use Industrial Cable and charged Industrial Energy Storage or enough generators for each stage. The new machines draw power only when the grid can deliver a complete tick. Each fabrication stage takes 99 ticks plus one tick per die. The three machines are compact single blocks.

1. Put a silicon wafer, a P16-100 print and photoresist into the Photolithography Machine from left to right. Select density before loading the last ingredient. The machine draws 2,400 W and keeps the print.
2. Insert the resulting printed wafer, sulfuric acid item and redstone dust in the Ion Implanter. It draws 1,800 W. Blank Creative wafers lack a valid lot.
3. Put the functional wafer and one chip casing per die into the Wafer Dicer. It draws 960 W. Leave one free output per processor. Hover over the results for quality, effective speed and defects. Use a functioning P16 CPU for the Computer. G16 graphics processors are also manufacturable.
4. For memory, use a DRAM print. Density locks to four. Combine the four matching dies, one octal substrate and two gold wires in a crafting grid for one 16, 32, 64 or 128 KB module.

| Dies | Success per processor | Quality |
|---|---|---|
| 1 | 98% | 80–100% |
| 2 | 50% | 60–75% |
| 3 | 20% | 40–70% |
| 4 | 10% | 30–60% |

Each wafer gets a persistent lot at exposure. Dicing draws an independent result per processor from that lot. Changing the wafer resets unfinished work.

### Automated mining

Select Drills on the Industrial Assembly Machine. Insert one diamond, two hardened shafts and one precision bearing for two drills. Select the quarry model and load matching quantities of diamond drills, industrial casings and precision bearings. Each assembly takes five seconds at 640 W.

| Model | Each part | Width × length | Power | Time per block |
|---|---:|---|---:|---:|
| O1 | 10 | 32 × 32 | 2,400 W | 4 s |
| K1 | 12 | 24 × 24 | 3,200 W | 2 s |
| S1 | 15 | 16 × 16 | 4,800 W | 1 s |

Install a Word or Expanded Word motherboard, a functioning fabricated P16, a 16-bit RAM module and a Frontier PSU in a Computer. Give it 240 W and run Primitive Data Cable from it to the quarry. Feed the quarry through Industrial Cable. S1 takes the full 4,800 W of one cable and battery, so give the Computer a separate supply.

The pit starts one block down and one block behind the controller. The menu shows a plan of the layer and the head position. Mining snakes across rows down to 64 layers or the world floor. There is no in-world frame renderer. Keep the working area loaded. Unloaded target neighborhoods, a disconnected host or inadequate power pause the job. Empty the 20 slots by hand or with an extraction pipe. If the drops cannot fit, the block stays in place and the saved drops wait for space.

## Verify without packaging

Use a Java 17 JDK and Python 3.9+. On Windows use gradlew.bat. The headless server and source checks do not package a mod JAR.

```sh
./gradlew classes runGameTestServer -x downloadAssets -x jar -x reobfJar
python3 tools/check_port.py src/main/resources
```

For visual checks, run `./gradlew runClient -x jar -x reobfJar`. Check machine fronts, running lamps, six-direction pipe connections, fluid sprites, filter controls and GUI scales. The design targets an i7-7700HQ, 16 GB RAM and Intel HD 630 at minimum, with GTX 1050 as the graphics ceiling. These targets have not been benchmarked on the laptops.

## Remaining migration

* **Industrial** — petroleum, heavy machinery, industrial fluid storage, fabrication and research-gated power recipes.
* **Fabrication** — upstream production of substrates, chemicals and masks, additional assembly recipes and survival unlocks.
* **Computing** — 4-bit and 8-bit parts, full server networks, research, Atlas progression and JEI integration.
* **Integration** — port the relevant regressions, exercise a dedicated server and client, and verify interfaces at several GUI scales.

The [legacy sources and handbook](legacy/1.12.2/) are reference material excluded from the Java 17 build. No Tier 3 content is included.

[Earlier Foundations GameTests and stress results](PORT-TESTS.md)

[Steam Age test results and remaining client checks](STEAM-TESTS.md)
