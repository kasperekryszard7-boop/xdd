package net.mcreator.kaucjamod.procedures;

import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;

import net.mcreator.kaucjamod.init.KaucjaModModItems;

public class ButelkomatOnBlockRightclickedProcedure {
	public static void execute(Entity entity) {
		if (!(entity instanceof Player _player))
			return;
		// Priorytet: butelka z kaucją (-> złoto), butelka z miodem (-> diament), zwykła szklana butelka (-> złoto).
		if (exchange(_player, KaucjaModModItems.KAUCJABUTELKA.get(), Items.GOLD_INGOT))
			return;
		if (exchange(_player, Items.HONEY_BOTTLE, Items.DIAMOND))
			return;
		exchange(_player, Items.GLASS_BOTTLE, Items.GOLD_INGOT);
	}

	/** Zabiera 1 sztukę wejścia i daje 1 sztukę nagrody. Zwraca true, jeśli wymiana nastąpiła. */
	private static boolean exchange(Player player, Item input, Item reward) {
		if (!player.getInventory().contains(new ItemStack(input)))
			return false;
		player.getInventory().clearOrCountMatchingItems(p -> p.getItem() == input, 1, player.inventoryMenu.getCraftSlots());
		ItemStack out = new ItemStack(reward);
		if (!player.addItem(out))
			player.drop(out, false);
		return true;
	}
}
