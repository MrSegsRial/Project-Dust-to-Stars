# Industrial Apex · extended benchmark

Two complete 288,000-tick simulations passed the fixture's conservation and persistence assertions. The second run averaged **0.9076 ms**. **30 ticks exceeded 50 ms**, including all 15 synchronous reloads. The worst tick took **363.13 ms**. These are measured times for mod logic in a Forge test world. They cannot predict client FPS, production server TPS or performance on a laptop.

## Reproduction

Use Java 8 and Gradle 4.9 with the Forge dependencies available. Run `gradle renaissanceStress -Papex` and inspect standard output or the Gradle XML report. The opt-in benchmark is separate from both functional suites. See [RenaissanceLoad](src/test/java/dusttostars/RenaissanceLoad.java).

The host reported AMD EPYC 9V74 80-Core Processor, Linux, a two-CPU quota and 8 GiB container memory. The single test worker used Corretto 8u514 with a 1,536 MiB heap cap, Forge 14.23.5.2847 and Minecraft 1.12.2. Both runs used the expanded fixture. The reference used the 0.2.8 gameplay baseline. The second used the 0.2.9 storage and adjacency changes during development, before the final Atlas, menu and input guard edits. The runs are single observations, with shared-host and JVM warmup variability. The modest timing differences do not establish a speedup.

## Workload

50 independent factory rows supplied 200 industrial steam turbines, 10,000 industrial electrical cables, 900 presses, 50 extractors, 50 legacy oil processors, 5,000 steel fluid pipes, 5,000 item pipe spans plus endpoints, 100 computers, 400 servers and 50 stations. Thirty rows added O1 quarries with data links, 3,200 stone targets each and the first layer reserved for utilities. The petroleum load exercises the retained two-output processor. The current refinery, performance fuel line, K1/S1 and gas handling have separate functional coverage.

* Ticks 0–47,999 had no external supplies or installed compute load.
* Ticks 48,000–167,999 ran with active replenishment.
* Ticks 168,000–287,999 stopped replenishing alternate presses. Existing work could finish.
* Every 6,000 ticks the fixture interrupted connections for 40 ticks, separately unloaded a chunk strip for 40 ticks, and replaced a press. Every 18,000 ticks it serialized and restored tile NBT, checking quarry cursor, progress and output. This uses loaded-chunk flags and in-memory reconstruction. There is no region-file I/O, terrain generation, client rendering or simulated player traffic.

Timers include scheduled changes, service work, factory pulse and grid tick. Accounting, periodic pool checks and retained heap sampling are outside tick timing. Heap samples are JVM measurements, including test-world state. The sampled peak is taken every 100 ticks.

## Tick times in milliseconds

| Run | Phase | Mean | Median | p95 | p99 | Max |
|---|---|---:|---:|---:|---:|---:|
| Reference | Idle | 0.0733 | 0.0379 | 0.1333 | 0.2851 | 278.9473 |
| Reference | Active | 1.2628 | 1.0409 | 2.1957 | 3.3964 | 145.9222 |
| Reference | Mixed | 0.9177 | 0.7600 | 1.4790 | 2.4857 | 107.8621 |
| Reference | All | 0.9208 | 0.8820 | 1.8692 | 2.8988 | 278.9473 |
| Apex | Idle | 0.0813 | 0.0406 | 0.1428 | 0.4856 | 363.1294 |
| Apex | Active | 1.2232 | 1.0089 | 2.1547 | 3.4271 | 124.4671 |
| Apex | Mixed | 0.9224 | 0.7510 | 1.4795 | 2.5464 | 107.3767 |
| Apex | All | 0.9076 | 0.8599 | 1.8493 | 2.9294 | 363.1294 |

The reference had 56 ticks above budget. Both maxima occurred at tick 18,000. Apex's worst non-reload tick was 119.18 ms. Fifteen non-reload ticks exceeded 50 ms. Their individual causes were not instrumented.

| Heap in KiB | Initial | Midpoint | End | Retained growth | Sampled peak |
|---|---:|---:|---:|---:|---:|
| Reference | 56,650 | 69,428 | 71,340 | +14,690 | 561,066 |
| Apex | 56,665 | 67,580 | 69,559 | +12,894 | 564,673 |

The second half added 1,979 KiB retained in Apex. A changing mining world and active hardware persist in the fixture. The run does not rule out leaks.

## Accounting and caches

Both runs produced identical counters.

| Check | Observed | Discrepancy |
|---|---|---:|
| Energy in watt-ticks (20 per joule) | 79,929,417,600 generated = 79,864,316,285 consumed + 65,101,315 stored | 0 |
| Turbine steam | 999,117,720 mB × 80 watt-ticks/mB | 0 |
| Press line | 10,149,902 inputs processed and plates collected | 0 |
| Transport | 18,943,200 net dispatched and received items | 0 |
| Petroleum | 100,000,000 mB = 60,000,000 fuel + 40,000,000 feedstock | 0 |
| Quarry | 89,008 stone blocks recovered and cursor steps advanced | 0 |
| Research | 163,200 Material SD in whole 48-SD awards, 11,950 pool checks of online count, CPU, RAM and free storage | 0 failed assertions |

Cache counters were 254,079 electrical route rebuilds, 243,258 electrical neighborhood builds, 9,320 data, 8,700 item and 16,856 combined fluid/petroleum rebuilds. These are cumulative counts across all networks and scheduled invalidations, including cold reconstruction after restores. One event can invalidate many routes. The adjacency cache now uses a bounded set of chunk keys for the six faces. The full reload remains the largest measured pause.
