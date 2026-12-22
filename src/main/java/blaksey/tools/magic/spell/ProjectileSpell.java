package blaksey.tools.magic.spell;

import blaksey.tools.magic.CastTier;
import blaksey.tools.magic.element.Element;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;

public record ProjectileSpell(Element element) implements Spell.Charged {
	@Override
	public String readyMessage() {
		return element.readyMessage();
	}

	@Override
	public Optional<Cost> cast(ServerLevel level, Player player, CastTier tier, boolean empowered) {
		Vec3 direction = player.getLookAngle();
		var volley = element.createVolley(level, player, direction, tier, empowered);
		return launch(level, player, tier, empowered, element, volley, direction);
	}

	static Optional<Cost> launch(ServerLevel level, Player player, CastTier tier, boolean empowered,
			Element element, Element.Volley volley, Vec3 direction) {
		boolean launched = false;
		for (var shot : volley.shots()) {
			Projectile projectile = shot.projectile();
			projectile.setDeltaMovement(shot.direction().scale(volley.speed()));
			// Keep the launch point close to the eyes so shots hit nearby walls.
			projectile.setPos(player.getEyePosition().add(shot.direction().scale(0.2)));
			launched |= level.addFreshEntity(projectile);
		}
		if (!launched) {
			return Optional.empty();
		}

		element.playCastEffects(level, player, direction, tier, empowered);
		return Optional.of(volley.cost());
	}
}
