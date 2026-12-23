package blaksey.tools.magic.spell;

import java.util.Optional;
import java.util.OptionalInt;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class SkyTarget {
	private static final int RANGE = 48;

	private SkyTarget() {}

	public static Optional<Vec3> find(Player player, boolean fluids) {
		Vec3 eye = player.getEyePosition();
		HitResult block = player.pick(RANGE, 1.0F, fluids);
		Vec3 end = block.getLocation();
		EntityHitResult mob = ProjectileUtil.getEntityHitResult(player, eye, end,
				player.getBoundingBox().expandTowards(end.subtract(eye)).inflate(1),
				entity -> entity instanceof LivingEntity && !entity.isSpectator() && entity.isPickable(),
				eye.distanceToSqr(end));
		if (mob != null) {
			return Optional.of(mob.getEntity().position());
		}
		if (block instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
			// Center the strike in the selected column even for a hit on a vertical face.
			return Optional.of(Vec3.atBottomCenterOf(hit.getBlockPos().above()));
		}
		return Optional.empty();
	}

	public static OptionalInt surface(ServerLevel level, Vec3 column, int clearance) {
		BlockPos pos = BlockPos.containing(column);
		if (level.dimensionType().hasCeiling() || !level.getWorldBorder().isWithinBounds(pos)
				|| !level.isLoaded(pos)) {
			return OptionalInt.empty();
		}
		int surface = level.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ());
		if (surface <= level.getMinY() || surface + clearance > level.getMaxY()) {
			return OptionalInt.empty();
		}
		return OptionalInt.of(surface);
	}
}
