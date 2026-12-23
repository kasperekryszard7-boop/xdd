package com.wojan.shop.client;

import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.platform.InputConstants;

import com.wojan.shop.PourLogic;
import com.wojan.shop.WojanShopMod;
import com.wojan.shop.net.GlassActionPacket;
import com.wojan.shop.net.PourPacket;
import com.wojan.shop.net.RKeyPacket;
import com.wojan.shop.net.WojanNetwork;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraftforge.client.event.RenderArmEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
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
	private static int holdTicks = 0;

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
		// przytrzymane T: kolejne porcje co 6 tickow (pierwsza leci od razu po nacisnieciu, w onKey)
		if (mc.player != null && mc.screen == null && InputConstants.isKeyDown(mc.getWindow().getWindow(), WojanKeys.NALEJ.getKey().getValue())
				&& PourLogic.canPour(mc.player)) {
			holdTicks++;
			if (holdTicks % 6 == 0)
				WojanNetwork.CHANNEL.sendToServer(new PourPacket());
		} else {
			holdTicks = 0;
		}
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

	private static boolean rendering = false;

	/** Gracze z wlaczonym skinem Wojan sa rysowani wlasnym rendererem z innym skinem. */
	@SubscribeEvent
	public static void onRenderPlayer(RenderPlayerEvent.Pre event) {
		if (rendering || !SkinState.has(event.getEntity().getUUID()) || !(event.getEntity() instanceof AbstractClientPlayer player))
			return;
		WojanPlayerRenderer r = ClientModEvents.getWojanRenderer();
		if (r == null)
			return;
		event.setCanceled(true);
		rendering = true;
		try {
			r.render(player, player.getYRot(), event.getPartialTick(), event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight());
		} finally {
			rendering = false;
		}
	}

	/** Reka widoczna w pierwszej osobie tez ma skin Wojan. */
	@SubscribeEvent
	public static void onRenderArm(RenderArmEvent event) {
		AbstractClientPlayer player = event.getPlayer();
		if (!SkinState.has(player.getUUID()))
			return;
		WojanPlayerRenderer r = ClientModEvents.getWojanRenderer();
		if (r == null)
			return;
		event.setCanceled(true);
		if (event.getArm() == HumanoidArm.RIGHT)
			r.renderRightHand(event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight(), player);
		else
			r.renderLeftHand(event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight(), player);
	}

	@SubscribeEvent
	public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
		SkinState.clear();
	}
}
