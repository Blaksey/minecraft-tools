package blaksey.tools.magic.element;

import blaksey.tools.magic.CastTier;

public enum FireShot {
	STANDARD(0, 1, false),
	EXPLOSIVE(2, 3, false),
	DESTRUCTIVE(3, 5, true),
	FIRE_SPLASH(5, 3, false),
	CRATER(8, 8, true),
	CATACLYSM(16, 16, true);

	final int power;
	final int durabilityCost;
	final boolean destructive;

	FireShot(int power, int durabilityCost, boolean destructive) {
		this.power = power;
		this.durabilityCost = durabilityCost;
		this.destructive = destructive;
	}

	public static FireShot select(CastTier tier, boolean inferno) {
		return switch (tier) {
			case STANDARD -> inferno ? FIRE_SPLASH : STANDARD;
			case ENHANCED -> inferno ? CRATER : EXPLOSIVE;
			case ULTIMATE -> inferno ? CATACLYSM : DESTRUCTIVE;
		};
	}
}
