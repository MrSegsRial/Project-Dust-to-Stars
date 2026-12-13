package dusttostars;

import static dusttostars.Petroleum.*;

import net.minecraft.client.renderer.*;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import java.io.IOException;

/** Only reads synchronized meter values. Construction pages never change the recipe. */
final class PlantScreen extends Workshop {
    private final PlantMenu menu;
    private final Plant t;
    private final long[] v;
    private int layer = -1;
    private String hint;
    private int mx, my;
    private static final int STEEL = 0xff31485b,
            DARK = 0xff071420,
            TEXT = 0xffd5e3ea,
            MUTED = 0xff9aafbd,
            WATER = 0xff6dc4ff;
    private static final String[] states = {
        "Running",
        "Add ingredients",
        "Clear output",
        "Insufficient power",
        "Supply water",
        "No oil in this column",
        "Waiting for fluid",
        "Drain output",
        "Add fuel",
        "Buffer full",
        "Storage",
        "Incomplete structure",
        "Place above still water",
        "No water demand",
        "Research required"
    };

    PlantScreen(PlantMenu m) {
        super(m);
        menu = m;
        t = m.t;
        v = m.values;
        xSize = 236;
        ySize = 218;
    }

    boolean blast() {
        return t.id().equals("pebf_01");
    }

    void recipes() {
        if (engine(t.id())) {
            row("All compatible fuels");
            row("Standard fuel intake");
            row("Performance fuel intake");
        }
        if (t.id().equals(BOILER)) {
            row("Steam production / water and fuel");
            row("Oil heating / crude oil and fuel");
        }
        if (t.id().equals(MIXER))
            for (Industry.Batch b : Industry.mixes)
                row(
                        names[b.to[0]]
                                + " < "
                                + names[b.from[0]]
                                + " + feedstock + "
                                + new ItemStack(Journal.item(b.ingredient)).getDisplayName());
        for (Electronics.Recipe r : t.recipes()) {
            StringBuilder s =
                    new StringBuilder(r.product().getDisplayName() + " x" + r.count + " < ");
            int i = 0;
            for (String key : r.inputs.keySet()) {
                if (i > 0) s.append(", ");
                ItemStack a = r.part(i++);
                s.append(a.getCount() + " " + a.getDisplayName());
            }
            if (t.id().endsWith("chemical_processor"))
                s.append(i > 0 ? " + 200 mB feedstock" : "200 mB feedstock");
            row(s.toString());
        }
        if (t.combined()) row("Refine 500 mB crude > 300 gasoline + 200 feedstock");
    }

    void choose(int i) {
        mc.playerController.sendEnchantPacket(menu.windowId, i);
    }

