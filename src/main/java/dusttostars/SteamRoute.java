package dusttostars;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.ToIntBiFunction;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;

final class SteamRoute {
    static final int MAX_PIPES = 256;

    // Visit each junction and destination once, nearest first. Never store steam in a pipe.
    static int send(BlockPos source, int amount, Predicate<BlockPos> pipe,
                    ToIntBiFunction<BlockPos, Integer> offer) {
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        seen.add(source);
        queue.add(source);
        int remaining = amount;
        int pipes = 0;
        while (!queue.isEmpty() && remaining > 0) {
            BlockPos current = queue.remove();
            for (EnumFacing face : EnumFacing.values()) {
                BlockPos next = current.offset(face);
                if (!seen.add(next)) continue;
                if (pipe.test(next)) {
                    if (++pipes <= MAX_PIPES) queue.add(next);
                } else if (!current.equals(source)) {
                    remaining -= offer.applyAsInt(next, remaining);
                    if (remaining == 0) break;
                }
            }
        }
        return amount - remaining;
    }
}
