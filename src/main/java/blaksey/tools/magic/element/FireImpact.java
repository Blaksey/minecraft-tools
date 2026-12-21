package blaksey.tools.magic.element;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class FireImpact {
	private FireImpact() {}

	public static void igniteSplash(LargeFireball fireball, HitResult hit) {
		if (!(hit instanceof BlockHitResult blockHit) || !(fireball.level() instanceof ServerLevel level)
				|| !fireball.entityTags().contains(FireElement.INFERNO_SHOT_TAG)
				|| fireball.entityTags().contains(FireElement.DESTRUCTIVE_SHOT_TAG)
				|| !level.getGameRules().get(GameRules.MOB_GRIEFING)) {
			return;
		}

		// Explosion fires are random. Also ignite the face actually struck by Fire Splash.
		BlockPos pos = blockHit.getBlockPos().relative(blockHit.getDirection());
		if (level.isEmptyBlock(pos)) {
			BlockState fire = BaseFireBlock.getState(level, pos);
			if (fire.canSurvive(level, pos)) {
				level.setBlockAndUpdate(pos, fire);
			}
		}
	}

	public static void explode(ServerLevel level, LargeFireball fireball, int explosionPower) {
		explode(level, fireball, fireball.position(), explosionPower,
				fireball.entityTags().contains(FireElement.INFERNO_SHOT_TAG),
				fireball.entityTags().contains(FireElement.DESTRUCTIVE_SHOT_TAG));
	}

	public static void explode(ServerLevel level, Entity source, Vec3 center, int explosionPower,
			boolean inferno, boolean destructive) {
		// Check exposure before the blast can remove cover.
		double radius = explosionPower * 2.0;
		AABB area = AABB.ofSize(center, radius * 2, radius * 2, radius * 2);
		for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area)) {
			if (target.distanceToSqr(center) <= radius * radius && !target.isSpectator()
					&& !target.fireImmune() && !target.isInWaterOrRain()
					&& ServerExplosion.getSeenPercent(center, target) > 0) {
				target.igniteForSeconds(inferno ? 12 : 4);
			}
		}

		boolean griefing = level.getGameRules().get(GameRules.MOB_GRIEFING);
		level.explode(source, center.x, center.y, center.z, explosionPower, griefing,
				griefing && destructive ? Level.ExplosionInteraction.MOB : Level.ExplosionInteraction.NONE);
	}
}
