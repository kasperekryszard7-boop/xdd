package net.mcreator.kaucjamod.init;

import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.DeferredRegister;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.Block;

import net.mcreator.kaucjamod.block.ButelkomatBlock;
import net.mcreator.kaucjamod.KaucjaModMod;

public class KaucjaModModBlocks {
	public static final DeferredRegister<Block> REGISTRY = DeferredRegister.create(ForgeRegistries.BLOCKS, KaucjaModMod.MODID);
	public static final RegistryObject<Block> BUTELKOMAT = REGISTRY.register("butelkomat", ButelkomatBlock::new);
	public static final RegistryObject<Block> CUSTOM_BLOCK = REGISTRY.register("custom_block",
			() -> new Block(BlockBehaviour.Properties.of().sound(SoundType.STONE).strength(2f, 6f)));
}
