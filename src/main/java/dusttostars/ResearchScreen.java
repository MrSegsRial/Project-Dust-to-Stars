package dusttostars;

import static dusttostars.Research.*;

import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.*;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.io.IOException;
import java.util.Locale;

final class ResearchScreen extends GuiContainer {
    static final int INK = 0xff091421,
            PANEL = 0xff15273a,
            EDGE = 0xff33516a,
            WHITE = 0xffedf5fc,
            DIM = 0xff9db7cc,
            CYAN = 0xff66e2ee,
            GOLD = 0xffffc466,
            RED = 0xffff9179,
            GREEN = 0xff6ce9aa,
            PURPLE = 0xffbe9aff;
    private final ResearchMenu menu;
    private final long[] v;
    private int mx, my, recipe, selected, tier = 2, dragX, dragY, panX, panY;
    private double zoom = 1;
    private boolean tree, dragging, confirm;
    private String hint;
    private Job last;
    private static final int[][] MAP = {
        {24, 70},
        {24, 148},
        {75, 113},
        {75, 159},
        {136, 142},
        {189, 162},
        {74, 61},
        {119, 83},
        {167, 64},
        {214, 63},
        {170, 106},
        {265, 68},
        {245, 126},
        {310, 119},
        {120, 40},
        {364, 119},
        {174, 205},
        {227, 205},
        {276, 204},
        {327, 202},
        {321, 159},
        {373, 162},
        {365, 61},
        {414, 62},
        {414, 105},
        {365, 16},
        {464, 62},
        {414, 159},
        {464, 159}, {512, 113}
    };

    ResearchScreen(ResearchMenu m) {
        super(m);
        menu = m;
        v = m.values;
        xSize = 316;
        ySize = 232;
    }

    Job running() {
        return ResearchMenu.decode((int) v[4]);
    }

    Job sampleJob() {
        return analyses.get(recipe);
    }

    State check(Job j) {
        return j.check(menu.snapshot(), v[3], v, menu.tile.samples);
    }

    String rate(long n) {
        return n % 100 == 0 ? Long.toString(n / 100) : String.format(Locale.ROOT, "%.2f", n / 100d);
    }

    boolean over(int x, int y, int w, int h) {
        return mx >= x && my >= y && mx < x + w && my < y + h;
    }

    void rect(int x, int y, int w, int h, int c) {
        if (w > 0 && h > 0) drawRect(x, y, x + w, y + h, c);
    }

    void label(String s, int x, int y, int color) {
        fontRenderer.drawString(s, x, y, color);
    }

    void right(String s, int x, int y, int color) {
        label(s, x - fontRenderer.getStringWidth(s), y, color);
    }

    void fit(String s, int x, int y, int width, int color) {
        int len = fontRenderer.getStringWidth(s);
        if (len > width) {
            float factor = width / (float) len;
            GlStateManager.pushMatrix();
            GlStateManager.translate(x, y + 1, 0);
            GlStateManager.scale(factor, factor, 1);
            label(s, 0, 0, color);
            GlStateManager.popMatrix();
        } else label(s, x, y, color);
    }

    void button(String s, int x, int y, int w, boolean enabled) {
        boolean hot = enabled && over(x, y, w, 15);
        rect(x, y, w, 15, enabled ? hot ? 0xff29627c : 0xff213d56 : 0xff1e2d40);
        rect(x, y + 14, w, 1, enabled ? hot ? WHITE : CYAN : EDGE);
        label(
                s,
                x + (w - fontRenderer.getStringWidth(s)) / 2,
                y + 3,
                enabled ? hot ? WHITE : CYAN : DIM);
    }

    void icon(ItemStack stack, int x, int y, boolean count) {
        RenderHelper.enableGUIStandardItemLighting();
        itemRender.renderItemAndEffectIntoGUI(stack, x, y);
        if (count) itemRender.renderItemOverlayIntoGUI(fontRenderer, stack, x, y, null);
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableDepth();
    }

    boolean plan;

    String unlocks(Job j) {
        java.util.StringJoiner list = new java.util.StringJoiner(", ");
        Technology.gates.forEach(
                (id, key) -> {
                    if (key.equals(j.id))
                        list.add(new ItemStack(Journal.item(id)).getDisplayName());
                });
        return list.toString();
    }

