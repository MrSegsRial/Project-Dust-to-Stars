package dusttostars;

import java.util.function.IntUnaryOperator;

final class MachineCycle {
    static final int BUFFER = 100;
    int steam;
    int progress;
    String input = "";

    enum State { IDLE, BLOCKED, NO_STEAM, RUNNING, FINISHED }

    State tick(MachineKind kind, String current, boolean fits, IntUnaryOperator draw) {
        if (!input.equals(current)) {
            input = current;
            progress = 0;
        }
        if (current.isEmpty()) return State.IDLE;
        if (!fits) return State.BLOCKED;
        int cost = MachineKind.STEAM_PER_TICK;
        if (steam < cost) {
            int request = Math.min(BUFFER, (kind.ticks - progress) * cost) - steam;
            steam += draw.applyAsInt(request);
        }
        if (steam < cost) return State.NO_STEAM;
        steam -= cost;
        if (++progress < kind.ticks) return State.RUNNING;
        progress = 0;
        return State.FINISHED;
    }
}
