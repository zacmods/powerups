package com.zacmods.pipesandpowerups.item;

import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import com.zacmods.pipesandpowerups.ModSounds;
import com.zacmods.pipesandpowerups.ModEffects;

/** Right-click to become invincible and fast for 10 seconds. Enemies you touch get knocked out. */
public class StarItem extends Item {
	public static final int DURATION_TICKS = 200;

	public StarItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);

		if (!level.isClientSide()) {
			player.addEffect(new MobEffectInstance(ModEffects.STAR_POWER, DURATION_TICKS, 0));
			player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, DURATION_TICKS, 1));
			level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.STAR_THEME, SoundSource.PLAYERS, 1.0F, 1.0F);
		}

		stack.consume(1, player);
		return InteractionResultHolder.success(stack);
	}
}
