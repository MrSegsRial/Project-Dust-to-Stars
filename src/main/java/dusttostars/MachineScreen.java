package dusttostars;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.Slot;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
class MachineScreen extends GuiContainer {
    private final int[] values;
    private final MachineKind kind;

    MachineScreen(MachineContainer container) {
        super(container);
        values = container.values;
        kind = container.kind;
        ySize = 182;
    }

    @Override public void drawScreen(int x, int y, float partial) {
        drawDefaultBackground();
        super.drawScreen(x, y, partial);
        renderHoveredToolTip(x, y);
        int mx = x - guiLeft, my = y - guiTop;
        if (mx >= 16 && mx <= 160 && my >= 74 && my <= 83)
            drawHoveringText(values[0] + " / " + MachineCycle.BUFFER + " mB", x, y);
    }

    private void frame(int x, int y, int w, int h, int edge, int inside) {
        drawRect(x, y, x + w, y + h, edge);
        drawRect(x + 1, y + 1, x + w - 1, y + h - 1, inside);
    }

    @Override protected void drawGuiContainerBackgroundLayer(float partial, int mx, int my) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(guiLeft, guiTop, 0);
        frame(0, 0, xSize, ySize, 0xFF231915, 0xFFE0A867);
        frame(3, 3, 170, 176, 0xFF70452F, 0xFF353436);
        drawRect(5, 17, 171, 18, 0xFFA67247);
        frame(16, 74, 144, 9, 0xFFAC7745, 0xFF111C22);
        drawRect(18, 76, 18 + 140 * values[0] / MachineCycle.BUFFER, 81, 0xFF8FD6EA);
        int progress = 54 * values[1] / kind.ticks;
        drawRect(60, 43, 114, 49, 0xFF181719);
        drawRect(60, 43, 60 + progress, 49, 0xFFFFAF53);
        for (int i = 0; i < 7; i++)
            drawRect(112 + i, 39 + i, 113 + i, 53 - i, progress > 50 ? 0xFFFFAF53 : 0xFF181719);
        for (Slot slot : inventorySlots.inventorySlots)
            frame(slot.xPos - 1, slot.yPos - 1, 18, 18, 0xFF181719, 0xFF817B75);
        GlStateManager.popMatrix();
        GlStateManager.color(1, 1, 1, 1);
    }

    private void label(String text, int center, int y, int color) {
        fontRenderer.drawString(text, center - fontRenderer.getStringWidth(text) / 2, y, color);
    }

    @Override protected void drawGuiContainerForegroundLayer(int mx, int my) {
        label(I18n.format("tile.dusttostars." + kind.id + ".name"), 88, 7, 0xFFDA95);
        label(I18n.format("dusttostars." + kind.id + ".hint"), 88, 23, 0xE8DECA);
        MachineCycle.State state = MachineCycle.State.values()[values[2]];
        String status = I18n.format("dusttostars.machine." + state.name().toLowerCase(java.util.Locale.ROOT));
        label(status + "  |  " + kind.ticks * MachineKind.STEAM_PER_TICK + " mB", 88, 61, 0xA3DEF1);
        fontRenderer.drawString(I18n.format("container.inventory"), 8, 89, 0xE8DECA);
    }
}
