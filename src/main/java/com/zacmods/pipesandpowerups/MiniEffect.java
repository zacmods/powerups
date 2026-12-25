package com.zacmods.pipesandpowerups;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

/**
 * Mini, from Mini Mushrooms. For 20 seconds you're quarter size: small enough to squeeze through
 * half-block gaps (under slabs, between a slab and the floor...). You fall slowly, jump about
 * 2½ blocks (still enough to hit a question block from below) and never take fall damage.
 *
 * The catch: the first time anything hurts you, Mini ends. You can't smash Bonk Bricks while Mini.
 * Eating a Mini Mushroom ends Mega and makes a shrunken player regular size first; eating a Mega
 * Mushroom ends Mini. When it wears off you go straight back to regular size.
 */
public class MiniEffect extends MobEffect {
	/** How long one Mini Mushroom lasts (20 ticks = 1 second). */
	public static final int DURATION_TICKS = 400;

	/** Added to the normal size of 1.0: 1.0 - 0.75 = quarter size. */
	private static final double SIZE_ADD = -0.75;

	/** Gravity is cut by this much: -0.625 leaves 37.5%, for slow falls and high, floaty jumps. */
	private static final double GRAVITY_MULTIPLY = -0.625;

	private static final ResourceLocation SIZE_ID = PipesAndPowerUps.id("mini_size");
	private static final ResourceLocation GRAVITY_ID = PipesAndPowerUps.id("mini_gravity");

	/** Players who are Mini right now, so we can tell when it starts and ends. */
	private static final Set<UUID> MINI_PLAYERS = new HashSet<>();

	/** Players who got hurt while Mini; Mini ends for them on the next tick. */
	private static final Set<UUID> END_NEXT_TICK = new HashSet<>();

	protected MiniEffect() {
		super(MobEffectCategory.BENEFICIAL, 0x2E84EB);
	}

	public static boolean isMini(LivingEntity entity) {
		return entity.hasEffect(ModEffects.MINI);
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				UUID uuid = player.getUUID();

				if (END_NEXT_TICK.remove(uuid)) {
					player.removeEffect(ModEffects.MINI);
				}

				boolean mini = isMini(player);

				if (mini && MINI_PLAYERS.add(uuid)) {
					start(player);
				} else if (!mini && MINI_PLAYERS.remove(uuid) && !player.hasEffect(ModEffects.MEGA)) {
					// (No "pop" sound when Mini ended because a Mega Mushroom was eaten: Mega has its own.)
					ServerLevel level = (ServerLevel) player.level();
					level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.MINI_END, SoundSource.PLAYERS, 1.0F, 1.0F);
					level.sendParticles(ParticleTypes.POOF, player.getX(), player.getY() + 0.5, player.getZ(), 8, 0.3, 0.4, 0.3, 0.02);
				}

				MegaEffect.setModifier(player, Attributes.SCALE, SIZE_ID, mini ? SIZE_ADD : 0, AttributeModifier.Operation.ADD_VALUE);
				MegaEffect.setModifier(player, Attributes.GRAVITY, GRAVITY_ID, mini ? GRAVITY_MULTIPLY : 0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
			}
		});

		// Tiny and light: no fall damage while Mini.
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) ->
				!(isMini(entity) && source.is(DamageTypeTags.IS_FALL)));

		// Any real hit ends Mini.
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamageTaken, damageTaken, blocked) -> {
			if (entity instanceof ServerPlayer player && damageTaken > 0 && isMini(player)) {
				END_NEXT_TICK.add(player.getUUID());
			}
		});

		// A fresh life starts at regular size, with no "Mini ended" sound.
		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
			MINI_PLAYERS.remove(newPlayer.getUUID());
			END_NEXT_TICK.remove(newPlayer.getUUID());
		});

		ServerPlayerEvents.LEAVE.register(player -> {
			MINI_PLAYERS.remove(player.getUUID());
			END_NEXT_TICK.remove(player.getUUID());
		});
	}

	/** Mini just started: only one size power at a time, so Mega and being shrunk both end. */
	private static void start(ServerPlayer player) {
		player.removeEffect(ModEffects.MEGA);
		PowerUpHandler.unshrink(player);

		ServerLevel level = (ServerLevel) player.level();
		level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.MINI, SoundSource.PLAYERS, 1.0F, 1.0F);
		level.sendParticles(ParticleTypes.POOF, player.getX(), player.getY() + 0.5, player.getZ(), 12, 0.3, 0.4, 0.3, 0.02);
	}
}
