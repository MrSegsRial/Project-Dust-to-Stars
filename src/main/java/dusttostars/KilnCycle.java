package dusttostars;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import java.util.function.Predicate;

final class KilnCycle {
    static final int COKE = 300, STEEL = 600;
    int progress;

    enum State {
        INCOMPLETE,
        INPUT,
        FUEL,
        FULL,
        WORKING,
        DONE
    }

    State tick(boolean steel, boolean formed, boolean input, boolean fuel, boolean room) {
        if (!formed) return State.INCOMPLETE;
        if (!input) return State.INPUT;
        if (steel && !fuel) return State.FUEL;
        if (!room) return State.FULL;
        if (++progress < (steel ? STEEL : COKE)) return State.WORKING;
        progress = 0;
        return State.DONE;
    }

    static boolean formed(
            BlockPos controller,
            Direction front,
            Predicate<BlockPos> air,
            Predicate<BlockPos> wall) {
        BlockPos center = controller.relative(front.getOpposite());
        if (!air.test(center)) return false;
        for (BlockPos p :
                BlockPos.betweenClosed(center.offset(-1, -1, -1), center.offset(1, 1, 1))) {
            if (!p.equals(controller) && !p.equals(center) && !wall.test(p)) return false;
        }
        return true;
    }
}
