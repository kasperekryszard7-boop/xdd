package com.wojan.shop.net;

import java.util.UUID;
import java.util.function.Supplier;

import com.wojan.shop.client.SkinState;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

/** Serwer -> klient: gracz o danym UUID ma (lub nie ma) wlaczonego skina Wojan. */
public class SkinPacket {
	public final UUID id;
	public final boolean on;

	public SkinPacket(UUID id, boolean on) {
		this.id = id;
		this.on = on;
	}

	public static void encode(SkinPacket msg, FriendlyByteBuf buf) {
		buf.writeUUID(msg.id);
		buf.writeBoolean(msg.on);
	}

	public static SkinPacket decode(FriendlyByteBuf buf) {
		return new SkinPacket(buf.readUUID(), buf.readBoolean());
	}

	public static void handle(SkinPacket msg, Supplier<NetworkEvent.Context> ctx) {
		NetworkEvent.Context c = ctx.get();
		c.enqueueWork(() -> SkinState.set(msg.id, msg.on));
		c.setPacketHandled(true);
	}
}
