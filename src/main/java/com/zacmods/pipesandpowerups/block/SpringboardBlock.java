package com.zacmods.pipesandpowerups.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import com.zacmods.pipesandpowerups.ModSounds;
import com.zacmods.pipesandpowerups.FallDamageGuard;

/**
 * Step on it and you're launched high into the air. Crouch to stand on it without bouncing.
 * Landing on a springboard, or landing anywhere soon after a launch, never causes fall damage.
 */
public class SpringboardBlock extends Block {
	/** Upward speed of a launch. About 0.42 is a normal jump; 1.15 sends you about 6 blocks up. */
	public static final double LAUNCH_SPEED = 1.15;

	public SpringboardBlock(Properties properties) {
		super(properties);
	}

	@Override
	public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
		if (!entity.isShiftKeyDown()) {
			Vec3 motion = entity.getDeltaMovement();
			entity.setDeltaMovement(new Vec3(motion.x, LAUNCH_SPEED, motion.z));

			if (!level.isClientSide()) {
				entity.resetFallDistance();

				if (entity instanceof ServerPlayer player) {
					FallDamageGuard.protect(player, 100);
				}

				level.playSound(null, pos, ModSounds.SPRING, SoundSource.BLOCKS, 1.0F, 1.0F);
			}
		}

		super.stepOn(level, pos, state, entity);
	}
}
