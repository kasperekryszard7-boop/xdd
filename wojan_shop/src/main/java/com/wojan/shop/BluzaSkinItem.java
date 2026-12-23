package com.wojan.shop;

import com.wojan.shop.net.SkinPacket;
import com.wojan.shop.net.WojanNetwork;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.PacketDistributor;

/** Prawy klik przelacza skin gracza na skin Wojan (i z powrotem). */
public class BluzaSkinItem extends Item {
	public static final String KEY = "WojanSkin";

	public BluzaSkinItem(Properties props) {
		super(props);
	}

	public static CompoundTag data(Player p) {
		CompoundTag forge = p.getPersistentData();
		if (!forge.contains("PlayerPersisted", 10))
			forge.put("PlayerPersisted", new CompoundTag());
		return forge.getCompound("PlayerPersisted");
	}

	public static boolean isOn(Player p) {
		return data(p).getBoolean(KEY);
	}

	public static void sync(ServerPlayer p) {
		WojanNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> p), new SkinPacket(p.getUUID(), isOn(p)));
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!level.isClientSide && player instanceof ServerPlayer sp) {
			boolean on = !isOn(sp);
			data(sp).putBoolean(KEY, on);
			sync(sp);
			sp.displayClientMessage(Component.literal(on ? "Skin: Wojan" : "Skin: normalny"), true);
			level.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.ARMOR_EQUIP_LEATHER, SoundSource.PLAYERS, 1.0f, 1.0f);
			sp.getCooldowns().addCooldown(this, 10);
		}
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
	}
}
