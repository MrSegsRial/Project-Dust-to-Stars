package dusttostars;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.inventory.Slot;

import java.util.Locale;

class ComputerScreen extends GuiContainer {
    boolean local;

    @Override
    protected void mouseClicked(int x, int y, int b) throws java.io.IOException {
        if (b == 0
                && x - guiLeft >= 220
                && x - guiLeft < 269
                && y - guiTop >= 170
                && y - guiTop < 190
                && mc.player.inventory.getItemStack().isEmpty()) {
            mc.playerController.sendEnchantPacket(menu.windowId, 2);
            return;
        }
        if (v[15] != 0
                && x - guiLeft >= 218
                && x - guiLeft < 271
                && y - guiTop >= 144
                && y - guiTop < 164) {
            if (b == 0 && mc.player.inventory.getItemStack().isEmpty())
                mc.playerController.sendEnchantPacket(menu.windowId, 1);
            return;
        }
        if (x - guiLeft >= 104 && x - guiLeft < 268 && y - guiTop >= 21 && y - guiTop < 125) {
            local = !local;
            return;
        }
        super.mouseClicked(x, y, b);
    }

    final ComputerMenu menu;
    final long[] v;
    static final int LIGHT = 0xffecf4f8, MINT = 0xff64efcd, GOLD = 0xffffc577, SOFT = 0xff92abc1;

    ComputerScreen(ComputerMenu c) {
        super(c);
        menu = c;
        v = c.values;
        xSize = 274;
        ySize = 225;
    }

    void box(int x, int y, int w, int h, int color) {
        drawRect(x, y, x + w, y + h, color);
    }

    void text(String s, int x, int y, int color) {
        fontRenderer.drawString(s, x, y, color);
    }

    String rate(long n) {
        return n % 100 == 0 ? Long.toString(n / 100) : String.format(Locale.ROOT, "%.2f", n / 100d);
    }

    void metric(String key, String value, int y) {
        text(key, 111, y, SOFT);
        String s = fontRenderer.trimStringToWidth(value, 110);
        text(s, 262 - fontRenderer.getStringWidth(s), y, LIGHT);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float t, int mx, int my) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(guiLeft, guiTop, 0);
        box(0, 0, xSize, ySize, 0xff0b1620);
        box(2, 2, 270, 221, 0xff486377);
        box(3, 3, 268, 219, 0xff101d2a);
        box(6, 6, 262, 12, 0xff31485b);
        box(6, 6, 2, 12, MINT);
        text(
                (menu.tile.server() ? "SERVER" : "COMPUTER")
                        + (menu.tile.parts.getStackInSlot(0).getItem() instanceof Hardware
                                ? "  /  0"
                                        + ((Hardware) menu.tile.parts.getStackInSlot(0).getItem())
                                                .bits
                                : ""),
                10,
                8,
                GOLD);
        String status = ComputerTile.Status.values()[(int) v[0]].label;
        text(status, 263 - fontRenderer.getStringWidth(status), 8, v[0] == 0 ? MINT : 0xffff9766);
        box(6, 21, 94, 104, 0xff263b4d);
        box(104, 21, 164, 104, 0xff101f2b);
        text("Board", 9, 24, SOFT);
        text("CPU", 44, 24, SOFT);
        text("GPU", 77, 24, SOFT);
        text("RAM modules", 11, 57, SOFT);
        text("Power", 11, 91, SOFT);
        text("Cooler", 58, 91, SOFT);
        for (int i = 0; i < inventorySlots.inventorySlots.size(); i++) {
            Slot s = menu.getSlot(i);
            boolean enabled = i >= 9 || menu.tile.enabled(i);
            box(s.xPos - 1, s.yPos - 1, 18, 18, 0xff101922);
            box(s.xPos, s.yPos, 16, 16, enabled ? 0xff4c6375 : 0xff192e3a);
            if (!enabled) text("-", s.xPos + 5, s.yPos + 4, SOFT);
        }
        if (local || v[8] == 0 || v[0] != 0 || menu.tile.server()) {
            metric("CPU", Units.rate(v[1], false), 26);
            metric("GPU", Units.rate(v[2], true), 39);
            metric("RAM", Units.memory(v[3]), 52);
            metric("Delay", rate(v[4]) + " ns", 65);
            metric("Load", v[5] + " / " + v[6] + " W", 78);
            text(
                    v[7] == 1
                            ? "Cooling limit  -20%"
                            : !menu.tile.server() && v[8] > 0 && v[0] == 0
                                    ? "Local    > Server pool"
                                    : "Local hardware",
                    111,
                    94,
                    v[7] == 1 ? GOLD : MINT);
        } else {
            metric("CPU", Units.rate(v[11], false), 26);
            metric("GPU", Units.rate(v[12], true), 39);
            metric("RAM", Units.memory(v[13]), 52);
            metric("Draw", v[14] + " W", 65);
            metric("Online", v[10] + " / " + v[9] + " servers", 78);
            text("Server pool   > Local", 111, 94, MINT);
        }
        text(
                v[8] == 1 ? "Data link connected" : "Data link offline",
                111,
                110,
                v[8] == 1 ? MINT : SOFT);
        text(
                !menu.tile.boardFree()
                        ? "Remove cards before the board"
                        : "Match CPU, GPU and RAM to board",
                10,
                129,
                SOFT);
        if (!menu.tile.server()) {
            box(220, 144, 49, 19, v[15] != 0 ? 0xff176056 : 0xff263b4d);
            text("Research", 222, 150, v[15] != 0 ? MINT : SOFT);
        }
        box(220, 170, 49, 19, 0xff176056);
        text("Disk " + (menu.tile.server() ? "6" : "2"), 224, 176, MINT);
        GlStateManager.popMatrix();
        GlStateManager.color(1, 1, 1, 1);
    }

    @Override
    public void drawScreen(int x, int y, float t) {
        drawDefaultBackground();
        super.drawScreen(x, y, t);
        renderHoveredToolTip(x, y);
        if (x - guiLeft >= 220 && x - guiLeft < 269 && y - guiTop >= 170 && y - guiTop < 190)
            drawHoveringText(
                    "Server pool   "
                            + Units.memory(v[16])
                            + " free   R "
                            + Units.memory(v[17])
                            + "/s / W "
                            + Units.memory(v[18])
                            + "/s",
                    x,
                    y);
    }
}
