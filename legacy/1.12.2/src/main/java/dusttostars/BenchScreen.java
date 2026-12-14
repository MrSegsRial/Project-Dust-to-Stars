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

    private net.minecraft.client.gui.GuiTextField search;
    private java.util.List<Integer> results;
    private int scroll;

    private void updateResults() {
        results = Electronics.search(search.getText(), r -> r.product().getDisplayName());
        scroll = 0;
    }

    @Override
    public void initGui() {
        super.initGui();
        search = null;
    }

    @Override
    protected void keyTyped(char c, int k) throws IOException {
        if (search == null) {
            super.keyTyped(c, k);
            return;
        }
        if (k == 1) {
            search = null;
            return;
        }
        if (k == 28 && !results.isEmpty()) {
            choose(scroll);
            return;
        }
        if (search.textboxKeyTyped(c, k)) updateResults();
    }

    void choose(int n) {
        if (n < results.size()) {
            mc.playerController.sendEnchantPacket(menu.windowId, 10 + results.get(n));
            search = null;
        }
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        if (search != null) {
            int delta = org.lwjgl.input.Mouse.getEventDWheel();
            scroll = Math.max(0, Math.min(results.size() - 8, scroll - Integer.signum(delta)));
        }
    }

    void picker(int x, int y) {
        GlStateManager.disableLighting();
        GlStateManager.disableDepth();
        int a = guiLeft, b = guiTop;
        drawRect(a, b, a + 176, b + 202, 0xff12202f);
        drawRect(a + 2, b + 2, a + 174, b + 200, 0xff273b4d);
        fontRenderer.drawString("RECIPES   /   " + results.size(), a + 10, b + 7, 0x83ffdb);
        fontRenderer.drawString("X", a + 158, b + 7, 0xffcf81);
        search.drawTextBox();
        if (results.isEmpty())
            fontRenderer.drawString("No matching output", a + 11, b + 49, 0xffcd8d);
        for (int i = 0; i < 8 && scroll + i < results.size(); i++) {
            int top = b + 39 + i * 19, index = results.get(scroll + i);
            ItemStack out = Electronics.recipes[index].product();
            boolean hot = x >= a + 7 && x < a + 165 && y >= top && y < top + 18;
            drawRect(
                    a + 7,
                    top,
                    a + 165,
                    top + 18,
                    hot ? 0xff276858 : index == this.b.selected ? 0xff3b5268 : 0xff142433);
            RenderHelper.enableGUIStandardItemLighting();
            itemRender.renderItemAndEffectIntoGUI(out, a + 9, top + 1);
            RenderHelper.disableStandardItemLighting();
            GlStateManager.disableDepth();
            fontRenderer.drawString(
                    fontRenderer.trimStringToWidth(out.getDisplayName(), 135),
                    a + 29,
                    top + 5,
                    0xffeddb);
        }
        if (results.size() > 8) {
            int h = 152 * 8 / results.size(),
                    start = b + 39 + scroll * (152 - h) / (results.size() - 8);
            drawRect(a + 167, start, a + 170, start + h, 0xff66dcbf);
        }
        GlStateManager.enableDepth();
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
        int u = x - guiLeft, v = y - guiTop;
        if (search != null) {
            if (u < 6 || u >= 170 || v < 17 || v >= 194) {
                search = null;
                return;
            }
            if (v < 39) search.mouseClicked(x, y, button);
            else if (v < 191 && u < 165) choose(scroll + (v - 39) / 19);
            return;
        }
        if (u >= 24
                && u < 152
                && v >= 18
                && v < 34
                && mc.player.inventory.getItemStack().isEmpty()) {
            search =
                    new net.minecraft.client.gui.GuiTextField(
                            0, fontRenderer, guiLeft + 8, guiTop + 18, 160, 17);
            search.setFocused(true);
            search.setCanLoseFocus(false);
            updateResults();
            return;
        }
        int action = hit(u, v);
        if (action < 0) super.mouseClicked(x, y, button);
        else if (button == 0) mc.playerController.sendEnchantPacket(menu.windowId, action);
    }

    @Override
    public void drawScreen(int x, int y, float t) {
        drawDefaultBackground();
        if (search != null) {
            picker(x, y);
            return;
        }
        super.drawScreen(x, y, t);
        renderHoveredToolTip(x, y);
        int mx = x - guiLeft, my = y - guiTop;
        if (mx >= 25 && mx < 152 && my >= 18 && my < 35)
            drawHoveringText("Click to search recipes", x, y);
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
        drawRect(2, 2, 174, 200, 0xff486377);
        drawRect(3, 3, 173, 199, 0xff101d2a);
        drawRect(5, 4, 171, 17, 0xff31485b);
        drawRect(5, 4, 8, 17, 0xff78e7dc);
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
        drawRect(25, 18, 151, 34, 0xff101e29);
        text(fontRenderer.trimStringToWidth(title, 109) + " v", 88, 22, 0x81fadd);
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
            text(
                    (ok ? "x" : "!") + need.getCount(),
                    s.xPos + 8,
                    s.yPos + 16,
                    ok ? 0x64f6bc : 0xffbc72);
        }
        text("OUTPUT", 141, 40, 0xacc7da);
        drawRect(9, 97, 102, 104, 0xff08121a);
        drawRect(9, 97, 9 + 93 * b.progress / b.recipe().clicks, 104, 0xff5be7c6);
        drawRect(
                110,
                88,
                169,
                106,
                menu.locked || !b.ready() ? 0xff39475a : hover == 2 ? 0xff337977 : 0xff206c68);
        text("Assemble", 140, 93, 0xffe9ce);
        text(
                menu.locked && Technology.required(b.recipe().output) != null
                        ? fontRenderer.trimStringToWidth(
                                "Lock: " + Technology.required(b.recipe().output).title, 165)
                        : !b.inv.getStackInSlot(8).isEmpty()
                                ? "Collect output"
                                : b.ready() ? "Click to assemble" : "Match ghost items",
                88,
                109,
                0xafc8d9);
        GlStateManager.popMatrix();
        GlStateManager.color(1, 1, 1, 1);
    }
}
