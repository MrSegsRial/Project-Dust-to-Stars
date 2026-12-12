package dusttostars;

import net.minecraft.util.math.BlockPos;

import java.util.List;
import java.util.function.ToIntBiFunction;

final class SteamRoute {
    // Only debit what each endpoint actually accepts or supplies.
    static int send(
            List<PipeGraph.Port> ports, int amount, ToIntBiFunction<BlockPos, Integer> move) {
        int remaining = amount;
        for (PipeGraph.Port port : ports) {
            if (remaining <= 0) break;
            remaining -= move.applyAsInt(port.pos, remaining);
        }
        return amount - remaining;
    }
}
