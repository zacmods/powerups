package com.zacmods.pipesandpowerups;

import java.util.function.Function;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;

import com.zacmods.pipesandpowerups.item.FireFlowerItem;
import com.zacmods.pipesandpowerups.item.PropellerItem;
import com.zacmods.pipesandpowerups.item.StarItem;

public final class ModItems {
	/**
	 * Eating it gives the short "Power Up" effect, which makes a shrunken player
	 * full size again and heals them (see PowerUpEffect).
	 */
	public static final Consumable POWER_SHROOM_CONSUMABLE = Consumables.defaultFood()
			.onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ModEffects.POWER_UP, 20, 0), 1.0F))
			.build();

	public static final FoodProperties POWER_SHROOM_FOOD = new FoodProperties.Builder()
			.nutrition(4)
			.alwaysEdible()
			.build();

	public static final Item POWER_SHROOM = register(
			"power_shroom",
			Item::new,
			new Item.Properties()
					.food(POWER_SHROOM_FOOD, POWER_SHROOM_CONSUMABLE)
					.rarity(Rarity.UNCOMMON)
					.stacksTo(16)
	);

	/** Right-click to throw bouncing fireballs. 64 throws before it wilts. */
	public static final Item FIRE_FLOWER = register(
			"fire_flower",
			FireFlowerItem::new,
			new Item.Properties()
					.durability(64)
					.rarity(Rarity.UNCOMMON)
	);

	/** Right-click for 10 seconds of invincibility and speed. */
	public static final Item STAR = register(
			"star",
			StarItem::new,
			new Item.Properties()
					.stacksTo(16)
					.rarity(Rarity.EPIC)
	);

	/** Keep one in your inventory and it saves you once from dying. */
	public static final Item ONE_UP = register(
			"one_up",
			Item::new,
			new Item.Properties()
					.stacksTo(16)
					.rarity(Rarity.RARE)
	);

	public static final Consumable MEGA_MUSHROOM_CONSUMABLE = Consumables.defaultFood()
			.onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ModEffects.MEGA_GROW, 1, 0, false, false, false), 1.0F))
			.build();

	/** Eat it to double in size for 15 seconds. Eat up to 3 in a row to go 2x, 4x, then 8x. */
	public static final Item MEGA_MUSHROOM = register(
			"mega_mushroom",
			Item::new,
			new Item.Properties()
					.food(POWER_SHROOM_FOOD, MEGA_MUSHROOM_CONSUMABLE)
					.rarity(Rarity.EPIC)
					.stacksTo(16)
	);

	public static final Consumable MINI_MUSHROOM_CONSUMABLE = Consumables.defaultFood()
			.onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ModEffects.MINI, MiniEffect.DURATION_TICKS, 0), 1.0F))
			.build();

	/** Eat it to shrink to quarter size for 20 seconds and squeeze through tiny gaps. */
	public static final Item MINI_MUSHROOM = register(
			"mini_mushroom",
			Item::new,
			new Item.Properties()
					.food(POWER_SHROOM_FOOD, MINI_MUSHROOM_CONSUMABLE)
					.rarity(Rarity.RARE)
					.stacksTo(16)
	);

	/** Right-click for a spinning jump straight up, then float down. */
	public static final Item PROPELLER = register(
			"propeller",
			PropellerItem::new,
			new Item.Properties()
					.durability(100)
					.rarity(Rarity.UNCOMMON)
	);

	public static final ResourceKey<CreativeModeTab> CREATIVE_TAB_KEY = ResourceKey.create(
			Registries.CREATIVE_MODE_TAB, PipesAndPowerUps.id("main")
	);

	public static final CreativeModeTab CREATIVE_TAB = CreativeModeTab.builder()
			.icon(() -> new ItemStack(ModBlocks.QUESTION_BLOCK))
			.title(Component.translatable("itemGroup.pipesandpowerups"))
			.displayItems((params, output) -> {
				output.accept(ModBlocks.QUESTION_BLOCK);
				output.accept(ModBlocks.EMPTY_BLOCK);
				output.accept(ModBlocks.BONK_BRICKS);
				output.accept(ModBlocks.COIN_BLOCK);
				output.accept(ModBlocks.HIDDEN_BLOCK);
				output.accept(ModBlocks.SPRINGBOARD);
				output.accept(ModBlocks.BEANSTALK_BLOCK);
				output.accept(ModBlocks.BEANSTALK);
				output.accept(ModBlocks.CLOUD);
				output.accept(ModBlocks.FLAGPOLE);
				output.accept(ModBlocks.FLAGPOLE_TOP);
				output.accept(ModBlocks.FLAG);
				output.accept(ModBlocks.WARP_PIPE);
				output.accept(ModBlocks.WARP_PIPE_OPENING);
				output.accept(POWER_SHROOM);
				output.accept(FIRE_FLOWER);
				output.accept(STAR);
				output.accept(MEGA_MUSHROOM);
				output.accept(MINI_MUSHROOM);
				output.accept(ONE_UP);
				output.accept(PROPELLER);
			})
			.build();

	private ModItems() {
	}

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, PipesAndPowerUps.id(name));
		Item item = factory.apply(properties.setId(key));
		Registry.register(BuiltInRegistries.ITEM, key, item);
		return item;
	}

	public static void initialize() {
		// Loading this class runs the static registrations above.
	}

	/** Called while Forge registers creative tabs, which comes after the items. */
	public static void registerCreativeTab() {
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, CREATIVE_TAB_KEY, CREATIVE_TAB);
	}
}
