package blaksey.tools.magic.element.frost;

import blaksey.tools.magic.terrain.TemporaryIce;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class IceFormation {
	private static final int MAX_PENDING = 16;
	private static final int CHECKS_PER_TICK = 384;
	private static final Map<ServerLevel, ArrayDeque<IceFormation>> ACTIVE = new HashMap<>();
	private static final List<BlockPos> GLACIER = glacier();
	private final UUID owner;
	private final BlockPos center;
	private final List<BlockPos> offsets;
	private final long expires;
	private final Growth impact;
	private long nextGrowth;
	private boolean started;
	private int cursor;

	@FunctionalInterface
	interface Growth {
		void erupt(ServerLevel level, Player player, BlockPos center);
	}

	private IceFormation(Player player, BlockPos center, List<BlockPos> offsets, long start, Growth impact) {
		this.owner = player.getUUID();
		this.center = center;
		this.offsets = offsets;
		this.impact = impact;
		this.nextGrowth = start;
		this.expires = start + (impact == null ? 40 : 100);
	}

	public static void initialize() {
		ServerTickEvents.END_LEVEL_TICK.register(IceFormation::grow);
		ServerLevelEvents.UNLOAD.register((server, level) -> ACTIVE.remove(level));
	}

	static void glacierImpact(ServerLevel level, Player player, BlockHitResult hit, double range) {
		// Combat still stops at ice. Only the terrain sweep can follow the original surface behind it.
		if (level.getBlockState(hit.getBlockPos()).is(TemporaryIce.ICE)) {
			Vec3 from = player.getEyePosition();
			Vec3 to = from.add(player.getLookAngle().scale(range));
			BlockPos a = BlockPos.containing(from);
			BlockPos b = BlockPos.containing(to);
			BlockPos min = BlockPos.min(a, b);
			BlockPos max = BlockPos.max(a, b);
			for (int x = min.getX() >> 4; x <= max.getX() >> 4; x++) {
				for (int z = min.getZ() >> 4; z <= max.getZ() >> 4; z++) {
					if (!level.isLoaded(new BlockPos(x << 4, a.getY(), z << 4))) {
						return;
					}
				}
			}
			hit = level.clip(throughIce(from, to, ClipContext.Fluid.WATER));
			if (hit.getType() != HitResult.Type.BLOCK) {
				return;
			}
		}
		start(level, player, hit, true);
	}

	static void start(ServerLevel level, Player player, BlockHitResult hit, boolean glacier) {
		BlockPos struck = hit.getBlockPos();
		if (!IceTerrain.allowed(level, player, struck)) {
			return;
		}
		var surface = level.getBlockState(struck);
		boolean water = IceTerrain.source(surface);
		if (surface.hasBlockEntity() || surface.getDestroySpeed(level, struck) < 0
				|| (!surface.getFluidState().isEmpty() && !water && !surface.is(TemporaryIce.ICE))) {
			return;
		}
		Direction face = hit.getDirection();
		boolean side = face.getAxis().isHorizontal();
		BlockPos center = water || surface.is(TemporaryIce.ICE) ? struck : struck.relative(face);
		if (!level.isInsideBuildHeight(center) || !IceTerrain.allowed(level, player, center)) {
			return;
		}
		var queue = ACTIVE.computeIfAbsent(level, key -> new ArrayDeque<>());
		if (queue.size() >= MAX_PENDING || (glacier && queue.stream().anyMatch(job ->
				job.offsets == GLACIER && job.center.equals(center) && job.owner.equals(player.getUUID())))) {
			return;
		}
		var offsets = glacier ? GLACIER : wall(side ? face : player.getDirection(), side);
		var job = new IceFormation(player, center, offsets, level.getGameTime(), null);
		if (glacier) {
			queue.addLast(job);
		} else {
			queue.addFirst(job);
		}
	}

	record Peak(BlockPos center, List<BlockPos> cells, int delay) {}

	static boolean spikes(ServerLevel level, Player player, List<Peak> peaks, Growth impact) {
		var queue = ACTIVE.computeIfAbsent(level, key -> new ArrayDeque<>());
		if (queue.size() + peaks.size() > MAX_PENDING) {
			return false;
		}
		for (var peak : peaks) {
			long start = level.getGameTime() + peak.delay();
			queue.addLast(new IceFormation(player, peak.center(), peak.cells(), start, impact));
		}
		return true;
	}

	static List<BlockPos> wall(Direction depth, boolean side) {
		var cells = new ArrayList<BlockPos>();
		for (int y = 0; y < 6; y++) {
			for (int x = -5; x <= 5; x++) {
				if (y == 5 && x % 2 == 0) {
					continue;
				}
				BlockPos row = BlockPos.ZERO.relative(depth.getClockWise(), x).above(y - (side ? 2 : 0));
				cells.add(row);
				cells.add(row.relative(depth));
			}
		}
		return cells;
	}

	// Broad base, uneven shoulders and a central spire. Build in horizontal layers.
	static List<BlockPos> glacier() {
		var cells = new ArrayList<BlockPos>();
		for (int y = -3; y < 13; y++) {
			for (int x = -7; x <= 7; x++) {
				for (int z = -7; z <= 7; z++) {
					double distance = Math.hypot(x, z);
					int height = 10 - (int) (distance * 1.25) + Math.floorMod(7 * x + 3 * z + x * z, 4);
					if (distance <= 7 && y < (distance <= 1 ? 13 : height)) {
						cells.add(new BlockPos(x, y, z));
					}
				}
			}
		}
		return List.copyOf(cells);
	}

	static int layerEnd(List<BlockPos> cells, int start, int end) {
		int limit = cells.get(start).getY() + 2;
		while (cells.get(end - 1).getY() >= limit) {
			end--;
		}
		return end;
	}

	private static void grow(ServerLevel level) {
		var queue = ACTIVE.get(level);
		if (queue == null || !level.tickRateManager().runsNormally()) {
			return;
		}
		int remaining = CHECKS_PER_TICK;
		int waiting = 0;
		while (waiting < queue.size() && remaining > 0) {
			var job = queue.removeFirst();
			if (level.getGameTime() < job.nextGrowth) {
				queue.addLast(job);
				waiting++;
				continue;
			}
			waiting = 0;
			if (level.getGameTime() >= job.expires || !(level.getEntity(job.owner) instanceof Player player)
					|| !player.isAlive() || player.isSpectator() || !level.isLoaded(job.center)) {
				continue;
			}
			if (!job.started && job.impact != null) {
				job.impact.erupt(level, player, job.center);
				job.started = true;
			}
			if (!IceTerrain.allowed(level, player, job.center)) {
				continue;
			}
			int before = job.cursor;
			int end = Math.min(job.offsets.size(), before + Math.min(remaining, 128));
			if (job.impact != null) {
				// Reveal at most two vertical layers per tick, even on small spires.
				end = layerEnd(job.offsets, before, end);
				job.nextGrowth = level.getGameTime() + 1;
			}
			boolean placed = false;
			while (job.cursor < end) {
				var result = job.place(level, player, job.center.offset(job.offsets.get(job.cursor)));
				if (result == IceTerrain.Result.BUSY) {
					break;
				}
				placed |= result == IceTerrain.Result.PLACED;
				job.cursor++;
			}
			boolean summit = job.impact != null && job.cursor == job.offsets.size();
			if (placed && (before == 0 || level.getGameTime() % 4 == 0 || summit)) {
				BlockPos sound = job.center;
				if (job.impact != null) {
					sound = sound.above(job.offsets.get(job.cursor - 1).getY());
					level.sendParticles(ParticleTypes.SNOWFLAKE, sound.getX() + 0.5, sound.getY() + 1.1,
							sound.getZ() + 0.5, 16, 0.6, 0.25, 0.6, 0.1);
				}
				level.playSound(null, sound, SoundEvents.BRITTLE_ICE_CRACK, SoundSource.PLAYERS, 1.6F, 0.7F);
			}
			remaining -= job.cursor - before;
			if (job.cursor < job.offsets.size()) {
				queue.addLast(job);
			}
			if (job.cursor < end) {
				break;
			}
		}
		if (queue.isEmpty()) {
			ACTIVE.remove(level);
		}
	}

	private IceTerrain.Result place(ServerLevel level, Player player, BlockPos pos) {
		if (!IceTerrain.reachable(level, player, center, pos)
				|| player.getBoundingBox().inflate(2).contains(Vec3.atCenterOf(pos))) {
			return IceTerrain.Result.SKIP;
		}
		// A shell can spread across its own ice, but must stop at the original building's walls.
		if (!center.equals(pos) && level.clip(throughIce(Vec3.atCenterOf(center), Vec3.atCenterOf(pos),
				ClipContext.Fluid.NONE)).getType() != HitResult.Type.MISS) {
			return IceTerrain.Result.SKIP;
		}
		return IceTerrain.place(level, pos);
	}

	static ClipContext throughIce(Vec3 origin, Vec3 target, ClipContext.Fluid fluids) {
		return new ClipContext(origin, target, ClipContext.Block.COLLIDER, fluids, CollisionContext.empty()) {
			@Override
			public VoxelShape getBlockShape(BlockState state, BlockGetter level, BlockPos pos) {
				return state.is(TemporaryIce.ICE) ? Shapes.empty() : super.getBlockShape(state, level, pos);
			}
		};
	}
}
