package com.zacmods.pipesandpowerups;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.mojang.serialization.Codec;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Which players are small right now. Saved in its own world file (not on the player), so if the
 * mod is ever removed, nobody is left stuck at half size.
 */
public class SmallPlayers extends SavedData {
	private static final Codec<SmallPlayers> CODEC = UUIDUtil.CODEC.listOf()
			.xmap(SmallPlayers::new, SmallPlayers::toList);

	private static final String NAME = PipesAndPowerUps.MOD_ID + "_small_players";

	private static final SavedData.Factory<SmallPlayers> FACTORY = new SavedData.Factory<>(SmallPlayers::new, SmallPlayers::load, null);

	private final Set<UUID> small = new HashSet<>();

	public SmallPlayers() {
	}

	private SmallPlayers(List<UUID> saved) {
		small.addAll(saved);
	}

	private List<UUID> toList() {
		return new ArrayList<>(small);
	}

	/** One list for the whole server, kept with the Overworld's data. */
	public static SmallPlayers get(MinecraftServer server) {
		return server.overworld().getDataStorage().computeIfAbsent(FACTORY, NAME);
	}

	public boolean contains(UUID uuid) {
		return small.contains(uuid);
	}

	public void add(UUID uuid) {
		if (small.add(uuid)) {
			setDirty();
		}
	}

	public boolean remove(UUID uuid) {
		if (small.remove(uuid)) {
			setDirty();
			return true;
		}

		return false;
	}

	private static SmallPlayers load(CompoundTag tag, HolderLookup.Provider registries) {
		if (!tag.contains("data")) {
			return new SmallPlayers();
		}

		return CODEC.parse(NbtOps.INSTANCE, tag.get("data")).result().orElseGet(SmallPlayers::new);
	}

	@Override
	public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
		CODEC.encodeStart(NbtOps.INSTANCE, this).result().ifPresent(data -> tag.put("data", data));
		return tag;
	}
}
