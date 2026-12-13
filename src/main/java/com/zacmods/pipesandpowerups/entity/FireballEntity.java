package com.zacmods.pipesandpowerups.entity;

import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import com.zacmods.pipesandpowerups.ModEntities;

/**
 * The fireball thrown with a Fire Flower. It bounces along the ground a few times,
 * hurts and sets fire to whatever it hits, and never sets blocks on fire.
 */
public class FireballEntity extends ThrowableItemProjectile {
	private static final int MAX_BOUNCES = 4;
	private static final float DAMAGE = 6.0F;

	private int bounces = 0;

	public FireballEntity(EntityType<? extends ThrowableItemProjectile> type, Level level) {
		super(type, level);
	}

	public FireballEntity(Level level, LivingEntity owner, ItemStack itemStack) {
		super(ModEntities.FIREBALL, owner, level, itemStack);
	}

	@Override
	protected Item getDefaultItem() {
		return Items.FIRE_CHARGE;
	}

	@Override
	public void tick() {
		super.tick();

		if (level().isClientSide()) {
			level().addParticle(ParticleTypes.FLAME, getX(), getY() + 0.1, getZ(), 0.0, 0.0, 0.0);
		} else if (tickCount > 100 || isInWater()) {
			fizzle();
		}
	}

	@Override
	protected void onHitBlock(BlockHitResult hitResult) {
		super.onHitBlock(hitResult);

		// Bounce off the ground (on both sides, so the bounce looks smooth).
		if (hitResult.getDirection() == Direction.UP && bounces < MAX_BOUNCES) {
			bounces++;
			Vec3 motion = getDeltaMovement();
			setDeltaMovement(new Vec3(motion.x, 0.3, motion.z));
			return;
		}

		if (!level().isClientSide()) {
			fizzle();
		}
	}

	@Override
	protected void onHitEntity(EntityHitResult hitResult) {
		super.onHitEntity(hitResult);

		if (level() instanceof ServerLevel serverLevel) {
			Entity target = hitResult.getEntity();
			DamageSource source = getOwner() instanceof Player player
					? serverLevel.damageSources().playerAttack(player)
					: serverLevel.damageSources().generic();

			// Only set things on fire that the hit was allowed to hurt (so no burning players when PvP is off).
			if (target.hurtServer(serverLevel, source, DAMAGE)) {
				target.igniteForSeconds(4);
			}

			discard();
		}
	}

	private void fizzle() {
		level().playSound(null, getX(), getY(), getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.NEUTRAL, 0.4F, 1.6F);
		discard();
	}
}
