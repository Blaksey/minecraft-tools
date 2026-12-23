package blaksey.tools.client;

import blaksey.tools.TornadoPayload;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ParticleStatus;

final class TornadoParticle extends SingleQuadParticle {
	private static final Identifier FLAME = Identifier.withDefaultNamespace("flame");
	private static final Identifier ICE = Identifier.withDefaultNamespace("generic_7");
	private static final Identifier GLOW = Identifier.withDefaultNamespace("glow");
	private final TornadoPayload frame;
	private final double startHeight;
	private final double phase;
	private final boolean accent;

	static void spawn(Minecraft client, TornadoPayload frame) {
		if (client.level == null) {
			return;
		}
		ParticleStatus detail = client.options.particles().get();
		int samples = detail == ParticleStatus.MINIMAL ? 6 : detail == ParticleStatus.DECREASED ? 12 : 20;
		var atlas = client.getAtlasManager().getAtlasOrThrow(AtlasIds.PARTICLES);
		boolean fire = frame.style() == TornadoPayload.Style.FIRE;
		var sprite = atlas.getSprite(fire ? FLAME : GLOW);
		for (int i = 0; i < samples; i++) {
			double fraction = 0.9 * i / samples;
			client.particleEngine.add(new TornadoParticle(client.level, sprite, frame, fraction, false));
		}
		// A few bright, faster streaks give the eye landmarks to follow around the outside.
		var accent = fire ? sprite : atlas.getSprite(ICE);
		int count = frame.style() == TornadoPayload.Style.ABSOLUTE_ZERO ? 8 : 4;
		for (int i = 0; i < count; i++) {
			client.particleEngine.add(new TornadoParticle(client.level, accent, frame, 0.09 + 0.92 * i / count, true));
		}
	}

	private TornadoParticle(ClientLevel level, TextureAtlasSprite sprite, TornadoPayload frame,
			double startHeight, boolean accent) {
		super(level, frame.base().x, frame.base().y, frame.base().z, sprite);
		this.frame = frame;
		this.startHeight = startHeight;
		this.accent = accent;
		this.phase = frame.age() * (accent ? 0.36 : 0.25) - startHeight * 8.0 + (accent ? Math.PI : 0);
		lifetime = 12;
		hasPhysics = false;
		quadSize = (float) (0.12 + frame.radius() * 0.034 + startHeight * 0.1);
		if (frame.style() != TornadoPayload.Style.FIRE) {
			quadSize *= accent ? (frame.style() == TornadoPayload.Style.ABSOLUTE_ZERO ? 1.5F : 0.75F) : 1.7F;
		}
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
		float fade = 1 - (float) age / lifetime;
		if (frame.style() == TornadoPayload.Style.FIRE) {
			setColor(1, 0.2F + 0.8F * fade, accent ? fade : fade * 0.4F);
		} else {
			boolean zero = frame.style() == TornadoPayload.Style.ABSOLUTE_ZERO;
			setColor(accent ? 0.8F : 0.12F, accent ? 1 : (zero ? 0.35F : 0.78F) + 0.2F * fade, 1);
			oRoll = roll;
			roll = (float) angle;
		}
		setAlpha(fade);
	}

	@Override
	public void extract(QuadParticleRenderState state, Camera camera, float partialTick) {
		if (frame.style() == TornadoPayload.Style.FIRE || camera.position().distanceToSqr(
				xo + (x - xo) * partialTick, yo + (y - yo) * partialTick, zo + (z - zo) * partialTick) >= 4) {
			super.extract(state, camera, partialTick);
		}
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
