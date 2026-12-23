package blaksey.tools.magic.spell;

import blaksey.tools.magic.CastTier;
import net.minecraft.world.phys.Vec3;

public record TornadoPattern(int count, double radius, int height, int lifetime, double speed,
		int durability, Formation formation) {
	public enum Formation { FAN, CROSSING, RING }

	public TornadoPattern(int count, double radius, int height, int lifetime, double speed, int durability) {
		this(count, radius, height, lifetime, speed, durability, Formation.FAN);
	}

	public static TornadoPattern select(CastTier tier, boolean empowered) {
		return switch (tier) {
			case STANDARD -> empowered ? new TornadoPattern(1, 5, 8, 80, 0.30, 5)
					: new TornadoPattern(1, 3, 5, 60, 0.22, 2);
			case ENHANCED -> empowered ? new TornadoPattern(1, 8, 14, 140, 0.32, 10)
					: new TornadoPattern(1, 5, 9, 100, 0.25, 5);
			case ULTIMATE -> empowered ? new TornadoPattern(5, 6, 12, 160, 0.32, 22)
					: new TornadoPattern(3, 4, 8, 120, 0.27, 12);
		};
	}

	double angle(int index) {
		return Math.toRadians(18 * (index - count / 2));
	}

	// Advance by the change in offset so each funnel still checks the ground along its own path.
	Vec3 step(Vec3 forward, int index, int age) {
		if (formation == Formation.FAN) {
			return forward.yRot((float) angle(index)).scale(speed);
		}
		Vec3 side = new Vec3(forward.z, 0, -forward.x);
		return forward.scale(speed).add(offset(forward, side, index, age + 1))
				.subtract(offset(forward, side, index, age));
	}

	private Vec3 offset(Vec3 forward, Vec3 side, int index, int ticks) {
		if (formation == Formation.CROSSING) {
			return side.scale((index == 0 ? 1 : -1) * 6 * Math.sin(ticks * Math.PI / 56));
		}
		double phase = Math.TAU * (index / (double) count + ticks / 120.0);
		double distance = 8 * Math.min(1, ticks / 40.0);
		return side.scale(Math.cos(phase) * distance).add(forward.scale(Math.sin(phase) * distance));
	}

	record Wind(double x, double y, double z) {}

	// Mix an inward pull with a perpendicular flow. Ease off the lift at the crown.
	Wind wind(double dx, double dy, double dz) {
		double distance = Math.hypot(dx, dz);
		double scale = Math.max(0.5, distance);
		double pull = 0.45 * distance / radius;
		double spin = 0.35 * Math.min(1, distance);
		double lift = Math.clamp((height * 0.8 - dy) * 0.16, -0.15, 0.45);
		return new Wind((-dx * pull - dz * spin) / scale, lift, (-dz * pull + dx * spin) / scale);
	}
}
