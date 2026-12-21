package blaksey.tools.client;

import java.util.function.Consumer;

// The first entry is at twelve o'clock. Both hit testing and drawing use the same sectors.
record SpellWheelLayout(int radius, int count) {
	record Span(int left, int right, int y, int sector, boolean rim) {}

	int sector(double x, double y) {
		double distance = Math.hypot(x, y);
		if (distance < radius * 0.31 || distance > radius) {
			return -1;
		}
		return Math.floorMod((int) Math.round(Math.atan2(x, -y) * count / Math.TAU), count);
	}

	int iconX(int index) {
		return (int) Math.round(radius * 0.65 * Math.sin(Math.TAU * index / count));
	}

	int iconY(int index) {
		return (int) Math.round(-radius * 0.65 * Math.cos(Math.TAU * index / count));
	}

	// Build horizontal runs once on resize. No per-pixel trigonometry in the render loop.
	void build(Consumer<Span> output) {
		for (int y = -radius; y <= radius; y++) {
			int left = -radius;
			int previous = -1;
			boolean rim = false;
			for (int x = -radius; x <= radius + 1; x++) {
				int sector = sector(x, y);
				boolean edge = sector >= 0 && Math.hypot(x, y) >= radius - 2;
				if (sector != previous || edge != rim) {
					if (previous >= 0) {
						output.accept(new Span(left, x, y, previous, rim));
					}
					left = x;
					previous = sector;
					rim = edge;
				}
			}
		}
	}
}
