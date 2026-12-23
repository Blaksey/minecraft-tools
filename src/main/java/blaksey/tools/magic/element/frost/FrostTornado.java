package blaksey.tools.magic.element.frost;

import blaksey.tools.TornadoPayload;
import blaksey.tools.magic.CastTier;
import blaksey.tools.magic.spell.TornadoPattern;
import blaksey.tools.magic.spell.TornadoPattern.Formation;
import blaksey.tools.magic.spell.TornadoSpell;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class FrostTornado implements TornadoSpell.Effects {
	@Override
	public String readyMessage() {
		return "message.blakseys-tools.ice_tornado_ready";
	}

	@Override
	public TornadoPattern pattern(CastTier tier, boolean empowered) {
		if (!empowered) {
			return TornadoPattern.select(tier, false);
		}
		// Count, radius, height, lifetime, forward speed, durability and formation.
		return switch (tier) {
			case STANDARD -> new TornadoPattern(1, 5, 9, 80, 0.30, 5);
			case ENHANCED -> new TornadoPattern(2, 5, 12, 140, 0.27, 10, Formation.CROSSING);
			case ULTIMATE -> new TornadoPattern(6, 5, 14, 180, 0.24, 22, Formation.RING);
		};
	}

	@Override
	public TornadoSpell.Contact contact(Player caster, boolean empowered) {
		UUID owner = caster.getUUID();
		Pulses pulses = new Pulses();
		return (level, mob, age) -> {
			if (pulses.firstHit(age, mob.getId()) && level.getEntity(owner) instanceof Player player
					&& player.isAlive() && !player.isSpectator()) {
				FreezeEffect.hit(level, player, mob, level.damageSources().indirectMagic(player, player),
						empowered ? 4 : 2, empowered);
			}
		};
	}

	// Sibling funnels share one pulse. Keep only IDs, never references to mobs or the caster.
	static final class Pulses {
		private final Set<Integer> struck = new HashSet<>();
		private int pulse = -1;

		boolean firstHit(int age, int id) {
			if (age % 10 != 0) {
				return false;
			}
			if (age != pulse) {
				pulse = age;
				struck.clear();
			}
			return struck.add(id);
		}
	}

	@Override
	public void tick(ServerLevel level, Vec3 base, Vec3 travel, double radius, int height, int age,
			CastTier tier, boolean empowered) {
		if (age % 3 == 0) {
			new TornadoPayload(base, travel, radius, height, age,
					empowered ? TornadoPayload.Style.ABSOLUTE_ZERO : TornadoPayload.Style.FROST).send(level);
		}
	}
}
