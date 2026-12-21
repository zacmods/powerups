package com.zacmods.pipesandpowerups.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import com.zacmods.pipesandpowerups.ModBlocks;
import com.zacmods.pipesandpowerups.block.FlagBlock;
import com.zacmods.pipesandpowerups.block.FlagDesign;

/**
 * A flagpole standing on an Empty Block: a 10-block pole, a gold ball on top,
 * and a flag just under the ball.
 */
public final class FlagpoleFeature extends Feature<NoneFeatureConfiguration> {
	public static final FlagpoleFeature INSTANCE = new FlagpoleFeature();

	private FlagpoleFeature() {
		super(NoneFeatureConfiguration.CODEC);
	}

	private static final int POLE_HEIGHT = 10;

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
		return place(context.level(), context.chunkGenerator(), context.random(), context.origin());
	}

	private boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin) {
		int ground = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, origin.getX(), origin.getZ());

		if (ground != level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, origin.getX(), origin.getZ())) {
			return false; // water
		}

		BlockPos base = new BlockPos(origin.getX(), ground, origin.getZ());
		BlockState surface = level.getBlockState(base.below());

		if (!surface.isSolid() || !surface.getFluidState().isEmpty()) {
			return false;
		}

		Direction[] sides = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
		Direction flagSide = sides[random.nextInt(sides.length)];
		BlockPos flagPos = base.above(POLE_HEIGHT).relative(flagSide);

		// Everything we build must go into open air.
		for (int dy = 0; dy <= POLE_HEIGHT + 1; dy++) {
			if (!level.getBlockState(base.above(dy)).isAir()) {
				return false;
			}
		}

		if (!level.getBlockState(flagPos).isAir() || !level.getBlockState(base.above().relative(flagSide)).isAir()) {
			return false;
		}

		level.setBlock(base, ModBlocks.EMPTY_BLOCK.defaultBlockState(), Block.UPDATE_CLIENTS);

		for (int dy = 1; dy <= POLE_HEIGHT; dy++) {
			level.setBlock(base.above(dy), ModBlocks.FLAGPOLE.defaultBlockState(), Block.UPDATE_CLIENTS);
		}

		level.setBlock(base.above(POLE_HEIGHT + 1), ModBlocks.FLAGPOLE_TOP.defaultBlockState(), Block.UPDATE_CLIENTS);
		FlagDesign[] designs = FlagDesign.values();
		BlockState flag = ModBlocks.FLAG.defaultBlockState()
				.setValue(FlagBlock.FACING, flagSide)
				.setValue(FlagBlock.DESIGN, designs[random.nextInt(designs.length)])
				.setValue(FlagBlock.PRIZE, true);
		level.setBlock(flagPos, flag, Block.UPDATE_CLIENTS);
		return true;
	}
}
