package dusttostars;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidTank;

public class BronzePipe extends Block {
    private static final PropertyBool[] LINKS = new PropertyBool[6];
    static {
        for (EnumFacing face : EnumFacing.values()) LINKS[face.getIndex()] = PropertyBool.create(face.getName());
    }

    BronzePipe() { this("bronze_pipe"); }

    BronzePipe(String name) {
        super(Material.IRON);
        setRegistryName(DustToStars.ID, name);
        setTranslationKey("dusttostars." + name);
        setHardness(1.5F);
        setCreativeTab(DustToStars.TAB);
    }

    @Override protected BlockStateContainer createBlockState() { return new BlockStateContainer(this, LINKS); }
    @Override public int getMetaFromState(IBlockState state) { return 0; }
    @Override public boolean isOpaqueCube(IBlockState state) { return false; }
    @Override public boolean isFullCube(IBlockState state) { return false; }

    @Override public IBlockState getActualState(IBlockState state, IBlockAccess world, BlockPos pos) {
        for (EnumFacing side : EnumFacing.values()) {
            BlockPos neighbor = pos.offset(side);
            if (world instanceof World && !((World)world).isBlockLoaded(neighbor)) {
                state = state.withProperty(LINKS[side.getIndex()], false);
                continue;
            }
            IBlockState adjacent = world.getBlockState(neighbor);
            Block b = adjacent.getBlock();
            state = state.withProperty(LINKS[side.getIndex()],
                    this==Plant.pipe?Plant.liquid(b):this == Electrical.dataCable ? DataBus.link(b) :
                    this instanceof PowerGrid.Cable ? b instanceof PowerGrid.Cable || b instanceof PowerGrid.Connector && !(b instanceof Plant.Machine && ((((Plant.Machine)b).id.equals("industrial_fluid_tank")||((Plant.Machine)b).id.equals(Fabrication.TANK))||((Plant.Machine)b).id.equals(Petroleum.BOILER))) :
                    Factory.pipe(this) ? Factory.pipe(b) || b.hasTileEntity(adjacent) :
                    b == this || (b instanceof Plant.Machine&&(((Plant.Machine)b).id.equals("electric_ore_washer")||(((Plant.Machine)b).id.equals("industrial_fluid_tank")||((Plant.Machine)b).id.equals(Fabrication.TANK)||((Plant.Machine)b).id.equals(Fabrication.GAS))||((Plant.Machine)b).id.equals(Petroleum.PUMP)||((Plant.Machine)b).id.equals(Petroleum.BOILER))) || (b instanceof Electrical && ((Electrical)b).role==PowerGrid.Role.SOURCE && (!(b instanceof Plant.Machine)||((Plant.Machine)b).id.equals("industrial_steam_turbine"))) || b == Factory.PUMP || b == Factory.VALVE || b == DustToStars.BOILER || b == DustToStars.CONTROLLER || b instanceof SteamMachine);
        }
        return state;
    }

    @Override public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        IBlockState actual = getActualState(state, world, pos);
        return new AxisAlignedBB(actual.getValue(LINKS[4]) ? 0 : .25, actual.getValue(LINKS[0]) ? 0 : .25,
                actual.getValue(LINKS[2]) ? 0 : .25, actual.getValue(LINKS[5]) ? 1 : .75,
                actual.getValue(LINKS[1]) ? 1 : .75, actual.getValue(LINKS[3]) ? 1 : .75);
    }

    static void transfer(World world, BlockPos source, FluidTank steam) {
        int sent = SteamRoute.send(FactoryWorld.routes(world,source,PipeGraph.Use.STORE),
                Math.min(200,steam.getFluidAmount()), (p,amount) -> {
            if (!world.isBlockLoaded(p)) return 0;
            TileEntity tile = world.getTileEntity(p);
            if (!(tile instanceof SteamTank.TankTile)) return 0;
            return ((SteamTank.TankTile)tile).tank.fill(steam.drain(amount,false),true);
        });
        if (sent > 0) steam.drain(sent,true);
    }

    static int draw(World world, BlockPos machine, int requested) {
        java.util.List<PipeGraph.Port> ports = FactoryWorld.routes(world,machine,PipeGraph.Use.DRAW);
        // Cover one second of work first. Only top off from a nearby surplus, so one
        // hungry machine cannot take two boilers' entire production in one pass.
        int received = SteamRoute.send(ports, Math.min(requested,100),
                (p,amount) -> take(world,p,amount,0));
        if (received == 100 && requested > received)
            received += take(world,ports.get(0).pos,requested-received,100);
        return received;
    }

    static int take(World world, BlockPos p, int amount, int reserve) {
        if (!world.isBlockLoaded(p)) return 0;
        TileEntity tile = world.getTileEntity(p);
        if(tile instanceof Plant&&((Plant)tile).id().equals(Petroleum.BOILER)){
            Plant boiler=(Plant)tile;
            int sent=Math.max(0,Math.min(amount,boiler.vapor-reserve));
            if(sent>0){boiler.vapor-=sent;boiler.markDirty();boiler.wake();}
            return sent;
        }
        FluidTank source;
        if (tile instanceof SteamTank.TankTile) source = ((SteamTank.TankTile) tile).tank;
        else if (tile instanceof PrimitiveSteamBoiler.BoilerTile) source = ((PrimitiveSteamBoiler.BoilerTile) tile).steam;
        else return 0;
        if(source.getFluid()==null || source.getFluid().tag!=null || source.getFluid().getFluid()!=net.minecraftforge.fluids.FluidRegistry.getFluid("steam"))return 0;
        int available = source.getFluidAmount()-reserve;
        if (available <= 0) return 0;
        net.minecraftforge.fluids.FluidStack taken = source.drain(Math.min(available,amount),true);
        return taken == null ? 0 : taken.amount;
    }
}
