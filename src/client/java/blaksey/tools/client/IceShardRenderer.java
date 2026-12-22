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

final class IceShardRenderer extends ThrownItemRenderer<IceShard> {
	private static final class State extends ThrownItemRenderState {
		float scale;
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
		((State) state).scale = shard.visualScale();
	}

	@Override
	public void submit(ThrownItemRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
		float scale = ((State) state).scale;
		pose.pushPose();
		pose.scale(scale, scale, scale);
		super.submit(state, pose, collector, camera);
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
