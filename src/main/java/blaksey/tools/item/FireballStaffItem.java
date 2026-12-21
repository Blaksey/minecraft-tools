package blaksey.tools.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.Fireball;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class FireballStaffItem extends Item {
	public static final String EXPLOSIVE_SHOT_TAG = "blakseys-tools.staff_fireball";
	public static final String DESTRUCTIVE_SHOT_TAG = "blakseys-tools.destructive";
	private static final int CHARGE_TICKS = 40;
	private static final int USE_DURATION = 72000;
	private static final double LAUNCH_SPEED = 1.2; // Blocks per tick

	private enum Shot {
		STANDARD(0, 20, 1),
		EXPLOSIVE(2, 60, 3),
		DESTRUCTIVE(3, 100, 5);

		final int power;
		final int cooldownTicks;
		final int durabilityCost;

		Shot(int power, int cooldownTicks, int durabilityCost) {
			this.power = power;
			this.cooldownTicks = cooldownTicks;
			this.durabilityCost = durabilityCost;
		}
	}

	public FireballStaffItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (player.isShiftKeyDown()) {
			player.startUsingItem(hand);
			return InteractionResult.CONSUME;
		}

		if (level instanceof ServerLevel server && !cast(server, player, hand, Shot.STANDARD)) {
			return InteractionResult.FAIL;
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public int getUseDuration(ItemStack stack, LivingEntity user) {
		return USE_DURATION;
	}

	@Override
	public ItemUseAnimation getUseAnimation(ItemStack stack) {
		return ItemUseAnimation.BOW;
	}

	@Override
	public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remaining) {
		// Minecraft decrements remaining immediately after this callback.
		if (level instanceof ServerLevel server && user instanceof Player player
				&& USE_DURATION - remaining + 1 == CHARGE_TICKS) {
			player.sendOverlayMessage(Component.translatable("message.blakseys-tools.destructive_ready"));
			server.playSound(null, player.getX(), player.getY(), player.getZ(),
					SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 0.7F, 1.3F);
		}
	}

	@Override
	public boolean releaseUsing(ItemStack stack, Level level, LivingEntity user, int remaining) {
		if (!(user instanceof Player player)) {
			return false;
		}

		Shot shot = USE_DURATION - remaining >= CHARGE_TICKS ? Shot.DESTRUCTIVE : Shot.EXPLOSIVE;
		return !(level instanceof ServerLevel server) || cast(server, player, player.getUsedItemHand(), shot);
	}

	private boolean cast(ServerLevel server, Player player, InteractionHand hand, Shot shot) {
		Vec3 direction = player.getLookAngle();
		Fireball fireball;
		if (shot == Shot.STANDARD) {
			fireball = new SmallFireball(server, player, direction);
		} else {
			fireball = new LargeFireball(server, player, direction, shot.power);
			fireball.addTag(EXPLOSIVE_SHOT_TAG);
			if (shot == Shot.DESTRUCTIVE) {
				fireball.addTag(DESTRUCTIVE_SHOT_TAG);
			}
		}
		fireball.setDeltaMovement(direction.scale(LAUNCH_SPEED));
		// Keep the launch point close to the eyes so shots hit nearby walls.
		fireball.setPos(player.getEyePosition().add(direction.scale(0.2)));
		if (!server.addFreshEntity(fireball)) {
			return false;
		}

		ItemStack staff = player.getItemInHand(hand);
		player.getCooldowns().addCooldown(staff, shot.cooldownTicks);
		staff.hurtAndBreak(shot.durabilityCost, player, hand);

		Vec3 burst = player.getEyePosition().add(direction.scale(0.9));
		server.sendParticles(ParticleTypes.FLAME, burst.x, burst.y, burst.z,
				6, 0.12, 0.12, 0.12, 0.02);
		server.playSound(null, player.getX(), player.getY(), player.getZ(),
				SoundEvents.GHAST_SHOOT, SoundSource.PLAYERS, 1.0F, shot == Shot.STANDARD ? 1.0F : 0.7F);
		return true;
	}
}
