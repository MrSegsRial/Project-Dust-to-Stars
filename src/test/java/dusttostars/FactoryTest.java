package dusttostars;

import static dusttostars.PipeGraph.Kind.*;
import static dusttostars.PipeGraph.Use.*;

import static org.junit.Assert.*;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;

import org.junit.Test;

import java.util.*;
import java.util.function.Function;

public class FactoryTest {
    @Test
    public void valvesAndChunkBoundariesInvalidateCachedDestinations() {
        PipeGraph graph = new PipeGraph();
        BlockPos pos = new BlockPos(14, 64, 0);
        Map<BlockPos, PipeGraph.Kind> blocks = new HashMap<>();
        blocks.put(pos.east(), PIPE);
        blocks.put(pos.east(2), PIPE);
        blocks.put(pos.east(3), TANK);
        blocks.put(pos.east().up(), WASHER);
        Function<BlockPos, PipeGraph.Kind> read = p -> blocks.getOrDefault(p, NONE);
        assertEquals(pos.east(3), graph.ports(pos, STORE, read).get(0).pos);
        assertEquals(pos.east().up(), graph.ports(pos, WATER, read).get(0).pos);
        blocks.remove(pos.east(2));
        graph.changed(pos.east(2));
        assertTrue(graph.ports(pos, STORE, read).isEmpty());
        blocks.put(pos.east(2), PIPE);
        graph.chunk(ChunkPos.asLong(1, 0));
        assertEquals(1, graph.ports(pos, STORE, read).size());
        graph.changed(pos.up(10));
        assertEquals(
                1,
                graph.ports(
                                pos,
                                STORE,
                                p -> {
                                    throw new AssertionError();
                                })
                        .size());
    }

    @Test
    public void itemLinesFindOnlyInventoriesAndDeduplicateSides() {
        BlockPos src = new BlockPos(0, 64, 0);
        PipeGraph graph = new PipeGraph();
        List<PipeGraph.Port> result =
                graph.ports(
                        src,
                        ITEMS,
                        p ->
                                p.equals(src.east()) || p.equals(src.up())
                                        ? PIPE
                                        : p.equals(src.up().east()) || p.equals(src)
                                                ? INVENTORY
                                                : NONE);
        assertEquals(1, result.size());
        assertEquals(src.up().east(), result.get(0).pos);
    }

    @Test
    public void processingBalance() {
        assertEquals(3, MachineKind.MIXER.inputCount());
        assertEquals(4, MachineKind.MIXER.recipes.get("dusttostars:copper_dust").count);
        assertEquals(4, MachineKind.COMPRESSOR.inputCount());
        assertEquals(
                "dense_steel_plate",
                MachineKind.COMPRESSOR.recipes.get("dusttostars:steel_plate").name);
        assertEquals(3, MachineKind.WASHER.recipes.get("minecraft:iron_ore").count);
    }

    @Test
    public void hundredBoilersThousandPipes() {
        org.junit.Assume.assumeTrue("Opt in with DUST_STRESS=true", Boolean.parseBoolean(System.getenv("DUST_STRESS")));
        PipeGraph graph = new PipeGraph();
        Map<BlockPos, PipeGraph.Kind> grid = new HashMap<>();
        for (int x = 0; x < 1000; x++) grid.put(new BlockPos(x, 64, 0), PIPE);
        BlockPos tank = new BlockPos(1000, 64, 0);
        grid.put(tank, TANK);
        BoilerCycle[] boilers = new BoilerCycle[100];
        BlockPos[] pos = new BlockPos[100];
        for (int i = 0; i < 100; i++) {
            pos[i] = new BlockPos(i * 10, 65, 0);
            grid.put(pos[i], BOILER);
            boilers[i] = new BoilerCycle();
            boilers[i].heat = 100;
            boilers[i].water = 4000;
        }
        int[] reads = {0};
        Function<BlockPos, PipeGraph.Kind> lookup =
                p -> {
                    reads[0]++;
                    return grid.getOrDefault(p, NONE);
                };
        long start = System.nanoTime();
        for (BlockPos source : pos)
            assertEquals(tank, graph.ports(source, STORE, lookup).get(0).pos);
        int cold = reads[0];
        assertTrue(cold <= 6600);
        long warm = System.nanoTime();
        int total = 0;
        int[] ash = {0};
        for (int second = 0; second < 300; second++) {
            for (int i = 0; i < 100; i++) {
                assertTrue(boilers[i].advance(0, 64, slot -> 80, () -> ash[0]++));
                total +=
                        SteamRoute.send(
                                graph.ports(pos[i], STORE, lookup),
                                BoilerCycle.STEAM_PER_BATCH,
                                (p, n) -> n);
            }
        }
        long end = System.nanoTime();
        assertEquals(3000000, total);
        assertEquals(300, ash[0]);
        assertEquals(cold, reads[0]);
        System.out.printf(
                "Factory benchmark cold %.2f ms (%d reads), 30000 cached boiler cycles %.2f ms (%d"
                        + " new reads)%n",
                (warm - start) / 1e6, cold, (end - warm) / 1e6, reads[0] - cold);
    }
}
