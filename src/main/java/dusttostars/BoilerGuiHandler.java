package dusttostars;

import dusttostars.PrimitiveSteamBoiler.BoilerTile;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

public class BoilerGuiHandler implements IGuiHandler {
    @Override public BoilerContainer getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity tile = world.getTileEntity(new BlockPos(x, y, z));
        return id == 0 && tile instanceof BoilerTile ? new BoilerContainer(player.inventory, (BoilerTile) tile) : null;
    }

    @Override public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        BoilerContainer container = getServerGuiElement(id, player, world, x, y, z);
        return container == null ? null : new BoilerScreen(container);
    }
}
