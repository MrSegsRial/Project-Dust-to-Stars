package dusttostars;

import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.items.*;

import java.util.*;

final class Quarry {
    int cursor;
    BlockState target;
    List<ItemStack> drops;

    static BlockPos cell(BlockPos origin, Direction back, int width, int index) {
        int row = index / width % width, col = index % width;
        return origin.below(1 + index / (width * width))
                .relative(back, row + 1)
                .relative(
                        back.getCounterClockWise(),
                        (row % 2 == 0 ? col : width - 1 - col) - width / 2);
    }

    void save(CompoundTag n) {
        n.putInt("Cursor", cursor);
        if (target != null) n.put("Target", NbtUtils.writeBlockState(target));
        if (drops != null) {
            ListTag list = new ListTag();
            for (var stack : drops) list.add(stack.save(new CompoundTag()));
            n.put("Plan", list);
        }
    }

    void load(CompoundTag n) {
        cursor = Math.max(0, n.getInt("Cursor"));
        target =
                n.contains("Target")
                        ? NbtUtils.readBlockState(
                                net.minecraft.core.registries.BuiltInRegistries.BLOCK.asLookup(),
                                n.getCompound("Target"))
                        : null;
        drops = null;
        if (n.contains("Plan")) {
            drops = new ArrayList<>();
            for (Tag t : n.getList("Plan", Tag.TAG_COMPOUND))
                drops.add(ItemStack.of((CompoundTag) t));
        }
    }

    boolean connected(SteamUnit u, ServerLevel w) {
        for (var port : SteamRoutes.ports(u)) {
            SteamUnit host = SteamRoutes.unit(w, port.pos());
            if (host != null
                    && host.kind == SteamWorks.Kind.HOST
                    && host.online >= w.getGameTime() - 1
                    && Fabrication.equipped(host)) return true;
        }
        return false;
    }

    void advance(SteamUnit u) {
        cursor++;
        u.cycle.progress = 0;
        target = null;
        drops = null;
    }

    int tick(SteamUnit u, ServerLevel w) {
        int start = cursor;
        int status = mine(u, w);
        if (cursor != start) u.setChanged();
        return status;
    }

    private int mine(SteamUnit u, ServerLevel w) {
        int width = u.kind.width(),
                limit =
                        width
                                * width
                                * Math.min(64, u.getBlockPos().getY() - w.getMinBuildHeight());
        if (cursor >= limit) return 16;
        if (!connected(u, w)) return 12;
        boolean room = false;
        for (int i = 0; i < 20; i++)
            if (u.stack(i).isEmpty() || u.stack(i).getCount() < u.stack(i).getMaxStackSize()) {
                room = true;
                break;
            }
        if (!room) return 3;
        for (int i = 0; i < 32 && cursor < limit; i++) {
            BlockPos p = cell(u.getBlockPos(), u.face().getOpposite(), width, cursor);
            if (!w.hasChunksAt(p.offset(-1, 0, -1), p.offset(1, 0, 1))) return 13;
            BlockState state = w.getBlockState(p);
            if (state.isAir()
                    || !state.getFluidState().isEmpty()
                    || state.hasBlockEntity()
                    || state.getBlock() instanceof LineBlock
                    || state.getDestroySpeed(w, p) < 0
                    || !w.getWorldBorder().isWithinBounds(p)) {
                advance(u);
                continue;
            }
            if (target != state) {
                target = state;
                drops = null;
                u.cycle.progress = 0;
                u.setChanged();
            }
            if (u.cycle.progress < u.kind.interval()) {
                if (!u.charged()) return 10;
                u.power.energy -= u.power.limit;
                u.setChanged();
                if (++u.cycle.progress < u.kind.interval()) return 1;
            }
            var actor = FakePlayerFactory.getMinecraft(w);
            if (MinecraftForge.EVENT_BUS.post(new BlockEvent.BreakEvent(w, p, state, actor))) {
                advance(u);
                return 15;
            }
            if (drops == null) {
                drops =
                        Block.getDrops(
                                state, w, p, null, actor, new ItemStack(Items.DIAMOND_PICKAXE));
                u.setChanged();
            }
            // Plan the complete inventory before changing the world. A blocked roll survives
            // reload.
            ItemStackHandler plan = new ItemStackHandler(20);
            for (int j = 0; j < 20; j++) plan.setStackInSlot(j, u.stack(j).copy());
            for (ItemStack stack : drops)
                if (!ItemHandlerHelper.insertItemStacked(plan, stack.copy(), false).isEmpty())
                    return 3;
            if (w.getBlockState(p) != state || !w.removeBlock(p, false)) return 14;
            for (int j = 0; j < 20; j++)
                if (!ItemStack.matches(u.stack(j), plan.getStackInSlot(j)))
                    u.slots.setStackInSlot(j, plan.getStackInSlot(j));
            advance(u);
            return 1;
        }
        return cursor >= limit ? 16 : 15;
    }
}
