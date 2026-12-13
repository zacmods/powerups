package com.zacmods.pipesandpowerups;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

/**
 * Grows beanstalks one block at a time. When a stalk reaches its full height,
 * a round cloud island appears around the top with prize blocks floating above it.
 */
public final class BeanstalkGrower {
	/** How many blocks a beanstalk grows above the block you hit. */
	public static final int HEIGHT = 26;

	/** Grow one block every this many ticks. */
	private static final int TICKS_PER_BLOCK = 2;

	/** Cloud island radius in blocks. */
	private static final int ISLAND_RADIUS = 4;

	/** Q = question block, C = coin block, B = bonk bricks, floating above the island. */
	private static final String ISLAND_PRIZES = "CBQBC";

	private static final List<Growth> GROWING = new ArrayList<>();
	private static int tickCounter = 0;

	private static final class Growth {
		final ServerLevel level;
		BlockPos next;
		int remaining;

		Growth(ServerLevel level, BlockPos next, int remaining) {
			this.level = level;
			this.next = next;
			this.remaining = remaining;
		}
	}

	private BeanstalkGrower() {
	}

	public static void start(ServerLevel level, BlockPos firstBlock) {
		GROWING.add(new Growth(level, firstBlock, HEIGHT));
	}

	public static void register() {
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> GROWING.clear());

		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (GROWING.isEmpty() || ++tickCounter % TICKS_PER_BLOCK != 0) {
				return;
			}

			Iterator<Growth> it = GROWING.iterator();

			while (it.hasNext()) {
				Growth growth = it.next();
				ServerLevel level = growth.level;

				if (!level.getBlockState(growth.next).isAir()
						|| !level.setBlock(growth.next, ModBlocks.BEANSTALK.defaultBlockState(), Block.UPDATE_ALL)) {
					it.remove(); // something is in the way, so it stops here (no island)
					continue;
				}

				level.sendParticles(ParticleTypes.HAPPY_VILLAGER, growth.next.getX() + 0.5, growth.next.getY() + 0.5, growth.next.getZ() + 0.5,
						2, 0.3, 0.3, 0.3, 0.0);

				growth.remaining--;

				if (growth.remaining <= 0) {
					buildIsland(level, growth.next);
					it.remove();
				} else {
					growth.next = growth.next.above();
				}
			}
		});
	}

	/** {@code stalkTop} is the highest beanstalk block; the clouds go one block below it. */
	private static void buildIsland(ServerLevel level, BlockPos stalkTop) {
		BlockPos center = stalkTop.below();
		BlockState cloud = ModBlocks.CLOUD.defaultBlockState();

		for (int dx = -ISLAND_RADIUS; dx <= ISLAND_RADIUS; dx++) {
			for (int dz = -ISLAND_RADIUS; dz <= ISLAND_RADIUS; dz++) {
				if (dx * dx + dz * dz > ISLAND_RADIUS * ISLAND_RADIUS + 1 || (dx == 0 && dz == 0)) {
					continue;
				}

				BlockPos pos = center.offset(dx, 0, dz);

				if (level.getBlockState(pos).isAir()) {
					level.setBlock(pos, cloud, Block.UPDATE_ALL);
				}
			}
		}

		// Prize blocks 3 blocks above the clouds, off to one side of the stalk.
		int start = -(ISLAND_PRIZES.length() / 2);

		for (int i = 0; i < ISLAND_PRIZES.length(); i++) {
			BlockPos pos = center.offset(start + i, 4, 2);

			if (!level.getBlockState(pos).isAir()) {
				continue;
			}

			char c = ISLAND_PRIZES.charAt(i);
			Block block = c == 'Q' ? ModBlocks.QUESTION_BLOCK : c == 'C' ? ModBlocks.COIN_BLOCK : ModBlocks.BONK_BRICKS;
			level.setBlock(pos, block.defaultBlockState(), Block.UPDATE_ALL);
		}

		level.playSound(null, center, ModSounds.REVEAL, SoundSource.BLOCKS, 1.0F, 1.0F);
		level.sendParticles(ParticleTypes.CLOUD, center.getX() + 0.5, center.getY() + 1.0, center.getZ() + 0.5, 40, 3.0, 0.5, 3.0, 0.02);
	}
}
