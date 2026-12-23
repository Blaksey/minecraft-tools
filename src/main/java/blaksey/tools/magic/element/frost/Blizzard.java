package blaksey.tools.magic.element.frost;

import blaksey.tools.FrostPayload;
import blaksey.tools.magic.CastTier;
import blaksey.tools.magic.spell.SkyTarget;
import blaksey.tools.magic.spell.Spell;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class Blizzard implements Spell.Charged {
	private static final Map<ServerLevel, List<Storm>> ACTIVE = new HashMap<>();
	private static final int HEIGHT = FrostPayload.STORM_HEIGHT;

	enum Pattern {
		// Radius, duration in ticks, pulse damage, durability, empowered.
		SNOW(5, 80, 2, 3, false),
		TRAVEL(6, 120, 3, 6, false),
		SHARDS(8, 140, 3, 12, false),
		HAIL(7, 100, 4, 6, true),
		ROAM(9, 160, 5, 12, true),
		WINTER(12, 180, 4, 24, true);

		final int radius;
		final int duration;
		final float damage;
		final int cost;
		final boolean empowered;

		Pattern(int radius, int duration, float damage, int cost, boolean empowered) {
			this.radius = radius;
			this.duration = duration;
			this.damage = damage;
			this.cost = cost;
			this.empowered = empowered;
		}

		static Pattern select(CastTier tier, boolean empowered) {
			return switch (tier) {
				case STANDARD -> empowered ? HAIL : SNOW;
				case ENHANCED -> empowered ? ROAM : TRAVEL;
				case ULTIMATE -> empowered ? WINTER : SHARDS;
			};
		}

		Vec3 offset(Vec3 forward, int age) {
			return switch (this) {
				case TRAVEL -> forward.scale(0.24 * age);
				case ROAM -> forward.scale(0.20 * age).add(
						new Vec3(forward.z, 0, -forward.x).scale(6 * Math.sin(age * Math.TAU / 80)));
				default -> Vec3.ZERO;
			};
		}

		int drops(int age) {
			if (this == SHARDS && age % 5 == 0) {
				return 3;
			}
			return this == WINTER && age % 30 == 0 ? 1 : 0;
		}
	}

	public static void initialize() {
		ServerTickEvents.END_LEVEL_TICK.register(level -> {
			var storms = ACTIVE.get(level);
			if (storms != null && level.tickRateManager().runsNormally()) {
				storms.removeIf(storm -> storm.finished(level));
				if (storms.isEmpty()) {
					ACTIVE.remove(level);
				}
			}
		});
		ServerLevelEvents.UNLOAD.register((server, level) -> ACTIVE.remove(level));
	}

	@Override
	public String readyMessage() {
		return "message.blakseys-tools.blizzard_ready";
	}

	@Override
	public Optional<Cost> cast(ServerLevel level, Player player, CastTier tier, boolean empowered) {
		Vec3 mark = SkyTarget.find(player, true).orElse(null);
		if (mark == null || SkyTarget.surface(level, mark, HEIGHT).orElse(Integer.MAX_VALUE) > mark.y + 0.5) {
			player.sendOverlayMessage(Component.translatable("message.blakseys-tools.blizzard_miss"));
			return Optional.empty();
		}
		var storms = ACTIVE.computeIfAbsent(level, key -> new ArrayList<>());
		UUID owner = player.getUUID();
		// Replace the oldest storm on repeated casts without imposing a cooldown.
		var owned = storms.stream().filter(storm -> storm.owner.equals(owner)).toList();
		if (owned.size() >= 3) {
			storms.remove(owned.getFirst());
		}
		Pattern pattern = Pattern.select(tier, empowered);
		var storm = new Storm(owner, mark, Vec3.directionFromRotation(0, player.getYRot()), pattern,
				level.getGameTime(), level.getRandom().nextDouble() * Math.TAU);
		storm.emit(level, player, 0);
		storms.add(storm);
		level.playSound(null, player.getX(), player.getY(), player.getZ(),
				SoundEvents.WIND_CHARGE_THROW.value(), SoundSource.PLAYERS, 1.5F, empowered ? 0.55F : 0.85F);
		return Optional.of(new Cost(pattern.cost));
	}

	private record Storm(UUID owner, Vec3 mark, Vec3 forward, Pattern pattern, long start, double phase) {
		boolean finished(ServerLevel level) {
			int age = (int) (level.getGameTime() - start);
			if (age >= pattern.duration || !(level.getEntity(owner) instanceof Player player)
					|| !player.isAlive() || player.isSpectator()) {
				return true;
			}
			return age > 0 && !emit(level, player, age);
		}

		boolean emit(ServerLevel level, Player player, int age) {
			Vec3 column = mark.add(pattern.offset(forward, age));
			var ground = SkyTarget.surface(level, column, HEIGHT);
			if (ground.isEmpty()) {
				return false;
			}
			Vec3 base = new Vec3(column.x, ground.getAsInt(), column.z);
			if (age % 3 == 0) {
				var style = pattern.empowered ? FrostPayload.Style.HAIL : FrostPayload.Style.SNOW;
				FreezeEffect.showFrost(level, new FrostPayload(0, base, pattern.radius, style, pattern.empowered ? 12 : 21));
			}
			if (age % 20 == 0) {
				pulse(level, player, base);
			}
			if (pattern.drops(age) > 0) {
				rain(level, player, base, age);
			}
			return true;
		}

		private void pulse(ServerLevel level, Player player, Vec3 base) {
			double radius = pattern.radius;
			level.playSound(null, base.x, base.y + 2, base.z, SoundEvents.WIND_CHARGE_THROW.value(),
					SoundSource.PLAYERS, 2.0F, pattern.empowered ? 0.5F : 0.75F);
			var area = AABB.ofSize(base.add(0, 4, 0), radius * 2, HEIGHT + 4, radius * 2);
			for (var mob : level.getEntitiesOfClass(Mob.class, area)) {
				if (!mob.isAlive() || mob.position().subtract(base).horizontalDistanceSqr() > radius * radius
						|| SkyTarget.surface(level, mob.position(), 0).orElse(Integer.MAX_VALUE) > mob.getEyeY()) {
					continue;
				}
				FreezeEffect.hit(level, player, mob, level.damageSources().indirectMagic(player, player),
						pattern.damage, pattern.empowered);
			}
		}

		private void rain(ServerLevel level, Player player, Vec3 base, int age) {
			boolean winter = pattern == Pattern.WINTER;
			var hits = new HashSet<Integer>();
			for (int i = 0; i < pattern.drops(age); i++) {
				double angle = phase + (winter ? age / 30.0 : age / 5.0 * 3 + i) * 2.399963;
				double reach = winter ? (age == 0 ? 0 : 6) : pattern.radius * Math.sqrt(level.getRandom().nextDouble());
				Vec3 column = base.add(Math.cos(angle) * reach, 0, Math.sin(angle) * reach);
				var ground = SkyTarget.surface(level, column, HEIGHT);
				if (ground.isEmpty() || ground.getAsInt() >= base.y + HEIGHT) {
					continue;
				}
				var shard = new IceShard(level, player, winter ? FrostShot.GLACIER : FrostShot.ICICLE, hits);
				shard.setPos(column.x, base.y + HEIGHT, column.z);
				shard.setDeltaMovement(0, winter ? -0.85 : -1.4, 0);
				level.addFreshEntity(shard);
			}
		}
	}
}
