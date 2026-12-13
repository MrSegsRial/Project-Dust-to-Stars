package dusttostars;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.Slot;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
class KilnScreen extends Workshop {
    private final int[] values;
    private final boolean steel, improved;
    private final int duration;

    KilnScreen(KilnContainer container) {
        super(container);
        values = container.values;
        steel = container.steel;
        improved = container.improved;
        duration = steel ? KilnCycle.STEEL : KilnCycle.COKE;
        ySize = 182;
    }

    @Override public void drawScreen(int x, int y, float partial) {
        drawDefaultBackground();
        super.drawScreen(x, y, partial);
        renderHoveredToolTip(x,y);
 if(y>=guiTop+3&&y<guiTop+18&&x>=guiLeft&&x<guiLeft+xSize)drawHoveringText("3 x 3 x 3 hollow shell / "+capacity(steel?2:1)+" / "+values[1]*100/duration+"%",x,y);
    }

    private void frame(int x, int y, int w, int h, int edge, int inside) {
        drawRect(x, y, x + w, y + h, edge);
        drawRect(x + 1, y + 1, x + w - 1, y + h - 1, inside);
    }

    @Override protected void drawGuiContainerBackgroundLayer(float partial, int mx, int my) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(guiLeft, guiTop, 0);
        frame(0, 0, xSize, ySize, 0xff221b1c, 0xffbe8253);
        frame(3, 3, 170, 176, 0xFF70452F, 0xFF353436);
        drawRect(5, 17, 171, 18, 0xFFA67247);
        int left = steel ? 84 : 64;
        GlStateManager.translate(steel ? 0 : -9,0,0);
        frame(left, 42, 124 - left, 9, 0xFFAC7745, 0xFF211E1D);
        drawRect(left + 2, 44, left + 2 + (120 - left) * values[1] / duration, 49, 0xFFFF963D);
        for (int i = 0; i < 6; i++) drawRect(124+i, 40+i, 125+i, 53-i, 0xFFE8B57C);
        GlStateManager.translate(steel ? 0 : 9,0,0);
        for (Slot slot : inventorySlots.inventorySlots)
            frame(slot.xPos - 1, slot.yPos - 1, 18, 18, 0xFF181719, 0xFF817B75);
        GlStateManager.popMatrix();
        GlStateManager.color(1, 1, 1, 1);
    }

    private void label(String text, int center, int y, int color) {
        heading(text,center,y,color);
    }

    @Override protected void drawGuiContainerForegroundLayer(int mx, int my) {
        String id = improved ? "improved_steel_smelter" : steel ? "steel_smelter" : "coke_oven";
        label(I18n.format("tile.dusttostars." + id + ".name"), 88, 7, 0xFFDA95);
        label(I18n.format("dusttostars." + id + ".recipe"), 88, 23, 0xE8DECA);
        if (steel) label("+", 46, 42, 0xFFDA95);
        KilnCycle.State state = KilnCycle.State.values()[values[2]];
        String key = state == KilnCycle.State.INCOMPLETE ? id + ".shell" :
                "kiln." + state.name().toLowerCase(java.util.Locale.ROOT);
        label(I18n.format("dusttostars." + key), 88, 61, 0xFFDA95);
        label((duration - values[1] + 19) / 20 + " s", 88, 75, 0xA3DEF1);
        fontRenderer.drawString(I18n.format("container.inventory"), 8, 89, 0xE8DECA);
    }
}
