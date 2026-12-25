package com.zacmods.pipesandpowerups;

import java.util.Locale;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;

/** The color of a warp pipe opening. NONE = a normal green pipe. The rest match Minecraft's 16 dye colors. */
public enum PipeColor implements StringRepresentable {
	NONE,
	WHITE,
	ORANGE,
	MAGENTA,
	LIGHT_BLUE,
	YELLOW,
	LIME,
	PINK,
	GRAY,
	LIGHT_GRAY,
	CYAN,
	PURPLE,
	BLUE,
	BROWN,
	GREEN,
	RED,
	BLACK;

	@Override
	public String getSerializedName() {
		return name().toLowerCase(Locale.ROOT);
	}

	/** The color a dye item paints, or null if the item isn't a dye. */
	public static PipeColor fromDye(ItemStack stack) {
		if (!(stack.getItem() instanceof DyeItem dyeItem)) {
			return null;
		}

		DyeColor dye = dyeItem.getDyeColor();

		for (PipeColor color : values()) {
			if (color.getSerializedName().equals(dye.getSerializedName())) {
				return color;
			}
		}

		return null;
	}
}
