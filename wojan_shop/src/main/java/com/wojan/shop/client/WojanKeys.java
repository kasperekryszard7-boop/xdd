package com.wojan.shop.client;

import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.settings.KeyConflictContext;

public class WojanKeys {
	/** Domyslnie R; da sie zmienic w Opcje > Sterowanie > WOJAN SHOP. */
	public static final KeyMapping ZAMIEN = new KeyMapping("key.wojan_shop.zamien", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM,
			GLFW.GLFW_KEY_R, "key.categories.wojan_shop");
}
