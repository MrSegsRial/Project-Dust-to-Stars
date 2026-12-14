# Project Dust to Stars · Industrial Age handbook
**0.2.9 · Forge 14.23.5.2847 · Minecraft 1.12.2 · Java 8**

Back up your world and replace the previous mod file on both sides. JEI is optional. Search `@dusttostars` for products. This guide uses default settings and 20 ticks per second.

[Foundations](#foundations) · [Steam](#steam) · [Electricity](#electricity) · [Discovery](#discovery) · [Petroleum](#petroleum) · [Fabrication](#fabrication) · [Quarries](#quarries) · [Fluids](#fluids) · [Troubleshooting](#troubleshooting) · [Research directory](#research-directory) · [Recipe directory](#recipe-directory)

## Foundations

Open the purple Star Atlas. Drag its map, scroll to zoom and click an icon to read its goal. In Tier 2 follow the power and computing trunk to the lab, then branch into metallurgy, manufacturing and petroleum. Claim parent rewards first. Qualifying items seen in your inventory since installing this version count even after you place them. Pick up older machines once if necessary. Claims never spend the target item. A failed chip does not qualify. Research is shared by the world and quest credit belongs to the player.

Craft a stone hammer. Mine copper and tin with it or combine a hammer with an ingot for dust. Mix three copper dust with one tin dust and smelt the four bronze dust. Sneak and right-click a vanilla anvil with a bronze ingot. Strike it with your hammer and collect the plate. Repeat for your first boiler. For starter rubber combine a clay ball with cactus green for two rubber. Smelt cactus to get the dye. Advanced insulation and the final assembly use synthetic rubber.

## Steam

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

The controller has a single Forge fluid compartment. Right-click for the fluid gauge or sneak-click for a short reading. Bronze steam loads only pull untagged steam. Drain a different fluid through a compatible Forge handler before reconnecting steam.

## Steam machines

Run bronze pipes from a boiler or a completed steam tank controller to any machine face. Use at least one pipe. Sneak while placing a pipe against a machine. Right-click the machine and put metal in the left slot. Collect the result on the right.

| Machine | Input | Output | Steam per job | Time |
| --- | --- | --- | ---: | ---: |
| Steam Press | Ingot | 1 plate | 200 mB | 2 s |
| Steam Crusher | Ore | 2 dusts | 300 mB | 3 s |
| Steam Crusher | Ingot | 1 dust | 300 mB | 3 s |
| Steam Roller | Ingot | 2 rods | 200 mB | 2 s |
| Steam Roller | Plate | 1 sheet | 200 mB | 2 s |
| Steam Wire Cutter | Rod | 2 wires | 100 mB | 1 s |
| Steam Mixer | 3 copper dust + 1 tin dust | 4 bronze dust | 400 mB | 4 s |
| Steam Compressor | 4 iron or steel plates | 1 matching dense plate | 500 mB | 5 s |
| Steam Furnace | Smeltable item | Furnace recipe output | 500 mB | 5 s |
| Ore Washer | Ore + 250 mB water | 3 dusts | 400 mB | 4 s |

The machines process iron, gold, copper, tin, lead, bronze and steel. Bronze and steel have no ore blocks. Smelt each dust into one ingot. Process tungsten ore only in the P.E.B.F-01. Make your first steel ingots in the steel smelter.

The orange arrow shows job progress. The vertical gauge on the left shows the 2,000 mB internal steam reserve. Connected machines draw up to 200 mB per second even while idle, until full. A charged machine can keep working after disconnecting the pipe. Each running machine needs 100 mB per second, the output of one continuously boiling boiler. If steam runs out or the output slot is blocked, progress pauses. Replacing the input with another material resets progress. Each machine has its own working sound. Every completed job releases a white puff and a hiss from the front. Breaking a machine drops its items and loses buffered steam and progress.

## Coke and steel

Build two hollow 3×3×3 cubes. Each needs 25 wall blocks and one controller. Leave the central block empty and put the controller in the center of a vertical face. Place it from outside so the front faces you. Right-click it to see progress, remaining time and missing requirements.

| Structure | Walls | Input | Output | Time |
| --- | --- | --- | --- | --- |
| Coke Oven | Brick blocks | 1 coal | 1 coke + 1 coke residue | 15 s |
| Steel Smelter | Refractory bricks | 1 iron ingot + 1 coke | 1 steel ingot | 30 s |
| Improved Steel Smelter | Reinforced casings | 4 iron ingots + 4 coke | 4 steel ingots | 30 s |

Combine four coke residues in a square for one charcoal. To automate steel, set one extractor to coke and a second one to residue on separate output hatches. Route only coke and iron into the smelter.

Craft the coke oven controller by surrounding a furnace with eight brick blocks. Use regular coal, not charcoal.

For the smelter, crush stone or cobblestone into crushed stone and coal into coal dust in the Steam Crusher. Mix one clay ball, one crushed stone and one coal dust anywhere on the crafting grid for four fireclay. Fire each fireclay in a furnace for one refractory brick block. Eight batches yield 32 blocks, enough for the shell and controller.

Craft the steel smelter controller with a furnace in the center, four refractory bricks in the corners, iron gears above and below, and iron pistons on the left and right. These structures require no steam. Ingredients are consumed only when a job finishes. Incomplete walls, missing ingredients or blocked output pause the timer.

### First automatic line

1. Place a **storage crate** and load it with iron ore. Each crate holds 54 stacks.
2. Sneak-place a **Primitive Extraction Pipe** on the crate and a **Primitive Insertion Pipe** on the ore washer. Connect them with at least one **Primitive Item Pipe**.
3. Place a **bronze pump** directly over a still water source. Connect it to the washer and boiler using bronze pipes. The pump leaves the source intact and moves up to 500 mB/s. Water and steam use separate channels in the same pipes. Right-click a **bronze valve** in the line to close or reopen both channels.
4. Connect a steam furnace, roller and wire cutter to the steam line. One fully heated boiler sustains one continuously working machine. Add a steam tank to handle bursts.
5. Connect the item outputs as shown below. For each arrow use a separate pair of end pipes joined by item pipes, or a line of conveyors. Keep separate item lines from touching. You can share one bronze fluid network across the whole line.

```text
Ore crate → Washer → Steam furnace → Roller → Wire cutter → Wire crate
  1 ore     3 dusts     3 ingots      6 rods     12 wires
```

Machines accept valid inputs and release only their products. A boiler accepts solid fuel and releases ash. Use a second line to collect ash. A backup at the output pauses processing without wasting steam on the blocked job.


### Advanced assemblies

Make mechanical bearings from iron bearings, steel rods and steel plates. Use them with steel gears, iron pistons and dense steel plates for steel assemblies. Each reinforced casing recipe yields four. Upgrade a steel smelter controller using two steel assemblies, two dense steel plates and four reinforced casings. Build the new 3×3×3 shell from another 25 reinforced casings.

Craft a steel rotor from four steel sheets around a mechanical bearing. Wrap eight copper wires around an iron rod for two copper coils. The final **Steam Revolution Assembly** uses this grid.

| Left | Center | Right |
| --- | --- | --- |
| Copper coil | Bronze valve | Copper coil |
| Steel assembly | Steel rotor | Steel assembly |
| Mechanical bearing | Reinforced casing | Mechanical bearing |


## Electricity

1. Feed a Primitive Steam Turbine via bronze pipe.

2. Connect the turbine to an **Electric Furnace** with at least one **Primitive Cable**. Sneak while placing cables against a machine. Attach **Basic Energy Storage** to the same cable as a branch. Machines accept connections on all faces. They do not relay electricity, so keep the cable run continuous.
3. Right-click each block to inspect its buffer and rated power. Put iron ore in the furnace's left slot or feed it through the existing item pipes. Extract ingots from the right slot. A blocked output pauses work. Cutting power lets the furnace use its reserve before it pauses. Changing the input material resets progress.
4. Stored energy, steam and job progress survive saving and reloading. Breaking a block drops its inventory and clears the internal buffers.

| Block | Standard rating | Capacity or job |
| --- | --- | --- |
| Primitive Steam Turbine | 100 mB/s of steam produces 200 W | 2,000 mB steam and 2,000 J |
| Primitive Cable | 400 W shared across transfers | Lossless |
| Basic Energy Storage | 400 W combined charge and discharge | 60,000 J |
| Electric Furnace | 160 W | 60 ticks (3 s), 480 J per item, 960 J buffer |

One watt is one joule per second. At 20 ticks per second the turbine produces 10 J per tick and the furnace spends 8 J per active tick. With steady steam and room in storage, one furnace leaves 40 W for storage. Active loads take priority. Surplus charges storage, then furnace reserves. Batteries cannot charge one another. The turbine stops consuming steam when its buffer fills.


Industrial Cable carries 4,800 W per segment. Industrial Energy Storage holds 600,000 J and transfers up to 4,800 W. A Primitive Cable segment still limits the route to its configured rating. At 20 TPS, a 600 W source delivers 30 J per tick.

| Generator | Output | Fuel at full load |
|---|---|---|
| Coal Generator | 600 W | 1 coal per 15 s or coke per 30 s |
| S.T.G-01A | 1,200 W | 20 mB/s gasoline or 13⅓ mB/s Performance Gas Fuel |
| S.T.G-01B | 1,800 W | 12 mB/s diesel or 8 mB/s Performance Diesel Fuel |
| Industrial Steam Turbine | 2,400 W | 600 mB/s steam via Bronze Pipe, equivalent to six default boilers at full output |

Advanced Industrial Cable carries 12,000 W. Check the weakest shared segment with the Electrical Network Monitor. Generation follows demand and available buffer space.

### From quartz to four dies

| Step | Input | Machine | Output |
| --- | --- | --- | --- |
| 1 | Nether Quartz | Steam or Electric Crusher | Silica Dust |
| 2 | Silica Dust | Electric Furnace | Raw Silicon |
| 3 | Raw Silicon | Ore Washer with 250 mB water | Purified Silicon |
| 4 | Purified Silicon | Electric Furnace | Silicon Ingot |
| 5 | Silicon Ingot | Steam Roller | 4 Silicon Wafers |
| 6 | One wafer per job | Steam Wire Cutter | 4 Primitive Silicon Dies in total |

Save some wafers for diodes. The two silicon heating steps require the Electric Furnace. The Electric Crusher accepts the same inputs as the Steam Crusher. Its defaults are 160 W, 960 J of storage and 40 ticks per job, or 320 J. Adjust `crusherWatts`, `crusherBufferJoules` and `crusherTicks` under `electricity`. To craft it, use the Electric Furnace grid below with a Steam Crusher in place of the Steam Furnace.


## Discovery

Use the Primitive Electronics Workbench. Select a product and match its ingredient slots. Click through the listed work steps. Assemble a P4, matching motherboard, RAM and PSU. Read quality and draw on the finished parts. Upgrade cooling and PSU before adding a power-hungry GPU. Computers have two disk bays, servers six and stations four. CPU and board architecture must match. Use 8-bit servers to research the fab and 16-bit servers for the final branch. A computer controls quarries, while servers supply research performance.

## First shift

1. Power a Server and the Central Research Station and join them with Primitive Data Cable. Install a rated 4-bit board, CPU, RAM and adequate power supply in the Server. Fit an FH-01 with 64 free bytes or better. The station draws 5 W on standby and 40 W while working.
2. Open **Find → Material → Iron structure**, add two iron ingots and select **Analyze**. The station awards 48 Material SD. Open the Discovery Atlas and spend 32 on Advanced Metallurgy. Analyze a bronze gear for Engineering SD, then unlock Electrical Engineering.
3. Drag the Atlas left to reveal the later branches. The mouse wheel zooms. Build a Coal Generator and Industrial Cable, then develop oil processing alongside circuitry. Complete the automation, advanced power and 8-bit branches to manufacture upgraded boards.
4. In JEI, search `@dusttostars` and hover over a product for its required research. Locked recipes remain visible. Unlocks apply across the world. Electrical machines placed in Creative can run unattended without research. This permission stays with the placed block across saves and grants no world research. Survival placements still require research, even if a Creative player views them. Machines from older saves use the world's default game mode when placement information is missing. To test an older locked machine in a Survival world, empty it and place it again in Creative.

## Queue a research program

In the Discovery Atlas select a Tier 2 node, open **Queue**, then choose **+ Add**. Return to the Atlas to add more. The queue holds eight distinct technologies per station. The arrows change priority, **x** removes a planned project and the title selects its details. Hover over a row or the Atlas title for rewards. The queue also shows remaining time, current acceleration, estimated shares of effective CPU/GPU performance and bandwidth limits. These are model estimates.

The lab checks for the first eligible job every half second while idle. A missing prerequisite, SD shortage or insufficient server pool leaves a queued project waiting. A running job keeps its place through resource interruptions. Pause or cancel from the laboratory. SD is spent once at completion. Discoveries made elsewhere are removed from the queue. Analyses still require a manual start and samples.

## How to size a server farm

An online Server contributes effective CPU, GPU and memory after board losses and cooling. The slowest memory sets the network latency. Server drives need **twice the job RAM** in free space. Non-full drives pool read and write bandwidth. Use other bays to archive SD if the server pool is short. One SD occupies one byte. Open **Disk**, choose a bay and category, and use **Read** to move data to the station or **Write** to archive it. Computers can control the lab remotely.

The four equal stages use CPU, then a 25/75 CPU/GPU mix, CPU again, then a 50/50 mix. Each processor ratio caps at 3×. For analyses, CPU acceleration starts above the larger of 120 kHz and the listed minimum. An optional GPU uses 60 KFLOPS as its reference. Simulation needs half the job RAM in bytes per second of write bandwidth at 1×. Validation needs the full amount in read bandwidth. Slow disks can extend a job beyond its base time.

**Example** · 8-bit Hardware Manufacturing takes 10 minutes with 400 effective kHz, 320 KFLOPS, 256 B RAM within 950 ns, 512 B free and enough bandwidth. At 1.2 MHz and 960 KFLOPS with at least 768 B/s read and 384 B/s write, it takes 3 minutes 20 seconds. Extra servers can run separate networks for parallel jobs. Each connected network advances one job at a time.

The browser estimates a complete run at current performance. Supply interruptions pause progress. Samples and SD are spent on completion. Cancel discards progress. Archive SD before breaking a station.


### Disk ratings

| Model | Capacity B | Read B/s | Write B/s | Extra W |
|---|---:|---:|---:|---:|
| FH-01 |128|32|16|0|
| FH-02 |512|128|64|0|
| FH-03 |2048|512|256|0|
| Industrial HDD |16384|2048|1024|4|
| Advanced HDD |65536|4096|2048|6|
| FH-06 |262144|8192|4096|8|
| FH-07 |1048576|16384|8192|12|

## Industrial logistics

Hover over cables and pipes for their transfer specifications. Primitive Cable defaults to 400 W per segment and Industrial Cable carries 4,800 W. Primitive Data Cable has no separate bandwidth cap. Check the Data Network Monitor for drive throughput in bytes per second. Fluid flow depends on connected endpoints. Multiple item extractors may share passive pipes and insertion endpoints.


Place an Industrial Extraction Pipe against the source inventory. Extend the line with Industrial Item Pipes. Attach an Industrial Insertion Pipe to the destination. Lines accept mixed primitive and industrial segments. Each industrial extractor can send 16 items every ten ticks, up to 32 items/s after priming. Primitive extractors still move at most eight per pulse. The extractor sets the rate. Destination capacity, stack limits and filters may lower it.

The Industrial Filter Pipe acts as an endpoint. Choose insertion or extraction and an allow or block list. Click inventory items to copy rules, click a rule to remove it, or clear all nine. Empty rules pass everything. Drain buffered items before changing direction. The Large Storage Crate exposes all 108 slots to logistics. Use buttons 1 and 2 to show 54 slots at a time. Clear your cursor before changing pages. Shift-click deposits into the visible page.

## Automated factory

Click a machine title marked **[+]** to search by product or ingredient. Scroll longer lists and press Escape to close. Steam and electric furnace indexes show reference recipes. Processing follows the input. On the industrial machines, choose a row or change the recipe by clicking the left or right end of the product row. Match the preview counts. Connect Primitive Insertion Pipes to inputs and Primitive Extraction Pipes to outputs. Clear incompatible inputs before switching. Each electrical production machine below draws 320 W during operation.

| Machine | Seconds | Use |
|---|---|---|
| Electric Press | 0.8 | Ingot to plate |
| Electric Roller | 0.8 | Rods, sheets and silicon wafers |
| Electric Wire Cutter | 0.4 | Wire and silicon dies |
| Electric Mixer | 1.6 | 3 copper dust and 1 tin dust to 4 bronze dust |
| Electric Compressor | 2 | 4 steel or iron plates to a dense plate |
| Electric Ore Washer | 1.6 | Ore or raw silicon plus 250 mB water from a Bronze Pump through Bronze Pipe |
| Component Fabricator | 1.5 | Workbench component recipes, including contacts, passives, semiconductors, boards, gates and substrates. Also cuts a wafer into a die |
| Electronics Assembler | 5 | Rated 4-bit and 8-bit CPUs, GPUs, RAM and motherboards |

The Electric Furnace can also convert one dense steel plate into one Industrial Alloy after Advanced Metallurgy. Tungsten processing is exclusive to the electrical machines above.

The Industrial Assembly Machine uses 320 W for three seconds per mechanical recipe. Use the Electronics Assembler for automated board production and the later memory modules.

## Petroleum

### Finding oil

1. Unlock **Petroleum Science**. Build the Oil Detector on the Electronics Workbench. Right-click to scan loaded terrain within 64 horizontal blocks. Repeat after three seconds. The signal reports a compass sector, horizontal distance, approximate Y and remaining buckets. If the signal says Below, try the column under your feet and the adjacent blocks.
2. In new terrain, look for dark patches with a blue sheen on exposed grass, dirt or sand. Roughly one in four successful underground generation attempts is eligible for a surface pool. The surface must also be suitable. Pools are solid seep blocks, up to 3×3. They do not flow or fill buckets directly.
3. Research **Underground Oil Surveying** after Petroleum Science. At the Electronics Workbench combine an Oil Detector, two Copper Coils, one Data Connector and two Steel Plates. Right-click the Oil Reserve Sensor **on the surface**. It checks for actual buried deposit blocks within 64 horizontal blocks in loaded terrain. It ignores surface seeps. Move to the indicated X and Z, wait three seconds and scan for **Drill here**. The depth is relative to your current feet. Move aside before placing the extractor.
4. Put the Oil Extractor on the surface in that column. Keep one empty block above it for the beam. You can also use the original direct seep connection. Connect power and fluid pipes at the base. The well needs no tunnel. A standard field supplies 1,000 buckets. Fields generated with a seep supply 2,000. Each completed batch debits 500 mB. Working several wells shortens the field's lifetime. Connect steel pipes to drain the local buffer.
5. Natural v0.2.4 deposits use the original seed and coordinates and start with the standard allowance when first detected or tapped. There is no terrain regeneration. Old artificial deposits away from a natural field cannot produce oil. Depleted records persist. Deposit and seep items cannot be placed.

Reserve space for a 2×4×2 refinery, 3×3×2 Chemical Processor and 3×3×3 Chemical Mixer. Dimensions are width × height × depth. The compact 2×2×1 Primitive Chemical Processor only makes polymers. Research Synthetic Materials and the refining branch first. The refinery itself uses a primitive processor, three industrial casings, eight steel fluid pipes, four copper coils and two logic boards. It needs no plastic or synthetic rubber to bootstrap. Build another processor to turn 200 mB feedstock into four plastic or four synthetic rubber at 320 W in two seconds.

### Steam and water

Place an Industrial Pump over a still water block and connect Industrial Cable. It supplies up to 4,000 mB/s through bronze pipes and draws 160 W only when delivering water. A free industrial compartment can buffer 32,000 mB of water. Check that the destination has space before troubleshooting power.

Place the Industrial Boiler once with two blocks of width, three of height and two of depth clear. Facing its front, leave space to your left and behind the controller. Attach lines to the controller. Connect bronze pipes for steam and water, steel fluid pipes for crude and liquid fuel, and item pipes for furnace fuel. Extract empty fuel containers at the output slot. Solid fuel is used first. A furnace burn tick supplies 20 J in this model.

Use the arrows or **Search** to switch modes. Switching restarts progress. Stored inputs remain available.

| Mode | Consumes | Produces | Energy |
|---|---|---|---|
| Steam Production | 120 mB/s water | 1,200 mB/s steam | 6,000 J/s of fuel |
| Oil Heating | 1,000 mB crude | 1,000 mB heated crude in 7 s | 5,600 J of fuel |
| Electric Heating Tower | 1,000 mB crude | 1,000 mB heated crude in 5 s | 700 W for 5 s, or 3,500 J |

The tower processes 40% more oil per second and 60% more per joule. Heated crude is its own fluid. It stays heated while stored. A boiler can supply two Industrial Steam Turbines if the line has sufficient water and fuel.

### Petroleum line

1. Supply the Oil Extractor over a finite field. Use steel fluid pipes to connect an oil heater, the Oil Refinery and an Industrial Fluid Tank. Use industrial electrical cables for each powered machine.
2. The refinery consumes 1,000 mB heated crude over five seconds at 800 W. Each batch yields 400 mB gasoline, 350 mB diesel and 250 mB chemical feedstock. Drain all three channels to avoid a blocked output.
3. Unlock High-Performance Fuels. Craft Fuel Catalyst at the Electronics Workbench. In the **Chemical Processor**, select the additive recipe. Supply feedstock from the Oil Refinery to the Primitive Chemical Processor for plastic and rubber.
4. Route the additive output to the Chemical Mixer with item pipes. Connect the shared steel fluid line. Search for the corresponding blend. Both blends consume **640 W for 10 seconds**, or **6,400 J**. The input slot consumes one additive at completion. Base fuel alone cannot start a batch.
5. On a shared fuel line, select **Performance fuel intake** on the generator to leave standard fuel for the mixer. Intake selection controls new deliveries. Fuel already accepted can finish burning. The default accepts both compatible grades. Use separate generators for the two families.

| Machine | Inputs per batch | Output |
|---|---|---|
| Chemical Processor | 200 mB feedstock, 1 Fuel Catalyst, 1 Plastic | 2 Aether-G Additives |
| Chemical Processor | 200 mB feedstock, 1 Fuel Catalyst, 1 Synthetic Rubber | 2 Flux-D Additives |
| Chemical Mixer | 900 mB gasoline, 100 mB feedstock, 1 Aether-G | 1,000 mB Performance Gas Fuel |
| Chemical Mixer | 900 mB diesel, 100 mB feedstock, 1 Flux-D | 1,000 mB Performance Diesel Fuel |

These are fictional in-game recipes. The extra energy requires fresh materials from outside the electrical network. Neither generator produces oil, feedstock or additives.

| Engine | Tank | Fuel | J per bucket | Full-load rate |
|---|---:|---|---:|---:|
| S.T.G-01A | 8,000 mB | Gasoline | 60,000 | 20 mB/s |
| S.T.G-01A | 8,000 mB | Performance Gas Fuel | 90,000 | 13⅓ mB/s |
| S.T.G-01B | 12,000 mB | Diesel | 150,000 | 12 mB/s |
| S.T.G-01B | 12,000 mB | Performance Diesel Fuel | 225,000 | 8 mB/s |

Both grades deliver the same rated power within a family. Performance grades run 50% longer. Steel pipes draw fuel in small batches on demand. Compatible Forge fluid inputs can fill the internal buffer. Stored fuel energy carries over across ticks and saves.

## Tungsten metallurgy

Open **Layers** on the P.E.B.F-01. Click a layer or press 1–4 to display its top view. The bottom edge faces the player. Back or Escape returns to production.

1. Complete **8-bit Hardware Manufacturing**, bring an 8-bit server online, then **Tungsten Metallurgy**. Use the Electronics Workbench to assemble a **P.E.B.F-01** from 4 Industrial Casings, 4 Precision Bearings, 4 Insulated Coils, 4 Logic Boards, 4 Industrial Cables, 8 Dense Steel Plates and 2 Electric Furnaces.
2. Build a solid 3 × 4 × 3 structure. Place the controller facing outward in the middle of the bottom front row. Fill the remaining 35 positions, including the core, with Reinforced Casings. The shape forms automatically. Each layer below is a top view with the front at the bottom.

```text
Base    Layer 2    Layer 3    Roof
RRR       RRR        RRR      RRR
RRR       RRR        RRR      RRR
RCR       RRR        RRR      RRR
```

3. Connect power and item pipes directly to C. Use Industrial Cable for 3,200 W. A continuous supply of one Industrial Steam Turbine and one fueled S.T.G-01A gives 3,600 W. Each ore takes 600 ticks at full supply and uses 96,000 J. You can remove a casing to pause and replace it to resume. Keep the controller in place to retain progress.
4. Feed Tungsten Ore directly. Steam processing, ordinary furnaces, washing and crushing cannot refine it. Existing tungsten dust stays in your save. It has no smelting recipe.
5. Use the Electric Press for a plate, the Electric Roller for two rods per ingot or one sheet per plate, and the Electric Wire Cutter for two wires per rod. The Industrial Assembly Machine makes one gear from four ingots and a plate. All require Tungsten Metallurgy.

## Fabrication

Find yellow sulfur ore in fresh Overworld stone. Generation makes five attempts per chunk with starting heights Y 8–48 when ore generation is enabled. Use a stone pickaxe or better. Select sulfur in the Electric Ore Washer. One ore plus 250 mB water yields three sulfur at 320 W in 1.6 seconds. On the workbench one sulfur, one silica dust and one glowstone dust make four fictional Sulfuric Acid items after fab research.

1. Expose one silicon wafer with one model-specific print and one photoresist in the 5×3×3 photolithography machine at 2,400 W. The print stays in the machine. Select density before starting.
2. Transfer the printed wafer to the 4×2×3 ion implanter at 1,800 W. Add one acid item and redstone. Keep the original lot through both steps.
3. Load the functional wafer and one casing per chip in the 1×2×1 dicer at 960 W. Keep enough outputs free. Each stage takes 99 + density ticks. The dicer draws a separate result for each processor from the saved lot. Reloading the same lot reproduces its results. DRAM uses density four and yields four dies for module assembly.

| Density | Success per CPU or GPU | Quality | Expected working chips per wafer |
|---|---:|---:|---:|
| 1 | 98% | 80–100% | 0.98 |
| 2 | 50% | 60–75% | 1.00 |
| 3 | 20% | 40–70% | 0.60 |
| 4 | 10% | 30–60% | 0.40 |

Use one for reliability and speed grade. Two offers a small expected yield gain and a chance of two usable chips. Three and four have more attempts but lower expected yield and quality. They remain a balance concern. No probabilities changed.

## Quarries

Build diamond drills and research automated mining. Place the controller with the work area behind it. Connect it through data cable to an online 16-bit **Computer**. Provide a continuous electrical route and place an extraction endpoint on the controller. Each model has 20 slots and scans at most 32 candidate cells per tick.

| S.T.A.R. | Footprint | Seconds per block | W | J per mined block |
|---|---|---:|---:|---:|
| O1 | 32×32 | 4 | 2400 | 9600 |
| K1 | 24×24 | 2 | 3200 | 6400 |
| S1 | 16×16 | 1 | 4800 | 4800 |

Mining snakes across successive layers from one below the controller down to 64 blocks or world bottom. It skips air, liquids, tile entities, reserves, machine cells and unbreakable blocks. Power loss, unavailable host, full output or unloaded working area pauses mining. Keep the target and its immediate neighbors loaded. The cursor and partial work survive saves.

## Fluids

The Industrial Fluid Tank has ten 32,000 mB compartments. The Massive Fluid Tank occupies 3×5×3 and shares 1,024,000 mB across ten compartments. Each holds one Forge fluid and tag combination. Drain an existing compartment to accept an eleventh type. Use Forge fill and drain for external mods. Steel pipes link industrial tank controllers. Turn **Send** on at the source and leave it off at the receiving tank. Up to 1,000 mB moves per scheduled transfer. Normal machines can still request their own inputs. Tank compatibility does not change machine recipes.

The 3×3×3 Electrolysis Plant needs 1,000 mB water and 2,400 W for 600 ticks (72,000 J). Each fictional batch makes 2,000 mB hydrogen and 1,000 mB oxygen. Provide storage on steel pipes or drain through Forge. The two 8,000 mB outputs need room for the entire batch. A blocked output pauses work. Use the Industrial Pump or a water compartment for inputs.

## Industrial Apex

Finish the quarry, large storage and high-performance fuel projects. Research Industrial Apex with an online 16-bit server, 4,800 effective kHz, 4,000 KFLOPS, 16,384 B RAM and 32,768 B free workspace. Supply 120 SD of each kind. The base duration is ten minutes. Use the Industrial Assembly Machine recipe below. Claim the final Star Atlas reward to reveal an empty Tier 3 category.

## Troubleshooting

* **Generator idle** — check a real load, cable rating, battery room, fuel type and loaded chunks. A full generator buffer stops fuel use. Closing the screen has no effect on scheduled work.
* **Research waiting** — compare the job's architecture with the best online server, check prerequisites, available SD, disk space and the slowest RAM. A busy network can advance only one project.
* **No machine output** — check structure, research, selected recipe, exact item counts and all output channels. Clear incompatible stacks before changing recipes. Keep other plant cells free at placement.
* **No oil** — scan loaded terrain from the surface and confirm the column with the reserve sensor. Natural fields are finite. Explore fresh chunks after depletion.
* **No quest credit** — claim earlier nodes, complete the world research and move the item to your own inventory. A display stack without valid ratings or a wafer without its lot is insufficient.

## Research directory

SD order is Material / Engineering / Computational. Each row shows the base time in seconds and minimum effective kHz, KFLOPS and RAM bytes. A dash means no explicit limit. Analysis awards SD and technology spends it. Technology keys match the recipe directory.

| Key | Project | Samples or parents | SD | Base s | Bits | kHz | KFLOPS | RAM B | Max ns |
|---|---|---|---|---|---|---|---|---|---|
| iron | Iron structure | 2 × iron ingot | 48 / 0 / 0 | 300 | — | 60 | 0 | 32 | — |
| steel | Steel microstructure | 2 × steel ingot | 120 / 24 / 0 | 360 | — | 90 | 0 | 32 | — |
| bronze | Bronze gearing | 1 × bronze gear | 12 / 60 / 0 | 300 | — | 60 | 0 | 32 | — |
| coil | Coil inductance | 1 × copper coil, 1 × iron rod | 0 / 108 / 0 | 360 | — | 90 | 0 | 64 | — |
| wafer | Wafer geometry | 2 × silicon wafer | 0 / 0 / 48 | 330 | — | 60 | 0 | 32 | — |
| transistor | Transistor response | 2 × transistor, 1 × diode | 0 / 24 / 120 | 420 | — | 120 | 60 | 64 | — |
| board | Circuit diagnostics | 1 × primitive circuit board, 2 × capacitor, 2 × resistor, 4 × copper contact | 0 / 72 / 240 | 480 | — | 180 | 100 | 128 | 1100 |
| metals | Advanced Metallurgy | — | 32 / 0 / 0 | 300 | — | 60 | 0 | 32 | — |
| power | Electrical Engineering | — | 8 / 30 / 0 | 330 | — | 80 | 0 | 32 | — |
| silicon | Semiconductor Engineering | metals, power | 30 / 16 / 16 | 420 | — | 120 | 60 | 64 | — |
| theory | Computational Theory | power | 0 / 20 / 32 | 420 | — | 140 | 80 | 96 | 1250 |
| circuits | Advanced Circuit Design | silicon, theory | 20 / 40 / 56 | 480 | — | 220 | 160 | 128 | 1050 |
| eight | Foundations of 8-bit Computing | circuits | 32 / 60 / 96 | 540 | — | 350 | 300 | 256 | 900 |
| alloy_test | Alloy fatigue | 2 × industrial alloy | 180 / 72 / 0 | 420 | — | 150 | 60 | 64 | — |
| polymer_test | Polymer stress | 3 × plastic | 120 / 180 / 0 | 450 | — | 200 | 90 | 96 | — |
| bearing_test | Bearing endurance | 1 × precision bearing | 40 / 220 / 0 | 480 | — | 240 | 120 | 128 | — |
| logic_test | Logic validation | 1 × logic board | 0 / 80 / 260 | 540 | — | 300 | 210 | 192 | — |
| die_test | Die inspection | 2 × etched die | 60 / 40 / 400 | 600 | — | 380 | 300 | 256 | — |
| petroleum | Petroleum Science | metals | 40 / 20 / 0 | 360 | — | 100 | 0 | 64 | — |
| industry | Industrial Manufacturing | metals, power | 60 / 60 / 8 | 390 | — | 120 | 60 | 64 | — |
| oil | Oil Extraction and Processing | petroleum, industry | 40 / 80 / 20 | 420 | — | 160 | 80 | 96 | — |
| synthetic | Synthetic Materials | oil | 80 / 60 / 30 | 450 | — | 200 | 100 | 128 | — |
| precision | Precision Engineering | industry, silicon | 60 / 100 / 40 | 450 | — | 220 | 120 | 128 | — |
| advanced_power | Advanced Power Systems | precision, synthetic | 100 / 120 / 50 | 480 | — | 300 | 150 | 192 | 950 |
| automation | Automated Electronics | precision, synthetic, circuits | 80 / 140 / 160 | 540 | — | 330 | 240 | 256 | 950 |
| manufacturing8 | 8-bit Hardware Manufacturing | eight, automation, advanced_power | 100 / 160 / 300 | 600 | — | 400 | 320 | 256 | 950 |
| survey | Underground Oil Surveying | petroleum | 50 / 70 / 20 | 360 | — | 160 | 80 | 96 | — |
| tungsten | Tungsten Metallurgy | manufacturing8 | 180 / 200 / 300 | 600 | 8 | 1000 | 700 | 512 | 850 |
| thermal | Advanced Steam Engineering | industry, oil | 60 / 80 / 40 | 420 | — | 180 | 110 | 128 | — |
| flow | Industrial Fluid Handling | thermal | 75 / 100 / 56 | 456 | — | 220 | 145 | 128 | — |
| refining | Petroleum Refinement | flow, synthetic, circuits | 90 / 120 / 72 | 492 | — | 260 | 180 | 256 | — |
| ignition | Compression Ignition Technology | refining, precision | 105 / 140 / 88 | 528 | — | 300 | 215 | 256 | — |
| advanced_chem | Advanced Chemical Processing | refining, precision | 120 / 160 / 104 | 564 | — | 340 | 250 | 256 | — |
| performance | High-Performance Fuels | advanced_chem, ignition, advanced_power | 135 / 180 / 120 | 600 | — | 380 | 285 | 256 | — |
| fab | Advanced Semiconductor Manufacturing | manufacturing8, advanced_chem | 80 / 100 / 90 | 540 | 8 | 1000 | 800 | 4096 | — |
| word | 16-bit Computing | fab | 80 / 100 / 90 | 540 | 8 | 1000 | 800 | 4096 | — |
| dram | Dynamic Memory Technology | word | 80 / 100 / 90 | 540 | 8 | 1000 | 800 | 4096 | — |
| transmission | Advanced Electrical Transmission | tungsten | 80 / 100 / 90 | 540 | 8 | 1000 | 800 | 4096 | — |
| quarry | Automated Mineral Extraction | dram, transmission | 80 / 100 / 90 | 540 | 16 | 4000 | 3000 | 16384 | — |
| electrolysis | Electrolysis | dram, flow | 80 / 100 / 90 | 540 | 16 | 4000 | 3000 | 16384 | — |
| reservoirs | Large-Scale Fluid Storage | electrolysis | 80 / 100 / 90 | 540 | 16 | 4000 | 3000 | 16384 | — |
| apex | Industrial Apex | quarry, reservoirs, performance | 120 / 120 / 120 | 600 | 16 | 4800 | 4000 | 16384 | — |

## Recipe directory

Machine unlocks apply in addition to the listed product gate. Quantities are per operation. Dicer processor rows show density one. Scale casing cost and chip count with density. Prints are reusable.

### Crafting table

Rows are separated by slashes. Dots are blank. A dash indicates a shapeless mix.

| Output | Grid | Key or ingredients | Gate |
|---|---|---|---|
| 1 × basic_energy_storage | LDL / CHC / LDL | L = lead_plate, D = redstone, C = copper_coil, H = reinforced_casing | — |
| 1 × bronze_assembly | .G. / RPR / .B. | G = bronze_gear, R = bronze_bearing, P = bronze_piston, B = bronze_plate | — |
| 2 × bronze_bearing | .P. / I.I / .P. | P = bronze_plate, I = bronze_ingot | — |
| 4 × bronze_dust | — | 3 × copper dust, 1 × tin dust | — |
| 1 × bronze_gear | .I. / IPI / .I. | I = bronze_ingot, P = bronze_plate | — |
| 1 × bronze_machine_casing | BBB / B.B / BBB | B = bronze_plate | — |
| 8 × bronze_pipe | BBB / ... / BBB | B = bronze_plate | — |
| 1 × bronze_piston | PPP / .I. / .B. | P = bronze_plate, I = bronze_ingot, B = bronze_bearing | — |
| 1 × bronze_pump | .P. / TAT / .C. | P = bronze_piston, T = bronze_pipe, A = bronze_assembly, C = bronze_machine_casing | — |
| 2 × bronze_valve | .G. / TBT / .R. | G = bronze_gear, T = bronze_pipe, B = bronze_plate, R = bronze_bearing | — |
| 1 × central_research_station | QGQ / BCB / PDP | Q = quartz_block, G = glass, B = primitive_circuit_board, C = reinforced_casing, P = steel_plate, D = data_connector | — |
| 1 × coke_oven | BBB / BFB / BBB | B = brick_block, F = furnace | — |
| 1 × coal | RR / RR | R = coke_residue | — |
| 1 × computer_casing | SSS / .H. / SSS | S = steel_plate, H = reinforced_casing | — |
| 2 × copper_coil | WWW / WRW / WWW | W = copper_wire, R = iron_rod | — |
| 1 × copper_gear | .I. / IPI / .I. | I = copper_ingot, P = copper_plate | — |
| 1 × diamond_hammer | MSM / MSM / .S. | M = diamond, S = stick | — |
| 1 × electric_crusher | SCS / EFE / SCS | S = steel_plate, C = copper_coil, E = primitive_cable, F = steam_crusher | — |
| 1 × electric_furnace | SCS / EFE / SCS | S = steel_plate, C = copper_coil, E = primitive_cable, F = steam_furnace | — |
| 1 × extraction_pipe | — | 1 × item pipe, 1 × redstone | — |
| 4 × fireclay | — | 1 × clay ball, 1 × crushed stone, 1 × coal dust | — |
| 1 × gold_gear | .I. / IPI / .I. | I = gold_ingot, P = gold_plate | — |
| 1 × improved_steel_smelter | HDH / SKS / HDH | H = reinforced_casing, D = dense_steel_plate, S = steel_assembly, K = steel_smelter | — |
| 1 × input_hatch | .B. / TXP / .B. | B = bronze_plate, T = item_pipe, P = hopper, X = bronze_piston | — |
| 1 × insertion_pipe | — | 1 × item pipe, 1 × iron ingot | — |
| 2 × iron_bearing | .P. / I.I / .P. | P = iron_plate, I = iron_ingot | — |
| 1 × iron_gear | .I. / IPI / .I. | I = iron_ingot, P = iron_plate | — |
| 1 × iron_hammer | MSM / MSM / .S. | M = iron_ingot, S = stick | — |
| 1 × iron_piston | PPP / .I. / .B. | P = iron_plate, I = iron_ingot, B = iron_bearing | — |
| 2 × item_filter | .I. / GPG / .I. | I = iron_plate, G = bronze_gear, P = item_pipe | — |
| 12 × item_pipe | III / LLL / III | I = iron_plate, L = glass | — |
| 1 × lead_gear | .I. / IPI / .I. | I = lead_ingot, P = lead_plate | — |
| 2 × mechanical_bearing | .S. / IRI / .S. | S = steel_plate, R = iron_bearing, I = steel_rod | — |
| 8 × mechanical_conveyor | III / RGR / BBB | I = iron_plate, R = bronze_bearing, G = bronze_gear, B = bronze_plate | — |
| 1 × ore_washer | BXB / TCA / BYB | B = bronze_plate, X = bronze_pump, T = bronze_pipe, C = bronze_machine_casing, A = bronze_assembly, Y = bronze_valve | — |
| 1 × output_hatch | .B. / TXP / .B. | B = bronze_plate, T = item_pipe, P = hopper, X = iron_piston | — |
| 6 × primitive_cable | BBB / WWW | B = wool, W = copper_wire | — |
| 1 × primitive_computer | C / H / D | C = primitive_circuit_board, H = computer_casing, D = data_connector | — |
| 8 × primitive_data_cable | RDR / WWW | R = rubber, D = data_connector, W = copper_wire | — |
| 1 × primitive_electronics_workbench | WCW / STS / R.R | W = copper_wire, C = copper_plate, S = steel_plate, T = crafting_table, R = iron_rod | — |
| 1 × primitive_server | C / H / D | C = primitive_circuit_board, H = server_casing, D = data_connector | — |
| 1 × primitive_steam_boiler | BBB / BFB / BBB | B = bronze_plate, F = furnace | — |
| 1 × primitive_steam_turbine | PRP / CAC / PHP | P = bronze_pipe, R = steel_rotor, C = copper_coil, A = steam_revolution_assembly, H = reinforced_casing | — |
| 1 × quest_book | — | 1 × paper, 1 × coal | — |
| 4 × reinforced_casing | FRF / IDI / FRF | F = refractory_bricks, R = steel_rod, I = dense_iron_plate, D = dense_steel_plate | — |
| 2 × rubber | — | 1 × clay ball, 1 × cactus green | — |
| 1 × server_casing | SSS / RHR / SSS | S = steel_plate, H = reinforced_casing, R = steel_rod | — |
| 1 × steam_compressor | BXB / TCA / BYB | B = bronze_plate, X = bronze_piston, T = bronze_pipe, C = bronze_machine_casing, A = bronze_assembly, Y = iron_piston | — |
| 1 × steam_crusher | BAB / TCP / BDB | B = bronze_plate, A = iron_gear, P = bronze_pipe, C = bronze_machine_casing, D = iron_piston, T = bronze_assembly | — |
| 1 × steam_furnace | BXB / TCA / BYB | B = bronze_plate, X = furnace, T = bronze_pipe, C = bronze_machine_casing, A = bronze_assembly, Y = refractory_bricks | — |
| 1 × steam_mixer | BXB / TCA / BYB | B = bronze_plate, X = bronze_gear, T = bronze_pipe, C = bronze_machine_casing, A = bronze_assembly, Y = bucket | — |
| 1 × steam_press | BAB / TCP / BDB | B = bronze_plate, A = bronze_piston, P = bronze_pipe, C = bronze_machine_casing, D = iron_plate, T = bronze_assembly | — |
| 1 × steam_revolution_assembly | WCW / SRS / MHM | W = copper_coil, C = bronze_valve, S = steel_assembly, R = steel_rotor, M = mechanical_bearing, H = reinforced_casing | — |
| 1 × steam_roller | BAB / TCP / BDB | B = bronze_plate, A = bronze_gear, P = bronze_pipe, C = bronze_machine_casing, D = bronze_bearing, T = bronze_assembly | — |
| 4 × steam_tank_casing | .B. / BGB / .B. | B = bronze_plate, G = glass | — |
| 1 × steam_tank_controller | .P. / CRC / .P. | P = bronze_pipe, C = steam_tank_casing, R = redstone | — |
| 1 × steam_wire_cutter | BAB / TCP / BDB | B = bronze_plate, A = shears, P = bronze_pipe, C = bronze_machine_casing, D = iron_bearing, T = bronze_assembly | — |
| 1 × steel_assembly | .G. / MPM / .D. | G = steel_gear, M = mechanical_bearing, P = iron_piston, D = dense_steel_plate | — |
| 1 × steel_gear | .I. / IPI / .I. | I = steel_ingot, P = steel_plate | — |
| 1 × steel_rotor | .S. / SMS / .S. | S = steel_sheet, M = mechanical_bearing | — |
| 1 × steel_smelter | RGR / PFP / RGR | R = refractory_bricks, G = iron_gear, P = iron_piston, F = furnace | — |
| 1 × stone_hammer | MSM / MSM / .S. | M = cobblestone, S = stick | — |
| 1 × storage_crate | .B. / BCB / .B. | B = bronze_plate, C = chest | — |
| 1 × tin_gear | .I. / IPI / .I. | I = tin_ingot, P = tin_plate | — |

### Electronics Workbench

| Output | Inputs | Gate | Manual steps |
|---|---|---|---|
| 8 × copper_contact | 1 × copper sheet, 2 × copper wire | — | 2 |
| 4 × resistor | 2 × copper wire, 1 × coal dust, 1 × rubber | — | 2 |
| 4 × capacitor | 1 × tin sheet, 2 × copper wire, 1 × rubber | — | 2 |
| 4 × diode | 1 × silicon wafer, 2 × copper contact, 1 × rubber | — | 2 |
| 4 × transistor | 1 × primitive silicon die, 3 × copper contact, 1 × copper wire | — | 2 |
| 2 × circuit_substrate | 1 × copper plate, 2 × rubber, 2 × paper | — | 2 |
| 2 × chip_casing | 1 × steel sheet, 2 × copper contact, 1 × rubber | — | 2 |
| 1 × primitive_circuit_board | 1 × circuit substrate, 4 × copper contact, 2 × resistor, 2 × capacitor, 2 × diode, 2 × transistor | — | 3 |
| 1 × p4_100 | 1 × primitive silicon die, 4 × transistor, 2 × resistor, 2 × capacitor, 1 × diode, 4 × copper contact, 1 × circuit substrate, 1 × chip casing | — | 4 |
| 1 × p4_200 | 1 × primitive silicon die, 8 × transistor, 4 × resistor, 4 × capacitor, 2 × diode, 8 × copper contact, 1 × circuit substrate, 1 × chip casing | — | 6 |
| 1 × p4_400 | 1 × primitive silicon die, 16 × transistor, 8 × resistor, 8 × capacitor, 4 × diode, 16 × copper contact, 1 × circuit substrate, 1 × chip casing | — | 8 |
| 1 × g4_100 | 1 × primitive silicon die, 6 × transistor, 2 × resistor, 3 × capacitor, 2 × diode, 6 × copper contact, 1 × circuit substrate, 1 × chip casing | — | 4 |
| 1 × m4_32 | 1 × primitive silicon die, 2 × transistor, 4 × capacitor, 4 × copper contact, 1 × circuit substrate | — | 3 |
| 1 × g4_250 | 2 × primitive silicon die, 12 × transistor, 4 × resistor, 6 × capacitor, 4 × diode, 12 × copper contact, 1 × circuit substrate, 1 × chip casing | — | 6 |
| 1 × m4_64 | 2 × primitive silicon die, 4 × transistor, 8 × capacitor, 8 × copper contact, 1 × circuit substrate | — | 4 |
| 1 × g4_500 | 4 × primitive silicon die, 24 × transistor, 8 × resistor, 12 × capacitor, 8 × diode, 24 × copper contact, 1 × circuit substrate, 1 × chip casing | — | 8 |
| 1 × m4_128 | 4 × primitive silicon die, 8 × transistor, 16 × capacitor, 16 × copper contact, 1 × circuit substrate | — | 5 |
| 1 × primitive_motherboard | 2 × primitive circuit board, 8 × copper contact, 4 × capacitor, 4 × resistor, 2 × diode, 4 × copper wire, 2 × circuit substrate, 1 × steel plate | — | 5 |
| 1 × primitive_power_supply | 2 × copper coil, 1 × primitive circuit board, 4 × capacitor, 2 × diode, 2 × steel plate, 2 × rubber | — | 4 |
| 1 × improved_primitive_motherboard | 4 × primitive circuit board, 16 × copper contact, 8 × capacitor, 8 × resistor, 4 × diode, 8 × copper wire, 2 × circuit substrate, 1 × steel plate | — | 7 |
| 1 × improved_primitive_power_supply | 4 × copper coil, 2 × primitive circuit board, 8 × capacitor, 4 × diode, 4 × steel plate, 4 × rubber | — | 5 |
| 1 × heatsink | 4 × copper sheet, 1 × copper plate | — | 2 |
| 1 × cooling_fan | 1 × heatsink, 1 × copper coil, 1 × iron bearing, 2 × steel sheet, 2 × copper wire | — | 3 |
| 4 × data_connector | 4 × copper contact, 1 × gold wire, 2 × rubber | — | 2 |
| 1 × fh_01 | 2 × steel plate, 1 × steel sheet, 1 × iron bearing, 1 × copper coil, 1 × primitive circuit board, 1 × data connector, 4 × copper contact, 2 × rubber | — | 4 |
| 1 × fh_02 | 2 × steel plate, 2 × steel sheet, 1 × iron bearing, 2 × copper coil, 2 × primitive circuit board, 1 × data connector, 8 × copper contact, 2 × rubber | — | 6 |
| 1 × fh_03 | 2 × steel plate, 4 × steel sheet, 1 × iron bearing, 4 × copper coil, 4 × primitive circuit board, 1 × data connector, 16 × copper contact, 2 × rubber | — | 8 |
| 1 × coal_generator | 1 × furnace, 4 × steel plate, 2 × copper coil, 1 × steel rotor, 2 × primitive cable | power | 5 |
| 6 × industrial_cable | 6 × copper wire, 3 × rubber, 1 × gold wire | power | 3 |
| 1 × industrial_energy_storage | 3 × basic energy storage, 4 × lead plate, 2 × copper coil, 2 × industrial cable | power | 4 |
| 8 × steel_fluid_pipe | 4 × steel plate, 2 × steel rod | petroleum | 3 |
| 1 × industrial_fluid_tank | 6 × steel plate, 1 × reinforced casing, 2 × steel fluid pipe | petroleum | 3 |
| 1 × oil_extractor | 1 × reinforced casing, 1 × bronze pump, 2 × steel gear, 2 × steel fluid pipe, 1 × industrial cable | oil | 5 |
| 1 × primitive_chemical_processor | 1 × reinforced casing, 4 × steel fluid pipe, 2 × copper coil, 1 × industrial cable | oil | 4 |
| 1 × crude_oil_generator | 1 × coal generator, 3 × steel fluid pipe, 2 × steel gear, 2 × copper coil | oil | 4 |
| 1 × chemical_processor | 1 × reinforced casing, 4 × steel fluid pipe, 2 × glass, 2 × copper coil | synthetic | 4 |
| 4 × industrial_alloy | 3 × steel dust, 1 × bronze dust | metals | 3 |
| 2 × hardened_shaft | 1 × industrial alloy, 2 × steel rod | metals | 3 |
| 2 × precision_bearing | 1 × mechanical bearing, 1 × hardened shaft, 2 × steel sheet | precision | 3 |
| 1 × industrial_casing | 1 × reinforced casing, 4 × industrial alloy, 2 × steel sheet | industry | 3 |
| 2 × insulated_coil | 2 × synthetic rubber, 2 × copper coil, 1 × plastic | synthetic | 3 |
| 2 × etched_die | 2 × primitive silicon die, 1 × gold wire, 2 × copper contact | silicon | 3 |
| 2 × logic_gate | 4 × transistor, 2 × diode, 1 × etched die | theory | 3 |
| 1 × logic_board | 1 × primitive circuit board, 4 × logic gate, 2 × gold wire | circuits | 3 |
| 1 × industrial_steam_turbine | 1 × industrial casing, 2 × steel rotor, 2 × precision bearing, 3 × insulated coil, 6 × bronze pipe, 1 × industrial cable | advanced_power | 6 |
| 1 × electric_press | 1 × steam press, 1 × industrial casing, 2 × industrial cable, 2 × copper coil, 1 × hardened shaft | industry | 5 |
| 1 × electric_roller | 1 × steam roller, 1 × industrial casing, 2 × industrial cable, 2 × copper coil, 1 × hardened shaft | industry | 5 |
| 1 × electric_wire_cutter | 1 × steam wire cutter, 1 × industrial casing, 2 × industrial cable, 2 × copper coil, 1 × hardened shaft | industry | 5 |
| 1 × electric_mixer | 1 × steam mixer, 1 × industrial casing, 2 × industrial cable, 2 × copper coil, 1 × hardened shaft | industry | 5 |
| 1 × electric_compressor | 1 × steam compressor, 1 × industrial casing, 2 × industrial cable, 2 × copper coil, 1 × hardened shaft | industry | 5 |
| 1 × electric_ore_washer | 1 × ore washer, 1 × industrial casing, 2 × industrial cable, 2 × copper coil, 1 × hardened shaft | industry | 5 |
| 1 × component_fabricator | 1 × industrial casing, 2 × precision bearing, 2 × logic board, 2 × insulated coil, 4 × plastic | automation | 5 |
| 1 × electronics_assembler | 1 × industrial casing, 4 × precision bearing, 4 × logic board, 4 × insulated coil, 6 × synthetic rubber | automation | 5 |
| 1 × octal_substrate | 2 × circuit substrate, 1 × logic board, 2 × etched die, 2 × plastic | eight | 4 |
| 1 × industrial_psu | 2 × insulated coil, 2 × industrial alloy, 8 × capacitor | advanced_power | 3 |
| 1 × heavy_psu | 2 × insulated coil, 2 × industrial alloy, 16 × capacitor, 1 × logic board | advanced_power | 4 |
| 1 × tower_cooler | 2 × insulated coil, 2 × industrial alloy, 2 × heatsink | advanced_power | 3 |
| 1 × dual_cooler | 2 × insulated coil, 2 × industrial alloy, 2 × cooling fan, 1 × precision bearing | advanced_power | 4 |
| 8 × industrial_item_pipe | 8 × item pipe, 2 × steel plate | industry | 4 |
| 1 × industrial_extraction_pipe | 1 × extraction pipe, 1 × industrial item pipe, 1 × steel gear, 1 × copper coil | industry | 4 |
| 1 × industrial_insertion_pipe | 1 × insertion pipe, 1 × industrial item pipe, 1 × steel gear, 1 × copper coil | industry | 4 |
| 1 × industrial_filter_pipe | 1 × item filter, 1 × industrial item pipe, 1 × steel gear, 1 × copper coil | industry | 4 |
| 1 × large_storage_crate | 2 × storage crate, 4 × steel plate | industry | 4 |
| 1 × oil_detector | 1 × primitive circuit board, 2 × copper coil, 2 × steel plate, 1 × compass, 2 × redstone | petroleum | 4 |
| 1 × electrical_network_monitor | 1 × primitive circuit board, 4 × copper wire, 1 × glass, 2 × steel plate | power | 4 |
| 1 × data_network_monitor | 1 × logic board, 2 × primitive data cable, 1 × glass, 2 × steel plate | circuits | 4 |
| 1 × industrial_assembly_machine | 1 × industrial casing, 2 × precision bearing, 2 × steel assembly, 2 × copper coil, 1 × primitive circuit board, 2 × industrial cable | precision | 4 |
| 1 × industrial_hdd | 4 × steel plate, 1 × precision bearing, 2 × copper coil, 1 × primitive circuit board, 4 × copper contact | precision | 4 |
| 1 × advanced_hdd | 4 × industrial alloy, 2 × precision bearing, 2 × insulated coil, 1 × logic board, 8 × copper contact | automation | 4 |
| 1 × oil_reserve_sensor | 1 × oil detector, 2 × copper coil, 1 × data connector, 2 × steel plate | survey | 4 |
| 1 × pebf_01 | 4 × industrial casing, 4 × precision bearing, 4 × insulated coil, 4 × logic board, 4 × industrial cable, 8 × dense steel plate, 2 × electric furnace | tungsten | 12 |
| 1 × industrial_boiler | 2 × primitive steam boiler, 4 × reinforced casing, 8 × steel plate, 6 × bronze pipe, 4 × steel fluid pipe, 2 × bronze valve | thermal | 6 |
| 1 × industrial_pump | 1 × industrial casing, 2 × bronze pump, 1 × steel rotor, 4 × copper coil, 2 × industrial cable | flow | 6 |
| 1 × heating_tower | 2 × industrial casing, 6 × steel fluid pipe, 4 × insulated coil, 1 × electric furnace, 1 × logic board | refining | 6 |
| 1 × oil_refinery | 1 × primitive chemical processor, 3 × industrial casing, 8 × steel fluid pipe, 4 × copper coil, 2 × logic board | refining | 6 |
| 1 × diesel_generator | 1 × crude oil generator, 2 × industrial casing, 4 × precision bearing, 2 × hardened shaft, 4 × insulated coil, 2 × logic board | ignition | 6 |
| 1 × chemical_mixer | 1 × electric mixer, 2 × industrial casing, 6 × steel fluid pipe, 2 × precision bearing, 2 × logic board | advanced_chem | 6 |
| 1 × fuel_catalyst | 2 × coke residue, 1 × coal dust, 1 × copper dust | performance | 6 |
| 2 × diamond_drill | 1 × diamond, 2 × hardened shaft, 1 × precision bearing | quarry | 10 |
| 1 × star_quarry_o1 | 10 × diamond drill, 10 × industrial casing, 10 × precision bearing | quarry | 10 |
| 1 × star_quarry_k1 | 12 × diamond drill, 12 × industrial casing, 12 × precision bearing | quarry | 10 |
| 1 × star_quarry_s1 | 15 × diamond drill, 15 × industrial casing, 15 × precision bearing | quarry | 10 |
| 1 × primitive_photolithography_machine | 4 × industrial casing, 2 × logic board, 4 × steel fluid pipe, 3 × etched die, 4 × glass | fab | 8 |
| 1 × primitive_ion_implanter | 4 × industrial casing, 2 × logic board, 4 × steel fluid pipe, 3 × insulated coil, 4 × glass | fab | 8 |
| 1 × wafer_dicer | 4 × industrial casing, 2 × logic board, 4 × steel fluid pipe, 3 × precision bearing, 4 × glass | fab | 8 |
| 1 × electrolysis_plant | 4 × industrial casing, 2 × logic board, 4 × steel fluid pipe, 3 × copper coil, 4 × glass | electrolysis | 8 |
| 1 × massive_fluid_tank | 4 × industrial casing, 2 × logic board, 4 × steel fluid pipe, 3 × industrial fluid tank, 4 × glass | reservoirs | 8 |
| 3 × advanced_industrial_cable | 3 × tungsten wire, 3 × industrial cable, 2 × synthetic rubber | transmission | 8 |
| 4 × photoresist_chemical | 1 × plastic, 1 × dye, 1 × coal dust | fab | 8 |
| 4 × sulfuric_acid | 1 × silica dust, 1 × glowstone dust, 1 × sulfur | fab | 8 |
| 1 × print_p16_100 | 1 × etched die, 2 × gold wire, 1 × paper | word | 8 |
| 1 × print_g16_100 | 1 × etched die, 2 × gold wire, 1 × paper | word | 8 |
| 1 × print_m16_16384 | 1 × etched die, 2 × gold wire, 1 × paper | dram | 8 |
| 1 × print_p16_200 | 2 × etched die, 2 × gold wire, 1 × paper | word | 8 |
| 1 × print_g16_200 | 2 × etched die, 2 × gold wire, 1 × paper | word | 8 |
| 1 × print_m16_32768 | 2 × etched die, 2 × gold wire, 1 × paper | dram | 8 |
| 1 × print_p16_300 | 3 × etched die, 2 × gold wire, 1 × paper | word | 8 |
| 1 × print_g16_300 | 3 × etched die, 2 × gold wire, 1 × paper | word | 8 |
| 1 × print_m16_65536 | 3 × etched die, 2 × gold wire, 1 × paper | dram | 8 |
| 1 × print_p16_400 | 4 × etched die, 2 × gold wire, 1 × paper | word | 8 |
| 1 × print_g16_400 | 4 × etched die, 2 × gold wire, 1 × paper | word | 8 |
| 1 × print_m16_131072 | 4 × etched die, 2 × gold wire, 1 × paper | dram | 8 |

### Electronics Assembler Additions

| Output | Inputs | Gate | Manual steps |
|---|---|---|---|
| 1 × p8_1000 | 1 × octal substrate, 2 × etched die, 8 × transistor, 4 × capacitor, 2 × logic gate, 8 × copper contact, 1 × chip casing, 1 × gold wire | manufacturing8 | — |
| 1 × p8_2000 | 1 × octal substrate, 4 × etched die, 16 × transistor, 8 × capacitor, 4 × logic gate, 16 × copper contact, 1 × chip casing, 2 × gold wire | manufacturing8 | — |
| 1 × p8_3300 | 1 × octal substrate, 8 × etched die, 32 × transistor, 16 × capacitor, 8 × logic gate, 32 × copper contact, 1 × chip casing, 4 × gold wire | manufacturing8 | — |
| 1 × g8_1000 | 1 × octal substrate, 2 × etched die, 8 × transistor, 4 × capacitor, 2 × logic gate, 8 × copper contact, 1 × chip casing, 1 × gold wire | manufacturing8 | — |
| 1 × g8_2000 | 1 × octal substrate, 4 × etched die, 16 × transistor, 8 × capacitor, 4 × logic gate, 16 × copper contact, 1 × chip casing, 2 × gold wire | manufacturing8 | — |
| 1 × g8_3300 | 1 × octal substrate, 8 × etched die, 32 × transistor, 16 × capacitor, 8 × logic gate, 32 × copper contact, 1 × chip casing, 4 × gold wire | manufacturing8 | — |
| 1 × m8_512 | 1 × octal substrate, 2 × etched die, 8 × transistor, 4 × capacitor, 2 × logic gate, 8 × copper contact, 1 × chip casing | manufacturing8 | — |
| 1 × m8_2048 | 1 × octal substrate, 4 × etched die, 16 × transistor, 8 × capacitor, 4 × logic gate, 16 × copper contact, 1 × chip casing | manufacturing8 | — |
| 1 × m8_4096 | 1 × octal substrate, 8 × etched die, 32 × transistor, 16 × capacitor, 8 × logic gate, 32 × copper contact, 1 × chip casing | manufacturing8 | — |
| 1 × octal_motherboard | 1 × octal substrate, 2 × logic board, 6 × capacitor, 1 × insulated coil, 16 × copper contact, 1 × plastic | manufacturing8 | — |
| 1 × expanded_octal_motherboard | 2 × octal substrate, 4 × logic board, 12 × capacitor, 2 × insulated coil, 32 × copper contact, 2 × plastic | manufacturing8 | — |
| 1 × m16_16384 | 4 × die m16 16384, 1 × octal substrate, 2 × gold wire | dram | — |
| 1 × m16_32768 | 4 × die m16 32768, 1 × octal substrate, 2 × gold wire | dram | — |
| 1 × m16_65536 | 4 × die m16 65536, 1 × octal substrate, 2 × gold wire | dram | — |
| 1 × m16_131072 | 4 × die m16 131072, 1 × octal substrate, 2 × gold wire | dram | — |
| 1 × word_motherboard | 2 × octal substrate, 4 × logic board, 12 × transistor, 2 × etched die | word | — |
| 1 × expanded_word_motherboard | 2 × octal substrate, 4 × logic board, 12 × transistor, 4 × etched die | word | — |
| 1 × frontier_psu | 2 × heavy psu, 2 × industrial alloy, 2 × logic board | word | — |
| 1 × liquid_cooler | 2 × dual cooler, 2 × industrial alloy, 2 × logic board | word | — |
| 1 × fh_06 | 2 × precision bearing, 2 × gold plate, 2 × industrial alloy, 2 × logic board | word | — |
| 1 × fh_07 | 4 × precision bearing, 4 × gold plate, 2 × industrial alloy, 2 × logic board | word | — |

### Industrial Assembly Machine

| Output | Inputs | Gate | Manual steps |
|---|---|---|---|
| 1 × iron_gear | 4 × iron ingot, 1 × iron plate | — | — |
| 1 × gold_gear | 4 × gold ingot, 1 × gold plate | — | — |
| 1 × copper_gear | 4 × copper ingot, 1 × copper plate | — | — |
| 1 × tin_gear | 4 × tin ingot, 1 × tin plate | — | — |
| 1 × bronze_gear | 4 × bronze ingot, 1 × bronze plate | — | — |
| 1 × lead_gear | 4 × lead ingot, 1 × lead plate | — | — |
| 1 × steel_gear | 4 × steel ingot, 1 × steel plate | — | — |
| 2 × bronze_bearing | 2 × bronze plate, 2 × bronze ingot | — | — |
| 2 × iron_bearing | 2 × iron plate, 2 × iron ingot | — | — |
| 1 × bronze_piston | 3 × bronze plate, 1 × bronze ingot, 1 × bronze bearing | — | — |
| 1 × iron_piston | 3 × iron plate, 1 × iron ingot, 1 × iron bearing | — | — |
| 2 × mechanical_bearing | 2 × steel plate, 2 × steel rod, 1 × iron bearing | — | — |
| 1 × bronze_assembly | 1 × bronze gear, 2 × bronze bearing, 1 × bronze piston, 1 × bronze plate | — | — |
| 1 × steel_assembly | 1 × steel gear, 2 × mechanical bearing, 1 × iron piston, 1 × dense steel plate | — | — |
| 1 × bronze_machine_casing | 8 × bronze plate | — | — |
| 4 × reinforced_casing | 4 × refractory bricks, 2 × steel rod, 2 × dense iron plate, 1 × dense steel plate | — | — |
| 1 × steel_rotor | 4 × steel sheet, 1 × mechanical bearing | — | — |
| 2 × copper_coil | 8 × copper wire, 1 × iron rod | — | — |
| 4 × industrial_alloy | 3 × steel dust, 1 × bronze dust | metals | — |
| 2 × hardened_shaft | 1 × industrial alloy, 2 × steel rod | metals | — |
| 2 × precision_bearing | 1 × mechanical bearing, 1 × hardened shaft, 2 × steel sheet | precision | — |
| 1 × industrial_casing | 1 × reinforced casing, 4 × industrial alloy, 2 × steel sheet | industry | — |
| 2 × insulated_coil | 2 × synthetic rubber, 2 × copper coil, 1 × plastic | synthetic | — |
| 1 × tungsten_gear | 4 × tungsten ingot, 1 × tungsten plate | tungsten | — |
| 1 × industrial_apex_assembly | 4 × tungsten gear, 6 × advanced industrial cable, 4 × industrial casing, 2 × diamond drill, 4 × logic board, 4 × synthetic rubber, 2 × precision bearing, 1 × steel rotor | apex | — |

### Primitive Photolithography Machine

| Output | Inputs | Gate | Manual steps |
|---|---|---|---|
| 1 × printed_p16_100 | 1 × silicon wafer, 1 × print p16 100, 1 × photoresist chemical | word | — |
| 1 × printed_g16_100 | 1 × silicon wafer, 1 × print g16 100, 1 × photoresist chemical | word | — |
| 1 × printed_m16_16384 | 1 × silicon wafer, 1 × print m16 16384, 1 × photoresist chemical | dram | — |
| 1 × printed_p16_200 | 1 × silicon wafer, 1 × print p16 200, 1 × photoresist chemical | word | — |
| 1 × printed_g16_200 | 1 × silicon wafer, 1 × print g16 200, 1 × photoresist chemical | word | — |
| 1 × printed_m16_32768 | 1 × silicon wafer, 1 × print m16 32768, 1 × photoresist chemical | dram | — |
| 1 × printed_p16_300 | 1 × silicon wafer, 1 × print p16 300, 1 × photoresist chemical | word | — |
| 1 × printed_g16_300 | 1 × silicon wafer, 1 × print g16 300, 1 × photoresist chemical | word | — |
| 1 × printed_m16_65536 | 1 × silicon wafer, 1 × print m16 65536, 1 × photoresist chemical | dram | — |
| 1 × printed_p16_400 | 1 × silicon wafer, 1 × print p16 400, 1 × photoresist chemical | word | — |
| 1 × printed_g16_400 | 1 × silicon wafer, 1 × print g16 400, 1 × photoresist chemical | word | — |
| 1 × printed_m16_131072 | 1 × silicon wafer, 1 × print m16 131072, 1 × photoresist chemical | dram | — |

### Primitive Ion Implanter

| Output | Inputs | Gate | Manual steps |
|---|---|---|---|
| 1 × functional_p16_100 | 1 × printed p16 100, 1 × sulfuric acid, 1 × redstone | word | — |
| 1 × functional_g16_100 | 1 × printed g16 100, 1 × sulfuric acid, 1 × redstone | word | — |
| 1 × functional_m16_16384 | 1 × printed m16 16384, 1 × sulfuric acid, 1 × redstone | dram | — |
| 1 × functional_p16_200 | 1 × printed p16 200, 1 × sulfuric acid, 1 × redstone | word | — |
| 1 × functional_g16_200 | 1 × printed g16 200, 1 × sulfuric acid, 1 × redstone | word | — |
| 1 × functional_m16_32768 | 1 × printed m16 32768, 1 × sulfuric acid, 1 × redstone | dram | — |
| 1 × functional_p16_300 | 1 × printed p16 300, 1 × sulfuric acid, 1 × redstone | word | — |
| 1 × functional_g16_300 | 1 × printed g16 300, 1 × sulfuric acid, 1 × redstone | word | — |
| 1 × functional_m16_65536 | 1 × printed m16 65536, 1 × sulfuric acid, 1 × redstone | dram | — |
| 1 × functional_p16_400 | 1 × printed p16 400, 1 × sulfuric acid, 1 × redstone | word | — |
| 1 × functional_g16_400 | 1 × printed g16 400, 1 × sulfuric acid, 1 × redstone | word | — |
| 1 × functional_m16_131072 | 1 × printed m16 131072, 1 × sulfuric acid, 1 × redstone | dram | — |

### Wafer Dicer

| Output | Inputs | Gate | Manual steps |
|---|---|---|---|
| 1 × p16_100 | 1 × functional p16 100, 1 × chip casing | word | — |
| 1 × g16_100 | 1 × functional g16 100, 1 × chip casing | word | — |
| 4 × die_m16_16384 | 1 × functional m16 16384, 4 × chip casing | dram | — |
| 1 × p16_200 | 1 × functional p16 200, 1 × chip casing | word | — |
| 1 × g16_200 | 1 × functional g16 200, 1 × chip casing | word | — |
| 4 × die_m16_32768 | 1 × functional m16 32768, 4 × chip casing | dram | — |
| 1 × p16_300 | 1 × functional p16 300, 1 × chip casing | word | — |
| 1 × g16_300 | 1 × functional g16 300, 1 × chip casing | word | — |
| 4 × die_m16_65536 | 1 × functional m16 65536, 4 × chip casing | dram | — |
| 1 × p16_400 | 1 × functional p16 400, 1 × chip casing | word | — |
| 1 × g16_400 | 1 × functional g16 400, 1 × chip casing | word | — |
| 4 × die_m16_131072 | 1 × functional m16 131072, 4 × chip casing | dram | — |
