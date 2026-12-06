package com.pipesandpowerups;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

/**
 * Mega (from a Mega Mushroom): 4 times normal size, can't be hurt, crashes through leaves and
 * Bonk Bricks, and knocks out monsters you walk into. Starting it also heals you fully and
 * undoes shrinking, so you're regular size (not small) when it ends.
 */
public class MegaEffect extends MobEffect {
	private static final float TOUCH_DAMAGE = 20.0F;
	private static final int MAX_BLOCKS_PER_TICK = 24;

	/** Players who are Mega right now, so we can play a sound when it starts and ends. */
	private static final Set<UUID> MEGA_PLAYERS = new HashSet<>();

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				boolean mega = player.hasEffect(ModEffects.MEGA);

				if (mega && MEGA_PLAYERS.add(player.getUUID())) {
					// Like a Power Shroom: back to full size and full health, so you stay
					// regular size when Mega wears off.
					PowerUpHandler.unshrink(player);
					player.setHealth(player.getMaxHealth());
					player.level().playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.MEGA, SoundSource.PLAYERS, 1.0F, 1.0F);
				} else if (!mega && MEGA_PLAYERS.remove(player.getUUID())) {
					player.level().playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.MEGA_END, SoundSource.PLAYERS, 1.0F, 1.0F);
				}
			}
		});

		ServerPlayerEvents.LEAVE.register(player -> MEGA_PLAYERS.remove(player.getUUID()));
	}

	/** How big Mega makes you: 4.0 = four times normal size (Minecraft allows up to 16). */
	public static final double MEGA_SIZE = 4.0;

	protected MegaEffect() {
		super(MobEffectCategory.BENEFICIAL, 0xFF7A1A);
		// Adds (MEGA_SIZE - 1) to a normal size of 1.0. Minecraft removes this when the effect ends.
		addAttributeModifier(Attributes.SCALE, PipesAndPowerUps.id("mega_size"), MEGA_SIZE - 1.0, AttributeModifier.Operation.ADD_VALUE);
	}

	@Override
	public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
		return true;
	}

	@Override
	public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
		if (entity instanceof Player player) {
			// Crash through leaves and bricks in the way.
			AABB reach = player.getBoundingBox().inflate(0.3, 0.0, 0.3);
			List<BlockPos> toBreak = new ArrayList<>();

			for (BlockPos pos : BlockPos.betweenClosed(
					BlockPos.containing(reach.minX, reach.minY + 0.1, reach.minZ),
					BlockPos.containing(reach.maxX, reach.maxY, reach.maxZ))) {
				BlockState state = level.getBlockState(pos);

				if (state.is(BlockTags.LEAVES) || state.is(ModBlocks.BONK_BRICKS)) {
					toBreak.add(pos.immutable());

					if (toBreak.size() >= MAX_BLOCKS_PER_TICK) {
						break;
					}
				}
			}

			for (BlockPos pos : toBreak) {
				level.destroyBlock(pos, true);
			}

			List<LivingEntity> touching = level.getEntitiesOfClass(
					LivingEntity.class,
					player.getBoundingBox().inflate(0.4),
					other -> other != player && other instanceof Enemy && other.isAlive()
			);

			for (LivingEntity enemy : touching) {
				enemy.hurtServer(level, level.damageSources().playerAttack(player), TOUCH_DAMAGE);
			}
		}

		return super.applyEffectTick(level, entity, amplifier);
	}
}
