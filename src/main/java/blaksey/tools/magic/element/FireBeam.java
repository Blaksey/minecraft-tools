package blaksey.tools.magic.element;

import blaksey.tools.FireBeamPayload;
import blaksey.tools.magic.spell.BeamShape;
import blaksey.tools.magic.spell.BeamSpell;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class FireBeam implements BeamSpell.Effects {
	private static final BeamShape FLAMETHROWER = new BeamShape(12, 3);
	private static final BeamShape SOLAR_BEAM = new BeamShape(48, 0);

	@Override
	public BeamShape shape(boolean empowered) {
		return empowered ? SOLAR_BEAM : FLAMETHROWER;
	}

	@Override
	public void hit(ServerLevel level, Player caster, LivingEntity target, boolean empowered) {
		if (target.fireImmune()) {
			return;
		}
		DamageSource fire = new DamageSource(level.damageSources().inFire().typeHolder(), caster);
		if (target.hurtServer(level, fire, empowered ? 7.0F : 3.0F) && !target.isInWaterOrRain()) {
			target.igniteForSeconds(empowered ? 5 : 3);
		}
	}

	@Override
	public void render(ServerLevel level, Vec3 origin, Vec3 end, BeamShape shape) {
		var frame = new FireBeamPayload(origin, end, shape.radiusAt(origin.distanceTo(end)));
		for (var viewer : PlayerLookup.around(level, origin, 64)) {
			if (ServerPlayNetworking.canSend(viewer, FireBeamPayload.TYPE)) {
				ServerPlayNetworking.send(viewer, frame);
			}
		}
	}
}
