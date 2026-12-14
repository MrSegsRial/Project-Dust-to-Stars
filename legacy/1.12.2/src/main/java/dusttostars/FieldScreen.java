package dusttostars;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.*;
import net.minecraft.item.*;

import java.io.IOException;

final class FieldScreen extends GuiContainer {
    private final Journal.Menu m;
    private int page, selected, mx, my, action;
    private ItemStack tip;
    private static final int INK = 0xff110e22,
            NIGHT = 0xff271e40,
            COPPER = 0xff9c73de,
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
        box(x, y, w, 16, hot ? GOLD : id < 0 ? NIGHT : 0xff493669);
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
        hint = null;
        drawDefaultBackground();
        super.drawScreen(x, y, t);
        if (hint != null) drawHoveringText(hint, x, y);
        else if (!tip.isEmpty()) renderToolTip(tip, x, y);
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

    // Each station is a grid position followed by the stations feeding it.
    // Lines guide exploration without locking existing worlds out of quests.
    private static final int[][] MAP = {
        {0, 2},
        {1, 1, 0},
        {1, 3, 0},
        {2, 2, 1, 2},
        {3, 2, 3},
        {4, 2, 4},
        {0, 2},
        {1, 2, 6},
        {2, 2, 7},
        {3, 2, 7},
        {2, 0, 7},
        {2, 4, 7},
        {3, 4, 11},
        {3, 0, 10},
        {4, 0, 13},
        {5, 0, 14},
        {3, 3, 9},
        {4, 2, 9, 16},
        {5, 2, 17},
        {5, 3, 17},
        {6, 4, 19},
        {6, 2, 18, 19},
        {7, 2, 21},
        {8, 2, 21, 20, 15},
        {0, 2},
        {1, 2},
        {2, 2},
        {3, 2},
        {4, 2},
        {5, 2},
        {6, 2},
        {7, 2},
        {8, 2},
        {9, 2},
        {10, 2},
        {11, 1},
        {12, 1},
        {13, 1},
        {14, 0},
        {15, 0},
        {14, 1},
        {15, 1},
        {11, 4},
        {12, 4},
        {13, 4},
        {14, 4},
        {15, 4},
        {15, 5},
        {16, 5},
        {16, 2},
        {17, 2},
        {18, 1},
        {19, 1},
        {18, 3},
        {19, 3},
        {20, 3},
        {21, 3},
        {22, 3},
        {23, 3},
        {24, 3},
        {24, 4},
        {25, 3},
        {26, 1},
        {27, 1},
        {26, 4},
        {27, 4},
        {28, 3}
    };

    static {
        for (int i = 24; i < MAP.length; i++) {
            int[] parents = Journal.quests[i].needs;
            MAP[i] = java.util.Arrays.copyOf(MAP[i], 2 + parents.length);
            System.arraycopy(parents, 0, MAP[i], 2, parents.length);
        }
    }

    private int panX, panY, dragX, dragY, hover = -1, step = 43;
    private boolean dragging;
    private String hint;

    private int panel() {
        return xSize - 153;
    }

    private int centerX() {
        return (panel() + 6) / 2;
    }

    private int centerY() {
        return ySize / 2 + 11;
    }

    private int px(int n) {
        return centerX() + panX + MAP[n][0] * step;
    }

    private int py(int n) {
        return centerY() + panY + (MAP[n][1] - 2) * step;
    }

    private boolean onMap() {
        return over(6, 49, panel() - 12, ySize - 76);
    }

    private void clamp() {
        int room = Math.max(0, centerX() - 27);
        int span = (page == 0 ? 4 : page == 1 ? 8 : 28) * step;
        panX = span <= 2 * room ? -span / 2 : Math.max(room - span, Math.min(room, panX));
        int limit = Math.max(0, (page == 2 ? 3 : 2) * step - (ySize - 76) / 2 + 22);
        panY = Math.max(-limit, Math.min(limit, panY));
    }

    private void focus(int n) {
        selected = n;
        panX = -MAP[n][0] * step;
        panY = (2 - MAP[n][1]) * step;
        clamp();
    }

    @Override
    public void initGui() {
        if (m.drive == null) {
            xSize = Math.min(660, width - 8);
            ySize = Math.min(390, height - 8);
        }
        super.initGui();
        if (m.drive == null) focus(selected);
    }

