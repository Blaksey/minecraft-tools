package blaksey.tools.mixin;

import blaksey.tools.item.FireballStaffItem;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LargeFireball.class)
public abstract class LargeFireballMixin {
	@Shadow private int explosionPower;

	@Inject(method = "explode", at = @At("HEAD"), cancellable = true)
	private void blakseysTools$explodeStaffShot(ServerLevel level, CallbackInfo info) {
		LargeFireball fireball = (LargeFireball) (Object) this;
		if (!fireball.entityTags().contains(FireballStaffItem.EXPLOSIVE_SHOT_TAG)) {
			return;
		}

		// Keep blast damage and knockback, but disable fire and block destruction.
		level.explode(fireball, fireball.getX(), fireball.getY(), fireball.getZ(),
				explosionPower, false, Level.ExplosionInteraction.NONE);
		info.cancel();
	}
}
