package blaksey.tools;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.phys.Vec3;

public record FireBeamPayload(Vec3 origin, Vec3 end, double radius, int tier, boolean impact, int caster) implements CustomPacketPayload {
	public static final Type<FireBeamPayload> TYPE = new Type<>(BlakseySTools.id("fire_beam"));
	public static final StreamCodec<RegistryFriendlyByteBuf, FireBeamPayload> CODEC = StreamCodec.composite(
			Vec3.STREAM_CODEC, FireBeamPayload::origin,
			Vec3.STREAM_CODEC, FireBeamPayload::end,
			ByteBufCodecs.DOUBLE, FireBeamPayload::radius,
			ByteBufCodecs.VAR_INT, FireBeamPayload::tier,
			ByteBufCodecs.BOOL, FireBeamPayload::impact,
			ByteBufCodecs.VAR_INT, FireBeamPayload::caster,
			FireBeamPayload::new);

	@Override
	public Type<FireBeamPayload> type() {
		return TYPE;
	}
}
