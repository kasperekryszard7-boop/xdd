package com.wojan.shop.net;

import java.util.function.Supplier;

import com.wojan.shop.WojanShopMod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.network.NetworkEvent;

/** Wysylany z klienta po wcisnieciu klawisza R. Serwer zamienia pudelko na szklanke. */
public class RKeyPacket {
	public RKeyPacket() {
	}

	public static void encode(RKeyPacket msg, FriendlyByteBuf buf) {
	}

	public static RKeyPacket decode(FriendlyByteBuf buf) {
		return new RKeyPacket();
	}

	public static void handle(RKeyPacket msg, Supplier<NetworkEvent.Context> ctx) {
		NetworkEvent.Context c = ctx.get();
		c.enqueueWork(() -> {
			ServerPlayer player = c.getSender();
			if (player != null)
				swap(player);
		});
		c.setPacketHandled(true);
	}

	private static void swap(ServerPlayer player) {
		Level level = player.level();

		// 1) postawione pudelko, na ktore patrzy gracz -> znika, pojawia sie szklanka
		HitResult hit = player.pick(player.getBlockReach(), 1.0F, false);
		if (hit instanceof BlockHitResult bhr && hit.getType() == HitResult.Type.BLOCK) {
			BlockPos pos = bhr.getBlockPos();
			if (level.getBlockState(pos).is(WojanShopMod.SZKLANKA_NA_WOJANKA.get())) {
				level.setBlock(pos, WojanShopMod.SZKLANKA_WOJANKA.get().defaultBlockState(), 3);
				effects(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
				return;
			}
		}

		// 2) pudelko trzymane w rece -> jedna sztuka zamienia sie na szklanke
		for (InteractionHand hand : InteractionHand.values()) {
			ItemStack held = player.getItemInHand(hand);
			if (held.is(WojanShopMod.SZKLANKA_NA_WOJANKA_ITEM.get())) {
				held.shrink(1);
				ItemStack glass = new ItemStack(WojanShopMod.SZKLANKA_WOJANKA_ITEM.get());
				if (held.isEmpty())
					player.setItemInHand(hand, glass);
				else if (!player.getInventory().add(glass))
					player.drop(glass, false);
				effects(level, player.getX(), player.getY() + 1.0, player.getZ());
				return;
			}
		}
	}

	private static void effects(Level level, double x, double y, double z) {
		if (level instanceof ServerLevel server) {
			server.sendParticles(ParticleTypes.POOF, x, y, z, 10, 0.2, 0.2, 0.2, 0.02);
			server.playSound(null, x, y, z, SoundEvents.GLASS_PLACE, SoundSource.BLOCKS, 1.0f, 1.0f);
		}
	}
}
