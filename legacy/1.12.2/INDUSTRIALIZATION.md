> Historical reference for 0.2.7. See the [0.2.9 handbook](HANDBOOK-0.2.9.md) for current recipes and progression.

# Research and manufacturing handbook · v0.2.7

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

### Analysis directory

SD columns use Material / Engineering / Computational order. Hardware columns list kHz / KFLOPS / RAM bytes. All current analyses require 40 W.

| Analysis | Samples | Hardware | Max ns | Free B | Base s | SD earned |
|---|---|---|---|---|---|---|
| Iron structure | 2 × Iron Ingot | 60 / 0 / 32 | Any | 64 | 300 | 48 / 0 / 0 |
| Steel microstructure | 2 × Steel Ingot | 90 / 0 / 32 | Any | 64 | 360 | 120 / 24 / 0 |
| Bronze gearing | 1 × Bronze Gear | 60 / 0 / 32 | Any | 64 | 300 | 12 / 60 / 0 |
| Coil inductance | 1 × Copper Coil, 1 × Iron Rod | 90 / 0 / 64 | Any | 128 | 360 | 0 / 108 / 0 |
| Wafer geometry | 2 × Silicon Wafer | 60 / 0 / 32 | Any | 64 | 330 | 0 / 0 / 48 |
| Transistor response | 2 × Transistor, 1 × Diode | 120 / 60 / 64 | Any | 128 | 420 | 0 / 24 / 120 |
| Circuit diagnostics | 1 × Primitive Circuit Board, 2 × Capacitor, 2 × Resistor, 4 × Copper Contact | 180 / 100 / 128 | 1100 | 256 | 480 | 0 / 72 / 240 |
| Alloy fatigue | 2 × Industrial Alloy | 150 / 60 / 64 | Any | 128 | 420 | 180 / 72 / 0 |
| Polymer stress | 3 × Plastic | 200 / 90 / 96 | Any | 192 | 450 | 120 / 180 / 0 |
| Bearing endurance | 1 × Precision Bearing | 240 / 120 / 128 | Any | 256 | 480 | 40 / 220 / 0 |
| Logic validation | 1 × Logic Board | 300 / 210 / 192 | Any | 384 | 540 | 0 / 80 / 260 |
| Die inspection | 2 × Etched Die | 380 / 300 / 256 | Any | 512 | 600 | 60 / 40 / 400 |

### Discovery Atlas

