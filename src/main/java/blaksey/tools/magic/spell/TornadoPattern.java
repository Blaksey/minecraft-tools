package blaksey.tools.magic.spell;

import blaksey.tools.magic.CastTier;

record TornadoPattern(int count, double radius, int height, int lifetime, double speed,
		int cooldownTicks, int durability) {
	static TornadoPattern select(CastTier tier, boolean empowered) {
		return switch (tier) {
			case STANDARD -> empowered ? new TornadoPattern(1, 5, 8, 80, 0.30, 90, 5)
					: new TornadoPattern(1, 3, 5, 60, 0.22, 70, 2);
			case ENHANCED -> empowered ? new TornadoPattern(1, 8, 14, 140, 0.32, 160, 10)
					: new TornadoPattern(1, 5, 9, 100, 0.25, 120, 5);
			case ULTIMATE -> empowered ? new TornadoPattern(5, 6, 12, 160, 0.32, 240, 22)
					: new TornadoPattern(3, 4, 8, 120, 0.27, 180, 12);
		};
	}

	double angle(int index) {
		return Math.toRadians(18 * (index - count / 2));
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
