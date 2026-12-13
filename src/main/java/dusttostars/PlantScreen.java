package dusttostars;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.*;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import java.io.IOException;

final class PlantScreen extends GuiContainer {
    final PlantMenu menu;

    PlantScreen(PlantMenu m) {
        super(m);
        menu = m;
        xSize = 208;
        ySize = 205;
    }

    void text(String s, int y, int c) {
        fontRenderer.drawString(fontRenderer.trimStringToWidth(s, 192), 9, y, c);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float f, int x, int y) {
        Plant t = menu.t;
        t.selected = (int) menu.values[0];
        GlStateManager.pushMatrix();
        GlStateManager.translate(guiLeft, guiTop, 0);
        drawRect(0, 0, 208, 205, 0xff638393);
        drawRect(2, 2, 206, 203, 0xff142434);
        text(new ItemStack(t.getBlockType()).getDisplayName(), 7, 0x7feee9);
        if (!t.tank())
            text(
                    t.power().limit
                            + " W    "
                            + menu.values[2]
                            + " J     "
                            + menu.values[3]
                            + " reserve",
                    20,
                    0xb5cddd);
        Electronics.Recipe r = t.recipe();
        if (r != null) {
            drawRect(7, 32, 201, 47, 0xff28445a);
            text("<   " + r.product().getDisplayName() + " x" + r.count + "   >", 35, 0xffce77);
        }
        for (Slot s : menu.inventorySlots) {
            drawRect(s.xPos - 1, s.yPos - 1, s.xPos + 17, s.yPos + 17, 0xff43556b);
            if (r != null && s.slotNumber < 8) {
                ItemStack need = r.part(s.slotNumber);
                if (need.isEmpty()) continue;
                if (!s.getHasStack()) {
                    RenderHelper.enableGUIStandardItemLighting();
                    itemRender.renderItemAndEffectIntoGUI(need, s.xPos, s.yPos);
                    RenderHelper.disableStandardItemLighting();
                    GlStateManager.disableDepth();
                    drawRect(s.xPos, s.yPos, s.xPos + 16, s.yPos + 16, 0x77041120);
                    GlStateManager.enableDepth();
                }
                fontRenderer.drawString("x" + need.getCount(), s.xPos, s.yPos + 16, 0xffce77);
            }
        }
        drawRect(118, 70, 164, 76, 0xff061421);
        drawRect(118, 70, 118 + (int) (46 * menu.values[1] / t.duration()), 76, 0xff61ecdf);
        for (int i = 0; i < 3; i++) t.fluids[i] = (int) menu.values[4 + i];
        Research.Job gate =
                menu.values[7] == 1
                        ? Technology.required(t.id())
                        : menu.values[7] == 2 && r != null ? Technology.required(r.output) : null;
        text(gate == null ? t.extra() : "Lock: " + gate.title, 108, 0xffcc77);
        GlStateManager.popMatrix();
        GlStateManager.color(1, 1, 1, 1);
    }

    @Override
    public void drawScreen(int x, int y, float f) {
        drawDefaultBackground();
        super.drawScreen(x, y, f);
        renderHoveredToolTip(x, y);
        Electronics.Recipe r = menu.t.recipe();
        if (r != null)
            for (int i = 0; i < 8; i++) {
                Slot s = menu.getSlot(i);
                if (!r.part(i).isEmpty()
                        && Math.abs(x - guiLeft - s.xPos - 8) < 9
                        && Math.abs(y - guiTop - s.yPos - 8) < 9)
                    drawHoveringText(
                            r.part(i).getDisplayName() + " x" + r.part(i).getCount(), x, y);
            }
    }

    @Override
    protected void mouseClicked(int x, int y, int b) throws IOException {
        int n = menu.t.recipes().length;
        if (n > 0 && y - guiTop >= 32 && y - guiTop < 47 && x >= guiLeft && x < guiLeft + xSize) {
            mc.playerController.sendEnchantPacket(
                    menu.windowId, Math.floorMod(menu.t.selected + (x - guiLeft < 70 ? -1 : 1), n));
            return;
        }
        super.mouseClicked(x, y, b);
    }
}