| Technology | Prerequisites | Hardware | Max ns | Free B | Base s | SD cost |
|---|---|---|---|---|---|---|
| Advanced Metallurgy | None | 60 / 0 / 32 | Any | 64 | 300 | 32 / 0 / 0 |
| Electrical Engineering | None | 80 / 0 / 32 | Any | 64 | 330 | 8 / 30 / 0 |
| Semiconductor Engineering | Advanced Metallurgy, Electrical Engineering | 120 / 60 / 64 | Any | 128 | 420 | 30 / 16 / 16 |
| Computational Theory | Electrical Engineering | 140 / 80 / 96 | 1250 | 192 | 420 | 0 / 20 / 32 |
| Advanced Circuit Design | Semiconductor Engineering, Computational Theory | 220 / 160 / 128 | 1050 | 256 | 480 | 20 / 40 / 56 |
| Foundations of 8-bit Computing | Advanced Circuit Design | 350 / 300 / 256 | 900 | 512 | 540 | 32 / 60 / 96 |
| Petroleum Science | Advanced Metallurgy | 100 / 0 / 64 | Any | 128 | 360 | 40 / 20 / 0 |
| Industrial Manufacturing | Advanced Metallurgy, Electrical Engineering | 120 / 60 / 64 | Any | 128 | 390 | 60 / 60 / 8 |
| Oil Extraction and Processing | Petroleum Science, Industrial Manufacturing | 160 / 80 / 96 | Any | 192 | 420 | 40 / 80 / 20 |
| Synthetic Materials | Oil Extraction and Processing | 200 / 100 / 128 | Any | 256 | 450 | 80 / 60 / 30 |
| Precision Engineering | Industrial Manufacturing, Semiconductor Engineering | 220 / 120 / 128 | Any | 256 | 450 | 60 / 100 / 40 |
| Advanced Power Systems | Precision Engineering, Synthetic Materials | 300 / 150 / 192 | 950 | 384 | 480 | 100 / 120 / 50 |
| Automated Electronics | Precision Engineering, Synthetic Materials, Advanced Circuit Design | 330 / 240 / 256 | 950 | 512 | 540 | 80 / 140 / 160 |
| 8-bit Hardware Manufacturing | Foundations of 8-bit Computing, Automated Electronics, Advanced Power Systems | 400 / 320 / 256 | 950 | 512 | 600 | 100 / 160 / 300 |
| Underground Oil Surveying | Petroleum Science | 160 / 80 / 96 | Any | 192 | 360 | 50 / 70 / 20 |
| Tungsten Metallurgy | 8-bit Hardware Manufacturing | 1000 / 700 / 512 | 850 | 1024 | 600 | 180 / 200 / 300 |
| Advanced Steam Engineering | Industrial Manufacturing, Oil Extraction and Processing | 180 / 110 / 128 | Any | 256 | 420 | 60 / 80 / 40 |
| Industrial Fluid Handling | Advanced Steam Engineering | 220 / 145 / 128 | Any | 256 | 456 | 75 / 100 / 56 |
| Petroleum Refinement | Industrial Fluid Handling, Synthetic Materials, Advanced Circuit Design | 260 / 180 / 256 | Any | 512 | 492 | 90 / 120 / 72 |
| Compression Ignition Technology | Petroleum Refinement, Precision Engineering | 300 / 215 / 256 | Any | 512 | 528 | 105 / 140 / 88 |
| Advanced Chemical Processing | Petroleum Refinement, Precision Engineering | 340 / 250 / 256 | Any | 512 | 564 | 120 / 160 / 104 |
| High-Performance Fuels | Advanced Chemical Processing, Compression Ignition Technology, Advanced Power Systems | 380 / 285 / 256 | Any | 512 | 600 | 135 / 180 / 120 |

## Storage upgrades

Existing SSDs retain their stored data and can still be used. SSD manufacturing has been postponed until after mid-Tier 3. Every current project can be completed using HDDs. Both HDD upgrades have fixed specifications. Install them in existing Computer, Server and station bays. Each drive adds the following continuous load to its host. Include drive load when sizing power supplies and cooling. Existing FH disks keep their previous specifications. One KB equals 1,024 bytes.

| Disk | Capacity | Read | Write | Draw |
|---|---:|---:|---:|---:|
| Industrial HDD | 16 KB | 2 KB/s | 1 KB/s | 4 W |
| Advanced HDD | 64 KB | 4 KB/s | 2 KB/s | 6 W |

## Network diagnostics

Place an **Electrical Network Monitor** against cable. Open it to sample the most recent operating tick every half second. Compare generation, actual consumption, requested load, stored charge and the slowest segment. A negative generation balance can be covered by batteries. A saturated segment indicates a fully used path. Upgrade shared primitive segments before adding generators. The slowest segment on a branch does not cap unrelated paths.

Place a **Data Network Monitor** on Primitive Data Cable. Check online versus connected servers, offline reasons, RAM delay, processing rates, powered drive capacity, spare space, combined disk bandwidth, server power and workspace. A running job leases the connected compute pool. One station can use that pool at a time. The monitor counts a reachable server once, even with loops. Neither monitor needs its own power or a continuously ticking tile.

## Power and petroleum

Industrial Cable carries 4,800 W per segment. Industrial Energy Storage holds 600,000 J and transfers up to 4,800 W. A Primitive Cable segment still limits the route to its configured rating. At 20 TPS, a 600 W source delivers 30 J per tick.

| Generator | Output | Fuel at full load |
|---|---|---|
| Coal Generator | 600 W | 1 coal per 15 s or coke per 30 s |
| S.T.G-01A | 1,200 W | 20 mB/s gasoline or 13⅓ mB/s Performance Gas Fuel |
| S.T.G-01B | 1,800 W | 12 mB/s diesel or 8 mB/s Performance Diesel Fuel |
| Industrial Steam Turbine | 2,400 W | 600 mB/s steam via Bronze Pipe, equivalent to six default boilers at full output |

