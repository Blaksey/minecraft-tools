package blaksey.tools;

import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

// One update describes the whole funnel. Clients animate individual particles.
public record TornadoPayload(Vec3 base, Vec3 travel, double radius, int height, int age, Style style)
		implements CustomPacketPayload {
	public enum Style { FIRE, FROST, ABSOLUTE_ZERO }

	public static final Type<TornadoPayload> TYPE = new Type<>(BlakseySTools.id("tornado"));
	public static final StreamCodec<RegistryFriendlyByteBuf, TornadoPayload> CODEC = StreamCodec.composite(
			Vec3.STREAM_CODEC, TornadoPayload::base,
			Vec3.STREAM_CODEC, TornadoPayload::travel,
			ByteBufCodecs.DOUBLE, TornadoPayload::radius,
			ByteBufCodecs.VAR_INT, TornadoPayload::height,
			ByteBufCodecs.VAR_INT, TornadoPayload::age,
			ByteBufCodecs.STRING_UTF8.map(Style::valueOf, Style::name), TornadoPayload::style,
			TornadoPayload::new);

	public void send(ServerLevel level) {
		for (var player : PlayerLookup.around(level, base, 64)) {
			if (ServerPlayNetworking.canSend(player, TYPE)) {
				ServerPlayNetworking.send(player, this);
			}
		}
	}

	@Override
	public Type<TornadoPayload> type() {
		return TYPE;
	}
}
