package blaksey.tools.magic.element.frost;

import blaksey.tools.magic.CastTier;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.phys.Vec3;

enum FrostShot {
	// Damage, speed, durability, blast radius, visual scale, empowered.
	ICICLE(6, 1.8, 1, 0, 1.4F, false),
	FAN(8, 1.8, 2, 0, 1.4F, false),
	SPEAR(10, 1.8, 3, 4, 2.5F, false),
	CLUSTER(10, 2.5, 1, 2, 1.8F, true),
	BARRAGE(12, 2.5, 2, 0, 2.8F, true),
	GLACIER(14, 2.5, 3, 8, 5.6F, true);

	final float damage;
	final double speed;
	final int cost;
	final double radius;
	final float scale;
	final boolean empowered;

	FrostShot(float damage, double speed, int cost, double radius, float scale, boolean empowered) {
		this.damage = damage;
		this.speed = speed;
		this.cost = cost;
		this.radius = radius;
		this.scale = scale;
		this.empowered = empowered;
	}

	static FrostShot select(CastTier tier, boolean empowered) {
		return switch (tier) {
			case STANDARD -> empowered ? CLUSTER : ICICLE;
			case ENHANCED -> empowered ? BARRAGE : FAN;
			case ULTIMATE -> empowered ? GLACIER : SPEAR;
		};
	}

	List<Vec3> directions(Vec3 aim, float yaw) {
		if (this != FAN && this != CLUSTER && this != BARRAGE) {
			return List.of(aim);
		}
		// Yaw supplies a stable horizontal axis even when aiming straight down in flight.
		double angle = Math.toRadians(yaw);
		Vec3 side = new Vec3(Math.cos(angle), 0, Math.sin(angle));
		Vec3 up = aim.cross(side).normalize();
		List<Vec3> rays = new ArrayList<>();
		rays.add(aim);
		if (this == BARRAGE) {
			for (int ring = 1; ring <= 2; ring++) {
				for (int i = 0; i < ring * 4; i++) {
					double phase = (i + 0.5) * Math.TAU / (ring * 4);
					double spread = Math.tan(Math.toRadians(7 * ring));
					rays.add(aim.add(side.scale(spread * Math.cos(phase)))
							.add(up.scale(spread * Math.sin(phase))).normalize());
				}
			}
		} else {
			int pairs = this == FAN ? 2 : 1;
			for (int i = 1; i <= pairs; i++) {
				Vec3 offset = side.scale(Math.tan(Math.toRadians(i * (this == FAN ? 7 : 6))));
				rays.add(aim.add(offset).normalize());
				rays.add(aim.subtract(offset).normalize());
			}
		}
		return rays;
	}
}
