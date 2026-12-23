package blaksey.tools.magic.terrain;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;

// Four seven-wide Solar slices per tick, shared with ice placement, refresh and thaw.
public final class TerrainBudget {
	private static final int MAX_EDITS = 4 * 46;
	private static final Map<ServerLevel, TerrainBudget> BUDGETS = new WeakHashMap<>();
	private long tick;
	private int edits;

	public static boolean reserve(ServerLevel level, int count) {
		return BUDGETS.computeIfAbsent(level, key -> new TerrainBudget()).reserve(level.getGameTime(), count);
	}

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
