package dusttostars;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.Slot;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
class BoilerScreen extends Workshop {
    private final int[] values;

    BoilerScreen(BoilerContainer container) {
        super(container);
        values = container.values;
        ySize = 182;
    }

    @Override public void drawScreen(int x, int y, float partial) {
        drawDefaultBackground();
        super.drawScreen(x, y, partial);
        renderHoveredToolTip(x,y);
 if(y>=guiTop+3&&y<guiTop+18&&x>=guiLeft&&x<guiLeft+xSize)drawHoveringText((values[0]<10?"Add water":values[1]>7900?"Steam buffer full":inventorySlots.getSlot(3).getStack().getCount()>=64?"Clear ash":values[2]<100?"Heat to 100 C":"Boiling")+" / "+capacity(3),x,y);
        int mx = x - guiLeft, my = y - guiTop;
        if (my >= 20 && my <= 83) {
            if (mx >= 6 && mx <= 32) drawHoveringText(values[0] + " / 4000 mB", x, y);
            if (mx >= 144 && mx <= 170) drawHoveringText(values[1] + " / 8000 mB", x, y);
        }
        if (my >= 81 && my <= 87 && mx >= 40 && mx < 106)
            drawHoveringText(values[3 + (mx - 40) / 22] + " s", x, y);
    }

    private void frame(int x, int y, int w, int h, int edge, int inside) {
        drawRect(x, y, x + w, y + h, edge);
        drawRect(x + 1, y + 1, x + w - 1, y + h - 1, inside);
    }

    private void tank(int x, int amount, int max, int color) {
        frame(x, 31, 18, 52, 0xFFAC7745, 0xFF111C22);
        int h = amount == 0 ? 0 : Math.max(1, 48 * amount / max);
        drawRect(x + 2, 81 - h, x + 16, 81, color);
        drawRect(x + 3, 33, x + 5, 81, 0x38FFFFFF);
        for (int i = 39; i <= 75; i += 6)
            drawRect(x + 12, i, x + 17, i + 1, 0xBBFFFFFF);
    }

    @Override protected void drawGuiContainerBackgroundLayer(float partial, int mx, int my) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(guiLeft, guiTop, 0);
        bronzePanel();

        tank(11, values[0], BoilerCycle.WATER_CAPACITY, 0xFF368DE0);
        tank(147, values[1], BoilerCycle.STEAM_CAPACITY, 0xFFC6DDE4);
        frame(39, 33, 98, 10, 0xFFAC7745, 0xFF1B1817);
        drawRect(41, 35, 41 + 94 * values[2] / BoilerCycle.MAX_HEAT, 41, 0xFFFF8338);
        drawRect(41+9400/BoilerCycle.MAX_HEAT,34,42+9400/BoilerCycle.MAX_HEAT,42,0xFFFFE5AB);
        for (Slot slot : inventorySlots.inventorySlots)
            frame(slot.xPos - 1, slot.yPos - 1, 18, 18, 0xff10171e, 0xff444753);
        for (int i = 0; i < 3; i++)
            drawRect(40 + i * 22, 82, 56 + i * 22, 85, values[i + 3] > 0 ? 0xFFFFA44F : 0xFF201D1B);
        GlStateManager.popMatrix();
        GlStateManager.color(1, 1, 1, 1);
    }

    private void label(String text, int center, int y, int color) {
        heading(text,center,y,color);
    }

    @Override protected void drawGuiContainerForegroundLayer(int mx, int my) {
        label(I18n.format("tile.dusttostars.primitive_steam_boiler.name"), 88, 7, 0xFFDA95);
        label(I18n.format("dusttostars.boiler.water"), 20, 21, 0x8FCAFF);
        label(I18n.format("dusttostars.boiler.steam"), 156, 21, 0xD2EBF2);
        label(I18n.format("dusttostars.boiler.heat", values[2]), 88, 21, 0xFFAD65);
        label(I18n.format("dusttostars.boiler.fuel"), 70, 52, 0xFFDA95);
        label(I18n.format("item.dusttostars.ash.name"), 128, 52, 0xE8DECA);
        label(values[0]<10?"Add water":values[1]>7900?"Steam full":inventorySlots.getSlot(3).getStack().getCount()>=64?"Clear ash":values[3]+values[4]+values[5]==0?"Add fuel":values[2]>=100?"Boiling  /  100 mB/s":"Heating",88,89,0xE8DECA);
    }
}
