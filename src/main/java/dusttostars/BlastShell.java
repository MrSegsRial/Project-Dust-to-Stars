package dusttostars;

/** Top views from the controller side, packed from the base upwards. */
final class BlastShell {
    static final int CONTROLLER = 7;
    static final long COMPLETE = (1L << 36) - 1;

    interface Casing {
        boolean present(int right, int height, int back);
    }

    static long inspect(Casing casing) {
        long mask = 1L << CONTROLLER;
        for (int i = 0; i < 36; i++) {
            if (i != CONTROLLER && casing.present(i % 3 - 1, i / 9, 2 - i % 9 / 3))
                mask |= 1L << i;
        }
        return mask;
    }

    static int layer(long mask, int height) {
        return (int) (mask >>> (height * 9)) & 511;
    }
}
