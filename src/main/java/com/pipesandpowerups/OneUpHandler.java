package com.pipesandpowerups;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;

/**
 * A 1-Up Shroom anywhere in your inventory saves you once from dying: one is used up,
 * you're fully healed, and you get 3 seconds of Star Power to escape.
 * It can't save you from the void or from /kill.
 */
public final class OneUpHandler {
	private OneUpHandler() {
	}

	public static void register() {
		ServerPlayerEvents.ALLOW_DEATH.register((player, source, amount) -> {
			if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || !useOneUp(player)) {
				return true;
			}

			player.setHealth(player.getMaxHealth());
			player.removeAllEffects();
			player.clearFire();
			player.resetFallDistance();
			player.addEffect(new MobEffectInstance(ModEffects.STAR_POWER, 60, 0));

			ServerLevel level = (ServerLevel) player.level();
			level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.0F, 1.2F);
			level.sendParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + 1.0, player.getZ(), 30, 0.5, 0.8, 0.5, 0.0);
			player.sendOverlayMessage(Component.translatable("message.pipesandpowerups.one_up_used"));
			return false;
		});
	}

	private static boolean useOneUp(ServerPlayer player) {
		for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
			ItemStack stack = player.getInventory().getItem(slot);

			if (stack.is(ModItems.ONE_UP)) {
				stack.shrink(1);
				return true;
			}
		}

		return false;
	}
}
