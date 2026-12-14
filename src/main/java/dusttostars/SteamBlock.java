package dusttostars;

import static dusttostars.SteamWorks.Kind.*;

import net.minecraft.core.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
import net.minecraftforge.network.NetworkHooks;

final class SteamBlock extends BaseEntityBlock {
    static final DirectionProperty FACE = BlockStateProperties.FACING;
    static final BooleanProperty LIT = BlockStateProperties.LIT;
    final SteamWorks.Kind kind;

    SteamBlock(SteamWorks.Kind k) {
        super(Properties.copy(Blocks.IRON_BLOCK).noOcclusion().pushReaction(PushReaction.BLOCK));
        kind = k;
        registerDefaultState(
                defaultBlockState().setValue(FACE, Direction.NORTH).setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FACE, LIT);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        Direction face = c.getHorizontalDirection().getOpposite();
        if (kind == BELT) face = face.getOpposite();
        if (kind.endpoint() || kind == IN || kind == OUT) {
            face = c.getClickedFace().getOpposite();
            BlockPos support = c.getClickedPos().relative(face);
            if (c.getLevel().hasChunkAt(support)
                    && c.getLevel().getBlockState(support).getBlock() instanceof LineBlock)
                face = face.getOpposite();
        }
        return defaultBlockState().setValue(FACE, face);
    }

    @Override
    public BlockState rotate(BlockState s, Rotation r) {
        return s.setValue(FACE, r.rotate(s.getValue(FACE)));
    }

    @Override
    public RenderShape getRenderShape(BlockState s) {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(BlockState s, BlockGetter g, BlockPos p, CollisionContext ctx) {
        if (kind == BELT) return box(0, 0, 0, 16, 6, 16);
        if (kind.endpoint())
            return switch (s.getValue(FACE).getAxis()) {
                case X -> box(0, 3, 3, 16, 13, 13);
                case Y -> box(3, 0, 3, 13, 16, 13);
                case Z -> box(3, 3, 0, 13, 13, 16);
            };
        return Shapes.block();
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos p, BlockState s) {
        return new SteamUnit(p, s);
    }

    @Override
    public void onPlace(BlockState s, Level l, BlockPos p, BlockState old, boolean moving) {
        if (!old.is(this)) {
            SteamRoutes.changed(l, p);
            if (kind.electric() && !l.isClientSide) PowerGrid.grid(l).changed(p);
            if (!l.isClientSide && !kind.passive()) l.scheduleTick(p, this, 1);
        }
    }

    @Override
    public void onRemove(BlockState s, Level l, BlockPos p, BlockState next, boolean moving) {
        if (!next.is(this)) {
            SteamRoutes.changed(l, p);
            if (kind.electric() && !l.isClientSide) PowerGrid.grid(l).changed(p);
            if (!l.isClientSide && l.getBlockEntity(p) instanceof SteamUnit u) u.drop();
        }
        super.onRemove(s, l, p, next, moving);
    }

    @Override
    public void setPlacedBy(
            Level w,
            BlockPos p,
            BlockState state,
            net.minecraft.world.entity.LivingEntity owner,
            ItemStack stack) {
        if (!w.isClientSide
                && owner instanceof Player player
                && w.getBlockEntity(p) instanceof SteamUnit unit) {
            unit.survival = !player.isCreative();
            unit.operate(player);
            unit.setChanged();
        }
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos p, RandomSource random) {
        if (level.getBlockEntity(p) instanceof SteamUnit u) u.work();
    }

    @Override
    public InteractionResult use(
            BlockState state,
            Level level,
            BlockPos p,
            Player player,
            InteractionHand hand,
            BlockHitResult hit) {
        if (kind == EXTRACT
                || kind == INSERT
                || kind == PUMP
                || kind == BELT
                || kind == IN
                || kind == OUT) return InteractionResult.PASS;
        if (player.isShiftKeyDown() && player.getItemInHand(hand).getItem() instanceof BlockItem)
            return InteractionResult.PASS;
        if (!level.isClientSide
                && player instanceof ServerPlayer user
                && level.getBlockEntity(p) instanceof SteamUnit u) {
            u.operate(user);
            ItemStack stack = player.getItemInHand(hand);
            if (kind.water() && stack.is(Items.WATER_BUCKET)) {
                if (u.fillWater(1000, true) == 1000) {
                    u.fillWater(1000, false);
                    if (!player.getAbilities().instabuild)
                        player.setItemInHand(hand, new ItemStack(Items.BUCKET));
                    level.playSound(
                            null, p, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, .65f, 1);
                }
            } else if (kind == BOILER && player.isShiftKeyDown() && stack.isEmpty()) {
                u.removeSteam(1000);
                u.vent();
            } else NetworkHooks.openScreen(user, u, p);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
