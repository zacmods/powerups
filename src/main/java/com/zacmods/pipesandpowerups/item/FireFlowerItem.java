package com.zacmods.pipesandpowerups.item;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import com.zacmods.pipesandpowerups.ModSounds;
import com.zacmods.pipesandpowerups.entity.FireballEntity;

/** Right-click to throw a bouncing fireball. Wears out after a number of throws. */
public class FireFlowerItem extends Item {
	/** Ticks between throws (20 ticks = 1 second). */
	private static final long THROW_DELAY = 8;

	private static final Map<UUID, Long> LAST_THROW = new HashMap<>();

	public FireFlowerItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);

		if (level instanceof ServerLevel serverLevel) {
			long now = serverLevel.getGameTime();
			Long last = LAST_THROW.get(player.getUUID());

			if (last != null && now - last >= 0 && now - last < THROW_DELAY) {
				return InteractionResultHolder.fail(stack);
			}

			LAST_THROW.put(player.getUUID(), now);

			FireballEntity fireball = new FireballEntity(serverLevel, player, new ItemStack(Items.FIRE_CHARGE));
			fireball.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.1F, 0.5F);
			serverLevel.addFreshEntity(fireball);

			level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.FIREBALL, SoundSource.PLAYERS, 0.8F, 1.0F);
			stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
		}

		return InteractionResultHolder.success(stack);
	}
}
