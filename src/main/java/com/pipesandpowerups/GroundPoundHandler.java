package com.pipesandpowerups;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import com.pipesandpowerups.block.CoinBlock;
import com.pipesandpowerups.block.QuestionBlock;

/**
 * Ground pound: press crouch while in the air (at least a block above the ground) to slam straight down.
 * Landing smashes Bonk Bricks under you (while full size), hits question and coin blocks under you,
 * and hurts monsters standing nearby. No fall damage from a ground pound.
 */
public final class GroundPoundHandler {
	/** Downward speed of the slam. */
	public static final double SLAM_SPEED = 1.3;

	/** Damage to monsters next to where you land. 6 = 3 hearts. */
	public static final float LANDING_DAMAGE = 6.0F;

	/** How far (in blocks) the landing reaches monsters. */
	public static final double LANDING_RADIUS = 2.5;

	private static final Set<UUID> WAS_SNEAKING = new HashSet<>();
	private static final Set<UUID> POUNDING = new HashSet<>();

	private GroundPoundHandler() {
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				tickPlayer(player);
			}
		});

		ServerPlayerEvents.LEAVE.register(player -> {
			WAS_SNEAKING.remove(player.getUUID());
			POUNDING.remove(player.getUUID());
		});
	}

	private static void tickPlayer(ServerPlayer player) {
		UUID uuid = player.getUUID();
		boolean sneaking = player.isShiftKeyDown();
		boolean justPressed = sneaking && !WAS_SNEAKING.contains(uuid);

		if (sneaking) {
			WAS_SNEAKING.add(uuid);
		} else {
			WAS_SNEAKING.remove(uuid);
		}

		if (POUNDING.contains(uuid)) {
			if (!player.isAlive() || player.isInWater() || player.isPassenger() || player.getAbilities().flying) {
				POUNDING.remove(uuid);
			} else if (player.onGround()) {
				POUNDING.remove(uuid);
				land(player);
			}

			return;
		}

		if (justPressed && canStartPound(player)) {
			POUNDING.add(uuid);
			FallDamageGuard.protect(player, 200);
			player.setDeltaMovement(new Vec3(0.0, -SLAM_SPEED, 0.0));
			player.needsSync = true; // send the slam to the player's game

			ServerLevel level = (ServerLevel) player.level();
			level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PISTON_CONTRACT, SoundSource.PLAYERS, 0.7F, 0.5F);
		}
	}

	private static boolean canStartPound(ServerPlayer player) {
		if (player.onGround() || player.isSpectator() || !player.isAlive() || player.isPassenger()
				|| player.getAbilities().flying || player.isFallFlying() || player.isInWater()) {
			return false;
		}

		// Must be at least about a block above the ground.
		BlockPos belowFeet = BlockPos.containing(player.getX(), player.getBoundingBox().minY - 1.0, player.getZ());
		return player.level().getBlockState(belowFeet).isAir();
	}

	private static void land(ServerPlayer player) {
		ServerLevel level = (ServerLevel) player.level();
		AABB box = player.getBoundingBox();
		double underY = box.minY - 0.2;

		FallDamageGuard.protect(player, 5);

		// The blocks directly under the player's feet (up to 4 if standing across block edges).
		Set<BlockPos> under = new LinkedHashSet<>();
		under.add(BlockPos.containing(player.getX(), underY, player.getZ()));
		under.add(BlockPos.containing(box.minX + 0.05, underY, box.minZ + 0.05));
		under.add(BlockPos.containing(box.minX + 0.05, underY, box.maxZ - 0.05));
		under.add(BlockPos.containing(box.maxX - 0.05, underY, box.minZ + 0.05));
		under.add(BlockPos.containing(box.maxX - 0.05, underY, box.maxZ - 0.05));

		boolean small = PowerUpHandler.isSmall(player);

		for (BlockPos pos : under) {
			BlockState state = level.getBlockState(pos);

			if (state.is(ModBlocks.QUESTION_BLOCK)) {
				QuestionBlock.hit(level, pos, player);
			} else if (state.is(ModBlocks.COIN_BLOCK)) {
				CoinBlock.hit(level, pos, player);
			} else if (state.is(ModBlocks.BONK_BRICKS) && !small) {
				level.destroyBlock(pos, true);
			}
		}

		List<LivingEntity> nearby = level.getEntitiesOfClass(
				LivingEntity.class,
				box.inflate(LANDING_RADIUS, 0.5, LANDING_RADIUS),
				other -> other != player && other instanceof Enemy && other.isAlive()
		);

		for (LivingEntity enemy : nearby) {
			enemy.hurtServer(level, level.damageSources().playerAttack(player), LANDING_DAMAGE);
		}

		level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.STONE_BREAK, SoundSource.PLAYERS, 1.0F, 0.6F);
		level.sendParticles(ParticleTypes.POOF, player.getX(), player.getY() + 0.1, player.getZ(), 16, 0.8, 0.1, 0.8, 0.05);
	}
}