Find stone-hosted deposits at Y 8–33 in new Overworld chunks with ore generation enabled. Each chunk has a one-in-five chance of a placement attempt. Leave the deposit intact and put an Oil Extractor directly above it. Each field has a finite supply. Its underground blocks and any surface seep draw from the same pool.

### Finding oil

1. Unlock **Petroleum Science**. Build the Oil Detector on the Electronics Workbench. Right-click to scan loaded terrain within 64 horizontal blocks. Repeat after three seconds. The signal reports a compass sector, horizontal distance, approximate Y and remaining buckets. If the signal says Below, try the column under your feet and the adjacent blocks.
2. In new terrain, look for dark patches with a blue sheen on exposed grass, dirt or sand. Roughly one in four successful underground generation attempts is eligible for a surface pool. The surface must also be suitable. Pools are solid seep blocks, up to 3×3. They do not flow or fill buckets directly.
3. Research **Underground Oil Surveying** after Petroleum Science. At the Electronics Workbench combine an Oil Detector, two Copper Coils, one Data Connector and two Steel Plates. Right-click the Oil Reserve Sensor **on the surface**. It checks for actual buried deposit blocks within 64 horizontal blocks in loaded terrain. It ignores surface seeps. Move to the indicated X and Z, wait three seconds and scan for **Drill here**. The depth is relative to your current feet. Move aside before placing the extractor.
4. Put the Oil Extractor on the surface in that column. Keep one empty block above it for the beam. You can also use the original direct seep connection. Connect power and fluid pipes at the base. The well needs no tunnel. A standard field supplies 1,000 buckets. Fields generated with a seep supply 2,000. Each completed batch debits 500 mB. Working several wells shortens the field's lifetime. Connect steel pipes to drain the local buffer.
5. Natural v0.2.4 deposits use the original seed and coordinates and start with the standard allowance when first detected or tapped. There is no terrain regeneration. Old artificial deposits away from a natural field cannot produce oil. Depleted records persist. Deposit and seep items cannot be placed.

Connect the following machines to a shared Steel Fluid Pipe. Seven petroleum channels stay separate. Water uses a separate bronze connection. Each Industrial Fluid Tank buffers 32,000 mB per channel. Provide outlets for both processor products to prevent backpressure. The machines below use 320 W each and take two seconds per batch.

| Machine | Consumes | Produces |
|---|---|---|
| Oil Extractor | Power over a deposit | 500 mB crude |
| Primitive Chemical Processor | 500 mB crude | 300 mB gasoline and 200 mB feedstock |
| Primitive Chemical Processor in synthesis mode or Chemical Processor | 200 mB feedstock | 4 Plastic or 4 Synthetic Rubber, selected in its menu |

Place the Primitive Chemical Processor once in a clear 2 × 2 × 1 space. When you face the machine, its second column extends to your left. Attach cables, fluid pipes and item logistics to the controller at the lower right. Select refining in the menu to split crude. After **Synthetic Materials**, select plastic or rubber in the same menu. Feedstock can come from the local buffer or the connected network. Changing modes returns any reserved fluid to its channel and restarts progress. Drain the gasoline so the next batch can fit.

## Industrial refinement

### Steam and water

Place an Industrial Pump over a still water block and connect Industrial Cable. It supplies up to 4,000 mB/s through bronze pipes and draws 160 W only when delivering water. A connected Industrial Fluid Tank holds 32,000 mB of water in addition to its separate petroleum channels. Check that the destination has space before troubleshooting power.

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
3. Unlock High-Performance Fuels. Craft Fuel Catalyst at the Electronics Workbench. In the **Chemical Processor**, select the additive recipe. The Primitive Chemical Processor can supply plastic and rubber for this step.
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

### Electronics Workbench additions

