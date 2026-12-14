package dusttostars;

import static dusttostars.DustToStars.*;

import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.registries.RegistryObject;

final class OilField extends BlockEntity {
    static final RegistryObject<Block> deposit = BLOCKS.register("oil_deposit", Deposit::new);
    static final RegistryObject<BlockEntityType<OilField>> type =
            SteamWorks.entities.register(
                    "oil_deposit",
                    () -> BlockEntityType.Builder.of(OilField::new, deposit.get()).build(null));

    static void register() {
        for (String name : new String[] {"oil_detector", "oil_reserve_sensor"})
            catalog.put(name, ITEMS.register(name, () -> new Sensor(name.endsWith("sensor"))));
    }

    static final class Deposit extends BaseEntityBlock {
        Deposit() {
            super(Properties.copy(Blocks.BEDROCK).noLootTable().pushReaction(PushReaction.BLOCK));
        }

        @Override
        public RenderShape getRenderShape(BlockState s) {
            return RenderShape.MODEL;
        }

        @Override
        public BlockEntity newBlockEntity(BlockPos p, BlockState s) {
            return new OilField(p, s);
        }
    }

    int remaining = 1000000;

    OilField(BlockPos p, BlockState s) {
        super(type.get(), p, s);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("Oil", remaining);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        remaining = Math.max(0, Math.min(1000000, tag.getInt("Oil")));
    }

    boolean debit() {
        if (remaining < 500 || isRemoved()) return false;
        remaining -= 500;
        setChanged();
        return true;
    }

    // Inspect the block entity index of already loaded chunks. No vertical block scans.
    static OilField find(ServerLevel world, BlockPos origin, int radius) {
        long best = (long) radius * radius;
        OilField found = null;
        for (int x = (origin.getX() - radius) >> 4; x <= (origin.getX() + radius) >> 4; x++)
            for (int z = (origin.getZ() - radius) >> 4; z <= (origin.getZ() + radius) >> 4; z++) {
                var chunk = world.getChunkSource().getChunkNow(x, z);
                if (chunk == null) continue;
                for (BlockPos p : chunk.getBlockEntitiesPos()) {
                    long dx = p.getX() - origin.getX(),
                            dz = p.getZ() - origin.getZ(),
                            distance = dx * dx + dz * dz;
                    if (distance > best
                            || p.getY() >= origin.getY()
                            || !chunk.getBlockState(p).is(deposit.get())) continue;
                    if (chunk.getBlockEntity(p) instanceof OilField f && f.remaining >= 500) {
                        found = f;
                        best = distance;
                    }
                }
            }
        return found;
    }

    static final class Sensor extends Item {
        final boolean precise;

        Sensor(boolean precise) {
            super(new Properties().stacksTo(1));
            this.precise = precise;
        }

        @Override
        public InteractionResultHolder<ItemStack> use(
                Level level, Player player, InteractionHand hand) {
            if (level instanceof ServerLevel server) {
                var pos = player.blockPosition();
                OilField field = find(server, pos, 64);
                String message = "No oil signal within 64 blocks of loaded terrain.";
                if (field != null) {
                    var p = field.getBlockPos();
                    int x = p.getX() - pos.getX(), z = p.getZ() - pos.getZ();
                    String direction =
                            (z < 0 ? "N" : z > 0 ? "S" : "") + (x < 0 ? "W" : x > 0 ? "E" : "");
                    message =
                            (x == 0 && z == 0
                                            ? "Drill here"
                                            : direction
                                                    + " "
                                                    + Math.round(Math.hypot(x, z))
                                                    + " blocks")
                                    + (precise
                                            ? "  X "
                                                    + p.getX()
                                                    + "  Z "
                                                    + p.getZ()
                                                    + "  Depth "
                                                    + (pos.getY() - p.getY())
                                            : "")
                                    + "  |  "
                                    + field.remaining
                                    + " mB";
                }
                player.displayClientMessage(Component.literal(message), false);
                player.getCooldowns().addCooldown(this, 60);
            }
            return InteractionResultHolder.sidedSuccess(
                    player.getItemInHand(hand), level.isClientSide);
        }
    }
}
