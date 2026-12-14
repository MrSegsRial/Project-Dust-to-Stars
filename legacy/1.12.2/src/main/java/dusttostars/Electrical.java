package dusttostars;

import net.minecraft.block.*;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.*;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.common.registry.GameRegistry;

import java.util.*;

class Electrical extends BlockHorizontal implements PowerGrid.Connector {
    static final net.minecraft.block.properties.PropertyBool ACTIVE =
            net.minecraft.block.properties.PropertyBool.create("active");
    static final String[] names = {
        "primitive_steam_turbine",
        "primitive_cable",
        "basic_energy_storage",
        "electric_furnace",
        "electric_crusher",
        "primitive_computer",
        "primitive_server",
        "primitive_data_cable",
        "central_research_station"
    };
    static Electrical computer, server, station;
    static Block dataCable;

    boolean host() {
        return this == computer || this == server;
    }

    static Electrical crusher;
    static long crushJ = 960, crushW = 160;
    static int crushTicks = 40;
    static final int TIER = 1;
    static long generation = 200,
            consumption = 160,
            cableRate = 400,
            storageRate = 400,
            storageJ = 60000,
            turbineJ = 2000,
            furnaceJ = 960;
    static int steamRate = 100, tank = 2000, ticks = 60;

    static final net.minecraft.block.properties.PropertyInteger CHARGE =
            net.minecraft.block.properties.PropertyInteger.create("charge", 0, 3);

    static final class Battery extends Electrical {
        Battery() {
            this(names[2]);
        }

        Battery(String name) {
            super(name, PowerGrid.Role.STORAGE);
        }

        @Override
        protected BlockStateContainer createBlockState() {
            return new BlockStateContainer(this, FACING, CHARGE);
        }

        @Override
        public int getMetaFromState(IBlockState s) {
            return s.getValue(FACING).getHorizontalIndex() | (s.getValue(CHARGE) << 2);
        }

        @Override
        public IBlockState getStateFromMeta(int meta) {
            return getDefaultState()
                    .withProperty(FACING, EnumFacing.byHorizontalIndex(meta & 3))
                    .withProperty(CHARGE, (meta >> 2) & 3);
        }
    }

    static final class Line extends BronzePipe implements PowerGrid.Cable {
        Line() {
            super(names[1]);
        }

        public int tier() {
            return TIER;
        }

        public long watts() {
            return cableRate;
        }
    }

    static void register(List<Block> blocks) {
        blocks.add(new Electrical(names[0], PowerGrid.Role.SOURCE));
        blocks.add(new Line());
        blocks.add(new Battery());
        blocks.add(new Electrical(names[3], PowerGrid.Role.LOAD));
        blocks.add(computer = new Electrical(names[5], PowerGrid.Role.LOAD));
        blocks.add(server = new Electrical(names[6], PowerGrid.Role.LOAD));
        blocks.add(dataCable = new BronzePipe(names[7]));
        blocks.add(station = new Electrical(names[8], PowerGrid.Role.LOAD));
        blocks.add(crusher = new Electrical(names[4], PowerGrid.Role.LOAD));
    }

    static void tiles() {
        GameRegistry.registerTileEntity(
                ResearchTile.class,
                new ResourceLocation(DustToStars.ID, "central_research_station"));
        GameRegistry.registerTileEntity(
                ComputerTile.class, new ResourceLocation(DustToStars.ID, "computer"));
        GameRegistry.registerTileEntity(
                ElectricTile.class, new ResourceLocation(DustToStars.ID, "electrical"));
    }

    static long read(Configuration c, String key, long defaultValue, long max) {
        net.minecraftforge.common.config.Property prop =
                c.get("electricity", key, Long.toString(defaultValue));
        long v;
        try {
            v = Long.parseLong(prop.getString());
        } catch (NumberFormatException e) {
            v = defaultValue;
        }
        v = Math.min(max, Math.max(1, v));
        prop.set(Long.toString(v));
        return v;
    }

