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
		Element.Shot shot = element.createShot(level, player, direction, tier, empowered);
		return launch(level, player, tier, empowered, element, shot, direction);
	}

	static Optional<Cost> launch(ServerLevel level, Player player, CastTier tier, boolean empowered,
			Element element, Element.Shot shot, Vec3 direction) {
		Projectile projectile = shot.projectile();
		projectile.setDeltaMovement(direction.scale(shot.speed()));
		// Keep the launch point close to the eyes so shots hit nearby walls.
		projectile.setPos(player.getEyePosition().add(direction.scale(0.2)));
		if (!level.addFreshEntity(projectile)) {
			return Optional.empty();
		}

		element.playCastEffects(level, player, direction, tier, empowered);
		return Optional.of(shot.cost());
	}
}
