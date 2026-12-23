package blaksey.tools.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;

// Small pixel glyphs stay sharp at integer GUI scales.
enum SpellIcon {
	GLACIAL_SPIKE(0xFF3458B8, 0xFF63DAFF, 0xFFF1FFFF,
			"      #      ",
			"      #*     ",
			"     *#*     ",
			"     *#*+    ",
			"  #  *#*+  # ",
			"  #* *#*+ #* ",
			"  #**##*+ #* ",
			"  *#*##*+#*+ ",
			"  *#*##*+#*+ ",
			" +*#*##*+#*+ ",
			" +**##**+**+ ",
			"+***#**++**++",
			"+++++++++++++"),
	BLIZZARD(0xFF395CCC, 0xFF7DDFFF, 0xFFF3FFFF,
			"     ***     ",
			"   **###*    ",
			"  *######**  ",
			" *#########* ",
			"*###########*",
			" *+++++++++* ",
			"     *     * ",
			"  * *   * *  ",
			" #     #     ",
			"    #     #  ",
			"  *    *     ",
			" *    *   *  ",
			"         *   "),
	FROST_NOVA(0xFF3756CF, 0xFF51D6FF, 0xFFE7FFFF,
			"      *      ",
			"    +*#*+    ",
			"  *   #   *  ",
			" + #  *  # + ",
			"+   # * #   +",
			"*    ###    *",
			"*##**###**##*",
			"*    ###    *",
			"+   # * #   +",
			" + #  *  # + ",
			"  *   #   *  ",
			"    +*#*+    ",
			"      *      "),
	ICE_TORNADO(0xFF315FD1, 0xFF56CEFF, 0xFFE5FFFF,
			"  *********  ",
			" ##+++++++## ",
			"  *#######*  ",
			"         ++  ",
			"  **#####*   ",
			"  ++         ",
			"   *####*  # ",
			"      ++  *#*",
			"    *##*   # ",
			"    ++       ",
			"     *#*     ",
			"      +      ",
			"     *       "),
	FROST_BEAM(0xFF3377DD, 0xFF53D8FF, 0xFFEBFFFF,
			"         *   ",
			"      *  #  *",
			"       * # * ",
			"     *#######",
			"      *###+  ",
			"     *##+# * ",
			"  * *##+ *   ",
			"   *##+      ",
			"  *##+  *    ",
			" *##+        ",
			"*##+  *      ",
			"##+          ",
			"#+           "),
	ICE_SHARD(0xFF317BC9, 0xFF6DEBFF, 0xFFEFFFFF,
			"          *# ",
			"   #    **#+ ",
			"  *#*  *##*+ ",
			"   #  *##*+  ",
			"    **##**+  ",
			"   *###**+   ",
			"  *##***+    ",
			"  +#**++  #  ",
			"  +**+   *#* ",
			" * ++     #  ",
			"#            "),
	FIREBALL(0xFFE43F22, 0xFFFF9826, 0xFFFFEE94,
			"      +      ",
			"     ++      ",
			"    ++*+     ",
			"  + +**+  +  ",
			"  +++**++++  ",
			" ++*****+*+  ",
			" +****#***++ ",
			" ++**##****+ ",
			" ++*###*#**+ ",
			"  +*#####*+  ",
			"  ++*###*++  ",
			"   ++***++   ",
			"     +++     "),
	METEOR(0xFFFB5926, 0xFFFFAC36, 0xFFFFF0BC,
			"           ++",
			"        + ++ ",
			"       + ++*+",
			"     +++***+ ",
			"    ++***+  +",
			"   ++**#*+++ ",
			"  +**###**+  ",
			" +*##****+   ",
			"+*##**+*+    ",
			"+*#*++*+     ",
			"+**++*+      ",
			" +***+       ",
			"  +++        "),
	TORNADO(0xFF548FCF, 0xFF74DFEB, 0xFFE0FFFF,
			"  *********  ",
			"##         **",
			" *####*****+ ",
			"        ++   ",
			"  *********  ",
			"  ####***+   ",
			"      ++     ",
			"   *****     ",
			"   ###*+     ",
			"     +       ",
			"   ***       ",
			"    #+       ",
			"   +         "),
	BEAM(0xFFFF731D, 0xFFFFCD42, 0xFFFFFFEC,
			"          +  ",
			"        + * +",
			"         *#* ",
			"       +*#* +",
			"      +*#*+  ",
			"     +*#*+   ",
			"    +*#*+    ",
			"   +*#*+     ",
			"  +*#*+      ",
			" +*#*+       ",
			"+*#*+        ",
			"*#*+         ",
			"**+          "),
	CHAIN(0xFFC84AA1, 0xFFFF88CD, 0xFFFFE9AE,
			"         *   ",
			"       * # * ",
			"        ###  ",
			"       * # * ",
			"      +  *   ",
			" *   +       ",
			"*#*++        ",
			" *   +   *   ",
			"      +  #   ",
			"       *###* ",
			"        *#*  ",
			"         *   ");

	private final int dark;
	private final int mid;
	private final int light;
	private final String[] rows;

	SpellIcon(int dark, int mid, int light, String... rows) {
		this.dark = dark;
		this.mid = mid;
		this.light = light;
		this.rows = rows;
	}

	static SpellIcon forSpell(String path) {
		return switch (path) {
			case "ice_shard" -> ICE_SHARD;
			case "frost_beam" -> FROST_BEAM;
			case "ice_tornado" -> ICE_TORNADO;
			case "glacial_spike" -> GLACIAL_SPIKE;
			case "blizzard" -> BLIZZARD;
			case "frost_nova" -> FROST_NOVA;
			case "meteor" -> METEOR;
			case "tornado" -> TORNADO;
			case "chain" -> CHAIN;
			case "beam" -> BEAM;
			default -> FIREBALL;
		};
	}

	void draw(GuiGraphicsExtractor gui, int x, int y, int scale) {
		int left = x - 13 * scale / 2;
		int top = y - rows.length * scale / 2;
		for (int row = 0; row < rows.length; row++) {
			String line = rows[row];
			for (int col = 0; col < line.length();) {
				char pixel = line.charAt(col);
				int end = col + 1;
				while (end < line.length() && line.charAt(end) == pixel) {
					end++;
				}
				if (pixel != ' ') {
					int color = pixel == '#' ? light : pixel == '*' ? mid : dark;
					gui.fill(left + col * scale, top + row * scale, left + end * scale, top + (row + 1) * scale, color);
				}
				col = end;
			}
		}
	}
}
