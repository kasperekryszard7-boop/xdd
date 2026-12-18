package com.wojan.shop;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SzklankaWojankaBlock extends Block {
	public enum Content implements StringRepresentable {
		EMPTY("empty"), TRUSKAWKA("truskawka"), MULTIWITAMINA("multiwitamina");

		private final String name;

		Content(String name) {
			this.name = name;
		}

		@Override
		public String getSerializedName() {
			return name;
		}
	}

	public static final EnumProperty<Content> CONTENT = EnumProperty.create("content", Content.class);
	/** Poziom napelnienia 1-4 (cwiartki szklanki); dla pustej szklanki bez znaczenia. */
	public static final IntegerProperty LEVEL = IntegerProperty.create("level", 1, 4);
	private static final VoxelShape SHAPE = box(5.4, 0, 5.4, 10.6, 11, 10.6);

	public SzklankaWojankaBlock() {
		super(BlockBehaviour.Properties.of().sound(SoundType.GLASS).strength(0.3f).noOcclusion().isRedstoneConductor((bs, br, bp) -> false));
		this.registerDefaultState(this.stateDefinition.any().setValue(CONTENT, Content.EMPTY).setValue(LEVEL, 4));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(CONTENT, LEVEL);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public boolean propagatesSkylightDown(BlockState state, BlockGetter reader, BlockPos pos) {
		return true;
	}

	/** Prawy klik na postawionej, napelnionej szklance: wypijasz ja (czas dzialania zalezy od poziomu). */
	@Override
	public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		Content content = state.getValue(CONTENT);
		if (content == Content.EMPTY)
			return InteractionResult.PASS;
		if (!level.isClientSide) {
			int ticks = state.getValue(LEVEL) * 900;
			if (content == Content.TRUSKAWKA)
				WojanekItem.giveEffects(player, 1, 0, ticks);
			else
				WojanekItem.giveEffects(player, 9, 3, ticks);
			level.setBlock(pos, state.setValue(CONTENT, Content.EMPTY).setValue(LEVEL, 4), 3);
			level.playSound(null, pos, SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 0.8f, 1.0f);
		}
		return InteractionResult.sidedSuccess(level.isClientSide);
	}
}
