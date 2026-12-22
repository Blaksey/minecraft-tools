package blaksey.tools.magic.spell;

import blaksey.tools.magic.CastTier;
import blaksey.tools.magic.element.Element;
import blaksey.tools.magic.element.FireElement;
import blaksey.tools.magic.element.FireImpact;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

public record ChainSpell(FireElement fire) implements Spell.Charged {
	public static final String TAG = "blakseys-tools.chain";
	private static final String ENHANCED = "blakseys-tools.chain_enhanced";
	private static final int HOP_TICKS = 5;
	private static final Map<ServerLevel, List<Pulse>> PENDING = new HashMap<>();

	public static void initialize() {
		ServerTickEvents.END_LEVEL_TICK.register(level -> {
			var pulses = PENDING.get(level);
			if (pulses != null && level.tickRateManager().runsNormally()) {
				pulses.removeIf(pulse -> pulse.tick(level));
				if (pulses.isEmpty()) {
					PENDING.remove(level);
				}
			}
		});
		ServerLevelEvents.UNLOAD.register((server, level) -> PENDING.remove(level));
	}

	@Override
	public String readyMessage() {
		return "message.blakseys-tools.chain_ready";
	}

	@Override
	public Optional<Cost> cast(ServerLevel level, Player player, CastTier tier, boolean empowered) {
		var pattern = ChainPattern.select(tier, empowered);
		Vec3 direction = player.getLookAngle();
		var ball = fire.largeFireball(level, player, direction, pattern.power(), empowered, tier == CastTier.ULTIMATE);
		ball.addTag(TAG);
		if (tier == CastTier.ENHANCED) {
			ball.addTag(ENHANCED);
		}
		var shot = new Element.Volley(ball, direction, empowered ? 2.5 : 1.2, new Cost(pattern.durability()));
		return ProjectileSpell.launch(level, player, tier, empowered, fire, shot, direction);
	}

	// Mark positions before the first blast knocks mobs away. Secondary blasts cannot start new chains.
	public static void onImpact(ServerLevel level, LargeFireball ball, HitResult hit) {
		if (!(ball.getOwner() instanceof Player owner)) {
			return;
		}
		boolean empowered = ball.entityTags().contains(FireElement.INFERNO_SHOT_TAG);
		boolean cascade = ball.entityTags().contains(FireElement.DESTRUCTIVE_SHOT_TAG);
		CastTier tier = cascade ? CastTier.ULTIMATE
				: ball.entityTags().contains(ENHANCED) ? CastTier.ENHANCED : CastTier.STANDARD;
		ChainPattern pattern = ChainPattern.select(tier, empowered);
		Vec3 start = hit.getLocation().lerp(ball.position(), 0.01);
		Mob first = hit instanceof EntityHitResult entity && entity.getEntity() instanceof Mob mob ? mob : null;
		List<ChainPattern.Link<Mob>> links = pattern.route(first, source ->
				nearby(level, source == first ? start : source.getBoundingBox().getCenter(), pattern.range()));
		for (var link : links) {
			Vec3 from = link.from() == first ? start : link.from().getBoundingBox().getCenter();
			Vec3 to = link.to().getBoundingBox().getCenter();
			PENDING.computeIfAbsent(level, key -> new ArrayList<>()).add(new Pulse(owner.getUUID(), from, to,
					level.getGameTime() + link.depth() * HOP_TICKS, pattern.power(), empowered, cascade));
		}
	}

	private static List<Mob> nearby(ServerLevel level, Vec3 from, int range) {
		double size = range * 2;
		var candidates = level.getEntitiesOfClass(Mob.class, AABB.ofSize(from, size, size, size),
				mob -> mob.isAlive() && !mob.isInvulnerable() && !mob.isSpectator()
						&& from.distanceToSqr(mob.getBoundingBox().getCenter()) <= range * range);
		candidates.removeIf(mob -> level.clip(new ClipContext(from, mob.getBoundingBox().getCenter(),
				ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty())).getType() != HitResult.Type.MISS);
		candidates.sort(Comparator.comparingDouble(mob -> from.distanceToSqr(mob.getBoundingBox().getCenter())));
		return candidates;
	}

	private record Pulse(UUID caster, Vec3 from, Vec3 to, long due, int power, boolean empowered, boolean cascade) {
		boolean tick(ServerLevel level) {
			long remaining = due - level.getGameTime();
			if (remaining > HOP_TICKS) {
				return false;
			}
			if (!level.isLoaded(BlockPos.containing(to)) || !level.getWorldBorder().isWithinBounds(to)) {
				return true;
			}
			if (remaining > 0) {
				Vec3 spark = from.lerp(to, 1 - (double) remaining / HOP_TICKS);
				level.sendParticles(ParticleTypes.FLAME, spark.x, spark.y, spark.z, 8, 0.1, 0.1, 0.1, 0.02);
				return false;
			}
			if (level.getEntity(caster) instanceof Player player) {
				FireImpact.explode(level, player, to, power, empowered, cascade);
			}
			return true;
		}
	}
}
