package dusttostars;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidType;

import java.util.function.Consumer;

final class SteamType extends FluidType {
    SteamType() {
        super(Properties.create().density(-100).descriptionId("fluid.dusttostars.steam"));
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
                        return 0xffe1f6ff;
                    }
                });
    }
}
