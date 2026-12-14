package dusttostars;

import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;

import org.lwjgl.input.Mouse;

import java.io.IOException;
import java.util.*;

/** Shared small-screen recipe index. Recipe IDs always refer to the original machine list. */
abstract class Workshop extends GuiContainer {
    Workshop(Container menu) {
        super(menu);
    }

    static final int INK = 0xff101d2a, EDGE = 0xff486377, MINT = 0xff78e7dc, GOLD = 0xffffbf76;
    private GuiTextField query;
    private int start;
    private final List<String> rows = new ArrayList<>();
    private final List<Integer> hits = new ArrayList<>();

    void recipes() {}

    void choose(int index) {}

    void row(String s) {
        rows.add(s);
    }

    void index(MachineKind k) {
        if (k == MachineKind.FURNACE) {
            FurnaceRecipes.instance()
                    .getSmeltingList()
                    .forEach(
                            (in, out) -> row(out.getDisplayName() + "  <  " + in.getDisplayName()));
            Collections.sort(rows);
        } else
            k.recipes.forEach(
                    (in, out) ->
                            row(
                                    out.count
                                            + " "
                                            + new ItemStack(Journal.item(out.name)).getDisplayName()
                                            + " < "
                                            + k.inputCount()
                                            + " "
                                            + new ItemStack(Journal.item(in)).getDisplayName()
                                            + (k == MachineKind.MIXER ? " + Tin Dust" : "")));
    }

    void find() {
        start = 0;
        hits.clear();
        String q = query.getText().trim().toLowerCase(Locale.ROOT);
        for (int i = 0; i < rows.size(); i++)
            if (rows.get(i).toLowerCase(Locale.ROOT).contains(q)) hits.add(i);
    }

    @Override
    public void initGui() {
        super.initGui();
        query = null;
    }

    boolean browsing(int x, int y) {
        if (query == null) return false;
        drawDefaultBackground();
        int a = guiLeft, b = guiTop;
        drawRect(a, b, a + xSize, b + 180, EDGE);
        drawRect(a + 1, b + 1, a + xSize - 1, b + 179, INK);
        fontRenderer.drawString("RECIPES   " + hits.size() + "   /   Esc", a + 8, b + 6, MINT);
        query.drawTextBox();
        String tip = null;
        for (int i = 0; i < 8 && i + start < hits.size(); i++) {
            int top = b + 39 + 16 * i;
            boolean hot = x >= a + 5 && x < a + xSize - 5 && y >= top && y < top + 15;
            String s = rows.get(hits.get(i + start));
            if (hot) tip = s;
            drawRect(a + 5, top, a + xSize - 5, top + 15, hot ? EDGE : 0xff20364b);
            fontRenderer.drawString(
                    fontRenderer.trimStringToWidth(s, xSize - 16),
                    a + 8,
                    top + 4,
                    hot ? GOLD : 0xffe6f1fa);
        }
        if (hits.isEmpty()) fontRenderer.drawString("No matching recipes", a + 8, b + 45, GOLD);
        if (hits.size() > 8)
            fontRenderer.drawString(
                    "Scroll  " + (start + 1) + "-" + (start + 8), a + 8, b + 168, MINT);
        if (tip != null && fontRenderer.getStringWidth(tip) > xSize - 16)
            drawHoveringText(tip, x, y);
        return true;
    }

    boolean recipeClick(int x, int y, int b) {
        int u = x - guiLeft, v = y - guiTop;
        if (query != null) {
            if (v >= 19 && v < 37) query.mouseClicked(x, y, b);
            else {
                int n = start + (v - 39) / 16;
                if (u >= 5 && u < xSize - 5 && v >= 39 && v < 167 && n < hits.size())
                    choose(hits.get(n));
                query = null;
            }
            return true;
        }
        if (u < 0 || u >= xSize || v < 0 || v > 18 || !mc.player.inventory.getItemStack().isEmpty())
            return false;
        rows.clear();
        recipes();
        if (rows.isEmpty()) return false;
        query = new GuiTextField(0, fontRenderer, guiLeft + 8, guiTop + 20, xSize - 16, 14);
        query.setFocused(true);
        query.setCanLoseFocus(false);
        find();
        return true;
    }

    @Override
    protected void mouseClicked(int x, int y, int b) throws IOException {
        if (!recipeClick(x, y, b)) super.mouseClicked(x, y, b);
    }

    @Override
    protected void keyTyped(char c, int k) throws IOException {
        if (query == null) super.keyTyped(c, k);
        else if (k == 1) query = null;
        else if (query.textboxKeyTyped(c, k)) find();
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        if (query != null)
            start =
                    Math.max(
                            0,
                            Math.min(
                                    hits.size() - 8,
                                    start - Integer.signum(Mouse.getEventDWheel())));
    }

    void bronzePanel() {
        drawRect(0, 0, xSize, ySize, 0xff161a22);
        drawRect(1, 1, xSize - 1, ySize - 1, 0xffbd8252);
        drawRect(2, 2, xSize - 2, ySize - 2, 0xff25252b);
        drawRect(5, 4, xSize - 5, 18, 0xff48342e);
        drawRect(5, 4, 8, 18, GOLD);
        drawRect(5, 86, xSize - 5, 98, 0xff171e27);
        for (int a = 0; a < 4; a++) {
            int x = (a & 1) == 0 ? 3 : xSize - 6, y = a < 2 ? 3 : ySize - 6;
            drawRect(x, y, x + 3, y + 3, 0xff976039);
            drawRect(x, y, x + 2, y + 1, 0xffffcf83);
        }
    }

    void heading(String s, int center, int y, int color) {
        s = fontRenderer.trimStringToWidth(s, 2 * Math.min(center, xSize - center) - 8);
        fontRenderer.drawString(s, center - fontRenderer.getStringWidth(s) / 2, y, color);
    }

    String capacity(int i) {
        ItemStack s = inventorySlots.getSlot(i).getStack();
        return s.isEmpty()
                ? "Output empty"
                : "Output " + s.getCount() + " / " + s.getMaxStackSize();
    }
}
