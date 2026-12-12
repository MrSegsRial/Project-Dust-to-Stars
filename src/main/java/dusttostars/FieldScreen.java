package dusttostars;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.*;
import net.minecraft.item.*;

import java.io.IOException;

final class FieldScreen extends GuiContainer {
    private final Journal.Menu m;
    private int page, selected, mx, my, action;
    private ItemStack tip;
    private static final int INK = 0xff101925,
            NIGHT = 0xff19293b,
            COPPER = 0xffb67544,
            GOLD = 0xffffcf81,
            WHITE = 0xfff5e9cf,
            MUTED = 0xff96adbf,
            TEAL = 0xff63e0c5;

    FieldScreen(Journal.Menu menu) {
        super(menu);
        m = menu;
        xSize = menu.drive == null ? 312 : 208;
        ySize = 216;
    }

    private boolean over(int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private void box(int x, int y, int w, int h, int c) {
        drawRect(guiLeft + x, guiTop + y, guiLeft + x + w, guiTop + y + h, c);
    }

    private void label(String s, int x, int y, int c) {
        fontRenderer.drawString(s, guiLeft + x, guiTop + y, c);
    }

    private void button(String s, int x, int y, int w, int id) {
        boolean hot = over(x, y, w, 16) && id >= 0;
        box(x, y, w, 16, hot ? GOLD : id < 0 ? NIGHT : 0xff345066);
        label(
                s,
                x + (w - fontRenderer.getStringWidth(s)) / 2,
                y + 4,
                hot ? INK : id < 0 ? MUTED : WHITE);
        if (hot) action = id;
    }

    private void icon(ItemStack s, int x, int y) {
        if (s.isEmpty()) return;
        RenderHelper.enableGUIStandardItemLighting();
        itemRender.renderItemAndEffectIntoGUI(s, guiLeft + x, guiTop + y);
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableLighting();
        GlStateManager.disableDepth();
        if (over(x, y, 16, 16)) tip = s;
    }

    @Override
    public void drawScreen(int x, int y, float t) {
        drawDefaultBackground();
        super.drawScreen(x, y, t);
        if (!tip.isEmpty()) renderToolTip(tip, x, y);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float t, int x, int y) {
        mx = x - guiLeft;
        my = y - guiTop;
        action = -1;
        tip = ItemStack.EMPTY;
        GlStateManager.disableLighting();
        GlStateManager.disableDepth();
        box(0, 0, xSize, ySize, INK);
        box(2, 2, xSize - 4, ySize - 4, COPPER);
        box(3, 3, xSize - 6, ySize - 6, INK);
        for (int i = 0; i < 58; i++)
            box(6 + (i * 71) % (xSize - 12), 5 + (i * i * 17) % 22, 1, 1, 0xff58677e);
        if (m.drive == null) atlas();
        else filter();
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.enableDepth();
    }

    private void atlas() {
        int done = 0;
        for (int n : m.state) if (n == 2) done++;
        label("STAR ATLAS", 11, 10, GOLD);
        label("DUST TO STARS", 110, 10, MUTED);
        label(done + " / 24", 259, 10, TEAL);
        box(10, 22, 292, 2, NIGHT);
        box(10, 22, 292 * done / 24, 2, TEAL);
        for (int i = 0; i < 10; i++) {
            int x = 11 + i * 29;
            button("T" + i, x, 29, 27, i < 2 ? 60 + i : -1);
            if (i == (page == 0 ? 0 : 1)) box(x, 44, 27, 2, GOLD);
            if (i >= 2) box(x + 11, 30, 5, 2, COPPER);
        }
        label(page == 0 ? "FOUNDATIONS" : "STEAM AGE", 12, 54, GOLD);
        if (page > 0) {
            button("<", 101, 49, 14, page > 1 ? 62 : -1);
            label(page + "/3", 119, 54, WHITE);
            button(">", 138, 49, 14, page < 3 ? 63 : -1);
        }
        box(21, 76, 1, 121, COPPER);
        for (int i = 0; i < 6; i++) {
            int n = page * 6 + i, y = 68 + i * 23;
            boolean hot = over(8, y, 144, 21);
            if (hot) action = 70 + i;
            box(31, y, 121, 21, hot ? 0xff35516a : selected == i ? 0xff304555 : NIGHT);
            box(18, y + 8, 7, 7, m.state[n] == 2 ? TEAL : m.state[n] == 1 ? GOLD : MUTED);
            icon(new ItemStack(Journal.item(Journal.quests[n].target)), 34, y + 2);
            label(
                    fontRenderer.trimStringToWidth(Journal.quests[n].title, 96),
                    53,
                    y + 7,
                    i == selected ? GOLD : WHITE);
            if (i == selected) box(150, y, 2, 21, GOLD);
        }
        int n = page * 6 + selected;
        Journal.Quest q = Journal.quests[n];
        box(157, 50, 147, 155, NIGHT);
        label(q.title, 164, 56, GOLD);
        box(164, 68, 133, 1, COPPER);
        fontRenderer.drawSplitString(q.body, guiLeft + 164, guiTop + 74, 134, WHITE);
        ItemStack target = new ItemStack(Journal.item(q.target)),
                reward = new ItemStack(Journal.item(q.reward));
        icon(target, 162, 146);
        icon(reward, 162, 165);
        label(fontRenderer.trimStringToWidth(target.getDisplayName(), 119), 181, 150, WHITE);
        label(
                fontRenderer.trimStringToWidth("+" + q.count + " " + reward.getDisplayName(), 119),
                181,
                169,
                TEAL);
        int status = m.state[n];
        button(
                status == 2 ? "Claimed" : status == 1 ? "Claim reward" : "Bring item above",
                163,
                185,
                135,
                status == 1 ? n : -1);
    }

    private void filter() {
        label("PRIMITIVE FILTER", 12, 11, GOLD);
        int flags = Math.max(0, m.state[18]);
        button((flags & 2) == 0 ? "Allow list" : "Block list", 14, 28, 85, 45);
        button(
                (flags & 4) != 0 ? "Buffered" : (flags & 1) == 0 ? "Extract" : "Insert",
                108,
                28,
                86,
                (flags & 4) == 0 ? 46 : -1);
        label("Click a rule to remove", 15, 52, MUTED);
        for (int i = 0; i < 45; i++) {
            int x = 15 + i % 9 * 20, y = i < 9 ? 66 : 112 + (i - 9) / 9 * 20 + (i >= 36 ? 9 : 0);
            int id = i < 9 ? 36 + i : i >= 36 ? i - 36 : i;
            boolean hot = over(x, y, 18, 18);
            if (hot) action = id;
            box(x, y, 18, 18, hot ? COPPER : NIGHT);
            if (i >= 9) icon(m.player.inventory.getStackInSlot(id), x + 1, y + 1);
            else if (m.state[2 * i] > 0)
                icon(
                        new ItemStack(Item.getItemById(m.state[2 * i]), 1, m.state[2 * i + 1]),
                        x + 1,
                        y + 1);
        }
        label("Click inventory to copy", 15, 96, TEAL);
    }

    @Override
    protected void mouseClicked(int x, int y, int b) throws IOException {
        if (b != 0 || action < 0) return;
        if (action >= 70) selected = action - 70;
        else if (action >= 60) {
            page = action == 60 ? 0 : action == 61 ? 1 : page + (action == 62 ? -1 : 1);
            selected = 0;
        } else mc.playerController.sendEnchantPacket(m.windowId, action);
        action = -1;
    }
}
