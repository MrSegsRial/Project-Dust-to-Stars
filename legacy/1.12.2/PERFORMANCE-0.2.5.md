# Industrial Renaissance performance report

**Final combined run** · 72,000 simulated ticks, 0.4387 ms mean, 1.5439 ms p99, 141.8422 ms peak. Eight ticks exceeded the full 50 ms budget for a 20 TPS game. The harness balanced all tracked items, oil, steam and energy. These measurements describe test-world processing. They cannot predict Minecraft FPS or guarantee smooth ticks on a Celeron.

## Environment and method

- Linux x86-64 cloud VM, AMD EPYC 9V74, three visible CPUs, cgroup budget of two CPUs and 8 GiB. Amazon Corretto 8u514, Gradle 4.9, Forge 1.12.2-14.23.5.2847. One test worker with a 1,536 MiB maximum heap.
- The [benchmark source](src/test/java/dusttostars/RenaissanceLoad.java) uses the actual block, tile, inventory, power, production, research and routing code in the Forge test world. The test supplies a block map and controlled external sources and sinks. It is single-threaded. Wall-clock measurements use System.nanoTime. No sleeps or 20 TPS pacing.
- Four independent 72,000-tick profiles total 288,000 ticks per final pass. Each starts with 12,000 ticks without fuel or production inputs and continues with 60,000 supplied ticks. Idle systems still check input availability and topology. The clock includes input service, endpoint scheduling, network ticks, injected disruptions and NBT reconstruction. It excludes world construction, accounting checks, explicit heap sampling and sorting.
- The combined layout contains 25 independent production lines. Each has four industrial steam turbines, 200 industrial electrical cables, 18 electric presses, one oil extractor, one processor, 100 mixed item pipes, 100 steel fluid pipes, two Computers, eight Servers and one station. Total counts are **100 generators, 5,000 electrical cables, 500 industrial machines, 5,000 item/fluid pipes, 50 Computers, 200 Servers and 25 stations**. Extra crates, endpoints and data cables support the workload. Counts include long shared spurs. This layout does not model a single 5,000-segment bottleneck.
- The power profile retains generation, production and petroleum. The pipes profile exercises mixed item transport with passive steel lines. Fluid production is active in power and combined runs. The data profile retains powered servers, computers and research stations. Inputs and outputs are serviced every 40 active ticks. Turbines receive metered steam directly. The data workload uses basic rated computers and servers, Industrial HDDs and repeated iron analyses.
- Each applicable run breaks and restores links 12 times, masks a strip of 25 chunks for 40 ticks 12 times, and replaces a press 12 times when present. Unloaded block reads fail the test. At ticks 18,000, 36,000 and 54,000 the harness serializes all tiles to NBT, unloads them, invalidates chunk caches, restores field data and builds fresh tiles from their saved records. This covers tile persistence and cache transitions in memory. It excludes Anvil region files, a full JVM restart, rendering, audio, packets, entities and terrain generation.

## Tick distribution

All values are milliseconds. Median, p95 and p99 use sorted sample indexes. Peak includes startup and lifecycle events.

| Profile | Phase | Mean | Median | p95 | p99 | Peak |
|---|---|---:|---:|---:|---:|---:|
| combined | idle | 0.0447 | 0.0330 | 0.0628 | 0.1668 | 56.1631 |
| combined | active | 0.5175 | 0.4138 | 0.8367 | 1.6762 | 141.8422 |
| combined | total | 0.4387 | 0.4008 | 0.8136 | 1.5439 | 141.8422 |
| power | idle | 0.0092 | 0.0057 | 0.0078 | 0.0506 | 16.5665 |
| power | active | 0.3371 | 0.2811 | 0.6612 | 0.8277 | 40.2702 |
| power | total | 0.2825 | 0.2726 | 0.6457 | 0.8004 | 40.2702 |
| pipes | idle | 0.0043 | 0.0069 | 0.0074 | 0.0228 | 0.5933 |
| pipes | active | 0.0085 | 0.0008 | 0.0197 | 0.0530 | 5.8328 |
| pipes | total | 0.0078 | 0.0008 | 0.0172 | 0.0495 | 5.8328 |
| data | idle | 0.0092 | 0.0061 | 0.0111 | 0.0324 | 4.4292 |
| data | active | 0.0873 | 0.0743 | 0.1140 | 0.1867 | 34.3967 |
| data | total | 0.0743 | 0.0717 | 0.1105 | 0.1737 | 34.3967 |

The combined peak occurred at tick 17,839. Power peaked at 18,000, pipes at 15,586 and data at 36,000. No individual profile exceeded 50 ms. The combined maximum did not coincide with a scheduled reload. Its exact cause is unconfirmed.

## JVM heap