| Output | Research | Ingredients |
|---|---|---|
| Industrial Boiler | Advanced Steam Engineering | 2 × Primitive Steam Boiler, 4 × Reinforced Casing, 8 × Steel Plate, 6 × Bronze Pipe, 4 × Steel Fluid Pipe, 2 × Bronze Valve |
| Industrial Pump | Industrial Fluid Handling | 1 × Industrial Casing, 2 × Bronze Pump, 1 × Steel Rotor, 4 × Copper Coil, 2 × Industrial Cable |
| Heating Tower | Petroleum Refinement | 2 × Industrial Casing, 6 × Steel Fluid Pipe, 4 × Insulated Coil, 1 × Electric Furnace, 1 × Logic Board |
| Oil Refinery | Petroleum Refinement | 1 × Primitive Chemical Processor, 3 × Industrial Casing, 8 × Steel Fluid Pipe, 2 × Insulated Coil, 2 × Logic Board |
| S.T.G-01B | Compression Ignition Technology | 1 × S.T.G-01A, 2 × Industrial Casing, 4 × Precision Bearing, 2 × Hardened Shaft, 4 × Insulated Coil, 2 × Logic Board |
| Chemical Mixer | Advanced Chemical Processing | 1 × Electric Mixer, 2 × Industrial Casing, 6 × Steel Fluid Pipe, 2 × Precision Bearing, 2 × Logic Board |
| Fuel Catalyst | High-Performance Fuels | 2 × Coke Residue, 1 × Coal Dust, 1 × Copper Dust |

## Tungsten metallurgy

Open **Layers** on the P.E.B.F-01. Click a layer or press 1–4 to display its top view. The bottom edge faces the player. Back or Escape returns to production.

1. Complete **8-bit Hardware Manufacturing**, then **Tungsten Metallurgy**. Use the Electronics Workbench to assemble a **P.E.B.F-01** from 4 Industrial Casings, 4 Precision Bearings, 4 Insulated Coils, 4 Logic Boards, 4 Industrial Cables, 8 Dense Steel Plates and 2 Electric Furnaces.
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

The Electric Furnace can also convert one dense steel plate into one Industrial Alloy after Advanced Metallurgy. Steel Fluid Pipes can be made at a crafting table with the same inputs as the workbench. Tungsten processing is exclusive to the electrical machines above.

## Upgrading a Computer or Server

Remove CPU, GPU and memory before replacing the board. Keep the casing and FH drives. Match the CPU, GPU and memory generation to the board. Both new boards accept one CPU and one GPU. The standard board has two memory slots and the expanded board has four.

P8 and G8 models have nominal ratings of 1, 2 and 3.3 MHz or MFLOPS. Manufacturing rolls permanent quality, speed and power stats. M8 modules hold 512 B, 2 KB or 4 KB. The Industrial PSU and Tower Cooler support 240 W. Heavy PSU and Dual Cooler support 480 W. Include the cooler's 6 or 12 W draw when budgeting. Exceeding cooling reduces performance by 20%. Exceeding PSU capacity stops operation.

## Industrial Renaissance recipes

### Electronics Workbench additions

| Output | Research | Inputs |
|---|---|---|
| 8 × Industrial Item Pipe | Industrial Manufacturing | 8 × Primitive Item Pipe, 2 × Steel Plate |
| 1 × Industrial Extraction Pipe | Industrial Manufacturing | 1 × Primitive Extraction Pipe, 1 × Industrial Item Pipe, 1 × Steel Gear, 1 × Copper Coil |
| 1 × Industrial Insertion Pipe | Industrial Manufacturing | 1 × Primitive Insertion Pipe, 1 × Industrial Item Pipe, 1 × Steel Gear, 1 × Copper Coil |
| 1 × Industrial Filter Pipe | Industrial Manufacturing | 1 × Primitive Filter, 1 × Industrial Item Pipe, 1 × Steel Gear, 1 × Copper Coil |
| 1 × Large Storage Crate | Industrial Manufacturing | 2 × Storage Crate, 4 × Steel Plate |
| 1 × Oil Detector | Petroleum Science | 1 × Primitive Circuit Board, 2 × Copper Coil, 2 × Steel Plate, 1 × Compass, 2 × Redstone |
| 1 × Electrical Network Monitor | Electrical Engineering | 1 × Primitive Circuit Board, 4 × Copper Wire, 1 × Glass, 2 × Steel Plate |
| 1 × Data Network Monitor | Advanced Circuit Design | 1 × Logic Board, 2 × Primitive Data Cable, 1 × Glass, 2 × Steel Plate |
| 1 × Industrial Assembly Machine | Precision Engineering | 1 × Industrial Casing, 2 × Precision Bearing, 2 × Steel Assembly, 2 × Copper Coil, 1 × Primitive Circuit Board, 2 × Industrial Cable |
| 1 × Industrial HDD | Precision Engineering | 4 × Steel Plate, 1 × Precision Bearing, 2 × Copper Coil, 1 × Primitive Circuit Board, 4 × Copper Contact |
| 1 × Advanced HDD | Automated Electronics | 4 × Industrial Alloy, 2 × Precision Bearing, 2 × Insulated Coil, 1 × Logic Board, 8 × Copper Contact |

