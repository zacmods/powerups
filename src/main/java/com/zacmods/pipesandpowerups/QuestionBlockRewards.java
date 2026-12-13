package com.zacmods.pipesandpowerups;

import java.util.List;

import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * What can pop out of a question block.
 *
 * To add a new prize, add a line inside rewards() (question blocks) or hiddenRewards() (hidden blocks) below: the item, the smallest and largest
 * amount, and a weight (bigger weight = more common).
 */
public final class QuestionBlockRewards {
	private record Reward(Item item, int min, int max, int weight) {
	}

	private static List<Reward> rewards() {
		return List.of(
				new Reward(Items.EMERALD, 1, 3, 44),
				new Reward(ModItems.POWER_SHROOM, 1, 1, 20),
				new Reward(ModItems.FIRE_FLOWER, 1, 1, 13),
				new Reward(ModItems.STAR, 1, 1, 6),
				new Reward(ModItems.MEGA_MUSHROOM, 1, 1, 5),
				new Reward(ModItems.ONE_UP, 1, 1, 4),
				new Reward(Items.EMERALD, 5, 8, 8) // jackpot!
		);
	}

	/** Hidden blocks are hard to find, so they hold the best prizes. */
	private static List<Reward> hiddenRewards() {
		return List.of(
				new Reward(ModItems.ONE_UP, 1, 1, 40),
				new Reward(ModItems.STAR, 1, 1, 20),
				new Reward(ModItems.MEGA_MUSHROOM, 1, 1, 15),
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
				int count = reward.min() + random.nextInt(reward.max() - reward.min() + 1);
				return new ItemStack(reward.item(), count);
			}
		}

		return new ItemStack(Items.EMERALD);
	}
}
