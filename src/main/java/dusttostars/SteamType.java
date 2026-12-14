package dusttostars;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidType;

import java.util.function.Consumer;

final class SteamType extends FluidType {
    final int color;

    SteamType() {
        this("steam", 0xffe1f6ff, -100);
    }

    SteamType(String key, int tint, int density) {
        super(Properties.create().density(density).descriptionId("fluid.dusttostars." + key));
        color = tint;
    }

    @Override
    public void initializeClient(Consumer<IClientFluidTypeExtensions> sink) {
        sink.accept(
                new IClientFluidTypeExtensions() {
                    public ResourceLocation getStillTexture() {
                        return new ResourceLocation("minecraft", "block/water_still");
                    }

                    public ResourceLocation getFlowingTexture() {
                        return new ResourceLocation("minecraft", "block/water_flow");
                    }

                    public int getTintColor() {
                        return color;
                    }
                });
    }
}
