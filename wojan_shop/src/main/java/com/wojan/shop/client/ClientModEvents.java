package com.wojan.shop.client;

import com.wojan.shop.WojanShopMod;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import com.wojan.shop.SzklankaItem;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = WojanShopMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {
	private static EntityRendererProvider.Context context;
	private static WojanPlayerRenderer wojanRenderer;

	@SubscribeEvent
	public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
		context = event.getContext();
		wojanRenderer = null;
	}

	public static WojanPlayerRenderer getWojanRenderer() {
		if (wojanRenderer == null && context != null)
			wojanRenderer = new WojanPlayerRenderer(context);
		return wojanRenderer;
	}

	@SubscribeEvent
	public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
		event.register(WojanKeys.ZAMIEN);
		event.register(WojanKeys.NALEJ);
		event.register(WojanKeys.RZUC);
		event.register(WojanKeys.WYLEJ);
	}

	@SubscribeEvent
	public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerEntityRenderer(WojanShopMod.THROWN_GLASS.get(), ThrownItemRenderer::new);
	}

	/** Model napelnionej szklanki zalezy od poziomu (NBT Level / 4). */
	@SubscribeEvent
	public static void onClientSetup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> {
			ResourceLocation level = new ResourceLocation(WojanShopMod.MODID, "level");
			ItemProperties.register(WojanShopMod.SZKLANKA_TRUSKAWKA_ITEM.get(), level, (stack, world, entity, seed) -> SzklankaItem.getLevel(stack) / 4.0f);
			ItemProperties.register(WojanShopMod.SZKLANKA_MULTIWITAMINA_ITEM.get(), level, (stack, world, entity, seed) -> SzklankaItem.getLevel(stack) / 4.0f);
		});
	}
}
