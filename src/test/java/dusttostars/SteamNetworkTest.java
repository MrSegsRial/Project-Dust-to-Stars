package dusttostars;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.util.math.BlockPos;
import org.junit.Test;
import static org.junit.Assert.*;

public class SteamNetworkTest {
    private final BlockPos origin = new BlockPos(0, 64, 0);
    private final Map<BlockPos, TankShape.Part> blocks = new HashMap<>();

    private int size() {
        return TankShape.size(origin, p -> blocks.getOrDefault(p, TankShape.Part.AIR));
    }

    private void shell(int width) {
        for (int x = 0; x < width; x++)
            for (int y = 0; y < width; y++)
                for (int z = 0; z < width; z++)
                    if (width == 2 || x != 1 || y != 1 || z != 1)
                        blocks.put(origin.add(x,y,z), TankShape.Part.CASING);
        blocks.put(origin, TankShape.Part.CONTROLLER);
    }

    @Test public void smallTankRequiresAllSevenCasingsAndOneController() {
        shell(2);
        assertEquals(2, size());
        blocks.remove(origin.up());
        assertEquals(0, size());
        blocks.put(origin.up(), TankShape.Part.CONTROLLER);
        assertEquals(0, size());
        blocks.put(origin.up(), TankShape.Part.CASING);
        assertEquals(2, size());
    }

    @Test public void largeTankRequiresAnEmptyCenterAndLoadedShell() {
        shell(3);
        assertEquals(3, size());
        blocks.put(origin.add(1,1,1), TankShape.Part.OTHER);
        assertEquals(0, size());
        blocks.remove(origin.add(1,1,1));
        blocks.put(origin.add(2,2,2), TankShape.Part.UNLOADED);
        assertEquals(0, size());
    }

    private int send(int amount, java.util.function.Predicate<BlockPos> pipe,
                     java.util.function.ToIntBiFunction<BlockPos,Integer> move) {
        return SteamRoute.send(new PipeGraph().ports(origin,PipeGraph.Use.STORE, p ->
                pipe.test(p) ? PipeGraph.Kind.PIPE : PipeGraph.Kind.TANK),amount,move);
    }

    @Test public void loopSplitsOnlyTheRemainingSteam() {
        BlockPos near = origin.east(2), far = origin.south(3);
        Map<BlockPos,Integer> received = new HashMap<>();
        int sent = send(200, p -> p.equals(origin.east()) || p.equals(origin.south())
                || p.equals(origin.south().east()) || p.equals(origin.south(2)), (p, offered) -> {
            if (!p.equals(near) && !p.equals(far)) return 0;
            int accepted = p.equals(near) ? Math.min(35, offered) : offered;
            assertNull(received.put(p, accepted));
            return accepted;
        });
        assertEquals(200, sent);
        assertEquals(Integer.valueOf(35), received.get(near));
        assertEquals(Integer.valueOf(165), received.get(far));
    }

    @Test public void fullOrDisconnectedDestinationsConsumeNothing() {
        assertEquals(0, send(200, p -> false, (p, n) -> n));
        assertEquals(0, send(200, p -> p.equals(origin.east()), (p, n) -> 0));
    }

    @Test public void everyShellPositionAcceptsAController() {
        for (int width : new int[]{2, 3}) {
            blocks.clear();
            shell(width);
            blocks.put(origin, TankShape.Part.CASING);
            for (BlockPos p : blocks.keySet()) {
                blocks.put(p, TankShape.Part.CONTROLLER);
                assertEquals(width, TankShape.size(p, pos -> blocks.getOrDefault(pos, TankShape.Part.AIR)));
                blocks.put(p, TankShape.Part.CASING);
            }
        }
    }

    @Test public void aNearlyFullTankOnlyTakesAvailableSpace() {
        BlockPos tank = origin.up(3);
        int sent = send(200, p -> p.equals(origin.up()) || p.equals(origin.up(2)),
                (p, amount) -> p.equals(tank) ? Math.min(amount, 17) : 0);
        assertEquals(17, sent);
    }
}
