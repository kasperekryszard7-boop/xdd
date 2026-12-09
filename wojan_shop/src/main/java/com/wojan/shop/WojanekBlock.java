package com.wojan.shop;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.joml.Vector3f;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class WojanekBlock extends Block {
	private static final VoxelShape SHAPE = box(6, 0, 6, 10, 10, 10);

	public WojanekBlock() {
		super(BlockBehaviour.Properties.of().sound(SoundType.GLASS).strength(0.5f).noOcclusion().isRedstoneConductor((bs, br, bp) -> false));
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public boolean propagatesSkylightDown(BlockState state, BlockGetter reader, BlockPos pos) {
		return true;
	}

	@Override
	public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (level instanceof ServerLevel server) {
			double x = pos.getX() + 0.5, y = pos.getY(), z = pos.getZ() + 0.5;
			DustParticleOptions red = new DustParticleOptions(new Vector3f(0.85f, 0.05f, 0.05f), 1.6f);
			// strumien lejacy sie z butelki
			server.sendParticles(red, x, y + 0.5, z, 60, 0.08, 0.35, 0.08, 0.0);
			// kaluza rozlewajaca sie na ziemi
			server.sendParticles(red, x, y + 0.05, z, 50, 0.45, 0.02, 0.45, 0.0);
			server.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0f, 1.0f);
			server.setBlock(pos, WojanShopMod.BUTELKA_KAUCYJNA.get().defaultBlockState(), 3);
		}
		return InteractionResult.sidedSuccess(level.isClientSide);
	}
}
