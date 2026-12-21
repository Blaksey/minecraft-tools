package blaksey.tools.magic.spell;

import blaksey.tools.magic.CastTier;

record MeteorPattern(int count, int radius, int power, int cooldownTicks, int durability) {
	static MeteorPattern select(CastTier tier, boolean inferno) {
		return switch (tier) {
			case STANDARD -> inferno ? new MeteorPattern(1, 0, 6, 60, 5) : new MeteorPattern(1, 0, 3, 40, 2);
			case ENHANCED -> inferno ? new MeteorPattern(7, 10, 4, 120, 12) : new MeteorPattern(5, 6, 2, 80, 6);
			case ULTIMATE -> inferno ? new MeteorPattern(13, 16, 6, 240, 24) : new MeteorPattern(9, 10, 4, 160, 12);
		};
	}

	// Start at the target, then spread impacts evenly across the disk in a golden-angle spiral.
	record Offset(double x, int height, double z) {}

	Offset offset(int index, double rotation) {
		double distance = radius * Math.sqrt((double) index / Math.max(1, count - 1));
		double angle = rotation + index * Math.PI * (3 - Math.sqrt(5));
		return new Offset(distance * Math.cos(angle), 24 + 6 * index, distance * Math.sin(angle));
	}
}
