package blaksey.tools.magic.element.frost;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

record FrostHit(boolean freeze, boolean empowered, float bonus, double radius) {
	private static final int CHILL_TICKS = 80;
	private static final int FREEZE_TICKS = 40;

	static FrostHit next(MobEffectInstance current, boolean empowered) {
		return next(current, empowered, false);
	}

	static FrostHit next(MobEffectInstance current, boolean empowered, boolean instantFreeze) {
		if (current != null && current.getAmplifier() >= 1) {
			return new FrostHit(false, empowered, empowered ? 10 : 6, empowered ? 5 : 3);
		}
		return new FrostHit(instantFreeze || empowered || current != null, empowered, 0, 0);
	}

	MobEffectInstance effect(Holder<MobEffect> frost) {
		// Hidden effects count down alongside the active effect, leaving two seconds of chill.
		var chill = new MobEffectInstance(frost, CHILL_TICKS, 0, false, false, false);
		return freeze ? new MobEffectInstance(frost, FREEZE_TICKS, 1, false, false, false, chill) : chill;
	}
}
