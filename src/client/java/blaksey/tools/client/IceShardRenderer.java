package blaksey.tools.client;

import blaksey.tools.magic.element.frost.IceShard;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

final class IceShardRenderer extends ThrownItemRenderer<IceShard> {
	private static final double CLEARANCE = 2.0;

	IceShardRenderer(EntityRendererProvider.Context context) {
		super(context, 1.4F, true);
	}

	@Override
	public boolean shouldRender(IceShard shard, Frustum frustum, double x, double y, double z, float partialTick) {
		// A fast shard can already be clear on the next tick while this frame still draws it at eye level.
		if (shard.getOwner() == Minecraft.getInstance().player
				&& shard.getPosition(partialTick).distanceToSqr(x, y, z) < CLEARANCE * CLEARANCE) {
			return false;
		}
		return super.shouldRender(shard, frustum, x, y, z, partialTick);
	}
}
