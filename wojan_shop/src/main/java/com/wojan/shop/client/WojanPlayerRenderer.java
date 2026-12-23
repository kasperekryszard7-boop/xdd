package com.wojan.shop.client;

import com.wojan.shop.WojanShopMod;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.resources.ResourceLocation;

/** Renderer gracza ze skinem Wojan. */
public class WojanPlayerRenderer extends PlayerRenderer {
	public static final ResourceLocation SKIN = new ResourceLocation(WojanShopMod.MODID, "textures/skin/wojan.png");

	public WojanPlayerRenderer(EntityRendererProvider.Context ctx) {
		super(ctx, false);
	}

	@Override
	public ResourceLocation getTextureLocation(AbstractClientPlayer player) {
		return SKIN;
	}
}
