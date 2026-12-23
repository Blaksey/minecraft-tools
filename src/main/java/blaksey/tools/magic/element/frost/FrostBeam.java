package blaksey.tools.magic.element.frost;

import blaksey.tools.BeamPayload;
import blaksey.tools.magic.CastTier;
import blaksey.tools.magic.spell.BeamShape;
import blaksey.tools.magic.spell.BeamSpell;
import blaksey.tools.magic.spell.BeamSpell.Profile;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class FrostBeam implements BeamSpell.Effects {
	public static final BeamSpell SPELL = new BeamSpell(new FrostBeam());

	// Range and end radius, damage per pulse, durability, release duration, piercing.
	private static final Profile STREAM = new Profile(new BeamShape(24, 0), 3, 1, 0, false);
	private static final Profile PIERCE = new Profile(new BeamShape(40, 0), 7, 3, 1, true);
	private static final Profile ENCASE = new Profile(new BeamShape(24, 6), 10, 6, 1, true);
	private static final Profile ZERO_STREAM = new Profile(new BeamShape(40, 0), 5, 1, 0, true);
	private static final Profile WAVE = new Profile(new BeamShape(28, 8), 12, 5, 1, true);
	private static final Profile ABSOLUTE_FREEZE = new Profile(new BeamShape(48, 3), 8, 16, 80, true);

	@Override
	public Profile profile(CastTier tier, boolean empowered) {
		return switch (tier) {
			case STANDARD -> empowered ? ZERO_STREAM : STREAM;
			case ENHANCED -> empowered ? WAVE : PIERCE;
			case ULTIMATE -> empowered ? ABSOLUTE_FREEZE : ENCASE;
		};
	}

	@Override
	public void hit(ServerLevel level, LivingEntity caster, LivingEntity target, float damage,
			CastTier tier, boolean empowered) {
		if (caster instanceof Player player) {
			FreezeEffect.hit(level, player, target, level.damageSources().indirectMagic(player, player),
					damage, empowered, tier != CastTier.STANDARD);
		}
	}

	@Override
	public void charge(ServerLevel level, Player player, int elapsed, boolean empowered) {
		if (elapsed % 2 != 0) {
			return;
		}
		// Bring two points together below the crosshair, including when flying vertically.
		double progress = Math.min(1, (elapsed + 2.0) / CastTier.CHARGE_TICKS);
		Vec3 side = player.getViewVector(1).cross(player.getUpVector(1)).normalize();
		Vec3 focus = player.getEyePosition().add(player.getLookAngle().scale(1.5))
				.subtract(player.getUpVector(1).scale(0.38));
		for (int sign : new int[]{-1, 1}) {
			Vec3 point = focus.add(side.scale(sign * (0.55 - progress * 0.49)));
			level.sendParticles(empowered ? ParticleTypes.END_ROD : ParticleTypes.SNOWFLAKE,
					point.x, point.y, point.z, 1, 0.02, 0.02, 0.02, 0);
		}
		if (elapsed < CastTier.CHARGE_TICKS && elapsed % 6 == 0) {
			level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME,
					SoundSource.PLAYERS, 0.8F, (float) (0.7 + progress));
		}
	}

	@Override
	public ClipContext.Fluid fluids(CastTier tier, boolean empowered) {
		return empowered ? ClipContext.Fluid.WATER : ClipContext.Fluid.NONE;
	}

	@Override
	public void impact(ServerLevel level, Player player, BlockHitResult hit, CastTier tier, boolean empowered, int age) {
		if (!empowered) {
			return;
		}
		switch (tier) {
			case STANDARD -> IceTerrain.impact(level, player, hit);
			case ENHANCED -> IceFormation.start(level, player, hit, false);
			case ULTIMATE -> {
				if (age % 10 == 0) {
					IceFormation.glacierImpact(level, player, hit, ABSOLUTE_FREEZE.shape().range());
				}
			}
		}
	}

	@Override
	public void render(ServerLevel level, LivingEntity caster, Vec3 origin, Vec3 end, BeamShape shape,
			CastTier tier, boolean empowered, int age, boolean impact) {
		if (age == 0) {
			level.playSound(null, origin.x, origin.y, origin.z,
					tier == CastTier.ULTIMATE ? SoundEvents.BRITTLE_ICE_CRACK : SoundEvents.ICE_BALL_THROW,
					caster.getSoundSource(), 1.1F, empowered ? 0.7F : 1.1F);
		}
		new BeamPayload(origin, end, shape.radiusAt(origin.distanceTo(end)), tier.ordinal(), impact,
				caster.getId(), empowered ? BeamPayload.Style.ABSOLUTE_ZERO : BeamPayload.Style.FROST).send(level);
	}
}
