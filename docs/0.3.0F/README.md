# Computing and research checks · 0.3.0F

Minecraft 1.20.1 with Forge 47.3.0 and Java 17 on Linux. Run the commands in the [port guide](../../README.md#verify-without-packaging) to repeat the server and resource checks.

## Server

All 39 required Forge GameTests passed. The three computing tests cover the following behavior.

* **Workbench** checks selection IDs across the signed menu packet range, resolves ingredients for all 104 recipes, crafts a rated P4 and checks a locked P8.
* **Hardware** rejects a motherboard in the CPU socket, mixed architectures and a diskless Server. It checks free capacity after an FH-03 is installed.
* **Research line** connects a powered Server and station through a data cable. It checks progress, saves and reloads station NBT, cuts the cable and checks that work pauses. After reconnection the test advances the timer near completion. Two iron ingots yield 48 points. A separate research record spends 32 on Advanced Metallurgy and retains 16 across serialization.

The resource checker examined 263 inventory models and 689 JSON resources. The dependency check reached 30 technologies and 104 bench recipes. It checks ingredient relationships and computing platforms, assuming available early materials and repeatable samples. A full survival run remains outstanding.

## Client

The client ran in a disposable local world at 854 × 480 with GUI scale 2. Mesa llvmpipe provided software rendering on a virtual display. The temporary harness waited for each block to reach the client, then opened its actual Forge menu from the integrated server. Online authentication was unavailable. The test used local play and a silent audio device.

The first screenshots showed the Board and CPU labels touching. The revised screen centers each label over its slot. Empty hardware slots also show the component name on hover.

To repeat the menu checks manually, start with a fresh test world and set GUI scale to 2.

1. Open the electronics workbench. Search for FH-07 and press Enter. This is the last recipe in the list. Check that the lock refers to 16-bit Computing.
2. Install a primitive motherboard, P4-100, M4-32, primitive power supply, G4-100, heatsink and FH-01 in a disconnected Server. With unrated Creative chips the display should show a 19 W requirement, 32 B RAM and 128 B free. Verify that the Board and CPU labels are separate.
3. Open a new research station. Search for Bronze gearing, press Enter and queue it without supplying a gear. Check for one waiting project and a request for input.

The client harness issued the queue command through Minecraft's menu packet and checked the synchronized selection. It did not automate mouse hit testing. Sound, multiplayer, different display scales and laptop performance remain unverified. No stress benchmark or packaged mod was requested for this checkpoint.

## Verified screens

The final run opened all three menus and exited cleanly.

![FH-07 search result with the 16-bit Computing requirement](workbench.png)

![Server with 4-bit hardware and six drive bays](server.png)

![Bronze gearing queued with no sample supplied](research.png)
