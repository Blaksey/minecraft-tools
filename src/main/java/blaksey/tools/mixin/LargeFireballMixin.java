package blaksey.tools.mixin;

import blaksey.tools.magic.element.FireElement;
import blaksey.tools.magic.element.FireImpact;
import blaksey.tools.magic.spell.ChainSpell;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LargeFireball.class)
public abstract class LargeFireballMixin {
	@Shadow private int explosionPower;

	@Inject(method = "onHit", at = @At("HEAD"))
	private void blakseysTools$markChainTargets(HitResult hit, CallbackInfo info) {
		LargeFireball fireball = (LargeFireball) (Object) this;
		if (fireball.level() instanceof ServerLevel level && fireball.entityTags().contains(ChainSpell.TAG)) {
			ChainSpell.onImpact(level, fireball, hit);
		}
	}

	@Inject(method = "onHit", at = @At("RETURN"))
	private void blakseysTools$igniteSplashImpact(HitResult hit, CallbackInfo info) {
		LargeFireball fireball = (LargeFireball) (Object) this;
		FireImpact.igniteSplash(fireball, hit);
	}

	@Inject(method = "explode", at = @At("HEAD"), cancellable = true)
	private void blakseysTools$explodeStaffShot(ServerLevel level, CallbackInfo info) {
		LargeFireball fireball = (LargeFireball) (Object) this;
		if (!fireball.entityTags().contains(FireElement.EXPLOSIVE_SHOT_TAG)) {
			return;
		}

		FireImpact.explode(level, fireball, explosionPower);
		info.cancel();
	}
}