    void schedule() {
        GlStateManager.pushMatrix();
        GlStateManager.translate(guiLeft, guiTop, 0);
        GlStateManager.disableLighting();
        GlStateManager.disableDepth();
        rect(0, 0, 316, 232, INK);
        label("RESEARCH QUEUE", 9, 9, CYAN);
        button("Back", 254, 5, 54, true);
        Job j = projects.get(selected);
        fit(j.title, 10, 29, 212, WHITE);
        button("+ Add", 236, 25, 72, (v[3] & j.bit) == 0 && running() != j && v[27] == 0);
        String award = unlocks(j);
        fit("Unlocks   " + award, 10, 43, 296, GOLD);
        if (over(8, 40, 300, 14)) hint = award;
        for (int i = 0; i < 8; i++) {
            int y = 57 + i * 16;
            Job q = ResearchMenu.decode((int) v[20 + i]);
            rect(7, y, 301, 15, i % 2 == 0 ? PANEL : 0xff1d3245);
            label("" + (i + 1), 11, y + 3, DIM);
            if (q == null) continue;
            State st = check(q);
            fit(q.title, 24, y + 3, 133, WHITE);
            fit(
                    st == State.RUN ? "Ready" : st.text,
                    160,
                    y + 3,
                    77,
                    st == State.RUN ? GREEN : GOLD);
            button("^", 241, y, 20, i > 0);
            button("v", 263, y, 20, i < 7 && v[21 + i] != 0);
            button("x", 285, y, 20, true);
            if (over(8, y, 228, 15)) hint = q.title + " / " + timing(q) + " / " + unlocks(q);
        }
        if (running() == null) {
            label("Choose a project in the Atlas, then add it here.", 10, 192, DIM);
            label("The first eligible project starts automatically.", 10, 206, CYAN);
        } else {
            Job a = running();
            int s = (int) v[31];
            long rate = v[28];
            fit(
                    a.title + "  /  " + STAGES[s] + "  /  " + Units.number(rate / 100d) + "x",
                    10,
                    190,
                    296,
                    WHITE);
            fit(
                    "Base "
                            + a.seconds
                            + "s   ETA "
                            + (v[29] < 0 || rate == 0 ? "paused" : v[29] + "s left")
                            + "   "
                            + State.values()[(int) v[6]].text,
                    10,
                    203,
                    296,
                    CYAN);
            long cpu = s == 1 ? 25 : s == 3 ? 50 : 100;
            String bottleneck =
                    s == 1 && v[19] * 200 / a.ram <= rate
                            ? "Write limited"
                            : s == 3 && v[18] * 100 / a.ram <= rate ? "Read limited" : "Compute";
            long cpuUse =
                    Math.min(
                            100,
                            cpu
                                    * rate
                                    * (a.analysis() ? Math.max(120, a.cpu) : a.cpu)
                                    / Math.max(1, v[11]));
            long gpuUse =
                    v[12] == 0
                            ? 0
                            : Math.min(100, (100 - cpu) * rate * (a.gpu == 0 ? 60 : a.gpu) / v[12]);
            fit(
                    rate == 0
                            ? "Waiting for resources"
                            : "Est. CPU " + cpuUse + "%   GPU " + gpuUse + "%   /   " + bottleneck,
                    10,
                    216,
                    296,
                    GOLD);
        }
        GlStateManager.popMatrix();
        GlStateManager.enableDepth();
        if (hint != null) drawHoveringText(hint, guiLeft + mx, guiTop + my);
    }

    void frame() {
        rect(0, 0, 316, 232, 0xffa4b9c8);
        rect(1, 1, 314, 230, INK);
        rect(4, 4, 308, 17, PANEL);
        rect(5, 5, 2, 15, CYAN);
        fit(
                tree
                        ? "DISCOVERY / ATLAS"
                        : menu.terminal == null ? "Research Station" : "Remote Research",
                11,
                9,
                134,
                WHITE);
        button("Queue", 150, 5, 44, true);
        button("Disk", 197, 5, 35, true);
        button(tree ? "Laboratory" : "Tech tree", 235, 5, 75, true);
    }

