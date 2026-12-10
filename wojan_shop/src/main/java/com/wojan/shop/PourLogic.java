package com.wojan.shop;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Nalewanie wojanka do pustej szklanki - wszystko z ekwipunku gracza. */
public class PourLogic {
	private static ItemStack find(Inventory inv, Item item) {
		for (ItemStack s : inv.items)
			if (s.is(item))
				return s;
		for (ItemStack s : inv.offhand)
			if (s.is(item))
				return s;
		return ItemStack.EMPTY;
	}

	/** Czy gracz ma w ekwipunku pusta szklanke i jakiegos wojanka. */
	public static boolean canPour(Player player) {
		Inventory inv = player.getInventory();
		if (find(inv, WojanShopMod.SZKLANKA_WOJANKA_ITEM.get()).isEmpty())
			return false;
		return !find(inv, WojanShopMod.WOJANEK_ITEM.get()).isEmpty() || !find(inv, WojanShopMod.WOJANEK_MULTIWITAMINA_ITEM.get()).isEmpty();
	}

	public static void pour(ServerPlayer player) {
		Inventory inv = player.getInventory();
		ItemStack glass = find(inv, WojanShopMod.SZKLANKA_WOJANKA_ITEM.get());
		ItemStack bottle;
		Item filled;
		ItemStack hand = player.getMainHandItem();
		if (hand.is(WojanShopMod.WOJANEK_MULTIWITAMINA_ITEM.get())) {
			bottle = hand;
			filled = WojanShopMod.SZKLANKA_MULTIWITAMINA_ITEM.get();
		} else if (hand.is(WojanShopMod.WOJANEK_ITEM.get())) {
			bottle = hand;
			filled = WojanShopMod.SZKLANKA_TRUSKAWKA_ITEM.get();
		} else {
			bottle = find(inv, WojanShopMod.WOJANEK_ITEM.get());
			filled = WojanShopMod.SZKLANKA_TRUSKAWKA_ITEM.get();
			if (bottle.isEmpty()) {
				bottle = find(inv, WojanShopMod.WOJANEK_MULTIWITAMINA_ITEM.get());
				filled = WojanShopMod.SZKLANKA_MULTIWITAMINA_ITEM.get();
			}
		}
		if (glass.isEmpty() || bottle.isEmpty()) {
			player.displayClientMessage(Component.literal("Potrzebujesz pustej szklanki i wojanka w ekwipunku"), true);
			return;
		}
		if (!player.getAbilities().instabuild) {
			glass.shrink(1);
			bottle.shrink(1);
		}
		ItemStack out = new ItemStack(filled);
		if (!inv.add(out))
			player.drop(out, false);
		player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BOTTLE_EMPTY, SoundSource.PLAYERS, 1.0f, 1.0f);
	}
}
