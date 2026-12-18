package com.wojan.shop;

import java.util.List;

import net.minecraft.network.chat.Component;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Napelniona szklanka wojanka (poziom 1-4 w NBT "Level", brak = 4): mozna ja wypic albo postawic (Shift + klik). */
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

	public static int getLevel(ItemStack stack) {
		return stack.hasTag() && stack.getTag().contains("Level") ? Math.max(1, Math.min(4, stack.getTag().getInt("Level"))) : 4;
	}

	public static void setLevel(ItemStack stack, int level) {
		stack.getOrCreateTag().putInt("Level", level);
	}

	@Override
	protected BlockState getPlacementState(BlockPlaceContext context) {
		BlockState state = super.getPlacementState(context);
		return state == null ? null : state.setValue(SzklankaWojankaBlock.CONTENT, content).setValue(SzklankaWojankaBlock.LEVEL, getLevel(context.getItemInHand()));
	}

	@Override
	public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
		super.appendHoverText(stack, level, tooltip, flag);
		tooltip.add(Component.literal("Napelnienie: " + getLevel(stack) + "/4"));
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
			WojanekItem.giveEffects(entity, strengthAmplifier, speedAmplifier, getLevel(stack) * 900);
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
