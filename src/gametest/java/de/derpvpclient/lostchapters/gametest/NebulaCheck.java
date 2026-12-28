package de.derpvpclient.lostchapters.gametest;

import de.derpvpclient.lostchapters.meteor.MeteorBlocks;
import de.derpvpclient.lostchapters.meteor.NebulaBlock;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

/** Prüft den Sternennebel: Bild läuft nach Befehl und Kolben weiter, Beute stimmt. ./gradlew runClientGameTest -Ptest=nebel */
final class NebulaCheck {
	private NebulaCheck() {}

	private static void cmd(TestSingleplayerContext world, String... commands) {
		world.getServer().runOnServer(server -> {
			for (String c : commands) server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), c);
		});
	}

	private static void check(boolean ok, String what) {
		if (!ok) throw new AssertionError(what);
	}

	private static int count(ServerLevel level) {
		int n = 0;
		for (BlockPos p : BlockPos.betweenClosed(-12, 95, -12, 12, 115, 12)) {
			var s = level.getBlockState(p);
			if (!s.is(MeteorBlocks.NEBULA)) continue;
			n++;
			check(s == NebulaBlock.at(s, p), "falscher Ausschnitt bei " + p + ": " + s);
		}
		return n;
	}

	static void run(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(40);
			cmd(world, "gamemode spectator @a", "weather clear", "time set midnight", "tp @a 0 104 11 180 8",
				"fill -12 99 -12 12 99 12 lostchapters:polished_nebula_stone",
				"fill -6 100 -8 5 107 -8 lostchapters:polished_nebula_stone", "fill -4 101 -8 3 106 -8 lostchapters:nebula_block",
				"fill -4 99 -4 3 99 3 lostchapters:nebula_block",
				"fill -10 100 -4 -7 103 -1 lostchapters:nebula_block",
				"fill 7 100 -4 9 100 -4 lostchapters:polished_nebula_stone_wall", "fill 7 100 -2 9 100 -2 lostchapters:polished_nebula_stone_stairs", "fill 7 100 0 9 100 0 lostchapters:polished_nebula_stone_slab");
			context.waitTicks(60);
			context.takeScreenshot("nebel-1");
			context.waitTicks(100);
			context.takeScreenshot("nebel-2");
			cmd(world, "tp @a -14 106 6 -135 25");
			context.waitTicks(20);
			context.takeScreenshot("nebel-ecke");
			int[] before = new int[1];
			world.getServer().runOnServer(server -> before[0] = count(server.overworld()));
			cmd(world, "setblock 5 101 6 piston[facing=east]", "setblock 6 101 6 lostchapters:nebula_block", "setblock 5 102 6 redstone_block");
			context.waitTicks(20);
			world.getServer().runOnServer(server -> {
				var level = server.overworld();
				check(level.getBlockState(new BlockPos(7, 101, 6)).is(MeteorBlocks.NEBULA), "Kolben hat nicht geschoben");
				check(count(level) == before[0] + 1, "Zahl der Nebelblöcke");
				for (Block b : MeteorBlocks.NEBULA_ALL) {
					var drops = Block.getDrops(b.defaultBlockState(), level, BlockPos.ZERO, null, null, new ItemStack(Items.IRON_PICKAXE));
					check(drops.size() == 1 && drops.getFirst().is(b.asItem()), "falsche Beute " + b + " " + drops);
				}
				System.out.println("[nebel] alles in Ordnung, Blöcke: " + before[0]);
			});
			cmd(world, "gamemode creative @a", "clear @a", "give @a lostchapters:nebula_block", "give @a lostchapters:polished_nebula_stone", "give @a lostchapters:polished_nebula_stone_stairs", "give @a lostchapters:polished_nebula_stone_slab", "give @a lostchapters:polished_nebula_stone_wall", "tp @a 0 100 8 180 5", "time set noon");
			context.waitTicks(30);
			context.takeScreenshot("nebel-tag");
		}
	}
}
