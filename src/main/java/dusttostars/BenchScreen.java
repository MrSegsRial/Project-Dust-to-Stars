package dusttostars;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.*;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import java.io.IOException;

final class BenchScreen extends GuiContainer {
    final BenchMenu menu;
    final Electronics.Bench b;

    BenchScreen(BenchMenu m) {
        super(m);
        menu = m;
        b = m.bench;
        ySize = 202;
    }

    int hit(int x, int y) {
        if (y >= 18 && y < 34) {
            if (x >= 7 && x < 24) return 0;
            if (x >= 152 && x < 169) return 1;
        }
        if (x >= 110 && x < 170 && y >= 88 && y < 106) return 2;
        return -1;
    }

    @Override
    protected void mouseClicked(int x, int y, int button) throws IOException {
        int action = hit(x - guiLeft, y - guiTop);
        if (action < 0) super.mouseClicked(x, y, button);
        else if (button == 0) mc.playerController.sendEnchantPacket(menu.windowId, action);
    }

    @Override
    public void drawScreen(int x, int y, float t) {
        drawDefaultBackground();
        super.drawScreen(x, y, t);
        renderHoveredToolTip(x, y);
        int mx = x - guiLeft, my = y - guiTop;
        if (mx >= 25 && mx < 152 && my >= 18 && my < 35) renderToolTip(b.recipe().product(), x, y);
        for (int i = 0; i < 8; i++) {
            Slot s = menu.getSlot(i);
            ItemStack part = b.recipe().part(i);
            if (!part.isEmpty()
                    && mx >= s.xPos
                    && mx < s.xPos + 16
                    && my >= s.yPos
                    && my < s.yPos + 16)
                drawHoveringText("Need " + part.getCount() + " x " + part.getDisplayName(), x, y);
        }
    }

    void text(String s, int x, int y, int c) {
        fontRenderer.drawString(s, x - fontRenderer.getStringWidth(s) / 2, y, c);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float t, int mx, int my) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(guiLeft, guiTop, 0);
        drawRect(0, 0, 176, 202, 0xff0f1720);
        drawRect(2, 2, 174, 200, 0xffbe8755);
        drawRect(3, 3, 173, 199, 0xff1a2a38);
        int hover = hit(mx - guiLeft, my - guiTop);
        text(
                "ELECTRONICS   /   " + (b.selected + 1) + " of " + Electronics.recipes.length,
                88,
                7,
                0xffce89);
        for (int i = 0; i < 2; i++) {
            int x = i == 0 ? 7 : 152;
            drawRect(x, 18, x + 17, 34, i == hover ? 0xff37847c : 0xff355167);
            text(i == 0 ? "<" : ">", x + 8, 22, 0xffffff);
        }
        ItemStack preview = b.recipe().product();
        String title =
                (preview.getCount() > 1 ? preview.getCount() + "x " : "")
                        + preview.getDisplayName();
        text(fontRenderer.trimStringToWidth(title, 124), 88, 22, 0x81fadd);
        drawRect(102, 58, 134, 60, 0xffd4955c);
        for (Slot s : menu.inventorySlots) {
            drawRect(s.xPos - 1, s.yPos - 1, s.xPos + 17, s.yPos + 17, 0xff091922);
            drawRect(s.xPos, s.yPos, s.xPos + 16, s.yPos + 16, 0xff536779);
        }
        for (int i = 0; i < 8; i++) {
            Slot s = menu.getSlot(i);
            ItemStack need = b.recipe().part(i);
            if (need.isEmpty()) continue;
            if (!s.getHasStack()) {
                RenderHelper.enableGUIStandardItemLighting();
                itemRender.renderItemAndEffectIntoGUI(need, s.xPos, s.yPos);
                RenderHelper.disableStandardItemLighting();
                GlStateManager.disableDepth();
                drawRect(s.xPos, s.yPos, s.xPos + 16, s.yPos + 16, 0x8c071727);
                GlStateManager.enableDepth();
            }
            boolean ok =
                    ItemStack.areItemsEqual(need, s.getStack())
                            && s.getStack().getCount() >= need.getCount();
            text("x" + need.getCount(), s.xPos + 8, s.yPos + 16, ok ? 0x64f6bc : 0xffbc72);
        }
        text("OUTPUT", 141, 40, 0xacc7da);
        drawRect(9, 97, 102, 104, 0xff08121a);
        drawRect(9, 97, 9 + 93 * b.progress / b.recipe().clicks, 104, 0xff5be7c6);
        drawRect(110, 88, 169, 106, !b.ready() ? 0xff39475a : hover == 2 ? 0xff319688 : 0xff206c68);
        text("Assemble", 140, 93, 0xffe9ce);
        text(
                !b.inv.getStackInSlot(8).isEmpty()
                        ? "Collect output"
                        : b.ready() ? "Click to assemble" : "Match ghost items",
                88,
                109,
                0xafc8d9);
        GlStateManager.popMatrix();
        GlStateManager.color(1, 1, 1, 1);
    }
}
