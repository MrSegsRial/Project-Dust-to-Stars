# 0.3.0B · Steam Age verification

The Java 17 Forge 47.3.0 test server passed **16 required GameTests** locally. The five Foundations checks still exercise mining, grinding, bronze, saved anvil jobs and bronze assembly. Eleven Steam Age cases were added.

| Case | Coverage |
|---|---|
| Unattended | A preheated boiler and press operate for 150 scheduled ticks without a menu. Two plates consume 400 mB. Stored steam and remaining water reconcile. |
| Valve and pump | Water source, cached route reuse, shutoff, reopening, disconnection and replacement. |
| Transport | Mixed crate, eight-item extraction, destination allow/block rules and blocked storage. |
| Tank | Small and large formation, capacity, NBT reload, shell damage and rejection of non-steam in the steam path. |
| Steel | Improved smelter, input hatch, partial save, wall removal, repair and four-ingot output. |
| Machine line | Each of the eight processors rejects a blocked output and completes a powered batch. A dry washer pauses. |
| Ash | Simulated and committed water input, three fuel slots, partial burn save, ash output and blocked fuel consumption. |
| Belts | Transfer through a corner, saved buffer and receipt at a crate. |
| Waking | A charged idle press stops scheduling itself and wakes on automated input. |
| Coke and steel | Coke, residue and a single steel batch in their respective shells. |
| Filter menu | Copied samples, mode changes, saved rules and removal without gaining items. |

The unattended and waking cases use scheduled world ticks. Other cases directly exercise production and transfer methods in a Forge test world to avoid extended real-time waits. The run skipped packaging, client asset downloads and the extended load profile. The local server reported unavailable external update and authentication services. Local world setup and tests completed. Online multiplayer remains unverified.

The source validator passed for 99 inventory models and 369 JSON files. Vanilla texture and model references were also checked against the cached Minecraft 1.20.1 client. These checks cannot establish visual alignment, correct client rendering or frame rates. Verify slot placement, fluid gauges, pipe joins, running lamps, world sounds and multiplayer menus in a client. See [the source checkpoint guide](README.md) for the hardware envelope and commands.
