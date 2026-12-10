package com.wojan.shop.net;

import java.util.function.Supplier;

import com.wojan.shop.GlassActions;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/** Y = rzut szklanki, G = wylanie plynu. */
public class GlassActionPacket {
	public static final int THROW = 0;
	public static final int SPILL = 1;

	private final int action;

	public GlassActionPacket(int action) {
		this.action = action;
	}

	public static void encode(GlassActionPacket msg, FriendlyByteBuf buf) {
		buf.writeInt(msg.action);
	}

	public static GlassActionPacket decode(FriendlyByteBuf buf) {
		return new GlassActionPacket(buf.readInt());
	}

	public static void handle(GlassActionPacket msg, Supplier<NetworkEvent.Context> ctx) {
		NetworkEvent.Context c = ctx.get();
		c.enqueueWork(() -> {
			ServerPlayer player = c.getSender();
			if (player == null)
				return;
			if (msg.action == THROW)
				GlassActions.throwGlass(player);
			else if (msg.action == SPILL)
				GlassActions.spill(player);
		});
		c.setPacketHandled(true);
	}
}
