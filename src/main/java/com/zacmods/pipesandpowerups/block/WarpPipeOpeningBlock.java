package com.zacmods.pipesandpowerups.block;

import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

import com.zacmods.pipesandpowerups.PipeColor;

/**
 * The open end of a warp pipe. FACING is the side the hole is on.
 * When placed by hand, the hole faces away from the block you clicked on,
 * so placing it on top of a pipe makes an opening that faces up.
 */
public class WarpPipeOpeningBlock extends Block {
	public static final EnumProperty<Direction> FACING = DirectionalBlock.FACING;

	/** Dyed pipes link to the nearest pipe of the same color, anywhere in the same world. */
	public static final EnumProperty<PipeColor> COLOR = EnumProperty.create("color", PipeColor.class);

	public WarpPipeOpeningBlock(Properties properties) {
		super(properties);
		registerDefaultState(defaultBlockState().setValue(FACING, Direction.UP).setValue(COLOR, PipeColor.NONE));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, COLOR);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return defaultBlockState().setValue(FACING, context.getClickedFace());
	}
}
