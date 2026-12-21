package blaksey.tools;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record CycleSpellPayload(boolean backwards) implements CustomPacketPayload {
	public static final Type<CycleSpellPayload> TYPE = new Type<>(BlakseySTools.id("cycle_spell"));

	@Override
	public Type<CycleSpellPayload> type() {
		return TYPE;
	}
}
