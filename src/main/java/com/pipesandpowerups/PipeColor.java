package com.pipesandpowerups;

import java.util.Locale;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** The color of a warp pipe opening. NONE = a normal green pipe. */
public enum PipeColor implements StringRepresentable {
	NONE(null),
	WHITE(Items.WHITE_DYE),
	ORANGE(Items.ORANGE_DYE),
	MAGENTA(Items.MAGENTA_DYE),
	LIGHT_BLUE(Items.LIGHT_BLUE_DYE),
	YELLOW(Items.YELLOW_DYE),
	LIME(Items.LIME_DYE),
	PINK(Items.PINK_DYE),
	GRAY(Items.GRAY_DYE),
	LIGHT_GRAY(Items.LIGHT_GRAY_DYE),
	CYAN(Items.CYAN_DYE),
	PURPLE(Items.PURPLE_DYE),
	BLUE(Items.BLUE_DYE),
	BROWN(Items.BROWN_DYE),
	GREEN(Items.GREEN_DYE),
	RED(Items.RED_DYE),
	BLACK(Items.BLACK_DYE);

	private final Item dye;

	PipeColor(Item dye) {
		this.dye = dye;
	}

	@Override
	public String getSerializedName() {
		return name().toLowerCase(Locale.ROOT);
	}

	/** The color a dye item paints, or null if the item isn't a dye. */
	public static PipeColor fromDye(ItemStack stack) {
		for (PipeColor color : values()) {
			if (color.dye != null && stack.is(color.dye)) {
				return color;
			}
		}

		return null;
	}
}
