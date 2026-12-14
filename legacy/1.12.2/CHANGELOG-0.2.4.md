# v0.2.4 · The Great Industrialization

## Changes since v0.2.35

- **Research** · The Central Research Station now has searchable Material, Engineering and Computational categories, missing requirements and network time estimates. Twelve analyses and fourteen technologies take 300–600 base seconds each. Analysis rewards for previous samples increased sixfold. Five new analyses cover alloys, polymers, bearings, logic boards and dies.
- **Server farms** · Both analysis and technology jobs use CPU, GPU, memory, latency, free space and disk throughput. Acceleration caps at 3×. Jobs pause on shortages. Existing jobs migrate by fraction completed. Old discovery IDs, station balances, HDD contents and remote access are retained.
- **Production gates** · The shared unlock table covers 44 new craftable outputs. Crafting, manual assembly, electric smelting and automated production check world discoveries on the server. Creative tests can bypass the checks. JEI retains locked recipes and shows the technology. Existing products remain available through their original recipes.
- **Power** · Added coal, industrial fuel and steam generation at 600, 1,200 and 2,400 W respectively. Industrial cables and larger batteries support 4.8 kW transfer. Idle retries are staggered. A fully utilized source can refuel on the next tick.
- **Oil** · Added fresh-chunk deposits, electric extraction, cached steel pipe routes, three-channel storage, oil and chemical processing, synthetic rubber and plastic. Reserved fluids survive save and reload.
- **Machinery** · Added industrial alloy, shafts, bearings, casings, coils and six electric processing machines. The washer accepts pumped water. Manual and automatic production share ingredient lists. The Component Fabricator and Electronics Assembler support item logistics and retain hardware rolls.
- **Computing** · Added three P8 processors, three G8 graphics models, three M8 memory modules, two motherboards, two power supplies and two cooling options. Existing Computers and Servers support both generations with matching parts. Displays scale rates and capacities automatically.
- **Presentation** · New static 16×16 art, operating states and indicators. Existing case designs and HDDs remain intact. No Tier 2 quests, 16-bit equipment or Tier 3 systems.

See the [handbook](INDUSTRIALIZATION.md) for quantities, unlocks and setup.

## Verification

Local offline Gradle 4.9 build using Java 8 and Forge 14.23.5.2847 passed. The JEI API suite passed 89 tests and the suite without JEI passed 87. Two opt-in stress cases were skipped in each run. These suites share regression tests.

- Tested category lookup, dependency order, completion of every analysis and technology, one full timed two-server analysis, slowdown from disk bottlenecks, 3× cap, interruption, old progress conversion and HDD persistence.
- Tested workbench, crafting-table, Electric Furnace and automated research gates, all item-processing recipes, generated hardware NBT, motherboard compatibility, both existing casings and JEI listings.
- Tested coal distribution into storage, steam generation from a filled turbine, extraction through a steel pipe network, tank buffering, interrupted processing and fuel generation. Fifty repeat queries of an unchanged oil route required no additional block-state lookups.
- Checked the packaged archive, all 444 JSON resources and model, texture and blockstate references against mod and Minecraft assets. JEI is optional and excluded from the mod JAR.

## In-game checks and limitations

Back up a v0.2.35 world before upgrading. Verify old stations and drive contents, ore placement in newly explored terrain, simultaneous players using the Atlas, Creative and survival menus, JEI overlays, GUI scaling and machine faces in a live client. Tests use a Forge test world and JEI API. No interactive Minecraft session, large factory benchmark or N4020 hardware profile was run.

The petroleum network uses internal channels. External fluid mods and third-party recipes are outside the gate system. No new gated outputs are registered with vanilla furnace smelting. The extra alloy recipe is exclusive to the Electric Furnace. A Creative player must keep the machine interface open to run locked production. Archive data before dismantling a station and drain tanks before removing them.
