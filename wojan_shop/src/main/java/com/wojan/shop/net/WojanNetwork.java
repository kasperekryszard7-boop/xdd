package com.wojan.shop.net;

import com.wojan.shop.WojanShopMod;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class WojanNetwork {
	private static final String PROTOCOL = "1";

	public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(new ResourceLocation(WojanShopMod.MODID, "main"),
			() -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

	public static void register() {
		CHANNEL.registerMessage(0, RKeyPacket.class, RKeyPacket::encode, RKeyPacket::decode, RKeyPacket::handle);
		CHANNEL.registerMessage(1, PourPacket.class, PourPacket::encode, PourPacket::decode, PourPacket::handle);
		CHANNEL.registerMessage(2, GlassActionPacket.class, GlassActionPacket::encode, GlassActionPacket::decode, GlassActionPacket::handle);
		CHANNEL.registerMessage(3, SkinPacket.class, SkinPacket::encode, SkinPacket::decode, SkinPacket::handle);
	}
}
