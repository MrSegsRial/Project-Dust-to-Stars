package dusttostars;

import java.util.function.IntUnaryOperator;

final class MachineCycle {
    static final int BUFFER = 2000;
    int steam;
    int progress;
    String input = "";

    enum State {
        IDLE,
        BLOCKED,
        NO_STEAM,
        RUNNING,
        FINISHED,
        MORE_INPUT,
        NEED_WATER
    }

    // Charge independently of crafting, including when there is no input.
    void refill(IntUnaryOperator draw) {
        int room = BUFFER - steam;
        if (room > 0) steam += draw.applyAsInt(Math.min(200, room));
    }

    State tick(MachineKind kind, String current, boolean fits) {
        if (!input.equals(current)) {
            input = current;
            progress = 0;
        }
        if (current.isEmpty()) return State.IDLE;
        if (!fits) return State.BLOCKED;
        int cost = MachineKind.STEAM_PER_TICK;
        if (steam < cost) return State.NO_STEAM;
        steam -= cost;
        if (++progress < kind.ticks) return State.RUNNING;
        progress = 0;
        return State.FINISHED;
    }
}