    void jobInfo(int x, int y, int width) {
        Job j = running();
        State state = State.values()[(int) v[6]];
        fit(j == null ? "No active job" : j.title, x, y, width, WHITE);
        if (j != null) {
            String stage = STAGES[(int) v[31]];
            fit(stage, x, y + 12, width - 30, PURPLE);
            right(v[5] / 10 + "%", x + width, y + 12, CYAN);
        }
        rect(x, y + 24, width, 4, EDGE);
        rect(x, y + 24, (int) (v[5] * width / 1000), 4, CYAN);
        fit(
                state == State.DONE ? "Complete" : state.text,
                x,
                y + 32,
                width - 29,
                state == State.RUN || state == State.IDLE || state == State.DONE ? GREEN : GOLD);
        right(v[7] + " W", x + width, y + 32, DIM);
    }

    net.minecraft.client.gui.GuiTextField search;
    int cat;

    int match(int row) {
        for (int i = 0; i < analyses.size(); i++)
            if (analyses.get(i).find(cat, search.getText()) && row-- == 0) return i;
        return -1;
    }

    String timing(Job j) {
        int eta = j.eta(menu.snapshot());
        return j.seconds + "s / " + (eta < 0 ? "offline" : eta + "s");
    }

    void browser() {
        GlStateManager.pushMatrix();
        GlStateManager.translate(guiLeft, guiTop, 0);
        GlStateManager.disableLighting();
        GlStateManager.disableDepth();
        rect(0, 0, 316, 232, INK);
        label("SAMPLE DIRECTORY    /    Search", 10, 9, CYAN);
        label("X", 294, 9, GOLD);
        for (int i = 0; i < 3; i++) {
            button(FIELDS[i], 8 + i * 99, 45, 97, true);
            if (cat == i) rect(8 + i * 99, 59, 97, 2, GOLD);
        }
        int focus = match(0);
        for (int i = 0; i < 8; i++) {
            int k = match(i);
            if (k < 0) break;
            boolean hot = over(8, 64 + i * 20, 142, 19);
            if (hot) focus = k;
            rect(8, 64 + i * 20, 142, 19, hot ? EDGE : PANEL);
            fit(analyses.get(k).title, 12, 69 + i * 20, 135, hot ? CYAN : WHITE);
        }
        if (focus < 0) label("No matches", 12, 73, DIM);
        else {
            Job j = analyses.get(focus);
            rect(153, 64, 155, 160, PANEL);
            int y = 69;
            for (String id : j.samples.keySet()) {
                fit(
                        j.samples.get(id)
                                + " x "
                                + new ItemStack(Journal.item(id)).getDisplayName(),
                        158,
                        y,
                        145,
                        WHITE);
                y += 10;
            }
            fit((40 + v[30]) + " W   /   " + j.space() + " B disk", 158, 112, 145, CYAN);
            fit(
                    (j.bits > 0 ? j.bits + "-bit / " : "") + j.cpu + " kHz   " + j.gpu + " KFLOPS",
                    158,
                    126,
                    145,
                    DIM);
            fit(
                    j.ram + " B RAM   " + (j.latency > 0 ? j.latency + " ns max" : "Any delay"),
                    158,
                    140,
                    145,
                    DIM);
            fit("SD  M " + j.sd[0] + "  E " + j.sd[1] + "  C " + j.sd[2], 158, 154, 145, GOLD);
            label("Base / estimated", 158, 169, DIM);
            label(timing(j), 158, 181, WHITE);
            State state = check(j);
            java.util.StringJoiner missing = new java.util.StringJoiner(", ");
            if (!j.matches(menu.tile.samples)) missing.add("samples");
            if (v[10] == 0) missing.add("server");
            else {
                if (v[11] < j.cpu * 100L) missing.add("CPU");
                if (v[12] < j.gpu * 100L) missing.add("GPU");
                if (v[13] < j.ram) missing.add("RAM");
                if (j.latency > 0 && v[14] > j.latency * 100L) missing.add("latency");
                if (v[17] < j.space()) missing.add("disk");
            }
            fit(
                    state == State.RUN
                            ? "Ready"
                            : missing.length() == 0 ? state.text : "Need " + missing,
                    158,
                    199,
                    145,
                    state == State.RUN ? GREEN : RED);
        }
        GlStateManager.popMatrix();
        search.drawTextBox();
        GlStateManager.enableDepth();
    }

