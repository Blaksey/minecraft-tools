package blaksey.tools.magic.spell;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public record BeamSpell(Effects effects) implements Spell.Continuous {
	public interface Effects {
		BeamShape shape(boolean empowered);
		void hit(ServerLevel level, Player caster, LivingEntity target, boolean empowered);
		void render(ServerLevel level, Vec3 origin, Vec3 end, BeamShape shape);
	}

	@Override
	public int channel(ServerLevel level, Player player, int elapsedTicks, boolean empowered) {
		// Sample aim at 10 Hz. Damage and durability both fall on sample ticks.
		if (elapsedTicks % 2 != 0) {
			return 0;
		}
		BeamShape shape = effects.shape(empowered);
		Vec3 origin = player.getEyePosition();
		Vec3 aim = origin.add(player.getLookAngle().scale(shape.range()));
		Vec3 end = trace(level, player, origin, aim).getLocation();
		boolean damageTick = elapsedTicks % 10 == 0;
		if (shape.isRay() || damageTick) {
			end = target(level, player, shape, origin, end, empowered, damageTick);
		}
		effects.render(level, origin, end, shape);
		// Charge once at the start of each second, including short taps.
		return elapsedTicks % 20 == 0 ? 1 : 0;
	}

	private Vec3 target(ServerLevel level, Player caster, BeamShape shape, Vec3 origin, Vec3 end,
			boolean empowered, boolean damageTick) {
		AABB area = new AABB(origin, end).inflate(shape.endRadius() + 0.01);
		LivingEntity first = null;
		Vec3 stop = end;
		for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area)) {
			if (entity == caster || !entity.isAlive() || entity.isSpectator() || !entity.isPickable()
					|| (entity instanceof Player other && !caster.canHarmPlayer(other))) {
				continue;
			}
			var contact = shape.contact(origin, end, entity.getBoundingBox());
			if (contact.isEmpty()) {
				continue;
			}
			Vec3 point = contact.get();
			if (shape.isRay()) {
				if (origin.distanceToSqr(point) < origin.distanceToSqr(stop)) {
					first = entity;
					stop = point;
				}
			} else if (trace(level, caster, origin, point).getType() == HitResult.Type.MISS) {
				// A clear center line doesn't guarantee an exposed target at the cone's edge.
				effects.hit(level, caster, entity, empowered);
			}
		}
		if (first != null && damageTick) {
			effects.hit(level, caster, first, empowered);
		}
		return stop;
	}

	private static HitResult trace(ServerLevel level, Player player, Vec3 from, Vec3 to) {
		return level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
	}
}
