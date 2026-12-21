package blaksey.tools.item;

import blaksey.tools.BlakseySTools;
import blaksey.tools.magic.element.FireElement;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public final class ModItems {
	private static final ResourceKey<Item> STAFF_KEY =
			ResourceKey.create(Registries.ITEM, BlakseySTools.id("fireball_staff"));
	public static final Item FIREBALL_STAFF = Registry.register(
			BuiltInRegistries.ITEM, STAFF_KEY,
			new ElementalStaffItem(new Item.Properties().setId(STAFF_KEY).durability(250), new FireElement()));

	private ModItems() {}

	public static void initialize() {
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT)
				.register(output -> output.accept(FIREBALL_STAFF));
	}
}