    void lab() {
        rect(5, 24, 168, 117, PANEL);
        rect(177, 24, 134, 203, PANEL);
        button("Find", 8, 27, 34, true);

        Job j = sampleJob();
        fit(j.title, 46, 31, 119, WHITE);
        for (Slot s : menu.inventorySlots) {
            rect(s.xPos - 1, s.yPos - 1, 18, 18, EDGE);
            rect(s.xPos, s.yPos, 16, 16, 0xff35475a);
        }
        State state = check(j);
        button("Analyze", 108, 49, 60, running() == null && state == State.RUN);
        label("Need", 10, 76, DIM);
        int x = 40;
        for (String key : j.samples.keySet()) {
            ItemStack s = new ItemStack(Journal.item(key), j.samples.get(key));
            icon(s, x, 70, true);
            if (over(x, 70, 18, 17)) hint = s.getCount() + " x " + s.getDisplayName();
            x += 23;
        }
        right(j.seconds + " s", 167, 76, DIM);
        fit("Yield   M +" + j.sd[0] + "   E +" + j.sd[1] + "   C +" + j.sd[2], 10, 91, 158, CYAN);
        fit("CPU " + j.cpu + " kHz    GPU " + j.gpu + " KFLOPS", 10, 103, 158, DIM);
        fit(
                "RAM " + j.ram + " B" + (j.latency > 0 ? "    Max " + j.latency + " ns" : ""),
                10,
                114,
                158,
                DIM);
        fit(
                running() != null
                        ? "Station occupied"
                        : state == State.RUN ? "Samples ready" : state.text,
                10,
                128,
                158,
                state == State.RUN ? GREEN : GOLD);
        label("SCIENTIFIC DATA", 184, 29, CYAN);
        for (int i = 0; i < 3; i++) {
            label(FIELDS[i], 184, 41 + 11 * i, DIM);
            String digits = Long.toString(v[i]);
            if (digits.length() > 7) digits = String.format(Locale.ROOT, "%.1e", (double) v[i]);
            right(digits, 305, 41 + 11 * i, WHITE);
        }
        rect(183, 76, 122, 1, EDGE);
        label(v[16] == 0 ? "NO LINK" : "SERVERS", 184, 81, v[16] == 0 ? GOLD : CYAN);
        right(v[10] + "/" + v[9], 305, 81, WHITE);
        fit(Units.rate(v[11], false) + "   " + Units.rate(v[12], true), 184, 94, 122, WHITE);
        fit(Units.memory(v[13]) + "   " + rate(v[14]) + " ns", 184, 106, 122, WHITE);
        fit(v[15] + " W   Disk " + Units.memory(v[17]) + " free", 184, 118, 122, DIM);
        if (over(179, 116, 130, 13))
            hint =
                    "Server Disks   Read "
                            + Units.memory(v[18])
                            + "/s / Write "
                            + Units.memory(v[19])
                            + "/s";
        rect(183, 131, 122, 1, EDGE);
        jobInfo(184, 137, 121);
        button(v[8] != 0 ? "Resume" : "Pause", 183, 184, 58, running() != null);
        button(confirm ? "Confirm" : "Cancel", 246, 184, 59, running() != null);
        if (over(246, 184, 59, 15)) hint = "Cancel discards work. Samples and SD stay.";
        fit("Breaking clears local SD", 183, 209, 122, GOLD);
    }

    int nx(int i) {
        return 83 + panX + (int) ((MAP[i][0] - 83) * zoom);
    }

    int ny(int i) {
        return 114 + panY + (int) ((MAP[i][1] - 114) * zoom);
    }

    int radius() {
        return (int) (12 * zoom);
    }

