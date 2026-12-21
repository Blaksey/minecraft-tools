package blaksey.tools.client;

import blaksey.tools.FireBeamPayload;
import blaksey.tools.magic.CastTier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.world.phys.Vec3;

final class BeamParticles {
	private static final Identifier FLAME = Identifier.withDefaultNamespace("flame");
	private static final Identifier GLOW = Identifier.withDefaultNamespace("glow");

	private BeamParticles() {}

	static void draw(Minecraft client, FireBeamPayload frame) {
		if (client.level == null) {
			return;
		}
		Vec3 axis = frame.end().subtract(frame.origin());
		double length = axis.length();
		if (length > 49) {
			return;
		}
		boolean ray = frame.radius() == 0;
		boolean ultimate = frame.tier() == CastTier.ULTIMATE.ordinal();
		boolean sustained = frame.tier() == CastTier.STANDARD.ordinal() || (ultimate && ray);
		if (sustained) {
			BeamSound.refresh(client, frame);
		}

		var atlas = client.getAtlasManager().getAtlasOrThrow(AtlasIds.PARTICLES);
		var flame = atlas.getSprite(FLAME);
		var glow = atlas.getSprite(GLOW);
		var random = client.particleEngine.getRandom();
		int detail = switch (client.options.particles().get()) {
			case ALL -> 1;
			case DECREASED -> 2;
			default -> 4;
		};
		Vec3 forward = axis.normalize();
		Vec3 reference = Math.abs(forward.y) > 0.99 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
		Vec3 right = forward.cross(reference).normalize();
		Vec3 up = right.cross(forward);
		Vec3 muzzle = frame.origin().subtract(up.scale(0.27)).add(right.scale(0.18));
		if (ray) {
			float width = ultimate ? 0.46F : sustained ? 0.13F : 0.25F;
			int life = sustained ? 3 : 7;
			double phase = client.level.getGameTime() * 0.45;
			for (double d = 0.65; d < length; d += 0.18 * detail) {
				double t = d / length;
				Vec3 center = muzzle.lerp(frame.end(), t);
				float size = (float) Math.min(width, d * 0.075);
				spark(client, glow, center, Vec3.ZERO, size * 2.3F, 0xFF8C10, 0.48F, life);
				spark(client, glow, center, Vec3.ZERO, size, 0xFFFFEE, 1, life);
				double angle = phase - d * 1.6;
				Vec3 radial = right.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
				Vec3 tangent = up.scale(Math.cos(angle)).subtract(right.scale(Math.sin(angle)));
				spark(client, flame, center.add(radial.scale(size * 2.7)), tangent.scale(size * 0.6),
						size * 0.54F, 0xFFBB42, 0.95F, life);
			}
		} else {
			int count = (ultimate ? 300 : sustained ? 50 : 145) / detail;
			for (int i = 0; i < count; i++) {
				double t = Math.sqrt(random.nextDouble());
				double angle = random.nextDouble() * Math.TAU;
				double spread = Math.sqrt(random.nextDouble());
				Vec3 radial = right.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
				Vec3 edge = frame.end().add(radial.scale(frame.radius() * spread));
				Vec3 point = muzzle.lerp(edge, t);
				if (t * length < 0.6) {
					continue;
				}
				int life = sustained ? 5 : 9;
				Vec3 motion = edge.subtract(point).scale(1.0 / life);
				spark(client, flame, point, motion, (float) (0.09 + t * (ultimate ? 0.58 : 0.3)),
						spread < 0.5 ? 0xFFFFC2 : 0xFF832A, 1, life);
			}
		}
		if (frame.impact()) {
			for (int i = 0; i < (ultimate ? 28 : 12) / detail; i++) {
				Vec3 velocity = new Vec3(random.nextDouble() - 0.5, random.nextDouble(),
						random.nextDouble() - 0.5).scale(0.32).subtract(forward.scale(0.12));
				spark(client, glow, frame.end(), velocity, 0.09F, 0xFFD04A, 1, 7);
			}
		}
	}

	private static void spark(Minecraft client, TextureAtlasSprite sprite, Vec3 point, Vec3 velocity,
			float size, int color, float opacity, int life) {
		client.particleEngine.add(new Spark(client.level, sprite, point, velocity, size, color, opacity, life));
	}

	private static final class Spark extends SingleQuadParticle {
		private final float opacity;

		Spark(ClientLevel level, TextureAtlasSprite sprite, Vec3 point, Vec3 velocity,
				float size, int color, float opacity, int life) {
			super(level, point.x, point.y, point.z, sprite);
			hasPhysics = false;
			friction = 1;
			lifetime = life;
			quadSize = size;
			this.opacity = opacity;
			setAlpha(opacity);
			setColor((color >> 16) / 255F, ((color >> 8) & 255) / 255F, (color & 255) / 255F);
			setParticleSpeed(velocity.x, velocity.y, velocity.z);
		}

		@Override
		public void tick() {
			super.tick();
			setAlpha(opacity * Math.max(0, 1 - (float) age / lifetime));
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
}
