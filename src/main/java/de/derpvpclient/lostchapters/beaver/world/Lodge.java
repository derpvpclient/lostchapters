package de.derpvpclient.lostchapters.beaver.world;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;

/** Form der Biberburg: ein Haufen Äste im Wasser, innen eine trockene Kammer. Der einzige Eingang liegt unter Wasser. */
public record Lodge(BlockPos centre, boolean big) {
	public enum Part { SHELL, ROOM, TUNNEL }

	public record Cell(BlockPos pos, Part part) {}

	/** centre liegt auf Höhe der Wasseroberfläche (oberster Wasserblock). Von unten nach oben sortiert. */
	public List<Cell> cells() {
		List<Cell> out = new ArrayList<>();
		double grow = this.big ? 1.3 : 0;
		double[] radius = {4.1, 4.0, 3.8, 3.6, 3.3, 2.7, 1.7, 0.8};
		int room = this.big ? 2 : 1, top = this.big ? 5 : 4;
		for (int y = -3; y <= top; y++) {
			double r = radius[Math.min(radius.length - 1, y + 3)] + (y < top ? grow : grow * 0.4);
			int n = (int) Math.ceil(r);
			for (int x = -n; x <= n; x++) for (int z = -n; z <= n; z++) {
				// Leicht unrund, damit er nach Haufen aussieht.
				double wobble = Math.sin(x * 1.7 + z * 2.3 + y) * 0.25;
				if (Math.sqrt(x * x + z * z) > r + wobble) continue;
				Part part = Part.SHELL;
				boolean inside = Math.abs(x) <= room && Math.abs(z) <= room && !(this.big && Math.abs(x) == 2 && Math.abs(z) == 2);
				if (inside && (y == 1 || y == 2 && Math.abs(x) + Math.abs(z) <= room)) part = Part.ROOM;
				if (x == room && z == 0 && y <= 0 && y >= -2 || x > room && z == 0 && (y == -1 || y == -2)) part = Part.TUNNEL;
				out.add(new Cell(this.centre.offset(x, y, z), part));
			}
		}
		return out;
	}
}
