package blaksey.tools.magic.element;

import blaksey.tools.magic.CastTier;
import blaksey.tools.magic.spell.TornadoSpell;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.Vec3;

public final class FireTornado implements TornadoSpell.Effects {
	@Override
	public String readyMessage() {
		return "message.blakseys-tools.tornado_ready";
	}

	@Override
	public void affect(Mob mob, boolean empowered) {
		if (!mob.fireImmune() && !mob.isInWaterOrRain()) {
			mob.igniteForSeconds(empowered ? 6 : 3);
		}
	}

	@Override
	public void tick(ServerLevel level, Vec3 base, double radius, int height, int age, CastTier tier, boolean empowered) {
		if (tier != CastTier.STANDARD && age % (empowered ? 6 : 12) == 0
				&& level.getGameRules().get(GameRules.MOB_GRIEFING)) {
			BlockPos pos = BlockPos.containing(base.add(0, 0.01, 0));
			if (level.isEmptyBlock(pos) && !level.isRainingAt(pos)) {
				var fire = BaseFireBlock.getState(level, pos);
				if (fire.canSurvive(level, pos)) {
					level.setBlockAndUpdate(pos, fire);
				}
			}
		}

		if (age % 2 != 0) {
			return;
		}
		// Two widening spirals with a rising phase trace the rotating funnel.
		for (int i = 0; i < 20; i++) {
			double fraction = (i / 2 + (age % 10) / 10.0) / 10.0;
			double angle = age * 0.32 - fraction * Math.TAU + (i % 2) * Math.PI;
			double width = radius * (0.12 + 0.65 * fraction * fraction);
			Vec3 point = base.add(Math.cos(angle) * width, fraction * height, Math.sin(angle) * width);
			level.sendParticles(ParticleTypes.FLAME, point.x, point.y, point.z,
					empowered ? 3 : 2, 0.13, 0.18, 0.13, 0.015);
		}
		level.sendParticles(ParticleTypes.LARGE_SMOKE, base.x, base.y + height, base.z,
				5, radius * 0.35, 0.35, radius * 0.35, 0.04);
	}
}
