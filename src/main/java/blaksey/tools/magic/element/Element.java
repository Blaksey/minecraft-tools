package blaksey.tools.magic.element;

import blaksey.tools.magic.CastTier;
import blaksey.tools.magic.spell.Spell;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;

public interface Element {
	Identifier model(boolean empowered);

	String modeMessage(boolean empowered);

	String readyMessage();

	record Shot(Projectile projectile, double speed, Spell.Cost cost) {}

	Shot createShot(ServerLevel level, Player player, Vec3 direction, CastTier tier, boolean empowered);

	void playCastEffects(ServerLevel level, Player player, Vec3 direction, CastTier tier, boolean empowered);
}
