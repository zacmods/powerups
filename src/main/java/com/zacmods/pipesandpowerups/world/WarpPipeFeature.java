package com.zacmods.pipesandpowerups.world;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import com.zacmods.pipesandpowerups.ModBlocks;
import com.zacmods.pipesandpowerups.block.WarpPipeOpeningBlock;

/**
 * Builds an L-shaped 2x2 warp pipe that connects the surface to a big cave below.
 *
 * Side view (the cave is on the left):
 *
 *              OO      <- opening facing up, sticking out 2 blocks
 *   ~~~~~~~~~~~PP~~~~  <- ground
 *              PP
 *              PP      <- 2x2 vertical shaft through the rock
 *    cave   O##PP
 *    floor  O##PP      <- sideways opening (O) in the cave wall, 2 blocks tall
 *
 * Each pipe is built using only the blocks of this chunk and its direct neighbours,
 * which is all that world generation is allowed to touch.
 */
public final class WarpPipeFeature extends Feature<NoneFeatureConfiguration> {
	public static final WarpPipeFeature INSTANCE = new WarpPipeFeature();

	private WarpPipeFeature() {
		super(NoneFeatureConfiguration.CODEC);
	}

	private static final int ATTEMPTS = 6;
	private static final int MIN_DEPTH_BELOW_SURFACE = 15;
	private static final int MAX_WALL_DISTANCE = 7;
	/** How many blocks the sideways part goes into the cave wall before turning upward. */
	private static final int TUNNEL_LENGTH = 2;

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
		return place(context.level(), context.chunkGenerator(), context.random(), context.origin());
	}

	private boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin) {
		int chunkMinX = (origin.getX() >> 4) << 4;
		int chunkMinZ = (origin.getZ() >> 4) << 4;

		for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
			int x = chunkMinX + random.nextInt(16);
			int z = chunkMinZ + random.nextInt(16);

			if (tryColumn(level, random, x, z, chunkMinX, chunkMinZ)) {
				return true;
			}
		}

		return false;
	}

	private static boolean tryColumn(WorldGenLevel level, RandomSource random, int x, int z, int chunkMinX, int chunkMinZ) {
		int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);

		if (surface != level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z)) {
			return false; // under water
		}

		int bottom = level.getMinBuildHeight() + 8;

		for (int y = surface - MIN_DEPTH_BELOW_SURFACE; y > bottom; y--) {
			BlockPos floorPos = new BlockPos(x, y, z);

			// Look for a spot standing on the floor of a cave...
			if (!isOpenAir(level.getBlockState(floorPos))
					|| !isOpenAir(level.getBlockState(floorPos.above()))
					|| !level.getBlockState(floorPos.below()).isSolid()) {
				continue;
			}

			// ...that is part of a big cave, not a narrow tunnel.
			if (!isBigCave(level, floorPos)) {
				continue;
			}

			List<Direction> directions = new ArrayList<>(Direction.Plane.HORIZONTAL.stream().toList());

			for (int i = directions.size() - 1; i > 0; i--) {
				int j = random.nextInt(i + 1);
				Direction tmp = directions.get(i);
				directions.set(i, directions.get(j));
				directions.set(j, tmp);
			}

			for (Direction towardWall : directions) {
				if (tryBuild(level, floorPos, towardWall, chunkMinX, chunkMinZ)) {
					return true;
				}
			}
		}

		return false;
	}

	private static boolean isOpenAir(BlockState state) {
		return state.isAir();
	}

	/** At least 60% open air in a 7x7 area, 4 blocks tall, and no lava around. */
	private static boolean isBigCave(WorldGenLevel level, BlockPos floorPos) {
		int air = 0;
		int total = 0;

		for (int dx = -3; dx <= 3; dx++) {
			for (int dz = -3; dz <= 3; dz++) {
				for (int dy = 0; dy < 4; dy++) {
					BlockState state = level.getBlockState(floorPos.offset(dx, dy, dz));

					if (state.is(Blocks.LAVA)) {
						return false;
					}

					if (state.isAir()) {
						air++;
					}

					total++;
				}
			}
		}

		return air * 10 >= total * 6;
	}

	private static boolean tryBuild(WorldGenLevel level, BlockPos floorPos, Direction towardWall, int chunkMinX, int chunkMinZ) {
		Direction side = towardWall.getClockWise();
		int y = floorPos.getY();

		// Walk toward the wall to find the last open block before solid rock.
		int wallDistance = -1;

		for (int k = 1; k <= MAX_WALL_DISTANCE; k++) {
			if (level.getBlockState(floorPos.relative(towardWall, k)).isSolid()) {
				wallDistance = k;
				break;
			}
		}

		if (wallDistance < 0) {
			return false;
		}

		// The sideways opening sits just inside the cave, against the wall.
		BlockPos mouth = floorPos.relative(towardWall, wallDistance - 1);
		BlockPos front = mouth.relative(towardWall.getOpposite());

		// There must be room to stand in front of the opening.
		if (!isOpenAir(level.getBlockState(front)) || !isOpenAir(level.getBlockState(front.above()))
				|| !level.getBlockState(front.below()).isSolid()) {
			return false;
		}

		// The vertical shaft: 2x2, starting TUNNEL_LENGTH + 1 blocks behind the opening.
		BlockPos shaftCorner = mouth.relative(towardWall, TUNNEL_LENGTH + 1);
		List<BlockPos> shaftColumns = List.of(
				shaftCorner,
				shaftCorner.relative(side),
				shaftCorner.relative(towardWall),
				shaftCorner.relative(towardWall).relative(side)
		);

		int top = Integer.MIN_VALUE;

		for (BlockPos column : shaftColumns) {
			int ground = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, column.getX(), column.getZ());

			if (ground != level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, column.getX(), column.getZ())) {
				return false; // the top would come out under water
			}

			top = Math.max(top, ground);
		}

		if (top - y < MIN_DEPTH_BELOW_SURFACE) {
			return false;
		}

		// The shaft should go through solid rock, not dangle through the open cave.
		int solid = 0;
		int checked = 0;

		for (BlockPos column : shaftColumns) {
			for (int dy = 0; dy < 8; dy++) {
				if (level.getBlockState(column.atY(y + dy)).isSolid()) {
					solid++;
				}

				checked++;
			}
		}

		if (solid * 4 < checked * 3) {
			return false;
		}

		// Work out every block of the pipe before placing anything.
		List<BlockPos> sidewaysBody = new ArrayList<>();
		List<BlockPos> verticalBody = new ArrayList<>();
		List<BlockPos> sideOpenings = new ArrayList<>();
		List<BlockPos> topOpenings = new ArrayList<>();

		for (int width = 0; width <= 1; width++) {
			for (int dy = 0; dy <= 1; dy++) {
				sideOpenings.add(mouth.relative(side, width).above(dy));

				for (int k = 1; k <= TUNNEL_LENGTH; k++) {
					sidewaysBody.add(mouth.relative(towardWall, k).relative(side, width).above(dy));
				}
			}
		}

		for (BlockPos column : shaftColumns) {
			for (int shaftY = y; shaftY <= top; shaftY++) {
				verticalBody.add(column.atY(shaftY));
			}

			topOpenings.add(column.atY(top + 1));
		}

		int minX = chunkMinX - 15;
		int maxX = chunkMinX + 30;
		int minZ = chunkMinZ - 15;
		int maxZ = chunkMinZ + 30;

		for (List<BlockPos> part : List.of(sidewaysBody, verticalBody, sideOpenings, topOpenings)) {
			for (BlockPos pos : part) {
				if (pos.getX() < minX || pos.getX() > maxX || pos.getZ() < minZ || pos.getZ() > maxZ) {
					return false; // too close to the edge of what we may build in
				}

				if (level.getBlockState(pos).is(Blocks.BEDROCK)) {
					return false;
				}
			}
		}

		BlockState horizontalPipe = ModBlocks.WARP_PIPE.defaultBlockState()
				.setValue(RotatedPillarBlock.AXIS, towardWall.getAxis());
		BlockState verticalPipe = ModBlocks.WARP_PIPE.defaultBlockState()
				.setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
		BlockState sideOpening = ModBlocks.WARP_PIPE_OPENING.defaultBlockState()
				.setValue(WarpPipeOpeningBlock.FACING, towardWall.getOpposite());
		BlockState topOpening = ModBlocks.WARP_PIPE_OPENING.defaultBlockState()
				.setValue(WarpPipeOpeningBlock.FACING, Direction.UP);

		for (BlockPos pos : sidewaysBody) {
			level.setBlock(pos, horizontalPipe, Block.UPDATE_CLIENTS);
		}

		for (BlockPos pos : verticalBody) {
			level.setBlock(pos, verticalPipe, Block.UPDATE_CLIENTS);
		}

		for (BlockPos pos : sideOpenings) {
			level.setBlock(pos, sideOpening, Block.UPDATE_CLIENTS);
		}

		for (BlockPos pos : topOpenings) {
			level.setBlock(pos, topOpening, Block.UPDATE_CLIENTS);
		}

		return true;
	}
}
