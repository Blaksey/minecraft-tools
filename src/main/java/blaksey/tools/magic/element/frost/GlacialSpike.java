package blaksey.tools.magic.element.frost;

import blaksey.tools.magic.CastTier;
import blaksey.tools.magic.spell.SkyTarget;
import blaksey.tools.magic.spell.Spell;
import blaksey.tools.magic.terrain.TemporaryIce;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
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

public final class GlacialSpike implements Spell.Charged {
	// Height, base radius, impact radius, damage and durability.
	record Pattern(int height, int width, int reach, int damage, int cost) {}

	static Pattern pattern(CastTier tier) {
		return switch (tier) {
			case STANDARD -> new Pattern(8, 2, 3, 8, 3);
			case ENHANCED -> new Pattern(7, 2, 3, 10, 6);
			case ULTIMATE -> new Pattern(12, 2, 4, 14, 12);
		};
	}

	@Override
	public String readyMessage() {
		return "message.blakseys-tools.glacial_spike_ready";
	}

	@Override
	public Optional<Cost> cast(ServerLevel level, Player player, CastTier tier, boolean empowered) {
		Vec3 mark = SkyTarget.find(player, true).orElse(null);
		BlockPos base = mark == null ? null : floor(level, BlockPos.containing(mark));
		if (base == null) {
			player.sendOverlayMessage(Component.translatable("message.blakseys-tools.spike_miss"));
			return Optional.empty();
		}
		var profile = pattern(tier);
		var peaks = new ArrayList<IceFormation.Peak>();
		var forward = Vec3.directionFromRotation(0, player.getYRot());
		BlockPos previous = base;
		for (var point : layout(tier, forward)) {
			BlockPos from = tier == CastTier.ENHANCED ? previous : base;
			BlockPos column = base.offset(point.offset()).atY(from.getY());
			BlockPos center = point.delay() == 0 ? base : neighbor(level, from, column);
			if (center == null) {
				if (tier == CastTier.ENHANCED) {
					break;
				}
				continue;
			}
			previous = center;
			var cells = shape(profile.height() - point.trim(), profile.width());
			peaks.add(new IceFormation.Peak(center, cells, point.delay()));
		}
		Set<Integer> struck = new HashSet<>();
		if (!IceFormation.spikes(level, player, peaks, (world, owner, center) ->
				erupt(world, owner, center, profile, empowered, struck))) {
			player.sendOverlayMessage(Component.translatable("message.blakseys-tools.spike_busy"));
			return Optional.empty();
		}
		level.playSound(null, player.blockPosition(), SoundEvents.ICE_BALL_THROW,
				SoundSource.PLAYERS, 1.3F, empowered ? 0.55F : 0.85F);
		return Optional.of(new Cost(profile.cost()));
	}

	record Point(BlockPos offset, int delay, int trim) {}

	static List<Point> layout(CastTier tier, Vec3 forward) {
		var points = new ArrayList<Point>();
		points.add(new Point(BlockPos.ZERO, 0, 0));
		if (tier == CastTier.STANDARD) {
			return points;
		}
		for (int i = 0; i < 6; i++) {
			boolean line = tier == CastTier.ENHANCED;
			Vec3 offset = line ? forward.scale(3 * (i + 1)) : forward.yRot((float) (i * Math.TAU / 6)).scale(5);
			points.add(new Point(BlockPos.containing(offset.add(0.5, 0, 0.5)),
					line ? (i + 1) * 3 : 3 + i % 2 * 2, line ? i % 2 : 2 + i % 4));
		}
		return points;
	}

	static List<BlockPos> shape(int height, int width) {
		var cells = new ArrayList<BlockPos>();
		for (int y = 0; y < height; y++) {
			double radius = width * (1 - (double) y / height) + 0.35;
			for (int x = -width; x <= width; x++) {
				for (int z = -width; z <= width; z++) {
					if (x * x + z * z <= radius * radius) {
						cells.add(new BlockPos(x, y, z));
					}
				}
			}
		}
		return List.copyOf(cells);
	}

	private static BlockPos neighbor(ServerLevel level, BlockPos from, BlockPos column) {
		if (!level.isLoaded(new BlockPos(from.getX(), from.getY(), column.getZ()))
				|| !level.isLoaded(new BlockPos(column.getX(), from.getY(), from.getZ()))) {
			return null;
		}
		BlockPos next = floor(level, column.above(2));
		if (next == null || Math.abs(next.getY() - from.getY()) > 2) {
			return null;
		}
		Vec3 start = Vec3.atCenterOf(from.above());
		Vec3 end = Vec3.atCenterOf(next.above());
		return level.clip(IceFormation.throughIce(start, end, ClipContext.Fluid.NONE)).getType()
				== HitResult.Type.MISS ? next : null;
	}

	private static BlockPos floor(ServerLevel level, BlockPos column) {
		if (!level.isLoaded(column) || !level.getWorldBorder().isWithinBounds(column)) {
			return null;
		}
		Vec3 top = Vec3.atCenterOf(column);
		var hit = level.clip(new ClipContext(top, top.add(0, -6, 0), ClipContext.Block.COLLIDER,
				ClipContext.Fluid.WATER, CollisionContext.empty()));
		if (hit.getType() != HitResult.Type.BLOCK || hit.getDirection() != Direction.UP || hit.isInside()) {
			return null;
		}
		var pos = hit.getBlockPos();
		var state = level.getBlockState(pos);
		if (IceTerrain.source(state) || state.is(TemporaryIce.ICE)) {
			return pos;
		}
		return !state.hasBlockEntity() && state.getDestroySpeed(level, pos) >= 0 && state.getFluidState().isEmpty()
				&& state.isFaceSturdy(level, pos, Direction.UP) && level.isInsideBuildHeight(pos.above())
				? pos.above() : null;
	}

	private static void erupt(ServerLevel level, Player player, BlockPos center, Pattern profile,
			boolean empowered, Set<Integer> struck) {
		Vec3 origin = Vec3.atBottomCenterOf(center).add(0, 1.1, 0);
		int radius = profile.reach();
		FreezeEffect.showBurst(level, origin, radius);
		level.playSound(null, center, SoundEvents.ICE_BALL_BREAK, SoundSource.PLAYERS, 2.0F, empowered ? 0.5F : 0.8F);
		level.sendParticles(ParticleTypes.SNOWFLAKE, origin.x, origin.y, origin.z, 32, 0.65, 1, 0.65, 0.18);
		var area = AABB.ofSize(origin, radius * 2, radius * 2, radius * 2);
		for (var mob : level.getEntitiesOfClass(Mob.class, area)) {
			if (mob.isAlive() && !struck.contains(mob.getId()) && FreezeEffect.exposed(level, player, origin, mob, radius)) {
				struck.add(mob.getId());
				FreezeEffect.hit(level, player, mob, level.damageSources().indirectMagic(player, player),
						profile.damage(), empowered, true);
			}
		}
	}
}
