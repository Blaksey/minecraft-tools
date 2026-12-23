package blaksey.tools.magic.spell;

import blaksey.tools.magic.CastTier;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public record BeamSpell(Effects effects) implements Spell.Continuous, Spell.Charged {
	public record Profile(BeamShape shape, float damage, int durability, int duration, boolean piercing) {}

	public interface Effects {
		default ClipContext.Fluid fluids(CastTier tier, boolean empowered) {
			return ClipContext.Fluid.NONE;
		}

		Profile profile(CastTier tier, boolean empowered);
		void hit(ServerLevel level, LivingEntity caster, LivingEntity target, float damage, CastTier tier, boolean empowered);
		void charge(ServerLevel level, Player player, int elapsed, boolean empowered);
		void impact(ServerLevel level, Player player, BlockHitResult hit, CastTier tier, boolean empowered, int age);
		void render(ServerLevel level, LivingEntity caster, Vec3 origin, Vec3 end, BeamShape shape,
				CastTier tier, boolean empowered, int age, boolean impact);
	}

	private record Sweep(BeamSpell spell, InteractionHand hand, ItemStack staff, Profile profile, long start) {
		boolean expired(ServerLevel level, UUID id) {
			long elapsed = level.getGameTime() - start;
			if (elapsed < 0 || elapsed >= profile.duration() || !(level.getEntity(id) instanceof Player player)
					|| !player.isAlive() || player.isSpectator() || staff.isEmpty() || player.getItemInHand(hand) != staff) {
				return true;
			}
			if (elapsed > 0 && elapsed % 2 == 0) {
				spell.emit(level, player, profile, CastTier.ULTIMATE, true, (int) elapsed);
			}
			return false;
		}
	}

	private static final Map<ServerLevel, Map<UUID, Sweep>> SWEEPS = new HashMap<>();

	public static void initialize() {
		ServerTickEvents.END_LEVEL_TICK.register(level -> {
			var active = SWEEPS.get(level);
			if (active != null && level.tickRateManager().runsNormally()) {
				active.entrySet().removeIf(entry -> entry.getValue().expired(level, entry.getKey()));
				if (active.isEmpty()) {
					SWEEPS.remove(level);
				}
			}
		});
		ServerLevelEvents.UNLOAD.register((server, level) -> SWEEPS.remove(level));
	}

	public static void stop(Player player) {
		var active = SWEEPS.get(player.level());
		if (active != null) {
			active.remove(player.getUUID());
		}
	}

	@Override
	public String readyMessage() {
		return "message.blakseys-tools.beam_ready";
	}

	@Override
	public void charge(ServerLevel level, Player player, int elapsed, boolean empowered) {
		effects.charge(level, player, elapsed, empowered);
	}

	@Override
	public Optional<Cost> cast(ServerLevel level, Player player, CastTier tier, boolean empowered) {
		Profile profile = effects.profile(tier, empowered);
		emit(level, player, profile, tier, empowered, 0);
		if (tier == CastTier.ULTIMATE && empowered && profile.duration() > 1) {
			InteractionHand hand = player.getUsedItemHand();
			SWEEPS.computeIfAbsent(level, key -> new HashMap<>()).put(player.getUUID(),
					new Sweep(this, hand, player.getItemInHand(hand), profile, level.getGameTime()));
		}
		return Optional.of(new Cost(profile.durability()));
	}

	@Override
	public int channel(ServerLevel level, Player player, int elapsedTicks, boolean empowered) {
		if (elapsedTicks % 2 != 0) {
			return 0;
		}
		Profile profile = effects.profile(CastTier.STANDARD, empowered);
		emit(level, player, profile, CastTier.STANDARD, empowered, elapsedTicks);
		return elapsedTicks % 20 == 0 ? profile.durability() : 0;
	}

	public double standardRange() {
		return effects.profile(CastTier.STANDARD, false).shape().range();
	}

	public void channelStandard(ServerLevel level, LivingEntity caster, int age) {
		if (age % 2 == 0) {
			emit(level, caster, effects.profile(CastTier.STANDARD, false), CastTier.STANDARD, false, age);
		}
	}

	private void emit(ServerLevel level, LivingEntity caster, Profile profile, CastTier tier, boolean empowered, int age) {
		BeamShape shape = profile.shape();
		Vec3 origin = caster.getEyePosition();
		Vec3 aim = origin.add(caster.getLookAngle().scale(shape.range()));
		BlockHitResult block = level.clip(new ClipContext(origin, aim, ClipContext.Block.COLLIDER,
				effects.fluids(tier, empowered), caster));
		Vec3 end = block.getLocation();
		boolean damageTick = age % 10 == 0;
		if (!profile.piercing() || damageTick) {
			end = target(level, caster, profile, origin, end, tier, empowered, damageTick);
		}
		boolean entityStoppedBeam = !end.equals(block.getLocation());
		boolean hitBlock = block.getType() == HitResult.Type.BLOCK && !entityStoppedBeam;
		if (hitBlock && caster instanceof Player player) {
			effects.impact(level, player, block, tier, empowered, age);
		}
		effects.render(level, caster, origin, end, shape, tier, empowered, age, hitBlock || entityStoppedBeam);
	}

	private Vec3 target(ServerLevel level, LivingEntity caster, Profile profile, Vec3 origin, Vec3 end,
			CastTier tier, boolean empowered, boolean damageTick) {
		BeamShape shape = profile.shape();
		AABB area = new AABB(origin, end).inflate(shape.endRadius() + 0.01);
		LivingEntity first = null;
		Vec3 stop = end;
		for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area)) {
			if (entity == caster || !entity.isAlive() || entity.isSpectator() || !entity.isPickable()
					|| (entity instanceof Player other && (caster instanceof Player player ? !player.canHarmPlayer(other) : other.isCreative()))) {
				continue;
			}
			var contact = shape.contact(origin, end, entity.getBoundingBox());
			if (contact.isEmpty()) {
				continue;
			}
			Vec3 point = contact.get();
			if (!profile.piercing()) {
				if (origin.distanceToSqr(point) < origin.distanceToSqr(stop)) {
					first = entity;
					stop = point;
				}
			} else if (shape.isRay() || trace(level, caster, origin, point).getType() == HitResult.Type.MISS) {
				effects.hit(level, caster, entity, profile.damage(), tier, empowered);
			}
		}
		if (first != null && damageTick) {
			effects.hit(level, caster, first, profile.damage(), tier, empowered);
		}
		return stop;
	}

	private static BlockHitResult trace(ServerLevel level, LivingEntity caster, Vec3 from, Vec3 to) {
		return level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
	}
}
