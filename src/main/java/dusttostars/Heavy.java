package dusttostars;

import net.minecraft.block.*;
import net.minecraft.block.material.*;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.*;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.*;
import net.minecraft.item.*;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.*;

import java.util.*;

/** Offsets are relative to the front controller. Only the controller has a tile. */
final class Heavy extends Plant.Machine {
    static final PropertyBool FORMED = PropertyBool.create("formed");
    final List<Cell> cells = new ArrayList<>();
    final boolean manual;

    boolean vessels() {
        return id.equals(Petroleum.REFINERY)
                || id.equals(Petroleum.MIXER)
                || id.equals("chemical_processor");
    }

    Heavy(String name, int width, int height, int depth) {
        super(name);
        manual = name.equals("pebf_01");
        setDefaultState(getDefaultState().withProperty(FORMED, false));
        for (int x = 0; x < width; x++)
            for (int y = 0; y < height; y++)
                for (int z = 0; z < depth; z++) {
                    int dx = x - (manual ? 1 : 0);
                    if (dx != 0 || y != 0 || z != 0)
                        cells.add(new Cell(this, dx, y, z, name + "_part_" + x + y + z));
                }
    }

    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACING, ACTIVE, FORMED);
    }

    public int getMetaFromState(IBlockState s) {
        return super.getMetaFromState(s) | (s.getValue(FORMED) ? 8 : 0);
    }

    public IBlockState getStateFromMeta(int m) {
        return super.getStateFromMeta(m).withProperty(FORMED, (m & 8) != 0);
    }

    public boolean isOpaqueCube(IBlockState s) {
        return false;
    }

    public boolean isFullCube(IBlockState s) {
        return false;
    }

    public EnumPushReaction getPushReaction(IBlockState s) {
        return EnumPushReaction.BLOCK;
    }

    public boolean rotateBlock(World w, BlockPos p, EnumFacing axis) {
        return false;
    }

    @Override
    public void addCollisionBoxToList(
            IBlockState s,
            World w,
            BlockPos p,
            AxisAlignedBB mask,
            List<AxisAlignedBB> hits,
            net.minecraft.entity.Entity entity,
            boolean actual) {
        if (!id.equals("oil_extractor") || !s.getValue(FORMED)) {
            super.addCollisionBoxToList(s, w, p, mask, hits, entity, actual);
            return;
        }
        addCollisionBoxToList(p, mask, hits, new AxisAlignedBB(0, 0, 0, 1, .3125, 1));
        EnumFacing f = s.getValue(FACING);
        switch (f) {
            case NORTH:
                addCollisionBoxToList(
                        p, mask, hits, new AxisAlignedBB(0, .3125, .0625, 1, .875, .875));
                break;
            case SOUTH:
                addCollisionBoxToList(
                        p, mask, hits, new AxisAlignedBB(0, .3125, .125, 1, .875, .9375));
                break;
            case EAST:
                addCollisionBoxToList(
                        p, mask, hits, new AxisAlignedBB(.125, .3125, 0, .9375, .875, 1));
                break;
            default:
                addCollisionBoxToList(
                        p, mask, hits, new AxisAlignedBB(.0625, .3125, 0, .875, .875, 1));
        }
        addCollisionBoxToList(
                p,
                mask,
                hits,
                f.getAxis() == EnumFacing.Axis.Z
                        ? new AxisAlignedBB(0, .875, .25, 1, 1, .75)
                        : new AxisAlignedBB(.25, .875, 0, .75, 1, 1));
    }

    static class Placement extends ItemBlock {
        Placement(Heavy b) {
            super(b);
        }

        @Override
        public boolean placeBlockAt(
                ItemStack stack,
                EntityPlayer player,
                World w,
                BlockPos p,
                EnumFacing face,
                float x,
                float y,
                float z,
                IBlockState state) {
            Heavy b = (Heavy) getBlock();
            if (!b.manual)
                for (Cell c : b.cells) {
                    BlockPos q = c.at(p, state.getValue(FACING), 1);
                    if (q.getY() >= w.getHeight()
                            || !w.isBlockLoaded(q)
                            || w.getBlockState(q).getBlock() != Blocks.AIR
                            || !w.getWorldBorder().contains(q)
                            || !player.canPlayerEdit(q, face, stack)
                            || !w.isBlockModifiable(player, q)
                            || !w.checkNoEntityCollision(new AxisAlignedBB(q))) return false;
                }
            return super.placeBlockAt(stack, player, w, p, face, x, y, z, state);
        }
    }

    @Override
    public void onBlockPlacedBy(
            World w, BlockPos p, IBlockState state, EntityLivingBase user, ItemStack stack) {
        super.onBlockPlacedBy(w, p, state, user, stack);
        if (w.isRemote) return;
        TileEntity tile = w.getTileEntity(p);
        if (tile instanceof Plant) {
            Plant t = (Plant) tile;
            t.expanded = true;
            t.markDirty();
            check(t);
            t.wake();
        }
    }

    boolean check(Plant t) {
        if (id.equals("oil_extractor") && !t.expanded) return true; // legacy well
        World w = t.getWorld();
        BlockPos p = t.getPos();
        long stamp = FactoryWorld.revision(w, p);
        if (t.stamp == stamp) return t.complete;
        t.stamp = stamp;
        t.complete = false;
        IBlockState s = w.getBlockState(p);
        if (s.getBlock() != this) return false;
        EnumFacing f = s.getValue(FACING);
        boolean formed = s.getValue(FORMED);
        for (Cell c : cells) {
            BlockPos q = c.at(p, f, 1);
            if (!w.isBlockLoaded(q)) return false;
            IBlockState a = w.getBlockState(q);
            if (formed
                    ? a.getBlock() != c || a.getValue(FACING) != f
                    : a.getBlock() != (manual ? Factory.REINFORCED : Blocks.AIR)) {
                if (formed) release(w, p, s);
                return false;
            }
        }
        if (!formed) {
            for (Cell c : cells) {
                BlockPos q = c.at(p, f, 1);
                if (!w.setBlockState(
                        q,
                        c.getDefaultState().withProperty(FACING, f).withProperty(ACTIVE, false),
                        2)) {
                    release(w, p, s);
                    return false;
                }
            }
            w.setBlockState(p, s.withProperty(FORMED, true), 2);
        }
        lights(w, p, s, s.getValue(ACTIVE));
        t.stamp = FactoryWorld.revision(w, p);
        return t.complete = true;
    }

    void release(World w, BlockPos p, IBlockState s) {
        if (w.isRemote) return;
        EnumFacing f = s.getValue(FACING);
        if (w.getBlockState(p).getBlock() == this) {
            w.setBlockState(p, s.withProperty(FORMED, false).withProperty(ACTIVE, false), 2);
            TileEntity tile = w.getTileEntity(p);
            if (tile instanceof Plant) {
                Plant t = (Plant) tile;
                t.complete = false;
                t.stamp = Long.MIN_VALUE;
                t.active(false);
                t.wake();
            }
        }
        for (Cell c : cells) {
            BlockPos q = c.at(p, f, 1);
            if (!w.isBlockLoaded(q)) {
                Dismantling.get(w).defer(q, c.getRegistryName() + "/" + f);
                continue;
            }
            IBlockState a = w.getBlockState(q);
            if (a.getBlock() == c && a.getValue(FACING) == f)
                w.setBlockState(q, (manual ? Factory.REINFORCED : Blocks.AIR).getDefaultState(), 2);
        }
    }

    public void breakBlock(World w, BlockPos p, IBlockState s) {
        if (s.getValue(FORMED)) release(w, p, s);
        super.breakBlock(w, p, s);
    }

    void lights(World w, BlockPos p, IBlockState s, boolean on) {
        EnumFacing f = s.getValue(FACING);
        for (Cell c : cells) {
            if (manual && c.z != 0) continue;
            if (id.equals(Fabrication.TANK)) continue;
            // Only the front indicator strip varies on the static vessel meshes.
            if (vessels() && !c.indicator()) continue;
            BlockPos q = c.at(p, f, 1);
            if (!w.isBlockLoaded(q)) continue;
            IBlockState a = w.getBlockState(q);
            if (a.getBlock() == c && a.getValue(FACING) == f && a.getValue(ACTIVE) != on)
                w.setBlockState(q, a.withProperty(ACTIVE, on), 2);
        }
    }

    void level(World w, BlockPos p, int level) {
        EnumFacing f = w.getBlockState(p).getValue(FACING);
        for (Cell c : cells)
            if (c.x == 1 && c.z == 0 && c.y > 0) {
                BlockPos q = c.at(p, f, 1);
                if (!w.isBlockLoaded(q)) continue;
                IBlockState state = w.getBlockState(q);
                if (state.getBlock() == c && state.getValue(ACTIVE) != (c.y <= level))
                    w.setBlockState(q, state.withProperty(ACTIVE, c.y <= level), 2);
            }
    }

    static final class Cell extends BlockHorizontal {
        final Heavy owner;
        final int x, y, z;

        Cell(Heavy owner, int x, int y, int z, String name) {
            super(Material.IRON);
            this.owner = owner;
            this.x = x;
            this.y = y;
            this.z = z;
            setRegistryName(DustToStars.ID, name);
            setTranslationKey(owner.getTranslationKey().substring(5));
            setHardness(owner.manual ? 5 : 4);
        }

        boolean indicator() {
            if (z != 0) return false;
            if (owner.id.equals(Petroleum.REFINERY)) return y == 3;
            if (owner.id.equals(Petroleum.MIXER)) return y == 2;
            return y == 1 && x < 2 || y == 2 && x > 0;
        }

        @Override
        @net.minecraftforge.fml.relauncher.SideOnly(net.minecraftforge.fml.relauncher.Side.CLIENT)
        public BlockRenderLayer getRenderLayer() {
            return (owner.vessels()
                                    || owner.id.equals(Petroleum.TOWER)
                                    || owner.id.equals(Fabrication.GAS))
                            && y > 0
                    ? BlockRenderLayer.CUTOUT
                    : BlockRenderLayer.SOLID;
        }

        BlockPos at(BlockPos p, EnumFacing f, int sign) {
            return p.offset(f.rotateY(), sign * x).up(sign * y).offset(f, -sign * z);
        }

        protected BlockStateContainer createBlockState() {
            return new BlockStateContainer(this, FACING, ACTIVE);
        }

        public int getMetaFromState(IBlockState s) {
            return s.getValue(FACING).getHorizontalIndex() | (s.getValue(ACTIVE) ? 4 : 0);
        }

        public IBlockState getStateFromMeta(int m) {
            return getDefaultState()
                    .withProperty(FACING, EnumFacing.byHorizontalIndex(m & 3))
                    .withProperty(ACTIVE, (m & 4) != 0);
        }

        public boolean isOpaqueCube(IBlockState s) {
            return false;
        }

        public boolean isFullCube(IBlockState s) {
            return false;
        }

        public EnumPushReaction getPushReaction(IBlockState s) {
            return EnumPushReaction.BLOCK;
        }

        public boolean rotateBlock(World w, BlockPos p, EnumFacing axis) {
            return false;
        }

        public AxisAlignedBB getBoundingBox(IBlockState s, IBlockAccess w, BlockPos p) {
            if (owner.manual || owner.id.equals(Petroleum.BOILER)) return FULL_BLOCK_AABB;
            if (owner.id.equals("oil_extractor"))
                return s.getValue(FACING).getAxis() == EnumFacing.Axis.Z
                        ? new AxisAlignedBB(0, 0, .25, 1, 1, .75)
                        : new AxisAlignedBB(.25, 0, 0, .75, 1, 1);
            return new AxisAlignedBB(0, 0, 0, 1, y == 1 ? .9375 : 1, 1);
        }

        public Item getItemDropped(IBlockState s, Random rng, int fortune) {
            return owner.manual ? Item.getItemFromBlock(Factory.REINFORCED) : Items.AIR;
        }

        public ItemStack getItem(World w, BlockPos p, IBlockState s) {
            return new ItemStack(owner.manual ? Factory.REINFORCED : owner);
        }

        public void breakBlock(World w, BlockPos q, IBlockState s) {
            BlockPos p = at(q, s.getValue(FACING), -1);
            if (!w.isRemote && w.isBlockLoaded(p)) {
                IBlockState root = w.getBlockState(p);
                if (root.getBlock() == owner
                        && root.getValue(FORMED)
                        && root.getValue(FACING) == s.getValue(FACING)) owner.release(w, p, root);
            }
            super.breakBlock(w, q, s);
        }

        public boolean onBlockActivated(
                World w,
                BlockPos q,
                IBlockState s,
                EntityPlayer player,
                EnumHand hand,
                EnumFacing side,
                float x,
                float y,
                float z) {
            BlockPos p = at(q, s.getValue(FACING), -1);
            if (!w.isBlockLoaded(p)) return false;
            IBlockState root = w.getBlockState(p);
            if (root.getBlock() == owner
                    && root.getValue(FORMED)
                    && root.getValue(FACING) == s.getValue(FACING))
                return owner.onBlockActivated(w, p, root, player, hand, side, x, y, z);
            if (!w.isRemote)
                w.setBlockState(
                        q, (owner.manual ? Factory.REINFORCED : Blocks.AIR).getDefaultState(), 3);
            return true;
        }
    }
}
