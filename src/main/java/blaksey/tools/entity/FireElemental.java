package blaksey.tools.entity;

import blaksey.tools.BlakseySTools;
import blaksey.tools.magic.element.FireBeam;
import java.util.EnumSet;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public final class FireElemental extends Monster {
	private static final int WINDUP = 12;
	private static final byte IDLE = 0, CHARGING = 1, FIRING = 2;
	private static final EntityDataAccessor<Byte> CAST_PHASE =
			SynchedEntityData.defineId(FireElemental.class, EntityDataSerializers.BYTE);
	private float previousLift, lift;
	private float previousThrust, thrust;

	private static final ResourceKey<EntityType<?>> KEY =
			ResourceKey.create(Registries.ENTITY_TYPE, BlakseySTools.id("fire_elemental"));
	public static final EntityType<FireElemental> TYPE = Registry.register(BuiltInRegistries.ENTITY_TYPE, KEY,
			EntityType.Builder.of(FireElemental::new, MobCategory.MONSTER)
					.sized(0.8F, 1.8F).eyeHeight(1.5F).fireImmune().build(KEY));

	public static void initialize() {
		FabricDefaultAttributeRegistry.register(TYPE, createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, 24).add(Attributes.MOVEMENT_SPEED, 0.25)
				.add(Attributes.FOLLOW_RANGE, 24));
	}

	private FireElemental(EntityType<? extends FireElemental> type, Level level) {
		super(type, level);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(CAST_PHASE, IDLE);
	}

	public float fistLift(float partialTick) {
		return Mth.lerp(partialTick, previousLift, lift);
	}

	public float fistThrust(float partialTick) {
		return Mth.lerp(partialTick, previousThrust, thrust);
	}

	@Override
	public void tick() {
		super.tick();
		if (!level().isClientSide()) {
			return;
		}
		byte phase = isAlive() ? entityData.get(CAST_PHASE) : IDLE;
		previousLift = lift;
		previousThrust = thrust;
		lift = switch (phase) {
			case CHARGING -> Math.min(1, lift + 1F / WINDUP);
			case FIRING -> 1;
			default -> Math.max(0, lift - 0.125F);
		};
		thrust = phase == FIRING ? Math.min(1, thrust + 0.5F) : Math.max(0, thrust - 0.25F);
		if (!isAlive() || isInvisible() || isInWater()) {
			return;
		}

		if (tickCount % 2 == 0) {
			level().addParticle(ParticleTypes.SMALL_FLAME, getRandomX(0.45), getY() + 0.15, getRandomZ(0.45),
					0, 0.045, 0);
		}
		if (random.nextInt(4) == 0) {
			level().addParticle(ParticleTypes.LAVA, getRandomX(0.8), getY() + 0.8, getRandomZ(0.8),
					0, 0, 0);
		}
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new FloatGoal(this));
		goalSelector.addGoal(1, new FlamethrowerGoal());
		goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.9));
		goalSelector.addGoal(3, new RandomLookAroundGoal(this));
		targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	private final class FlamethrowerGoal extends Goal {
		private static final int BURST = 20;
		private static final int COOLDOWN = 40;
		private int elapsed;
		private int readyAt;

		FlamethrowerGoal() {
			setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			var target = getTarget();
			return target != null && target.isAlive() && canAttack(target);
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void stop() {
			getNavigation().stop();
			resetCast();
		}

		private void resetCast() {
			entityData.set(CAST_PHASE, IDLE);
			if (elapsed > WINDUP) {
				readyAt = tickCount + COOLDOWN;
			}
			elapsed = 0;
		}

		@Override
		public void tick() {
			var target = getTarget();
			if (target == null) {
				return;
			}
			var aim = target.getEyePosition();
			if (!getSensing().hasLineOfSight(target) || getEyePosition().distanceTo(aim) > FireBeam.SPELL.standardRange()) {
				resetCast();
				getLookControl().setLookAt(target);
				if (getNavigation().isDone() || tickCount % 10 == 0) {
					getNavigation().moveTo(target, 1.1);
				}
				return;
			}

			getNavigation().stop();
			lookAt(Anchor.EYES, aim);
			if (tickCount < readyAt) {
				return;
			}
			var level = getServerLevel(FireElemental.this);
			if (elapsed == 0) {
				entityData.set(CAST_PHASE, CHARGING);
			} else if (elapsed == WINDUP) {
				entityData.set(CAST_PHASE, FIRING);
			}
			if (elapsed < WINDUP) {
				level.sendParticles(ParticleTypes.FLAME, getX(), getEyeY(), getZ(), 4, 0.25, 0.2, 0.25, 0.02);
			} else {
				FireBeam.SPELL.channelStandard(level, FireElemental.this, elapsed - WINDUP);
			}
			if (++elapsed == WINDUP + BURST) {
				resetCast();
			}
		}
	}
}
