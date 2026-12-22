package de.derpvpclient.lostchapters.gametest;

import de.derpvpclient.lostchapters.dungeon.Crypt;
import de.derpvpclient.lostchapters.dungeon.CryptKnight;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;

/**
 * Baut die Rittergruft und speichert sie als structure/knight_crypt.nbt. 21 x 10 x 40, Boden bei y=0.
 * Vorn ein schmaler Gang mit Grabnischen und zwei Prüfungsspawnern, dahinter die Halle mit Säulenreihen.
 * Am Ende auf dem Podest schläft der Gruftritter vor seinem Thron. Die Säulen sind zum Ausweichen da:
 * Wer seinem Ansturm ausweicht, lässt ihn dagegen krachen.
 */
final class CryptStructure {
	private CryptStructure() {}

	private static final String SHELL = "deepslate_tiles*4 deepslate_bricks*3 cracked_deepslate_tiles*2 cracked_deepslate_bricks*1";
	private static final String FLOOR = "polished_deepslate*4 deepslate_tiles*3 cracked_deepslate_tiles*1";

	static void build(MinecraftServer server, BlockPos origin) {
		CoastStructures b = new CoastStructures(server, origin, new Vec3i(21, 10, 40), 41);
		b.mix(0, 0, 0, 20, 9, 39, SHELL);

		// Gang mit Grabnischen.
		b.fill(8, 1, 0, 12, 4, 14, "air");
		b.mix(8, 0, 0, 12, 0, 14, FLOOR);
		b.fill(9, 1, 0, 11, 3, 0, "air");
		for (int z = 2; z <= 12; z += 3) {
			for (int x : new int[] {7, 13}) {
				b.fill(x, 1, z, x, 2, z, "air");
				b.set(x, 1, z, "deepslate_tile_slab[type=bottom]");
				b.set(x, 2, z, z % 2 == 0 ? "skeleton_skull[rotation=" + (x == 7 ? 12 : 4) + "]" : "cobweb");
			}
		}
		b.set(7, 1, 8, CoastStructures.chest("east", "dungeon_floor_2"));
		b.set(13, 1, 5, CoastStructures.chest("west", "dungeon_floor_2"));
		spawner(b, 9, 1, 6);
		spawner(b, 11, 1, 11);
		for (int z : new int[] {3, 9}) b.set(10, 4, z, "soul_lantern[hanging=true]");
		for (int[] c : new int[][] {{8, 4, 1}, {12, 4, 4}, {8, 3, 13}, {12, 4, 10}}) b.set(c[0], c[1], c[2], "cobweb");

		// Torbogen in die Halle.
		b.fill(9, 1, 14, 11, 3, 14, "air");
		b.fill(8, 4, 14, 12, 4, 14, "chiseled_deepslate");

		// Halle.
		b.fill(1, 1, 15, 19, 8, 38, "air");
		b.mix(1, 0, 15, 19, 0, 38, FLOOR);
		for (int z : new int[] {19, 25, 31}) {
			for (int x : new int[] {4, 15}) {
				b.fill(x, 1, z, x + 1, 8, z + 1, "deepslate_bricks");
				b.fill(x, 1, z, x + 1, 1, z + 1, "polished_deepslate");
				b.fill(x, 8, z, x + 1, 8, z + 1, "chiseled_deepslate");
				b.set(x == 4 ? 6 : 14, 8, z, "soul_lantern[hanging=true]");
			}
		}
		for (int[] c : new int[][] {{1, 8, 15}, {19, 8, 16}, {1, 7, 38}, {19, 8, 37}, {3, 8, 22}, {17, 8, 28}}) b.set(c[0], c[1], c[2], "cobweb");
		for (int[] c : new int[][] {{2, 1, 17}, {18, 1, 23}, {3, 1, 29}}) b.set(c[0], c[1], c[2], "skeleton_skull[rotation=" + (c[0] * 3 % 16) + "]");

		// Podest mit Thron.
		b.mix(6, 1, 35, 14, 1, 38, "polished_deepslate*3 deepslate_tiles*1");
		b.fill(6, 1, 34, 14, 1, 34, "deepslate_tile_stairs[facing=south]");
		b.set(10, 2, 37, "deepslate_brick_stairs[facing=north]");
		b.set(9, 2, 37, "deepslate_brick_wall");
		b.set(11, 2, 37, "deepslate_brick_wall");
		b.fill(9, 3, 38, 11, 4, 38, "chiseled_deepslate");
		b.set(6, 2, 35, "soul_campfire[lit=true]");
		b.set(14, 2, 35, "soul_campfire[lit=true]");
		b.set(13, 2, 38, CoastStructures.chest("north", "dungeon_floor_3"));
		b.set(7, 2, 38, CoastStructures.chest("north", "dungeon_floor_3"));

		// Der Gruftritter, schlafend, Blick zum Eingang.
		ServerLevel level = server.overworld();
		CryptKnight knight = Crypt.CRYPT_KNIGHT.create(level, EntitySpawnReason.STRUCTURE);
		knight.snapTo(origin.getX() + 10.5, origin.getY() + 2, origin.getZ() + 35.5, 180.0F, 0.0F);
		knight.finalizeSpawn(level, level.getCurrentDifficultyAt(knight.blockPosition()), EntitySpawnReason.STRUCTURE, null);
		knight.setDormant(true);
		knight.setYHeadRot(180.0F);
		level.addFreshEntity(knight);
		b.save("knight_crypt");
	}

	private static void spawner(CoastStructures b, int x, int y, int z) {
		b.set(x, y, z, "trial_spawner{normal_config:\"lostchapters:dungeon/floor_2\",ominous_config:\"lostchapters:dungeon/floor_2\"}");
	}
}
