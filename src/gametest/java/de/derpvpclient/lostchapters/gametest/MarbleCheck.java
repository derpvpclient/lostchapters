package de.derpvpclient.lostchapters.gametest;

import de.derpvpclient.lostchapters.marble.Marble;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.status.ChunkStatus;

/** Prüft Marmor: Beute, Vorkommen in einer normalen Welt, Bilder. ./gradlew runClientGameTest -Ptest=marmor */
final class MarbleCheck {
	private MarbleCheck() {}

	private static void cmd(TestSingleplayerContext world, String... commands) {
		world.getServer().runOnServer(server -> {
			for (String c : commands) server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), c);
		});
	}

	private static void check(boolean ok, String what) {
		if (!ok) throw new AssertionError(what);
	}

	private static String id(Block b) {
		return BuiltInRegistries.BLOCK.getKey(b).toString();
	}

	static void run(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(40);
			world.getServer().runOnServer(server -> {
				for (Block b : Marble.ALL) {
					var drops = Block.getDrops(b.defaultBlockState(), server.overworld(), BlockPos.ZERO, null, null, new ItemStack(Items.IRON_PICKAXE));
					check(drops.size() == 1 && drops.getFirst().is(b.asItem()), "falsche Beute " + b + " " + drops);
				}
				// Jede Form muss sich ohne Ofen direkt aus rohem Marmor sägen lassen.
				var cuts = server.getRecipeManager().getRecipes().stream().filter(r -> r.value() instanceof net.minecraft.world.item.crafting.StonecutterRecipe s
					&& s.input().test(new ItemStack(Marble.RAW_MARBLE)) && r.id().identifier().getNamespace().equals("lostchapters")).count();
				check(cuts == Marble.ALL.size() - 1, "Steinsäge kennt nur " + cuts + " Formen aus rohem Marmor");
			});
			// Ausstellung: oben die Bauformen, dahinter Flächen neben den Vanilla-Steinen.
			cmd(world, "gamemode creative @a", "weather clear", "time set noon", "fill -14 99 -12 14 99 10 minecraft:grass_block", "fill -14 100 -12 14 112 10 minecraft:air");
			List<String> walls = List.of("minecraft:diorite", id(Marble.RAW_MARBLE), "minecraft:calcite", id(Marble.MARBLE), id(Marble.POLISHED_MARBLE), id(Marble.MARBLE_BRICKS), id(Marble.CRACKED_MARBLE_BRICKS), id(Marble.CHISELED_MARBLE));
			for (int i = 0; i < walls.size(); i++) cmd(world, "fill " + (-12 + i * 3) + " 100 -8 " + (-10 + i * 3) + " 103 -8 " + walls.get(i));
			List<Block> small = Marble.ALL.stream().filter(b -> !b.defaultBlockState().isCollisionShapeFullBlock(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, BlockPos.ZERO)).toList();
			for (int i = 0; i < small.size(); i++) cmd(world, "setblock " + (-9 + i * 2) + " 100 -4 " + id(small.get(i)));
			for (int x : new int[] {-11, 11}) cmd(world, "fill " + x + " 100 -5 " + x + " 102 -5 lostchapters:marble_pillar", "setblock " + x + " 103 -5 lostchapters:chiseled_marble");
			cmd(world, "setblock 11 100 -3 lostchapters:marble_pillar[axis=x]", "tp @a 0 102 3 180 8", "clear @a");
			for (Block b : Marble.ALL.subList(0, 9)) cmd(world, "give @a " + id(b));
			context.waitTicks(60);
			context.takeScreenshot("marmor-ausstellung");
			cmd(world, "tp @a -7 101.5 -3.5 180 0", "setblock -7 100 -4 minecraft:air");
			context.waitTicks(20);
			context.takeScreenshot("marmor-nah");
		}
		// Normale Welt: wie viel Marmor liegt je Chunk, verglichen mit Diorit?
		try (TestSingleplayerContext world = context.worldBuilder().setUseConsistentSettings(false).create()) {
			context.waitTicks(40);
			BlockPos[] spot = new BlockPos[1];
			world.getServer().runOnServer(server -> {
				var level = server.overworld();
				BlockPos me = level.players().getFirst().blockPosition();
				int marble = 0, diorite = 0, chunks = 0, deep = 0, bestOpen = 0;
				for (int cx = -4; cx <= 4; cx++) for (int cz = -4; cz <= 4; cz++) {
					var chunk = level.getChunk((me.getX() >> 4) + cx, (me.getZ() >> 4) + cz, ChunkStatus.FULL);
					chunks++;
					for (BlockPos p : BlockPos.betweenClosed(chunk.getPos().getMinBlockX(), -40, chunk.getPos().getMinBlockZ(), chunk.getPos().getMaxBlockX(), 130, chunk.getPos().getMaxBlockZ())) {
						var s = chunk.getBlockState(p);
						if (s.is(Blocks.DIORITE)) diorite++;
						if (!s.is(Marble.RAW_MARBLE)) continue;
						marble++;
						if (p.getY() < 0) deep++;
						// Schönste Stelle fürs Bild: Marmor an einer Höhlenwand.
						if (Math.abs(cx) == 4 || Math.abs(cz) == 4 || !level.getBlockState(p.south()).isAir()) continue;
						int open = 0;
						for (BlockPos q : BlockPos.betweenClosed(p.offset(-3, -2, 0), p.offset(3, 3, 5))) {
							var at = level.getBlockState(q);
							if (at.isAir()) open++;
							if (at.is(Marble.RAW_MARBLE)) open += 2;
						}
						if (open > bestOpen && level.getBlockState(p.south(4)).isAir() && level.getBlockState(p.south(4).above()).isAir()) {
							bestOpen = open;
							spot[0] = p.immutable();
						}
					}
				}
				System.out.println("[marmor] Chunks " + chunks + ", Marmor " + marble + ", unter 0: " + deep + ", Diorit " + diorite + ", Bild bei " + spot[0]);
				check(marble > 0 && diorite > 0, "kein Vorkommen gefunden");
			});
			if (spot[0] != null) {
				BlockPos p = spot[0];
				cmd(world, "gamemode spectator @a", "effect give @a minecraft:night_vision infinite 0 true", "tp @a " + (p.getX() + 0.5) + " " + (p.getY() - 0.5) + " " + (p.getZ() + 5.5) + " 180 0");
				context.waitTicks(100);
				context.takeScreenshot("marmor-hoehle");
			}
		}
	}
}
