package blaksey.tools.item;

import blaksey.tools.magic.CastTier;
import blaksey.tools.magic.spell.BeamSpell;
import blaksey.tools.magic.element.Element;
import blaksey.tools.magic.spell.Spell;
import blaksey.tools.magic.spell.SpellBook;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;

public class ElementalStaffItem extends Item {
	private static final int USE_DURATION = 72000;
	private final Element element;
	private final SpellBook spells;
	// Server only. Latch the input at press time, even if sneak is released first.
	private final Set<Player> charging = Collections.newSetFromMap(new WeakHashMap<>());

	public ElementalStaffItem(Properties properties, Element element, SpellBook spells) {
		super(properties);
		this.element = element;
		this.spells = spells;
	}

	public SpellBook spells() {
		return spells;
	}

	public static ItemStack heldStaff(Player player) {
		if (player.isUsingItem() || player.isSpectator() || !player.isAlive()) {
			return ItemStack.EMPTY;
		}
		ItemStack staff = player.getMainHandItem();
		if (staff.getItem() instanceof ElementalStaffItem) {
			return staff;
		}
		ItemStack offhand = player.getOffhandItem();
		return offhand.getItem() instanceof ElementalStaffItem ? offhand : ItemStack.EMPTY;
	}

	public static void cycleSpell(Player player, boolean backwards) {
		ItemStack staff = heldStaff(player);
		if (!(staff.getItem() instanceof ElementalStaffItem item)) {
			return;
		}

		SpellBook book = item.spells;
		applySelection(player, staff, book, book.cycle(staff.get(ModItems.SELECTED_SPELL), backwards));
	}

	public static void selectSpell(Player player, Identifier id) {
		ItemStack staff = heldStaff(player);
		if (staff.getItem() instanceof ElementalStaffItem item) {
			int index = item.spells.selectedIndex(id);
			// Unknown saved IDs default to the first spell. Network requests must match exactly.
			if (item.spells.entries().get(index).id().equals(id)) {
				applySelection(player, staff, item.spells, index);
			}
		}
	}

	private static void applySelection(Player player, ItemStack staff, SpellBook book, int index) {
		BeamSpell.stop(player);
		var selected = book.entries().get(index);
		staff.set(ModItems.SELECTED_SPELL, selected.id());
		player.sendOverlayMessage(Component.translatable("message.blakseys-tools.spell_selected",
				Component.translatable(selected.id().toLanguageKey("spell")), index + 1, book.entries().size()));
	}

	public static void toggleMode(Player player) {
		ItemStack staff = heldStaff(player);
		if (!(staff.getItem() instanceof ElementalStaffItem item)) {
			return;
		}

		// The model component persists on this staff and syncs to other clients.
		BeamSpell.stop(player);
		boolean enable = !item.isEmpowered(staff);
		staff.set(DataComponents.ITEM_MODEL, item.element.model(enable));
		player.sendOverlayMessage(Component.translatable(item.element.modeMessage(enable)));
	}

	private static boolean chargedControls(ItemStack stack) {
		return stack.getOrDefault(ModItems.CHARGED_CONTROLS, false);
	}

	public static void toggleChargeControls(Player player) {
		ItemStack staff = heldStaff(player);
		if (staff.isEmpty()) {
			return;
		}
		boolean enable = !chargedControls(staff);
		if (enable) {
			staff.set(ModItems.CHARGED_CONTROLS, true);
		} else {
			staff.remove(ModItems.CHARGED_CONTROLS);
		}
		player.sendOverlayMessage(Component.translatable(enable
				? "message.blakseys-tools.charged_controls" : "message.blakseys-tools.standard_controls"));
	}

	@Override
	public Component getName(ItemStack stack) {
		Component name = super.getName(stack);
		return chargedControls(stack) ? Component.translatable("item.blakseys-tools.charged_name", name) : name;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack staff = player.getItemInHand(hand);
		boolean charge = chargedControls(staff) || player.isShiftKeyDown();
		if (level instanceof ServerLevel) {
			BeamSpell.stop(player);
			if (charge) {
				charging.add(player);
			} else {
				charging.remove(player);
			}
		}
		if (charge || selectedSpell(staff) instanceof Spell.Continuous) {
			player.startUsingItem(hand);
			return InteractionResult.CONSUME;
		}

		if (level instanceof ServerLevel server && !cast(server, player, hand, CastTier.STANDARD)) {
			return InteractionResult.FAIL;
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public int getUseDuration(ItemStack stack, LivingEntity user) {
		return USE_DURATION;
	}

	@Override
	public ItemUseAnimation getUseAnimation(ItemStack stack) {
		return ItemUseAnimation.BOW;
	}

	@Override
	public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remaining) {
		if (!(level instanceof ServerLevel server) || !(user instanceof Player player)) {
			return;
		}
		Spell spell = selectedSpell(stack);
		// Minecraft decrements remaining immediately after this callback.
		int elapsed = USE_DURATION - remaining;
		if (spell instanceof Spell.Continuous continuous) {
			if (!charging.contains(player)) {
				int durability = continuous.channel(server, player, elapsed, isEmpowered(stack));
				if (durability > 0) {
					stack.hurtAndBreak(durability, player, player.getUsedItemHand());
				}
				return;
			}
			continuous.charge(server, player, elapsed, isEmpowered(stack));
		}
		if (spell instanceof Spell.Charged charged && elapsed + 1 == CastTier.CHARGE_TICKS) {
			player.sendOverlayMessage(Component.translatable(charged.readyMessage()));
			server.playSound(null, player.getX(), player.getY(), player.getZ(),
					SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 0.7F, 1.3F);
		}
	}

	@Override
	public boolean releaseUsing(ItemStack stack, Level level, LivingEntity user, int remaining) {
		if (!(user instanceof Player player)) {
			return false;
		}

		if (!(level instanceof ServerLevel server)) {
			return true;
		}
		if (!charging.remove(player)) {
			return true;
		}
		CastTier tier = CastTier.onRelease(USE_DURATION - remaining);
		return cast(server, player, player.getUsedItemHand(), tier);
	}

	private boolean isEmpowered(ItemStack stack) {
		return element.model(true).equals(stack.get(DataComponents.ITEM_MODEL));
	}

	private Spell selectedSpell(ItemStack staff) {
		int index = spells.selectedIndex(staff.get(ModItems.SELECTED_SPELL));
		return spells.entries().get(index).spell();
	}

	private boolean cast(ServerLevel server, Player player, InteractionHand hand, CastTier tier) {
		ItemStack staff = player.getItemInHand(hand);
		if (!(selectedSpell(staff) instanceof Spell.Charged charged)) {
			return false;
		}
		var cost = charged.cast(server, player, tier, isEmpowered(staff));
		if (cost.isEmpty()) {
			return false;
		}
		staff.hurtAndBreak(cost.get().durability(), player, hand);
		return true;
	}
}
