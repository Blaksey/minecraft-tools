package blaksey.tools;

import blaksey.tools.entity.FireElemental;
import blaksey.tools.item.ElementalStaffItem;
import blaksey.tools.item.ModItems;
import blaksey.tools.magic.element.frost.Blizzard;
import blaksey.tools.magic.element.frost.FreezeEffect;
import blaksey.tools.magic.element.frost.IceFormation;
import blaksey.tools.magic.element.frost.IceShard;
import blaksey.tools.magic.spell.BeamSpell;
import blaksey.tools.magic.spell.ChainSpell;
import blaksey.tools.magic.spell.RadialSpell;
import blaksey.tools.magic.spell.TornadoSpell;
import blaksey.tools.magic.terrain.TemporaryIce;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BlakseySTools implements ModInitializer {
	public static final String MOD_ID = "blakseys-tools";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		TemporaryIce.initialize();
		IceFormation.initialize();
		FireElemental.initialize();
		FreezeEffect.initialize();
		IceShard.initialize();
		ModItems.initialize();
		BeamSpell.initialize();
		TornadoSpell.initialize();
		ChainSpell.initialize();
		RadialSpell.initialize();
		Blizzard.initialize();
		PayloadTypeRegistry.clientboundPlay().register(TornadoPayload.TYPE, TornadoPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(BeamPayload.TYPE, BeamPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(FrostPayload.TYPE, FrostPayload.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(SelectSpellPayload.TYPE,
				Identifier.STREAM_CODEC.map(SelectSpellPayload::new, SelectSpellPayload::spell));
		ServerPlayNetworking.registerGlobalReceiver(SelectSpellPayload.TYPE,
				(payload, context) -> ElementalStaffItem.selectSpell(context.player(), payload.spell()));
		PayloadTypeRegistry.serverboundPlay().register(CycleSpellPayload.TYPE,
				ByteBufCodecs.BOOL.map(CycleSpellPayload::new, CycleSpellPayload::backwards));
		ServerPlayNetworking.registerGlobalReceiver(CycleSpellPayload.TYPE,
				(payload, context) -> ElementalStaffItem.cycleSpell(context.player(), payload.backwards()));
		PayloadTypeRegistry.serverboundPlay().register(ToggleStaffPayload.TYPE, StreamCodec.unit(new ToggleStaffPayload()));
		ServerPlayNetworking.registerGlobalReceiver(ToggleStaffPayload.TYPE,
				(payload, context) -> ElementalStaffItem.toggleMode(context.player()));
		PayloadTypeRegistry.serverboundPlay().register(ToggleChargePayload.TYPE, StreamCodec.unit(new ToggleChargePayload()));
		ServerPlayNetworking.registerGlobalReceiver(ToggleChargePayload.TYPE,
				(payload, context) -> ElementalStaffItem.toggleChargeControls(context.player()));
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
