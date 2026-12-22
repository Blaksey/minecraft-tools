package blaksey.tools.client;

import blaksey.tools.CycleSpellPayload;
import blaksey.tools.FireBeamPayload;
import blaksey.tools.FireTornadoPayload;
import blaksey.tools.FrostPayload;
import blaksey.tools.SelectSpellPayload;
import blaksey.tools.ToggleChargePayload;
import blaksey.tools.ToggleStaffPayload;
import blaksey.tools.entity.FireElemental;
import blaksey.tools.item.ElementalStaffItem;
import blaksey.tools.magic.element.frost.IceShard;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingContext;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRenderers;

public class BlakseySToolsClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, FireElemental.TYPE, FireElementalRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, IceShard.TYPE, IceShardRenderer::new);
		ClientPlayNetworking.registerGlobalReceiver(FireBeamPayload.TYPE,
				(frame, context) -> BeamParticles.draw(context.client(), frame));
		ClientPlayNetworking.registerGlobalReceiver(FireTornadoPayload.TYPE,
				(frame, context) -> TornadoEmber.spawn(context.client(), frame));
		ClientPlayNetworking.registerGlobalReceiver(FrostPayload.TYPE,
				(frame, context) -> FrostParticle.spawn(context.client(), frame));
		KeyMapping toggle = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.blakseys-tools.toggle_staff", InputConstants.KEY_R, KeyMapping.Category.GAMEPLAY),
				KeyMappingContext.IN_GAME);
		KeyMapping charge = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.blakseys-tools.toggle_charge", InputConstants.KEY_B, KeyMapping.Category.GAMEPLAY),
				KeyMappingContext.IN_GAME);
		KeyMapping cycle = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.blakseys-tools.cycle_spell", InputConstants.KEY_V, KeyMapping.Category.GAMEPLAY),
				KeyMappingContext.IN_GAME);
		KeyMapping wheel = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.blakseys-tools.spell_wheel", InputConstants.KEY_G, KeyMapping.Category.GAMEPLAY),
				KeyMappingContext.IN_GAME);
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			BeamSound.expire(client);
			boolean holdingStaff = client.player != null
					&& client.player.isHolding(stack -> stack.getItem() instanceof ElementalStaffItem);
			while (charge.consumeClick()) {
				if (holdingStaff && !client.hasControlDown() && ClientPlayNetworking.canSend(ToggleChargePayload.TYPE)) {
					ClientPlayNetworking.send(new ToggleChargePayload());
				}
			}
			while (toggle.consumeClick()) {
				if (holdingStaff && ClientPlayNetworking.canSend(ToggleStaffPayload.TYPE)) {
					ClientPlayNetworking.send(new ToggleStaffPayload());
				}
			}
			while (cycle.consumeClick()) {
				if (holdingStaff && ClientPlayNetworking.canSend(CycleSpellPayload.TYPE)) {
					ClientPlayNetworking.send(new CycleSpellPayload(client.hasShiftDown()));
				}
			}
			while (wheel.consumeClick()) {
				if (holdingStaff && client.gui.screen() == null && ClientPlayNetworking.canSend(SelectSpellPayload.TYPE)) {
					var stack = ElementalStaffItem.heldStaff(client.player);
					if (stack.getItem() instanceof ElementalStaffItem staff) {
						client.gui.setScreen(new SpellWheelScreen(staff, stack, wheel));
					}
				}
			}
		});
	}
}
