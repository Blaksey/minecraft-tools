package blaksey.tools.magic.spell;

import blaksey.tools.magic.CastTier;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;

public interface Spell {
	record Cost(int durability) {}

	interface Charged extends Spell {
		String readyMessage();

		// Return the cost only after the cast succeeds.
		Optional<Cost> cast(ServerLevel level, Player player, CastTier tier, boolean empowered);
	}

	interface Continuous extends Spell {
		int channel(ServerLevel level, Player player, int elapsedTicks, boolean empowered);
		void charge(ServerLevel level, Player player, int elapsedTicks, boolean empowered);
	}
}
