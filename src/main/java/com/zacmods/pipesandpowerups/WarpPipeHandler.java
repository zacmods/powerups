package com.zacmods.pipesandpowerups;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;

import com.zacmods.pipesandpowerups.block.WarpPipeOpeningBlock;

/**
 * Warp pipes. Crouch (hold sneak) for a moment while standing on top of an upward pipe opening,
 * or while standing right in front of a sideways one, and you come out of the other end of the pipe.
 *
 * A normal (green) opening has no hidden link: the mod simply follows the connected
 * warp pipe blocks to find the opening farthest away. That means pipes you build yourself
 * work too, in any shape, as long as the pipe blocks touch each other.
 *
 * Right-click an opening with a dye to color it. A colored opening instead takes you to the
 * nearest other opening of the same color, however far away (in the same world).
 */
public final class WarpPipeHandler {
	/** How many ticks you need to crouch before warping (20 ticks = 1 second). */
	private static final int CROUCH_TICKS_TO_WARP = 8;

	/** The biggest pipe (in blocks) the mod will follow. */
	private static final int MAX_PIPE_BLOCKS = 4096;

	private static final Map<UUID, Integer> CROUCH_TICKS = new HashMap<>();

	/** Players who just warped must let go of sneak before they can warp again. */
	private static final Set<UUID> MUST_RELEASE_SNEAK = new HashSet<>();

