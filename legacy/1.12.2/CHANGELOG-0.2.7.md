# v0.2.7 · Industrial Refinement

Minecraft Forge 1.12.2 · Java 8 · optional JEI

## Production

- Carries forward the unattended generator hotfix. Placement and saved research determine permissions. Opening or closing a machine menu never grants production rights.
- Adds the Industrial Boiler, Industrial Pump, Heating Tower, Oil Refinery, S.T.G-01B and Chemical Mixer. The S.T.G-01A inherits the previous oil generator identifier.
- Adds six technologies after the existing Atlas entries. Existing research bit positions remain unchanged. The [handbook](INDUSTRIALIZATION.md#industrial-refinement) lists dependencies, energy budgets, fluid connections and recipes.
- Fuel Catalyst combines with feedstock and a polymer in the Chemical Processor. Aether-G and Flux-D are distinct, consumed items. Each mixer cycle requires the matching additive plus both input fluids and 6,400 J of electrical work.
- Adds seven Forge-registered petroleum fluids, including heated crude. The tank stores each separately and also accepts water from bronze pipes. Engine fuel credits are measured in watt-ticks. No pipe ticks or cooling simulation are added.
- Adds single-placement boiler geometry, directional machine models, active textures and four sound loops. The client applies its existing distance and simultaneous sound limits.

## Interfaces

- The P.E.B.F-01 Layers panel shows four top-down construction pages. The controller remains the connection point.
- Heavy machinery uses separate layouts for steam, heating, flow, processing, storage and generator telemetry. Search covers mixer products and their additives. Fuel intake selection lets generators and mixers share lines.
- Updated steam, kiln, workbench, power and computer panels. JEI exposes liquid ingredients, output volumes, research requirements and fuel energy.

## Upgrading

Back up the world, stop Minecraft and replace the previous mod JAR on client and server. Use one version at a time. Legacy Industrial Fuel occupies the same saved channel as gasoline at the same energy per bucket. The generator retains its registry ID. Paid burn ticks and partially collected fuel are carried into the new credit balance. Old machine inventories and the first three fluid positions are retained. Machines without placement history inherit the world's default mode for the earlier Creative hotfix.

## Verification and limits

The Java 8 Gradle build passed 119 functional tests with the JEI API and 117 without JEI. Two opt-in stress tests were skipped per suite. The extended factory simulation is reserved for v0.2.9.

- Verified 1,200 unattended generator ticks including reload, four coal consumed and 36,000 J stored. Also exercised GUI closure, saturation and resumed demand.
- Verified all four liquid grades, incompatible inputs, shared tank limits, fractional burn credit, old NBT, renewable pumping, solid and liquid boiler fuel, formation, interruption, blocked output, missing additives and research locks.
- Ran a 2,500-tick pipeline in a Forge test world using real machine logic, cached pipe routes, item extraction and electrical storage. A 3,000 mB field supplied a performance gasoline batch. A dedicated output battery received 90,000 J. Processing machines used separate charged batteries. This measures gross generation.
- Verified archive integrity, version, 635 JSON resources, asset references, new 16×16 textures, geometry bounds and audio decoding.

No live client, actual upgraded multiplayer save or low-end hardware benchmark was run. Check panel spacing at your GUI scale, JEI fluid rendering, boiler alignment and engine sound balance in-game. Fluid inputs reserved by an interrupted batch remain with that machine. Empty buffers before dismantling.
