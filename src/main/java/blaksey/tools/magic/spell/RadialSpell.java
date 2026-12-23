package blaksey.tools.magic.spell;

import blaksey.tools.magic.CastTier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

// A wave stays at the cast position. Only the server decides when its edge reaches a mob.
public abstract class RadialSpell implements Spell.Charged {
	public record Pattern(int radius, int ticks, float damage, int durability, int echoDelay) {
		public double reach(int age) {
			return (double) radius * (age + 1) / ticks;
		}
	}

	private static final Map<ServerLevel, List<Wave>> ACTIVE = new HashMap<>();

	public static void initialize() {
		ServerTickEvents.END_LEVEL_TICK.register(level -> {
			var waves = ACTIVE.get(level);
			if (waves != null && level.tickRateManager().runsNormally()) {
				waves.removeIf(wave -> wave.finished(level));
				if (waves.isEmpty()) {
					ACTIVE.remove(level);
				}
			}
		});
		ServerLevelEvents.UNLOAD.register((server, level) -> ACTIVE.remove(level));
	}

	public abstract Pattern pattern(CastTier tier, boolean empowered);
	protected abstract void advance(ServerLevel level, Player caster, Vec3 center, Pattern pattern, int age, boolean echo);
	protected abstract void hit(ServerLevel level, Player caster, Mob mob, Pattern pattern, boolean echo);

	@Override
	public Optional<Cost> cast(ServerLevel level, Player player, CastTier tier, boolean empowered) {
		Pattern pattern = pattern(tier, empowered);
		Vec3 eye = player.getEyePosition();
		var floor = level.clip(new ClipContext(eye, eye.add(0, -48, 0), ClipContext.Block.COLLIDER,
				ClipContext.Fluid.WATER, player));
		Vec3 center = floor.getType() == HitResult.Type.MISS ? player.position() : floor.getLocation();
		var waves = ACTIVE.computeIfAbsent(level, key -> new ArrayList<>());
		long now = level.getGameTime();
		var wave = new Wave(this, player.getUUID(), center, pattern, now, false, new HashSet<>());
		wave.emit(level, player, 0);
		if (pattern.ticks() > 1) {
			waves.add(wave);
		}
		if (pattern.echoDelay() > 0) {
			waves.add(new Wave(this, player.getUUID(), center, pattern, now + pattern.echoDelay(), true, new HashSet<>()));
		}
		return Optional.of(new Cost(pattern.durability()));
	}

	private record Wave(RadialSpell spell, UUID owner, Vec3 center, Pattern pattern, long start,
			boolean echo, Set<Integer> struck) {
		boolean finished(ServerLevel level) {
			long age = level.getGameTime() - start;
			if (age >= pattern.ticks() || !level.isLoaded(BlockPos.containing(center))
					|| !(level.getEntity(owner) instanceof Player player) || !player.isAlive() || player.isSpectator()) {
				return true;
			}
			if (age < 0 || (age == 0 && !echo)) {
				return false;
			}
			emit(level, player, (int) age);
			return age + 1 >= pattern.ticks();
		}

		void emit(ServerLevel level, Player player, int age) {
			double outer = pattern.reach(age);
			double inner = pattern.reach(age - 1);
			Vec3 origin = center.add(0, 1.4, 0);
			AABB area = AABB.ofSize(origin, outer * 2, 10, outer * 2);
			for (Mob mob : level.getEntitiesOfClass(Mob.class, area)) {
				double distance = mob.position().subtract(center).horizontalDistanceSqr();
				if (!mob.isAlive() || distance > outer * outer || distance < inner * inner || !struck.add(mob.getId())) {
					continue;
				}
				if (level.clip(new ClipContext(origin, mob.getEyePosition(), ClipContext.Block.COLLIDER,
						ClipContext.Fluid.NONE, player)).getType() == HitResult.Type.MISS) {
					spell.hit(level, player, mob, pattern, echo);
				}
			}
			spell.advance(level, player, center, pattern, age, echo);
		}
	}
}