### Industrial Assembly Machine

Unlock **Precision Engineering** and connect electricity. Each batch uses 320 W for three seconds, or 960 J. The factory uses the same quantities as the original recipes. Other recipes may also require earlier or parallel technologies. Legacy manual methods remain available.

| Output | Research | Inputs |
|---|---|---|
| 1 × Iron Gear | Precision Engineering | 4 × Iron Ingot, 1 × Iron Plate |
| 1 × Gold Gear | Precision Engineering | 4 × Gold Ingot, 1 × Gold Plate |
| 1 × Copper Gear | Precision Engineering | 4 × Copper Ingot, 1 × Copper Plate |
| 1 × Tin Gear | Precision Engineering | 4 × Tin Ingot, 1 × Tin Plate |
| 1 × Bronze Gear | Precision Engineering | 4 × Bronze Ingot, 1 × Bronze Plate |
| 1 × Lead Gear | Precision Engineering | 4 × Lead Ingot, 1 × Lead Plate |
| 1 × Steel Gear | Precision Engineering | 4 × Steel Ingot, 1 × Steel Plate |
| 2 × Bronze Bearing | Precision Engineering | 2 × Bronze Plate, 2 × Bronze Ingot |
| 2 × Iron Bearing | Precision Engineering | 2 × Iron Plate, 2 × Iron Ingot |
| 1 × Bronze Piston | Precision Engineering | 3 × Bronze Plate, 1 × Bronze Ingot, 1 × Bronze Bearing |
| 1 × Iron Piston | Precision Engineering | 3 × Iron Plate, 1 × Iron Ingot, 1 × Iron Bearing |
| 2 × Mechanical Bearing | Precision Engineering | 2 × Steel Plate, 2 × Steel Rod, 1 × Iron Bearing |
| 1 × Bronze Assembly | Precision Engineering | 1 × Bronze Gear, 2 × Bronze Bearing, 1 × Bronze Piston, 1 × Bronze Plate |
| 1 × Steel Assembly | Precision Engineering | 1 × Steel Gear, 2 × Mechanical Bearing, 1 × Iron Piston, 1 × Dense Steel Plate |
| 1 × Bronze Machine Casing | Precision Engineering | 8 × Bronze Plate |
| 4 × Reinforced Casing | Precision Engineering | 4 × Refractory Bricks, 2 × Steel Rod, 2 × Dense Iron Plate, 1 × Dense Steel Plate |
| 1 × Steel Rotor | Precision Engineering | 4 × Steel Sheet, 1 × Mechanical Bearing |
| 2 × Copper Coil | Precision Engineering | 8 × Copper Wire, 1 × Iron Rod |
| 4 × Industrial Alloy | Precision Engineering + Advanced Metallurgy | 3 × Steel Dust, 1 × Bronze Dust |
| 2 × Hardened Shaft | Precision Engineering + Advanced Metallurgy | 1 × Industrial Alloy, 2 × Steel Rod |
| 2 × Precision Bearing | Precision Engineering | 1 × Mechanical Bearing, 1 × Hardened Shaft, 2 × Steel Sheet |
| 1 × Industrial Casing | Precision Engineering + Industrial Manufacturing | 1 × Reinforced Casing, 4 × Industrial Alloy, 2 × Steel Sheet |
| 2 × Insulated Coil | Precision Engineering + Synthetic Materials | 2 × Synthetic Rubber, 2 × Copper Coil, 1 × Plastic |

## Earlier Tier 2 recipes

### Electronics Workbench

