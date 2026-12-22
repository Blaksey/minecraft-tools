package blaksey.tools;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ToggleChargePayload() implements CustomPacketPayload {
	public static final Type<ToggleChargePayload> TYPE = new Type<>(BlakseySTools.id("toggle_charge"));

	@Override
	public Type<ToggleChargePayload> type() {
		return TYPE;
	}
}
