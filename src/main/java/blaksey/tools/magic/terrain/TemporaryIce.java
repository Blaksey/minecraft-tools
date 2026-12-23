package blaksey.tools.magic.terrain;

import blaksey.tools.BlakseySTools;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.PushReaction;

// Only air and source water are eligible. The chunk saves both the original fluid and the thaw timer.
public final class TemporaryIce extends Block {
	private static final BooleanProperty WATER = BlockStateProperties.WATERLOGGED;
	private static final IntegerProperty AGE = BlockStateProperties.AGE_5;
	private static final BooleanProperty BRITTLE = BooleanProperty.create("brittle");
	public static final int SHATTER_DELAY = 30;
	private static final int INTERVAL = 100;
	public static final Block ICE = Blocks.register(
			ResourceKey.create(Registries.BLOCK, BlakseySTools.id("temporary_ice")), TemporaryIce::new,
			BlockBehaviour.Properties.ofFullCopy(Blocks.PACKED_ICE).noLootTable().noOcclusion()
					.pushReaction(PushReaction.IMMOVEABLE));

	public static void initialize() {}

	private TemporaryIce(Properties properties) {
		super(properties);
		registerDefaultState(defaultBlockState().setValue(WATER, false).setValue(AGE, 0).setValue(BRITTLE, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(WATER, AGE, BRITTLE);
	}

	@Override
	protected FluidState getFluidState(BlockState state) {
		return state.getValue(WATER) ? Fluids.WATER.getSource() : super.getFluidState(state);
	}

	@Override
	protected boolean propagatesSkylightDown(BlockState state) {
		return !state.getValue(WATER);
	}

	public static BlockState fresh(boolean water) {
		return ICE.defaultBlockState().setValue(WATER, water);
	}

	public static BlockState brittle(boolean water) {
		return fresh(water).setValue(BRITTLE, true);
	}

	@Override
	protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState previous, boolean moved) {
		if (!level.isClientSide() && !previous.is(this)) {
			level.scheduleTick(pos, this, state.getValue(BRITTLE) ? SHATTER_DELAY : INTERVAL);
		}
	}

	// Minecraft skips this tick if the block has since been removed or replaced.
	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!TerrainBudget.reserve(level, 1)) {
			level.scheduleTick(pos, this, 1);
			return;
		}
		BlockState next = advance(state);
		if (next.is(this)) {
			level.setBlock(pos, next, UPDATE_CLIENTS | UPDATE_KNOWN_SHAPE);
			level.scheduleTick(pos, this, INTERVAL);
		} else {
			level.setBlockAndUpdate(pos, next);
		}
	}

	static BlockState advance(BlockState state) {
		if (state.getValue(BRITTLE) || state.getValue(AGE) == 5) {
			return state.getValue(WATER) ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState();
		}
		return state.cycle(AGE);
	}
}