| Output | Research | Ingredients |
|---|---|---|
| 1 × Coal Generator | Electrical Engineering | 1 × Furnace, 4 × Steel Plate, 2 × Copper Coil, 1 × Steel Rotor, 2 × Primitive Cable |
| 6 × Industrial Cable | Electrical Engineering | 6 × Copper Wire, 3 × Rubber, 1 × Gold Wire |
| 1 × Industrial Energy Storage | Electrical Engineering | 3 × Basic Energy Storage, 4 × Lead Plate, 2 × Copper Coil, 2 × Industrial Cable |
| 8 × Steel Fluid Pipe | Petroleum Science | 4 × Steel Plate, 2 × Steel Rod |
| 1 × Industrial Fluid Tank | Petroleum Science | 6 × Steel Plate, 1 × Reinforced Casing, 2 × Steel Fluid Pipe |
| 1 × Oil Extractor | Oil Extraction and Processing | 1 × Reinforced Casing, 1 × Bronze Pump, 2 × Steel Gear, 2 × Steel Fluid Pipe, 1 × Industrial Cable |
| 1 × Primitive Chemical Processor | Oil Extraction and Processing | 1 × Reinforced Casing, 4 × Steel Fluid Pipe, 2 × Copper Coil, 1 × Industrial Cable |
| 1 × S.T.G-01A | Oil Extraction and Processing | 1 × Coal Generator, 3 × Steel Fluid Pipe, 2 × Steel Gear, 2 × Copper Coil |
| 1 × Chemical Processor | Synthetic Materials | 1 × Reinforced Casing, 4 × Steel Fluid Pipe, 2 × Glass, 2 × Copper Coil |
| 4 × Industrial Alloy | Advanced Metallurgy | 3 × Steel Dust, 1 × Bronze Dust |
| 2 × Hardened Shaft | Advanced Metallurgy | 1 × Industrial Alloy, 2 × Steel Rod |
| 2 × Precision Bearing | Precision Engineering | 1 × Mechanical Bearing, 1 × Hardened Shaft, 2 × Steel Sheet |
| 1 × Industrial Casing | Industrial Manufacturing | 1 × Reinforced Casing, 4 × Industrial Alloy, 2 × Steel Sheet |
| 2 × Insulated Coil | Synthetic Materials | 2 × Synthetic Rubber, 2 × Copper Coil, 1 × Plastic |
| 2 × Etched Die | Semiconductor Engineering | 2 × Primitive Silicon Die, 1 × Gold Wire, 2 × Copper Contact |
| 2 × Logic Gate | Computational Theory | 4 × Transistor, 2 × Diode, 1 × Etched Die |
| 1 × Logic Board | Advanced Circuit Design | 1 × Primitive Circuit Board, 4 × Logic Gate, 2 × Gold Wire |
| 1 × Industrial Steam Turbine | Advanced Power Systems | 1 × Industrial Casing, 2 × Steel Rotor, 2 × Precision Bearing, 3 × Insulated Coil, 6 × Bronze Pipe, 1 × Industrial Cable |
| 1 × Electric Press | Industrial Manufacturing | 1 × Steam Press, 1 × Industrial Casing, 2 × Industrial Cable, 2 × Copper Coil, 1 × Hardened Shaft |
| 1 × Electric Roller | Industrial Manufacturing | 1 × Steam Roller, 1 × Industrial Casing, 2 × Industrial Cable, 2 × Copper Coil, 1 × Hardened Shaft |
| 1 × Electric Wire Cutter | Industrial Manufacturing | 1 × Steam Wire Cutter, 1 × Industrial Casing, 2 × Industrial Cable, 2 × Copper Coil, 1 × Hardened Shaft |
| 1 × Electric Mixer | Industrial Manufacturing | 1 × Steam Mixer, 1 × Industrial Casing, 2 × Industrial Cable, 2 × Copper Coil, 1 × Hardened Shaft |
| 1 × Electric Compressor | Industrial Manufacturing | 1 × Steam Compressor, 1 × Industrial Casing, 2 × Industrial Cable, 2 × Copper Coil, 1 × Hardened Shaft |
| 1 × Electric Ore Washer | Industrial Manufacturing | 1 × Ore Washer, 1 × Industrial Casing, 2 × Industrial Cable, 2 × Copper Coil, 1 × Hardened Shaft |
| 1 × Component Fabricator | Automated Electronics | 1 × Industrial Casing, 2 × Precision Bearing, 2 × Logic Board, 2 × Insulated Coil, 4 × Plastic |
| 1 × Electronics Assembler | Automated Electronics | 1 × Industrial Casing, 4 × Precision Bearing, 4 × Logic Board, 4 × Insulated Coil, 6 × Synthetic Rubber |
| 1 × 8-bit Substrate | Foundations of 8-bit Computing | 2 × Circuit Substrate, 1 × Logic Board, 2 × Etched Die, 2 × Plastic |
| 1 × Industrial PSU | Advanced Power Systems | 2 × Insulated Coil, 2 × Industrial Alloy, 8 × Capacitor |
| 1 × Heavy PSU | Advanced Power Systems | 2 × Insulated Coil, 2 × Industrial Alloy, 16 × Capacitor, 1 × Logic Board |
| 1 × Tower Cooler | Advanced Power Systems | 2 × Insulated Coil, 2 × Industrial Alloy, 2 × Heatsink |
| 1 × Dual Cooler | Advanced Power Systems | 2 × Insulated Coil, 2 × Industrial Alloy, 2 × Cooling Fan, 1 × Precision Bearing |

