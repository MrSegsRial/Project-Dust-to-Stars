package dusttostars;

import net.minecraft.core.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;

class LineBlock extends Block {
    static final BooleanProperty[] ARMS = {
        BlockStateProperties.DOWN,
        BlockStateProperties.UP,
        BlockStateProperties.NORTH,
        BlockStateProperties.SOUTH,
        BlockStateProperties.WEST,
        BlockStateProperties.EAST
    };
    static final Direction[] DIR = Direction.values();
    private static final VoxelShape[] SHAPES = new VoxelShape[64];

    static {
        VoxelShape[] arms = {
            box(5, 0, 5, 11, 5, 11),
            box(5, 11, 5, 11, 16, 11),
            box(5, 5, 0, 11, 11, 5),
            box(5, 5, 11, 11, 11, 16),
            box(0, 5, 5, 5, 11, 11),
            box(11, 5, 5, 16, 11, 11)
        };
        for (int i = 0; i < 64; i++) {
            VoxelShape s = box(4, 4, 4, 12, 12, 12);
            for (int j = 0; j < 6; j++) if ((i & (1 << j)) != 0) s = Shapes.or(s, arms[j]);
            SHAPES[i] = s;
        }
    }

    final boolean fluid;

    LineBlock(boolean fluid) {
        super(Properties.of().strength(1.5f).noOcclusion().sound(SoundType.METAL));
        this.fluid = fluid;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(ARMS);
    }

    @Override
    public VoxelShape getShape(
            BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        int i = 0;
        for (int j = 0; j < 6; j++) if (state.getValue(ARMS[j])) i |= 1 << j;
        return SHAPES[i];
    }

    boolean connects(BlockState state) {
        Block b = state.getBlock();
        if (b == this) return true;
        if (fluid) return b instanceof Valve || b instanceof SteamBlock u && u.kind.fluid();
        return state.hasBlockEntity() || SteamRoutes.wall(b);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState();
        Level level = context.getLevel();
        for (Direction d : DIR) {
            BlockPos p = context.getClickedPos().relative(d);
            state =
                    state.setValue(
                            ARMS[d.ordinal()],
                            level.hasChunkAt(p) && connects(level.getBlockState(p)));
        }
        return state;
    }

    @Override
    public BlockState updateShape(
            BlockState state,
            Direction d,
            BlockState neighbor,
            LevelAccessor level,
            BlockPos p,
            BlockPos q) {
        boolean next = connects(neighbor);
        if (!(this instanceof Cable)
                && next != state.getValue(ARMS[d.ordinal()])
                && level instanceof Level w) SteamRoutes.changed(w, p);
        return state.setValue(ARMS[d.ordinal()], next);
    }

    @Override
    public void onPlace(BlockState s, Level l, BlockPos p, BlockState old, boolean moving) {
        if (!old.is(this)) changed(l, p);
    }

    @Override
    public void onRemove(BlockState s, Level l, BlockPos p, BlockState next, boolean moving) {
        if (!next.is(this)) changed(l, p);
    }

    static final class Steel extends LineBlock {
        Steel() {
            super(false);
        }

        @Override
        boolean connects(BlockState s) {
            return s.getBlock() instanceof Steel
                    || s.getBlock() instanceof SteamBlock b && b.kind.steel();
        }
    }

    static final class Data extends LineBlock {
        Data() {
            super(false);
        }

        @Override
        boolean connects(BlockState s) {
            return s.getBlock() instanceof Data
                    || s.getBlock() instanceof SteamBlock b
                            && (b.kind.quarry()
                                    || b.kind == SteamWorks.Kind.HOST
                                    || b.kind == SteamWorks.Kind.SERVER
                                    || b.kind == SteamWorks.Kind.LAB);
        }
    }

    static final class Cable extends LineBlock implements PowerGrid.Cable {
        final long rating;

        Cable(long watts) {
            super(false);
            rating = watts;
        }

        public long watts() {
            return rating;
        }

        public int tier() {
            return 1;
        }

        @Override
        boolean connects(BlockState s) {
            return s.getBlock() instanceof Cable
                    || s.getBlock() instanceof SteamBlock b && b.kind.electric();
        }

        @Override
        public void appendHoverText(
                net.minecraft.world.item.ItemStack stack,
                BlockGetter level,
                java.util.List<net.minecraft.network.chat.Component> lines,
                net.minecraft.world.item.TooltipFlag flag) {
            lines.add(
                    net.minecraft.network.chat.Component.literal(rating + " W shared per segment"));
        }
    }

    private void changed(Level level, BlockPos pos) {
        if (level.isClientSide) return;
        if (this instanceof Cable) PowerGrid.grid(level).changed(pos);
        else SteamRoutes.changed(level, pos);
    }

    static final class Valve extends Block {
        static final BooleanProperty OPEN = BlockStateProperties.OPEN;

        Valve() {
            super(Properties.copy(Blocks.IRON_BLOCK));
            registerDefaultState(defaultBlockState().setValue(OPEN, true));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
            b.add(OPEN);
        }

        @Override
        public InteractionResult use(
                BlockState s,
                Level l,
                BlockPos p,
                Player player,
                InteractionHand hand,
                BlockHitResult hit) {
            if (!l.isClientSide) {
                l.setBlockAndUpdate(p, s.cycle(OPEN));
                SteamRoutes.changed(l, p);
            }
            return InteractionResult.sidedSuccess(l.isClientSide);
        }

        @Override
        public void onPlace(BlockState s, Level l, BlockPos p, BlockState old, boolean moving) {
            SteamRoutes.changed(l, p);
        }

        @Override
        public void onRemove(BlockState s, Level l, BlockPos p, BlockState next, boolean moving) {
            SteamRoutes.changed(l, p);
        }
    }
}