	private WarpPipeHandler() {
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				tickPlayer(player);
			}
		});

		// Dyeing a pipe opening colors the whole mouth and adds it to the color network.
		UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
			BlockPos pos = hitResult.getBlockPos();
			BlockState state = level.getBlockState(pos);
			ItemStack held = player.getItemInHand(hand);
			PipeColor color = PipeColor.fromDye(held);

			if (color == null || player.isSpectator() || !player.mayBuild() || !state.is(ModBlocks.WARP_PIPE_OPENING)) {
				return InteractionResult.PASS;
			}

			if (level instanceof ServerLevel serverLevel) {
				Direction facing = state.getValue(WarpPipeOpeningBlock.FACING);

				for (BlockPos part : mouthOf(serverLevel, pos, facing)) {
					BlockState partState = serverLevel.getBlockState(part);
					serverLevel.setBlock(part, partState.setValue(WarpPipeOpeningBlock.COLOR, color), Block.UPDATE_ALL);
				}

				PipeNetwork.get(serverLevel).add(color, pos);
				held.consume(1, player);
				serverLevel.playSound(null, pos, ModSounds.REVEAL, SoundSource.BLOCKS, 1.0F, 1.0F);
			}

			return InteractionResult.SUCCESS;
		});

		ServerPlayerEvents.LEAVE.register(player -> {
			CROUCH_TICKS.remove(player.getUUID());
			MUST_RELEASE_SNEAK.remove(player.getUUID());
		});
	}

	private static void tickPlayer(ServerPlayer player) {
		UUID uuid = player.getUUID();

		if (!player.isShiftKeyDown()) {
			CROUCH_TICKS.remove(uuid);
			MUST_RELEASE_SNEAK.remove(uuid);
			return;
		}

		if (MUST_RELEASE_SNEAK.contains(uuid) || player.isSpectator() || !player.isAlive() || player.isPassenger()) {
			return;
		}

		ServerLevel level = (ServerLevel) player.level();
		BlockPos opening = findOpeningAtPlayer(level, player);

		if (opening == null) {
			CROUCH_TICKS.remove(uuid);
			return;
		}

		int ticks = CROUCH_TICKS.merge(uuid, 1, Integer::sum);

		if (ticks >= CROUCH_TICKS_TO_WARP) {
			CROUCH_TICKS.remove(uuid);
			MUST_RELEASE_SNEAK.add(uuid);
			warp(level, player, opening);
		}
	}

	public static boolean isPipePart(BlockState state) {
		return state.is(ModBlocks.WARP_PIPE) || state.is(ModBlocks.WARP_PIPE_OPENING);
	}

	private static boolean isOpeningFacing(BlockState state, Direction facing) {
		return state.is(ModBlocks.WARP_PIPE_OPENING) && state.getValue(WarpPipeOpeningBlock.FACING) == facing;
	}

	/** Finds a pipe opening the player is standing on, under, or in front of. */
	private static BlockPos findOpeningAtPlayer(ServerLevel level, ServerPlayer player) {
		AABB box = player.getBoundingBox();

		BlockPos below = BlockPos.containing(player.getX(), box.minY - 0.1, player.getZ());
		if (player.onGround() && isOpeningFacing(level.getBlockState(below), Direction.UP)) {
			return below;
		}

		BlockPos above = BlockPos.containing(player.getX(), box.maxY + 0.1, player.getZ());
		if (isOpeningFacing(level.getBlockState(above), Direction.DOWN)) {
			return above;
		}

		BlockPos feet = BlockPos.containing(player.getX(), box.minY + 0.1, player.getZ());
		for (int dy = 0; dy <= 1; dy++) {
			for (Direction direction : Direction.Plane.HORIZONTAL) {
				BlockPos pos = feet.above(dy).relative(direction);

				if (isOpeningFacing(level.getBlockState(pos), direction.getOpposite())) {
					return pos;
				}
			}
		}

		return null;
	}

	private static void warp(ServerLevel level, ServerPlayer player, BlockPos start) {
		Direction startFacing = level.getBlockState(start).getValue(WarpPipeOpeningBlock.FACING);
		PipeColor startColor = level.getBlockState(start).getValue(WarpPipeOpeningBlock.COLOR);

		if (startColor != PipeColor.NONE) {
			warpByColor(level, player, start, startFacing, startColor);
			return;
		}

		// 1. Walk through every pipe block connected to this opening, remembering how far each one is.
		Map<BlockPos, Integer> distance = new HashMap<>();
		ArrayDeque<BlockPos> queue = new ArrayDeque<>();
		distance.put(start, 0);
		queue.add(start);

		while (!queue.isEmpty() && distance.size() < MAX_PIPE_BLOCKS) {
			BlockPos pos = queue.poll();
			int next = distance.get(pos) + 1;

			for (Direction direction : Direction.values()) {
				BlockPos neighbor = pos.relative(direction);

				if (!distance.containsKey(neighbor) && isPipePart(level.getBlockState(neighbor))) {
					distance.put(neighbor, next);
					queue.add(neighbor);
				}
			}
		}

		// 2. The opening we are standing at may be several blocks wide (a 2x2 pipe). Skip all of those.
		Set<BlockPos> startMouth = new HashSet<>(mouthOf(level, start, startFacing));

		// 3. The exit is the opening farthest along the pipe.
		BlockPos exit = null;
		int bestDistance = -1;

		for (Map.Entry<BlockPos, Integer> entry : distance.entrySet()) {
			BlockPos pos = entry.getKey();

			if (!startMouth.contains(pos) && entry.getValue() > bestDistance && level.getBlockState(pos).is(ModBlocks.WARP_PIPE_OPENING)) {
				exit = pos;
				bestDistance = entry.getValue();
			}
		}

		if (exit == null) {
			player.displayClientMessage(Component.translatable("message.pipesandpowerups.dead_end"), true);
			return;
		}

		travel(level, player, exit);
	}

	/** Colored pipes: go to the nearest other opening of the same color. */
	private static void warpByColor(ServerLevel level, ServerPlayer player, BlockPos start, Direction startFacing, PipeColor color) {
		PipeNetwork network = PipeNetwork.get(level);
		Set<BlockPos> startMouth = new HashSet<>(mouthOf(level, start, startFacing));

		// Make sure this pipe is remembered too, so others can find it.
		network.add(color, start);

		List<BlockPos> candidates = network.positions(color);
		candidates.removeIf(startMouth::contains);
		candidates.sort((a, b) -> Double.compare(a.distSqr(start), b.distSqr(start)));

		for (BlockPos candidate : candidates) {
			BlockState state = level.getBlockState(candidate);

			if (state.is(ModBlocks.WARP_PIPE_OPENING) && state.getValue(WarpPipeOpeningBlock.COLOR) == color) {
				travel(level, player, candidate);
				return;
			}

			network.remove(color, candidate); // broken or recolored since
		}

		player.displayClientMessage(Component.translatable("message.pipesandpowerups.no_color_partner",
				Component.translatable("pipe_color.pipesandpowerups." + color.getSerializedName())), true);
	}

	/** Moves the player out of the pipe mouth that {@code exit} belongs to. */
	private static void travel(ServerLevel level, ServerPlayer player, BlockPos exit) {
		Direction exitFacing = level.getBlockState(exit).getValue(WarpPipeOpeningBlock.FACING);
		List<BlockPos> exitMouth = mouthOf(level, exit, exitFacing);
		Vec3 destination = exitPoint(level, exitMouth, exitFacing);

		float yaw = exitFacing.getAxis().isHorizontal() ? exitFacing.toYRot() : player.getYRot();

		level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.WARP, SoundSource.PLAYERS, 1.0F, 1.0F);
		level.sendParticles(ParticleTypes.POOF, player.getX(), player.getY() + 0.5, player.getZ(), 10, 0.3, 0.3, 0.3, 0.02);

		player.teleport(new TeleportTransition(level, destination, Vec3.ZERO, yaw, player.getXRot(), TeleportTransition.DO_NOTHING));
		player.resetFallDistance();

		level.playSound(null, destination.x, destination.y, destination.z, ModSounds.WARP, SoundSource.PLAYERS, 1.0F, 1.0F);
		level.sendParticles(ParticleTypes.POOF, destination.x, destination.y + 0.5, destination.z, 10, 0.3, 0.3, 0.3, 0.02);
	}

	/** All openings that face the same way and sit side by side with {@code start}, forming one pipe mouth. */
	private static List<BlockPos> mouthOf(ServerLevel level, BlockPos start, Direction facing) {
		List<BlockPos> mouth = new ArrayList<>();
		Set<BlockPos> seen = new HashSet<>();
		ArrayDeque<BlockPos> queue = new ArrayDeque<>();
		seen.add(start);
		queue.add(start);

		while (!queue.isEmpty() && mouth.size() < 16) {
			BlockPos pos = queue.poll();
			mouth.add(pos);

			for (Direction direction : Direction.values()) {
				if (direction.getAxis() == facing.getAxis()) {
					continue; // stay in the same flat layer
				}

				BlockPos neighbor = pos.relative(direction);

				if (seen.add(neighbor) && isOpeningFacing(level.getBlockState(neighbor), facing)) {
					queue.add(neighbor);
				}
			}
		}

		return mouth;
	}

	/** Where to put the player's feet when coming out of a pipe mouth. */
	private static Vec3 exitPoint(ServerLevel level, List<BlockPos> mouth, Direction facing) {
		double x = 0;
		double z = 0;
		int minY = Integer.MAX_VALUE;
		int maxY = Integer.MIN_VALUE;

		for (BlockPos pos : mouth) {
			x += pos.getX() + 0.5;
			z += pos.getZ() + 0.5;
			minY = Math.min(minY, pos.getY());
			maxY = Math.max(maxY, pos.getY());
		}

		x /= mouth.size();
		z /= mouth.size();

		double y;

		switch (facing) {
			case UP -> y = maxY + 1;
			case DOWN -> y = minY - 2;
			default -> {
				x += facing.getStepX();
				z += facing.getStepZ();
				y = minY;
			}
		}

		// Don't put the player inside a wall: nudge upward if needed.
		for (int i = 0; i < 3; i++) {
			BlockPos feet = BlockPos.containing(x, y, z);

			if (!level.getBlockState(feet).isSolid() && !level.getBlockState(feet.above()).isSolid()) {
				break;
			}

			y += 1;
		}

		return new Vec3(x, y, z);
	}
}
