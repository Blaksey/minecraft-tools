package blaksey.tools;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.phys.Vec3;

// A zero radius refreshes the frozen shell. A positive radius releases it at the hit position.
public record FrostPayload(int target, Vec3 center, double radius) implements CustomPacketPayload {
	public static final Type<FrostPayload> TYPE = new Type<>(BlakseySTools.id("frost"));
	public static final StreamCodec<RegistryFriendlyByteBuf, FrostPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, FrostPayload::target,
			Vec3.STREAM_CODEC, FrostPayload::center,
			ByteBufCodecs.DOUBLE, FrostPayload::radius,
			FrostPayload::new);

	@Override
	public Type<FrostPayload> type() {
		return TYPE;
	}
}
