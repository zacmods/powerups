package com.zacmods.pipesandpowerups.block;

import java.util.Locale;

import net.minecraft.util.StringRepresentable;

/** The pictures a flag can show. Right-click a flag to switch to the next one. */
public enum FlagDesign implements StringRepresentable {
	EMERALD,
	STAR,
	QUESTION,
	SHROOM,
	COIN,
	PIPE,
	CHECKERED,
	FIRE;

	@Override
	public String getSerializedName() {
		return name().toLowerCase(Locale.ROOT);
	}

	public FlagDesign next() {
		FlagDesign[] all = values();
		return all[(ordinal() + 1) % all.length];
	}
}
