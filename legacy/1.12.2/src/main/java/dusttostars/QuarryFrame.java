package dusttostars;

import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.math.BlockPos;

import org.lwjgl.opengl.GL11;

/**
 * Only the rig spans chunks. One shaded batch, with interpolation between server cursor updates.
 */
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
        buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        for (int i = 0; i < 4; i++) {
            double u = (i & 1) == 0 ? left : right, v = i < 2 ? front : rear;
            box(buf, u - .12, y, v - .12, u + .12, y + 3.3, v + .12, false);
        }
        for (int side = 0; side < 2; side++) {
            double aX = side == 0 ? left : right, aZ = side == 0 ? front : rear;
            box(buf, aX - .1, y + 3, front, aX + .1, y + 3.25, rear, false);
            box(buf, left, y + 3, aZ - .1, right, y + 3.25, aZ + .1, false);
            box(buf, aX - .06, y + .05, front, aX + .06, y + .16, rear, false);
            box(buf, left, y + .05, aZ - .06, right, y + .16, aZ + .06, false);
            for (int k = 4; k < spec.width; k += 4) {
                box(
                        buf,
                        aX - .14,
                        y + 2.96,
                        front + k - .12,
                        aX + .14,
                        y + 3.29,
                        front + k + .12,
                        true);
                box(
                        buf,
                        left + k - .12,
                        y + 2.96,
                        aZ - .14,
                        left + k + .12,
                        y + 3.29,
                        aZ + .14,
                        true);
            }
        }
        if (tile.cursor < spec.limit(origin)) {
            BlockPos p = spec.target(origin, tile.back, tile.cursor);
            double u = x + p.getX() - origin.getX() + .5,
                    v = z + p.getZ() - origin.getZ() + .5,
                    h = y + p.getY() - origin.getY() + 1;
            double blend = 1 - (tile.getWorld().getTotalWorldTime() - tile.moved + partial) / 6.0;
            if (blend > 0 && tile.previousCursor >= 0) {
                BlockPos old = spec.target(origin, tile.back, tile.previousCursor);
                u += (old.getX() - p.getX()) * blend;
                v += (old.getZ() - p.getZ()) * blend;
                h += (old.getY() - p.getY()) * blend;
            }
            box(buf, u - .56, y + 2.87, v - .28, u + .56, y + 3.47, v + .28, false);
            box(buf, u - .42, y + 2.8, v - .32, u + .42, y + 2.91, v + .32, true);
            box(buf, left, y + 3.05, v - .14, right, y + 3.28, v + .14, true);
            box(buf, u - .06, h, v - .06, u + .06, y + 3.25, v + .06, false);
            box(buf, u - .4, h, v - .4, u + .4, h + .46, v + .4, true);
            box(buf, u - .46, h + .32, v - .46, u + .46, h + .52, v + .46, false);
            box(buf, u - .3, h + .52, v - .3, u + .3, h + .75, v + .3, true);
            for (int j = 0; j < 4; j++) {
                double radius = .35 - .075 * j;
                box(
                        buf,
                        u - radius,
                        h - .12 * (j + 1),
                        v - radius,
                        u + radius,
                        h - .12 * j,
                        v + radius,
                        j % 2 != 0);
            }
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
        int base = head ? 0x45dede : 0xe39338;
        for (int face = 0; face < 6; face++) {
            int light = SHADE[face];
            int r = (base >> 16) * light / 100,
                    g = ((base >> 8) & 255) * light / 100,
                    b = (base & 255) * light / 100;
            for (int corner : FACES[face])
                buf.pos(
                                (corner & 1) == 0 ? x : X,
                                (corner & 2) == 0 ? y : Y,
                                (corner & 4) == 0 ? z : Z)
                        .color(r, g, b, 255)
                        .endVertex();
        }
    }

    private static final int[] SHADE = {50, 100, 78, 70, 63, 85};
    private static final int[][] FACES = {
        {0, 1, 5, 4}, {2, 6, 7, 3}, {0, 2, 3, 1}, {4, 5, 7, 6}, {0, 4, 6, 2}, {1, 3, 7, 5}
    };
}
