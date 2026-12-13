package com.zacmods.pipesandpowerups.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The flag hanging off a flagpole. FACING points from the pole toward the flag, so the flag
 * sits in the block next to the pole; its model reaches over to touch the pole.
 *
 * PRIZE: only flags that come with the world hold a prize, and only until someone grabs the pole.
 * Flags placed by players never hold one, so breaking a flag and putting it back can't be used
 * to win emeralds again. Player-built flagpoles still slide the flag down with the music.
 *
 * Right-click a flag to change its picture.
 */
public class FlagBlock extends Block {
	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	public static final EnumProperty<FlagDesign> DESIGN = EnumProperty.create("design", FlagDesign.class);
	public static final BooleanProperty PRIZE = BooleanProperty.create("prize");

	private static final VoxelShape NORTH = Block.box(7.0, 0.0, 3.0, 9.0, 16.0, 16.0);
	private static final VoxelShape SOUTH = Block.box(7.0, 0.0, 0.0, 9.0, 16.0, 13.0);
	private static final VoxelShape EAST = Block.box(0.0, 0.0, 7.0, 13.0, 16.0, 9.0);
	private static final VoxelShape WEST = Block.box(3.0, 0.0, 7.0, 16.0, 16.0, 9.0);

	public FlagBlock(Properties properties) {
		super(properties);
		// PRIZE defaults to true so flags already standing in existing worlds still pay out once.
		registerDefaultState(defaultBlockState()
				.setValue(FACING, Direction.NORTH)
				.setValue(DESIGN, FlagDesign.EMERALD)
				.setValue(PRIZE, true));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, DESIGN, PRIZE);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		Direction clicked = context.getClickedFace();
		Direction facing = clicked.getAxis().isHorizontal() ? clicked : context.getHorizontalDirection().getOpposite();
		FlagDesign[] designs = FlagDesign.values();
		FlagDesign design = designs[context.getLevel().getRandom().nextInt(designs.length)];

		return defaultBlockState()
				.setValue(FACING, facing)
				.setValue(DESIGN, design)
				.setValue(PRIZE, false); // placed by a player: no prize
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (!player.mayBuild()) {
			return InteractionResult.PASS;
		}

		if (!level.isClientSide()) {
			level.setBlock(pos, state.setValue(DESIGN, state.getValue(DESIGN).next()), Block.UPDATE_ALL);
		}

		return InteractionResult.SUCCESS;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return switch (state.getValue(FACING)) {
			case SOUTH -> SOUTH;
			case EAST -> EAST;
			case WEST -> WEST;
			default -> NORTH;
		};
	}
}
