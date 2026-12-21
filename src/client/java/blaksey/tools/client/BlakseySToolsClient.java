package blaksey.tools.client;

import blaksey.tools.CycleSpellPayload;
import blaksey.tools.FireTornadoPayload;
import blaksey.tools.ToggleStaffPayload;
import blaksey.tools.item.ElementalStaffItem;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingContext;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;

public class BlakseySToolsClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ClientPlayNetworking.registerGlobalReceiver(FireTornadoPayload.TYPE,
				(frame, context) -> TornadoEmber.spawn(context.client(), frame));
		KeyMapping toggle = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.blakseys-tools.toggle_staff", InputConstants.KEY_R, KeyMapping.Category.GAMEPLAY),
				KeyMappingContext.IN_GAME);
		KeyMapping cycle = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.blakseys-tools.cycle_spell", InputConstants.KEY_V, KeyMapping.Category.GAMEPLAY),
				KeyMappingContext.IN_GAME);
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			boolean holdingStaff = client.player != null
					&& client.player.isHolding(stack -> stack.getItem() instanceof ElementalStaffItem);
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
		});
	}
}
