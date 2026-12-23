package blaksey.tools.magic.spell;

import blaksey.tools.magic.CastTier;
import java.util.Optional;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;

public record MeteorSpell(Factory factory) implements Spell.Charged {
	private static final Vec3 DOWN = new Vec3(0, -1, 0);

	@FunctionalInterface
	public interface Factory {
		Projectile create(ServerLevel level, Player player, Vec3 direction, int power, boolean empowered);
	}

	@Override
	public String readyMessage() {
		return "message.blakseys-tools.meteor_ready";
	}

	@Override
	public Optional<Cost> cast(ServerLevel level, Player player, CastTier tier, boolean empowered) {
		Optional<Vec3> target = SkyTarget.find(player, false);
		if (target.isEmpty()) {
			player.sendOverlayMessage(Component.translatable("message.blakseys-tools.meteor_miss"));
			return Optional.empty();
		}

		MeteorPattern pattern = MeteorPattern.select(tier, empowered);
		double rotation = level.getRandom().nextDouble() * Math.TAU;
		Vec3 mark = target.get();
		if (!launch(level, player, mark, pattern.offset(0, rotation), pattern.power(), empowered)) {
			player.sendOverlayMessage(Component.translatable("message.blakseys-tools.meteor_blocked"));
			return Optional.empty();
		}
		// Skip unavailable outer columns without cancelling the center strike.
		for (int i = 1; i < pattern.count(); i++) {
			launch(level, player, mark, pattern.offset(i, rotation), pattern.power(), empowered);
		}

		level.sendParticles(ParticleTypes.FLAME, mark.x, mark.y + 0.5, mark.z, 30, 0.6, 0.2, 0.6, 0.04);
		level.playSound(null, player.getX(), player.getY(), player.getZ(),
				SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1.0F, empowered ? 0.5F : 0.8F);
		return Optional.of(new Cost(pattern.durability()));
	}

	private boolean launch(ServerLevel level, Player player, Vec3 target, MeteorPattern.Offset offset,
			int power, boolean empowered) {
		Vec3 column = target.add(offset.x(), 0, offset.z());
		var ground = SkyTarget.surface(level, column, 4);
		if (ground.isEmpty()) {
			return false;
		}
		int surface = ground.getAsInt();

		// Stagger impacts using flight time. Every projectile follows normal collision rules.
		double y = Math.min(level.getMaxY(), Math.max(surface, column.y) + offset.height());
		Projectile meteor = factory.create(level, player, DOWN, power, empowered);
		meteor.setPos(column.x, y, column.z);
		meteor.setDeltaMovement(DOWN.scale(1.9));
		return level.addFreshEntity(meteor);
	}
}
