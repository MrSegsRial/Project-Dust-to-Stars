package dusttostars;

import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.math.BlockPos;

import org.lwjgl.opengl.GL11;

/** Only the rig spans chunks. One line batch, no animation or world queries along the frame. */
final class QuarryFrame extends TileEntitySpecialRenderer<Quarry.Tile> {
    @Override
    public void render(
            Quarry.Tile tile, double x, double y, double z, float partial, int stage, float alpha) {
        if (tile.back == null || !(tile.getBlockType() instanceof Quarry)) return;
        Quarry.Spec spec = ((Quarry) tile.getBlockType()).spec;
        BlockPos origin = tile.getPos();
        BlockPos a = spec.target(origin, tile.back, 0),
                b = spec.target(origin, tile.back, spec.width * spec.width - spec.width);
        double left = x + Math.min(a.getX(), b.getX()) - origin.getX(),
                front = z + Math.min(a.getZ(), b.getZ()) - origin.getZ();
        double right = left + spec.width, rear = front + spec.width;
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuffer();
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        buf.begin(GL11.GL_LINE_STRIP, DefaultVertexFormats.POSITION_COLOR);
        for (int i = 0; i < 4; i++) {
            double u = (i & 1) == 0 ? left : right, v = i < 2 ? front : rear;
            box(buf, u - .12, y, v - .12, u + .12, y + 3.3, v + .12, false);
        }
        box(buf, left, y + 3, front, right, y + 3.25, rear, false);
        box(buf, left, y + .05, front, right, y + .16, rear, false);
        if (tile.cursor < spec.limit(origin)) {
            BlockPos p = spec.target(origin, tile.back, tile.cursor);
            double u = x + p.getX() - origin.getX() + .5,
                    v = z + p.getZ() - origin.getZ() + .5,
                    h = y + p.getY() - origin.getY() + 1;
            box(buf, left, y + 3.05, v - .14, right, y + 3.28, v + .14, true);
            box(buf, u - .06, h, v - .06, u + .06, y + 3.25, v + .06, false);
            box(buf, u - .4, h, v - .4, u + .4, h + .46, v + .4, true);
            box(buf, u - .2, h - .18, v - .2, u + .2, h, v + .2, true);
        }
        tess.draw();
        GlStateManager.enableLighting();
        GlStateManager.enableTexture2D();
        GlStateManager.resetColor();
    }

    private static void box(
            BufferBuilder buf,
            double x,
            double y,
            double z,
            double X,
            double Y,
            double Z,
            boolean head) {
        RenderGlobal.drawBoundingBox(
                buf, x, y, z, X, Y, Z, head ? .22f : 1f, head ? .96f : .64f, head ? 1f : .17f, 1f);
    }
}
