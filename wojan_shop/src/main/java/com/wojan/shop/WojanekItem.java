package com.wojan.shop;

import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/** Blok, ktory mozna postawic (kucajac + PPM na blok) albo wypic (zwykly PPM). */
public class WojanekItem extends BlockItem {
	/** Czas dzialania efektow w tickach (20 ticks = 1 s): 3 minuty. */
	private static final int EFFECT_TICKS = 3 * 60 * 20;

	private final int strengthAmplifier;
	private final int speedAmplifier;

	/** Amplifier 0 = poziom I, 1 = poziom II, ..., 9 = poziom X. */
	public WojanekItem(Block block, Properties properties, int strengthAmplifier, int speedAmplifier) {
		super(block, properties);
		this.strengthAmplifier = strengthAmplifier;
		this.speedAmplifier = speedAmplifier;
	}

	/** Sila i Szybkosc na 3 minuty (amplifier 0 = poziom I). */
	public static void giveEffects(LivingEntity entity, int strengthAmplifier, int speedAmplifier) {
		entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, EFFECT_TICKS, strengthAmplifier));
		entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, EFFECT_TICKS, speedAmplifier));
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Player player = context.getPlayer();
		if (player != null && player.isShiftKeyDown())
			return super.useOn(context); // kucanie = postaw blok
		return InteractionResult.PASS; // inaczej przechodzi do use() i zaczyna sie picie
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
			giveEffects(entity, strengthAmplifier, speedAmplifier);
		if (entity instanceof Player player) {
			player.awardStat(Stats.ITEM_USED.get(this));
			if (!player.getAbilities().instabuild)
				stack.shrink(1);
		}
		return stack;
	}
}
