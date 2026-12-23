package blaksey.tools.magic.element.frost;

import blaksey.tools.FrostPayload;
import blaksey.tools.magic.CastTier;
import blaksey.tools.magic.spell.RadialSpell;
import blaksey.tools.magic.terrain.TemporaryIce;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class FrostNova extends RadialSpell {
	// Radius, expansion ticks, hit damage, durability, second wave delay.
	private static final Pattern SNAP = new Pattern(6, 1, 4, 2, 0);
	private static final Pattern WAVE = new Pattern(12, 16, 7, 4, 0);
	private static final Pattern DEEP_FREEZE = new Pattern(18, 6, 10, 8, 0);
	private static final Pattern PERMAFROST = new Pattern(8, 8, 6, 4, 0);
	private static final Pattern STATUES = new Pattern(12, 8, 8, 7, 0);
	private static final Pattern ICE_AGE = new Pattern(15, 15, 6, 18, TemporaryIce.SHATTER_DELAY);
	private static final List<List<BlockPos>> RINGS = rings(ICE_AGE.radius());

	@Override
	public String readyMessage() {
		return "message.blakseys-tools.frost_nova_ready";
	}

	@Override
	public Pattern pattern(CastTier tier, boolean empowered) {
		return switch (tier) {
			case STANDARD -> empowered ? PERMAFROST : SNAP;
			case ENHANCED -> empowered ? STATUES : WAVE;
			case ULTIMATE -> empowered ? ICE_AGE : DEEP_FREEZE;
		};
	}

	private static boolean empowered(Pattern pattern) {
		return pattern == PERMAFROST || pattern == STATUES || pattern == ICE_AGE;
	}

	@Override
	protected void hit(ServerLevel level, Player caster, Mob mob, Pattern pattern, boolean echo) {
		FreezeEffect.nova(level, caster, mob, pattern.damage(), empowered(pattern), pattern == STATUES, echo);
	}

	@Override
	protected void advance(ServerLevel level, Player caster, Vec3 center, Pattern pattern, int age, boolean echo) {
		if (age == 0) {
			var style = echo ? FrostPayload.Style.SHATTER
					: empowered(pattern) ? FrostPayload.Style.ZERO : FrostPayload.Style.NOVA;
			double lift = pattern == PERMAFROST || pattern == ICE_AGE ? 1.15 : 0.3;
			FreezeEffect.showFrost(level, new FrostPayload(0, center.add(0, lift, 0), pattern.radius(),
					style, Math.max(6, pattern.ticks())));
			level.playSound(null, center.x, center.y, center.z,
					echo ? SoundEvents.GENERIC_EXPLODE.value() : SoundEvents.AMETHYST_BLOCK_RESONATE,
					SoundSource.PLAYERS, 2.5F, empowered(pattern) ? 0.65F : 1.25F);
		}
		if (!echo && (pattern == PERMAFROST || pattern == ICE_AGE)) {
			freezeRing(level, caster, center, age, pattern == ICE_AGE);
		}
	}

	// Both terrain waves travel one block per tick. Precompute each column once.
	static List<List<BlockPos>> rings(int radius) {
		List<List<BlockPos>> rings = new ArrayList<>();
		for (int i = 0; i < radius; i++) {
			rings.add(new ArrayList<>());
		}
		for (int x = -radius; x <= radius; x++) {
			for (int z = -radius; z <= radius; z++) {
				int ring = (int) Math.ceil(Math.hypot(x, z));
				if (ring <= radius) {
					rings.get(Math.max(0, ring - 1)).add(new BlockPos(x, 0, z));
				}
			}
		}
		return rings;
	}

	private static void freezeRing(ServerLevel level, Player player, Vec3 center, int age, boolean brittle) {
		BlockPos origin = BlockPos.containing(center);
		if (!IceTerrain.allowed(level, player, origin)) {
			return;
		}
		Vec3 eye = center.add(0, 1.4, 0);
		for (BlockPos offset : RINGS.get(age)) {
			BlockPos column = origin.offset(offset);
			if (!IceTerrain.reachable(level, player, origin, column)) {
				continue;
			}
			Vec3 top = Vec3.atCenterOf(column).add(0, 3, 0);
			var floor = level.clip(new ClipContext(top, top.add(0, -7, 0),
					ClipContext.Block.COLLIDER, ClipContext.Fluid.WATER, player));
			if (floor.getType() != HitResult.Type.BLOCK || floor.getDirection() != Direction.UP || floor.isInside()) {
				continue;
			}
			BlockPos base = floor.getBlockPos();
			var state = level.getBlockState(base);
			boolean water = IceTerrain.source(state);
			if (!player.mayInteract(level, base) || state.is(TemporaryIce.ICE) || state.hasBlockEntity()
					|| (!water && (!state.getFluidState().isEmpty() || state.getDestroySpeed(level, base) < 0
					|| !state.isFaceSturdy(level, base, Direction.UP)))) {
				continue;
			}
			BlockPos pos = water ? base : base.above();
			if (!IceTerrain.reachable(level, player, origin, pos) || !level.isEmptyBlock(pos.above())
					|| level.clip(new ClipContext(eye, Vec3.atBottomCenterOf(pos.above()).add(0, 0.05, 0),
					ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getType() != HitResult.Type.MISS) {
				continue;
			}
			if (IceTerrain.place(level, pos, brittle) == IceTerrain.Result.BUSY) {
				break;
			}
		}
	}
}