    boolean over(int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    void line(String s, int x, int y, int width, int color) {
        if (fontRenderer.getStringWidth(s) > width && over(x, y, width, 10)) hint = s;
        fontRenderer.drawString(fontRenderer.trimStringToWidth(s, width), x, y, color);
    }

    void meter(int x, int y, int w, long n, long cap, int color) {
        drawRect(x, y, x + w, y + 5, DARK);
        int fill = (int) (Math.min(1d, n / (double) Math.max(1, cap)) * w);
        if (fill > 0) drawRect(x, y, x + fill, y + 5, color);
        for (int i = 10; i < w; i += 10) drawRect(x + i, y, x + i + 1, y + 5, 0x77061624);
    }

    void gauge(String name, int x, int y, int width, long n, long cap, int color) {
        String a = n + " mB";
        int right = x + width - fontRenderer.getStringWidth(a);
        line(name, x, y, right - x - 3, color);
        line(a, right, y, width, TEXT);
        meter(x, y + 10, width, n, cap, color);
        if (over(x, y, width, 15)) hint = name + "   " + n + " / " + cap + " mB";
    }

    void button(int x, int y, int w, String s, boolean focus) {
        drawRect(x, y, x + w, y + 14, focus ? 0xff246563 : over(x, y, w, 14) ? EDGE : STEEL);
        line(s, x + 4, y + 3, w - 7, focus ? MINT : TEXT);
    }

    void ghost(ItemStack a, Slot s) {
        if (a.isEmpty() || s.getHasStack()) return;
        RenderHelper.enableGUIStandardItemLighting();
        itemRender.renderItemAndEffectIntoGUI(a, s.xPos, s.yPos);
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableDepth();
        drawRect(s.xPos, s.yPos, s.xPos + 16, s.yPos + 16, 0x88021322);
        GlStateManager.enableDepth();
        if (over(s.xPos, s.yPos, 16, 16)) hint = a.getDisplayName() + " x" + a.getCount();
    }

    void slots() {
        for (Slot s : menu.inventorySlots) {
            if (!s.isEnabled()) continue;
            int x = s.xPos, y = s.yPos;
            drawRect(x - 1, y - 1, x + 17, y + 17, s.slotNumber == 8 ? GOLD : EDGE);
            drawRect(x, y, x + 16, y + 16, s.slotNumber < 9 ? DARK : STEEL);
            if (s.slotNumber < 8 && t.recipe() != null) {
                ItemStack a = t.recipe().part(s.slotNumber);
                if (!a.isEmpty()) {
                    ghost(a, s);
                    line("x" + a.getCount(), x, y + 17, 24, GOLD);
                }
            }
            if (s.slotNumber == 0 && t.id().equals(MIXER))
                ghost(new ItemStack(Journal.item(Industry.recipe(t).ingredient)), s);
        }
    }

    void batch() {
        line(v[1] * 100 / t.duration() + "%", 129, 56, 60, MINT);
        meter(128, 68, 60, v[1], t.duration(), MINT);
        line(Units.number(t.duration() / 20d) + " s", 129, 79, 62, GOLD);
        line(
                "Out "
                        + menu.getSlot(8).getStack().getCount()
                        + "/"
                        + t.recipe().product().getMaxStackSize(),
                147,
                95,
                78,
                MUTED);
        if (t.chemistry()) line(v[31] + " / 200 mB feed", 10, 96, 124, WATER);
        if (t.washer()) line(v[3] + " mB water / 250", 10, 96, 124, WATER);
    }

    void source() {
        if (engine(t.id())) {
            int c = (int) v[28];
            if (c < 0 || c >= COUNT) c = t.id().equals(A) ? GAS : DIESEL;
            Fuel f = fuel(c);
            long volume = 0;
            for (Fuel k : fuels) volume += v[18 + k.channel];
            gauge("Fuel buffer", 11, 51, 214, volume, t.capacity(), GOLD);
            line(names[c], 11, 69, 210, TEXT);
            if (f != null) {
                line(
                        Units.number(1000d * t.power().limit / f.joules) + " mB/s at full load",
                        11,
                        82,
                        214,
                        MINT);
                line(f.joules + " J / bucket", 11, 95, 214, MUTED);
                if (over(9, 51, 215, 54)) hint = f.tooltip();
            }
        } else if (t.id().equals("coal_generator")) {
            line("SOLID FUEL", 11, 38, 130, GOLD);
            line(Units.number(v[3] / 20d) + " s remaining", 44, 53, 181, TEXT);
            meter(44, 66, 178, v[3], v[3] > 300 ? 600 : 300, GOLD);
            line("Coal 15 s    /    Coke 30 s", 11, 85, 212, MUTED);
        } else {
            gauge("Steam reserve", 11, 43, 212, v[3], 600, WATER);
            line("Intake   600 mB/s", 11, 68, 212, TEXT);
            line("Use bronze steam pipes", 11, 86, 212, MUTED);
        }
    }

    void process() {
        String id = t.id();
        if (id.equals(BOILER)) {
            boolean steam = t.selected == 0;
            gauge(
                    steam ? "Water" : "Crude",
                    41,
                    52,
                    146,
                    steam ? v[25] : v[18],
                    steam ? Industry.WATER : 1000,
                    WATER);
            gauge(
                    steam ? "Steam" : "Heated oil",
                    41,
                    71,
                    146,
                    steam ? v[26] : v[14],
                    steam ? Industry.STEAM : 8000,
                    GOLD);
            line(steam ? "120 in / 1200 out  mB/s" : "1000 mB / 7 s", 10, 92, 135, TEXT);
            line(v[27] / 20 + " J fuel", 147, 92, 80, GOLD);
            if (over(145, 90, 85, 12)) hint = "Stored burn energy   " + v[27] / 20 + " J";
            if (!steam) meter(10, 104, 215, v[1], 140, GOLD);
        } else if (id.equals(MIXER)) {
            Industry.Batch b = Industry.recipe(t);
            line(b.ingredient.equals("aether_g") ? "Aether-G" : "Flux-D", 40, 52, 85, GOLD);
            line("10 s / 6400 J", 120, 52, 105, TEXT);
            line(names[b.from[0]] + "  " + v[18 + b.from[0]] + "/900", 40, 65, 188, MINT);
            line("Feedstock  " + v[18 + FEED] + "/100", 40, 77, 188, WATER);
            line("Output   " + v[11 + b.to[0]] + " / 8000 mB", 11, 90, 212, TEXT);
            meter(10, 103, 215, v[1], 200, MINT);
        } else if (id.equals(PUMP)) {
            line("WATER DELIVERY", 11, 39, 211, WATER);
            line(v[29] * 20 + " / 4000 mB/s", 11, 56, 211, TEXT);
            meter(11, 69, 212, v[29], 200, WATER);
            line("Still water below  /  bronze line", 11, 86, 213, MUTED);
        } else if (id.equals(TOWER) || id.equals(REFINERY)) {
            Industry.Batch b = Industry.recipe(t);
            gauge(names[b.from[0]], 11, 36, 212, v[18 + b.from[0]], 1000, WATER);
            for (int i = 0; i < b.to.length; i += 2) {
                int c = b.to[i];
                int x = 11 + i / 2 * 72;
                line("+" + b.to[i + 1] + " mB", x, 57, 68, 0xff000000 | colors[c]);
                line(
                        b.to.length == 2 ? "Heated crude" : c == FEED ? "Feed" : names[c],
                        x,
                        68,
                        100,
                        TEXT);
                meter(x, 80, 66, v[11 + c], 8000, 0xff000000 | colors[c]);
                if (over(x, 55, 70, 32)) hint = names[c] + "   " + v[11 + c] + " / 8000 mB";
            }
            if (id.equals(TOWER)) line("3500 J / batch", 92, 66, 126, GOLD);
            line("5 s", 11, 95, 32, GOLD);
            meter(42, 96, 182, v[1], 100, MINT);
        }
    }

    void liquids() {
        if (t.tank()) {
            gauge("Water", 121, 92, 103, v[25], 32000, WATER);
            String[] codes = {"Crude", "Gas", "Feed", "Hot", "Diesel", "Gas +", "Diesel +"};
            for (int i = 0; i < COUNT; i++) {
                int x = 11 + i % 2 * 110, y = 35 + i / 2 * 19;
                gauge(codes[i], x, y, 103, v[11 + i], 32000, 0xff000000 | colors[i]);
                if (over(x, y, 104, 17)) hint = names[i] + "   " + v[11 + i] + " / 32000 mB";
            }
        } else if (t.id().equals("oil_extractor")) {
            line("Depth  " + v[10] + " blocks", 11, 38, 215, TEXT);
            line("Field  " + v[9] + " mB", 11, 51, 214, GOLD);
            gauge("Crude buffer", 11, 66, 212, v[11], 8000, MINT);
            line("250 mB/s", 11, 93, 74, TEXT);
            meter(85, 94, 139, v[1], 40, MINT);
        } else {
            line("500 oil > 300 gas + 200 feed", 10, 53, 217, TEXT);
            gauge("Gas", 11, 68, 102, v[12], 8000, GOLD);
            gauge("Feed", 121, 68, 102, v[13], 8000, MINT);
            line(v[31] + "/500 mB", 11, 95, 86, WATER);
            meter(98, 96, 125, v[1], 40, GOLD);
        }
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float f, int x, int y) {
        mx = x - guiLeft;
        my = y - guiTop;
        hint = null;
        t.selected = (int) v[0];
        GlStateManager.pushMatrix();
        GlStateManager.translate(guiLeft, guiTop, 0);
        drawRect(0, 0, 236, 218, DARK);
        drawRect(1, 1, 235, 217, EDGE);
        drawRect(2, 2, 234, 216, INK);
        drawRect(5, 4, 231, 18, STEEL);
        int accent = t.id().equals(BOILER) || blast() || t.id().equals(TOWER) ? GOLD : MINT;
        drawRect(5, 4, 8, 18, accent);
        line(new ItemStack(t.getBlockType()).getDisplayName(), 12, 7, 167, TEXT);
        if (blast()) button(180, 4, 51, "Layers", true);
        else if (t.choices() > 0) button(180, 4, 51, "Search", true);
        if (t.tank()) line("8 CHANNELS  /  32000 mB EACH", 10, 22, 217, MUTED);
        else if (t.id().equals(BOILER)) line("THERMAL     /     2 x 3 x 2", 10, 22, 216, GOLD);
        else {
            line(t.power().limit + " W", 10, 22, 52, accent);
            meter(65, 23, 66, v[2], t.power().capacity / 20, MINT);
            line(v[2] + " J", 139, 22, 89, TEXT);
            if (over(65, 20, 163, 11)) hint = v[2] + " / " + t.power().capacity / 20 + " J stored";
        }
        if (t.choices() > 0) {
            String name =
                    engine(t.id())
                            ? t.selected == 1
                                    ? "Standard fuel intake"
                                    : t.selected == 2
                                            ? "Performance fuel intake"
                                            : "All compatible fuels"
                            : t.id().equals(BOILER)
                                    ? t.selected == 0 ? "Steam Production" : "Oil Heating"
                                    : t.id().equals(MIXER)
                                            ? names[Industry.recipe(t).to[0]]
                                            : t.recipe() == null
                                                    ? "Refine crude oil"
                                                    : t.recipe().product().getDisplayName()
                                                            + " x"
                                                            + t.recipe().count;
            boolean arrow = t.choices() > 1;
            button(8, 34, 220, (arrow ? "<  " : "") + name, false);
            if (arrow) line(">", 216, 37, 10, GOLD);
        }
        if (t.recipe() != null) batch();
        else if (Petroleum.special(t.id())) process();
        else if (t.power().role == PowerGrid.Role.SOURCE) source();
        else liquids();
        drawRect(6, 112, 230, 127, DARK);
        Research.Job gate =
                v[7] == 1
                        ? Technology.required(t.id())
                        : v[7] == 2 && t.recipe() != null
                                ? Technology.required(t.recipe().output)
                                : v[33] != 0 ? Research.index.get("performance") : null;
        int state = (int) v[8];
        String status =
                gate != null
                        ? "Lock / " + gate.title
                        : state == 0 && v[30] == 0 ? "Ready" : states[state];
        drawRect(10, 117, 15, 122, gate != null ? GOLD : v[30] != 0 ? MINT : MUTED);
        line(status, 20, 116, 206, TEXT);
        slots();
        GlStateManager.popMatrix();
        GlStateManager.color(1, 1, 1, 1);
    }

    void guide() {
        drawDefaultBackground();
        GlStateManager.pushMatrix();
        GlStateManager.translate(guiLeft, guiTop, 0);
        drawRect(0, 0, 236, 218, EDGE);
        drawRect(1, 1, 235, 217, INK);
        line("P.E.B.F-01  /  BUILD", 11, 10, 166, GOLD);
        button(182, 6, 45, "Back", false);
        for (int i = 0; i < 4; i++) button(10 + i * 55, 29, 51, "Layer " + (i + 1), i == layer);
        line("TOP VIEW", 12, 52, 95, MUTED);
        for (int i = 0; i < 9; i++) {
            boolean main = layer == 0 && i == 7;
            int x = 12 + i % 3 * 29, y = 66 + i / 3 * 29;
            drawRect(x, y, x + 27, y + 27, main ? GOLD : STEEL);
            drawRect(x + 2, y + 2, x + 25, y + 25, DARK);
            RenderHelper.enableGUIStandardItemLighting();
            itemRender.renderItemAndEffectIntoGUI(
                    new ItemStack(Journal.item(main ? "pebf_01" : "reinforced_casing")),
                    x + 5,
                    y + 5);
            RenderHelper.disableStandardItemLighting();
        }
        line("FRONT", 37, 156, 60, GOLD);
        line(layer == 0 ? "BASE" : layer == 3 ? "ROOF" : "CORE", 110, 55, 110, MINT);
        line((layer == 0 ? 8 : 9) + " reinforced", 110, 73, 111, TEXT);
        line("casings", 110, 84, 111, TEXT);
        if (layer == 0) {
            line("1 controller", 110, 102, 116, GOLD);
            line("front center", 110, 114, 116, TEXT);
        } else line("Fill all 9 cells", 110, 105, 119, GOLD);
        line("3 x 4 x 3 solid", 110, 135, 116, MUTED);
        line("Total   35 casings + 1 controller", 10, 176, 216, TEXT);
        line(
                v[32] != 0 ? "Structure formed" : "Attach cables at the controller",
                10,
                193,
                216,
                MINT);
        GlStateManager.popMatrix();
        GlStateManager.color(1, 1, 1, 1);
    }

    public void drawScreen(int x, int y, float f) {
        mx = x - guiLeft;
        my = y - guiTop;
        if (layer >= 0) {
            guide();
            return;
        }
        if (browsing(x, y)) return;
        drawDefaultBackground();
        super.drawScreen(x, y, f);
        renderHoveredToolTip(x, y);
        if (hint != null) drawHoveringText(hint, x, y);
    }

    protected void mouseClicked(int x, int y, int b) throws IOException {
        mx = x - guiLeft;
        my = y - guiTop;
        if (layer >= 0) {
            if (over(182, 6, 45, 14)) layer = -1;
            else for (int i = 0; i < 4; i++) if (over(10 + i * 55, 29, 51, 14)) layer = i;
            return;
        }
        if (blast() && over(180, 4, 51, 14)) {
            layer = 0;
            return;
        }
        if (recipeClick(x, y, b)) return;
        if (t.choices() > 1 && over(8, 34, 220, 14)) {
            choose(Math.floorMod(t.selected + (mx < 100 ? -1 : 1), t.choices()));
            return;
        }
        super.mouseClicked(x, y, b);
    }

    protected void keyTyped(char ch, int key) throws IOException {
        if (layer >= 0) {
            if (key == 1) layer = -1;
            else if (key >= 2 && key <= 5) layer = key - 2;
            return;
        }
        super.keyTyped(ch, key);
    }
}
