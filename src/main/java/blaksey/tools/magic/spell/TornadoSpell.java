package blaksey.tools.magic.spell;

import blaksey.tools.magic.CastTier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

public record TornadoSpell(Effects effects) implements Spell.Charged {
	@FunctionalInterface
	public interface Contact {
		void affect(ServerLevel level, Mob mob, int age);
	}

	public interface Effects {
		String readyMessage();
		TornadoPattern pattern(CastTier tier, boolean empowered);
		Contact contact(Player caster, boolean empowered);
		void tick(ServerLevel level, Vec3 base, Vec3 travel, double radius, int height, int age,
				CastTier tier, boolean empowered);
	}

	// Only the server tick owns these short-lived funnels. Never retain entities or force chunks to load.
	private static final Map<ServerLevel, List<Funnel>> ACTIVE = new HashMap<>();

	public static void initialize() {
		ServerTickEvents.END_LEVEL_TICK.register(level -> {
			List<Funnel> funnels = ACTIVE.get(level);
			if (funnels != null && level.tickRateManager().runsNormally()) {
				funnels.removeIf(funnel -> !funnel.tick(level));
				if (funnels.isEmpty()) {
					ACTIVE.remove(level);
				}
			}
		});
		ServerLevelEvents.UNLOAD.register((server, level) -> ACTIVE.remove(level));
	}

	@Override
	public String readyMessage() {
		return effects.readyMessage();
	}

	@Override
	public Optional<Cost> cast(ServerLevel level, Player player, CastTier tier, boolean empowered) {
		TornadoPattern pattern = effects.pattern(tier, empowered);
		Vec3 forward = Vec3.directionFromRotation(0, player.getYRot());
		Vec3 eye = player.getEyePosition();
		Vec3 start = eye.add(forward.scale(3));
		if (!available(level, start) || blocked(level, eye, start)) {
			return blockedCast(player);
		}
		HitResult floor = trace(level, start, start.add(0, -48, 0));
		if (floor.getType() != HitResult.Type.BLOCK) {
			return blockedCast(player);
		}

		List<Funnel> funnels = ACTIVE.computeIfAbsent(level, key -> new ArrayList<>());
		Contact contact = effects.contact(player, empowered);
		for (int i = 0; i < pattern.count(); i++) {
			funnels.add(new Funnel(floor.getLocation(), forward, i, pattern, effects, contact, tier, empowered));
		}
		level.playSound(null, player.getX(), player.getY(), player.getZ(),
				SoundEvents.WIND_CHARGE_THROW.value(), SoundSource.PLAYERS, 1.0F, empowered ? 0.55F : 0.85F);
		return Optional.of(new Cost(pattern.durability()));
	}

	private static Optional<Cost> blockedCast(Player player) {
		player.sendOverlayMessage(Component.translatable("message.blakseys-tools.tornado_blocked"));
		return Optional.empty();
	}

	private static boolean available(ServerLevel level, Vec3 pos) {
		return level.getWorldBorder().isWithinBounds(pos) && level.isLoaded(BlockPos.containing(pos));
	}

	private static HitResult trace(ServerLevel level, Vec3 from, Vec3 to) {
		return level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE,
				CollisionContext.empty()));
	}

	private static boolean blocked(ServerLevel level, Vec3 from, Vec3 to) {
		return trace(level, from, to).getType() != HitResult.Type.MISS;
	}

	private static final class Funnel {
		private Vec3 base;
		private final Vec3 forward;
		private final int index;
		private final Contact contact;
		private final TornadoPattern pattern;
		private final Effects effects;
		private final CastTier tier;
		private final boolean empowered;
		private int age;

		Funnel(Vec3 base, Vec3 forward, int index, TornadoPattern pattern, Effects effects, Contact contact,
				CastTier tier, boolean empowered) {
			this.base = base;
			this.forward = forward;
			this.index = index;
			this.contact = contact;
			this.pattern = pattern;
			this.effects = effects;
			this.tier = tier;
			this.empowered = empowered;
		}

		boolean tick(ServerLevel level) {
			Vec3 travel = pattern.step(forward, index, age);
			Vec3 next = base.add(travel);
			if (!available(level, next)) {
				return false;
			}
			// Step over one-block slopes, but stop at walls and cliffs.
			Vec3 top = next.add(0, 1.1, 0);
			HitResult floor = trace(level, top, next.add(0, -3, 0));
			if (floor.getType() != HitResult.Type.BLOCK || blocked(level, base.add(0, 1.1, 0), top)) {
				return false;
			}
			base = floor.getLocation();
			pullMobs(level, travel);
			effects.tick(level, base, travel, pattern.radius(), pattern.height(), age, tier, empowered);
			// Stagger the wind so a whole formation doesn't play the same sound at once.
			if (age % 32 == index * 32 / pattern.count()) {
				level.playSound(null, base.x, base.y, base.z, SoundEvents.BREEZE_IDLE_AIR,
						SoundSource.PLAYERS, 0.8F, empowered ? 0.7F : 1.0F);
			}
			return ++age < pattern.lifetime();
		}

		private void pullMobs(ServerLevel level, Vec3 travel) {
			double r = pattern.radius();
			AABB area = new AABB(base.add(-r, -1, -r), base.add(r, pattern.height(), r));
			Vec3 origin = base.add(0, 0.8, 0);
			for (Mob mob : level.getEntitiesOfClass(Mob.class, area)) {
				Vec3 delta = mob.position().subtract(base);
				if (!mob.isAlive() || !mob.isPushable() || delta.horizontalDistanceSqr() > r * r) {
					continue;
				}
				if (blocked(level, origin, mob.getEyePosition())) {
					continue;
				}
				var wind = pattern.wind(delta.x, delta.y, delta.z);
				Vec3 velocity = travel.add(wind.x(), wind.y(), wind.z());
				mob.setDeltaMovement(mob.getDeltaMovement().lerp(velocity, 0.55));
				mob.needsSync = true;
				contact.affect(level, mob, age);
			}
		}
	}
}
