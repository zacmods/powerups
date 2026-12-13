package com.zacmods.pipesandpowerups.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import com.zacmods.pipesandpowerups.ModSounds;
import com.zacmods.pipesandpowerups.ModBlocks;
import com.zacmods.pipesandpowerups.QuestionBlockRewards;

public class QuestionBlock extends Block {
	public QuestionBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (level instanceof ServerLevel serverLevel) {
			hit(serverLevel, pos, player);
		}

		return InteractionResult.SUCCESS;
	}

	/**
	 * Pops a prize out of the question block at {@code pos} and turns it into an empty block.
	 * Called when a player jumps into it from below, punches it or right-clicks it.
	 */
	public static void hit(ServerLevel level, BlockPos pos, Entity hitter) {
		if (!level.getBlockState(pos).is(ModBlocks.QUESTION_BLOCK)) {
			return;
		}

		level.setBlock(pos, ModBlocks.EMPTY_BLOCK.defaultBlockState(), Block.UPDATE_ALL);
		popPrize(level, pos, hitter, QuestionBlockRewards.roll(level.getRandom()));
	}

	/** Throws {@code prize} up out of the top of the block at {@code pos}, toward {@code hitter}. */
	public static void popPrize(ServerLevel level, BlockPos pos, Entity hitter, ItemStack prize) {

		// Throw the prize up out of the top of the block and toward whoever hit it,
		// so it lands near them instead of staying on top of the block.
		double centerX = pos.getX() + 0.5;
		double centerZ = pos.getZ() + 0.5;
		double towardX = hitter.getX() - centerX;
		double towardZ = hitter.getZ() - centerZ;
		double length = Math.sqrt(towardX * towardX + towardZ * towardZ);

		if (length < 0.2) {
			double angle = level.getRandom().nextDouble() * Math.PI * 2.0;
			towardX = Math.cos(angle);
			towardZ = Math.sin(angle);
		} else {
			towardX /= length;
			towardZ /= length;
		}

		ItemEntity itemEntity = new ItemEntity(level, centerX, pos.getY() + 1.05, centerZ, prize);
		itemEntity.setDeltaMovement(new Vec3(towardX * 0.18, 0.38, towardZ * 0.18));
		itemEntity.setDefaultPickUpDelay();
		level.addFreshEntity(itemEntity);

		level.playSound(null, pos, prize.is(Items.EMERALD) ? ModSounds.COIN : ModSounds.PRIZE, SoundSource.BLOCKS, 1.0F, 1.0F);
		level.sendParticles(ParticleTypes.HAPPY_VILLAGER, centerX, pos.getY() + 1.1, centerZ, 8, 0.3, 0.2, 0.3, 0.0);
	}
}
