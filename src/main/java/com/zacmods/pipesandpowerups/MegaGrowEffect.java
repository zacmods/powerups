package com.zacmods.pipesandpowerups;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * A one-tick, invisible helper effect given by eating a Mega Mushroom. It just tells
 * MegaEffect "this player ate one", and MegaEffect grows them one size step.
 */
public class MegaGrowEffect extends MobEffect {
	protected MegaGrowEffect() {
		super(MobEffectCategory.BENEFICIAL, 0xFF7A1A);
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

		if (entity instanceof Player player) {
			MegaEffect.requestGrow(player);
		}

		return super.applyEffectTick(entity, amplifier);
	}
}
