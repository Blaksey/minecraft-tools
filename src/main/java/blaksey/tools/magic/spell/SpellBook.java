package blaksey.tools.magic.spell;

import java.util.List;
import net.minecraft.resources.Identifier;

// Save IDs on individual staffs so adding or reordering spells keeps existing selections.
public record SpellBook(List<Entry> entries) {
	public record Entry(Identifier id, Spell spell) {}

	public SpellBook {
		entries = List.copyOf(entries);
		if (entries.isEmpty() || entries.stream().map(Entry::id).distinct().count() != entries.size()) {
			throw new IllegalArgumentException("A staff needs at least one spell and unique spell IDs");
		}
	}

	public int selectedIndex(Identifier id) {
		for (int i = 0; i < entries.size(); i++) {
			if (entries.get(i).id().equals(id)) {
				return i;
			}
		}
		// Older staffs and removed spells fall back to the first available spell.
		return 0;
	}

	public int cycle(Identifier current, boolean backwards) {
		return Math.floorMod(selectedIndex(current) + (backwards ? -1 : 1), entries.size());
	}
}
