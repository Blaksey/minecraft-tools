package blaksey.tools.item;

import blaksey.tools.BlakseySTools;
import blaksey.tools.entity.FireElemental;
import blaksey.tools.magic.element.FireBeam;
import blaksey.tools.magic.element.FireElement;
import blaksey.tools.magic.element.FireTornado;
import blaksey.tools.magic.element.frost.Blizzard;
import blaksey.tools.magic.element.frost.FrostBeam;
import blaksey.tools.magic.element.frost.FrostElement;
import blaksey.tools.magic.element.frost.FrostNova;
import blaksey.tools.magic.element.frost.FrostTornado;
import blaksey.tools.magic.element.frost.GlacialSpike;
import blaksey.tools.magic.spell.ChainSpell;
import blaksey.tools.magic.spell.MeteorSpell;
import blaksey.tools.magic.spell.ProjectileSpell;
import blaksey.tools.magic.spell.SpellBook;
import blaksey.tools.magic.spell.TornadoSpell;
import com.mojang.serialization.Codec;
import java.util.List;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

public final class ModItems {
	public static final DataComponentType<Boolean> CHARGED_CONTROLS = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE, BlakseySTools.id("charged_controls"),
			DataComponentType.<Boolean>builder().persistent(Codec.BOOL)
					.networkSynchronized(ByteBufCodecs.BOOL).build());

	public static final DataComponentType<Identifier> SELECTED_SPELL = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE, BlakseySTools.id("selected_spell"),
			DataComponentType.<Identifier>builder().persistent(Identifier.CODEC)
					.networkSynchronized(Identifier.STREAM_CODEC).build());

	private static final ResourceKey<Item> STAFF_KEY =
			ResourceKey.create(Registries.ITEM, BlakseySTools.id("fireball_staff"));
	private static final FireElement FIRE = new FireElement();
	private static final SpellBook FIRE_SPELLS = new SpellBook(List.of(
			new SpellBook.Entry(BlakseySTools.id("fireball"), new ProjectileSpell(FIRE)),
			new SpellBook.Entry(BlakseySTools.id("meteor"), new MeteorSpell(FIRE::createMeteor)),
			new SpellBook.Entry(BlakseySTools.id("tornado"), new TornadoSpell(new FireTornado())),
			new SpellBook.Entry(BlakseySTools.id("chain"), new ChainSpell(FIRE)),
			new SpellBook.Entry(BlakseySTools.id("beam"), FireBeam.SPELL)
	));
	public static final Item FIREBALL_STAFF = Registry.register(
			BuiltInRegistries.ITEM, STAFF_KEY,
			new ElementalStaffItem(new Item.Properties().setId(STAFF_KEY).durability(250), FIRE, FIRE_SPELLS));

	private static final ResourceKey<Item> FROST_KEY =
			ResourceKey.create(Registries.ITEM, BlakseySTools.id("frost_staff"));
	private static final FrostElement FROST = new FrostElement();
	private static final SpellBook FROST_SPELLS = new SpellBook(List.of(
			new SpellBook.Entry(BlakseySTools.id("ice_shard"), new ProjectileSpell(FROST)),
			new SpellBook.Entry(BlakseySTools.id("frost_beam"), FrostBeam.SPELL),
			new SpellBook.Entry(BlakseySTools.id("ice_tornado"), new TornadoSpell(new FrostTornado())),
			new SpellBook.Entry(BlakseySTools.id("frost_nova"), new FrostNova()),
			new SpellBook.Entry(BlakseySTools.id("blizzard"), new Blizzard()),
			new SpellBook.Entry(BlakseySTools.id("glacial_spike"), new GlacialSpike())
	));
	public static final Item FROST_STAFF = Registry.register(
			BuiltInRegistries.ITEM, FROST_KEY,
			new ElementalStaffItem(new Item.Properties().setId(FROST_KEY).durability(250), FROST, FROST_SPELLS));

	private static final ResourceKey<Item> EGG_KEY =
			ResourceKey.create(Registries.ITEM, BlakseySTools.id("fire_elemental_spawn_egg"));
	public static final Item FIRE_ELEMENTAL_SPAWN_EGG = Registry.register(
			BuiltInRegistries.ITEM, EGG_KEY,
			new SpawnEggItem(new Item.Properties().setId(EGG_KEY).spawns(FireElemental.TYPE)));

	private ModItems() {}

	public static void initialize() {
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT)
				.register(output -> {
					output.accept(FIREBALL_STAFF);
					output.accept(FROST_STAFF);
				});
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS)
				.register(output -> output.accept(FIRE_ELEMENTAL_SPAWN_EGG));
	}
}
