package blaksey.tools.magic.element;

import blaksey.tools.FireBeamPayload;
import blaksey.tools.magic.CastTier;
import blaksey.tools.magic.spell.BeamShape;
import blaksey.tools.magic.spell.BeamSpell;
import blaksey.tools.magic.spell.BeamSpell.Profile;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class FireBeam implements BeamSpell.Effects {
	public static final BeamSpell SPELL = new BeamSpell(new FireBeam());

	// Range and cone radius, damage per pulse, durability, release duration, piercing.
	private static final Profile FLAMETHROWER = new Profile(new BeamShape(12, 3), 3, 1, 0, true);
	private static final Profile BURST = new Profile(new BeamShape(8, 5), 8, 3, 1, true);
	private static final Profile FIRE_BLAST = new Profile(new BeamShape(18, 8), 14, 7, 1, true);
	private static final Profile SOLAR = new Profile(new BeamShape(48, 0), 7, 1, 0, false);
	private static final Profile PIERCE = new Profile(new BeamShape(48, 0), 14, 5, 1, true);
	private static final Profile ANNIHILATION = new Profile(new BeamShape(48, 0), 18, 20, 100, true);

	@Override
	public Profile profile(CastTier tier, boolean empowered) {
		return switch (tier) {
			case STANDARD -> empowered ? SOLAR : FLAMETHROWER;
			case ENHANCED -> empowered ? PIERCE : BURST;
			case ULTIMATE -> empowered ? ANNIHILATION : FIRE_BLAST;
		};
	}

	@Override
	public void hit(ServerLevel level, LivingEntity caster, LivingEntity target, float damage, boolean empowered) {
		if (target.fireImmune()) {
			return;
		}
		DamageSource fire = new DamageSource(level.damageSources().inFire().typeHolder(), caster);
		if (target.hurtServer(level, fire, damage) && !target.isInWaterOrRain()) {
			target.igniteForSeconds(empowered ? 5 : 3);
			level.sendParticles(ParticleTypes.FLAME, target.getX(), target.getEyeY(), target.getZ(),
					10, 0.25, 0.2, 0.25, 0.08);
		}
	}

	@Override
	public void charge(ServerLevel level, Player player, int elapsed, boolean empowered) {
		Vec3 focus = player.getEyePosition().add(player.getLookAngle().scale(1.2)).add(0, -0.25, 0);
		int interval = CastTier.CHARGE_TICKS / 4;
		if (elapsed < CastTier.CHARGE_TICKS && elapsed % interval == interval / 2) {
			level.playSound(null, focus.x, focus.y, focus.z, SoundEvents.RESPAWN_ANCHOR_CHARGE,
					SoundSource.PLAYERS, 0.25F, 0.65F + (float) elapsed / CastTier.CHARGE_TICKS);
		}
		if (elapsed % 2 == 0) {
			level.sendParticles(ParticleTypes.ENCHANT, focus.x, focus.y, focus.z, 5, 0.65, 0.55, 0.65, 0.8);
			level.sendParticles(empowered ? ParticleTypes.END_ROD : ParticleTypes.FLAME,
					focus.x, focus.y, focus.z, 2, 0.05, 0.05, 0.05, 0.01);
		}
	}

	@Override
	public void impact(ServerLevel level, Player player, BlockHitResult hit, CastTier tier, boolean empowered, int age) {
		BeamTerrain.impact(level, player, hit, tier, empowered, age);
	}

	@Override
	public void render(ServerLevel level, LivingEntity caster, Vec3 origin, Vec3 end, BeamShape shape,
			CastTier tier, int age, boolean impact) {
		if (age == 0) {
			level.playSound(null, origin.x, origin.y, origin.z,
					tier == CastTier.ULTIMATE ? SoundEvents.ENDER_DRAGON_SHOOT : SoundEvents.FIRECHARGE_USE,
					caster.getSoundSource(), 0.75F, shape.isRay() ? 1.3F : 0.8F);
		}
		var frame = new FireBeamPayload(origin, end, shape.radiusAt(origin.distanceTo(end)),
				tier.ordinal(), impact, caster.getId());
		for (var viewer : PlayerLookup.around(level, origin, 64)) {
			if (ServerPlayNetworking.canSend(viewer, FireBeamPayload.TYPE)) {
				ServerPlayNetworking.send(viewer, frame);
			}
		}
	}
}
