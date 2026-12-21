package com.zacmods.pipesandpowerups;

import java.util.List;

import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;

/**
 * What can pop out of a question block.
 *
 * To add a new prize, add a line inside rewards() (question blocks) or hiddenRewards() (hidden blocks) below: the item, the smallest and largest
 * amount, and a weight (bigger weight = more common).
 *
 * A line with Items.POTION gives one random potion from POTIONS below. Add or remove potions there.
 */
public final class QuestionBlockRewards {
	private record Reward(Item item, int min, int max, int weight) {
	}

	/** The potions a question block can give. All helpful ones: a prize should never hurt you. */
	private static final List<Holder<Potion>> POTIONS = List.of(
			Potions.SWIFTNESS,
			Potions.LEAPING,
			Potions.HEALING,
			Potions.REGENERATION,
			Potions.STRENGTH,
			Potions.FIRE_RESISTANCE,
			Potions.NIGHT_VISION,
			Potions.WATER_BREATHING,
			Potions.SLOW_FALLING,
			Potions.INVISIBILITY
	);

	// Weights add up to 135, so a weight of 1 is about 1 block in 135.
	private static List<Reward> rewards() {
		return List.of(
				new Reward(Items.EMERALD, 1, 3, 34),
				new Reward(ModItems.POWER_SHROOM, 1, 1, 20),
				new Reward(ModItems.FIRE_FLOWER, 1, 1, 13),
				new Reward(Items.GOLD_NUGGET, 2, 6, 12),
				new Reward(Items.LAPIS_LAZULI, 2, 5, 10),
				new Reward(Items.POTION, 1, 1, 8), // one random potion from POTIONS
				new Reward(Items.EMERALD, 5, 8, 8), // jackpot!
				new Reward(ModItems.STAR, 1, 1, 6),
				new Reward(Items.GOLD_INGOT, 1, 2, 6),
				new Reward(ModItems.MEGA_MUSHROOM, 1, 1, 5),
				new Reward(ModItems.MINI_MUSHROOM, 1, 1, 4),
				new Reward(ModItems.ONE_UP, 1, 1, 4),
				new Reward(Items.GOLDEN_APPLE, 1, 1, 4),
				new Reward(Items.ENCHANTED_GOLDEN_APPLE, 1, 1, 1) // very rare
		);
	}

	/** Hidden blocks are hard to find, so they hold the best prizes. */
	private static List<Reward> hiddenRewards() {
		return List.of(
				new Reward(ModItems.ONE_UP, 1, 1, 40),
				new Reward(ModItems.STAR, 1, 1, 20),
				new Reward(ModItems.MEGA_MUSHROOM, 1, 1, 15),
				new Reward(ModItems.MINI_MUSHROOM, 1, 1, 10),
				new Reward(Items.EMERALD, 5, 8, 25)
		);
	}

	private QuestionBlockRewards() {
	}

	public static ItemStack roll(RandomSource random) {
		return roll(random, rewards());
	}

	public static ItemStack rollHidden(RandomSource random) {
		return roll(random, hiddenRewards());
	}

	private static ItemStack roll(RandomSource random, List<Reward> rewards) {
		int totalWeight = 0;

		for (Reward reward : rewards) {
			totalWeight += reward.weight();
		}

		int pick = random.nextInt(totalWeight);

		for (Reward reward : rewards) {
			pick -= reward.weight();

			if (pick < 0) {
				if (reward.item() == Items.POTION) {
					return randomPotion(random);
				}

				int count = reward.min() + random.nextInt(reward.max() - reward.min() + 1);
				return new ItemStack(reward.item(), count);
			}
		}

		return new ItemStack(Items.EMERALD);
	}

	private static ItemStack randomPotion(RandomSource random) {
		Holder<Potion> potion = POTIONS.get(random.nextInt(POTIONS.size()));
		return PotionContents.createItemStack(Items.POTION, potion);
	}
}
