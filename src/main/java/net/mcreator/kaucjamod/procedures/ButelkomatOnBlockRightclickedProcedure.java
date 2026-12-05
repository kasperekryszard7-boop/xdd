package net.mcreator.kaucjamod.procedures;

import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;

import net.mcreator.kaucjamod.init.KaucjaModModItems;

public class ButelkomatOnBlockRightclickedProcedure {
	public static void execute(Entity entity) {
		if (!(entity instanceof Player _player))
			return;
		ItemStack kaucja = new ItemStack(KaucjaModModItems.KAUCJABUTELKA.get());
		ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
		// Priorytet: butelka z kaucją, potem zwykła szklana butelka. Za każdą: 1 sztabka złota.
		if (_player.getInventory().contains(kaucja)) {
			_player.getInventory().clearOrCountMatchingItems(p -> p.getItem() == KaucjaModModItems.KAUCJABUTELKA.get(), 1,
					_player.inventoryMenu.getCraftSlots());
			giveGold(_player);
		} else if (_player.getInventory().contains(bottle)) {
			_player.getInventory().clearOrCountMatchingItems(p -> p.getItem() == Items.GLASS_BOTTLE, 1,
					_player.inventoryMenu.getCraftSlots());
			giveGold(_player);
		}
	}

	private static void giveGold(Player player) {
		ItemStack gold = new ItemStack(Items.GOLD_INGOT);
		if (!player.addItem(gold))
			player.drop(gold, false);
	}
}
