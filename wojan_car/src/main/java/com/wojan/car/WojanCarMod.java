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
import io.github.foundationgames.automobility.item.AutomobilityItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/** Dodatek do Automobility: rama i kola Wojankowozu. */
@Mod(WojanCarMod.MODID)
public class WojanCarMod {
	public static final String MODID = "wojan_car";

	public static final ResourceLocation BODY_MODEL = rl("frame_wojankowoz");
	public static final ResourceLocation WHEEL_MODEL = rl("wheel_wojan");
	public static final ResourceLocation TEXTURE = rl("textures/entity/automobile/wojankowoz.png");

	// ustawiane w registerParts(), zanim gra zbuduje zakladki
	private static AutomobileFrame frame;
	private static AutomobileWheel wheel;
	private static AutomobilePrefab prefab;

	private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

	public static final RegistryObject<CreativeModeTab> TAB = TABS.register("wojankowoz",
			() -> CreativeModeTab.builder()
					.title(Component.translatable("item_group.wojan_car.wojankowoz"))
					.icon(() -> prefab.toStack())
					.displayItems((parameters, output) -> {
						output.accept(prefab.toStack());
						output.accept(AutomobilityItems.AUTOMOBILE_FRAME.require().createStack(frame));
						output.accept(AutomobilityItems.AUTOMOBILE_WHEEL.require().createStack(wheel));
					})
					.build());

	public WojanCarMod() {
		IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
		TABS.register(bus);
		bus.addListener(this::commonSetup);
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
				new WheelPos(30.4f, -21.4f, 1, 0, WheelEnd.FRONT, WheelSide.LEFT),
				new WheelPos(-32.0f, -21.4f, 1, 0, WheelEnd.BACK, WheelSide.LEFT),
				new WheelPos(30.4f, 21.4f, 1, 180, WheelEnd.FRONT, WheelSide.RIGHT),
				new WheelPos(-32.0f, 21.4f, 1, 180, WheelEnd.BACK, WheelSide.RIGHT));

		frame = AutomobileFrame.REGISTRY.register(new AutomobileFrame(
				rl("wojankowoz"), 0.7f,
				new AutomobileFrame.FrameModel(TEXTURE, BODY_MODEL, wheelBase,
						117, // dlugosc
						2.5f, // wysokosc siedzenia
						50, // silnik: do tylu
						0,  // silnik: w gore
						60, // mocowanie z tylu
						60  // mocowanie z przodu
				)));

		wheel = AutomobileWheel.REGISTRY.register(new AutomobileWheel(
				rl("wojan"), 1.2f, 0.6f, // 1.2 = wjezdza na pelne bloki
				new AutomobileWheel.WheelModel(8.53f, 8.7f, TEXTURE, WHEEL_MODEL)));

		// gotowe auto w karcie kreatywnej
		prefab = new AutomobilePrefab(rl("wojankowoz"), frame, wheel, AutomobileEngine.IRON);
		AutomobileItem.PREFABS.add(prefab);
	}
}
