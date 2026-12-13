# Project Dust to Stars v0.2.9 · The Industrial Apex

[Current Tier 0–2 handbook](HANDBOOK-0.2.9.md) · [Changes and verification](CHANGELOG-0.2.9.md) · [Extended benchmark](PERFORMANCE-0.2.9.md)

Download **dusttostars-jar** from the successful development build in Actions. Extract **dusttostars-0.2.9.jar** into the mods folder. Back up saves and remove older copies of this mod. The sections below retain historical update notes. Use the linked handbook for current recipes.

Minecraft 1.12.2 · Forge 14.23.5.2847 · Java 8

In Creative mode, look for the Project Dust to Stars tab with the primitive steam boiler icon. It contains all the mod’s blocks, tools and materials.

The first three rows group tools and resources, steam equipment, then mechanical parts and steelmaking. Automation blocks and assemblies follow. Below them, items are grouped by metal in processing order. Tungsten is grouped last for late Tier 2. In JEI, search `@dusttostars` to browse the mod. No JEI dependency is required.

## Industrial Refinement · v0.2.7

The Industrial Boiler produces 1,200 mB/s of steam or heats oil for the Oil Refinery. Use a Chemical Processor to make Aether-G or Flux-D additives before blending performance fuels in the Chemical Mixer. Set the S.T.G. generator to **Performance fuel intake** to reserve the base fuel for the mixer.

