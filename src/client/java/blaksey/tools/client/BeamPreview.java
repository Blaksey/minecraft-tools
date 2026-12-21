package blaksey.tools.client;

import blaksey.tools.FireBeamPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.world.phys.Vec3;

final class BeamPreview {
	private BeamPreview() {}

	static void draw(Minecraft client, FireBeamPayload frame) {
		if (client.level == null) {
			return;
		}
		Vec3 axis = frame.end().subtract(frame.origin());
		double length = axis.length();
		if (length < 0.5 || length > 49) {
			return;
		}
		Vec3 forward = axis.normalize();
		Vec3 reference = Math.abs(forward.y) > 0.99 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
		Vec3 right = forward.cross(reference).normalize();
		Vec3 up = right.cross(forward);
		var random = client.particleEngine.getRandom();
		boolean ray = frame.radius() == 0;
		double step = client.options.particles().get() == ParticleStatus.ALL ? 0.4 : 0.8;
		// Start slightly below the crosshair and converge on the authoritative endpoint.
		Vec3 muzzle = frame.origin().subtract(up.scale(0.25));
		for (double d = 0.5; d < length; d += step) {
			double t = d / length;
			Vec3 point = muzzle.lerp(frame.end(), t);
			if (!ray) {
				double angle = random.nextDouble() * Math.TAU;
				double radius = frame.radius() * t * Math.sqrt(random.nextDouble());
				point = point.add(right.scale(Math.cos(angle) * radius)).add(up.scale(Math.sin(angle) * radius));
			}
			var particle = client.particleEngine.createParticle(ray ? ParticleTypes.SMALL_FLAME : ParticleTypes.FLAME,
					point.x, point.y, point.z, 0, 0, 0);
			if (particle != null) {
				particle.setLifetime(ray ? 3 : 5);
			}
		}
	}
}
