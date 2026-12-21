package blaksey.tools.magic;

public enum CastTier {
	STANDARD, ENHANCED, ULTIMATE;

	public static final int CHARGE_TICKS = 40;

	public static CastTier onRelease(int ticksHeld) {
		return ticksHeld >= CHARGE_TICKS ? ULTIMATE : ENHANCED;
	}
}
