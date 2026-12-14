package dusttostars;

import net.minecraft.inventory.Slot;

final class WarehouseScreen extends Workshop {
    final Warehouse menu;

    WarehouseScreen(Warehouse m) {
        super(m);
        menu = m;
        ySize = 218;
    }

    protected void drawGuiContainerBackgroundLayer(float f, int x, int y) {
        drawRect(guiLeft, guiTop, guiLeft + 176, guiTop + 218, EDGE);
        drawRect(guiLeft + 2, guiTop + 2, guiLeft + 174, guiTop + 216, INK);
        fontRenderer.drawString("LARGE CRATE", guiLeft + 8, guiTop + 9, MINT);
        for (int i = 0; i < 2; i++) {
            int a = guiLeft + 104 + i * 32;
            drawRect(a, guiTop + 5, a + 30, guiTop + 19, i == menu.page ? EDGE : 0xff26384b);
            fontRenderer.drawString("" + (i + 1), a + 12, guiTop + 8, GOLD);
        }
        for (Slot s : inventorySlots.inventorySlots)
            drawRect(
                    guiLeft + s.xPos,
                    guiTop + s.yPos,
                    guiLeft + s.xPos + 16,
                    guiTop + s.yPos + 16,
                    0xff43576b);
    }

    public void drawScreen(int x, int y, float f) {
        drawDefaultBackground();
        super.drawScreen(x, y, f);
        renderHoveredToolTip(x, y);
    }

    protected void mouseClicked(int x, int y, int b) throws java.io.IOException {
        if (y - guiTop >= 5 && y - guiTop < 20 && x - guiLeft >= 104 && x - guiLeft < 168) {
            mc.playerController.sendEnchantPacket(menu.windowId, (x - guiLeft - 104) / 32);
            return;
        }
        super.mouseClicked(x, y, b);
    }
}
