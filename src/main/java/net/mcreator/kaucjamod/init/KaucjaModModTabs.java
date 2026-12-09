package net.mcreator.kaucjamod.init;

import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.Registries;

import net.mcreator.kaucjamod.KaucjaModMod;

public class KaucjaModModTabs {
	public static final DeferredRegister<CreativeModeTab> REGISTRY = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, KaucjaModMod.MODID);
	public static final RegistryObject<CreativeModeTab> KAUCJAMOD = REGISTRY.register("kaucjamod",
			() -> CreativeModeTab.builder().title(Component.translatable("item_group.kaucja_mod.kaucjamod"))
					.icon(() -> new ItemStack(Items.GLASS_BOTTLE)).displayItems((parameters, tabData) -> {
						tabData.accept(KaucjaModModItems.KAUCJABUTELKA.get());
						tabData.accept(KaucjaModModBlocks.BUTELKOMAT.get().asItem());
						tabData.accept(KaucjaModModBlocks.CUSTOM_BLOCK.get().asItem());
					}).withSearchBar().build());
}
