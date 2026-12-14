package dusttostars;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.*;

final class Hammer extends Item {
    final int tier;

    Hammer(int tier, int durability) {
        super(new Properties().durability(durability));
        this.tier = tier;
    }

    private static String metal(BlockState state) {
        if (state.is(Blocks.COPPER_ORE) || state.is(Blocks.DEEPSLATE_COPPER_ORE)) return "copper";
        return state.is(((BlockItem) DustToStars.item("tin_ore")).getBlock()) ? "tin" : null;
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        return metal(state) != null;
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        return metal(state) == null ? 1 : 4 + 2 * tier;
    }

    @Override
    public boolean mineBlock(
            ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity user) {
        if (metal(state) == null) return false;
        if (!level.isClientSide)
            stack.hurtAndBreak(
                    1,
                    user,
                    e -> e.broadcastBreakEvent(net.minecraft.world.InteractionHand.MAIN_HAND));
        return true;
    }

    @Override
    public boolean hasCraftingRemainingItem(ItemStack stack) {
        return true;
    }

    @Override
    public ItemStack getCraftingRemainingItem(ItemStack stack) {
        if (stack.getDamageValue() + 4 >= stack.getMaxDamage()) return ItemStack.EMPTY;
        ItemStack copy = stack.copyWithCount(1);
        copy.setDamageValue(stack.getDamageValue() + 4);
        return copy;
    }

    // Keep ordinary copper mining and other mods' additional drops intact.
    static final class Drops extends LootModifier {
        static final Codec<Drops> CODEC =
                RecordCodecBuilder.create(i -> codecStart(i).apply(i, Drops::new));

        Drops(LootItemCondition[] conditions) {
            super(conditions);
        }

        @Override
        public Codec<? extends IGlobalLootModifier> codec() {
            return CODEC;
        }

        @Override
        protected ObjectArrayList<ItemStack> doApply(
                ObjectArrayList<ItemStack> drops, LootContext ctx) {
            BlockState state = ctx.getParamOrNull(LootContextParams.BLOCK_STATE);
            ItemStack tool = ctx.getParamOrNull(LootContextParams.TOOL);
            if (state == null || tool == null || !(tool.getItem() instanceof Hammer)) return drops;
            String metal = metal(state);
            if (metal == null
                    || !drops.removeIf(
                            s -> s.is(state.getBlock().asItem()) || s.is(Items.RAW_COPPER)))
                return drops;
            int roll = ctx.getRandom().nextInt(100);
            drops.add(
                    new ItemStack(
                            DustToStars.item(metal + "_dust"), roll < 50 ? 1 : roll < 90 ? 2 : 3));
            return drops;
        }
    }
}
