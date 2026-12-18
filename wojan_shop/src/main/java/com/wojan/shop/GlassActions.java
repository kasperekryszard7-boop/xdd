package com.wojan.shop;

import org.joml.Vector3f;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Rzucanie szklanki (Y) i wylewanie plynu (G). */
public class GlassActions {
	public static boolean isFilled(ItemStack s) {
		return s.is(WojanShopMod.SZKLANKA_TRUSKAWKA_ITEM.get()) || s.is(WojanShopMod.SZKLANKA_MULTIWITAMINA_ITEM.get());
	}

	public static boolean isGlass(ItemStack s) {
		return isFilled(s) || s.is(WojanShopMod.SZKLANKA_WOJANKA_ITEM.get());
	}

	/** Kolor plynu: truskawka-malina = czerwony, multiwitamina = zolty. */
	private static Vector3f liquidColor(boolean truskawka) {
		return truskawka ? new Vector3f(0.82f, 0.14f, 0.30f) : new Vector3f(0.96f, 0.73f, 0.10f);
	}

	public static void splash(ServerLevel level, double x, double y, double z, boolean truskawka, int count, double spreadXZ, double spreadY) {
		level.sendParticles(new DustParticleOptions(liquidColor(truskawka), 1.5f), x, y, z, count, spreadXZ, spreadY, spreadXZ, 0.0);
	}

	/** Szklanka rozbija sie: dzwiek, odlamki szkla, a jesli byla pelna - rozchlapany plyn. */
	public static void shatter(ServerLevel level, double x, double y, double z, ItemStack glass) {
		level.playSound(null, x, y, z, SoundEvents.GLASS_BREAK, SoundSource.BLOCKS, 1.0f, 1.0f);
		level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.GLASS)), x, y, z, 24, 0.15, 0.15, 0.15, 0.12);
		if (isFilled(glass))
			splash(level, x, y, z, glass.is(WojanShopMod.SZKLANKA_TRUSKAWKA_ITEM.get()), 10 * SzklankaItem.getLevel(glass), 0.35, 0.25);
	}

	private static ItemStack findGlass(ServerPlayer player) {
		for (InteractionHand hand : InteractionHand.values()) {
			ItemStack held = player.getItemInHand(hand);
			if (isGlass(held))
				return held;
		}
		for (ItemStack s : player.getInventory().items)
			if (isGlass(s))
				return s;
		return ItemStack.EMPTY;
	}

	/** Y: rzuc szklanke (najpierw ta z reki, potem pierwsza z ekwipunku). */
	public static void throwGlass(ServerPlayer player) {
		ItemStack stack = findGlass(player);
		if (stack.isEmpty()) {
			player.displayClientMessage(Component.literal("Nie masz szklanki do rzucenia"), true);
			return;
		}
		Level level = player.level();
		ThrownGlass projectile = new ThrownGlass(level, player);
		ItemStack thrown = new ItemStack(stack.getItem(), 1);
		if (stack.getTag() != null)
			thrown.setTag(stack.getTag().copy());
		projectile.setItem(thrown);
		projectile.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0f, 1.4f, 1.0f);
		level.addFreshEntity(projectile);
		level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 0.6f, 0.7f);
		if (!player.getAbilities().instabuild)
			stack.shrink(1);
	}

	/** G: wylej plyn - z pelnej szklanki w rece, a gdy jej nie masz, z postawionej, na ktora patrzysz. */
	public static void spill(ServerPlayer player) {
		ServerLevel level = player.serverLevel();
		for (InteractionHand hand : InteractionHand.values()) {
			ItemStack held = player.getItemInHand(hand);
			if (isFilled(held)) {
				boolean truskawka = held.is(WojanShopMod.SZKLANKA_TRUSKAWKA_ITEM.get());
				player.setItemInHand(hand, new ItemStack(WojanShopMod.SZKLANKA_WOJANKA_ITEM.get()));
				Vec3 look = player.getLookAngle();
				double x = player.getX() + look.x * 0.7, z = player.getZ() + look.z * 0.7, y = player.getEyeY() - 0.9;
				splash(level, x, y, z, truskawka, 40, 0.06, 0.45);
				level.playSound(null, x, y, z, SoundEvents.BUCKET_EMPTY, SoundSource.PLAYERS, 0.8f, 1.4f);
				return;
			}
		}
		HitResult hit = player.pick(player.getBlockReach(), 1.0F, false);
		if (hit instanceof BlockHitResult bhr && hit.getType() == HitResult.Type.BLOCK) {
			BlockPos pos = bhr.getBlockPos();
			BlockState state = level.getBlockState(pos);
			if (state.is(WojanShopMod.SZKLANKA_WOJANKA.get())
					&& state.getValue(SzklankaWojankaBlock.CONTENT) != SzklankaWojankaBlock.Content.EMPTY) {
				boolean truskawka = state.getValue(SzklankaWojankaBlock.CONTENT) == SzklankaWojankaBlock.Content.TRUSKAWKA;
				level.setBlock(pos, state.setValue(SzklankaWojankaBlock.CONTENT, SzklankaWojankaBlock.Content.EMPTY), 3);
				splash(level, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, truskawka, 40, 0.3, 0.2);
				level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.8f, 1.4f);
				return;
			}
		}
		player.displayClientMessage(Component.literal("Nie masz pelnej szklanki do wylania"), true);
	}
}