    int hit() {
        if (tier != 2 || !over(5, 44, 156, 142)) return -1;
        int r = radius();
        for (int i = 0; i < projects.size(); i++)
            if (over(nx(i) - r, ny(i) - r, r * 2 + 1, r * 2 + 1)) return i;
        return -1;
    }

    int color(Job j) {
        if ((v[3] & j.bit) != 0) return GREEN;
        if (j == running()) return GOLD;
        return check(j) == State.RUN ? CYAN : 0xff74859e;
    }

    void map() {
        int scale = new ScaledResolution(mc).getScaleFactor();
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(
                (guiLeft + 5) * scale,
                mc.displayHeight - (guiTop + 186) * scale,
                156 * scale,
                142 * scale);
        try {
            drawGradientRect(5, 44, 161, 186, 0xff0e172e, 0xff241e42);
            for (int i = 0; i < 90; i++) {
                int x = 5 + Math.floorMod(i * i * 21 + i * 17 + panX / 4, 156),
                        y = 44 + Math.floorMod(i * i * 11 + 17 * i + panY / 4, 142);
                rect(x, y, 1, 1, i % 6 == 0 ? 0xffb4c1de : 0xff474779);
            }
            if (tier != 2) {
                label("Tier " + tier + "   /   Uncharted", 27, 111, PURPLE);
                return;
            }
            for (int i = 0; i < projects.size(); i++)
                for (String pre : projects.get(i).requires) {
                    Job parent = index.get(pre);
                    int k = projects.indexOf(parent);
                    int a = nx(k), b = ny(k), x = nx(i), y = ny(i), mid = (a + x) / 2;
                    int ink = (parent.bit & v[3]) != 0 ? GREEN : 0xff565678;
                    rect(a, b, mid - a + 1, 2, ink);
                    rect(mid, Math.min(b, y), 2, Math.abs(y - b) + 1, ink);
                    rect(mid, y, x - mid + 1, 2, ink);
                }
            int hover = hit();
            for (int i = 0; i < projects.size(); i++) {
                Job j = projects.get(i);
                int x = nx(i), y = ny(i), r = radius();
                if (selected == i || hover == i)
                    rect(
                            x - r - 2,
                            y - r - 2,
                            2 * r + 5,
                            2 * r + 5,
                            selected == i ? PURPLE : WHITE);
                rect(x - r, y - r, 2 * r + 1, 2 * r + 1, color(j));
                rect(x - r + 1, y - r + 1, 2 * r - 1, 2 * r - 1, INK);
                GlStateManager.pushMatrix();
                GlStateManager.translate(x, y, 0);
                GlStateManager.scale(zoom, zoom, 1);
                icon(new ItemStack(Journal.item(j.icon)), -8, -8, false);
                GlStateManager.popMatrix();
                if (hover == i) hint = j.title;
            }
        } finally {
            GL11.glDisable(GL11.GL_SCISSOR_TEST);
        }
    }

    void requirement(String key, String value, int y, boolean ok) {
        label(key, 171, y, DIM);
        int start = 175 + fontRenderer.getStringWidth(key);
        fit(
                value,
                Math.max(start, 305 - fontRenderer.getStringWidth(value)),
                y,
                305 - start,
                ok ? GREEN : RED);
    }

