package com.zacmods.pipesandpowerups.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A thin pole (also used for the gold ball on top, with a different shape). */
public class FlagpoleBlock extends Block {
	public static final VoxelShape POLE = Block.box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0);
	public static final VoxelShape BALL = Block.box(5.0, 0.0, 5.0, 11.0, 6.0, 11.0);

	private final VoxelShape shape;

	public FlagpoleBlock(Properties properties, VoxelShape shape) {
		super(properties);
		this.shape = shape;
	}

	public static FlagpoleBlock pole(Properties properties) {
		return new FlagpoleBlock(properties, POLE);
	}

	public static FlagpoleBlock ball(Properties properties) {
		return new FlagpoleBlock(properties, BALL);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return shape;
	}
}
