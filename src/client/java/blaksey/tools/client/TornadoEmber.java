package blaksey.tools.client;

import blaksey.tools.FireTornadoPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ParticleStatus;

final class TornadoEmber extends SingleQuadParticle {
	private static final Identifier FLAME = Identifier.withDefaultNamespace("flame");
	private final FireTornadoPayload frame;
	private final double startHeight;
	private final double phase;
	private final boolean accent;

	static void spawn(Minecraft client, FireTornadoPayload frame) {
		if (client.level == null) {
			return;
		}
		ParticleStatus detail = client.options.particles().get();
		int samples = detail == ParticleStatus.MINIMAL ? 6 : detail == ParticleStatus.DECREASED ? 12 : 20;
		var sprite = client.getAtlasManager().getAtlasOrThrow(AtlasIds.PARTICLES).getSprite(FLAME);
		for (int i = 0; i < samples; i++) {
			double fraction = 0.9 * i / samples;
			client.particleEngine.add(new TornadoEmber(client.level, sprite, frame, fraction, false));
		}
		// A few bright, faster streaks give the eye landmarks to follow around the outside.
		for (int i = 0; i < 4; i++) {
			client.particleEngine.add(new TornadoEmber(client.level, sprite, frame, 0.09 + 0.23 * i, true));
		}
	}

	private TornadoEmber(ClientLevel level, TextureAtlasSprite sprite, FireTornadoPayload frame,
			double startHeight, boolean accent) {
		super(level, frame.base().x, frame.base().y, frame.base().z, sprite);
		this.frame = frame;
		this.startHeight = startHeight;
		this.accent = accent;
		this.phase = frame.age() * (accent ? 0.36 : 0.25) - startHeight * 8.0 + (accent ? Math.PI : 0);
		lifetime = 12;
		hasPhysics = false;
		quadSize = (float) (0.12 + frame.radius() * 0.034 + startHeight * 0.1);
		updateOrbit();
		xo = x;
		yo = y;
		zo = z;
	}

	@Override
	public void tick() {
		xo = x;
		yo = y;
		zo = z;
		if (++age >= lifetime) {
			remove();
			return;
		}
		updateOrbit();
	}

	private void updateOrbit() {
		// The newest sparks lead. Older sparks still orbit, but lag behind and fade to red.
		double fraction = startHeight + age * 0.009;
		double angle = phase + age * (accent ? 0.22 : 0.16);
		double width = frame.radius() * (0.13 + 0.64 * fraction * fraction) * (accent ? 1.18 : 1);
		setPos(frame.base().x + age * frame.travel().x + Math.cos(angle) * width,
				frame.base().y + frame.height() * fraction,
				frame.base().z + age * frame.travel().z + Math.sin(angle) * width);
		float heat = 1 - (float) age / lifetime;
		setColor(1, 0.2F + 0.8F * heat, accent ? heat : heat * 0.4F);
		setAlpha(heat);
	}

	@Override
	protected Layer getLayer() {
		return Layer.TRANSLUCENT;
	}

	@Override
	protected int getLightCoords(float partialTick) {
		return 0xF000F0;
	}
}
