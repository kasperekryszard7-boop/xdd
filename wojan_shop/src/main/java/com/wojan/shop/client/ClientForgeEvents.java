package com.wojan.shop.client;

import com.wojan.shop.WojanShopMod;
import com.wojan.shop.net.RKeyPacket;
import com.wojan.shop.net.WojanNetwork;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = WojanShopMod.MODID, value = Dist.CLIENT)
public class ClientForgeEvents {
	@SubscribeEvent
	public static void onClientTick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.END)
			return;
		Minecraft mc = Minecraft.getInstance();
		while (WojanKeys.ZAMIEN.consumeClick()) {
			if (mc.player != null && mc.screen == null)
				WojanNetwork.CHANNEL.sendToServer(new RKeyPacket());
		}
	}
}
