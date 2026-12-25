package com.zacmods.pipesandpowerups;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** The effect a Power Shroom gives: grow back to full size and heal up. */
public class PowerUpEffect extends MobEffect {
	protected PowerUpEffect() {
		super(MobEffectCategory.BENEFICIAL, 0xE8402A);
	}

	@Override
	public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
		return true;
	}

	@Override
	public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
		if (entity instanceof Player player) {
			PowerUpHandler.powerUp(level, player);
		}

		return super.applyEffectTick(level, entity, amplifier);
	}
}
