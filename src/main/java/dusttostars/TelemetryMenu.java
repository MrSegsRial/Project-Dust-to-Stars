package dusttostars;

import net.minecraft.inventory.*;

/** Changed 16-bit words only, even for 64-bit SD and pooled performance. */
abstract class TelemetryMenu extends Container {
    final long[] values = new long[48];

    final void sync(int i, long v) {
        long diff = values[i] ^ v;
        values[i] = v;
        if (diff == 0) return;
        for (int j = 0; j < 4; j++)
            if (((diff >>> (16 * j)) & 65535) != 0)
                for (IContainerListener l : listeners)
                    l.sendWindowProperty(this, i * 4 + j, (int) (v >>> (16 * j)) & 65535);
    }

    @Override
    public void updateProgressBar(int id, int v) {
        if (id < 0 || id >= values.length * 4) return;
        int shift = id % 4 * 16;
        values[id / 4] = values[id / 4] & ~(65535L << shift) | (v & 65535L) << shift;
    }
}
