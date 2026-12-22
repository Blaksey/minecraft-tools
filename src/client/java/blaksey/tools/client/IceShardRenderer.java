package blaksey.tools.client;

import blaksey.tools.magic.element.frost.IceShard;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.state.ThrownItemRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.joml.Quaternionf;

final class IceShardRenderer extends ThrownItemRenderer<IceShard> {
	private static final class State extends ThrownItemRenderState {
		float scale;
		Quaternionf spearRotation;
	}

	IceShardRenderer(EntityRendererProvider.Context context) {
		super(context, 1, true);
	}

	@Override
	public ThrownItemRenderState createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(IceShard shard, ThrownItemRenderState state, float partialTick) {
		super.extractRenderState(shard, state, partialTick);
		State ice = (State) state;
		ice.scale = shard.visualScale();
		ice.spearRotation = null;
		if (shard.isSpear()) {
			var motion = shard.getDeltaMovement().normalize();
			ice.spearRotation = new Quaternionf();
			if (motion.lengthSqr() > 0) {
				ice.spearRotation.rotationTo(0, 0, 1, (float) motion.x, (float) motion.y, (float) motion.z);
			}
			ice.spearRotation.rotateZ(state.ageInTicks * 0.22F);
		}
	}

	@Override
	public void submit(ThrownItemRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
		State ice = (State) state;
		pose.pushPose();
		if (ice.spearRotation != null) {
			pose.rotate(ice.spearRotation);
			IceSpearModel.submit(pose, collector);
		} else {
			pose.scale(ice.scale, ice.scale, ice.scale);
			super.submit(state, pose, collector, camera);
		}
		pose.popPose();
	}

	@Override
	public boolean shouldRender(IceShard shard, Frustum frustum, double x, double y, double z, float partialTick) {
		// A fast shard can already be clear on the next tick while this frame still draws it at eye level.
		double clearance = Math.max(2, shard.visualScale() * 1.5);
		if (shard.getOwner() == Minecraft.getInstance().player
				&& shard.getPosition(partialTick).distanceToSqr(x, y, z) < clearance * clearance) {
			return false;
		}
		return super.shouldRender(shard, frustum, x, y, z, partialTick);
	}
}
