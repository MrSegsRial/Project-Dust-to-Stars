package dusttostars;

import static dusttostars.SteamWorks.Kind.*;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.*;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(
        modid = DustToStars.ID,
        value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.MOD)
public final class SteamScreen extends AbstractContainerScreen<SteamMenu> {
    static final int DARK = 0xff16181e,
            EDGE = 0xff593725,
            RIM = 0xffb37145,
            GOLD = 0xffffc987,
            LIGHT = 0xfff7e7ce,
            BLUE = 0xff62b9ec,
            JADE = 0xff86debe;
    static final String[] STATES = {
        "Add input",
        "Running",
        "Need fuel",
        "Output full",
        "Need water",
        "Need steam",
        "Heating",
        "Check shell",
        "Invalid input",
        "More inputs",
        "Need power",
        "Buffer full",
        "Need host",
        "Chunk asleep",
        "Blocked",
        "Scanning",
        "Finished",
        "Need fluid",
        "Storage",
        "No field",
        "Check architecture",
        "PSU too small",
        "Need disk space",
        "Locked",
        "Need SD",
        "Queue empty",
        "Need servers"
    };
    int page, layer;
    net.minecraft.client.gui.components.EditBox search;

    int value(int i) {
        return (data.get(i) & 65535) | (data.get(i + 1) << 16);
    }

    private static final java.util.Map<String, String> PROJECT_NAMES =
            java.util.Arrays.stream(Research.projects)
                    .collect(
                            java.util.stream.Collectors.toUnmodifiableMap(
                                    Research.Project::id, Research.Project::title));

    private String requirement(int id) {
        Object key = Research.locks.get(menu.unit.console.recipes[id].output());
        return key == null ? "" : "Requires " + PROJECT_NAMES.get(key);
    }

    String entry(int i) {
        return kind != LAB
                ? DustToStars.item(menu.unit.console.recipes[i].output())
                        .getDescription()
                        .getString()
                : Research.projects[i].title();
    }

