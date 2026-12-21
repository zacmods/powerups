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

/**
 * Places a floating question block, or a row of question blocks, bricks and coin blocks,
 * three blocks above the ground so you can jump up and hit them.
 */
public final class QuestionBlockFeature extends Feature<NoneFeatureConfiguration> {
	public static final QuestionBlockFeature INSTANCE = new QuestionBlockFeature();

	private QuestionBlockFeature() {
		super(NoneFeatureConfiguration.CODEC);
	}

	/**
	 * Q = question block, B = bonk bricks, C = coin block (looks like bricks!), H = hidden block, V = beanstalk block (looks like a question block!), space = nothing.
	 * One pattern is picked at random.
	 */
	private static final String[] PATTERNS = {
			"Q",
			"Q",
			"BQB",
			"BCB",
			"QQQ",
			"BQBQB",
			"BQBCB",
			"BBCBB",
			"Q Q Q",
			"H",
			"H",
			"BVB",
			"QBVBQ"
	};

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
		return place(context.level(), context.chunkGenerator(), context.random(), context.origin());
	}

	private boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin) {
		String pattern = PATTERNS[random.nextInt(PATTERNS.length)];
		Direction along = random.nextBoolean() ? Direction.EAST : Direction.SOUTH;
		int start = -(pattern.length() / 2);

		// Every column must be on dry, fairly flat ground (no oceans, rivers or cliffs).
		int lowestGround = Integer.MAX_VALUE;
		int highestGround = Integer.MIN_VALUE;

		for (int i = 0; i < pattern.length(); i++) {
			BlockPos column = origin.relative(along, start + i);
			int ground = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, column.getX(), column.getZ());
			int floor = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, column.getX(), column.getZ());

			if (ground != floor) {
				return false; // water here
			}

			BlockState surface = level.getBlockState(new BlockPos(column.getX(), ground - 1, column.getZ()));

			if (!surface.isSolid() || !surface.getFluidState().isEmpty()) {
				return false;
			}

			lowestGround = Math.min(lowestGround, ground);
			highestGround = Math.max(highestGround, ground);
		}

		if (highestGround - lowestGround > 1) {
			return false;
		}

		int y = lowestGround + 3;

		for (int i = 0; i < pattern.length(); i++) {
			BlockPos pos = origin.relative(along, start + i).atY(y);

			if (!level.getBlockState(pos).isAir()) {
				return false;
			}
		}

		for (int i = 0; i < pattern.length(); i++) {
			BlockPos pos = origin.relative(along, start + i).atY(y);
			char c = pattern.charAt(i);

			if (c == 'Q') {
				level.setBlock(pos, ModBlocks.QUESTION_BLOCK.defaultBlockState(), Block.UPDATE_CLIENTS);
			} else if (c == 'B') {
				level.setBlock(pos, ModBlocks.BONK_BRICKS.defaultBlockState(), Block.UPDATE_CLIENTS);
			} else if (c == 'C') {
				level.setBlock(pos, ModBlocks.COIN_BLOCK.defaultBlockState(), Block.UPDATE_CLIENTS);
			} else if (c == 'V') {
				level.setBlock(pos, ModBlocks.BEANSTALK_BLOCK.defaultBlockState(), Block.UPDATE_CLIENTS);
			} else if (c == 'H') {
				level.setBlock(pos, ModBlocks.HIDDEN_BLOCK.defaultBlockState(), Block.UPDATE_CLIENTS);
			}
		}

		return true;
	}
}
