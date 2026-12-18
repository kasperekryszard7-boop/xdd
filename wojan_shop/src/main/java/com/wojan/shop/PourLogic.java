package com.wojan.shop;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * Nalewanie wojanka do szklanki z ekwipunku, po jednej porcji (cwiartce) naraz.
 * Szklanka ma 4 poziomy, butelka wojanka 4 porcje - mozna nalac tylko troche i przerwac.
 */
public class PourLogic {
	public static final int MAX_LEVEL = 4;

	public record Plan(ItemStack glass, ItemStack bottle, SzklankaWojankaBlock.Content content) {
	}

	private static Item glassItem(SzklankaWojankaBlock.Content c) {
		return c == SzklankaWojankaBlock.Content.TRUSKAWKA ? WojanShopMod.SZKLANKA_TRUSKAWKA_ITEM.get() : WojanShopMod.SZKLANKA_MULTIWITAMINA_ITEM.get();
	}

	private static Item bottleItem(SzklankaWojankaBlock.Content c) {
		return c == SzklankaWojankaBlock.Content.TRUSKAWKA ? WojanShopMod.WOJANEK_ITEM.get() : WojanShopMod.WOJANEK_MULTIWITAMINA_ITEM.get();
	}

	private static ItemStack find(Inventory inv, Item item) {
		for (ItemStack s : inv.items)
			if (s.is(item))
				return s;
		for (ItemStack s : inv.offhand)
			if (s.is(item))
				return s;
		return ItemStack.EMPTY;
	}

	/** Butelka danego smaku: ta z reki, potem najpierw juz napoczeta, potem pierwsza z brzegu. */
	private static ItemStack findBottle(Player player, Item item) {
		if (player.getMainHandItem().is(item))
			return player.getMainHandItem();
		Inventory inv = player.getInventory();
		for (ItemStack s : inv.items)
			if (s.is(item) && WojanekItem.getLeft(s) < 4)
				return s;
		return find(inv, item);
	}

	private static ItemStack findPartialGlass(Inventory inv, Item item) {
		for (ItemStack s : inv.items)
			if (s.is(item) && SzklankaItem.getLevel(s) < MAX_LEVEL)
				return s;
		for (ItemStack s : inv.offhand)
			if (s.is(item) && SzklankaItem.getLevel(s) < MAX_LEVEL)
				return s;
		return ItemStack.EMPTY;
	}

	/** Co mozna teraz nalac: niepelna szklanka + butelka tego samego smaku, albo pusta szklanka + dowolna butelka. */
	public static Plan plan(Player player) {
		Inventory inv = player.getInventory();
		for (SzklankaWojankaBlock.Content c : new SzklankaWojankaBlock.Content[] { SzklankaWojankaBlock.Content.TRUSKAWKA, SzklankaWojankaBlock.Content.MULTIWITAMINA }) {
			ItemStack glass = findPartialGlass(inv, glassItem(c));
			if (!glass.isEmpty()) {
				ItemStack bottle = findBottle(player, bottleItem(c));
				if (!bottle.isEmpty())
					return new Plan(glass, bottle, c);
			}
		}
		ItemStack empty = find(inv, WojanShopMod.SZKLANKA_WOJANKA_ITEM.get());
		if (!empty.isEmpty()) {
			SzklankaWojankaBlock.Content c = SzklankaWojankaBlock.Content.TRUSKAWKA;
			ItemStack bottle;
			if (player.getMainHandItem().is(WojanShopMod.WOJANEK_MULTIWITAMINA_ITEM.get())) {
				c = SzklankaWojankaBlock.Content.MULTIWITAMINA;
				bottle = player.getMainHandItem();
			} else {
				bottle = findBottle(player, WojanShopMod.WOJANEK_ITEM.get());
				if (bottle.isEmpty()) {
					c = SzklankaWojankaBlock.Content.MULTIWITAMINA;
					bottle = findBottle(player, WojanShopMod.WOJANEK_MULTIWITAMINA_ITEM.get());
				}
			}
			if (!bottle.isEmpty())
				return new Plan(empty, bottle, c);
		}
		return null;
	}

	public static boolean canPour(Player player) {
		return plan(player) != null;
	}

	private static void give(ServerPlayer player, ItemStack stack) {
		if (!player.getInventory().add(stack))
			player.drop(stack, false);
	}

	/** Zuzywa jedna porcje z butelki (ostatnia porcja = butelka znika). */
	private static void useBottlePortion(ServerPlayer player, ItemStack bottle) {
		int left = WojanekItem.getLeft(bottle);
		if (left <= 1) {
			bottle.shrink(1);
		} else if (bottle.getCount() == 1) {
			WojanekItem.setLeft(bottle, left - 1);
		} else {
			bottle.shrink(1);
			ItemStack rest = new ItemStack(bottle.getItem());
			WojanekItem.setLeft(rest, left - 1);
			give(player, rest);
		}
	}

	/** Jeden krok nalewania: +1 poziom szklanki, -1 porcja z butelki, strumien plynu, ruch reki i dzwiek. */
	public static void pourStep(ServerPlayer player) {
		Plan plan = plan(player);
		if (plan == null) {
			player.displayClientMessage(Component.literal("Potrzebujesz niepelnej szklanki i wojanka w ekwipunku"), true);
			return;
		}
		int newLevel;
		if (plan.content() != null && SzklankaItem.getLevel(plan.glass()) < MAX_LEVEL && plan.glass().getItem() != WojanShopMod.SZKLANKA_WOJANKA_ITEM.get()) {
			newLevel = SzklankaItem.getLevel(plan.glass()) + 1;
			SzklankaItem.setLevel(plan.glass(), newLevel);
		} else {
			newLevel = 1;
			plan.glass().shrink(1);
			ItemStack out = new ItemStack(glassItem(plan.content()));
			SzklankaItem.setLevel(out, 1);
			give(player, out);
		}
		if (!player.getAbilities().instabuild)
			useBottlePortion(player, plan.bottle());

		// animacja wlewania: ruch reki, strumien plynu leciacy w dol, dzwiek rosnacy z poziomem
		player.swing(InteractionHand.MAIN_HAND, true);
		if (player.level() instanceof ServerLevel level) {
			Vec3 look = player.getLookAngle();
			double x = player.getX() + look.x * 0.6, z = player.getZ() + look.z * 0.6, y = player.getEyeY() - 0.75;
			GlassActions.splash(level, x, y, z, plan.content() == SzklankaWojankaBlock.Content.TRUSKAWKA, 14, 0.02, 0.3);
			level.playSound(null, x, y, z, SoundEvents.BOTTLE_EMPTY, SoundSource.PLAYERS, 0.7f, 0.8f + 0.15f * newLevel);
		}
		player.displayClientMessage(Component.literal("Szklanka: " + newLevel + "/" + MAX_LEVEL), true);
	}
}
