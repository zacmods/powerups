package com.zacmods.pipesandpowerups.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.client.gui.overlay.ForgeLayeredDraw;

import com.zacmods.pipesandpowerups.ModItems;
import com.zacmods.pipesandpowerups.PipesAndPowerUps;

/** The counter in the top-left corner: emeralds and 1-Ups (lives) in your inventory. */
public final class PowerUpHud {
	private static ItemStack emeraldIcon;
	private static ItemStack oneUpIcon;

	private PowerUpHud() {
	}

	/** Drawn just below the chat. Forge hides this part of the screen along with the rest of the HUD (F1). */
	public static void register(AddGuiOverlayLayersEvent event) {
		event.getLayeredDraw().addBelow(ForgeLayeredDraw.POST_SLEEP_STACK, PipesAndPowerUps.id("counter"),
				ForgeLayeredDraw.CHAT_OVERLAY, PowerUpHud::extract);
	}

	private static void extract(GuiGraphics graphics, DeltaTracker tickCounter) {
		Minecraft minecraft = Minecraft.getInstance();
		Player player = minecraft.player;

		if (player == null || player.isSpectator() || minecraft.options.hideGui) {
			return;
		}

		if (emeraldIcon == null) {
			emeraldIcon = new ItemStack(Items.EMERALD);
			oneUpIcon = new ItemStack(ModItems.ONE_UP);
		}

		int emeralds = count(player.getInventory(), Items.EMERALD);
		int lives = count(player.getInventory(), ModItems.ONE_UP);

		graphics.renderItem(emeraldIcon, 4, 4);
		graphics.drawString(minecraft.font, "x " + emeralds, 22, 8, 0xFFFFFFFF, true);

		graphics.renderItem(oneUpIcon, 4, 22);
		graphics.drawString(minecraft.font, "x " + lives, 22, 26, 0xFFFFFFFF, true);
	}

	private static int count(Inventory inventory, Item item) {
		int total = 0;

		for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
			ItemStack stack = inventory.getItem(slot);

			if (stack.is(item)) {
				total += stack.getCount();
			}
		}

		return total;
	}
}
