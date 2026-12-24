package com.wojan.shop;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import com.wojan.shop.net.WojanNetwork;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(WojanShopMod.MODID)
public class WojanShopMod {
	public static final String MODID = "wojan_shop";

	public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);
	public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
	public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);
	public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

	public static final RegistryObject<Block> TAPETA = BLOCKS.register("tapeta",
			() -> new Block(BlockBehaviour.Properties.of().sound(SoundType.STONE).strength(2f, 6f)));

	public static final RegistryObject<Item> TAPETA_ITEM = ITEMS.register("tapeta",
			() -> new BlockItem(TAPETA.get(), new Item.Properties()));

	public static final RegistryObject<Block> WOJANEK = BLOCKS.register("wojanek", WojanekBlock::new);

	public static final RegistryObject<Item> WOJANEK_ITEM = ITEMS.register("wojanek",
			() -> new WojanekItem(WOJANEK.get(), new Item.Properties().stacksTo(16), 1, 0));

	public static final RegistryObject<Block> BUTELKA_KAUCYJNA = BLOCKS.register("butelka_kaucyjna", ButelkaKaucyjnaBlock::new);

	public static final RegistryObject<Item> BUTELKA_KAUCYJNA_ITEM = ITEMS.register("butelka_kaucyjna",
			() -> new BlockItem(BUTELKA_KAUCYJNA.get(), new Item.Properties()));

	public static final RegistryObject<Block> WOJANEK_MULTIWITAMINA = BLOCKS.register("wojanek_multiwitamina", WojanekMultiwitaminaBlock::new);

	/** Sila X (amplifier 9) + Szybkosc IV (amplifier 3). */
	public static final RegistryObject<Item> WOJANEK_MULTIWITAMINA_ITEM = ITEMS.register("wojanek_multiwitamina",
			() -> new WojanekItem(WOJANEK_MULTIWITAMINA.get(), new Item.Properties().stacksTo(16), 9, 3));

	public static final RegistryObject<Block> SZKLANKA_NA_WOJANKA = BLOCKS.register("szklanka_na_wojanka", SzklankaNaWojankaBlock::new);

	public static final RegistryObject<Item> SZKLANKA_NA_WOJANKA_ITEM = ITEMS.register("szklanka_na_wojanka",
			() -> new BlockItem(SZKLANKA_NA_WOJANKA.get(), new Item.Properties()));

	public static final RegistryObject<Block> SZKLANKA_WOJANKA = BLOCKS.register("szklanka_wojanka", SzklankaWojankaBlock::new);

	public static final RegistryObject<Item> SZKLANKA_WOJANKA_ITEM = ITEMS.register("szklanka_wojanka",
			() -> new BlockItem(SZKLANKA_WOJANKA.get(), new Item.Properties()));

	/** Pelne szklanki: Sila II + Szybkosc I (truskawka-malina) oraz Sila X + Szybkosc IV (multiwitamina). */
	public static final RegistryObject<Item> SZKLANKA_TRUSKAWKA_ITEM = ITEMS.register("szklanka_wojanka_truskawka",
			() -> new SzklankaItem(SZKLANKA_WOJANKA.get(), new Item.Properties().stacksTo(1), SzklankaWojankaBlock.Content.TRUSKAWKA, 1, 0));

	public static final RegistryObject<Item> SZKLANKA_MULTIWITAMINA_ITEM = ITEMS.register("szklanka_wojanka_multiwitamina",
			() -> new SzklankaItem(SZKLANKA_WOJANKA.get(), new Item.Properties().stacksTo(1), SzklankaWojankaBlock.Content.MULTIWITAMINA, 9, 3));

	public static final RegistryObject<EntityType<ThrownGlass>> THROWN_GLASS = ENTITIES.register("thrown_glass",
			() -> EntityType.Builder.<ThrownGlass>of(ThrownGlass::new, MobCategory.MISC).sized(0.25f, 0.25f).clientTrackingRange(4).updateInterval(10)
					.build("thrown_glass"));

	public static final RegistryObject<Item> MUS_WOJANKA = ITEMS.register("mus_wojanka", () -> new MusItem(new Item.Properties().stacksTo(16)));

	public static final RegistryObject<Item> BLUZA_PTYSIA = ITEMS.register("bluza_ptysia", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> MASKOTKA_ROBCIA = ITEMS.register("maskotka_robcia", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> MASKOTKA_WOJAN = ITEMS.register("maskotka_wojan", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> BLUZA_SKIN_WOJAN = ITEMS.register("bluza_skin_wojan", () -> new BluzaSkinItem(new Item.Properties().stacksTo(1)));
	public static final RegistryObject<Block> ROBCIO = BLOCKS.register("robcio", RobcioBlock::new);
	public static final RegistryObject<Item> ROBCIO_ITEM = ITEMS.register("robcio", () -> new BlockItem(ROBCIO.get(), new Item.Properties()));
	public static final RegistryObject<Item> MASKOTKA_PTYSIA = ITEMS.register("maskotka_ptysia", () -> new Item(new Item.Properties()));

	public static final RegistryObject<Item> BLUZA = ITEMS.register("bluza", () -> new Item(new Item.Properties()));

	public static final RegistryObject<CreativeModeTab> TAB = TABS.register("wojan_shop",
			() -> CreativeModeTab.builder().title(Component.translatable("item_group.wojan_shop.wojan_shop"))
					.icon(() -> new ItemStack(TAPETA_ITEM.get()))
					.displayItems((parameters, output) -> {
						output.accept(TAPETA_ITEM.get());
						output.accept(WOJANEK_ITEM.get());
						output.accept(WOJANEK_MULTIWITAMINA_ITEM.get());
						output.accept(BUTELKA_KAUCYJNA_ITEM.get());
						output.accept(SZKLANKA_NA_WOJANKA_ITEM.get());
						output.accept(SZKLANKA_WOJANKA_ITEM.get());
						output.accept(SZKLANKA_TRUSKAWKA_ITEM.get());
						output.accept(SZKLANKA_MULTIWITAMINA_ITEM.get());
						output.accept(MUS_WOJANKA.get());
						output.accept(BLUZA.get());
						output.accept(BLUZA_PTYSIA.get());
						output.accept(MASKOTKA_ROBCIA.get());
						output.accept(MASKOTKA_WOJAN.get());
						output.accept(MASKOTKA_PTYSIA.get());
						output.accept(BLUZA_SKIN_WOJAN.get());
						output.accept(ROBCIO_ITEM.get());
					}).build());

	public WojanShopMod() {
		IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
		BLOCKS.register(bus);
		ITEMS.register(bus);
		ENTITIES.register(bus);
		TABS.register(bus);
		bus.addListener(this::commonSetup);
	}

	private void commonSetup(FMLCommonSetupEvent event) {
		event.enqueueWork(WojanNetwork::register);
	}
}
