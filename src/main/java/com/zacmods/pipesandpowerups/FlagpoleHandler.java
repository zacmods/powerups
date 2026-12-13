package com.zacmods.pipesandpowerups;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import com.zacmods.pipesandpowerups.block.FlagBlock;

/**
 * Jump onto a flagpole (grab it while in the air) to slide the flag down and win emeralds:
 * the higher you grab it, the more you get (up to 8). Grab the gold ball at the very top for a 1-Up!
 * Each flag can only be won once: winning it clears the flag's prize, and flags placed by
 * players never have a prize, so breaking and re-placing a flag doesn't work. Player-built
 * flagpoles still slide the flag down with the music, just without emeralds.
 */
public final class FlagpoleHandler {
	public static final int MAX_EMERALDS = 8;

	private FlagpoleHandler() {
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				if (!player.onGround() && !player.isSpectator() && player.isAlive()) {
					checkGrab(player);
				}
			}
		});
	}

	private static boolean isPole(BlockState state) {
		return state.is(ModBlocks.FLAGPOLE) || state.is(ModBlocks.FLAGPOLE_TOP);
	}

	private static void checkGrab(ServerPlayer player) {
		ServerLevel level = (ServerLevel) player.level();
		AABB box = player.getBoundingBox().inflate(0.25, 0.0, 0.25);

		for (BlockPos pos : BlockPos.betweenClosed(
				BlockPos.containing(box.minX, box.minY, box.minZ),
				BlockPos.containing(box.maxX, box.maxY, box.maxZ))) {
			BlockState state = level.getBlockState(pos);

			if (isPole(state)) {
				grab(level, player, pos.immutable(), state.is(ModBlocks.FLAGPOLE_TOP));
				return;
			}
		}
	}

	private static void grab(ServerLevel level, ServerPlayer player, BlockPos grabbed, boolean grabbedTop) {
		// Find the bottom and the top of this pole.
		BlockPos bottom = grabbed;
		while (isPole(level.getBlockState(bottom.below())) && grabbed.getY() - bottom.getY() < 64) {
			bottom = bottom.below();
		}

		BlockPos top = grabbed;
		while (isPole(level.getBlockState(top.above())) && top.getY() - grabbed.getY() < 64) {
			top = top.above();
		}

		// Find the flag hanging off the pole.
		BlockPos flagPos = null;
		Direction flagSide = null;

		for (BlockPos pos = bottom; pos.getY() <= top.getY() && flagPos == null; pos = pos.above()) {
			for (Direction side : Direction.Plane.HORIZONTAL) {
				BlockState state = level.getBlockState(pos.relative(side));

				if (state.is(ModBlocks.FLAG) && state.getValue(FlagBlock.FACING) == side) {
					flagPos = pos.relative(side);
					flagSide = side;
					break;
				}
			}
		}

		// No flag, or it's already at the bottom: nothing to slide down.
		if (flagPos == null || flagPos.getY() == bottom.getY()) {
			return;
		}

		// Lower the flag to the bottom of the pole. Its prize is used up from now on.
		BlockState flagBefore = level.getBlockState(flagPos);
		boolean hasPrize = flagBefore.getValue(FlagBlock.PRIZE);
		BlockState flag = flagBefore.setValue(FlagBlock.PRIZE, false);
		level.setBlock(flagPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
		BlockPos flagBottom = bottom.relative(flagSide);

		if (level.getBlockState(flagBottom).isAir()) {
			level.setBlock(flagBottom, flag, Block.UPDATE_ALL);
		}

		level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.FLAGPOLE, SoundSource.PLAYERS, 1.0F, 1.0F);

		for (int y = bottom.getY(); y <= top.getY(); y += 2) {
			level.sendParticles(ParticleTypes.HAPPY_VILLAGER, bottom.getX() + 0.5, y + 0.5, bottom.getZ() + 0.5, 3, 0.3, 0.3, 0.3, 0.0);
		}

		if (!hasPrize) {
			return;
		}

		// Prize: more emeralds the higher you grabbed it.
		int height = Math.max(1, top.getY() - bottom.getY());
		double fraction = Math.max(0.0, Math.min(1.0, (player.getY() - bottom.getY()) / height));
		int emeralds = 1 + (int) Math.round(fraction * (MAX_EMERALDS - 1));

		give(level, player, new ItemStack(Items.EMERALD, emeralds));

		if (grabbedTop) {
			give(level, player, new ItemStack(ModItems.ONE_UP));
		}
	}

	private static void give(ServerLevel level, ServerPlayer player, ItemStack stack) {
		ItemEntity item = new ItemEntity(level, player.getX(), player.getY() + 0.5, player.getZ(), stack);
		item.setNoPickUpDelay();
		level.addFreshEntity(item);
	}
}
