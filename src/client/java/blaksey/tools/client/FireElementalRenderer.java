package blaksey.tools.client;

import blaksey.tools.entity.FireElemental;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

final class FireElementalRenderer extends MobRenderer<FireElemental, LivingEntityRenderState, FireElementalRenderer.Model> {
	private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/block/shroomlight.png");

	FireElementalRenderer(EntityRendererProvider.Context context) {
		super(context, new Model(), 0.4F);
	}

	@Override
	public LivingEntityRenderState createRenderState() {
		return new LivingEntityRenderState();
	}

	@Override
	public Identifier getTextureLocation(LivingEntityRenderState state) {
		return TEXTURE;
	}

	@Override
	protected int getBlockLightLevel(FireElemental elemental, BlockPos pos) {
		return 15;
	}

	static final class Model extends EntityModel<LivingEntityRenderState> {
		Model() {
			super(createLayer().bakeRoot());
		}

		private static LayerDefinition createLayer() {
			var mesh = new MeshDefinition();
			var root = mesh.getRoot();
			root.addOrReplaceChild("core", CubeListBuilder.create()
					.addBox(-4, -4, -4, 8, 8, 8)
					.addBox(-3, -7, -2, 2, 3, 3)
					.addBox(1, -9, -1, 2, 5, 2), PartPose.offset(0, 0, 0));
			for (int i = 0; i < 3; i++) {
				int width = 7 - 2 * i;
				float half = width / 2.0F;
				root.addOrReplaceChild("ember" + i, CubeListBuilder.create()
						.addBox(-half, -half, -half, width, width, width), PartPose.offset(0, 9 + 6 * i, 0));
			}
			for (int side : new int[]{-1, 1}) {
				root.addOrReplaceChild("fist" + side, CubeListBuilder.create()
						.addBox(-2, -2, -2, 4, 5, 4), PartPose.offset(side * 7, 8, -2));
			}
			return LayerDefinition.create(mesh, 32, 16);
		}

		@Override
		public void setupAnim(LivingEntityRenderState state) {
			super.setupAnim(state);
			float time = state.ageInTicks * 0.12F;
			var core = root().getChild("core");
			core.y += (float) Math.sin(time);
			core.xRot = (float) Math.toRadians(state.xRot);
			core.yRot = (float) Math.toRadians(state.yRot);
			for (int i = 0; i < 3; i++) {
				var ember = root().getChild("ember" + i);
				ember.yRot = time * (i % 2 == 0 ? 1 : -1);
				ember.y += (float) Math.sin(time - i);
			}
			root().getChild("fist-1").y += 2 * (float) Math.cos(time);
			root().getChild("fist1").y -= 2 * (float) Math.cos(time);
		}
	}
}
