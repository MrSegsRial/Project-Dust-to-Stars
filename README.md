# Project Dust to Stars v0.2.1

Minecraft 1.12.2 · Forge 14.23.5.2847 · Java 8

In Creative mode, look for the Project Dust to Stars tab with the primitive steam boiler icon. It contains all the mod’s blocks, tools and materials.

The first three rows group tools and resources, steam equipment, then mechanical parts and steelmaking. Automation blocks and assemblies follow. Below them, items are grouped by metal in processing order. Tungsten is grouped last for late Tier 2. In JEI, search `@dusttostars` to browse the mod. No JEI dependency is required.

## Tier 2 · The Birth of Computing

Back up your v0.2.0 world and replace the old JAR. You can make the first processors with your existing steam and power networks. No new ores or chunks are required.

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

Craft one slimeball into two rubber. Make a Primitive Electronics Workbench with the following grid.

| Left | Center | Right |
| --- | --- | --- |
| Copper wire | Copper plate | Copper wire |
| Steel plate | Crafting table | Steel plate |
| Iron rod | Empty | Iron rod |

Right-click the workbench and use the arrows to browse 11 recipes. Hover over a pale slot for its ingredient and quantity. Shift-click items to load them. Click **Assemble** until the bar fills, then take the output. Changing recipes resets progress and leaves the ingredients in place. The bench saves unfinished work, requires no electricity, accepts no pipes and has no ticking logic.

Each CPU requires one Primitive Silicon Die, one Circuit Substrate and one Chip Casing plus the following parts.

| Model | Transistors | Resistors | Capacitors | Diodes | Copper contacts | Clicks | Clock | Power |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | --- | --- |
| P4-100 | 4 | 2 | 2 | 1 | 4 | 4 | 80–120 kHz | 4–6 W |
| P4-200 | 8 | 4 | 4 | 2 | 8 | 6 | 160–240 kHz | 7–10 W |
| P4-400 | 16 | 8 | 8 | 4 | 16 | 8 | 320–480 kHz | 12–16 W |

Every finished chip gets a permanent server-generated quality rating from 60% to 100%. Higher quality favors higher clock speed and lower power draw. Compare kHz/W in the tooltip. These ratings are for future computing gameplay. CPUs are individual nonstackable items. Creative and JEI previews show model ranges. The workbench is the recipe browser for manual electronics. Its data lives in [assembly.json](src/main/resources/assets/dusttostars/assembly.json).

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

The machines process iron, gold, copper, tin, lead, bronze, tungsten and steel. Bronze and steel have no ore blocks. Smelt each dust into one ingot. Crushing tungsten ore now gives a route to tungsten ingots. Make your first steel ingots in the steel smelter.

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

Run `gradle build` with Gradle 4.9 and Java 8. Install `build/libs/dusttostars-0.2.1.jar` in the Minecraft mods folder.

The two large simulations are opt-in with `DUST_STRESS=true gradle test --rerun-tasks`.
