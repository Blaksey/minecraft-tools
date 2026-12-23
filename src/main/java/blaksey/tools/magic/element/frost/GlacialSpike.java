package blaksey.tools.magic.element.frost;

import blaksey.tools.FrostPayload;
import blaksey.tools.magic.CastTier;
import blaksey.tools.magic.spell.SkyTarget;
import blaksey.tools.magic.spell.Spell;
import blaksey.tools.magic.terrain.TemporaryIce;
import java.util.ArrayList;
import java.util.Comparator;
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

	private static final Pattern ERUPTION = new Pattern(28, 12, 12, 22, 25);
	private static final List<BlockPos> MOUNTAIN = mountain(ERUPTION);

	static Pattern pattern(CastTier tier, boolean empowered) {
		return switch (tier) {
			case STANDARD -> empowered ? new Pattern(18, 4, 5, 12, 6) : new Pattern(8, 2, 3, 8, 3);
			case ENHANCED -> empowered ? new Pattern(16, 4, 5, 16, 13) : new Pattern(7, 2, 3, 10, 6);
			case ULTIMATE -> empowered ? ERUPTION : new Pattern(12, 2, 4, 14, 12);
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
		var profile = pattern(tier, empowered);
		var peaks = new ArrayList<IceFormation.Peak>();
		var forward = Vec3.directionFromRotation(0, player.getYRot());
		BlockPos previous = base;
		for (var point : layout(tier, forward, empowered)) {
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
			var cells = shape(profile, point.trim());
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

	static List<Point> layout(CastTier tier, Vec3 forward, boolean empowered) {
		var points = new ArrayList<Point>();
		points.add(new Point(BlockPos.ZERO, 0, 0));
		if (empowered && tier == CastTier.ULTIMATE) {
			return points;
		}
		if (tier == CastTier.ENHANCED) {
			int step = empowered ? 5 : 3;
			for (int i = 1; i <= 6; i++) {
				var offset = forward.scale(step * i);
				points.add(new Point(BlockPos.containing(offset.add(0.5, 0, 0.5)),
						step * i, empowered ? (i * 3) % 7 : (i - 1) % 2));
			}
		} else if (empowered || tier == CastTier.ULTIMATE) {
			int count = empowered ? 3 : 6;
			for (int i = 0; i < count; i++) {
				var offset = forward.yRot((float) (i * Math.TAU / count)).scale(5);
				points.add(new Point(BlockPos.containing(offset.add(0.5, 0, 0.5)),
						3 + i % 2 * 2, empowered ? 5 + i * 2 : 2 + i % 4));
			}
		}
		return points;
	}

	static List<BlockPos> shape(Pattern profile, int trim) {
		if (profile == ERUPTION) {
			return MOUNTAIN;
		}
		int height = profile.height() - trim;
		int width = profile.width();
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

	// Six ridges join the summit to shorter satellite peaks. Fill each column from below,
	// then grow each slice outward from the center under the shared terrain budget.
	private static List<BlockPos> mountain(Pattern profile) {
		var cells = new ArrayList<BlockPos>();
		int width = profile.width();
		for (int x = -width; x <= width; x++) {
			for (int z = -width; z <= width; z++) {
				double distance = Math.hypot(x, z);
				if (distance > width) {
					continue;
				}
				double ridge = Math.pow(Math.cos(3 * Math.atan2(z, x)), 4);
				double slope = (width - distance) * (1.1 + 0.7 * ridge);
				double summit = profile.height() - 3.5 * distance;
				double spur = ridge * (17 - 3 * Math.abs(distance - 7));
				int height = (int) Math.max(summit, Math.max(slope, spur) + Math.floorMod(7 * x + z * x + 5 * z, 3));
				for (int y = -2; y < height; y++) {
					cells.add(new BlockPos(x, y, z));
				}
			}
		}
		cells.sort(Comparator.<BlockPos>comparingInt(BlockPos::getY)
				.thenComparingDouble(pos -> pos.distSqr(BlockPos.ZERO)));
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
		if (profile == ERUPTION) {
			FreezeEffect.showFrost(level, new FrostPayload(0, origin, radius, FrostPayload.Style.ZERO, 12));
			level.playSound(null, center, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 3.5F, 0.55F);
		}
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
