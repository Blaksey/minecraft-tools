package blaksey.tools.magic.element.frost;

import blaksey.tools.magic.terrain.TemporaryIce;
import blaksey.tools.magic.terrain.TerrainBudget;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

final class IceTerrain {
	private IceTerrain() {}

	static void impact(ServerLevel level, Player player, BlockHitResult hit) {
		BlockPos struck = hit.getBlockPos();
		if (!player.mayBuild() || !level.getGameRules().get(GameRules.MOB_GRIEFING)
				|| !level.isLoaded(struck) || !player.mayInteract(level, struck)) {
			return;
		}
		BlockState surface = level.getBlockState(struck);
		// Ice already under the crosshair extends the same plane instead of growing a tower.
		BlockPos center = struck;
		if (!surface.is(TemporaryIce.ICE) && !source(surface)) {
			if (hit.getDirection() != Direction.UP || surface.hasBlockEntity()
					|| !surface.getFluidState().isEmpty() || surface.getDestroySpeed(level, struck) < 0
					|| !surface.isFaceSturdy(level, struck, Direction.UP)) {
				return;
			}
			center = struck.above();
		}
		if (!level.isInsideBuildHeight(center) || !level.isEmptyBlock(center.above())) {
			return;
		}
		// Trace just above the path so the new ice never blocks its own spread.
		Vec3 from = Vec3.atBottomCenterOf(center.above()).add(0, 0.01, 0);
		boolean placed = false;
		for (int x = -2; x <= 2; x++) {
			for (int z = -2; z <= 2; z++) {
				if (x * x + z * z > 5) {
					continue;
				}
				BlockPos pos = center.offset(x, 0, z);
				if (!level.getWorldBorder().isWithinBounds(pos) || !level.isLoaded(pos)
						|| !level.isLoaded(center.offset(x, 0, 0)) || !level.isLoaded(center.offset(0, 0, z))
						|| !player.mayInteract(level, pos)) {
					continue;
				}
				BlockState old = level.getBlockState(pos);
				boolean refresh = old.is(TemporaryIce.ICE);
				if (!refresh && !old.is(Blocks.AIR) && !source(old)) {
					continue;
				}
				if (old.isAir() && level.getBlockState(pos.below()).hasBlockEntity()) {
					continue;
				}
				BlockState ice = TemporaryIce.fresh(!old.getFluidState().isEmpty());
				if (old == ice || !level.isEmptyBlock(pos.above())
						|| (!refresh && !level.isUnobstructed(ice, pos, CollisionContext.empty()))) {
					continue;
				}
				if (level.clip(new ClipContext(from, from.add(x, 0, z), ClipContext.Block.COLLIDER,
						ClipContext.Fluid.NONE, player)).getType() != HitResult.Type.MISS) {
					continue;
				}
				if (!TerrainBudget.reserve(level, 1)) {
					return;
				}
				if (refresh) {
					level.setBlock(pos, ice, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
				} else {
					placed |= level.setBlockAndUpdate(pos, ice);
				}
			}
		}
		if (placed && level.getGameTime() % 4 < 2) {
			level.playSound(null, center, SoundEvents.BRITTLE_ICE_CRACK, SoundSource.PLAYERS, 1.2F, 1.3F);
		}
	}

	private static boolean source(BlockState state) {
		return state.is(Blocks.WATER) && state.getFluidState().isSource();
	}
}
