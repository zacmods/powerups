package com.zacmods.pipesandpowerups;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import com.zacmods.pipesandpowerups.event.ServerTickEvents;
import com.zacmods.pipesandpowerups.event.ServerPlayerEvents;

/**
 * Mega, from Mega Mushrooms. Each mushroom doubles your size, up to 3 in a row:
 *
 *   mushrooms | size | step up  | jump      | speed | reach | walks through
 *   ----------+------+----------+-----------+-------+-------+--------------------------------------
 *       1     |  x2  | 1 block  | 2.4 blks  | x1.5  |   6   | leaves, grass, flowers, Bonk Bricks
 *       2     |  x4  | 2 blocks | 4.4 blks  | x2    |   9   | + logs, cactus, bamboo, ice, giant mushrooms
 *       3     |  x8  | 4 blocks | 8.2 blks  | x3    |  16   | + dirt, grass blocks, sand, gravel, snow, clay
 *
 * Every mushroom also resets the timer to 15 seconds. While Mega you can't be hurt, monsters you
 * touch get knocked out, and prize blocks you walk into get hit. Crafted blocks (planks, stone,
 * bricks, glass...) and anything with an inventory are never broken, so most builds are safe.
 * When it wears off you go straight back to regular size.
 */
public class MegaEffect extends MobEffect {
	public static final int DURATION_TICKS = 300;
	public static final int MAX_LEVEL = 3;

	private static final float TOUCH_DAMAGE = 20.0F;
	private static final int MAX_BLOCKS_PER_TICK = 64;

	// Per level (index 0 = one mushroom), what gets added on top of normal.
	private static final double[] SIZE_ADD = {1.0, 3.0, 7.0};            // size 1 -> 2, 4, 8
	private static final double[] STEP_ADD = {0.5, 1.5, 3.5};            // step 0.6 -> 1.1, 2.1, 4.1 blocks
	private static final double[] JUMP_ADD = {0.18, 0.43, 0.78};         // jump 0.42 -> 0.6, 0.85, 1.2
	private static final double[] SPEED_MULTIPLY = {0.5, 1.0, 2.0};      // +50%, +100%, +200%
	private static final double[] REACH_ADD = {1.5, 4.5, 11.5};          // block reach 4.5 -> 6, 9, 16

	private static final ResourceLocation SIZE_ID = PipesAndPowerUps.id("mega_size");
	private static final ResourceLocation STEP_ID = PipesAndPowerUps.id("mega_step");
	private static final ResourceLocation JUMP_ID = PipesAndPowerUps.id("mega_jump");
	private static final ResourceLocation SPEED_ID = PipesAndPowerUps.id("mega_speed");
	private static final ResourceLocation BLOCK_REACH_ID = PipesAndPowerUps.id("mega_block_reach");
	private static final ResourceLocation ENTITY_REACH_ID = PipesAndPowerUps.id("mega_entity_reach");

	/** Players who are Mega right now, so we can play a sound when it ends. */
	private static final Set<UUID> MEGA_PLAYERS = new HashSet<>();

	/** Players who just finished eating a Mega Mushroom (set by MegaGrowEffect). */
	private static final Set<UUID> PENDING_GROW = new HashSet<>();

	/** When each player last grew, so one mushroom can never count twice. */
	private static final Map<UUID, Long> LAST_GROW = new HashMap<>();

	protected MegaEffect() {
		super(MobEffectCategory.BENEFICIAL, 0xFF7A1A);
	}

	/** Called by MegaGrowEffect when a Mega Mushroom has been eaten. */
	public static void requestGrow(Player player) {
		PENDING_GROW.add(player.getUUID());
	}

