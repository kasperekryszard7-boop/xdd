package com.wojan.shop;

import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Pelna szklanka wojanka: mozna ja wypic albo postawic (Shift + klik). Po wypiciu zostaje pusta szklanka. */
public class SzklankaItem extends BlockItem {
	private final SzklankaWojankaBlock.Content content;
	private final int strengthAmplifier;
	private final int speedAmplifier;

	public SzklankaItem(Block block, Properties properties, SzklankaWojankaBlock.Content content, int strengthAmplifier, int speedAmplifier) {
		super(block, properties);
		this.content = content;
		this.strengthAmplifier = strengthAmplifier;
		this.speedAmplifier = speedAmplifier;
	}

	@Override
	protected BlockState getPlacementState(BlockPlaceContext context) {
		BlockState state = super.getPlacementState(context);
		return state == null ? null : state.setValue(SzklankaWojankaBlock.CONTENT, content);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Player player = context.getPlayer();
		if (player != null && player.isShiftKeyDown())
			return super.useOn(context);
		return InteractionResult.PASS;
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		return ItemUtils.startUsingInstantly(level, player, hand);
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return UseAnim.DRINK;
	}

	@Override
	public int getUseDuration(ItemStack stack) {
		return 32;
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
		if (!level.isClientSide)
			WojanekItem.giveEffects(entity, strengthAmplifier, speedAmplifier);
		if (entity instanceof Player player) {
			player.awardStat(Stats.ITEM_USED.get(this));
			if (player.getAbilities().instabuild)
				return stack;
			stack.shrink(1);
			ItemStack empty = new ItemStack(WojanShopMod.SZKLANKA_WOJANKA_ITEM.get());
			if (stack.isEmpty())
				return empty;
			if (!player.getInventory().add(empty))
				player.drop(empty, false);
		}
		return stack;
	}
}
