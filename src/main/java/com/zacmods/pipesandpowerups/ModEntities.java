package com.zacmods.pipesandpowerups;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

import com.zacmods.pipesandpowerups.entity.FireballEntity;

public final class ModEntities {
	private static final ResourceKey<EntityType<?>> FIREBALL_KEY = ResourceKey.create(Registries.ENTITY_TYPE, PipesAndPowerUps.id("fireball"));

	public static final EntityType<FireballEntity> FIREBALL = Registry.register(
			BuiltInRegistries.ENTITY_TYPE,
			FIREBALL_KEY,
			EntityType.Builder.<FireballEntity>of(FireballEntity::new, MobCategory.MISC)
					.sized(0.3F, 0.3F)
					.clientTrackingRange(4)
					.updateInterval(2)
					// Fireballs only live a few seconds, so they aren't saved with the world. On 1.21.1 this
					// also skips the vanilla data fixer lookup, which logs an error for every modded entity.
					.noSave()
					.build(FIREBALL_KEY.location().toString())
	);

	private ModEntities() {
	}

	public static void initialize() {
		// Loading this class runs the static registration above.
	}
}
