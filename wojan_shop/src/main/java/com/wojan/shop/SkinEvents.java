package com.wojan.shop;

import com.wojan.shop.net.SkinPacket;
import com.wojan.shop.net.WojanNetwork;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

/** Serwer: utrzymuje i rozsyla stan skina Wojan (logowanie, respawn, zblizenie sie innego gracza). */
@Mod.EventBusSubscriber(modid = WojanShopMod.MODID)
public class SkinEvents {
	@SubscribeEvent
	public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
		if (event.getEntity() instanceof ServerPlayer sp && BluzaSkinItem.isOn(sp))
			BluzaSkinItem.sync(sp);
	}

	@SubscribeEvent
	public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
		if (event.getEntity() instanceof ServerPlayer sp && BluzaSkinItem.isOn(sp))
			BluzaSkinItem.sync(sp);
	}

	@SubscribeEvent
	public static void onClone(PlayerEvent.Clone event) {
		boolean on = BluzaSkinItem.isOn(event.getOriginal());
		if (on)
			BluzaSkinItem.data(event.getEntity()).putBoolean(BluzaSkinItem.KEY, true);
	}

	@SubscribeEvent
	public static void onStartTracking(PlayerEvent.StartTracking event) {
		if (event.getTarget() instanceof Player target && event.getEntity() instanceof ServerPlayer viewer && BluzaSkinItem.isOn(target)) {
			WojanNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> viewer), new SkinPacket(target.getUUID(), true));
		}
	}
}
