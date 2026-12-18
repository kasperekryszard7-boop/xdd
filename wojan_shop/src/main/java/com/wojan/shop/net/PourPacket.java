package com.wojan.shop.net;

import java.util.function.Supplier;

import com.wojan.shop.PourLogic;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/** Wysylany z klienta po wcisnieciu klawisza T: nalej wojanka do szklanki z ekwipunku. */
public class PourPacket {
	public PourPacket() {
	}

	public static void encode(PourPacket msg, FriendlyByteBuf buf) {
	}

	public static PourPacket decode(FriendlyByteBuf buf) {
		return new PourPacket();
	}

	public static void handle(PourPacket msg, Supplier<NetworkEvent.Context> ctx) {
		NetworkEvent.Context c = ctx.get();
		c.enqueueWork(() -> {
			ServerPlayer player = c.getSender();
			if (player != null)
				PourLogic.pourStep(player);
		});
		c.setPacketHandled(true);
	}
}