	/** 0 = not Mega, otherwise 1, 2 or 3 (number of mushrooms stacked). */
	public static int megaLevel(LivingEntity entity) {
		MobEffectInstance mega = entity.getEffect(ModEffects.MEGA);
		return mega == null ? 0 : Math.min(MAX_LEVEL, mega.getAmplifier() + 1);
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				UUID uuid = player.getUUID();

				if (PENDING_GROW.remove(uuid)) {
					grow(player);
				}

				int level = megaLevel(player);
				applySizeAndAbilities(player, level);

				if (level > 0) {
					MEGA_PLAYERS.add(uuid);
				} else if (MEGA_PLAYERS.remove(uuid) && !player.hasEffect(ModEffects.MINI)) {
					player.level().playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.MEGA_END, SoundSource.PLAYERS, 1.0F, 1.0F);
				}
			}
		});

		ServerPlayerEvents.LEAVE.register(player -> {
			MEGA_PLAYERS.remove(player.getUUID());
			PENDING_GROW.remove(player.getUUID());
			LAST_GROW.remove(player.getUUID());
		});
	}

	private static void grow(ServerPlayer player) {
		long now = player.level().getGameTime();
		Long last = LAST_GROW.get(player.getUUID());

		if (last != null && now - last >= 0 && now - last < 10) {
			return;
		}

		LAST_GROW.put(player.getUUID(), now);

		int current = megaLevel(player);

		if (current == 0) {
			// First mushroom: like a Power Shroom, back to full size and full health,
			// so you're regular size (not small) when Mega wears off.
			PowerUpHandler.unshrink(player);
			player.setHealth(player.getMaxHealth());
		}

		// Only one size power at a time: going Mega ends Mini.
		player.removeEffect(ModEffects.MINI);

		int next = Math.min(MAX_LEVEL, current + 1);
		player.removeEffect(ModEffects.MEGA);
		player.addEffect(new MobEffectInstance(ModEffects.MEGA, DURATION_TICKS, next - 1));
		player.level().playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.MEGA, SoundSource.PLAYERS, 1.0F, 1.0F);
	}

	/** Makes the player's size, step height, jump, speed and reach match their Mega level (0 = normal). */
	private static void applySizeAndAbilities(ServerPlayer player, int level) {
		int i = level - 1;
		setModifier(player, Attributes.SCALE, SIZE_ID, level == 0 ? 0 : SIZE_ADD[i], AttributeModifier.Operation.ADD_VALUE);
		setModifier(player, Attributes.STEP_HEIGHT, STEP_ID, level == 0 ? 0 : STEP_ADD[i], AttributeModifier.Operation.ADD_VALUE);
		setModifier(player, Attributes.JUMP_STRENGTH, JUMP_ID, level == 0 ? 0 : JUMP_ADD[i], AttributeModifier.Operation.ADD_VALUE);
		setModifier(player, Attributes.MOVEMENT_SPEED, SPEED_ID, level == 0 ? 0 : SPEED_MULTIPLY[i], AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
		setModifier(player, Attributes.BLOCK_INTERACTION_RANGE, BLOCK_REACH_ID, level == 0 ? 0 : REACH_ADD[i], AttributeModifier.Operation.ADD_VALUE);
		setModifier(player, Attributes.ENTITY_INTERACTION_RANGE, ENTITY_REACH_ID, level == 0 ? 0 : REACH_ADD[i], AttributeModifier.Operation.ADD_VALUE);
	}

	/** Adds, changes or (for amount 0) removes one of our modifiers, only when it actually changed. */
	static void setModifier(Player player, Holder<Attribute> attribute, ResourceLocation id, double amount, AttributeModifier.Operation operation) {
		AttributeInstance instance = player.getAttribute(attribute);

		if (instance == null) {
			return;
		}

		AttributeModifier existing = instance.getModifier(id);

		if (amount == 0) {
			if (existing != null) {
				instance.removeModifier(id);
			}

			return;
		}

		if (existing != null && existing.amount() == amount) {
			return;
		}

		if (existing != null) {
			instance.removeModifier(id);
		}

		instance.addTransientModifier(new AttributeModifier(id, amount, operation));
	}

	/** Which blocks a Mega player smashes just by walking into them. */
	private static boolean canSmash(BlockState state, int level) {
		if (state.isAir() || !state.getFluidState().isEmpty() || state.hasBlockEntity()) {
			return false;
		}

		boolean small = state.is(BlockTags.LEAVES)
				|| state.is(BlockTags.FLOWERS)
				|| state.is(ModBlocks.BONK_BRICKS)
				|| state.canBeReplaced(); // tall grass, ferns, snow layers, vines...

		if (small) {
			return true;
		}

		boolean medium = state.is(BlockTags.LOGS)
				|| state.is(Blocks.CACTUS)
				|| state.is(Blocks.BAMBOO)
				|| state.is(Blocks.ICE)
				|| state.is(Blocks.BROWN_MUSHROOM_BLOCK)
				|| state.is(Blocks.RED_MUSHROOM_BLOCK)
				|| state.is(Blocks.MUSHROOM_STEM);

		if (medium) {
			return level >= 2;
		}

		boolean ground = state.is(BlockTags.DIRT)
				|| state.is(BlockTags.SAND)
				|| state.is(Blocks.GRAVEL)
				|| state.is(Blocks.SNOW_BLOCK)
				|| state.is(Blocks.CLAY);

		return ground && level >= 3;
	}

	/** Logs and bricks drop as items; everything else just disappears (so there aren't piles of items everywhere). */
	private static boolean dropsItem(BlockState state) {
		return state.is(BlockTags.LOGS) || state.is(ModBlocks.BONK_BRICKS);
	}

	@Override
	public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
		return true;
	}

	@Override
	public boolean applyEffectTick(LivingEntity entity, int amplifier) {
		if (!(entity.level() instanceof ServerLevel level)) {
			return true;
		}

		if (entity instanceof Player player) {
			int megaLevel = Math.min(MAX_LEVEL, amplifier + 1);

			// Everything in the player's body, from the feet up (not the ground under them).
			AABB body = player.getBoundingBox().inflate(0.3, 0.0, 0.3);
			List<BlockPos> toSmash = new ArrayList<>();
			List<BlockPos> prizeBlocks = new ArrayList<>();

			for (BlockPos pos : BlockPos.betweenClosed(
					BlockPos.containing(body.minX, body.minY + 0.1, body.minZ),
					BlockPos.containing(body.maxX, body.maxY, body.maxZ))) {
				BlockState state = level.getBlockState(pos);

				if (BlockHits.isPunchable(state) || state.is(ModBlocks.HIDDEN_BLOCK)) {
					prizeBlocks.add(pos.immutable());
				} else if (canSmash(state, megaLevel) && toSmash.size() < MAX_BLOCKS_PER_TICK && BreakRules.canBreak(level, player, pos)) {
					toSmash.add(pos.immutable());
				}
			}

			for (BlockPos pos : prizeBlocks) {
				BlockHits.hit(level, pos, player);
			}

			for (BlockPos pos : toSmash) {
				level.destroyBlock(pos, dropsItem(level.getBlockState(pos)));
			}

			List<LivingEntity> touching = level.getEntitiesOfClass(
					LivingEntity.class,
					player.getBoundingBox().inflate(0.4),
					other -> other != player && other instanceof Enemy && other.isAlive()
			);

			for (LivingEntity enemy : touching) {
				enemy.hurt(level.damageSources().playerAttack(player), TOUCH_DAMAGE);
			}
		}

		return super.applyEffectTick(entity, amplifier);
	}
}
