package blaksey.tools;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ToggleStaffPayload() implements CustomPacketPayload {
	public static final Type<ToggleStaffPayload> TYPE = new Type<>(BlakseySTools.id("toggle_staff"));

	@Override
	public Type<ToggleStaffPayload> type() {
		return TYPE;
	}
}