    void select(int delta) {
        int n = kind != LAB ? menu.unit.console.recipes.length : Research.projects.length;
        String q = search.getValue().toLowerCase(java.util.Locale.ROOT);
        for (int i = 1; i <= n; i++) {
            int index = Math.floorMod(data.get(14) + delta * i, n);
            if (entry(index).toLowerCase(java.util.Locale.ROOT).contains(q)) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 10 + index);
                return;
            }
        }
    }

    void control(String label, int x, int y, int width, int id) {
        addRenderableWidget(
                Button.builder(
                                Component.literal(label),
                                b -> {
                                    if (id < 0) select(id == -1 ? -1 : 1);
                                    else
                                        minecraft.gameMode.handleInventoryButtonClick(
                                                menu.containerId, id);
                                })
                        .bounds(leftPos + x, topPos + y, width, 16)
                        .build());
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (search != null && search.isFocused() && key != 256) {
            if (key == 257) select(1);
            else search.keyPressed(key, scan, mods);
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    final SteamWorks.Kind kind;
    final SimpleContainerData data;

    @SubscribeEvent
    public static void client(FMLClientSetupEvent event) {
        event.enqueueWork(() -> MenuScreens.register(SteamWorks.menu.get(), SteamScreen::new));
    }

    SteamScreen(SteamMenu m, Inventory inv, Component title) {
        super(m, inv, title);
        kind = m.unit.kind;
        data = m.data;
        imageWidth = 196;
        imageHeight = m.base + 85;
    }

    @Override
    protected void init() {
        super.init();
        if (kind == PEBF) {
            for (int n = 0; n < 4; n++) {
                int index = n;
                addRenderableWidget(
                        Button.builder(Component.literal("" + (n + 1)), b -> layer = index)
                                .bounds(leftPos + 14 + index * 22, topPos + 95, 20, 16)
                                .build());
            }
        }
        if (menu.unit.console != null) {
            search =
                    new net.minecraft.client.gui.components.EditBox(
                            font, leftPos + 35, topPos + 21, 126, 14, Component.literal("Search"));
            search.setHint(Component.literal("Search + Enter"));
            addRenderableWidget(search);
            control("<", 11, 20, 20, -1);
            control(">", 165, 20, 20, -2);
            if (kind == BENCH) control("Assemble", 12, 103, 72, 0);
            else if (kind == LAB) {
                control("Queue", 11, 98, 52, 0);
                control("Move up", 66, 98, 58, 2);
                control("Remove", 127, 98, 58, 1);
            }
        }

        if (menu.unit.plant != null && menu.unit.plant.modes() > 1) {
            addRenderableWidget(
                    Button.builder(
                                    Component.empty(),
                                    b ->
                                            minecraft.gameMode.handleInventoryButtonClick(
                                                    menu.containerId, 0))
                            .bounds(leftPos + 82, topPos + 96, 101, 17)
                            .build());
            if (kind.reservoir())
                addRenderableWidget(
                        Button.builder(Component.literal("Page"), b -> page = 1 - page)
                                .bounds(leftPos + 14, topPos + 96, 62, 17)
                                .build());
        }
        if (kind == ASSEMBLY)
            for (int i = 0; i < 2; i++) {
                int button = i;
                addRenderableWidget(
                        Button.builder(
                                        Component.literal(i == 0 ? ">" : "<"),
                                        b ->
                                                minecraft.gameMode.handleInventoryButtonClick(
                                                        menu.containerId, button))
                                .bounds(leftPos + (i == 0 ? 164 : 113), topPos + 67, 18, 17)
                                .build());
            }
        if (kind == PHOTO)
            addRenderableWidget(
                    Button.builder(
                                    Component.literal("Density"),
                                    b ->
                                            minecraft.gameMode.handleInventoryButtonClick(
                                                    menu.containerId, 0))
                            .bounds(leftPos + 116, topPos + 67, 66, 17)
                            .build());
        if (kind == FILTER)
            for (int i = 0; i < 3; i++) {
                int id = i;
                addRenderableWidget(
                        Button.builder(
                                        Component.empty(),
                                        b ->
                                                minecraft.gameMode.handleInventoryButtonClick(
                                                        menu.containerId, id))
                                .bounds(leftPos + 16 + i * 56, topPos + 66, 53, 17)
                                .build());
            }
    }

    @Override
    public void render(GuiGraphics g, int x, int y, float t) {
        if (kind == FILTER) {
            String[] names = {
                data.get(12) == 0 ? "Extract" : "Insert",
                data.get(13) == 0 ? "Allow" : "Block",
                "Clear"
            };
            for (int i = 0; i < 3; i++)
                ((Button) renderables.get(i)).setMessage(Component.literal(names[i]));
        }
        if (kind == ASSEMBLY) {
            for (int i = 0; i < 2; i++) ((Button) renderables.get(i)).active = data.get(3) == 0;
        }
        if (kind == PHOTO) {
            Button button = (Button) renderables.get(0);
            button.setMessage(Component.literal("Dies: " + data.get(14)));
            button.active =
                    data.get(3) == 0
                            && !(menu.unit.stack(1).getItem() instanceof Fabrication.Part part
                                    && part.memory());
        }
        if (menu.unit.plant != null && menu.unit.plant.modes() > 1) {
            boolean second = data.get(14) == 1;
            String label =
                    switch (kind) {
                        case POLYMER -> second ? "Rubber" : "Plastic";
                        case CHEM -> second ? "Flux-D" : "Aether-G";
                        case BLENDER -> second ? "Diesel blend" : "Gas blend";
                        case BANK, VAULT -> second ? "Send" : "Receive";
                        default -> second ? "Premium only" : "All grades";
                    };
            Button button = (Button) renderables.get(0);
            button.active = data.get(3) == 0;
            button.setMessage(Component.literal(label));
        }
        renderBackground(g);
        super.render(g, x, y, t);
        renderTooltip(g, x, y);
        if (kind == PEBF
                && x - leftPos >= 128
                && x - leftPos < 179
                && y - topPos >= 65
                && y - topPos < 116) {
            int cell = (x - leftPos - 128) / 17 + 3 * ((y - topPos - 65) / 17);
            g.renderComponentTooltip(
                    font,
                    java.util.List.of(
                            Component.literal(
                                    layer == 0 && cell == 7 ? "Controller" : "Reinforced casing"),
                            Component.literal("Solid 3 x 4 x 3 • Front at bottom"),
                            Component.literal("Red = missing or unloaded")),
                    x,
                    y);
        }
        if (menu.unit.computer != null
                && hoveredSlot != null
                && hoveredSlot.index < menu.count
                && !hoveredSlot.hasItem()) {
            String label =
                    switch (hoveredSlot.index) {
                        case 0 -> "Motherboard";
                        case 1 -> "Processor";
                        case 2 -> "Memory";
                        case 3 -> "Power supply";
                        case 4 -> "Graphics processor";
                        case 5 -> "Cooling";
                        default -> "Storage drive";
                    };
            g.renderTooltip(font, Component.literal(label), x, y);
        }
        if (menu.unit.console != null) {
            int id = data.get(14);
            if (hoveredSlot != null && hoveredSlot.index < menu.count && !hoveredSlot.hasItem()) {
                var inputs =
                        kind != LAB
                                ? menu.unit.console.recipes[id].inputs()
                                : Research.projects[id].samples();
                int j = hoveredSlot.index;
                if (inputs != null && j < inputs.size()) {
                    var e = new java.util.ArrayList<>(inputs.entrySet()).get(j);
                    g.renderTooltip(
                            font,
                            Component.literal(e.getValue() + " x ")
                                    .append(Research.ingredient(e.getKey()).getDescription()),
                            x,
                            y);
                } else if (kind == LAB && j >= 4)
                    g.renderTooltip(font, Component.literal("Scientific Data drive"), x, y);
            }
            if (kind != LAB && data.get(65) == 0 && y - topPos >= 38 && y - topPos < 63)
                g.renderTooltip(font, Component.literal(requirement(id)), x, y);
            if (kind == LAB && y - topPos >= 38 && y - topPos < 63) {
                var p = Research.projects[id];
                var lines = new java.util.ArrayList<Component>();
                lines.add(Component.literal(p.title() + " • " + p.seconds() + " s"));
                lines.add(
                        Component.literal(
                                p.cpu() + " kHz / " + p.gpu() + " kFLOPS / " + p.ram() + " B"));
                lines.add(
                        Component.literal(
                                Math.max(4, p.bits())
                                        + "-bit  •  "
                                        + (p.samples() == null ? "Costs " : "Awards ")
                                        + java.util.Arrays.toString(p.sd())));
                if (p.requires() != null)
                    for (String key : p.requires())
                        lines.add(Component.literal("Requires " + PROJECT_NAMES.get(key)));
                for (int i = 57; i < 65 && data.get(i) >= 0; i++)
                    lines.add(Component.literal((i - 56) + ". " + entry(data.get(i))));
                g.renderComponentTooltip(font, lines, x, y);
            }
        }

        if (kind.fab()
                && hoveredSlot != null
                && hoveredSlot.index < menu.count
                && !hoveredSlot.hasItem()) {
            String hint =
                    switch (hoveredSlot.getSlotIndex()) {
                        case 0 -> kind == PHOTO
                                ? "Silicon wafer"
                                : kind == ION ? "Printed wafer" : "Functional wafer";
                        case 1 -> kind == PHOTO
                                ? "Reusable model print"
                                : kind == ION ? "Sulfuric acid" : "One casing per die";
                        case 2 -> kind == PHOTO ? "Photoresist" : "Redstone";
                        default -> "Output";
                    };
            g.renderTooltip(font, Component.literal(hint), x, y);
        }

        if (kind == ASSEMBLY
                && hoveredSlot != null
                && hoveredSlot.index < 3
                && !hoveredSlot.hasItem()) {
            Assembly recipe = Assembly.JOBS[data.get(14)];
            int i = hoveredSlot.index;
            if (i >= recipe.costs.length) return;
            g.renderTooltip(
                    font,
                    Component.literal(recipe.costs[i] + " x ")
                            .append(recipe.input(i).getDescription()),
                    x,
                    y);
        }
    }

    @Override
    protected void renderBg(GuiGraphics g, float partial, int mx, int my) {
        int x = leftPos, y = topPos;
        g.fill(x, y, x + imageWidth, y + imageHeight, kind.electric() ? 0xff293850 : EDGE);
        g.fill(x + 1, y + 1, x + 195, y + imageHeight - 1, kind.electric() ? BLUE : RIM);
        g.fill(x + 3, y + 3, x + 193, y + imageHeight - 3, DARK);
        g.fill(x + 6, y + 6, x + 190, y + 17, kind.electric() ? 0xff223448 : 0xff3a2b26);
        for (int a : new int[] {7, 186})
            for (int b : new int[] {7, imageHeight - 10})
                g.fill(x + a, y + b, x + a + 3, y + b + 3, GOLD);
        for (Slot s : menu.slots) {
            int l = x + s.x - 1, h = y + s.y - 1;
            boolean out =
                    s.container != minecraft.player.getInventory()
                            && s.index < menu.count
                            && menu.unit.output(s.getSlotIndex());
            g.fill(l, h, l + 18, h + 18, out ? JADE : 0xff73503e);
            g.fill(l + 1, h + 1, l + 17, h + 17, 0xff38363a);
        }
    }

    void text(GuiGraphics g, String s, int x, int y, int color) {
        g.drawString(font, font.plainSubstrByWidth(s, 188 - x), x, y, color, false);
    }

    void meter(GuiGraphics g, int x, int y, int width, int current, int max, int color) {
        g.fill(x, y, x + width, y + 5, 0xff080b10);
        if (max > 0 && current > 0)
            g.fill(x, y, x + width * Math.min(current, max) / max, y + 5, color);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        text(
                g,
                kind == BENCH ? "Electronics Workbench" : title.getString(),
                14,
                8,
                kind.electric() ? JADE : GOLD);
        if (kind == CRATE) return;
        if (menu.unit.console != null || menu.unit.computer != null)
            text(g, "Inventory", 17, menu.base - 12, LIGHT);
        if (menu.unit.computer != null) {
            String[] labels = {"Board", "CPU", "RAM", "PSU", "GPU", "Fan"};
            for (int i = 0; i < 6; i++)
                text(g, labels[i], 27 + i * 28 - font.width(labels[i]) / 2, 26, BLUE);
            text(g, "Storage", 14, 65, GOLD);
            text(g, STATES[data.get(4)] + "   " + value(59) + " W", 14, 99, JADE);
            text(
                    g,
                    value(47) + " bit  " + value(49) + " kHz  " + value(51) + " kFLOPS",
                    14,
                    111,
                    LIGHT);
            text(g, value(53) + " B RAM   " + value(55) + " B free", 14, 123, BLUE);
            return;
        }
        if (menu.unit.console != null) {
            int id = data.get(14);
            text(g, entry(id), 12, 40, JADE);
            if (kind != LAB) {
                var recipe = menu.unit.console.recipes[id];
                text(
                        g,
                        data.get(65) == 0
                                ? requirement(id)
                                : "Output x"
                                        + recipe.count()
                                        + "   "
                                        + (kind.automated()
                                                ? value(47) * 100 / kind.duration() + "%"
                                                : value(47) + " / " + recipe.clicks() + " steps"),
                        12,
                        53,
                        GOLD);
                text(g, STATES[data.get(4)], kind.automated() ? 12 : 90, 107, BLUE);
                if (kind.automated()) {
                    meter(g, 12, 94, 140, value(47), kind.duration(), JADE);
                    text(
                            g,
                            kind.spec.watts() + " W  " + (kind.duration() / 20.0) + " s",
                            12,
                            120,
                            LIGHT);
                }
            } else {
                int running = data.get(55);
                text(
                        g,
                        data.get(65) == 1
                                ? "Completed"
                                : STATES[data.get(4)]
                                        + (data.get(4) == 1
                                                ? "  " + (data.get(56) / 100.0) + "x"
                                                : ""),
                        12,
                        51,
                        GOLD);
                text(
                        g,
                        "SD  " + value(49) + " M  " + value(51) + " E  " + value(53) + " D",
                        12,
                        63,
                        BLUE);
                if (running >= 0) {
                    meter(
                            g,
                            12,
                            116,
                            170,
                            value(47),
                            Research.projects[running].seconds() * 2000,
                            BLUE);
                    text(g, entry(running), 12, 123, LIGHT);
                } else {
                    int size = 0;
                    while (size < 8 && data.get(57 + size) >= 0) size++;
                    text(g, "Queue " + size + "/8   Hover project", 12, 120, LIGHT);
                }
            }
            return;
        }

        text(g, "Inventory", 17, menu.base - 12, LIGHT);
        if (kind == FILTER) {
            text(g, "Click a stack to copy its item", 17, 22, JADE);
            return;
        }
        if (menu.unit.plant != null) {
            var plant = menu.unit.plant;
            int state = data.get(4);
            text(g, STATES[state], 13, 22, state == 1 ? JADE : GOLD);
            if (kind.electric()) text(g, kind.spec.watts() + " W rated", 104, 22, BLUE);
            else text(g, "Cells " + (1 + 5 * page) + "-" + (5 + 5 * page), 112, 22, BLUE);
            int total = 0;
            for (int i = 0; i < plant.cells.length; i++) {
                int offset = 17 + i * 3,
                        amount = (data.get(offset + 1) & 65535) | (data.get(offset + 2) << 16);
                total += amount;
                if (i / 5 != page) continue;
                int y0 = 34 + i % 5 * 12;
                Fluid f =
                        data.get(offset) < 0
                                ? null
                                : BuiltInRegistries.FLUID.byId(data.get(offset));
                String name = "Empty";
                if (f != null && amount > 0) {
                    var ext = IClientFluidTypeExtensions.of(f);
                    var sprite = ext.getStillTexture();
                    if (sprite != null) {
                        int tint = ext.getTintColor();
                        g.setColor(
                                ((tint >> 16) & 255) / 255f,
                                ((tint >> 8) & 255) / 255f,
                                (tint & 255) / 255f,
                                1);
                        g.blit(
                                12,
                                y0,
                                0,
                                9,
                                9,
                                minecraft.getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(sprite));
                        g.setColor(1, 1, 1, 1);
                    }
                    name = f.getFluidType().getDescription().getString();
                }
                String value = amount + " mB";
                int right = 183 - font.width(value);
                text(
                        g,
                        font.plainSubstrByWidth(name, right - 28),
                        24,
                        y0,
                        i >= plant.firstOutput ? JADE : LIGHT);
                text(g, value, right, y0, BLUE);
            }
            if (kind.reservoir())
                text(g, total + " / " + (kind == VAULT ? 1024000 : 320000) + " mB", 14, 116, LIGHT);
            else {
                int joules = (data.get(9) & 65535) | (data.get(10) << 16);
                text(g, joules + " / " + kind.spec.joules() + " J", 14, 116, BLUE);
                if (!kind.engine() && kind != PUMP_E) {
                    meter(g, 14, 86, 168, data.get(3), plant.duration(), GOLD);
                    text(g, data.get(3) * 100 / plant.duration() + "%", 147, 116, GOLD);
                }
            }
            return;
        }
        if (kind == TANK) {
            int size = data.get(8), cap = size == 3 ? 256000 : size == 2 ? 64000 : 0;
            int amount = (data.get(9) & 65535) + (data.get(10) << 16);
            text(
                    g,
                    size == 0
                            ? "Incomplete tank"
                            : size + " x " + size + " x " + size + "   /   Storage",
                    16,
                    26,
                    GOLD);
            Fluid f = data.get(11) < 0 ? null : BuiltInRegistries.FLUID.byId(data.get(11));
            if (f != null && amount > 0) {
                var ext = IClientFluidTypeExtensions.of(f);
                var sprite = ext.getStillTexture();
                if (sprite != null) {
                    TextureAtlasSprite icon =
                            minecraft.getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(sprite);
                    g.blit(16, 42, 0, 16, 16, icon);
                }
                text(g, f.getFluidType().getDescription().getString(), 38, 46, LIGHT);
            } else text(g, "Empty", 16, 46, LIGHT);
            meter(g, 16, 65, 164, amount, cap, BLUE);
            text(g, amount + " / " + cap + " mB", 16, 75, JADE);
            return;
        }
        int status = data.get(4);
        if (kind.electric()) {
            int energy = (data.get(9) & 65535) | (data.get(10) << 16);
            int cap = kind.spec.joules();
            text(g, kind.battery() ? "Storage" : STATES[status], 14, 23, JADE);
            text(g, kind.spec.watts() + " W rated", 105, 23, BLUE);
            if (kind == PEBF) {
                int mask = data.get(17 + layer);
                for (int i = 0; i < 9; i++) {
                    int x = 128 + 17 * (i % 3), y = 65 + 17 * (i / 3);
                    int color =
                            layer == 0 && i == 7
                                    ? GOLD
                                    : (mask & (1 << i)) != 0 ? JADE : 0xffbb5146;
                    g.fill(x, y, x + 15, y + 15, color);
                    g.fill(x + 2, y + 2, x + 13, y + 13, 0xff263141);
                    if (layer == 0 && i == 7) text(g, "C", x + 5, y + 4, GOLD);
                }
                text(g, "Layer " + (layer + 1) + " / 4", 14, 66, LIGHT);
                text(
                        g,
                        "Casing "
                                + (Integer.bitCount(mask) - (layer == 0 ? 1 : 0))
                                + " / "
                                + (layer == 0 ? 8 : 9),
                        14,
                        79,
                        JADE);
                meter(g, 68, 49, 55, data.get(3), kind.duration(), GOLD);
                text(g, data.get(3) * 100 / 600 + "%  30 s", 68, 36, LIGHT);
                return;
            }
            if (kind.quarry()) {
                int cursor = (data.get(15) & 65535) | (data.get(16) << 16), w = kind.width();
                text(
                        g,
                        w
                                + "x"
                                + w
                                + "   Layer "
                                + Math.min(64, 1 + cursor / (w * w))
                                + "   "
                                + energy
                                + " J",
                        14,
                        35,
                        LIGHT);
                meter(g, 14, 46, 166, data.get(3), kind.interval(), BLUE);
                // Local overhead plan. The controller is at the bottom looking into the pit.
                int row = cursor / w % w, column = cursor % w;
                if (row % 2 == 1) column = w - 1 - column;
                int dx = 150 + column * 32 / w, dy = 90 - row * 32 / w;
                g.fill(148, 58, 184, 94, RIM);
                g.fill(150, 60, 182, 92, 0xff142432);
                if (status != 16) {
                    g.fill(150, dy, 182, dy + 1, BLUE);
                    g.fill(dx, dy - 1, dx + 2, dy + 2, GOLD);
                }
                g.fill(163, 93, 169, 96, JADE);
                return;
            }
            if (kind.fab() || kind == ASSEMBLY) {
                if (kind == ASSEMBLY) {
                    Assembly recipe = Assembly.JOBS[data.get(14)];
                    text(
                            g,
                            recipe.amount
                                    + " x "
                                    + DustToStars.item(recipe.product).getDescription().getString(),
                            13,
                            33,
                            LIGHT);
                    text(g, Integer.toString(1 + data.get(14)), 139, 71, GOLD);
                }
                meter(g, 73, 49, 31, data.get(3), kind == ASSEMBLY ? 100 : 99 + data.get(14), BLUE);
                text(g, energy + " / " + cap + " J", 14, 69, LIGHT);
                meter(g, 14, 81, 94, energy, cap, BLUE);
                if (kind != PHOTO && kind != ASSEMBLY)
                    text(g, "Dies: " + data.get(14), 120, 69, JADE);
                return;
            }
            if (kind == TURBINE) {
                text(g, "Steam   " + data.get(1) + " / 2000 mB", 14, 40, LIGHT);
                meter(g, 14, 53, 166, data.get(1), 2000, JADE);
            } else if (kind == COAL)
                text(g, "Burn left  " + (data.get(5) + 19) / 20 + " s", 44, 48, LIGHT);
            else if (kind.battery()) text(g, "Charge   " + energy * 100 / cap + "%", 14, 48, JADE);
            else {
                meter(g, 86, 49, 39, data.get(3), kind.duration(), GOLD);
                text(g, (kind.duration() / 20.0) + " s", 86, 36, LIGHT);
                if (kind == E_WASHER) text(g, data.get(0) + " mB", 126, 68, BLUE);
            }
            text(g, energy + " / " + cap + " J", 14, 68, LIGHT);
            meter(g, 14, 80, 166, energy, cap, BLUE);
            return;
        }
        text(g, STATES[status], 11, 22, status == 1 ? JADE : GOLD);
        if (kind == BOILER) {
            text(g, data.get(2) + " / 200 C", 112, 22, LIGHT);
            meter(g, 10, 33, 176, data.get(2), 200, 0xffff8a43);
            text(g, "Water " + data.get(0), 11, 42, BLUE);
            text(g, "Steam " + data.get(1), 101, 42, LIGHT);
            meter(g, 11, 53, 83, data.get(0), 4000, BLUE);
            meter(g, 101, 53, 83, data.get(1), 8000, LIGHT);
            for (int i = 0; i < 3; i++) meter(g, 38 + i * 20, 83, 16, data.get(5 + i), 80, GOLD);
            text(g, "Fuel", 10, 68, GOLD);
            text(g, "Ash", 157, 68, JADE);
        } else {
            int total = kind.kiln() ? (kind == COKE ? 300 : 600) : kind.machine.ticks;
            text(g, data.get(3) * 100 / total + "%  /  " + total / 20 + " s", 113, 22, LIGHT);
            meter(g, 87, 49, 39, data.get(3), total, GOLD);
            if (kind.kiln()) {
                text(
                        g,
                        kind == COKE
                                ? "Coal to coke + residue"
                                : kind == STEEL
                                        ? "Iron + coke to steel"
                                        : "4 iron + 4 coke to 4 steel",
                        15,
                        74,
                        JADE);
            } else {
                text(g, "Steam " + data.get(1) + " mB", 12, 69, LIGHT);
                text(
                        g,
                        kind == WASHER ? "Water " + data.get(0) : total * 5 + " mB/job",
                        110,
                        69,
                        BLUE);
                meter(g, 12, 81, 90, data.get(1), 2000, LIGHT);
                if (kind == WASHER) meter(g, 110, 81, 72, data.get(0), 2000, BLUE);
            }
        }
    }
}
