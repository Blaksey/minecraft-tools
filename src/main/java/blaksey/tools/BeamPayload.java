package blaksey.tools;

import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

public record BeamPayload(Vec3 origin, Vec3 end, double radius, int tier, boolean impact, int caster, Style style)
		implements CustomPacketPayload {
	public enum Style { FIRE, SOLAR, FROST, ABSOLUTE_ZERO }

	public static final Type<BeamPayload> TYPE = new Type<>(BlakseySTools.id("beam"));
	public static final StreamCodec<RegistryFriendlyByteBuf, BeamPayload> CODEC = StreamCodec.composite(
			Vec3.STREAM_CODEC, BeamPayload::origin,
			Vec3.STREAM_CODEC, BeamPayload::end,
			ByteBufCodecs.DOUBLE, BeamPayload::radius,
			ByteBufCodecs.VAR_INT, BeamPayload::tier,
			ByteBufCodecs.BOOL, BeamPayload::impact,
			ByteBufCodecs.VAR_INT, BeamPayload::caster,
			ByteBufCodecs.STRING_UTF8.map(Style::valueOf, Style::name), BeamPayload::style,
			BeamPayload::new);

	public void send(ServerLevel level) {
		for (var viewer : PlayerLookup.around(level, origin, 64)) {
			if (ServerPlayNetworking.canSend(viewer, TYPE)) {
				ServerPlayNetworking.send(viewer, this);
			}
		}
	}

	@Override
	public Type<BeamPayload> type() {
		return TYPE;
	}
}
