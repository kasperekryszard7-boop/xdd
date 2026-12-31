package com.wojan.car;

import io.github.foundationgames.automobility.automobile.AutomobileEngine;
import io.github.foundationgames.automobility.automobile.AutomobileFrame;
import io.github.foundationgames.automobility.automobile.AutomobilePrefab;
import io.github.foundationgames.automobility.automobile.AutomobileWheel;
import io.github.foundationgames.automobility.automobile.WheelBase;
import io.github.foundationgames.automobility.automobile.WheelBase.WheelEnd;
import io.github.foundationgames.automobility.automobile.WheelBase.WheelPos;
import io.github.foundationgames.automobility.automobile.WheelBase.WheelSide;
import io.github.foundationgames.automobility.item.AutomobileItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/** Dodatek do Automobility: rama i kola Wojankowozu. */
@Mod(WojanCarMod.MODID)
public class WojanCarMod {
	public static final String MODID = "wojan_car";

	public static final ResourceLocation BODY_MODEL = rl("frame_wojankowoz");
	public static final ResourceLocation WHEEL_MODEL = rl("wheel_wojan");
	public static final ResourceLocation TEXTURE = rl("textures/entity/automobile/wojankowoz.png");

	public WojanCarMod() {
		FMLJavaModLoadingContext.get().getModEventBus().addListener(this::commonSetup);
	}

	public static ResourceLocation rl(String path) {
		return new ResourceLocation(MODID, path);
	}

	private void commonSetup(FMLCommonSetupEvent event) {
		// rejestry Automobility to zwykle mapy - dopisujemy sie na glownym watku
		event.enqueueWork(WojanCarMod::registerParts);
	}

	private static void registerParts() {
		// pozycje w pikselach (1/16 bloku): przod/tyl, lewo/prawo - zgodne z nadkolami modelu
		WheelBase wheelBase = new WheelBase(
				new WheelPos(14.0f, -9.9f, 1, 0, WheelEnd.FRONT, WheelSide.LEFT),
				new WheelPos(-14.8f, -9.9f, 1, 0, WheelEnd.BACK, WheelSide.LEFT),
				new WheelPos(14.0f, 9.9f, 1, 180, WheelEnd.FRONT, WheelSide.RIGHT),
				new WheelPos(-14.8f, 9.9f, 1, 180, WheelEnd.BACK, WheelSide.RIGHT));

		AutomobileFrame frame = AutomobileFrame.REGISTRY.register(new AutomobileFrame(
				rl("wojankowoz"), 0.7f,
				new AutomobileFrame.FrameModel(TEXTURE, BODY_MODEL, wheelBase,
						54, // dlugosc
						5,  // wysokosc siedzenia
						19, // silnik: do tylu
						0,  // silnik: w gore
						28, // mocowanie z tylu
						28  // mocowanie z przodu
				)));

		AutomobileWheel wheel = AutomobileWheel.REGISTRY.register(new AutomobileWheel(
				rl("wojan"), 0.7f, 0.6f,
				new AutomobileWheel.WheelModel(3.94f, 4, TEXTURE, WHEEL_MODEL)));

		// gotowe auto w karcie kreatywnej
		AutomobileItem.PREFABS.add(new AutomobilePrefab(rl("wojankowoz"), frame, wheel, AutomobileEngine.IRON));
	}
}
