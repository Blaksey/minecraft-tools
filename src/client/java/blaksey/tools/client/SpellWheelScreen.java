package blaksey.tools.client;

import blaksey.tools.SelectSpellPayload;
import blaksey.tools.item.ElementalStaffItem;
import blaksey.tools.item.ModItems;
import blaksey.tools.magic.spell.SpellBook;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

final class SpellWheelScreen extends Screen {
	private final List<SpellBook.Entry> entries;
	private final List<SpellWheelLayout.Span> bands = new ArrayList<>();
	private final KeyMapping wheelKey;
	private final ItemStack staff;
	private final int active;
	private int focus;
	private SpellWheelLayout layout;

	SpellWheelScreen(ElementalStaffItem item, ItemStack staff, KeyMapping wheelKey) {
		super(Component.translatable("screen.blakseys-tools.wheel"));
		this.staff = staff;
		this.wheelKey = wheelKey;
		entries = item.spells().entries();
		active = item.spells().selectedIndex(staff.get(ModItems.SELECTED_SPELL));
		focus = active;
	}

	@Override
	protected void init() {
		int radius = Math.min(108, Math.min(width, height) / 2 - 30);
		layout = new SpellWheelLayout(radius, entries.size());
		bands.clear();
		layout.build(bands::add);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	private boolean stillHoldingStaff() {
		return minecraft.player != null && ElementalStaffItem.heldStaff(minecraft.player) == staff;
	}

	@Override
	public void tick() {
		if (!stillHoldingStaff()) {
			onClose();
		}
	}

	private void choose(int index) {
		if (index >= 0 && index < entries.size() && stillHoldingStaff()
				&& ClientPlayNetworking.canSend(SelectSpellPayload.TYPE)) {
			ClientPlayNetworking.send(new SelectSpellPayload(entries.get(index).id()));
		}
		onClose();
	}

	private int sector(double x, double y) {
		return layout.sector(x - width / 2, y - height / 2);
	}

	@Override
	public void mouseMoved(double x, double y) {
		int hovered = sector(x, y);
		if (hovered >= 0) {
			focus = hovered;
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		choose(event.buttonInfo().isLeftMouse() ? sector(event.x(), event.y()) : -1);
		return true;
	}

	@Override
	public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
		focus = Math.floorMod(focus - (int) Math.signum(vertical), entries.size());
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		int key = event.key();
		int shortcut = key - InputConstants.KEY_1;
		if (key == InputConstants.KEY_ESCAPE || wheelKey.matches(event)) {
			onClose();
		} else if (shortcut >= 0 && shortcut < entries.size()) {
			choose(shortcut);
		} else if (key == InputConstants.KEY_RETURN || key == InputConstants.KEY_NUMPADENTER
				|| key == InputConstants.KEY_SPACE) {
			choose(focus);
		} else if (key == InputConstants.KEY_LEFT || key == InputConstants.KEY_UP) {
			focus = Math.floorMod(focus - 1, entries.size());
		} else if (key == InputConstants.KEY_RIGHT || key == InputConstants.KEY_DOWN) {
			focus = (focus + 1) % entries.size();
		} else {
			return super.keyPressed(event);
		}
		return true;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor gui) {
		gui.fill(0, 0, width, height, 0xA00A0714);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor gui) {
		int cx = width / 2;
		int cy = height / 2;
		int radius = layout.radius();
		for (var band : bands) {
			boolean highlighted = band.sector() == focus;
			int color = highlighted ? 0xFF743421 : (band.sector() % 2 == 0 ? 0xF2211D32 : 0xF2312942);
			if (band.rim()) {
				color = highlighted ? 0xFFFFDA7B : band.sector() == active ? 0xFF81E8D5 : 0xFF695673;
			}
			gui.fill(cx + band.left(), cy + band.y(), cx + band.right(), cy + band.y() + 1, color);
		}
		int scale = radius >= 76 ? 2 : 1;
		for (int i = 0; i < entries.size(); i++) {
			int x = cx + layout.iconX(i);
			int y = cy + layout.iconY(i);
			SpellIcon.forSpell(entries.get(i).id().getPath()).draw(gui, x, y - 5, scale);
			gui.centeredText(font, Integer.toString(i + 1), x, y + 7 * scale - 2,
					i == focus ? 0xFFFFDA7B : 0xFFE1D7EF);
		}
		var name = Component.translatable(entries.get(focus).id().toLanguageKey("spell"));
		gui.centeredText(font, name, cx, cy - radius - 17, 0xFFFFDA7B);
		gui.centeredText(font, Component.translatable("screen.blakseys-tools.equipped"), cx, cy - 10, 0xFF81E8D5);
		gui.centeredText(font, Integer.toString(active + 1), cx, cy + 2, 0xFFFFFFFF);
		gui.centeredText(font, Component.translatable("screen.blakseys-tools.hint",
				entries.size() == 1 ? "1" : "1–" + entries.size()), cx, cy + radius + 9, 0xFFE1D7EF);
	}
}
