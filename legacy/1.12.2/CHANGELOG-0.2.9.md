# 0.2.9 · The Industrial Apex

* Added naturally generated sulfur ore, electric washing and sulfur in the abstract acid recipe. Starter rubber uses a clay ball and cactus green. The mod has no slimeball dependencies. Vanilla recipes are unchanged.
* Industrial tanks accept registered Forge fluids and preserve fluid tags, support automatic tank transfer through steel pipes and display contents on demand. The small and large steam structures have a single universal compartment with a readout. Steam consumers reject other fluids. Industrial storage and electrolysis check structure and research before water delivery.
* Electrolysis now reserves output room for 2,000 mB hydrogen and 1,000 mB oxygen before spending power. It consumes 1,000 mB water and 72,000 J in 30 seconds.
* Replaced placeholder motherboard and PSU art and refreshed 16-bit component icons. Kept existing hardware ratings and per-chip odds. Limited electrical adjacency chunk bookkeeping to the actual number of neighboring chunks.
* Added 43 Tier 2 Star Atlas goals with inventory recognition, prerequisite checks and one-time rewards. Added the Industrial Apex research project and assembly. The Tier 3 tab opens after claiming the milestone and contains no technologies.
* Preserved research keys. Tungsten now needs an online 8-bit or better server. The late branch requires 16-bit computing. Added a default 16-bit floor for new projects without an explicit architecture outside the legacy set.

## Verification

Java 8, Forge 1.12.2, Gradle 4.9. Local build passed. With JEI API, 138 passed and 2 skipped. Without JEI, 136 passed and 2 skipped. The skipped cases in both runs are the two separate opt-in legacy loads (connectedFactoryStress and hundredBoilersThousandPipes). The [expanded 288,000-tick benchmark](PERFORMANCE-0.2.9.md) ran twice separately.

Regression coverage includes unattended power generation and charging, machine scheduling, production chains, cached routes, data allocation, queue persistence, structure and quarry behavior, shared tank capacity, tagged fluid transfer and reload, both blocked gas outputs, mixed outcomes from one wafer, gated sulfur and final assembly, quest graph reachability, non-consuming claims and duplicate prevention. The built jar passed ZIP integrity, JSON parsing, asset reference and geometry checks and audio decoding.

## Remaining verification

The tests exercise Forge fixtures and JEI API registration. Check the actual client at multiple GUI scales, especially fluid sprites from other mods, the gauge packet on a remote server, the final Discovery Atlas node, quest-map navigation, JEI overlays and hardware icon readability. Verify natural sulfur distribution and real disk saves in a backed-up world. Existing worlds cannot infer previously placed items for new quests. Reacquire those items once. High-density processor yield remains weak. Reload spikes and retained heap figures are documented in the benchmark. No client frame-rate or low-end laptop measurements were taken.