    void atlas() {
        for (int i = 2; i <= 9; i++) {
            int x = 6 + (i - 2) * 38;
            button("T" + i, x, 25, 36, true);
            if (tier == i) rect(x, 39, 36, 2, GOLD);
        }
        map();
        rect(165, 44, 146, 142, PANEL);
        if (tier == 2) {
            Job j = projects.get(selected);
            State s = check(j);
            fit(j.title, 171, 49, 134, WHITE);
            if (over(169, 46, 138, 13)) hint = "Unlocks " + unlocks(j);
            fit(
                    s == State.DONE
                            ? "Completed"
                            : running() == j
                                    ? "Researching"
                                    : s == State.RUN ? "Available" : "Locked / " + s.text,
                    171,
                    61,
                    134,
                    color(j));
            requirement(
                    j.bits > 0 ? j.bits + "b CPU" : "CPU",
                    Units.rate(v[11], false) + " / " + j.cpu + " kHz",
                    74,
                    v[32] >= j.bits && v[11] >= 100L * j.cpu);
            if (j.bits > 0 && over(169, 71, 138, 11))
                hint = "Requires " + j.bits + "-bit CPU / Best online server " + v[32] + "-bit";
            requirement(
                    "GPU",
                    Units.rate(v[12], true) + " / " + j.gpu + " KFLOPS",
                    85,
                    v[12] >= 100L * j.gpu);
            requirement("RAM", Units.memory(v[13]) + " / " + j.ram + " B", 96, v[13] >= j.ram);
            requirement(
                    "Delay",
                    j.latency == 0 ? "Any" : rate(v[14]) + " / " + j.latency + " ns",
                    107,
                    j.latency == 0 || v[14] <= 100L * j.latency);
            for (int i = 0; i < 3; i++)
                requirement(FIELDS[i], v[i] + " / " + j.sd[i], 118 + i * 10, v[i] >= j.sd[i]);
            if (j.requires.length == 0) label("No prerequisites", 171, 149, DIM);
            for (int i = 0; i < j.requires.length; i++) {
                Job pre = index.get(j.requires[i]);
                fit(pre.title, 171, 148 + i * 9, 134, (v[3] & pre.bit) != 0 ? GREEN : RED);
            }
            button(
                    running() != null ? "In use" : "Research",
                    170,
                    174,
                    77,
                    s == State.RUN && running() == null);
            fit(timing(j), 249, 177, 56, DIM);
            if (over(248, 174, 58, 15)) hint = "Base / estimated time: " + timing(j);
            if (over(169, 84, 136, 11)) hint = "Effective server GPU / required GPU";
        } else {
            label("Future discoveries", 181, 91, PURPLE);
            label("No projects yet", 187, 106, DIM);
        }
        rect(5, 188, 306, 40, PANEL);
        if (tier == 2) {
            Job focus = projects.get(selected);
            fit(
                    "Disk " + Units.memory(v[17]) + " / " + Units.memory(focus.space()) + " free",
                    10,
                    192,
                    146,
                    v[17] >= focus.space() ? GREEN : RED);
            if (over(8, 188, 150, 14))
                hint = "Read " + v[18] + " / Write " + v[19] + " B/s   |   Drag or scroll the map";
        } else label("Drag / wheel to zoom", 10, 192, DIM);
        label("Servers  " + v[10] + " / " + v[9], 10, 204, WHITE);
        fit("M " + v[0] + "   E " + v[1] + "   C " + v[2], 10, 216, 146, CYAN);
        jobInfo(171, 187, 134);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float time, int x, int y) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(guiLeft, guiTop, 0);
        GlStateManager.disableLighting();
        GlStateManager.disableDepth();
        frame();
        if (tree) atlas();
        else lab();
        GlStateManager.enableDepth();
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.popMatrix();
    }

    @Override
    public void drawScreen(int x, int y, float time) {
        mx = x - guiLeft;
        my = y - guiTop;
        hint = null;
        if (last != running()) {
            last = running();
            confirm = false;
            if (last != null) {
                if (last.analysis()) recipe = analyses.indexOf(last);
                else selected = projects.indexOf(last);
            }
        }
        drawDefaultBackground();
        if (plan) {
            schedule();
            return;
        }
        if (search != null) {
            browser();
            return;
        }
        if (tree) drawGuiContainerBackgroundLayer(time, x, y);
        else {
            super.drawScreen(x, y, time);
            renderHoveredToolTip(x, y);
        }
        if (hint != null) drawHoveringText(hint, x, y);
    }

    void action(int id) {
        mc.playerController.sendEnchantPacket(menu.windowId, id);
    }

    void start(Job j) {
        if (running() == null && check(j) == State.RUN) action(ResearchMenu.encode(j));
    }

    @Override
    protected void mouseClicked(int x, int y, int b) throws IOException {
        mx = x - guiLeft;
        my = y - guiTop;
        if (plan) {
            if (over(254, 5, 54, 15)) plan = false;
            else if (over(236, 25, 72, 15)) action(-1 - selected);
            else if (over(8, 57, 298, 128)) {
                int i = (my - 57) / 16;
                Job q = ResearchMenu.decode((int) v[20 + i]);
                if (q != null) {
                    if (mx < 241) selected = projects.indexOf(q);
                    else action(-(mx >= 285 ? 61 : mx >= 263 ? 81 : 71) - i);
                }
            }
            return;
        }
        if (search == null
                && over(150, 5, 44, 15)
                && mc.player.inventory.getItemStack().isEmpty()) {
            plan = true;
            dragging = false;
            return;
        }
        if (search != null) {
            if (my < 22) {
                search = null;
                return;
            }
            if (my < 44) search.mouseClicked(x, y, b);
            else if (my < 62 && mx >= 8 && mx < 305) cat = (mx - 8) / 99;
            else if (my >= 64 && my < 224 && mx >= 8 && mx < 150) {
                int i = match((my - 64) / 20);
                if (i >= 0) {
                    recipe = i;
                    search = null;
                }
            }
            return;
        }
        if (over(197, 5, 35, 15) && b == 0 && mc.player.inventory.getItemStack().isEmpty()) {
            action(124);
            return;
        }
        if (over(235, 5, 75, 15) && b == 0 && mc.player.inventory.getItemStack().isEmpty()) {
            tree = !tree;
            confirm = false;
            return;
        }
        if (tree) {
            if (b != 0) return;
            if (over(6, 25, 304, 16)) {
                tier = 2 + (mx - 6) / 38;
                panX = panY = 0;
                zoom = 1;
                return;
            }
            if (tier != 2) return;
            if (over(170, 174, 77, 15)) start(projects.get(selected));
            if (over(5, 44, 156, 142)) {
                int i = hit();
                if (i >= 0) selected = i;
                dragging = true;
                dragX = mx;
                dragY = my;
            }
            return;
        }
        if (b == 0) {
            if (over(8, 27, 160, 15) && mc.player.inventory.getItemStack().isEmpty()) {
                search =
                        new net.minecraft.client.gui.GuiTextField(
                                0, fontRenderer, guiLeft + 10, guiTop + 25, 292, 16);
                search.setFocused(true);
                search.setCanLoseFocus(false);
                cat = sampleJob().category();
                return;
            }
            if (over(108, 49, 60, 15)) {
                start(sampleJob());
                return;
            }
            if (running() != null && over(183, 184, 58, 15)) {
                action(v[8] != 0 ? 122 : 121);
                confirm = false;
                return;
            }
            if (running() != null && over(246, 184, 59, 15)) {
                if (confirm) action(123);
                confirm = !confirm;
                return;
            }
            confirm = false;
        }
        super.mouseClicked(x, y, b);
    }

    @Override
    protected void keyTyped(char c, int key) throws IOException {
        if (plan) {
            if (key == 1) plan = false;
            return;
        }
        if (search != null) {
            if (key == 1) search = null;
            else search.textboxKeyTyped(c, key);
            return;
        }
        if (!tree) super.keyTyped(c, key);
        else if (key == 1 || mc.gameSettings.keyBindInventory.isActiveAndMatches(key)) tree = false;
    }

    @Override
    protected void mouseReleased(int x, int y, int button) {
        dragging = false;
        if (!tree) super.mouseReleased(x, y, button);
    }

    @Override
    protected void mouseClickMove(int x, int y, int b, long held) {
        if (!tree) {
            super.mouseClickMove(x, y, b, held);
            return;
        }
        if (dragging) {
            panX += x - guiLeft - dragX;
            panY += y - guiTop - dragY;
            dragX = x - guiLeft;
            dragY = y - guiTop;
            bound();
        }
    }

    void bound() {
        int limit = (int) (520 * zoom);
        panX = Math.max(-limit, Math.min(limit, panX));
        panY = Math.max(-limit, Math.min(limit, panY));
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (!plan && tree && tier == 2 && wheel != 0 && over(5, 44, 156, 142)) {
            double old = zoom;
            zoom = Math.max(.8, Math.min(2, zoom + Math.signum(wheel) * .15));
            panX += (int) ((mx - 83 - panX) * (1 - zoom / old));
            panY += (int) ((my - 114 - panY) * (1 - zoom / old));
            bound();
        }
    }
}
