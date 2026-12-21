package blaksey.tools.item;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class FireballStaffItem extends Item {
	private static final int COOLDOWN_TICKS = 20;

	public FireballStaffItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (level instanceof ServerLevel serverLevel) {
			player.getCooldowns().addCooldown(player.getItemInHand(hand), COOLDOWN_TICKS);
			serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
					SoundEvents.GHAST_SHOOT, SoundSource.PLAYERS, 1.0F, 1.0F);
			player.sendOverlayMessage(Component.translatable("message.blakseys-tools.fireball_staff.cast"));
		}

		return InteractionResult.SUCCESS;
	}
}
