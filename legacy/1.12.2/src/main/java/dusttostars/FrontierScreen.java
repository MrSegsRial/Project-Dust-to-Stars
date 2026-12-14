package dusttostars;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;

import java.io.IOException;

final class FrontierScreen extends GuiContainer {
    final FrontierMenu m;
    final long[] v;
    static final int LIGHT = 0xffedf8ff, CYAN = 0xff61eee1, GOLD = 0xffffb854, DIM = 0xff9eb8d4;

    FrontierScreen(FrontierMenu m) {
        super(m);
        this.m = m;
        v = m.values;
        xSize = 232;
        ySize = 206;
    }

    void text(String s, int x, int y, int color) {
        fontRenderer.drawString(fontRenderer.trimStringToWidth(s, 224 - x), x, y, color);
    }

    void bar(int x, int y, int width, long value, long max, int color) {
        drawRect(x, y, x + width, y + 4, 0xff07121d);
        if (value > 0)
            drawRect(
                    x,
                    y,
                    x + (int) Math.min(width, width * value / Math.max(1, max)),
                    y + 4,
                    color);
    }

    @Override
    public void drawScreen(int x, int y, float partial) {
        drawDefaultBackground();
        super.drawScreen(x, y, partial);
        renderHoveredToolTip(x, y);
        if (m.plant != null && m.plant.tank()) {
            int u = x - guiLeft - 9, w = y - guiTop - 36;
            if (u >= 0 && u < 220 && w >= 0 && w < 85) {
                net.minecraftforge.fluids.FluidStack a =
                        m.plant.bank().slots[u / 110 + 2 * (w / 17)];
                if (a != null)
                    drawHoveringText(a.getLocalizedName() + "  " + a.amount + " mB", x, y);
            }
            if (u >= 153 && w >= -16 && w < 0)
                drawHoveringText("Send to receiving tanks via steel pipes", x, y);
        }
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partial, int mouseX, int mouseY) {
        int x = guiLeft, y = guiTop;
        drawRect(x, y, x + xSize, y + ySize, 0xff496984);
        drawRect(x + 1, y + 1, x + xSize - 1, y + ySize - 1, 0xff122237);
        drawRect(x + 2, y + 2, x + 230, y + 18, 0xff243d54);
        drawRect(x + 2, y + 18, x + 230, y + 19, CYAN);
        for (Slot s : m.inventorySlots) {
            int u = x + s.xPos, w = y + s.yPos;
            drawRect(u - 1, w - 1, u + 17, w + 17, 0xff405772);
            drawRect(u, w, u + 16, w + 16, 0xff091728);
        }
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int x, int y) {
        text(new net.minecraft.item.ItemStack(m.tile.getBlockType()).getDisplayName(), 8, 6, LIGHT);
        if (m.quarry != null) {
            Quarry.Spec s = ((Quarry) m.tile.getBlockType()).spec;
            int layer = s.width * s.width, depth = s.limit(m.tile.getPos()) / layer;
            text(
                    s.width
                            + " x "
                            + s.width
                            + "    Depth "
                            + Math.min(depth, 1 + v[3] / layer)
                            + "/"
                            + depth
                            + "    "
                            + (v[5] == 1 ? "16-bit online" : "No compute"),
                    9,
                    24,
                    CYAN);
            text(FrontierMenu.quarryStates[(int) v[4]], 9, 36, GOLD);
            text(
                    "Draw "
                            + v[2]
                            + " / "
                            + s.watts
                            + " W   "
                            + (v[2] > 0
                                    ? v[6] / 20 + " J/t"
                                    : v[4] == 6 ? "Power shortfall" : "Standby"),
                    9,
                    48,
                    LIGHT);
            bar(9, 60, 214, v[0], s.ticks, CYAN);
            bar(9, 68, 214, v[3], layer * depth, GOLD);
            return;
        }
        if (m.plant.tank()) {
            FluidBank bank = m.plant.bank();
            text(
                    v[4] == 7
                            ? "Check structure"
                            : v[4] == 2
                                    ? "Research locked"
                                    : bank.large() ? bank.used + " / 1024000 mB" : "32000 mB each",
                    9,
                    23,
                    GOLD);
            text(bank.export ? "[Send ON]" : "[Send OFF]", 164, 23, CYAN);
            for (int i = 0; i < 10; i++) {
                int u = 9 + i % 2 * 110, w = 36 + i / 2 * 17;
                net.minecraftforge.fluids.FluidStack a = bank.slots[i];
                if (a == null) {
                    text("Empty", u, w, DIM);
                    continue;
                }
                FluidBadge.draw(a, u, w);
                String count = " " + a.amount;
                String name =
                        fontRenderer.trimStringToWidth(
                                a.getLocalizedName(), 86 - fontRenderer.getStringWidth(count));
                text(name + count, u + 15, w, LIGHT);
                bar(
                        u + 15,
                        w + 10,
                        86,
                        a.amount,
                        bank.large() ? FluidBank.SHARED : FluidBank.SMALL,
                        CYAN);
            }
            return;
        }
        text(FrontierMenu.states[(int) v[4]], 9, 24, GOLD);
        text(v[1] + " J  /  " + v[2] + " W", 125, 24, CYAN);
        bar(9, 36, 214, v[0], v[15], CYAN);
        boolean photo = m.id.equals(Fabrication.PHOTO);
        if (m.id.equals(Fabrication.GAS)) {
            String[] names = {"Water", "Hydrogen", "Oxygen"};
            for (int i = 0; i < 3; i++) {
                int w = 46 + i * 21;
                long value = v[i == 0 ? 5 : 12 + i];
                text(names[i] + "    " + value + " mB", 10, w, LIGHT);
                bar(10, w + 10, 212, value, i == 0 ? Industry.WATER : 8000, CYAN);
            }
            text("1,000 > 2,000 + 1,000 mB / 30 s", 9, 110, DIM);
            return;
        }
        text(">>>", 92, 51, CYAN);
        text(
                photo
                        ? "Wafer + reusable print + photoresist"
                        : m.id.equals(Fabrication.ION)
                                ? "Printed wafer + acid + redstone"
                                : "Functional wafer + casing per die",
                9,
                71,
                LIGHT);
        if (photo) {
            for (int i = 0; i < 4; i++) {
                int u = 9 + i * 54;
                drawRect(u, 84, u + 50, 99, v[3] == i ? 0xff236969 : 0xff293f56);
                text((i + 1) + "x " + Fabrication.CHANCE[i] + "%", u + 5, 88, LIGHT);
            }
            text("CPU / GPU yield per die   |   DRAM x4", 9, 106, DIM);
        } else text("Batch " + v[16] + "   /   " + v[0] + " of " + v[15] + " ticks", 9, 93, DIM);
    }

    @Override
    protected void mouseClicked(int x, int y, int b) throws IOException {
        int dx = x - guiLeft - 9, dy = y - guiTop - 84;
        if (m.plant != null
                && m.plant.tank()
                && b == 0
                && dx >= 153
                && dx < 216
                && dy >= -64
                && dy < -49) {
            mc.playerController.sendEnchantPacket(m.windowId, 5);
            return;
        }
        if (m.id.equals(Fabrication.PHOTO) && b == 0 && dx >= 0 && dx < 216 && dy >= 0 && dy < 15) {
            mc.playerController.sendEnchantPacket(m.windowId, dx / 54);
            return;
        }
        super.mouseClicked(x, y, b);
    }
}
