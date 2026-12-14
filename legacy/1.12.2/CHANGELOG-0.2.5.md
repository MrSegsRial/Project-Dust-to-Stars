# Industrial Renaissance · v0.2.5

Minecraft 1.12.2 · Forge 14.23.5.2847 · Java 8 · Optional JEI 4.16.1.1013

## Upgrade from v0.2.4

Back up the world, stop the game and replace the old mod JAR on both sides. Keep the existing configurations. Use the regular JAR in the GitHub Actions artifact. The sources JAR is for development.

**Oil supply changes in this release.** A natural v0.2.4 deposit receives a finite 1,000-bucket allowance from its first use under v0.2.5. Blocks and surface seeps in one field share that allowance. Old artificial deposits outside natural fields cannot run extractors. New surface pools appear only during new terrain generation. There is no retroactive terrain editing.

Discoveries keep their IDs, research times and 3× cap. Jobs keep their previous progress. Empty queues are the default for older stations. Existing FH disks, machine casings, recipe order and primitive logistics remain supported. No Tier 2 quests or higher-tier systems were added.

## Player-facing changes

- **Workshop screens** · Shared search and small-screen layout for recipe indexes. Click the title marked [+], search ingredients or products, scroll and press Escape to close. Steam machinery and electric furnaces follow their inputs. Industrial machines accept selection from the list. The Electronics Workbench retains its searchable assembly index and JEI transfer. Boiler, steam machine and kiln headings have operating or output details on hover.
- **Machine feedback** · Processing state, time, progress, ingredient ghosts, power buffers and output fill where applicable. Industrial machines hide unused slots. Generators show fuel or steam and an energy bar. Crude, fuel and feedstock have distinct quantities and bars. Updated power, drive, Computer and Server panels. The Star Atlas retains its star map with constrained labels. The Discovery Atlas now exposes rewards and the queue.
- **Transport** · Five new logistics blocks. Mixed-tier pipe runs share the existing route graph. Industrial extraction and filter endpoints can move 16 items per half second. Filters support nine rules, allow/block mode, direction and a clear-all control. The large crate has 108 slots on two independently selectable pages. Automation can access both pages.
- **Oil** · Finite persistent fields, surface pools and an Oil Detector unlocked by Petroleum Science. A scan searches a 64-block horizontal radius in loaded chunks and reports direction, distance, Y and estimated quantity. Three-second cooldown.
- **Monitoring** · Electrical and Data Network Monitors sample cached connected components twice per second while open. They report operating and rated loads, batteries, segment limits, server availability, installed online storage, bandwidth, resource allocation and bottlenecks.
- **Assembly** · The Industrial Assembly Machine has 23 mechanical recipes, item ports and 320 W demand for three seconds per batch. The original recipes remain usable. Thirteen new manufactured products use existing technologies. The unlock table now covers 57 outputs.
- **Storage** · Industrial and Advanced HDDs and SSDs work in all existing host types. Fixed capacities, bandwidth and installed power costs complement randomized processor, graphics, memory and board statistics.
- **Research** · Queue up to eight technologies. Reorder, remove or inspect pending work. The first eligible project starts automatically. Remaining time, modeled utilization, speed, stage and limiting bandwidth are visible in the queue. Only completed work spends SD.
- **Art and audio** · Fifteen new 16×16 textures with static models and an active assembly face. Machine sound selection checks nearby loaded chunks and retains the existing limits of two voices per kind and eight overall.

## Fixes and audit findings

- Separated signed-byte workbench transfer IDs from selection IDs to prevent wrong selections and overflow as recipes expand.
- Reject malformed Scientific Data records, preserve valid disk balances and include new disk power in host ratings and station draw. Removing a disk invalidates cached host statistics.
- Bound placement checks, filter access and GUI lookups at unloaded borders. Shared cable neighborhoods now invalidate on relevant edits and chunk changes. Source, load and storage routes are classified once per rebuild.
- Replaced ticking logistics tiles with a staggered world scheduler. Empty receiving pipes do not poll. Saved extraction cursors preserve scan order through reloads.
- Persist depleted fields and reject deposit-item placement. Multiple wells debit one field on successful completion. Breaking or replacing an extractor does not refill it.
- Filtered out completed and duplicate queued projects on dispatch. Queue saves use technology IDs. Missing prerequisites and unavailable resources leave projects pending.
- Added regression cases for the enlarged workbench command range, production gates, project ordering and reachability, shared field depletion, disk transfers and malformed tags, page boundaries, monitor disconnection and research leasing. Existing tests cover older steam, multiblock, logistics, JEI, electrical and hardware systems.

## Verification

| Local Java 8 run | Passed | Failed | Skipped |
|---|---:|---:|---:|
| Forge test world with JEI API | 97 | 0 | 0 |
| Without JEI | 95 | 0 | 0 |
| Extended industrial simulations | 4 | 0 | 0 |

The two functional suites share tests. Both ran with the legacy stress flag enabled. The release archive passed ZIP integrity, Java 8 bytecode and version checks. All 479 packaged JSON files parsed. Model, parent, blockstate and texture paths resolved against the mod or Minecraft resources. The API remains outside the shipped JAR.

See [performance measurements](PERFORMANCE-0.2.5.md) and the [manufacturing and research handbook](INDUSTRIALIZATION.md).

## Limits and in-game verification

- No live client, dedicated multiplayer session or physical 4 GB Celeron was available for this run. The simulation omits rendering, chunk disk IO, networking and other mods. The combined test recorded eight ticks above 50 ms.
- Verify every screen at Auto and a small GUI scale, especially long translations, recipe scrolling, synchronized ghost slots, JEI transfer, the second crate page, remote queue edits, Atlas zoom, tooltips and disk text. Test two players editing a queue or crate simultaneously.
- On a backup, inspect a pre-existing oil field, then explore new terrain. Confirm seep visibility, extractor placement, pool depletion and detector feedback. Surface pools use solid seep blocks. The detector requires at least one natural underground deposit block to remain.
- Check cable, pipe, machine and monitor textures from all sides, machine rotation and removal, sound falloff and transitions, multiblock rebuilding, and server restarts with jobs in flight. The harness exercises NBT and loaded boundaries without opening a real v0.2.4 save.
- Monitor readings are snapshots. A brief peak may occur between samples. Research percentages estimate numerical workload shares. The shared pool runs one job at a time. Pipe speed depends on endpoint, destination room and available inputs. External mod recipes, fluid systems and third-party item handlers are outside the automated coverage.
