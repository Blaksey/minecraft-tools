package blaksey.tools;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.phys.Vec3;

public record FrostPayload(int target, Vec3 center, double radius, Style style, int ticks) implements CustomPacketPayload {
	public static final int STORM_HEIGHT = 12;
	public enum Style { FROZEN, STATUE, BURST, NOVA, ZERO, SHATTER, SNOW, HAIL }
	public static final Type<FrostPayload> TYPE = new Type<>(BlakseySTools.id("frost_effect"));
	public static final StreamCodec<RegistryFriendlyByteBuf, FrostPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, FrostPayload::target,
			Vec3.STREAM_CODEC, FrostPayload::center,
			ByteBufCodecs.DOUBLE, FrostPayload::radius,
			ByteBufCodecs.STRING_UTF8.map(Style::valueOf, Style::name), FrostPayload::style,
			ByteBufCodecs.VAR_INT, FrostPayload::ticks,
			FrostPayload::new);

	@Override
	public Type<FrostPayload> type() {
		return TYPE;
	}
}
