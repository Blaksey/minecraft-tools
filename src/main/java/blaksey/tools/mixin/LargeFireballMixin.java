package blaksey.tools.mixin;

import blaksey.tools.item.FireballStaffItem;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LargeFireball.class)
public abstract class LargeFireballMixin {
	@Shadow private int explosionPower;

	@Inject(method = "onHit", at = @At("RETURN"))
	private void blakseysTools$igniteSplashImpact(HitResult hit, CallbackInfo info) {
		LargeFireball fireball = (LargeFireball) (Object) this;
		if (!(hit instanceof BlockHitResult blockHit) || !(fireball.level() instanceof ServerLevel level)
				|| !fireball.entityTags().contains(FireballStaffItem.INFERNO_SHOT_TAG)
				|| fireball.entityTags().contains(FireballStaffItem.DESTRUCTIVE_SHOT_TAG)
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

	@Inject(method = "explode", at = @At("HEAD"), cancellable = true)
	private void blakseysTools$explodeStaffShot(ServerLevel level, CallbackInfo info) {
		LargeFireball fireball = (LargeFireball) (Object) this;
		if (!fireball.entityTags().contains(FireballStaffItem.EXPLOSIVE_SHOT_TAG)) {
			return;
		}

		// Check exposure before the blast can remove cover.
		Vec3 center = fireball.position();
		boolean inferno = fireball.entityTags().contains(FireballStaffItem.INFERNO_SHOT_TAG);
		double radius = explosionPower * 2.0;
		for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, fireball.getBoundingBox().inflate(radius))) {
			if (target.distanceToSqr(center) <= radius * radius && !target.isSpectator()
					&& !target.fireImmune() && !target.isInWaterOrRain()
					&& ServerExplosion.getSeenPercent(center, target) > 0) {
				target.igniteForSeconds(inferno ? 12 : 4);
			}
		}

		boolean griefing = level.getGameRules().get(GameRules.MOB_GRIEFING);
		boolean destructive = griefing && fireball.entityTags().contains(FireballStaffItem.DESTRUCTIVE_SHOT_TAG);
		level.explode(fireball, fireball.getX(), fireball.getY(), fireball.getZ(),
				explosionPower, griefing, destructive ? Level.ExplosionInteraction.MOB : Level.ExplosionInteraction.NONE);
		info.cancel();
	}
}
