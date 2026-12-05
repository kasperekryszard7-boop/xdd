package net.mcreator.kaucjamod;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.IEventBus;

import net.mcreator.kaucjamod.init.KaucjaModModTabs;
import net.mcreator.kaucjamod.init.KaucjaModModItems;
import net.mcreator.kaucjamod.init.KaucjaModModBlocks;

@Mod(KaucjaModMod.MODID)
public class KaucjaModMod {
	public static final String MODID = "kaucja_mod";

	public KaucjaModMod() {
		IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
		KaucjaModModBlocks.REGISTRY.register(bus);
		KaucjaModModItems.REGISTRY.register(bus);
		KaucjaModModTabs.REGISTRY.register(bus);
	}
}
