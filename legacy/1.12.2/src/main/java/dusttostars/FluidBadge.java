package dusttostars;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.FluidStack;

final class FluidBadge {
    static void draw(FluidStack a, int x, int y) {
        Minecraft client = Minecraft.getMinecraft();
        ResourceLocation still = a.getFluid().getStill(a);
        if (still == null) return;
        int rgb = a.getFluid().getColor(a);
        client.getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
        GlStateManager.color(
                (rgb >> 16 & 255) / 255f, (rgb >> 8 & 255) / 255f, (rgb & 255) / 255f, 1f);
        net.minecraft.client.renderer.texture.TextureAtlasSprite sprite =
                client.getTextureMapBlocks().getAtlasSprite(still.toString());
        net.minecraft.client.renderer.Tessellator t =
                net.minecraft.client.renderer.Tessellator.getInstance();
        net.minecraft.client.renderer.BufferBuilder b = t.getBuffer();
        b.begin(7, net.minecraft.client.renderer.vertex.DefaultVertexFormats.POSITION_TEX);
        b.pos(x, y + 13, 0).tex(sprite.getMinU(), sprite.getMaxV()).endVertex();
        b.pos(x + 13, y + 13, 0).tex(sprite.getMaxU(), sprite.getMaxV()).endVertex();
        b.pos(x + 13, y, 0).tex(sprite.getMaxU(), sprite.getMinV()).endVertex();
        b.pos(x, y, 0).tex(sprite.getMinU(), sprite.getMinV()).endVertex();
        t.draw();
        GlStateManager.color(1, 1, 1, 1);
    }
}
