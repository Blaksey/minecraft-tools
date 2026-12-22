package blaksey.tools.magic.element;

import blaksey.tools.magic.CastTier;
import blaksey.tools.magic.spell.Spell;
import java.util.List;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;

public interface Element {
	Identifier model(boolean empowered);

	String modeMessage(boolean empowered);

	String readyMessage();

	record Shot(Projectile projectile, Vec3 direction) {}

	record Volley(List<Shot> shots, double speed, Spell.Cost cost) {
		public Volley(Projectile projectile, Vec3 direction, double speed, Spell.Cost cost) {
			this(List.of(new Shot(projectile, direction)), speed, cost);
		}
	}

	Volley createVolley(ServerLevel level, Player player, Vec3 direction, CastTier tier, boolean empowered);

	void playCastEffects(ServerLevel level, Player player, Vec3 direction, CastTier tier, boolean empowered);

	// A burst on the aim line fills the caster's view while standing still.
	static void showLaunchToOthers(ServerLevel level, Player caster, Vec3 direction,
			ParticleOptions particle, int count, double speed) {
		Vec3 burst = caster.getEyePosition().add(direction.scale(0.9));
		for (var viewer : level.players()) {
			if (viewer != caster) {
				level.sendParticles(viewer, particle, false, false, burst.x, burst.y, burst.z,
						count, 0.12, 0.12, 0.12, speed);
			}
		}
	}
}
