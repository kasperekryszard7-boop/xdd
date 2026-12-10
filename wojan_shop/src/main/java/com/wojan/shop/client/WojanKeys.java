package com.wojan.shop.client;

import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.settings.KeyConflictContext;

public class WojanKeys {
	/** R: zamien pudelko w szklanke. Mozna zmienic w Opcje > Sterowanie > WOJAN SHOP. */
	public static final KeyMapping ZAMIEN = new KeyMapping("key.wojan_shop.zamien", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM,
			GLFW.GLFW_KEY_R, "key.categories.wojan_shop");

	/** T: nalej wojanka do szklanki (z ekwipunku). */
	public static final KeyMapping NALEJ = new KeyMapping("key.wojan_shop.nalej", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM,
			GLFW.GLFW_KEY_T, "key.categories.wojan_shop");

	/** Y: rzuc szklanke (rozbija sie). */
	public static final KeyMapping RZUC = new KeyMapping("key.wojan_shop.rzuc", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM,
			GLFW.GLFW_KEY_Y, "key.categories.wojan_shop");

	/** G: wylej plyn ze szklanki. */
	public static final KeyMapping WYLEJ = new KeyMapping("key.wojan_shop.wylej", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM,
			GLFW.GLFW_KEY_G, "key.categories.wojan_shop");
}
