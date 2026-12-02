package com.pipesandpowerups;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;

public final class ModEffects {
	/** Given for one second by eating a Power Shroom. */
	public static final Holder<MobEffect> POWER_UP = Registry.registerForHolder(
			BuiltInRegistries.MOB_EFFECT, PipesAndPowerUps.id("power_up"), new PowerUpEffect()
	);

	/** Given for 10 seconds by a Star: can't be hurt, and monsters you touch get knocked out. */
	public static final Holder<MobEffect> STAR_POWER = Registry.registerForHolder(
			BuiltInRegistries.MOB_EFFECT, PipesAndPowerUps.id("star_power"), new StarPowerEffect()
	);

	/** Given for 15 seconds by a Mega Mushroom: double size and can't be hurt. */
	public static final Holder<MobEffect> MEGA = Registry.registerForHolder(
			BuiltInRegistries.MOB_EFFECT, PipesAndPowerUps.id("mega"), new MegaEffect()
	);

	private ModEffects() {
	}

	public static void initialize() {
		// Loading this class runs the static registration above.
	}
}
