package dusttostars;

import dusttostars.PrimitiveSteamBoiler.BoilerTile;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

public class BoilerGuiHandler implements IGuiHandler {
    @Override
    public Container getServerGuiElement(
            int id, EntityPlayer player, World world, int x, int y, int z) {

        if (id == 4) return new Journal.Menu(player, null);
        BlockPos pos = new BlockPos(x, y, z);
        if (!world.isBlockLoaded(pos)) return null;
        if (id == 14 && world.getBlockState(pos).getBlock() instanceof Meter)
            return new Meter.Menu(world, pos);
        TileEntity tile = world.getTileEntity(pos);
        if (id == 16 && tile instanceof SteamTank.TankTile)
            return new SteamTank.View((SteamTank.TankTile) tile);
        if (id == 15 && tile instanceof Quarry.Tile
                || id == 12 && tile instanceof Plant && Fabrication.panel(((Plant) tile).id()))
            return new FrontierMenu(player.inventory, (ElectricTile) tile);
        if (id == 13 && tile instanceof FactoryBlock.Large)
            return new Warehouse(player.inventory, (FactoryBlock.Large) tile);
        if (id == 12 && tile instanceof Plant) return new PlantMenu(player.inventory, (Plant) tile);
        if (id == 10 && tile instanceof DiskHost)
            return new DriveMenu(player.inventory, (DiskHost) tile, null);
        if (id == 11 && tile instanceof ComputerTile) {
            ComputerTile remote = (ComputerTile) tile;
            ResearchTile target =
                    world.isRemote ? new ResearchTile() : FactoryWorld.bus(world).station(remote);
            return target == null ? null : new DriveMenu(player.inventory, target, remote);
        }
        if (id == 8 && tile instanceof ResearchTile)
            return new ResearchMenu(player.inventory, (ResearchTile) tile, null);
        if (id == 9 && tile instanceof ComputerTile) {
            ComputerTile terminal = (ComputerTile) tile;
            ResearchTile target =
                    world.isRemote ? new ResearchTile() : FactoryWorld.bus(world).station(terminal);
            return target == null ? null : new ResearchMenu(player.inventory, target, terminal);
        }
        if (id == 7 && tile instanceof ComputerTile)
            return new ComputerMenu(player.inventory, (ComputerTile) tile);
        if (id == 6 && tile instanceof Electronics.Bench)
            return new BenchMenu(player.inventory, (Electronics.Bench) tile);
        if (id == 5 && tile instanceof ElectricTile)
            return new PowerMenu(player.inventory, (ElectricTile) tile);
        if (id == 3 && tile instanceof FactoryBlock.Drive)
            return new Journal.Menu(player, (FactoryBlock.Drive) tile);
        if (id == 2 && tile instanceof Kiln.KilnTile)
            return new KilnContainer(player.inventory, (Kiln.KilnTile) tile);
        if (id == 1 && tile instanceof SteamMachine.MachineTile)
            return new MachineContainer(player.inventory, (SteamMachine.MachineTile) tile);
        return id == 0 && tile instanceof BoilerTile
                ? new BoilerContainer(player.inventory, (BoilerTile) tile)
                : null;
    }

    @Override
    public Object getClientGuiElement(
            int id, EntityPlayer player, World world, int x, int y, int z) {
        Container container = getServerGuiElement(id, player, world, x, y, z);
        if (container instanceof SteamTank.View)
            return new ReservoirScreen((SteamTank.View) container);
        if (container instanceof Meter.Menu) return new MeterScreen((Meter.Menu) container);
        if (container instanceof Warehouse) return new WarehouseScreen((Warehouse) container);
        if (container instanceof FrontierMenu) return new FrontierScreen((FrontierMenu) container);
        if (container instanceof PlantMenu) return new PlantScreen((PlantMenu) container);
        if (container instanceof DriveMenu) return new DriveScreen((DriveMenu) container);
        if (container instanceof ResearchMenu) return new ResearchScreen((ResearchMenu) container);
        if (container instanceof ComputerMenu) return new ComputerScreen((ComputerMenu) container);
        if (container instanceof BenchMenu) return new BenchScreen((BenchMenu) container);
        if (container instanceof PowerMenu) return new PowerScreen((PowerMenu) container);
        if (container instanceof Journal.Menu) return new FieldScreen((Journal.Menu) container);
        if (container instanceof KilnContainer) return new KilnScreen((KilnContainer) container);
        if (container instanceof MachineContainer)
            return new MachineScreen((MachineContainer) container);
        return container == null ? null : new BoilerScreen((BoilerContainer) container);
    }
}
