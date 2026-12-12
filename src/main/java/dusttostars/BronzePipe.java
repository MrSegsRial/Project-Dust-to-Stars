package dusttostars;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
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

    BronzePipe() {
        super(Material.IRON);
        setRegistryName(DustToStars.ID, "bronze_pipe");
        setTranslationKey("dusttostars.bronze_pipe");
        setHardness(1.5F);
        setCreativeTab(CreativeTabs.DECORATIONS);
    }

    @Override protected BlockStateContainer createBlockState() { return new BlockStateContainer(this, LINKS); }
    @Override public int getMetaFromState(IBlockState state) { return 0; }
    @Override public boolean isOpaqueCube(IBlockState state) { return false; }
    @Override public boolean isFullCube(IBlockState state) { return false; }

    @Override public IBlockState getActualState(IBlockState state, IBlockAccess world, BlockPos pos) {
        for (EnumFacing side : EnumFacing.values()) {
            Block b = world.getBlockState(pos.offset(side)).getBlock();
            state = state.withProperty(LINKS[side.getIndex()],
                    b == this || b == DustToStars.BOILER || b == DustToStars.CONTROLLER || b instanceof SteamMachine);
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
        int sent = SteamRoute.send(source, Math.min(200, steam.getFluidAmount()),
            p -> world.isBlockLoaded(p) && world.getBlockState(p).getBlock() == DustToStars.PIPE,
            (p, amount) -> {
                if (!world.isBlockLoaded(p) || world.getBlockState(p).getBlock() != DustToStars.CONTROLLER) return 0;
                TileEntity tile = world.getTileEntity(p);
                if (!(tile instanceof SteamTank.TankTile)) return 0;
                return ((SteamTank.TankTile) tile).tank.fill(steam.drain(amount, false), true);
            });
        if (sent > 0) steam.drain(sent, true);
    }

    // A working machine requests steam from the same pipe graph used to fill tanks.
    static int draw(World world, BlockPos machine, int requested) {
        return SteamRoute.send(machine, requested,
            p -> world.isBlockLoaded(p) && world.getBlockState(p).getBlock() == DustToStars.PIPE,
            (p, amount) -> {
                if (!world.isBlockLoaded(p)) return 0;
                Block b = world.getBlockState(p).getBlock();
                if (b != DustToStars.CONTROLLER && b != DustToStars.BOILER) return 0;
                TileEntity tile = world.getTileEntity(p);
                FluidTank source;
                if (tile instanceof SteamTank.TankTile) source = ((SteamTank.TankTile) tile).tank;
                else if (tile instanceof PrimitiveSteamBoiler.BoilerTile) source = ((PrimitiveSteamBoiler.BoilerTile) tile).steam;
                else return 0;
                net.minecraftforge.fluids.FluidStack taken = source.drain(amount, true);
                return taken == null ? 0 : taken.amount;
            });
    }
}
