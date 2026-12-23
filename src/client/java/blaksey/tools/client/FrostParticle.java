package blaksey.tools.client;

import blaksey.tools.FrostPayload;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.world.entity.Entity;

final class FrostParticle extends SingleQuadParticle {
	private static final Identifier CRYSTAL = Identifier.withDefaultNamespace("generic_7");
	private final FrostPayload frame;
	private final double angle;
	private final int band;

	static void spawn(Minecraft client, FrostPayload frame) {
		if (client.level == null || client.player == null) {
			return;
		}
		boolean burst = frame.radius() > 0;
		if (!burst && frame.target() == client.player.getId()) {
			return;
		}
		ParticleStatus detail = client.options.particles().get();
		int count = detail == ParticleStatus.MINIMAL ? 5 : detail == ParticleStatus.DECREASED ? 8 : 12;
		var sprite = client.getAtlasManager().getAtlasOrThrow(AtlasIds.PARTICLES).getSprite(CRYSTAL);
		int bands = frame.style() == FrostPayload.Style.STATUE ? 2 : 1;
		for (int band = -bands; band <= bands; band++) {
			int samples = burst && band == 0 ? count * 3 : count;
			if (burst && frame.style() != FrostPayload.Style.BURST) {
				samples = count * (band == 0 ? 10 : 4);
			}
			for (int i = 0; i < samples; i++) {
				double angle = Math.TAU * (i + band * 0.33) / samples;
				client.particleEngine.add(new FrostParticle(client.level, sprite, frame, angle, band));
			}
		}
	}

	private FrostParticle(ClientLevel level, TextureAtlasSprite sprite, FrostPayload frame, double angle, int band) {
		super(level, frame.center().x, frame.center().y, frame.center().z, sprite);
		this.frame = frame;
		this.angle = angle;
		this.band = band;
		hasPhysics = false;
		lifetime = frame.ticks();
		roll = oRoll = (float) (Math.PI / 4);
		updatePosition();
		xo = x;
		yo = y;
		zo = z;
	}

	@Override
	public void tick() {
		xo = x;
		yo = y;
		zo = z;
		oRoll = roll;
		if (++age >= lifetime) {
			remove();
			return;
		}
		updatePosition();
	}

	private void updatePosition() {
		if (frame.radius() > 0 && frame.style() != FrostPayload.Style.BURST) {
			nova();
			return;
		}
		if (frame.radius() > 0) {
			double progress = (double) age / lifetime;
			double reach = frame.radius() * (1 - Math.pow(1 - progress, 3));
			// A flat shock ring and two sprays of tumbling fragments above and below it.
			double distance = band == 0 ? reach : reach * 0.72;
			double lift = band == 0 ? 0 : band * reach * 0.35 - progress * progress;
			setPos(frame.center().x + Math.cos(angle) * distance, frame.center().y + lift,
					frame.center().z + Math.sin(angle) * distance);
			roll += 0.28F;
			quadSize = (float) ((band == 0 ? 0.23 : 0.32) * (1 - progress));
			setColor((float) (1 - progress), 0.9F, 1);
			setAlpha((float) (1 - progress * progress));
			return;
		}
		Entity target = level.getEntity(frame.target());
		if (target == null || !target.isAlive()) {
			remove();
			return;
		}
		boolean statue = frame.style() == FrostPayload.Style.STATUE;
		double phase = statue ? angle : angle + target.tickCount * 0.08;
		double radius = target.getBbWidth() * 0.68 + 0.13;
		setPos(target.getX() + Math.cos(phase) * radius,
				target.getY() + target.getBbHeight() * (0.5 + band * (statue ? 0.2 : 0.33)),
				target.getZ() + Math.sin(phase) * radius);
		quadSize = (float) Math.min(0.38, radius * 0.32);
		setColor(0.2F, (float) (0.75 + 0.22 * Math.sin(phase * 3)), 1);
		setAlpha(age == lifetime - 1 ? 0.35F : 0.8F);
	}

	private void nova() {
		double progress = (age + 1.0) / lifetime;
		boolean breaking = frame.style() == FrostPayload.Style.SHATTER;
		double reach = frame.radius() * progress;
		double distance = band == 0 ? reach : reach * 0.86;
		double lift = band == 0 ? 0 : (breaking ? 3 : 1.4) * Math.sin(progress * Math.PI)
				* (0.6 + 0.4 * Math.cos(6 * angle + band * progress * 5));
		setPos(frame.center().x + Math.cos(angle) * distance, frame.center().y + lift,
				frame.center().z + Math.sin(angle) * distance);
		quadSize = (float) (0.12 + progress * (band == 0 ? 0.32 : 0.18));
		roll += band * 0.25F;
		setColor(breaking ? 1 : 0.2F, frame.style() == FrostPayload.Style.ZERO ? 0.52F : 0.94F, 1);
		setAlpha(band == 0 ? 0.95F : 0.7F);
	}

	@Override
	public void extract(QuadParticleRenderState state, Camera camera, float partialTick) {
		// Fragments can pass through the camera when shattering a nearby mob.
		if (camera.position().distanceToSqr(xo + (x - xo) * partialTick, yo + (y - yo) * partialTick,
				zo + (z - zo) * partialTick) >= 1.0) {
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
