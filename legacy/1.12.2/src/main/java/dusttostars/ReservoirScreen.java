package dusttostars;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;

final class ReservoirScreen extends GuiContainer {
    private final FluidTank tank;

    ReservoirScreen(SteamTank.View view) {
        super(view);
        tank = view.tile.tank;
        xSize = 200;
        ySize = 80;
    }

    @Override
    public void drawScreen(int x, int y, float t) {
        drawDefaultBackground();
        super.drawScreen(x, y, t);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float t, int x, int y) {
        int l = guiLeft, h = guiTop;
        int cap = tank.getCapacity(), amount = tank.getFluidAmount();
        FluidStack a = tank.getFluid();
        drawRect(l, h, l + 200, h + 80, 0xffbe8854);
        drawRect(l + 2, h + 2, l + 198, h + 78, 0xff251f20);
        fontRenderer.drawString(
                cap == 0
                        ? "Check tank structure"
                        : cap == 64000 ? "2 x 2 x 2   /   Storage" : "3 x 3 x 3   /   Storage",
                l + 10,
                h + 9,
                0xffcb87);
        if (a != null) FluidBadge.draw(a, l + 10, h + 26);
        fontRenderer.drawString(
                fontRenderer.trimStringToWidth(a == null ? "Empty" : a.getLocalizedName(), 158),
                l + 30,
                h + 28,
                0xeeeeee);
        drawRect(l + 10, h + 45, l + 190, h + 52, 0xff100f15);
        if (cap > 0)
            drawRect(
                    l + 10, h + 45, l + 10 + 180 * Math.min(cap, amount) / cap, h + 52, 0xff70d9e8);
        fontRenderer.drawString(amount + " / " + cap + " mB", l + 10, h + 60, 0x97e5ed);
    }
}