Values in MiB cover the worker JVM. Retained samples followed explicit GC requests before timing, at midpoint and after the run. Peak is the largest used-heap sample taken every 100 ticks. It includes transient allocations and may miss shorter spikes. JVM overhead and native memory are separate.

| Profile | Before | Midpoint | End | Change | Sampled high |
|---|---:|---:|---:|---:|---:|
| Combined | 43.31 | 45.97 | 47.74 | +4.42 | 528.84 |
| Power | 46.72 | 43.25 | 44.14 | −2.58 | 531.88 |
| Pipes | 43.60 | 36.78 | 37.65 | −5.95 | 247.89 |
| Data | 37.86 | 42.48 | 42.48 | +4.63 | 523.53 |

The combined run retained another 1.77 MiB between midpoint and finish. Caches, JIT warmup, test order and garbage collection affect these figures. This run cannot establish long-term absence of leaks.

## Network recalculation counts

Counts span all 72,000 ticks. Electrical routes are per origin. Neighborhoods are cached sets of adjacent connections shared between those routes. Data counts are component discoveries, and pipe counts are per origin and use. These counters include initialization and forced topology changes.

| Profile | Power routes | Neighborhood reads | Data | Item | Fluid |
|---|---:|---:|---:|---:|---:|
| Combined | 36,439 | 31,197 | 600 | 1,100 | 2,475 |
| Power | 24,027 | 29,597 | 0 | 0 | 2,475 |
| Pipes | 0 | 0 | 0 | 1,100 | 0 |
| Data | 16,700 | 29,150 | 600 | 0 | 100 |

The combined test averaged 0.506 power route builds, 0.0083 data discoveries, 0.0153 item routes and 0.0344 fluid routes per tick. The data profile includes turbine refill probes.

## Accounting and throughput

| Profile | Generated J | Used J | Remaining J | Plates | Items shipped | Crude processed mB | SD |
|---|---:|---:|---:|---:|---:|---:|---:|
| Combined | 499,495,680 | 498,262,863 | 1,232,817 | 1,686,845 | 2,367,600 | 18,612,500 | 20,400 |
| Power | 480,894,600 | 479,660,400 | 1,234,200 | 1,686,845 | 0 | 18,612,500 | 0 |
| Pipes | 0 | 0 | 0 | 0 | 2,367,600 | 0 | 0 |
| Data | 19,796,880 | 18,602,527 | 1,194,353 | 0 | 0 | 0 | 20,400 |

- Energy was counted in watt-ticks before conversion to joules. Consumption plus remaining buffers matched generation exactly in every run. The combined turbines used 124,873,920 mB at 4 J/mB. The power and data runs used 120,223,650 and 4,949,220 mB respectively.
- Each press consumed one ingot per plate. Finished plates matched net inputs after remaining stacks were subtracted. Combined throughput was 562.28 plates/s over 3,000 simulated active seconds at 20 TPS. Transport moved 789.2 items/s across 25 mixed lines, or 31.568 per line including disruptions. Source, destination and buffered cargo reconciled exactly.
- Each oil-processing profile completed 37,225 batches. Net depletion after local crude and pending feed was 18,612,500 mB. Output was 11,167,500 mB industrial fuel plus 7,445,000 mB feedstock. Volume and the 3:2 split both matched.
- Data and combined profiles each earned 20,400 Material SD, equivalent to 425 completed iron analyses. In each run, 1,475 independent checks compared online server count, CPU, RAM and available disk bytes with the corresponding network totals. No mismatches. Additional tests exercise GPU scaling, latency, drive bandwidth, interruption and charging once for shared discoveries.
- A separate legacy setup with 100 boilers, 1,000 pipes and 100 presses produced 5,900 plates over 2,400 ticks. The warm mean was 0.108 ms, p95 0.192 ms and maximum 14.627 ms. The isolated boiler route test recorded 6,600 cold reads and zero new reads during 30,000 cached cycles.

## Optimization and reproduction

Thread samples from the baseline caught repeated cable walks during topology changes. Sharing cable neighborhoods and grouping routes by endpoint role reduced the combined mean from 0.6107 to 0.4000 ms on the original harness. The matching peak changed from 292.7660 to 137.4491 ms. Production and accounting totals were identical. The final stricter run above reconstructed every tile and measured 0.4387 ms mean. Its p99 was higher than the initial 1.4403 ms, so improvement was not uniform.

Run the following from the repository root with Java 8 and Gradle 4.9.

```sh
DUST_STRESS=true gradle build renaissanceStress --rerun-tasks
```

The build runs with and without the JEI API. The environment flag enables both legacy stress cases. The explicit renaissanceStress task runs the four long profiles. See the PEAK, RESULT and TIMES lines or the Gradle XML reports. Use an actual client and a copy of a real save to assess GUI, render and disk performance.
