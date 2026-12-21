package blaksey.tools.magic.element;

import blaksey.tools.FireTornadoPayload;
import blaksey.tools.magic.CastTier;
import blaksey.tools.magic.spell.TornadoSpell;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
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
		var frame = new FireTornadoPayload(base, travel, radius, height, age);
		for (var player : PlayerLookup.around(level, base, 64)) {
			if (ServerPlayNetworking.canSend(player, FireTornadoPayload.TYPE)) {
				ServerPlayNetworking.send(player, frame);
			}
		}
		level.sendParticles(ParticleTypes.LARGE_SMOKE, base.x, base.y + height, base.z,
				5, radius * 0.35, 0.35, radius * 0.35, 0.04);
	}
}
