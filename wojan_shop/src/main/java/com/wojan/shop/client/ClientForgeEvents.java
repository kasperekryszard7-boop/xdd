package com.wojan.shop.client;

import org.lwjgl.glfw.GLFW;

import com.wojan.shop.PourLogic;
import com.wojan.shop.WojanShopMod;
import com.wojan.shop.net.GlassActionPacket;
import com.wojan.shop.net.PourPacket;
import com.wojan.shop.net.RKeyPacket;
import com.wojan.shop.net.WojanNetwork;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = WojanShopMod.MODID, value = Dist.CLIENT)
public class ClientForgeEvents {
	/** T jest domyslnie klawiszem czatu. Gdy T nalewa wojanka, tymczasowo blokujemy otwarcie czatu. */
	private static boolean suppressChat = false;

	@SubscribeEvent
	public static void onKey(InputEvent.Key event) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.screen != null || event.getAction() != GLFW.GLFW_PRESS)
			return;
		if (WojanKeys.NALEJ.matches(event.getKey(), event.getScanCode()) && PourLogic.canPour(mc.player)) {
			WojanNetwork.CHANNEL.sendToServer(new PourPacket());
			suppressChat = true;
		}
	}

	@SubscribeEvent
	public static void onScreenOpening(ScreenEvent.Opening event) {
		if (suppressChat && event.getNewScreen() instanceof ChatScreen)
			event.setCanceled(true);
	}

	@SubscribeEvent
	public static void onClientTick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.END)
			return;
		suppressChat = false;
		Minecraft mc = Minecraft.getInstance();
		while (WojanKeys.NALEJ.consumeClick()) {
			// nalewanie obsluzone w onKey
		}
		while (WojanKeys.RZUC.consumeClick()) {
			if (mc.player != null && mc.screen == null)
				WojanNetwork.CHANNEL.sendToServer(new GlassActionPacket(GlassActionPacket.THROW));
		}
		while (WojanKeys.WYLEJ.consumeClick()) {
			if (mc.player != null && mc.screen == null)
				WojanNetwork.CHANNEL.sendToServer(new GlassActionPacket(GlassActionPacket.SPILL));
		}
		while (WojanKeys.ZAMIEN.consumeClick()) {
			if (mc.player != null && mc.screen == null)
				WojanNetwork.CHANNEL.sendToServer(new RKeyPacket());
		}
	}
}
