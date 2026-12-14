package dusttostars;

import static dusttostars.PowerGrid.Role.*;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.Slot;

class PowerScreen extends Workshop {
    void recipes() {
        if (menu.role != LOAD) return;
        if (menu.tile.crusher()) index(MachineKind.CRUSHER);
        else {
            index(MachineKind.FURNACE);
            row("Industrial Alloy < Dense Steel Plate");
            row("Raw Silicon < Silica Dust");
            row("Silicon Ingot < Purified Silicon");
        }
    }

    final PowerMenu menu;
    final long[] d;

    PowerScreen(PowerMenu menu) {
        super(menu);
        this.menu = menu;
        d = menu.data;
        ySize = menu.role == LOAD ? 181 : 94;
    }

    @Override
    public void drawScreen(int x, int y, float t) {
        if (browsing(x, y)) return;
        drawDefaultBackground();
        super.drawScreen(x, y, t);
        renderHoveredToolTip(x, y);
        if (menu.role == LOAD
                && x >= guiLeft
                && x < guiLeft + xSize
                && y >= guiTop
                && y < guiTop + 19)
            drawHoveringText(
                    "Click for recipes / "
                            + capacity(1)
                            + " / "
                            + d[3] * 100 / Math.max(1, d[4])
                            + "%",
                    x,
                    y);
        if (x >= guiLeft + 9 && x < guiLeft + 167 && y >= guiTop + 20 && y < guiTop + 45)
            drawHoveringText(j(d[0]) + " / " + j(d[1]) + " J", x, y);
    }

    private String j(long n) {
        return (n / 20) + (n % 20 == 0 ? "" : "." + (n % 20 * 5 < 10 ? "0" : "") + (n % 20 * 5));
    }

    void bar(int x, int y, int w, long value, long max, int color) {
        drawRect(x, y, x + w, y + 9, 0xff0b111a);
        drawRect(
                x + 1,
                y + 1,
                x + 1 + (int) ((w - 2) * (value / (double) Math.max(1, max))),
                y + 8,
                color);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float t, int x, int y) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(guiLeft, guiTop, 0);
        drawRect(0, 0, xSize, ySize, 0xff152131);
        drawRect(2, 2, xSize - 2, ySize - 2, EDGE);
        drawRect(3, 3, xSize - 3, ySize - 3, INK);
        drawRect(5, 5, 171, 19, 0xff31485b);
        drawRect(5, 5, 8, 19, menu.role == LOAD ? GOLD : MINT);
        drawRect(6, 74, 170, 89, 0xff071420);
        bar(10, 34, 156, d[0], d[1], 0xff46edca);
        if (menu.role == LOAD) bar(43, 58, 90, d[3], d[4], 0xffffbd54);
        for (int i = 19; i < 164; i += 10) drawRect(i, 35, i + 1, 42, 0x77071724);
        if (menu.role == SOURCE) bar(10, 60, 156, d[3], d[4], 0xffb6d9ff);
        for (Slot s : inventorySlots.inventorySlots) {
            drawRect(s.xPos - 1, s.yPos - 1, s.xPos + 17, s.yPos + 17, 0xff071724);
            drawRect(s.xPos, s.yPos, s.xPos + 16, s.yPos + 16, 0xff354c60);
        }
        GlStateManager.popMatrix();
        GlStateManager.color(1, 1, 1, 1);
    }

    void label(String s, int y, int c) {
        s = fontRenderer.trimStringToWidth(s, 160);
        fontRenderer.drawString(s, 88 - fontRenderer.getStringWidth(s) / 2, y, c);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int x, int y) {
        label(
                I18n.format(menu.tile.getBlockType().getTranslationKey() + ".name")
                        + (menu.role == LOAD ? " [+]" : ""),
                8,
                0xffcf81);
        label(j(d[0]) + " / " + j(d[1]) + " J", 22, 0xaffff1);
        if (menu.role == SOURCE) label(d[3] + " / " + d[4] + " mB steam", 48, 0xbbdeff);
        if (menu.role == LOAD)
            label(
                    d[3] * 100 / Math.max(1, d[4]) + "%   " + Units.number(d[4] / 20d) + " s",
                    46,
                    MINT);
        if (menu.role == STORAGE) {
            label(Units.number(100d * d[0] / Math.max(1, d[1])) + "% charged", 48, MINT);
            label(
                    d[0] == 0 ? "Empty" : d[0] == d[1] ? "Full" : "Automatic charge / supply",
                    61,
                    0xffd5e3ea);
        }
        label(
                (menu.role == SOURCE
                                ? d[5] == 1
                                        ? "Generating"
                                        : d[5] == 2 ? "Buffer full" : "Need steam"
                                : menu.role == LOAD
                                        ? new String[] {
                                                    "Ready",
                                                    "Add input",
                                                    "Invalid input",
                                                    "Unlock metallurgy",
                                                    "Output full",
                                                    "Low power",
                                                    "Working"
                                                }
                                                [(int) d[5]]
                                        : "Transfer limit")
                        + "  "
                        + d[2]
                        + " W",
                77,
                0xffcf81);
    }
}
