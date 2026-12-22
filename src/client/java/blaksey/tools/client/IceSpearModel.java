package blaksey.tools.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import org.joml.Vector3f;

final class IceSpearModel {
	private static final Identifier ICE = Identifier.withDefaultNamespace("textures/block/packed_ice.png");
	private static final List<Facet> FACETS = build();

	private IceSpearModel() {}

	static void submit(PoseStack pose, SubmitNodeCollector collector) {
		collector.submitCustomGeometry(pose, RenderTypes.entitySolid(ICE), (transform, vertices) -> {
			for (Facet facet : FACETS) {
				facet.draw(transform, vertices);
			}
		});
	}

	// Local +Z points downrange. The tail flares into four fins visible along the cast axis.
	private static List<Facet> build() {
		var tip = new Vector3f(0, 0, 0.65F);
		var tail = new Vector3f(0, 0, -1.7F);
		var facets = new ArrayList<Facet>();
		for (int i = 0; i < 8; i++) {
			boolean bright = i % 2 == 0;
			var a = point(i, 0.31F, 0.22F, -0.48F);
			var b = point(i + 1, 0.31F, 0.22F, -0.48F);
			var c = point(i, 0.68F, 0.14F, -1.4F);
			var d = point(i + 1, 0.68F, 0.14F, -1.4F);
			facets.add(new Facet(a, b, tip, bright ? 0xFFFFFFFF : 0xFF84E8FF));
			facets.add(new Facet(a, c, b, bright ? 0xFF65CFFF : 0xFF3883DE));
			facets.add(new Facet(c, d, b, bright ? 0xFFB1FFFF : 0xFF55BFFF));
			facets.add(new Facet(d, c, tail, bright ? 0xFFFFFFFF : 0xFF58DEFF));
		}
		return List.copyOf(facets);
	}

	private static Vector3f point(int index, float outer, float inner, float z) {
		double angle = (index % 8) * Math.TAU / 8;
		float radius = index % 2 == 0 ? outer : inner;
		return new Vector3f((float) Math.cos(angle) * radius, (float) Math.sin(angle) * radius, z);
	}

	private record Facet(Vector3f a, Vector3f b, Vector3f c, int color, Vector3f normal) {
		Facet(Vector3f a, Vector3f b, Vector3f c, int color) {
			this(a, b, c, color, new Vector3f(b).sub(a).cross(new Vector3f(c).sub(a)).normalize());
		}

		void draw(PoseStack.Pose pose, VertexConsumer vertices) {
			vertex(pose, vertices, a, 0, 1);
			vertex(pose, vertices, b, 1, 1);
			vertex(pose, vertices, c, 0.5F, 0);
			// The entity pipeline takes quads. Collapse the last edge to draw a triangle.
			vertex(pose, vertices, c, 0.5F, 0);
		}

		private void vertex(PoseStack.Pose pose, VertexConsumer vertices, Vector3f point, float u, float v) {
			vertices.addVertex(pose, point).setColor(color).setUv(u, v)
					.setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(pose, normal);
		}
	}
}
