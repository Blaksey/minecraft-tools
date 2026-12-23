package blaksey.tools.magic.element.frost;

import blaksey.tools.BlakseySTools;
import blaksey.tools.FrostPayload;
import java.util.List;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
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
		return hit(level, caster, target, source, damage, empowered, false);
	}

	static boolean hit(ServerLevel level, Player caster, LivingEntity target, DamageSource source,
			float damage, boolean empowered, boolean instantFreeze) {
		return apply(level, caster, target, source, damage, empowered, instantFreeze, false);
	}

	static void nova(ServerLevel level, Player caster, Mob target, float damage, boolean empowered,
			boolean statue, boolean echo) {
		var frost = target.getEffect(FROST);
		if (echo && (frost == null || frost.getAmplifier() < 1)) {
			return;
		}
		apply(level, caster, target, level.damageSources().indirectMagic(caster, caster),
				damage, empowered, true, statue);
	}

	private static boolean apply(ServerLevel level, Player caster, LivingEntity target, DamageSource source,
			float damage, boolean empowered, boolean instantFreeze, boolean statue) {
		if (target == caster || (target instanceof Player other && !caster.canHarmPlayer(other))) {
			return false;
		}
		var current = target.getEffect(FROST);
		FrostHit hit = FrostHit.next(current, empowered, instantFreeze);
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
			if (target.addEffect(hit.effect(FROST, statue), caster) && hit.freeze()) {
				level.playSound(null, target.blockPosition(), SoundEvents.BRITTLE_ICE_CRACK,
						SoundSource.PLAYERS, 2.5F, 0.85F);
				level.playSound(null, target.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE,
						SoundSource.PLAYERS, 2.0F, 1.3F);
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
			showFrost(level, new FrostPayload(target.getId(), target.getBoundingBox().getCenter(), 0,
					amplifier > 1 ? FrostPayload.Style.STATUE : FrostPayload.Style.FROZEN, 6));
			var frost = target.getEffect(FROST);
			if (frost != null && frost.getDuration() == 20) {
				level.playSound(null, target.blockPosition(), SoundEvents.BRITTLE_ICE_CRACK,
						SoundSource.PLAYERS, 2.0F, 1.35F);
			}
		}
		return true;
	}

	static void showBurst(ServerLevel level, Vec3 center, double radius) {
		showFrost(level, new FrostPayload(0, center, radius, FrostPayload.Style.BURST, 14));
	}

	static void showFrost(ServerLevel level, FrostPayload frame) {
		for (var viewer : PlayerLookup.around(level, frame.center(), 80)) {
			if (ServerPlayNetworking.canSend(viewer, FrostPayload.TYPE)) {
				ServerPlayNetworking.send(viewer, frame);
			}
		}
	}

	private static void shatter(ServerLevel level, Player caster, LivingEntity target, DamageSource source,
			FrostHit hit) {
		Vec3 center = target.getBoundingBox().getCenter();
		double radius = hit.radius();
		boolean empowered = hit.empowered();
		showBurst(level, center, radius);
		level.playSound(null, center.x, center.y, center.z, SoundEvents.GENERIC_EXPLODE.value(),
				SoundSource.PLAYERS, 2.5F, empowered ? 0.85F : 1.3F);
		SoundEvents.GLASS.breakSound().ifPresent(sound -> level.playSound(null, center.x, center.y, center.z,
				sound.value(), SoundSource.PLAYERS, 3.0F, empowered ? 0.7F : 1.0F));
		level.sendParticles(ICE, center.x, center.y, center.z, empowered ? 96 : 48, 0.3, 0.5, 0.3, 0.35);
		level.sendParticles(ParticleTypes.SNOWFLAKE, center.x, center.y, center.z,
				empowered ? 48 : 24, 0.2, 0.2, 0.2, 0.25);
		AABB area = AABB.ofSize(center, 2 * radius, 2 * radius, 2 * radius);
		for (LivingEntity nearby : level.getEntitiesOfClass(LivingEntity.class, area)) {
			if (nearby == caster || nearby == target || !nearby.isAlive() || nearby.isSpectator()
					|| (nearby instanceof Player other && !caster.canHarmPlayer(other))) {
				continue;
			}
			if (exposed(level, caster, center, nearby, radius)) {
				// Fragments deal damage only. They never start another freeze or shatter.
				nearby.hurtServer(level, source, hit.bonus());
			}
		}
	}

	static boolean exposed(ServerLevel level, Player caster, Vec3 center, LivingEntity target, double radius) {
		Vec3 end = target.getBoundingBox().getCenter();
		return center.distanceToSqr(end) <= radius * radius && level.clip(new ClipContext(
				center, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster)).getType() == HitResult.Type.MISS;
	}
}
