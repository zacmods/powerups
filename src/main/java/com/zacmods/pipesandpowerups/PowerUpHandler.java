package com.zacmods.pipesandpowerups;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

/**
 * Normal Steve is "big". When his health drops below half, he shrinks to half size
 * and stays small until he eats a Power Shroom (or respawns).
 */
public final class PowerUpHandler {
	/** Below this fraction of max health, the player shrinks. */
	public static final float SHRINK_BELOW_HEALTH_FRACTION = 0.5F;

	/** Size multiplier while small. 0.5 = half size. */
	public static final double SMALL_SIZE = 0.5;

	private static final ResourceLocation SMALL_MODIFIER_ID = PipesAndPowerUps.id("small_size");

	private PowerUpHandler() {
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			SmallPlayers smallPlayers = SmallPlayers.get(server);

			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				applySize(player, smallPlayers.contains(player.getUUID()));

				if (!player.isAlive() || player.isSpectator() || isSmall(player)
						|| player.hasEffect(ModEffects.MEGA) || player.hasEffect(ModEffects.STAR_POWER)
						|| player.hasEffect(ModEffects.MINI)) {
					continue;
				}

				if (player.getHealth() < player.getMaxHealth() * SHRINK_BELOW_HEALTH_FRACTION) {
					shrink(player);
				}
			}
		});

		// A fresh life starts at full size. ("alive" is true when coming back from the End, not dying.)
		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
			if (!alive) {
				unshrink(newPlayer);
			}
		});
	}

	/** Whether the player is small is kept in SmallPlayers; this makes their size match it. */
	private static void applySize(ServerPlayer player, boolean small) {
		AttributeInstance scale = player.getAttribute(Attributes.SCALE);

		if (scale == null || scale.hasModifier(SMALL_MODIFIER_ID) == small) {
			return;
		}

		if (small) {
			// ADD_VALUE on a base scale of 1.0: 1.0 + (0.5 - 1.0) = 0.5
			// Transient: never saved on the player, so removing the mod can't leave anyone small.
			scale.addTransientModifier(new AttributeModifier(SMALL_MODIFIER_ID, SMALL_SIZE - 1.0, AttributeModifier.Operation.ADD_VALUE));
		} else {
			scale.removeModifier(SMALL_MODIFIER_ID);
		}
	}

	private static SmallPlayers smallPlayers(Player player) {
		return player.level() instanceof ServerLevel level ? SmallPlayers.get(level.getServer()) : null;
	}

	public static boolean isSmall(Player player) {
		SmallPlayers smallPlayers = smallPlayers(player);
		return smallPlayers != null && smallPlayers.contains(player.getUUID());
	}

	/** Makes a small player full size again (no healing). Returns true if they were small. */
	public static boolean unshrink(Player player) {
		SmallPlayers smallPlayers = smallPlayers(player);

		if (smallPlayers == null || !smallPlayers.remove(player.getUUID())) {
			return false;
		}

		if (player instanceof ServerPlayer serverPlayer) {
			applySize(serverPlayer, false);
		}

		return true;
	}

	private static void shrink(ServerPlayer player) {
		SmallPlayers smallPlayers = smallPlayers(player);

		if (smallPlayers == null || smallPlayers.contains(player.getUUID())) {
			return;
		}

		smallPlayers.add(player.getUUID());
		applySize(player, true);

		ServerLevel level = (ServerLevel) player.level();
		level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.SHRINK, SoundSource.PLAYERS, 1.0F, 1.0F);
		level.sendParticles(ParticleTypes.POOF, player.getX(), player.getY() + 0.5, player.getZ(), 12, 0.3, 0.4, 0.3, 0.02);
	}

	/**
	 * Called every tick while the Power Up effect (from eating a Power Shroom) is active.
	 * Small players grow back and are fully healed; big players get a little healing.
	 */
	public static void powerUp(ServerLevel level, Player player) {
		if (unshrink(player)) {
			player.setHealth(player.getMaxHealth());

			level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.POWER_UP, SoundSource.PLAYERS, 1.0F, 1.0F);
			level.sendParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + 1.0, player.getZ(), 20, 0.4, 0.8, 0.4, 0.0);
		} else if (player.getHealth() < player.getMaxHealth()) {
			// 20 ticks x 0.3 = 6 health (3 hearts)
			player.heal(0.3F);
		}
	}
}
