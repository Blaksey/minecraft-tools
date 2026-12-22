package blaksey.tools.client;

import blaksey.tools.BlakseySTools;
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
	private static final Identifier TEXTURE = BlakseySTools.id("textures/entity/fire_elemental.png");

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
			root.addOrReplaceChild("head", CubeListBuilder.create()
					.texOffs(0, 0).addBox(-4, -3, -3.5F, 8, 7, 7)
					.texOffs(32, 0).addBox(-2, -6, -1, 4, 3, 4)
					.texOffs(48, 0).addBox(0, -9, 0, 2, 3, 2)
					.texOffs(56, 0).addBox(-4, -7, 0, 2, 4, 2)
					.texOffs(48, 6).addBox(2, -5, 1, 2, 2, 2), PartPose.ZERO);
			root.addOrReplaceChild("chest", CubeListBuilder.create()
					.texOffs(0, 16).addBox(-5, 0, -3, 10, 8, 6)
					.texOffs(32, 16).addBox(-2, 2, -4, 4, 4, 2), PartPose.offset(0, 5, 0));

			for (int side : new int[]{-1, 1}) {
				root.addOrReplaceChild("shoulder" + side, CubeListBuilder.create().mirror(side < 0)
						.texOffs(24, 32).addBox(-2.5F, -2, -2.5F, 5, 4, 5), PartPose.offset(side * 8, 6, 0));
				root.addOrReplaceChild("fist" + side, CubeListBuilder.create().mirror(side < 0)
						.texOffs(0, 32).addBox(-3, -3, -3, 6, 6, 6)
						.texOffs(48, 32).addBox(-side * 2 - 1, 0, -4, 2, 3, 2),
						PartPose.offset(side * 9, 13, -3));
			}
			for (int i = 0; i < 3; i++) {
				int width = 6 - 2 * i;
				float half = width / 2.0F;
				root.addOrReplaceChild("ember" + i, CubeListBuilder.create().texOffs(24 * i, 48)
						.addBox(-half, -2, -half, width, 4, width), PartPose.offset(0, 14.75F + 3.25F * i, 0));
			}
			return LayerDefinition.create(mesh, 64, 64);
		}

		@Override
		public void setupAnim(LivingEntityRenderState state) {
			super.setupAnim(state);
			float time = state.ageInTicks * 0.12F;
			float hover = (float) Math.sin(time);
			float stride = Math.min(1, state.walkAnimationSpeed * 2);
			root().y += 0.75F * hover;
			var head = root().getChild("head");
			head.y += 0.3F * (float) Math.sin(time - 0.5F);
			head.xRot = (float) Math.toRadians(state.xRot);
			head.yRot = (float) Math.toRadians(state.yRot);
			root().getChild("chest").xRot = 0.1F * stride;
			for (int i = 0; i < 3; i++) {
				var ember = root().getChild("ember" + i);
				ember.yRot = time * (i % 2 == 0 ? 1 : -1);
				ember.y += 0.3F * (float) Math.sin(time - i) - hover * 0.25F * i;
				ember.x += (0.25F + i * 0.25F) * (float) Math.sin(time * 1.5F - i);
				ember.z += stride * (i + 1);
			}
			for (int side = -1; side <= 1; side += 2) {
				var shoulder = root().getChild("shoulder" + side);
				shoulder.y += 0.4F * (float) Math.sin(time + side);
				shoulder.zRot = side * (0.12F + 0.05F * hover);
				var fist = root().getChild("fist" + side);
				fist.y += side * (float) Math.cos(time);
				fist.z += side * 1.5F * stride * (float) Math.sin(state.walkAnimationPos);
				fist.zRot = side * 0.12F * hover;
			}
		}
	}
}
