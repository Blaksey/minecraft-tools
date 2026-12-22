package blaksey.tools.magic.element.frost;

import blaksey.tools.BlakseySTools;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class FreezeEffect extends MobEffect {
	private static final Holder<MobEffect> FROST = Registry.registerForHolder(
			BuiltInRegistries.MOB_EFFECT, BlakseySTools.id("frost"), new FreezeEffect());
	private static final BlockParticleOption ICE = new BlockParticleOption(
			ParticleTypes.BLOCK, Blocks.BLUE_ICE.defaultBlockState());

	public static void initialize() {}

	private FreezeEffect() {
		super(MobEffectCategory.HARMFUL, 0x72E3FF);
		// Minecraft scales these by amplifier + 1, then removes them automatically on thaw.
		for (var attribute : List.of(Attributes.MOVEMENT_SPEED, Attributes.FLYING_SPEED, Attributes.JUMP_STRENGTH)) {
			addAttributeModifier(attribute, BlakseySTools.id("frost"), -0.5, Operation.ADD_MULTIPLIED_TOTAL);
		}
	}

	// Keep the shatter bonus in the direct hit so vanilla damage immunity cannot swallow a second hit.
	public static boolean hit(ServerLevel level, Player caster, LivingEntity target, DamageSource source,
			float damage, boolean empowered) {
		if (target == caster || (target instanceof Player other && !caster.canHarmPlayer(other))) {
			return false;
		}
		var current = target.getEffect(FROST);
		FrostHit hit = FrostHit.next(current, empowered);
		if (!target.hurtServer(level, source, damage + hit.bonus())) {
			return false;
		}
		if (hit.bonus() > 0) {
			target.removeEffect(FROST);
			shatter(level, caster, target, source, hit);
		} else if (target.isAlive()) {
			if (current != null) {
				target.removeEffect(FROST);
			}
			if (target.addEffect(hit.effect(FROST), caster) && hit.freeze()) {
				level.playSound(null, target.blockPosition(), SoundEvents.BRITTLE_ICE_CRACK,
						SoundSource.PLAYERS, 1.1F, 0.85F);
			}
		}
		return true;
	}

	@Override
	public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
		return duration % 5 == 0;
	}

	@Override
	public boolean applyEffectTick(ServerLevel level, LivingEntity target, int amplifier) {
		double spread = target.getBbWidth() * 0.36;
		double height = target.getBbHeight();
		level.sendParticles(ParticleTypes.SNOWFLAKE, target.getX(), target.getY() + height * 0.35,
				target.getZ(), 4, spread, height * 0.2, spread, 0.01);
		if (amplifier > 0) {
			if (target instanceof Mob mob) {
				mob.getNavigation().stop();
			}
			for (int band = 1; band <= 3; band++) {
				level.sendParticles(ICE, target.getX(), target.getY() + height * band / 4,
						target.getZ(), 6, spread, 0.04, spread, 0.01);
			}
		}
		return true;
	}

	private static void shatter(ServerLevel level, Player caster, LivingEntity target, DamageSource source,
			FrostHit hit) {
		Vec3 center = target.getBoundingBox().getCenter();
		double radius = hit.radius();
		boolean empowered = hit.empowered();
		level.playSound(null, center.x, center.y, center.z, SoundEvents.ICE_BALL_BREAK,
				SoundSource.PLAYERS, 1.6F, empowered ? 0.55F : 0.8F);
		level.sendParticles(ICE, center.x, center.y, center.z, empowered ? 96 : 48, 0.3, 0.5, 0.3, 0.35);
		level.sendParticles(ParticleTypes.SNOWFLAKE, center.x, center.y, center.z,
				empowered ? 48 : 24, 0.2, 0.2, 0.2, 0.25);
		AABB area = AABB.ofSize(center, 2 * radius, 2 * radius, 2 * radius);
		for (LivingEntity nearby : level.getEntitiesOfClass(LivingEntity.class, area)) {
			if (nearby == caster || nearby == target || !nearby.isAlive() || nearby.isSpectator()
					|| (nearby instanceof Player other && !caster.canHarmPlayer(other))) {
				continue;
			}
			Vec3 end = nearby.getBoundingBox().getCenter();
			if (center.distanceToSqr(end) <= radius * radius && level.clip(new ClipContext(
					center, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster)).getType() == HitResult.Type.MISS) {
				// Fragments deal damage only. They never start another freeze or shatter.
				nearby.hurtServer(level, source, hit.bonus());
			}
		}
	}
}
