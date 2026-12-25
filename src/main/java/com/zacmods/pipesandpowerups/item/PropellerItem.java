package com.zacmods.pipesandpowerups.item;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import com.zacmods.pipesandpowerups.FallDamageGuard;
import com.zacmods.pipesandpowerups.ModSounds;

/** Right-click for a big spinning jump straight up, then float gently back down. */
public class PropellerItem extends Item {
	/** Upward speed of the spin-jump (a normal jump is about 0.42). */
	public static final double LIFT = 1.2;

	/** Ticks between spins (20 ticks = 1 second). */
	private static final long COOLDOWN = 30;

	private static final Map<UUID, Long> LAST_SPIN = new HashMap<>();

	public PropellerItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);

		if (!(player instanceof ServerPlayer serverPlayer)) {
			return InteractionResultHolder.success(stack);
		}

		long now = level.getGameTime();
		Long last = LAST_SPIN.get(player.getUUID());

		if (last != null && now - last >= 0 && now - last < COOLDOWN) {
			return InteractionResultHolder.fail(stack);
		}

		LAST_SPIN.put(player.getUUID(), now);

		Vec3 motion = player.getDeltaMovement();
		player.setDeltaMovement(new Vec3(motion.x, LIFT, motion.z));
		player.hurtMarked = true; // send the lift to the player's game
		player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 80, 0));
		FallDamageGuard.protect(serverPlayer, 160);

		level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.PROPELLER, SoundSource.PLAYERS, 1.0F, 1.0F);
		stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
		return InteractionResultHolder.success(stack);
	}
}
