package com.zacmods.pipesandpowerups;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

/**
 * The mod's own 8-bit sounds. The .ogg files are in assets/pipesandpowerups/sounds/
 * and are listed in assets/pipesandpowerups/sounds.json.
 */
public final class ModSounds {
	public static final SoundEvent COIN = register("coin");
	public static final SoundEvent PRIZE = register("prize");
	public static final SoundEvent POWER_UP = register("power_up");
	public static final SoundEvent SHRINK = register("shrink");
	public static final SoundEvent WARP = register("warp");
	public static final SoundEvent BUMP = register("bump");
	public static final SoundEvent BRICK_BREAK = register("brick_break");
	public static final SoundEvent STOMP = register("stomp");
	public static final SoundEvent FIREBALL = register("fireball");
	public static final SoundEvent SPRING = register("spring");
	public static final SoundEvent POUND_SPIN = register("pound_spin");
	public static final SoundEvent GROUND_POUND = register("ground_pound");
	public static final SoundEvent ONE_UP = register("one_up");
	public static final SoundEvent REVEAL = register("reveal");
	public static final SoundEvent MEGA = register("mega");
	public static final SoundEvent MEGA_END = register("mega_end");
	public static final SoundEvent BEANSTALK = register("beanstalk");
	public static final SoundEvent FLAGPOLE = register("flagpole");
	public static final SoundEvent PROPELLER = register("propeller");
	public static final SoundEvent STAR_THEME = register("star_theme");
	public static final SoundEvent MINI = register("mini");
	public static final SoundEvent MINI_END = register("mini_end");

	private ModSounds() {
	}

	private static SoundEvent register(String name) {
		ResourceLocation id = PipesAndPowerUps.id(name);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	public static void initialize() {
		// Loading this class runs the static registrations above.
	}
}
