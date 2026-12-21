package blaksey.tools.item;

import blaksey.tools.BlakseySTools;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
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
	public static final String INFERNO_SHOT_TAG = "blakseys-tools.inferno";
	private static final Identifier INFERNO_MODEL = BlakseySTools.id("inferno_staff");
	private static final Identifier NORMAL_MODEL = BlakseySTools.id("fireball_staff");
	private static final int CHARGE_TICKS = 40;
	private static final int USE_DURATION = 72000;

	private enum Shot {
		STANDARD(0, 20, 1),
		EXPLOSIVE(2, 60, 3),
		DESTRUCTIVE(3, 100, 5),
		FIRE_SPLASH(5, 30, 3),
		CRATER(8, 80, 8),
		CATACLYSM(16, 160, 16);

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

	public static void toggleMode(Player player) {
		if (player.isUsingItem() || player.isSpectator() || !player.isAlive()) {
			return;
		}
		ItemStack staff = player.getMainHandItem();
		if (!staff.is(ModItems.FIREBALL_STAFF)) {
			staff = player.getOffhandItem();
		}
		if (!staff.is(ModItems.FIREBALL_STAFF)) {
			return;
		}

		// The model component persists on this staff and syncs to other clients.
		boolean enable = !INFERNO_MODEL.equals(staff.get(DataComponents.ITEM_MODEL));
		staff.set(DataComponents.ITEM_MODEL, enable ? INFERNO_MODEL : NORMAL_MODEL);
		player.sendOverlayMessage(Component.translatable(enable
				? "message.blakseys-tools.inferno" : "message.blakseys-tools.normal"));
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
		ItemStack staff = player.getItemInHand(hand);
		boolean inferno = INFERNO_MODEL.equals(staff.get(DataComponents.ITEM_MODEL));
		if (inferno) {
			shot = switch (shot) {
				case STANDARD -> Shot.FIRE_SPLASH;
				case EXPLOSIVE -> Shot.CRATER;
				case DESTRUCTIVE -> Shot.CATACLYSM;
				default -> throw new IllegalArgumentException("Expected a normal staff attack");
			};
		}
		Vec3 direction = player.getLookAngle();
		Fireball fireball;
		if (shot == Shot.STANDARD) {
			fireball = new SmallFireball(server, player, direction);
		} else {
			fireball = new LargeFireball(server, player, direction, shot.power);
			fireball.addTag(EXPLOSIVE_SHOT_TAG);
			if (inferno) {
				fireball.addTag(INFERNO_SHOT_TAG);
			}
			if (shot == Shot.DESTRUCTIVE || shot == Shot.CRATER || shot == Shot.CATACLYSM) {
				fireball.addTag(DESTRUCTIVE_SHOT_TAG);
			}
		}
		fireball.setDeltaMovement(direction.scale(inferno ? 2.5 : 1.2));
		// Keep the launch point close to the eyes so shots hit nearby walls.
		fireball.setPos(player.getEyePosition().add(direction.scale(0.2)));
		if (!server.addFreshEntity(fireball)) {
			return false;
		}

		player.getCooldowns().addCooldown(staff, shot.cooldownTicks);
		staff.hurtAndBreak(shot.durabilityCost, player, hand);

		Vec3 burst = player.getEyePosition().add(direction.scale(0.9));
		server.sendParticles(ParticleTypes.FLAME, burst.x, burst.y, burst.z,
				inferno ? 24 : 6, 0.12, 0.12, 0.12, 0.02);
		server.playSound(null, player.getX(), player.getY(), player.getZ(),
				SoundEvents.GHAST_SHOOT, SoundSource.PLAYERS, 1.0F, shot == Shot.STANDARD ? 1.0F : 0.7F);
		return true;
	}
}
