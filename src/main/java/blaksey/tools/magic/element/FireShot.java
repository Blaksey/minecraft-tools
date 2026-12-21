package blaksey.tools.magic.element;

import blaksey.tools.magic.CastTier;

public enum FireShot {
	STANDARD(0, 20, 1, false),
	EXPLOSIVE(2, 60, 3, false),
	DESTRUCTIVE(3, 100, 5, true),
	FIRE_SPLASH(5, 30, 3, false),
	CRATER(8, 80, 8, true),
	CATACLYSM(16, 160, 16, true);

	final int power;
	final int cooldownTicks;
	final int durabilityCost;
	final boolean destructive;

	FireShot(int power, int cooldownTicks, int durabilityCost, boolean destructive) {
		this.power = power;
		this.cooldownTicks = cooldownTicks;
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
