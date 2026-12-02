package com.pipesandpowerups;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * Mega (from a Mega Mushroom): double size, can't be hurt, crashes through leaves and
 * Bonk Bricks, and knocks out monsters you walk into. Size goes back to normal when it ends.
 */
public class MegaEffect extends MobEffect {
	private static final float TOUCH_DAMAGE = 20.0F;
	private static final int MAX_BLOCKS_PER_TICK = 24;

	protected MegaEffect() {
		super(MobEffectCategory.BENEFICIAL, 0xFF7A1A);
		// +1.0 on a normal size of 1.0 = double size. Minecraft removes this when the effect ends.
		addAttributeModifier(Attributes.SCALE, PipesAndPowerUps.id("mega_size"), 1.0, AttributeModifier.Operation.ADD_VALUE);
	}

	@Override
	public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
		return true;
	}

	@Override
	public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
		if (entity instanceof Player player) {
			// A small player who goes Mega comes back full size afterwards.
			PowerUpHandler.unshrink(player);

			// Crash through leaves and bricks in the way.
			AABB reach = player.getBoundingBox().inflate(0.3, 0.0, 0.3);
			List<BlockPos> toBreak = new ArrayList<>();

			for (BlockPos pos : BlockPos.betweenClosed(
					BlockPos.containing(reach.minX, reach.minY + 0.1, reach.minZ),
					BlockPos.containing(reach.maxX, reach.maxY, reach.maxZ))) {
				BlockState state = level.getBlockState(pos);

				if (state.is(BlockTags.LEAVES) || state.is(ModBlocks.BONK_BRICKS)) {
					toBreak.add(pos.immutable());

					if (toBreak.size() >= MAX_BLOCKS_PER_TICK) {
						break;
					}
				}
			}

			for (BlockPos pos : toBreak) {
				level.destroyBlock(pos, true);
			}

			List<LivingEntity> touching = level.getEntitiesOfClass(
					LivingEntity.class,
					player.getBoundingBox().inflate(0.4),
					other -> other != player && other instanceof Enemy && other.isAlive()
			);

			for (LivingEntity enemy : touching) {
				enemy.hurtServer(level, level.damageSources().playerAttack(player), TOUCH_DAMAGE);
			}
		}

		return super.applyEffectTick(level, entity, amplifier);
	}
}
