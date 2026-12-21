package blaksey.tools;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.phys.Vec3;

// One update describes the whole funnel. Clients animate the individual embers.
public record FireTornadoPayload(Vec3 base, Vec3 travel, double radius, int height, int age)
		implements CustomPacketPayload {
	public static final Type<FireTornadoPayload> TYPE = new Type<>(BlakseySTools.id("fire_tornado"));
	public static final StreamCodec<RegistryFriendlyByteBuf, FireTornadoPayload> CODEC = StreamCodec.composite(
			Vec3.STREAM_CODEC, FireTornadoPayload::base,
			Vec3.STREAM_CODEC, FireTornadoPayload::travel,
			ByteBufCodecs.DOUBLE, FireTornadoPayload::radius,
			ByteBufCodecs.VAR_INT, FireTornadoPayload::height,
			ByteBufCodecs.VAR_INT, FireTornadoPayload::age,
			FireTornadoPayload::new);

	@Override
	public Type<FireTornadoPayload> type() {
		return TYPE;
	}
}
