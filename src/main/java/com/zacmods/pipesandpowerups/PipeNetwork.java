package com.zacmods.pipesandpowerups;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Remembers where every colored pipe opening is, per world (Overworld, Nether, ...), so a pipe
 * can find the nearest other pipe of the same color, even far away. Saved with the world.
 * Entries for pipes that were broken or recolored are cleaned up the next time they're looked at.
 */
public class PipeNetwork extends SavedData {
	private static final Codec<PipeNetwork> CODEC = Codec.unboundedMap(Codec.STRING, BlockPos.CODEC.listOf())
			.xmap(PipeNetwork::new, PipeNetwork::toMap);

	private static final String NAME = PipesAndPowerUps.MOD_ID + "_pipe_network";

	private static final SavedData.Factory<PipeNetwork> FACTORY = new SavedData.Factory<>(PipeNetwork::new, PipeNetwork::load, null);

	private final Map<String, List<BlockPos>> pipesByColor = new HashMap<>();

	public PipeNetwork() {
	}

	private PipeNetwork(Map<String, List<BlockPos>> saved) {
		saved.forEach((color, list) -> pipesByColor.put(color, new ArrayList<>(list)));
	}

	private Map<String, List<BlockPos>> toMap() {
		return pipesByColor;
	}

	public static PipeNetwork get(ServerLevel level) {
		return level.getDataStorage().computeIfAbsent(FACTORY, NAME);
	}

	public void add(PipeColor color, BlockPos pos) {
		List<BlockPos> list = pipesByColor.computeIfAbsent(color.getSerializedName(), key -> new ArrayList<>());

		if (!list.contains(pos)) {
			list.add(pos.immutable());
			setDirty();
		}
	}

	/** All remembered openings of a color (a copy, safe to loop over). */
	public List<BlockPos> positions(PipeColor color) {
		return new ArrayList<>(pipesByColor.getOrDefault(color.getSerializedName(), List.of()));
	}

	public void remove(PipeColor color, BlockPos pos) {
		List<BlockPos> list = pipesByColor.get(color.getSerializedName());

		if (list != null && list.remove(pos)) {
			setDirty();
		}
	}

	private static PipeNetwork load(CompoundTag tag, HolderLookup.Provider registries) {
		if (!tag.contains("data")) {
			return new PipeNetwork();
		}

		return CODEC.parse(NbtOps.INSTANCE, tag.get("data")).result().orElseGet(PipeNetwork::new);
	}

	@Override
	public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
		CODEC.encodeStart(NbtOps.INSTANCE, this).result().ifPresent(data -> tag.put("data", data));
		return tag;
	}
}
