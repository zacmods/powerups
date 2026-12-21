package com.zacmods.pipesandpowerups;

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

	/** Mega: 2x, 4x or 8x size (1, 2 or 3 Mega Mushrooms) for 15 seconds, and can't be hurt. */
	public static final Holder<MobEffect> MEGA = Registry.registerForHolder(
			BuiltInRegistries.MOB_EFFECT, PipesAndPowerUps.id("mega"), new MegaEffect()
	);

	/** A one-tick helper from eating a Mega Mushroom: grows you one Mega size step (up to 3). */
	public static final Holder<MobEffect> MEGA_GROW = Registry.registerForHolder(
			BuiltInRegistries.MOB_EFFECT, PipesAndPowerUps.id("mega_grow"), new MegaGrowEffect()
	);

	/** Mini: quarter size for 20 seconds, floaty jumps, no fall damage. Ends the first time you're hurt. */
	public static final Holder<MobEffect> MINI = Registry.registerForHolder(
			BuiltInRegistries.MOB_EFFECT, PipesAndPowerUps.id("mini"), new MiniEffect()
	);

	private ModEffects() {
	}

	public static void initialize() {
		// Loading this class runs the static registration above.
	}
}
