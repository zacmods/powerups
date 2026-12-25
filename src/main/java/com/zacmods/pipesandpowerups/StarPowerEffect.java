package com.zacmods.pipesandpowerups;

import java.util.List;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;

/**
 * Star Power: you can't be hurt, you sparkle, and any monster you touch takes a big hit.
 */
public class StarPowerEffect extends MobEffect {
	private static final float TOUCH_DAMAGE = 20.0F;

	protected StarPowerEffect() {
		super(MobEffectCategory.BENEFICIAL, 0xFFD23F);
	}

	/** Blocks all damage while Star Power or Mega is active (except things like /kill and the void). */
	public static void register() {
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) ->
				!(entity.hasEffect(ModEffects.STAR_POWER) || entity.hasEffect(ModEffects.MEGA))
						|| source.is(DamageTypeTags.BYPASSES_INVULNERABILITY));
	}

	@Override
	public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
		return true;
	}

	@Override
	public boolean applyEffectTick(LivingEntity entity, int amplifier) {
		if (!(entity.level() instanceof ServerLevel level)) {
			return true;
		}

		level.sendParticles(ParticleTypes.END_ROD, entity.getX(), entity.getY() + 0.9, entity.getZ(), 2, 0.3, 0.5, 0.3, 0.02);

		if (entity instanceof Player player) {
			List<LivingEntity> touching = level.getEntitiesOfClass(
					LivingEntity.class,
					player.getBoundingBox().inflate(0.4),
					other -> other != player && other instanceof Enemy && other.isAlive()
			);

			for (LivingEntity enemy : touching) {
				enemy.hurt(level.damageSources().playerAttack(player), TOUCH_DAMAGE);
			}
		}

		return super.applyEffectTick(entity, amplifier);
	}
}
