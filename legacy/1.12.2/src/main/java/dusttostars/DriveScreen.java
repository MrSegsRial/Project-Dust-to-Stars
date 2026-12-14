package dusttostars;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import java.io.IOException;

final class DriveScreen extends GuiContainer {
    final DriveMenu menu;
    final long[] v;
    int selected;
    static final int DARK = 0xff0b1520,
            FACE = 0xff192b3b,
            EDGE = 0xff375265,
            MINT = 0xff61ead6,
            TEXT = 0xffe7f3ff,
            GRAY = 0xffa7b8c8,
            GOLD = 0xffffbd68;

    DriveScreen(DriveMenu c) {
        super(c);
        menu = c;
        v = c.values;
        xSize = 238;
        ySize = 230;
    }

    void box(int x, int y, int w, int h, int color) {
        drawRect(x, y, x + w, y + h, color);
    }

    void text(String s, int x, int y, int color) {
        fontRenderer.drawString(s, x, y, color);
    }

    void right(String s, int x, int y, int color) {
        text(s, x - fontRenderer.getStringWidth(s), y, color);
    }

    void button(String s, int x, int y, int w, boolean enabled) {
        box(x, y, w, 13, enabled ? 0xff235261 : FACE);
        text(s, x + (w - fontRenderer.getStringWidth(s)) / 2, y + 2, enabled ? MINT : GRAY);
    }

    ItemStack chosen() {
        return menu.getSlot(selected).getStack();
    }

    boolean available(int field, boolean write) {
        ItemStack s = chosen();
        if (v[0] != 2 || v[4] != 0 || !HardDisk.valid(s)) return false;
        return write
                ? v[field + 1] > 0 && ((HardDisk) s.getItem()).free(s) > 0
                : HardDisk.data(s, field) > 0;
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float t, int mx, int my) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(guiLeft, guiTop, 0);
        box(0, 0, 238, 230, EDGE);
        box(1, 1, 236, 228, DARK);
        box(4, 4, 230, 14, FACE);
        text(
                "DISKS  /  "
                        + (menu.count == 4
                                ? "RESEARCH STATION"
                                : menu.count == 6 ? "SERVER" : "COMPUTER"),
                8,
                7,
                TEXT);
        button("Back", 193, 4, 39, true);
        for (int i = 0; i < menu.inventorySlots.size(); i++) {
            Slot s = menu.getSlot(i);
            if (i < menu.count) {
                box(s.xPos - 4, 19, 24, 30, i == selected ? 0xff246359 : FACE);
                text("0" + (i + 1), s.xPos + 2, 21, i == selected ? MINT : GRAY);
            }
            box(s.xPos - 1, s.yPos - 1, 18, 18, i == selected ? MINT : EDGE);
            box(s.xPos, s.yPos, 16, 16, 0xff46586a);
        }
        ItemStack stack = chosen();
        if (HardDisk.valid(stack)) {
            HardDisk d = (HardDisk) stack.getItem();
            text(
                    (d.read >= 8192 && d.capacity < 262144 ? "SSD" : "HDD")
                            + "   "
                            + Units.memory(d.capacity - d.free(stack))
                            + "/"
                            + Units.memory(d.capacity),
                    8,
                    53,
                    MINT);
            right(
                    "R " + Units.memory(d.read) + "/s W " + Units.memory(d.write) + "/s",
                    230,
                    53,
                    GRAY);
        } else text("Insert a disk   /   Click a bay number", 8, 53, GRAY);
        box(6, 65, 226, 12, FACE);
        text("SD", 10, 67, GRAY);
        right("Station", 107, 67, GRAY);
        right("Disk", 147, 67, GRAY);
        for (int i = 0; i < 3; i++) {
            int y = 79 + i * 15;
            text(new String[] {"Material", "Eng.", "Compute"}[i], 8, y + 2, TEXT);
            right(
                    v[0] == 0
                            ? "-"
                            : v[i + 1] > 999999
                                    ? String.format(
                                            java.util.Locale.ROOT, "%.1e", (double) v[i + 1])
                                    : Long.toString(v[i + 1]),
                    107,
                    y + 2,
                    GOLD);
            right("" + HardDisk.data(stack, i), 147, y + 2, MINT);
            button("Write", 152, y, 39, available(i, true));
            button("Read", 193, y, 38, available(i, false));
        }
        if (v[4] != 0) {
            int op = (int) v[4] - 1;
            text(
                    ((op & 1) == 0 ? "Writing " : "Reading ")
                            + Research.FIELDS[op % 6 / 2]
                            + "  /  Bay "
                            + (op / 6 + 1),
                    8,
                    130,
                    GOLD);
            button("Stop", 193, 127, 38, true);
        } else
            text(
                    v[0] == 0
                            ? "Power host and connect a station"
                            : v[0] == 1
                                    ? "Station needs electricity"
                                    : "Station   " + v[5] + "  " + v[6] + "  " + v[7],
                    8,
                    129,
                    GRAY);
        GlStateManager.popMatrix();
        GlStateManager.color(1, 1, 1, 1);
    }

    void action(int id) {
        mc.playerController.sendEnchantPacket(menu.windowId, id);
    }

    @Override
    protected void mouseClicked(int x, int y, int b) throws IOException {
        int u = x - guiLeft, r = y - guiTop;
        if (b == 0 && mc.player.inventory.getItemStack().isEmpty()) {
            if (u >= 193 && u < 232 && r >= 4 && r < 17) {
                action(50);
                return;
            }
            for (int i = 0; i < menu.count; i++)
                if (Math.abs(u - menu.getSlot(i).xPos - 8) < 13 && r >= 19 && r < 31) {
                    selected = i;
                    return;
                }
            if (u >= 193 && u < 231 && r >= 127 && r < 140) {
                action(0);
                return;
            }
            if (u >= 152 && u < 231 && r >= 79 && r < 124) {
                int field = (r - 79) / 15;
                boolean write = u < 192;
                if (available(field, write)) action(1 + selected * 6 + field * 2 + (write ? 0 : 1));
                return;
            }
        }
        super.mouseClicked(x, y, b);
    }

    @Override
    public void drawScreen(int x, int y, float t) {
        drawDefaultBackground();
        super.drawScreen(x, y, t);
        renderHoveredToolTip(x, y);
        if (y - guiTop >= 79 && y - guiTop < 124 && x - guiLeft >= 152 && x - guiLeft < 231)
            drawHoveringText(
                    x - guiLeft < 192
                            ? "Move station SD to this disk"
                            : "Move disk data to the station",
                    x,
                    y);
    }
}