- [Production line and additive recipes](INDUSTRIALIZATION.md#industrial-refinement)
- [Changes, save compatibility and verification](CHANGELOG-0.2.7.md)

## Heavy Industry · v0.2.6

Research **Underground Oil Surveying** after Petroleum Science. Use the Oil Reserve Sensor on the surface, walk to the indicated X and Z, then scan for **Drill here**. Place the Oil Extractor with the block above it clear. Use the Oil Refinery for fuel and feedstock, then the Primitive Chemical Processor for polymers.

After 8-bit Hardware Manufacturing, research **Tungsten Metallurgy**. Build the P.E.B.F-01 with 35 Reinforced Casings. Supply 3,200 W for 30 seconds per ore.

- [Changes, migration and tests](CHANGELOG-0.2.6.md)
- [Furnace construction and recipes](INDUSTRIALIZATION.md#tungsten-metallurgy)


Oil is finite in this build, including natural fields from v0.2.4. Use the Oil Detector or look for surface seeps in new terrain. Click machine titles marked **[+]** to browse recipes. The Atlas queue holds eight technology projects.

- [Manufacturing, oil and research handbook](INDUSTRIALIZATION.md)
- [Changes, fixes, migration and verification checklist](CHANGELOG-0.2.5.md)
- [Previous v0.2.5 performance report and reproduction steps](PERFORMANCE-0.2.5.md)

Back up your save. Replace the previous mod on client and server with **dusttostars-0.2.7.jar**. Keep your existing casings, disks and Discovery Atlas progress. Research now takes **5–10 minutes at base speed**. Install a drive with at least 64 free bytes in an online Server before starting an analysis. Explore fresh Overworld chunks for oil.

- [Research and manufacturing handbook](INDUSTRIALIZATION.md) covers every technology, analysis, new recipe and factory connection.
- [Release notes and test results](CHANGELOG-0.2.4.md) include upgrade checks and limitations.

The following sections document earlier systems. The linked handbook takes precedence for research costs, compatibility and production rates.

## Tier 2 · Industrial Refinement · v0.2.35

Back up your world and replace the JAR on both client and server. Old SD balances and research progress survive the upgrade. **Install an FH-01 in a powered Server to begin or resume Advanced Metallurgy.** All analyses now require server workspace too.

### Removable Scientific Data

One SD point occupies one byte. All three categories share capacity. Open **Disk** on a Computer (2 bays), Server (6) or Central Research Station (4). Insert a drive, click its bay number and choose a category. **Write** moves station SD onto the drive. **Read** moves it back to the station for research. Both ends must be powered. Use a data cable for remote transfers and check the station coordinates before starting.

Leave the window open until the transfer finishes, or press Stop. Closing it, removing the disk or losing the connection stops the transfer. Completed bytes stay at their destination. Breaking the host drops installed disks with their data. Write local SD to disk before dismantling a station.

| HDD | Capacity | Read | Write | Parts multiplier | Assembly clicks |
| --- | ---: | ---: | ---: | ---: | ---: |
| FH-01 | 128 B | 32 B/s | 16 B/s | 1 | 4 |
| FH-02 | 512 B | 128 B/s | 64 B/s | 2 | 6 |
| FH-03 | 2,048 B | 512 B/s | 256 B/s | 4 | 8 |

Ratings are fixed. At the Electronics Workbench each drive uses two steel plates, one iron bearing, one data connector and two rubber. Apply the multiplier to one steel sheet, one copper coil, one primitive circuit board and four copper contacts. There is no additional power draw.

### Simulation workspace

Technology projects need free space on online Server disks equal to twice their RAM requirement. The first project needs 64 B and the final one needs 512 B. A shortage pauses work without resetting it. Temporary workspace does not consume SD. Computers and stations can archive SD without reducing the server pool.

Non-full server drives combine their rates. For a project requiring N bytes of RAM, simulation needs N/2 B/s write and validation needs N B/s read at base speed. Doubling those rates permits up to double speed if computing power allows. Slow disks can pull those stages below base speed.

### Industrial visuals

The turbine, furnace and crusher have separate idle and operating faces. Battery bars indicate empty, below half, at least half and full. The grid checks changed batteries at half-second intervals. Primitive Cable has dark insulation and copper connectors. The new artwork uses static 16×16 textures. Computer, Server and station skins are unchanged.

## Tier 2 · The Age of Discovery · v0.2.3

Computer and Server have new black cases, new display names and the same registry IDs as before. Existing machines, hardware and recipes remain available. These machines work in existing chunks.

### Your first discovery

1. Craft one **Central Research Station** with the grid below. The white chamber shows a cyan scan line during work.
2. Power it with **Primitive Cable**. Connect it to a powered Server with **Primitive Data Cable**. Start with 60 effective kHz and 32 B of RAM. The first project needs no GPU.
3. Open the station. Press **Find**, select **Material**, then **Iron structure**. Insert two iron ingots and choose **Analyze**. One batch gives 48 Material SD in five minutes at base speed.
4. Open **Tech tree**, select the steel ingot and click **Research**. At minimum speed, **Advanced Metallurgy** takes five minutes. The station spends 32 Material SD when it finishes.
5. Connect a powered Computer to the data line and click **Research** on its hardware screen to control the lab remotely. Multiple terminals share the real sample slots, progress and balances. If several labs share a network, a new session opens the working station or, while idle, the first station in block position order. An open session stays with that lab. Breaking the data link or losing terminal power ends remote access.

| Left | Center | Right |
| --- | --- | --- |
| Block of Quartz | Glass | Block of Quartz |
| Primitive Circuit Board | Reinforced Casing | Primitive Circuit Board |
| Steel Plate | Data Connector | Steel Plate |

**Storage and power.** Discoveries belong to the world and apply to all players. Each lab saves its own digital balances, samples, job and pause state. **Breaking the station drops unconsumed samples and clears that station's SD and unfinished work.** Place the lab somewhere permanent. Cancel requires confirmation and discards progress while leaving samples and SD untouched.

The lab draws **5 W** idle, paused or waiting, and **40 W** total during analysis or research. That is 0.25 J or 2 J per tick. There is no charge for a tick without enough power for standby. One analysis or research job can advance per connected network at a time. A waiting lab can take over after the current one stops working. Losing power, samples or server capacity pauses the job automatically. Power and resources returning allow it to continue.

Each project has four equal shares of work. At 20 ticks per second, one base second is 2,000 work units. Before disk limits each working tick earns 100–300 units. CPU and GPU factors divide online performance by the project's minimum and cap at 3×. For optional GPUs, 60 KFLOPS is the reference. The compute factor has a 1× floor before disk limits. Fractions are rounded down to whole work units.

| Stage | Speed factor |
| --- | --- |
| Theoretical calculations | CPU |
| Simulation | 25% CPU + 75% GPU |
| Error correction | CPU |
| Validation | 50% CPU + 50% GPU |

Computers manage jobs and never supply computation. The station reuses the cached data network and reads updated server totals after the grid accounts for server power. Only loaded connections count. Separate networks may research in parallel. If both finish the same technology, only the first spends SD.

## Tier 2 · The Digital Revolution · v0.2.2

Your existing silicon line, rated P4 processors, steam equipment and power grid still work. No new terrain is needed.

### Bring a server online

1. Make two sets of components at the **Primitive Electronics Workbench**. Each set needs a motherboard, a P4 processor, at least one M4 memory module and a power supply. Start with a P4-100 and M4-32. The GPU and cooler are optional. Creative and JEI previews show ranges. Assemble a real part to give it permanent ratings.
2. Craft a **Computer** and a **Server**. Connect both to your turbine or battery with **Primitive Cable**. Join their other faces with **Primitive Data Cable**. Sneak while placing cables against the blocks.
3. Right-click each machine. Install the motherboard first to unlock the card slots. A starter computer draws 13–16 W and the equivalent server draws 16–19 W. If both are online, the computer should report **1 / 1 servers** and **32 B**.
4. Click the terminal's statistics panel to switch between local hardware and the server pool. A connected server without power still counts toward connected servers. Only online servers add kHz, KFLOPS, bytes and watts. Computers never contribute. To swap a board, remove the CPU, GPU and RAM first. Breaking a machine drops its parts with their ratings intact.

Data cables can branch and loop. Two terminals can monitor the same pool. The mod caches connections in loaded chunks and counts each server once. Changes to slots or power refresh the totals. Cables have no ticking tile entities. Hardware performance uses abstract ratings.

### Hardware ratings and power budget

| 4-bit part | Performance or capacity | Draw |
| --- | --- | --- |
| G4-100 | 80–120 KFLOPS | 6–8 W |
| G4-250 | 200–300 KFLOPS | 10–14 W |
| G4-500 | 400–600 KFLOPS | 18–24 W |
| M4-32 | 32 B at 800–1200 ns | 1–2 W |
| M4-64 | 64 B at 600–900 ns | 2–3 W |
| M4-128 | 128 B at 400–600 ns | 3–5 W |
| Primitive Motherboard | 1 CPU, 1 GPU, 2 RAM | 3 W |
| Improved Primitive Motherboard | 1 CPU, 1 GPU, 4 RAM | 5 W |

Assembly rolls quality uniformly from 60% to 100%. After scaling that range to 0–1, quality carries 80% of the weight for speed, latency and board ratings and 75% for power efficiency. Independent random variation supplies the rest. Higher grades favor faster chips and lower power use. RAM capacity is fixed.

Each board retains 75–100% of CPU and GPU performance independently. A 116 kHz chip at 80% retention gives 92.8 kHz. RAM capacity adds up, and the slowest module's latency increases by the board's 0–25% penalty. The board never changes the ratings on your parts.

- Add **5 W** for a terminal or **8 W** for a server to the board, cards and cooling draw. The two power supplies support **60 W** and **120 W**. They draw no overhead and store no charge.
- A bare machine handles **30 W**. A passive heatsink handles **48 W** with no extra draw. A fan adds **2 W** and handles **120 W**. Above the cooling limit, CPU and GPU performance fall by 20% after board effects. Cooling restores performance immediately. There is no damage.
- Incomplete builds and overloaded supplies stay offline. A working system draws its full demand each tick, in joules equal to watts divided by 20. If the grid cannot supply the full tick, the system draws nothing and resumes automatically when power returns.

### New workbench recipes

Click the output name to search the 27 recipes. Scroll with the mouse wheel, then click a result or press Enter for the first visible match. Orange **!** marks a missing quantity. JEI 4 supports recipe and usage lookup in 16 categories and can load one batch into the workbench. Collect the output and clear mismatched input slots first. You still finish each batch by clicking **Assemble**.

| Output | Ingredients per batch | Clicks |
| --- | --- | ---: |
| G4-100 | 1 × primitive silicon die, 6 × transistor, 2 × resistor, 3 × capacitor, 2 × diode, 6 × copper contact, 1 × circuit substrate, 1 × chip casing | 4 |
| M4-32 | 1 × primitive silicon die, 2 × transistor, 4 × capacitor, 4 × copper contact, 1 × circuit substrate | 3 |
| G4-250 | 2 × primitive silicon die, 12 × transistor, 4 × resistor, 6 × capacitor, 4 × diode, 12 × copper contact, 1 × circuit substrate, 1 × chip casing | 6 |
| M4-64 | 2 × primitive silicon die, 4 × transistor, 8 × capacitor, 8 × copper contact, 1 × circuit substrate | 4 |
| G4-500 | 4 × primitive silicon die, 24 × transistor, 8 × resistor, 12 × capacitor, 8 × diode, 24 × copper contact, 1 × circuit substrate, 1 × chip casing | 8 |
| M4-128 | 4 × primitive silicon die, 8 × transistor, 16 × capacitor, 16 × copper contact, 1 × circuit substrate | 5 |
| Primitive motherboard | 2 × primitive circuit board, 8 × copper contact, 4 × capacitor, 4 × resistor, 2 × diode, 4 × copper wire, 2 × circuit substrate, 1 × steel plate | 5 |
| Primitive power supply | 2 × copper coil, 1 × primitive circuit board, 4 × capacitor, 2 × diode, 2 × steel plate, 2 × rubber | 4 |
| Improved primitive motherboard | 4 × primitive circuit board, 16 × copper contact, 8 × capacitor, 8 × resistor, 4 × diode, 8 × copper wire, 2 × circuit substrate, 1 × steel plate | 7 |
| Improved primitive power supply | 4 × copper coil, 2 × primitive circuit board, 8 × capacitor, 4 × diode, 4 × steel plate, 4 × rubber | 5 |
| Heatsink | 4 × copper sheet, 1 × copper plate | 2 |
| Cooling fan | 1 × heatsink, 1 × copper coil, 1 × iron bearing, 2 × steel sheet, 2 × copper wire | 3 |
| 4 data connectors | 4 × copper contact, 1 × gold wire, 2 × rubber | 2 |

### New crafting-table recipes

| Output | Layout |
| --- | --- |
| Computer Casing | Fill the top and bottom rows with steel plates. Put a reinforced casing in the center. |
| Server Casing | Use the computer casing pattern with a steel rod on either side of the reinforced casing. |
| Computer or Server | In one column, place a primitive circuit board above the matching casing and a data connector below it. |
| 8 Primitive Data Cables | Place a data connector between two rubber, with three copper wires directly below. |

### Model and sound fixes

Corrected the placed-block variants for the turbine, energy storage, Electric Furnace and Electric Crusher in every horizontal direction and active state. Computers and servers have separate illuminated fronts. Machines now use Minecraft sound events, including a quiet ambient sound for powered hardware. The turbine alone uses a new custom loop with rotor harmonics and steam noise.

## Tier 2 · The Birth of Computing

You can make the first processors with your existing steam and power networks. No new ores or chunks are required.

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

### Build a P4

Craft a clay ball and cactus green into two rubber. Make a Primitive Electronics Workbench with the following grid.

| Left | Center | Right |
| --- | --- | --- |
| Copper wire | Copper plate | Copper wire |
| Steel plate | Crafting table | Steel plate |
| Iron rod | Empty | Iron rod |

Right-click the workbench and use the arrows to browse 27 recipes. Hover over a pale slot for its ingredient and quantity. Shift-click items to load them. Click **Assemble** until the bar fills, then take the output. Changing recipes resets progress and leaves the ingredients in place. The bench saves unfinished work, requires no electricity, accepts no pipes and has no ticking logic.

Each CPU requires one Primitive Silicon Die, one Circuit Substrate and one Chip Casing plus the following parts.

| Model | Transistors | Resistors | Capacitors | Diodes | Copper contacts | Clicks | Clock | Power |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | --- | --- |
| P4-100 | 4 | 2 | 2 | 1 | 4 | 4 | 80–120 kHz | 4–6 W |
| P4-200 | 8 | 4 | 4 | 2 | 8 | 6 | 160–240 kHz | 7–10 W |
| P4-400 | 16 | 8 | 8 | 4 | 16 | 8 | 320–480 kHz | 12–16 W |

Every finished chip gets a permanent server-generated quality rating from 60% to 100%. Higher quality favors higher clock speed and lower power draw. Compare kHz/W in the tooltip. CPUs are individual nonstackable items. Creative and JEI previews show model ranges. The workbench is the recipe browser for manual electronics. Its data lives in [assembly.json](src/main/resources/assets/dusttostars/assembly.json).

### Factory sounds

The Blocks volume slider controls machinery. Up to eight nearby operating loops play at once, with at most two of one type. They fade with distance out to 16 blocks. Steam completion hisses have a separate per-chunk cooldown. The pump sounds only while moving water.

## Tier 2 · The Electrical Revolution

The Star Atlas still covers Tiers 0 and 1.

### First electrical line

1. Run a bronze pipe from a hot boiler or a steam tank controller to a **Primitive Steam Turbine**. One continuously boiling boiler can supply one turbine. A tank can fill the turbine's steam reserve faster.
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

### Crafting grids

Read each row left to right. The cable recipe uses two rows and makes six cables. Each other grid makes one block.

| Block | First row | Second row | Third row |
| --- | --- | --- | --- |
| Turbine | Bronze pipe, steel rotor, bronze pipe | Copper coil, Steam Revolution Assembly, copper coil | Bronze pipe, reinforced casing, bronze pipe |
| Cable | 3 wool of any color | 3 copper wires | Empty |
| Storage | Lead plate, redstone dust, lead plate | Copper coil, reinforced casing, copper coil | Lead plate, redstone dust, lead plate |
| Furnace | Steel plate, copper coil, steel plate | Primitive cable, Steam Furnace, primitive cable | Steel plate, copper coil, steel plate |

### Configuration and routing

Edit the `electricity` section in `config/dusttostars.cfg` and restart. Use positive whole numbers for `turbineWatts`, `furnaceWatts`, `cableWatts`, `storageWatts`, `storageJoules`, `turbineBufferJoules`, `furnaceBufferJoules`, `steamCapacityMB`, `steamMBPerSecond` and `smeltTicks`. Machine buffers have a minimum of one tick of rated power. Lowering capacity clips excess stored energy on load.

Transfers use 64-bit watt-ticks (1/20 J) and the mod's own electrical network. Each endpoint pair uses a cached shortest cable path in loaded chunks. Branches share the rating of each common segment. Parallel routes between the same endpoints do not stack. Edits to watched connections and chunk changes invalidate affected routes. Cables and storage have no ticking tile logic. Empty or blocked furnaces sleep until inventory changes. A dry or saturated turbine checks again within a second.

## The Star Atlas

Right-click your quest book. Each player gets one on first login after updating. Craft a replacement with paper and coal. T0 contains six Foundations quests. T1 has 18 Steam Age quests. Drag the star chart to pan, scroll to zoom and click an item to read its quest. The arrows cycle through the chapter. Focus brings the selected node back into view. Lines suggest a progression and leave you free to claim quests in any order. T2 through T9 are reserved. Gold markers mean ready and teal means claimed. Carry the pictured item in your inventory and click Claim reward. It stays yours. Each reward is available once per player, in any order, even if you replace the book.

## The Steam Revolution

Existing machine and oven saves retain their input and output slot numbers. New recipes use assemblies. The extra coke residue slot must be emptied for continuous production.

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

### Sorting and transport

- **Gold extraction pipes** pull from the block you clicked. Craft one item pipe with redstone dust. **Green insertion pipes** push into the clicked block. Craft one item pipe with an iron ingot. Direct pipe connections to compatible inventories still work.
- **Primitive filters** replace either end pipe when sorting. Right-click to open. Click inventory items to copy up to nine samples and click a sample to remove it. Allow passes listed items and Block rejects them. Empty lists pass all. Matching uses item and metadata. Switch Extract or Insert while the buffer is empty. Existing filters retain their mode and sample.
- **Branch sorting** uses one extractor on a mixed crate and one filter set to Insert on each destination. Avoid unfiltered connections to the same crates. Unmatched items stay in the source.
- **Item pipes** route to the nearest compatible destinations. Extractors pull up to eight items per half second and hold undelivered cargo. A blocked line may need a separate route for each output. Breaking a loaded end pipe, filter or belt drops its buffer. Straight runs and side branches both work. If you place an end pipe against an existing item pipe, it looks for an adjacent inventory and prefers the one straight ahead.
- **Mechanical conveyors** follow the direction you face when placing them. Put a source behind the first belt and a destination in front of the last. Use straight runs or turns with the arrow pointing into the next belt. Cargo travels in saved inventory slots to avoid spawning item entities.
- **Smelter and coke oven connections** work on the controller, the center of any complete wall, or a matching hatch. Keep the 3×3×3 shell intact. Supply iron ingots and coke to the improved steel smelter in batches of four each. Insertion checks the target before accepting cargo. If a v0.1.1 end pipe faces the wrong way or contains a stuck item, break it to recover the contents and sneak-place it against the inventory again.
- **Hatches** attach to the outside center of a complete coke oven or steel smelter face. Keep all 25 wall blocks. For example, put the input hatch against the center of the left wall and output hatch against the right wall. Run pipes into the input and put an extractor on the output. Both hatch types also accept compatible Forge item transport.
- **Networks** only use loaded blocks. Each route searches at most 4,096 pipes. A closed valve, disconnected pipe or unloaded chunk can stop transfers. Opening the valve, reconnecting pipes or reloading chunks rebuilds affected routes on demand.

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

### Mechanical parts and machine recipes

Use the manual anvil for your first plates. These parts need no steam.

- **Gear** — surround a matching plate with four ingots in a cross. Works with all eight metals.
- **Bearing** — put plates above and below the empty center and ingots on the left and right. Makes two. Use iron or bronze throughout.
- **Piston** — place three plates along the top, an ingot in the middle and a bearing below it. Use iron or bronze throughout.
- **Bronze machine casing** — surround an empty center with eight bronze plates.

The **bronze assembly** takes a bronze gear above a piston, a bearing on each side and a plate below, all bronze. No steam is required. For all eight steam machines use four bronze plates in the corners and a bronze machine casing in the center. Put the bronze assembly and a bronze pipe on opposite sides of the casing. Fill the remaining two positions as follows.

| Machine | Top center | Bottom center |
| --- | --- | --- |
| Steam Press | Bronze piston | Iron plate |
| Steam Crusher | Iron gear | Iron piston |
| Steam Roller | Bronze gear | Bronze bearing |
| Steam Wire Cutter | Shears | Iron bearing |
| Steam Mixer | Bronze gear | Bucket |
| Steam Compressor | Bronze piston | Iron piston |
| Steam Furnace | Furnace | Refractory bricks |
| Ore Washer | Bronze pump | Bronze valve |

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

### Advanced assemblies

Make mechanical bearings from iron bearings, steel rods and steel plates. Use them with steel gears, iron pistons and dense steel plates for steel assemblies. Each reinforced casing recipe yields four. Upgrade a steel smelter controller using two steel assemblies, two dense steel plates and four reinforced casings. Build the new 3×3×3 shell from another 25 reinforced casings.

Craft a steel rotor from four steel sheets around a mechanical bearing. Wrap eight copper wires around an iron rod for two copper coils. The final **Steam Revolution Assembly** uses this grid.

| Left | Center | Right |
| --- | --- | --- |
| Copper coil | Bronze valve | Copper coil |
| Steel assembly | Steel rotor | Steel assembly |
| Mechanical bearing | Reinforced casing | Mechanical bearing |

### Advancements

| Advancement | Trigger |
| --- | --- |
| From Dust | Finish a manual plate or a steam press job |
| Under Pressure | Generate steam |
| The End of Manual Labor | Complete a job in a powered steam machine |
| Heart of Steel | Produce a steel ingot |
| The Steam Revolution | Craft the Steam Revolution Assembly |

Machine milestones go to the player who placed or most recently operated the controller, while present in that dimension. Open existing machines once after upgrading to associate them with your player. The final assembly is the end of Tier 1. Electricity belongs to Tier 2.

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

Sneak while placing a bronze pipe against the boiler. Run at least one pipe from any boiler face to the controller. Pipes connect in all six directions and can branch. Each boiler sends up to 200 mB per second to the nearest available tanks, searching up to 4,096 loaded pipes. A full tank stops accepting steam. Use Forge fluid extraction on the controller to draw steam out.

A missing casing pauses access without losing steam. Repair the shell to resume. Breaking the controller discards its steam.

## Build

Run `gradle build` with Gradle 4.9 and Java 8. Install `build/libs/dusttostars-0.2.7.jar` in the Minecraft mods folder.

The build uses the JEI 4.16.1.1013 API at compile time and runs gameplay tests again without it. The API is excluded from the shipped JAR.

Run `DUST_STRESS=true gradle build renaissanceStress --rerun-tasks` for the legacy and Renaissance load tests.
