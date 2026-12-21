package blaksey.tools.magic.spell;

import java.util.Optional;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public record BeamShape(double range, double endRadius) {
	public boolean isRay() {
		return endRadius == 0;
	}

	public double radiusAt(double distance) {
		return endRadius * distance / range;
	}

	// The axis ends at the first solid block. A ray uses the actual entry point
	// so a large target whose center lies past the endpoint can still be hit.
	Optional<Vec3> contact(Vec3 origin, Vec3 end, AABB box) {
		if (box.contains(origin)) {
			return Optional.of(origin);
		}
		Optional<Vec3> direct = box.clip(origin, end);
		if (isRay() || direct.isPresent()) {
			return direct;
		}

		Vec3 axis = end.subtract(origin);
		double distance = box.getCenter().subtract(origin).dot(axis.normalize());
		if (distance <= 0 || distance > axis.length()) {
			return Optional.empty();
		}
		Vec3 point = origin.add(axis.normalize().scale(distance));
		Vec3 nearest = new Vec3(Math.clamp(point.x, box.minX, box.maxX),
				Math.clamp(point.y, box.minY, box.maxY), Math.clamp(point.z, box.minZ, box.maxZ));
		double radius = radiusAt(distance);
		return point.distanceToSqr(nearest) <= radius * radius ? Optional.of(nearest) : Optional.empty();
	}
}
