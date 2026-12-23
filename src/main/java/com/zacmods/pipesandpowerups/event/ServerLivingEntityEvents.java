package com.zacmods.pipesandpowerups.event;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

/** Damage callbacks for any living entity, on the server. Fired by {@link NeoForgeEvents}. */
public final class ServerLivingEntityEvents {
	/** An entity is about to be hurt. Return false to cancel the damage. */
	public static final Listeners<AllowDamage> ALLOW_DAMAGE = new Listeners<>();

	/** An entity was hurt. */
	public static final Listeners<AfterDamage> AFTER_DAMAGE = new Listeners<>();

	private ServerLivingEntityEvents() {
	}

	@FunctionalInterface
	public interface AllowDamage {
		boolean allowDamage(LivingEntity entity, DamageSource source, float amount);
	}

	@FunctionalInterface
	public interface AfterDamage {
		void afterDamage(LivingEntity entity, DamageSource source, float baseDamageTaken, float damageTaken, boolean blocked);
	}
}
