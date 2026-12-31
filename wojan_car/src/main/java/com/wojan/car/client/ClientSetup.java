package com.wojan.car.client;

import com.wojan.car.WojanCarMod;
import io.github.foundationgames.automobility.automobile.render.AutomobileModels;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = WojanCarMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ClientSetup {
	@SubscribeEvent
	public static void onClientSetup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> {
			AutomobileModels.register(WojanCarMod.BODY_MODEL, context -> new MeshModel("body"));
			AutomobileModels.register(WojanCarMod.WHEEL_MODEL, context -> new MeshModel("wheel"));
		});
	}
}
