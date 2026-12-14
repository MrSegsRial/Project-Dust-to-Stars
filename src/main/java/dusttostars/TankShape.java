package dusttostars;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Function;

final class TankShape {
    enum Part {
        AIR,
        CASING,
        CONTROLLER,
        OTHER,
        UNLOADED
    }

    // Check the entire connected shell so two controllers cannot share the same walls.
    static int size(BlockPos controller, Function<BlockPos, Part> part) {
        if (part.apply(controller) != Part.CONTROLLER) return 0;
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        seen.add(controller);
        queue.add(controller);
        int count = 0;
        int x = controller.getX(), y = controller.getY(), z = controller.getZ();
        int maxX = x, maxY = y, maxZ = z;
        while (!queue.isEmpty()) {
            BlockPos p = queue.remove();
            if (++count > 26) return 0;
            x = Math.min(x, p.getX());
            y = Math.min(y, p.getY());
            z = Math.min(z, p.getZ());
            maxX = Math.max(maxX, p.getX());
            maxY = Math.max(maxY, p.getY());
            maxZ = Math.max(maxZ, p.getZ());
            for (Direction face : Direction.values()) {
                BlockPos next = p.relative(face);
                if (!seen.add(next)) continue;
                Part type = part.apply(next);
                if (type == Part.UNLOADED || type == Part.CONTROLLER) return 0;
                if (type == Part.CASING) queue.add(next);
            }
        }
        int width = maxX - x + 1;
        if (maxY - y + 1 != width || maxZ - z + 1 != width) return 0;
        if (width == 2 && count == 8) return 2;
        if (width == 3 && count == 26 && part.apply(new BlockPos(x + 1, y + 1, z + 1)) == Part.AIR)
            return 3;
        return 0;
    }
}
