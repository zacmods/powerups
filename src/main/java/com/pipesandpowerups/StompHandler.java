package com.pipesandpowerups;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

/**
 * Stomping: fall onto a monster's head and it takes a big hit while you bounce back up.
 * Only works on monsters (zombies, creepers, spiders, slimes...), not on animals or villagers.
 */
public final class StompHandler {
	/** 10 damage = 5 hearts. Most common monsters have 20 health, so two stomps. */
	public static final float STOMP_DAMAGE = 10.0F;

	/** How high the bounce is (a normal jump is about 0.42). */
	public static final double BOUNCE = 0.6;

	/** The bottom of each player's feet last tick. */
	private static final Map<UUID, Double> LAST_FEET_Y = new HashMap<>();

	private StompHandler() {
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				checkStomp(player);
			}
		});

		ServerPlayerEvents.LEAVE.register(player -> LAST_FEET_Y.remove(player.getUUID()));
	}

	private static void checkStomp(ServerPlayer player) {
		AABB box = player.getBoundingBox();
		double feetY = box.minY;
		Double lastFeetY = LAST_FEET_Y.put(player.getUUID(), feetY);

		if (lastFeetY == null || player.isSpectator() || !player.isAlive() || lastFeetY - feetY < 0.05) {
			return; // only while falling
		}

		ServerLevel level = (ServerLevel) player.level();

		// Everything between where the feet were last tick and a little below where they are now.
		AABB swept = new AABB(box.minX, feetY - 0.6, box.minZ, box.maxX, lastFeetY + 0.1, box.maxZ);
		List<LivingEntity> below = level.getEntitiesOfClass(
				LivingEntity.class,
				swept,
				other -> other != player && other instanceof Enemy && other.isAlive()
		);

		for (LivingEntity enemy : below) {
			double headTop = enemy.getBoundingBox().maxY;

			// The player has to come down onto the top of the head, not hit it from the side.
			if (headTop > lastFeetY + 0.05 || headTop < feetY - 0.6) {
				continue;
			}

			enemy.hurtServer(level, level.damageSources().playerAttack(player), STOMP_DAMAGE);

			player.setDeltaMovement(new Vec3(0.0, BOUNCE, 0.0));
			player.needsSync = true; // send the bounce to the player's game
			player.resetFallDistance();
			LAST_FEET_Y.put(player.getUUID(), headTop);

			level.playSound(null, enemy.getX(), headTop, enemy.getZ(), SoundEvents.SLIME_SQUISH, SoundSource.PLAYERS, 1.0F, 1.2F);
			level.sendParticles(ParticleTypes.POOF, enemy.getX(), headTop, enemy.getZ(), 6, 0.3, 0.1, 0.3, 0.02);
			return;
		}
	}
}
