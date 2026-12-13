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
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import com.zacmods.pipesandpowerups.ModSounds;
import com.zacmods.pipesandpowerups.ModBlocks;

/**
 * Looks just like Bonk Bricks, but every hit pops out an emerald.
 * After 8 emeralds it turns into an Empty Block.
 */
public class CoinBlock extends Block {
	/** How many times it has been hit so far (0 to 7). */
	public static final IntegerProperty HITS = BlockStateProperties.AGE_7;
	public static final int MAX_HITS = 7;

	public CoinBlock(Properties properties) {
		super(properties);
		registerDefaultState(defaultBlockState().setValue(HITS, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(HITS);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (level instanceof ServerLevel serverLevel) {
			hit(serverLevel, pos, player);
		}

		return InteractionResult.SUCCESS;
	}

	public static void hit(ServerLevel level, BlockPos pos, Entity hitter) {
		BlockState state = level.getBlockState(pos);

		if (!state.is(ModBlocks.COIN_BLOCK)) {
			return;
		}

		int hits = state.getValue(HITS);

		if (hits >= MAX_HITS) {
			level.setBlock(pos, ModBlocks.EMPTY_BLOCK.defaultBlockState(), Block.UPDATE_ALL);
		} else {
			level.setBlock(pos, state.setValue(HITS, hits + 1), Block.UPDATE_ALL);
		}

		double x = pos.getX() + 0.5;
		double z = pos.getZ() + 0.5;
		double towardX = Math.signum(hitter.getX() - x) * 0.08;
		double towardZ = Math.signum(hitter.getZ() - z) * 0.08;

		ItemEntity emerald = new ItemEntity(level, x, pos.getY() + 1.05, z, new ItemStack(Items.EMERALD));
		emerald.setDeltaMovement(new Vec3(towardX, 0.35, towardZ));
		emerald.setDefaultPickUpDelay();
		level.addFreshEntity(emerald);

		level.playSound(null, pos, ModSounds.COIN, SoundSource.BLOCKS, 1.0F, 1.0F);
		level.sendParticles(ParticleTypes.HAPPY_VILLAGER, x, pos.getY() + 1.1, z, 4, 0.2, 0.1, 0.2, 0.0);
	}
}
