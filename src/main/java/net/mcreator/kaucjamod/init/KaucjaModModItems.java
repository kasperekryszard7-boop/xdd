package net.mcreator.kaucjamod.init;

import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.DeferredRegister;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.BlockItem;

import net.mcreator.kaucjamod.item.KaucjabutelkaItem;
import net.mcreator.kaucjamod.KaucjaModMod;

public class KaucjaModModItems {
	public static final DeferredRegister<Item> REGISTRY = DeferredRegister.create(ForgeRegistries.ITEMS, KaucjaModMod.MODID);
	public static final RegistryObject<Item> KAUCJABUTELKA = REGISTRY.register("kaucjabutelka", KaucjabutelkaItem::new);
	public static final RegistryObject<Item> BUTELKOMAT = REGISTRY.register("butelkomat",
			() -> new BlockItem(KaucjaModModBlocks.BUTELKOMAT.get(), new Item.Properties()));
	public static final RegistryObject<Item> CUSTOM_BLOCK = REGISTRY.register("custom_block",
			() -> new BlockItem(KaucjaModModBlocks.CUSTOM_BLOCK.get(), new Item.Properties()));
}
