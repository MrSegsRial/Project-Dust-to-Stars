package dusttostars;

import net.minecraft.client.gui.inventory.GuiContainer;

final class MeterScreen extends GuiContainer {
    final Meter.Menu m;

    MeterScreen(Meter.Menu m) {
        super(m);
        this.m = m;
        xSize = 282;
        ySize = 230;
    }

    int line;

    void row(String label, String value, int color) {
        int y = guiTop + 26 + line++ * 14;
        if (line % 2 == 1) drawRect(guiLeft + 7, y - 3, guiLeft + 275, y + 10, 0xff20364b);
        fontRenderer.drawString(label, guiLeft + 11, y, 0xffc7d7df);
        value = fontRenderer.trimStringToWidth(value, 252 - fontRenderer.getStringWidth(label));
        fontRenderer.drawString(
                value, guiLeft + 270 - fontRenderer.getStringWidth(value), y, color);
    }

    protected void drawGuiContainerBackgroundLayer(float f, int x, int y) {
        int a = guiLeft, b = guiTop, c = Workshop.MINT, g = Workshop.GOLD;
        line = 0;
        drawRect(a, b, a + xSize, b + ySize, Workshop.EDGE);
        drawRect(a + 2, b + 2, a + 280, b + 228, Workshop.INK);
        fontRenderer.drawString(
                m.compute ? "COMPUTE   /   SERVER POOL" : "GRID   /   ELECTRICAL NETWORK",
                a + 11,
                b + 9,
                c);
        long[] v = m.values;
        if (m.compute) {
            row("Online / connected", v[0] + " / " + v[1], c);
            row("CPU / GPU", Units.rate(v[2], false) + " / " + Units.rate(v[3], true), c);
            row(
                    "RAM / max delay",
                    Units.memory(v[4]) + " / " + Units.number(v[5] / 100d) + " ns",
                    c);
            row("Free / online drives", Units.memory(v[6]) + " / " + Units.memory(v[7]), c);
            row("Read / write", Units.memory(v[8]) + "/s / " + Units.memory(v[9]) + "/s", c);
            row("Online server draw", v[10] + " W", g);
            row("Simulation space", Units.memory(v[11]) + " reserved", g);
            row("Free for next job", Units.memory(Math.max(0, v[6] - v[11])), c);
            row("CPU / GPU available", v[11] > 0 ? "Leased to research" : "Full pool", g);
            row("Powered without disk", Long.toString(v[12]), g);
            for (ComputerTile.Status s : ComputerTile.Status.values())
                if (v[15 + s.ordinal()] > 0) {
                    row(s.label, Long.toString(v[15 + s.ordinal()]), g);
                    if (line >= 14) break;
                }
        } else {
            row("Sources / loads / batteries", v[0] + " / " + v[1] + " / " + v[2], c);
            row("Generation / rated", v[3] + " / " + v[4] + " W", c);
            row("Use / requested", v[5] + " / " + v[6] + " W", c);
            row("Balance", (v[3] - v[5]) + " W", g);
            row("Unmet demand", Math.max(0, v[6] - v[5]) + " W", g);
            row("Battery reserve", v[7] / 20 + " / " + v[8] / 20 + " J", c);
            row("Slowest segment", v[9] + " W", c);
            row("Saturated segments", Long.toString(v[10]), g);
            row("Cable segments", Long.toString(v[11]), c);
            row(
                    "Diagnosis",
                    v[11] == 0
                            ? "Connect a cable"
                            : v[6] <= v[5]
                                    ? "Load supplied"
                                    : v[10] > 0
                                            ? "Upgrade shared segments"
                                            : v[6] > v[4]
                                                    ? "Add generation"
                                                    : "Check fuel or storage",
                    g);
            row("Sample", "Last tick every 0.5 s", c);
            row("Balance", "Excludes battery transfers", c);
        }
    }

    public void drawScreen(int x, int y, float t) {
        drawDefaultBackground();
        super.drawScreen(x, y, t);
    }
}
