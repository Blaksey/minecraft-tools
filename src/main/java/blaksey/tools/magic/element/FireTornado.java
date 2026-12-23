package blaksey.tools.magic.element;

import blaksey.tools.TornadoPayload;
import blaksey.tools.magic.CastTier;
import blaksey.tools.magic.spell.TornadoPattern;
import blaksey.tools.magic.spell.TornadoSpell;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.Vec3;

public final class FireTornado implements TornadoSpell.Effects {
	@Override
	public String readyMessage() {
		return "message.blakseys-tools.tornado_ready";
	}

	@Override
	public TornadoPattern pattern(CastTier tier, boolean empowered) {
		return TornadoPattern.select(tier, empowered);
	}

	@Override
	public TornadoSpell.Contact contact(Player caster, boolean empowered) {
		return (level, mob, age) -> {
			if (!mob.fireImmune() && !mob.isInWaterOrRain()) {
				mob.igniteForSeconds(empowered ? 6 : 3);
			}
		};
	}

	@Override
	public void tick(ServerLevel level, Vec3 base, Vec3 travel, double radius, int height, int age,
			CastTier tier, boolean empowered) {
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

		if (age % 3 != 0) {
			return;
		}
		new TornadoPayload(base, travel, radius, height, age, TornadoPayload.Style.FIRE).send(level);
		level.sendParticles(ParticleTypes.LARGE_SMOKE, base.x, base.y + height, base.z,
				5, radius * 0.35, 0.35, radius * 0.35, 0.04);
	}
}
