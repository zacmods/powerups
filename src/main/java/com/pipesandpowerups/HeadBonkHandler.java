package com.pipesandpowerups;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.AABB;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;

import com.pipesandpowerups.block.CoinBlock;
import com.pipesandpowerups.block.HiddenBlock;
import com.pipesandpowerups.block.QuestionBlock;

/**
 * Lets players hit blocks from below by jumping into them:
 *  - question blocks pop out a prize,
 *  - coin blocks pop out an emerald (8 times),
 *  - hidden blocks appear and pop out a (good) prize,
 *  - bonk bricks break, but only while the player is full size (small players just bump).
 *
 * Question blocks and coin blocks can also be punched (left-click) or right-clicked.
 */
public final class HeadBonkHandler {
	/** Each player's height last tick, so we can tell when they are moving upward. */
	private static final Map<UUID, Double> LAST_Y = new HashMap<>();

	private HeadBonkHandler() {
	}

	public static void register() {
		// Punching a question block or coin block pops it instead of slowly mining it.
		AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) -> {
			BlockState state = level.getBlockState(pos);

			if (player.isSpectator() || !(state.is(ModBlocks.QUESTION_BLOCK) || state.is(ModBlocks.COIN_BLOCK))) {
				return InteractionResult.PASS;
			}

			if (level instanceof ServerLevel serverLevel) {
				if (state.is(ModBlocks.QUESTION_BLOCK)) {
					QuestionBlock.hit(serverLevel, pos, player);
				} else {
					CoinBlock.hit(serverLevel, pos, player);
				}
			}

			return InteractionResult.SUCCESS;
		});

		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				checkHeadBonk(player);
			}
		});

		ServerPlayerEvents.LEAVE.register(player -> LAST_Y.remove(player.getUUID()));
	}

	private static void checkHeadBonk(ServerPlayer player) {
		double y = player.getY();
		Double lastY = LAST_Y.put(player.getUUID(), y);

		if (lastY == null || player.isSpectator() || player.onGround() || y <= lastY + 0.001) {
			return; // only while moving up through the air
		}

		AABB box = player.getBoundingBox();
		double probeY = box.maxY + 0.05;
		double[][] points = {
				{player.getX(), player.getZ()},
				{box.minX + 0.05, box.minZ + 0.05},
				{box.minX + 0.05, box.maxZ - 0.05},
				{box.maxX - 0.05, box.minZ + 0.05},
				{box.maxX - 0.05, box.maxZ - 0.05}
		};

		ServerLevel level = (ServerLevel) player.level();

		for (double[] point : points) {
			BlockPos above = BlockPos.containing(point[0], probeY, point[1]);

			// The block must be right on top of the player's head.
			if (above.getY() - box.maxY > 0.2) {
				continue;
			}

			BlockState state = level.getBlockState(above);

			if (state.is(ModBlocks.QUESTION_BLOCK)) {
				QuestionBlock.hit(level, above, player);
				return;
			}

			if (state.is(ModBlocks.COIN_BLOCK)) {
				CoinBlock.hit(level, above, player);
				return;
			}

			if (state.is(ModBlocks.HIDDEN_BLOCK)) {
				HiddenBlock.hit(level, above, player);
				return;
			}

			if (state.is(ModBlocks.BONK_BRICKS)) {
				if (PowerUpHandler.isSmall(player)) {
					level.playSound(null, above, SoundEvents.STONE_HIT, SoundSource.BLOCKS, 1.0F, 0.8F);
				} else {
					level.destroyBlock(above, true);
				}

				return;
			}
		}
	}
}