### Electronics Assembler

| Output | Research | Ingredients |
|---|---|---|
| 1 × P8-1000 | 8-bit Hardware Manufacturing | 1 × 8-bit Substrate, 2 × Etched Die, 8 × Transistor, 4 × Capacitor, 2 × Logic Gate, 8 × Copper Contact, 1 × Chip Casing, 1 × Gold Wire |
| 1 × P8-2000 | 8-bit Hardware Manufacturing | 1 × 8-bit Substrate, 4 × Etched Die, 16 × Transistor, 8 × Capacitor, 4 × Logic Gate, 16 × Copper Contact, 1 × Chip Casing, 2 × Gold Wire |
| 1 × P8-3300 | 8-bit Hardware Manufacturing | 1 × 8-bit Substrate, 8 × Etched Die, 32 × Transistor, 16 × Capacitor, 8 × Logic Gate, 32 × Copper Contact, 1 × Chip Casing, 4 × Gold Wire |
| 1 × G8-1000 | 8-bit Hardware Manufacturing | 1 × 8-bit Substrate, 2 × Etched Die, 8 × Transistor, 4 × Capacitor, 2 × Logic Gate, 8 × Copper Contact, 1 × Chip Casing, 1 × Gold Wire |
| 1 × G8-2000 | 8-bit Hardware Manufacturing | 1 × 8-bit Substrate, 4 × Etched Die, 16 × Transistor, 8 × Capacitor, 4 × Logic Gate, 16 × Copper Contact, 1 × Chip Casing, 2 × Gold Wire |
| 1 × G8-3300 | 8-bit Hardware Manufacturing | 1 × 8-bit Substrate, 8 × Etched Die, 32 × Transistor, 16 × Capacitor, 8 × Logic Gate, 32 × Copper Contact, 1 × Chip Casing, 4 × Gold Wire |
| 1 × M8-512 | 8-bit Hardware Manufacturing | 1 × 8-bit Substrate, 2 × Etched Die, 8 × Transistor, 4 × Capacitor, 2 × Logic Gate, 8 × Copper Contact, 1 × Chip Casing |
| 1 × M8-2048 | 8-bit Hardware Manufacturing | 1 × 8-bit Substrate, 4 × Etched Die, 16 × Transistor, 8 × Capacitor, 4 × Logic Gate, 16 × Copper Contact, 1 × Chip Casing |
| 1 × M8-4096 | 8-bit Hardware Manufacturing | 1 × 8-bit Substrate, 8 × Etched Die, 32 × Transistor, 16 × Capacitor, 8 × Logic Gate, 32 × Copper Contact, 1 × Chip Casing |
| 1 × 8-bit Motherboard | 8-bit Hardware Manufacturing | 1 × 8-bit Substrate, 2 × Logic Board, 6 × Capacitor, 1 × Insulated Coil, 16 × Copper Contact, 1 × Plastic |
| 1 × Expanded 8-bit Motherboard | 8-bit Hardware Manufacturing | 2 × 8-bit Substrate, 4 × Logic Board, 12 × Capacitor, 2 × Insulated Coil, 32 × Copper Contact, 2 × Plastic |
