package blaksey.tools.magic.spell;

import blaksey.tools.magic.CastTier;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.function.Function;

record ChainPattern(int jumps, int branches, int range, int power, int durability) {
	static ChainPattern select(CastTier tier, boolean inferno) {
		return switch (tier) {
			case STANDARD -> inferno ? new ChainPattern(4, 1, 10, 3, 4) : new ChainPattern(2, 1, 7, 2, 2);
			case ENHANCED -> inferno ? new ChainPattern(9, 1, 12, 4, 9) : new ChainPattern(5, 1, 9, 2, 5);
			case ULTIMATE -> inferno ? new ChainPattern(18, 3, 14, 5, 20) : new ChainPattern(10, 2, 10, 3, 10);
		};
	}

	record Link<T>(T from, T to, int depth) {}

	// Breadth first, with one shared budget and visited set for all branches of this cast.
	<T> List<Link<T>> route(T root, Function<T, List<T>> nearestFirst) {
		var visited = new HashSet<T>();
		var queue = new ArrayDeque<Link<T>>();
		var links = new ArrayList<Link<T>>();
		visited.add(root);
		queue.add(new Link<>(root, root, 0));
		while (!queue.isEmpty() && links.size() < jumps) {
			var parent = queue.remove();
			int children = 0;
			for (T target : nearestFirst.apply(parent.to())) {
				if (!visited.add(target)) {
					continue;
				}
				var link = new Link<>(parent.to(), target, parent.depth() + 1);
				links.add(link);
				queue.add(link);
				if (++children == branches || links.size() == jumps) {
					break;
				}
			}
		}
		return links;
	}
}
