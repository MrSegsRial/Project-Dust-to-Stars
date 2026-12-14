package dusttostars;

import java.util.function.IntUnaryOperator;

final class BoilerCycle {
    static final int WATER_CAPACITY = 4000, STEAM_CAPACITY = 8000;
    static final int STEAM_PER_BATCH = 100;
    static final int AMBIENT = 20, BOILING = 100, MAX_HEAT = 200;
    int halfDegree;
    int water;
    int heat = AMBIENT;
    final int[] burn = new int[3];

    boolean addBucket() {
        if (water + 1000 > WATER_CAPACITY) return false;
        water += 1000;
        return true;
    }

    private boolean hasBurningFuel() {
        for (int remaining : burn) if (remaining > 0) return true;
        return false;
    }

    // Called once per second. At boiling point one burner can sustain production.
    boolean advance(int steam, int ashSpace, IntUnaryOperator consumeFuel, Runnable addAsh) {
        if (ashSpace <= 0 || water < 10 || steam + STEAM_PER_BATCH > STEAM_CAPACITY) return false;
        int burners = 0;
        for (int i = 0; i < burn.length; i++) {
            if (ashSpace == 0) break;
            if (heat >= BOILING && burn[i] == 0 && hasBurningFuel()) continue;
            if (burn[i] == 0) burn[i] = consumeFuel.applyAsInt(i);
            if (burn[i] > 0) {
                if (--burn[i] == 0) {
                    addAsh.run();
                    ashSpace--;
                }
                burners++;
                if (heat >= BOILING) break;
            }
        }
        if (burners == 0) {
            heat = Math.max(AMBIENT, heat - 1);
            if (heat == AMBIENT) halfDegree = 0;
            return false;
        }
        int gain = halfDegree + 3 * burners;
        heat = Math.min(MAX_HEAT, heat + gain / 2);
        halfDegree = heat == MAX_HEAT ? 0 : gain % 2;
        if (heat >= BOILING) water -= 10;
        return true;
    }
}
