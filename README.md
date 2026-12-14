# Project Dust to Stars · The Great Port

**0.3.0F · Computing and research source checkpoint** · Minecraft 1.20.1 · Forge 47.3.0 · Java 17

Use a fresh test world. Start with steam and electricity, then build a small research network to unlock industrial machinery. For the complete 1.12.2 game, use [Industrial Apex](https://github.com/MrSegsRial/Project-Dust-to-Stars/tree/e3a20e2627dd23b9b1d4549f738b3b13dfac4214). Keep 1.12.2 saves separate. There is no save conversion.

## First test run

This checkpoint is source-only. The previous 0.3.0A artifact predates both steam and electricity. Use the development client task below to play locally.

1. Craft a stone hammer with cobblestone in the first and third columns of the top two rows and three sticks down the center. Upgrade with iron ingots or diamonds in place of cobblestone.
2. Use the hammer on vanilla copper ore or deepslate copper ore and on Dust to Stars tin ore. Each block yields 1–3 dust with 50%, 40% and 10% odds. A pickaxe preserves normal ore drops. You can also combine an ingot with the hammer in a crafting grid for one dust at four durability per craft.
3. Craft three copper dust with one tin dust and smelt the four bronze dust. Copper uses vanilla ingots. There is only one source of copper world generation.
4. Sneak and right-click a vanilla anvil with an ingot. Left-click with the hammer. Stone takes eight hits at least 14 ticks apart, iron takes six at 10 ticks and diamond takes three at six ticks. Left-click without a hammer to retrieve the unfinished ingot. The anvil holds one job per position in each dimension.
5. Surround a bronze plate with four ingots in a cross for a gear. Put plates above and below an empty center with ingots on both sides for two bearings. For a piston put three plates across the top, an ingot in the middle and a bearing below. Finally place a gear above the piston, bearings left and right and a plate underneath. Eight plates around an empty center make a bronze machine casing.

Tin, lead, tungsten and sulfur use biome modifiers in new Overworld stone. Veins start at Y 5–48, 5–32, 5–16 and 8–48 respectively. Copper uses vanilla placement. Tin and lead ore can be smelted. Sulfur ore goes into the Ore Washer. Tungsten processing is pending.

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

Electrical Engineering unlocks the Coal Generator, Industrial Cable and Industrial Energy Storage at the electronics workbench. Coal gives 15 seconds at 600 W and coke gives 30 seconds. Industrial storage holds 600,000 J. Its transfer limit and the industrial cable limit are 4,800 W.

## First research network

1. Craft the electronics workbench. Across the top put copper wire, copper plate and copper wire. Put a crafting table between steel plates in the middle and an iron rod in each bottom corner.
2. Type part of an item name and press Enter. The arrows cycle through matching recipes. Clear the search to browse all 104 entries. Hover over empty slots for exact counts, load ingredients in order, then click Assemble once per step. Changing recipes resets unfinished work. The bench also handles 8-bit assembly in this checkpoint.
3. Make a Server and a Central Research Station. Connect them with Primitive Data Cable and give both their own electrical connections. The station draws 40 W while researching. The Server draws power according to its installed hardware.
4. Start with a primitive motherboard, P4-100, M4-32, primitive power supply and FH-01 in the Server. Install a second FH-01 in the station. A Server needs free disk space for scratch data. Station disks hold the actual Scientific Data at one byte per point. Computers have two drive bays, Servers six and stations four.
5. Select **Bronze gearing**, place a bronze gear in the first sample slot and click Queue. Add **Electrical Engineering** next. The analysis yields 12 materials and 60 electrical points. The unlock spends 8 and 30 respectively. The station commits samples or data on completion. Unlocks apply across the world.
6. Hover over the project name to see costs and queue order. Select a queued project to move it up or remove it. Removing the running project discards its progress. Up to eight distinct jobs can wait. Unplugging the data cable pauses work. Reconnect to resume. Add compatible Servers for up to 3× speed.

## Petroleum and materials

Use the electronics workbench for survey tools and processing machines. Industrial processing uses single blocks in this checkpoint.

### From a surface survey to plastic

1. In newly generated Overworld terrain, right-click the Oil Reserve Sensor. It checks loaded chunks within 64 horizontal blocks for underground fields and reports X, Z, depth and remaining volume. The simpler Oil Detector gives direction and distance. Both have a three-second cooldown. A field starts with 1,000,000 mB. Generation attempts one placement in roughly twelve chunks between Y −24 and 24, in stone or deepslate.
2. Put the Oil Extractor on the surface directly over the indicated column. Feed the machines with industrial power cables. Join their fluid ports with Steel Fluid Pipes or place them against one another. Each well debits 500 mB per completed operation.
3. Connect the Heating Tower, Oil Refinery and Primitive Chemical Processor. Give the refinery storage for both fuels. Producers send to machines before tanks. They try to export up to 1,000 mB every ten ticks. A backed-up output pauses the refinery.
4. The Industrial Fluid Tank has ten independent 32,000 mB compartments. The Massive Fluid Tank shares 1,024,000 mB across ten compartments. The Page button switches between groups of five. Receive accepts deliveries. Send supplies consumers or another receiving tank. A compartment holds one Forge fluid and tag combination.
5. Select Plastic or Rubber on the primitive processor. Use item extraction on its output. Use separate processors for simultaneous production. The mode button locks during a job.

| Machine | One operation | Power | Time |
|---|---|---:|---:|
| Oil Extractor | 500 mB crude oil | 320 W | 2 s |
| Heating Tower | 1,000 mB crude → 1,000 mB heated crude | 700 W | 5 s |
| Oil Refinery | 1,000 mB heated crude → 400 mB gasoline + 350 mB diesel + 250 mB feedstock | 800 W | 5 s |
| Primitive Chemical Processor | 200 mB feedstock → 4 plastic or synthetic rubber | 320 W | 2 s |
| Chemical Processor | 200 mB feedstock + catalyst + plastic or synthetic rubber → 2 Aether-G or Flux-D additives | 320 W | 2 s |
| Chemical Mixer | 900 mB matching fuel + 100 mB feedstock + 1 additive → 1,000 mB performance fuel | 640 W | 10 s |
| Electrolysis Plant | 1,000 mB water → 2,000 mB hydrogen + 1,000 mB oxygen | 2,400 W | 30 s |

Craft Fuel Catalyst with two coke residue, one coal dust and one copper dust. Aether-G works with gasoline and Flux-D with diesel. These are fictional game recipes. Set the engines to Premium only to reserve incoming standard fuel for blending. Previously accepted fuel remains available. The S.T.G-01A holds 8,000 mB and supplies 1,200 W at 60,000 or 90,000 J per bucket. The S.T.G-01B holds 12,000 mB and supplies 1,800 W at 150,000 or 225,000 J per bucket.

Place the Industrial Pump above a water source and join it to the steel network. It uses 160 W while supplying up to 4,000 mB/s. Both electrolysis outputs must have room before a job can advance.

### Preparing wafers and parts

Crush Nether quartz into silica dust. Use the Electric Furnace for raw silicon, the Ore Washer with 250 mB water for purified silicon, then the Electric Furnace again for a silicon ingot. Steam rolling yields four wafers. The Steam Wire Cutter converts each wafer to a primitive silicon die. The Ore Washer also converts a sulfur ore into three sulfur.

The Industrial Assembly Machine has 29 selections. Use the arrows, then hover over empty input slots for ingredients and counts. It makes contacts, connectors, cables, alloy, mechanical parts, insulated coils, etched dies, photoresist, chip casings, fictional sulfuric acid and all twelve reusable prints. Early rubber uses a clay ball and green dye. Industrial cable uses that early rubber to avoid depending on petroleum for the first cable.

## Fabrication and quarry testing

The Computer controls quarries. Research uses Servers. Use the workbench for machine recipes and the powered assembly machine for supported components. For a quick Creative test, fabricate a genuine processor before connecting the quarry.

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

Select Diamond Drill on the Industrial Assembly Machine. Insert one diamond, two hardened shafts and one precision bearing for two drills. Select the quarry model and load matching quantities of diamond drills, industrial casings and precision bearings. Each assembly takes five seconds at 640 W.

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

* **Industrial** — surface seeps, heavy multiblocks, industrial steam and tungsten.
* **Fabrication** — dedicated automated electronics production and additional assembly recipes.
* **Computing** — Atlas screens, JEI integration and further research balancing.
* **Integration** — verify a full survival playthrough, multiplayer and interfaces at several GUI scales. The dependency checker assumes early materials, repeatable analyses and enough compatible Servers. It does not simulate sustained power or throughput.

The [legacy sources and handbook](legacy/1.12.2/) are reference material excluded from the Java 17 build. No Tier 3 content is included.

[Earlier Foundations GameTests and stress results](PORT-TESTS.md)

[Steam Age test results and remaining client checks](STEAM-TESTS.md)

[Computing GameTests and client screenshots](docs/0.3.0F/)
