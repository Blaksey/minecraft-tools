package blaksey.tools.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.Fireball;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class FireballStaffItem extends Item {
	public static final String EXPLOSIVE_SHOT_TAG = "blakseys-tools.staff_fireball";
	private static final int EXPLOSION_POWER = 2;
	private static final int EXPLOSIVE_COOLDOWN_TICKS = 60;
	private static final int EXPLOSIVE_DURABILITY_COST = 3;
	private static final int COOLDOWN_TICKS = 20;
	private static final double LAUNCH_SPEED = 1.2; // Blocks per tick

	public FireballStaffItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (level instanceof ServerLevel serverLevel) {
			Vec3 direction = player.getLookAngle();
			boolean explosive = player.isShiftKeyDown();
			Fireball fireball;
			if (explosive) {
				fireball = new LargeFireball(serverLevel, player, direction, EXPLOSION_POWER);
				fireball.addTag(EXPLOSIVE_SHOT_TAG);
			} else {
				fireball = new SmallFireball(serverLevel, player, direction);
			}
			fireball.setDeltaMovement(direction.scale(LAUNCH_SPEED));
			// Keep the launch point close to the eyes so shots hit nearby walls.
			fireball.setPos(player.getEyePosition().add(direction.scale(0.2)));
			if (!serverLevel.addFreshEntity(fireball)) {
				return InteractionResult.FAIL;
			}

			ItemStack staff = player.getItemInHand(hand);
			player.getCooldowns().addCooldown(staff, explosive ? EXPLOSIVE_COOLDOWN_TICKS : COOLDOWN_TICKS);
			staff.hurtAndBreak(explosive ? EXPLOSIVE_DURABILITY_COST : 1, player, hand);

			Vec3 burst = player.getEyePosition().add(direction.scale(0.9));
			serverLevel.sendParticles(ParticleTypes.FLAME, burst.x, burst.y, burst.z,
					6, 0.12, 0.12, 0.12, 0.02);
			serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
					SoundEvents.GHAST_SHOOT, SoundSource.PLAYERS, 1.0F, explosive ? 0.7F : 1.0F);
		}

		return InteractionResult.SUCCESS;
	}
}