    static void configure(Configuration c) {
        long max = Long.MAX_VALUE / PowerGrid.HZ;
        crushW = read(c, "crusherWatts", 160, max);
        crushJ =
                Math.max(1 + (crushW - 1) / PowerGrid.HZ, read(c, "crusherBufferJoules", 960, max));
        crushTicks =
                c.getInt(
                        "crusherTicks",
                        "electricity",
                        40,
                        1,
                        Integer.MAX_VALUE,
                        "Ticks per crushing job");
        generation = read(c, "turbineWatts", 200, max);
        consumption = read(c, "furnaceWatts", 160, max);
        cableRate = read(c, "cableWatts", 400, max);
        storageRate = read(c, "storageWatts", 400, max);
        storageJ = read(c, "storageJoules", 60000, max);
        turbineJ = read(c, "turbineBufferJoules", 2000, max);
        furnaceJ = read(c, "furnaceBufferJoules", 960, max);
        tank =
                c.getInt(
                        "steamCapacityMB",
                        "electricity",
                        2000,
                        1,
                        Integer.MAX_VALUE,
                        "Turbine steam capacity");
        steamRate =
                c.getInt(
                        "steamMBPerSecond",
                        "electricity",
                        100,
                        1,
                        tank,
                        "Steam used at rated output");
        ticks =
                c.getInt(
                        "smeltTicks",
                        "electricity",
                        60,
                        1,
                        Integer.MAX_VALUE,
                        "Ticks per furnace job");
        // Smaller buffers cannot hold one tick. Raise only the invalid capacities.
        turbineJ = Math.max(turbineJ, 1 + (generation - 1) / PowerGrid.HZ);
        furnaceJ = Math.max(furnaceJ, 1 + (consumption - 1) / PowerGrid.HZ);
        c.get("electricity", "turbineBufferJoules", "2000").set(Long.toString(turbineJ));
        c.get("electricity", "furnaceBufferJoules", "960").set(Long.toString(furnaceJ));
    }

    final PowerGrid.Role role;

    Electrical(String id, PowerGrid.Role role) {
        super(Material.IRON);
        this.role = role;
        setHardness(4);
        setCreativeTab(DustToStars.TAB);
        setRegistryName(DustToStars.ID, id);
        setTranslationKey(DustToStars.ID + "." + id);
        IBlockState front = blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH);
        setDefaultState(
                this instanceof Battery
                        ? front.withProperty(CHARGE, 0)
                        : front.withProperty(ACTIVE, false));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACING, ACTIVE);
    }

    @Override
    public int getMetaFromState(IBlockState s) {
        return s.getValue(FACING).getHorizontalIndex() | (s.getValue(ACTIVE) ? 4 : 0);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState()
                .withProperty(FACING, EnumFacing.byHorizontalIndex(meta & 3))
                .withProperty(ACTIVE, (meta & 4) != 0);
    }

    @Override
    public IBlockState getStateForPlacement(
            World w,
            BlockPos p,
            EnumFacing f,
            float x,
            float y,
            float z,
            int meta,
            EntityLivingBase user,
            EnumHand hand) {
        return getDefaultState().withProperty(FACING, user.getHorizontalFacing().getOpposite());
    }

    @Override
    public void onBlockPlacedBy(
            World w,
            BlockPos p,
            IBlockState state,
            EntityLivingBase user,
            net.minecraft.item.ItemStack stack) {
        super.onBlockPlacedBy(w, p, state, user, stack);
        if (w.isRemote) return;
        TileEntity tile = w.getTileEntity(p);
        if (tile instanceof ElectricTile)
            ((ElectricTile) tile)
                    .placed(user instanceof EntityPlayer && ((EntityPlayer) user).isCreative());
    }

    @Override
    public boolean hasTileEntity(IBlockState s) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(World w, IBlockState s) {
        if (this == station) return new ResearchTile();
        return host() ? new ComputerTile() : new ElectricTile();
    }

    @Override
    public boolean onBlockActivated(
            World w,
            BlockPos p,
            IBlockState s,
            EntityPlayer user,
            EnumHand h,
            EnumFacing f,
            float x,
            float y,
            float z) {
        if (!w.isRemote)
            user.openGui(
                    DustToStars.instance,
                    this == station ? 8 : host() ? 7 : 5,
                    w,
                    p.getX(),
                    p.getY(),
                    p.getZ());
        return true;
    }

    @Override
    public void breakBlock(World w, BlockPos p, IBlockState s) {
        TileEntity tile = w.getTileEntity(p);
        if (!w.isRemote && tile instanceof ResearchTile) ((ResearchTile) tile).dropSamples();
        else if (!w.isRemote && tile instanceof ComputerTile) ((ComputerTile) tile).dropHardware();
        else if (!w.isRemote && tile instanceof ElectricTile)
            for (int i = 0; i < 2; i++)
                InventoryHelper.spawnItemStack(
                        w,
                        p.getX(),
                        p.getY(),
                        p.getZ(),
                        ((ElectricTile) tile).inventory.getStackInSlot(i));
        super.breakBlock(w, p, s);
    }
}
