package blaksey.tools.magic.element;

import blaksey.tools.magic.CastTier;
import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

final class BeamTerrain {
	// Allow four seven-wide slices per tick, each with 45 cells and one ignition.
	private static final int SOLAR_EDITS = 46;
	private static final int MAX_EDITS = 4 * SOLAR_EDITS;
	private static final Map<ServerLevel, Budget> BUDGETS = new WeakHashMap<>();

	private BeamTerrain() {}

	static final class Budget {
		private long tick;
		private int edits;

		boolean reserve(long now, int count) {
			if (tick != now) {
				tick = now;
				edits = 0;
			}
			if (edits + count > MAX_EDITS) {
				return false;
			}
			edits += count;
			return true;
		}
	}

	static void impact(ServerLevel level, Player player, BlockHitResult hit, CastTier tier, boolean solar, int age) {
		if (!player.mayBuild() || !level.getGameRules().get(GameRules.MOB_GRIEFING)) {
			return;
		}
		BlockPos center = hit.getBlockPos();
		if (!canCut(level, player, center)) {
			return;
		}
		Budget budget = BUDGETS.computeIfAbsent(level, key -> new Budget());
		if (tier != CastTier.ULTIMATE) {
			if (age % 10 != 0) {
				return;
			}
			var flammable = FlammableBlockRegistry.getDefaultInstance().get(level.getBlockState(center).getBlock());
			if (flammable != null && flammable.getIgniteOdds() > 0 && budget.reserve(level.getGameTime(), 1)) {
				ignite(level, player, center.relative(hit.getDirection()));
			}
			return;
		}

		if (!budget.reserve(level.getGameTime(), solar ? SOLAR_EDITS : 6)) {
			return;
		}
		// Only cut the first visible layer. The next aim sample must hit a new surface.
		Direction.Axis axis = solar ? Direction.getApproximateNearest(player.getLookAngle()).getAxis()
				: hit.getDirection().getAxis();
		int radius = solar ? 3 : 1;
		for (int u = -radius; u <= radius; u++) {
			for (int v = -radius; v <= radius; v++) {
				if (!inSlice(u, v, solar)) {
					continue;
				}
				BlockPos pos = offset(center, axis, u, v);
				if (canCut(level, player, pos)) {
					// Vaporize the block without spawning dozens of item entities and break sounds.
					level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
				}
			}
		}
		if (age % 6 == 0) {
			ignite(level, player, axis == Direction.Axis.Y ? center : center.below(radius));
		}
		Vec3 point = hit.getLocation();
		level.sendParticles(ParticleTypes.LAVA, point.x, point.y, point.z, 6, 0.55, 0.4, 0.55, 0.03);
	}

	static boolean inSlice(int u, int v, boolean solar) {
		return u * u + v * v <= (solar ? 13 : 1);
	}

	static BlockPos offset(BlockPos center, Direction.Axis axis, int u, int v) {
		return switch (axis) {
			case X -> center.offset(0, u, v);
			case Y -> center.offset(u, 0, v);
			case Z -> center.offset(u, v, 0);
		};
	}

	private static boolean canCut(ServerLevel level, Player player, BlockPos pos) {
		if (!level.isLoaded(pos) || !player.mayInteract(level, pos)) {
			return false;
		}
		var state = level.getBlockState(pos);
		return !state.isAir() && !state.hasBlockEntity() && state.getFluidState().isEmpty()
				&& state.getDestroySpeed(level, pos) >= 0 && state.getBlock().getExplosionResistance() < 100;
	}

	private static void ignite(ServerLevel level, Player player, BlockPos pos) {
		if (!level.isLoaded(pos) || !player.mayInteract(level, pos) || !level.isEmptyBlock(pos)
				|| level.isRainingAt(pos)) {
			return;
		}
		var fire = BaseFireBlock.getState(level, pos);
		if (fire.canSurvive(level, pos)) {
			level.setBlockAndUpdate(pos, fire);
		}
	}
}
