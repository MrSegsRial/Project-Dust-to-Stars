package dusttostars;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mod.EventBusSubscriber(modid = DustToStars.ID)
public final class ManualAnvil {
    private record Metal(String name, TagKey<Item> ingots) {
        Metal(String name) {
            this(name, ItemTags.create(new ResourceLocation("forge", "ingots/" + name)));
        }
    }

    private static final List<Metal> METALS =
            List.of("copper", "gold", "iron", "lead", "tin", "bronze").stream()
                    .map(Metal::new)
                    .toList();
    private static final int[] INTERVAL = {14, 10, 6}, POINTS = {3, 4, 8};

    private static Metal metal(ItemStack stack) {
        for (Metal metal : METALS) if (stack.is(metal.ingots)) return metal;
        return null;
    }

    record Work(ItemStack ingot, int points, long last) {}

    static final class Jobs extends SavedData {
        final Map<Long, Work> orders = new HashMap<>();

        static Jobs load(CompoundTag root) {
            Jobs jobs = new Jobs();
            for (Tag element : root.getList("orders", Tag.TAG_COMPOUND)) {
                CompoundTag row = (CompoundTag) element;
                ItemStack ingot = ItemStack.of(row.getCompound("ingot"));
                if (!ingot.isEmpty())
                    jobs.orders.put(
                            row.getLong("pos"),
                            new Work(
                                    ingot.copyWithCount(1),
                                    row.getInt("points"),
                                    row.getLong("last")));
            }
            return jobs;
        }

        @Override
        public CompoundTag save(CompoundTag root) {
            ListTag list = new ListTag();
            orders.forEach(
                    (pos, work) -> {
                        CompoundTag row = new CompoundTag();
                        row.putLong("pos", pos);
                        row.put("ingot", work.ingot.save(new CompoundTag()));
                        row.putInt("points", work.points);
                        row.putLong("last", work.last);
                        list.add(row);
                    });
            root.put("orders", list);
            return root;
        }

        boolean insert(long pos, ItemStack stack, boolean creative) {
            if (metal(stack) == null || orders.containsKey(pos)) return false;
            orders.put(pos, new Work(stack.copyWithCount(1), 0, -100));
            if (!creative) stack.shrink(1);
            setDirty();
            return true;
        }

        ItemStack cancel(long pos) {
            Work work = orders.remove(pos);
            if (work == null) return ItemStack.EMPTY;
            setDirty();
            return work.ingot;
        }

        // null means no strike was accepted. Empty means work continues.
        ItemStack strike(long pos, int tier, long tick) {
            Work work = orders.get(pos);
            if (work == null || tick - work.last < INTERVAL[tier]) return null;
            Metal m = metal(work.ingot);
            if (m == null) return cancel(pos);
            int points = work.points + POINTS[tier];
            setDirty();
            if (points >= 24) {
                orders.remove(pos);
                return new ItemStack(DustToStars.item(m.name + "_plate"));
            }
            orders.put(pos, new Work(work.ingot, points, tick));
            return ItemStack.EMPTY;
        }
    }

    static Jobs jobs(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(Jobs::load, Jobs::new, "dusttostars_anvils");
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void insert(PlayerInteractEvent.RightClickBlock e) {
        if (!e.getEntity().isShiftKeyDown()
                || !e.getLevel().getBlockState(e.getPos()).is(BlockTags.ANVIL)) return;
        ItemStack input = e.getItemStack();
        if (metal(input) == null) return;
        e.setCancellationResult(InteractionResult.sidedSuccess(e.getLevel().isClientSide));
        e.setCanceled(true);
        if (e.getLevel() instanceof ServerLevel level)
            jobs(level).insert(e.getPos().asLong(), input, e.getEntity().getAbilities().instabuild);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void hit(PlayerInteractEvent.LeftClickBlock e) {
        BlockPos pos = e.getPos();
        if (!e.getLevel().getBlockState(pos).is(BlockTags.ANVIL)) return;
        ItemStack stack = e.getItemStack();
        if (!(e.getLevel() instanceof ServerLevel level)) return;
        Jobs jobs = jobs(level);
        if (!jobs.orders.containsKey(pos.asLong())) return;
        e.setCanceled(true);
        if (e.getAction() != PlayerInteractEvent.LeftClickBlock.Action.START) return;
        ItemStack result;
        if (stack.getItem() instanceof Hammer hammer) {
            result = jobs.strike(pos.asLong(), hammer.tier, level.getGameTime());
            if (result == null) return;
            if (!result.isEmpty()
                    && result.is(net.minecraft.tags.ItemTags.create(DustToStars.id("plates"))))
                Milestones.award(e.getEntity(), "from_dust");
            stack.hurtAndBreak(
                    1, e.getEntity(), p -> p.broadcastBreakEvent(InteractionHand.MAIN_HAND));
            level.playSound(null, pos, SoundEvents.ANVIL_HIT, SoundSource.BLOCKS, 1, 1);
        } else result = jobs.cancel(pos.asLong());
        if (!result.isEmpty()) Block.popResource(level, pos.above(), result);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void broken(BlockEvent.BreakEvent e) {
        if (e.getLevel() instanceof ServerLevel level && e.getState().is(BlockTags.ANVIL)) {
            ItemStack stack = jobs(level).cancel(e.getPos().asLong());
            if (!stack.isEmpty()) Block.popResource(level, e.getPos().above(), stack);
        }
    }
}
