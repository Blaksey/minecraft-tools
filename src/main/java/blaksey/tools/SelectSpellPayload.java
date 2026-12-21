package blaksey.tools;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record SelectSpellPayload(Identifier spell) implements CustomPacketPayload {
	public static final Type<SelectSpellPayload> TYPE = new Type<>(BlakseySTools.id("select_spell"));

	@Override
	public Type<SelectSpellPayload> type() {
		return TYPE;
	}
}