    private void zoom(int delta) {
        int old = step;
        step = Math.max(32, Math.min(80, step + delta));
        int dx = onMap() ? mx - centerX() : 0, dy = onMap() ? my - centerY() : 0;
        panX = dx + (panX - dx) * step / old;
        panY = dy + (panY - dy) * step / old;
        clamp();
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = org.lwjgl.input.Mouse.getEventDWheel();
        if (m.drive == null && wheel != 0 && onMap()) zoom(wheel > 0 ? 5 : -5);
    }

    @Override
    protected void mouseClickMove(int x, int y, int b, long held) {
        if (dragging) {
            panX += x - dragX;
            panY += y - dragY;
            dragX = x;
            dragY = y;
            clamp();
        }
    }

    @Override
    protected void mouseReleased(int x, int y, int b) {
        dragging = false;
    }

    private void line(int x, int y, int a, int b, int color) {
        int len = Math.max(1, Math.max(Math.abs(x - a), Math.abs(y - b)));
        for (int i = 0; i < len; i += 3)
            box(x + (a - x) * i / len, y + (b - y) * i / len, 2, 2, color);
    }

    private int color(int n) {
        return m.state[n] == 2 ? TEAL : m.state[n] == 1 ? GOLD : 0xff9476ce;
    }

    private void atlas() {
        int first = page == 0 ? 0 : page == 1 ? 6 : 24,
                end = page == 0 ? 6 : page == 1 ? 24 : MAP.length,
                done = 0,
                right = panel(),
                bottom = ySize - 26;
        for (int i = first; i < end; i++) if (m.state[i] == 2) done++;
        label("STAR ATLAS", 11, 11, GOLD);
        label(
                page == 0
                        ? "00  FOUNDATIONS"
                        : page == 1 ? "01  STEAM AGE" : page == 2 ? "02  INDUSTRY" : "03  UNLOCKED",
                99,
                11,
                WHITE);
        if (page != 3) label(done + " / " + (end - first) + " claimed", xSize - 88, 11, TEAL);
        box(9, 23, xSize - 18, 2, NIGHT);
        if (page != 3) box(9, 23, (xSize - 18) * done / (end - first), 2, TEAL);
        int tab = (xSize - 16) / 10;
        for (int i = 0; i < 10; i++) {
            int x = 8 + i * tab;
            button(
                    "T" + i,
                    x,
                    29,
                    tab - 2,
                    i < 3 || i == 3 && m.state[MAP.length - 1] == 2 ? 160 + i : -1);
            if (i == page) box(x, 44, tab - 2, 2, GOLD);
            if (i >= 3 && i != page && over(x, 29, tab - 2, 16))
                hint = "Tier " + i + "  /  Uncharted";
        }
        if (page == 3) {
            label("Tier 3 unlocked. No projects yet.", 16, 66, TEAL);
            return;
        }
        int scale = new net.minecraft.client.gui.ScaledResolution(mc).getScaleFactor();
        org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
        org.lwjgl.opengl.GL11.glScissor(
                (guiLeft + 6) * scale,
                mc.displayHeight - (guiTop + bottom - 1) * scale,
                (right - 12) * scale,
                (bottom - 50) * scale);
        hover = -1;
        try {
            drawGradientRect(
                    guiLeft + 6,
                    guiTop + 49,
                    guiLeft + right - 6,
                    guiTop + bottom,
                    0xff130f29,
                    0xff30204e);
            for (int i = 0; i < 140; i++) {
                int x = 6 + Math.floorMod(i * 137 + i * i * 11 + panX / 4, right - 12),
                        y = 49 + Math.floorMod(i * 79 + i * i * 5 + panY / 4, bottom - 49);
                box(x, y, 1, 1, i % 5 == 0 ? 0xffc0a5f5 : 0xff644a88);
                if (i % 23 == 0) {
                    box(x - 1, y, 3, 1, 0xffaa8ecf);
                    box(x, y - 2, 1, 5, 0xffaa8ecf);
                }
            }
            for (int n = first; n < end; n++)
                for (int j = 2; j < MAP[n].length; j++) {
                    int a = MAP[n][j];
                    line(
                            px(a),
                            py(a),
                            px(n),
                            py(n),
                            n == selected ? GOLD : m.state[a] == 2 ? TEAL : 0xff705c99);
                }
            for (int n = first; n < end; n++) {
                int x = px(n), y = py(n);
                if (x < -16 || x > right + 16 || y < 30 || y > bottom + 16) continue;
                boolean hot = onMap() && over(x - 13, y - 13, 26, 26);
                if (hot) {
                    hover = n;
                    action = 180 + n;
                }
                if (n == selected || hot) {
                    box(x - 15, y - 12, 30, 24, hot ? WHITE : GOLD);
                    box(x - 12, y - 15, 24, 30, hot ? WHITE : GOLD);
                }
                box(x - 13, y - 10, 26, 20, color(n));
                box(x - 10, y - 13, 20, 26, color(n));
                box(x - 11, y - 11, 22, 22, INK);
                icon(new ItemStack(Journal.item(Journal.quests[n].target)), x - 8, y - 8);
                if (m.state[n] == 1 || m.state[n] == 2) {
                    box(x + 5, y + 4, 10, 10, color(n));
                    label(m.state[n] == 2 ? "+" : "!", x + 7, y + 5, INK);
                }
            }
        } finally {
            org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
        }
        tip = ItemStack.EMPTY;
        if (hover >= 0 && !dragging)
            hint =
                    Journal.quests[hover].title
                            + "  /  "
                            + (m.state[hover] == 2
                                    ? "Claimed"
                                    : m.state[hover] == 1
                                            ? "Ready"
                                            : m.state[hover] == 3 ? "Locked" : "Open");
        button("-", 8, bottom, 17, 172);
        button("+", 27, bottom, 17, 173);
        button("Focus", 46, bottom, 40, 174);
        button("<", right - 47, bottom, 18, 175);
        button(">", right - 27, bottom, 18, 176);
        if (right > 245) label("Drag / scroll to zoom", 91, bottom + 4, MUTED);
        Journal.Quest q = Journal.quests[selected];
        box(right, 49, 146, ySize - 56, NIGHT);
        label(fontRenderer.trimStringToWidth(q.title, 134), right + 6, 56, GOLD);
        box(right + 6, 68, 134, 1, 0xff715599);
        fontRenderer.drawSplitString(q.body, guiLeft + right + 6, guiTop + 74, 135, WHITE);
        ItemStack target = new ItemStack(Journal.item(q.target)),
                reward = new ItemStack(Journal.item(q.reward));
        icon(target, right + 5, bottom - 43);
        icon(reward, right + 5, bottom - 23);
        label(
                fontRenderer.trimStringToWidth(target.getDisplayName(), 116),
                right + 24,
                bottom - 39,
                WHITE);
        label(
                fontRenderer.trimStringToWidth("+" + q.count + " " + reward.getDisplayName(), 116),
                right + 24,
                bottom - 19,
                TEAL);
        int status = m.state[selected];
        if (status == 3) {
            String reason = "Complete required research";
            for (int parent : q.needs)
                if (m.state[parent] != 2) {
                    reason = "Claim " + Journal.quests[parent].title;
                    break;
                }
            button(fontRenderer.trimStringToWidth(reason, 128), right + 6, bottom, 134, -1);
            if (over(right + 6, bottom, 134, 16)) hint = reason;
            return;
        }
        button(
                status == 2 ? "Claimed" : status == 1 ? "Claim reward" : "Bring item above",
                right + 6,
                bottom,
                134,
                status == 1 ? selected : -1);
    }

    private void filter() {
        boolean fast = m.drive.getBlockType() == Factory.filter;
        label(fast ? "INDUSTRIAL FILTER" : "PRIMITIVE FILTER", 12, 11, GOLD);
        if (fast) button("Clear", 141, 6, 52, 47);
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

        if (b != 0) return;
        if (m.drive == null && page != 3 && onMap()) {
            dragging = true;
            dragX = x;
            dragY = y;
        }
        if (action < 0) return;
        if (action >= 180) selected = action - 180;
        else if (action >= 175) {
            int start = page == 0 ? 0 : page == 1 ? 6 : 24;
            focus(
                    start
                            + Math.floorMod(
                                    selected - start + (action == 175 ? -1 : 1),
                                    page == 0 ? 6 : page == 1 ? 18 : MAP.length - 24));
        } else if (action == 174) focus(selected);
        else if (action >= 172) zoom(action == 172 ? -5 : 5);
        else if (action >= 160) {
            page = action - 160;
            focus(page == 0 ? 0 : page == 1 ? 6 : 24);
        } else mc.playerController.sendEnchantPacket(m.windowId, action);
        action = -1;
    }
}
