package de.derpvpclient.lostchapters.gametest;

import de.derpvpclient.lostchapters.dungeon.Dungeons;
import de.derpvpclient.lostchapters.meteor.MeteorShowers;
import de.derpvpclient.lostchapters.meteor.MeteoriteBlock;
import de.derpvpclient.lostchapters.meteor.Meteors;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;

/** Prüft unendliches Essen und Meteorschauer im Spiel und macht Bilder: ./gradlew runClientGameTest -Ptest=meteor */
final class MeteorCheck {
	private MeteorCheck() {}

	private static void cmd(TestSingleplayerContext world, String... commands) {
		world.getServer().runOnServer(server -> {
			for (String c : commands) server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), c);
		});
	}

	private static void check(boolean ok, String what) {
		if (!ok) throw new AssertionError(what);
	}

	private static BlockPos findMeteorite(MinecraftServer server) {
		var level = server.overworld();
		BlockPos me = level.players().getFirst().blockPosition();
		for (BlockPos p : BlockPos.betweenClosed(me.offset(-60, -5, -60), me.offset(60, 5, 60))) if (level.getBlockState(p).is(Meteors.METEORITE)) return p.immutable();
		return null;
	}

	static void run(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(40);
			// Essen: Hunger muss steigen, das Item bleibt, danach ist es gesperrt.
			cmd(world, "gamemode survival @a", "clear @a", "give @a lostchapters:endless_steak", "time set noon");
			for (int i = 0; i < 2; i++) {
				var food = i == 0 ? Dungeons.ENDLESS_STEAK : Dungeons.ENDLESS_GOLDEN_CARROT;
				world.getServer().runOnServer(server -> {
					var p = server.getPlayerList().getPlayers().getFirst();
					p.getInventory().setItem(0, new ItemStack(food));
					p.getInventory().setSelectedSlot(0);
					p.getFoodData().setFoodLevel(4);
				});
				context.waitTicks(5);
				context.getInput().holdKeyFor(o -> o.keyUse, 40);
				context.waitTicks(5);
				world.getServer().runOnServer(server -> {
					var p = server.getPlayerList().getPlayers().getFirst();
					ItemStack held = p.getMainHandItem();
					check(held.is(food) && held.getCount() == 1, "Essen verbraucht: " + held);
					check(p.getFoodData().getFoodLevel() >= 10, "nicht satt: " + p.getFoodData().getFoodLevel());
					check(p.getFoodData().getFoodLevel() <= 12, "Pause wirkt nicht: " + p.getFoodData().getFoodLevel());
					check(p.getCooldowns().isOnCooldown(held), "keine Pause");
					System.out.println("[meteor] " + held + " Hunger jetzt " + p.getFoodData().getFoodLevel());
				});
			}
			// Schauer: Himmel voller Sternschnuppen.
			cmd(world, "gamemode creative @a", "weather clear", "time set midnight", "meteorshower", "clear @a", "tp @a ~ ~ ~ 135 -45");
			context.runOnClient(c -> {
				c.options.renderDistance().set(12);
				c.options.simulationDistance().set(12);
			});
			context.waitTicks(200);
			int max = 0;
			for (int i = 0; i < 8; i++) {
				context.waitTicks(23);
				context.takeScreenshot("meteor-himmel-" + i);
				int n = context.computeOnClient(c -> { int k = 0; for (var e : c.level.entitiesForRendering()) if (e.getType() == Meteors.METEOR) k++; return k; });
				max = Math.max(max, n);
			}
			System.out.println("[meteor] Sternschnuppen gleichzeitig: " + max);
			check(max > 0, "keine Sternschnuppe beim Spieler");
			// Durchs Fernrohr schauen bringt die Errungenschaft.
			cmd(world, "item replace entity @a weapon.mainhand with minecraft:spyglass");
			context.waitTicks(5);
			context.getInput().holdKeyFor(o -> o.keyUse, 50);
			world.getServer().runOnServer(server -> {
				var wish = server.getAdvancements().get(de.derpvpclient.lostchapters.Ids.of("make_a_wish"));
				check(wish != null && server.overworld().players().getFirst().getAdvancements().getOrStartProgress(wish).isDone(), "Errungenschaft fehlt");
			});
			// Einschlag: anfliegen lassen, dann ansehen und abbauen.
			world.getServer().runOnServer(server -> check(MeteorShowers.impactNear(server.overworld(), server.overworld().players().getFirst(), false), "keine Einschlagstelle"));
			context.waitTicks(5);
			BlockPos[] at = new BlockPos[1];
			world.getServer().runOnServer(server -> {
				var level = server.overworld();
				for (var e : level.getAllEntities()) if (e instanceof de.derpvpclient.lostchapters.meteor.Meteor m && m.isFalling()) at[0] = BlockPos.containing(m.position().add(m.getDeltaMovement().scale(80 - m.tickCount)));
			});
			check(at[0] != null, "kein fallender Meteorit");
			cmd(world, "execute as @a at @s run tp @s ~ ~ ~ facing " + at[0].getX() + " " + (at[0].getY() + 20) + " " + at[0].getZ());
			context.waitTicks(58);
			context.takeScreenshot("meteor-anflug");
			context.waitTicks(60);
			world.getServer().runOnServer(server -> at[0] = findMeteorite(server));
			check(at[0] != null, "kein Meteorit am Boden");
			String near = (at[0].getX() + 8) + " " + (at[0].getY() + 7) + " " + (at[0].getZ() + 8);
			cmd(world, "gamemode spectator @a", "tp @a " + near + " facing " + at[0].getX() + " " + (at[0].getY() + 1) + " " + at[0].getZ());
			context.waitTicks(30);
			context.takeScreenshot("meteor-heiss");
			world.getServer().runOnServer(server -> {
				var level = server.overworld();
				var state = level.getBlockState(at[0]);
				check(state.getValue(MeteoriteBlock.HOT), "nicht heiß");
				int hot = 0, iron = 0, star = 0, burnt = 0;
				for (BlockPos p : BlockPos.betweenClosed(at[0].offset(-8, -8, -8), at[0].offset(8, 8, 8))) {
					var s = level.getBlockState(p);
					if (s.is(Meteors.METEORITE)) hot++;
					if (s.is(Meteors.IRON_METEORITE)) iron++;
					if (s.is(Meteors.STAR_METEORITE)) star++;
					if (s.is(Meteors.SCORCHED_EARTH)) burnt++;
				}
				System.out.println("[meteor] Brocken: Kruste " + hot + ", Eisen " + iron + ", Sterne " + star + ", verbrannte Erde " + burnt);
				check(iron == 5 && star == 2 && hot > 25 && burnt > 15, "Brocken unvollständig");
				for (BlockPos p : BlockPos.betweenClosed(at[0].offset(-5, -5, -5), at[0].offset(5, 5, 5)))
					if (level.getBlockState(p).is(Meteors.METEORITE)) level.getBlockState(p).tick(level, p.immutable(), level.getRandom());
				var after = level.getBlockState(at[0]);
				check(!after.is(Meteors.METEORITE) || !after.getValue(MeteoriteBlock.HOT), "nicht abgekühlt");
				var tool = new ItemStack(net.minecraft.world.item.Items.IRON_PICKAXE);
				var shards = net.minecraft.world.level.block.Block.getDrops(Meteors.STAR_METEORITE.defaultBlockState(), level, at[0], null, null, tool);
				var raw = net.minecraft.world.level.block.Block.getDrops(Meteors.IRON_METEORITE.defaultBlockState(), level, at[0], null, null, tool);
				System.out.println("[meteor] Beute " + shards + " " + raw);
				check(shards.size() == 1 && shards.getFirst().is(Meteors.STAR_SHARD), "falsche Beute " + shards);
				check(raw.size() == 1 && raw.getFirst().is(net.minecraft.world.item.Items.RAW_IRON), "falsche Beute " + raw);
			});
			cmd(world, "setblock " + (at[0].getX() + 5) + " " + (at[0].getY() + 4) + " " + (at[0].getZ() + 1) + " lostchapters:star_lamp", "time set noon");
			context.waitTicks(30);
			context.takeScreenshot("meteor-kalt");
			// Aufgeschnitten: vorderes Viertel weg, damit man das Innere sieht. Danach die Items in der Leiste.
			world.getServer().runOnServer(server -> {
				var level = server.overworld();
				BlockPos core = null;
				for (BlockPos p : BlockPos.betweenClosed(at[0].offset(-5, -5, -5), at[0].offset(5, 5, 5)))
					if (level.getBlockState(p).is(Meteors.STAR_METEORITE) && java.util.stream.Stream.of(net.minecraft.core.Direction.values()).filter(d -> level.getBlockState(p.relative(d)).is(Meteors.IRON_METEORITE)).count() >= 5) core = p.immutable();
				check(core != null, "kein Kern");
				for (BlockPos p : BlockPos.betweenClosed(core.offset(0, 0, 0), core.offset(3, 3, 3))) if (!p.equals(core)) level.setBlockAndUpdate(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
			});
			cmd(world, "gamemode creative @a", "clear @a", "give @a lostchapters:endless_steak", "give @a lostchapters:endless_golden_carrot", "give @a lostchapters:star_shard",
				"give @a lostchapters:meteorite", "give @a lostchapters:iron_meteorite", "give @a lostchapters:star_meteorite", "give @a lostchapters:scorched_earth", "give @a lostchapters:star_lamp");
			context.waitTicks(10);
			context.takeScreenshot("meteor-innen");
			// Der lila Meteor, über den Befehl gerufen.
			cmd(world, "gamemode spectator @a", "time set midnight", "execute as @a at @s run tp @s ~ ~12 ~ 0 20", "execute as @a at @s run meteorshower purple");
			context.waitTicks(3);
			BlockPos[] purple = new BlockPos[1];
			world.getServer().runOnServer(server -> {
				for (var e : server.overworld().getAllEntities()) if (e instanceof de.derpvpclient.lostchapters.meteor.Meteor m && m.isFalling() && m.isPurple()) purple[0] = BlockPos.containing(m.position().add(m.getDeltaMovement().scale(80 - m.tickCount)));
			});
			check(purple[0] != null, "kein lila Meteor");
			cmd(world, "tp @a " + (purple[0].getX() + 9) + " " + (purple[0].getY() + 7) + " " + (purple[0].getZ() + 9) + " facing " + purple[0].getX() + " " + (purple[0].getY() + 12) + " " + purple[0].getZ());
			context.waitTicks(66);
			context.takeScreenshot("lila-anflug");
			context.waitTicks(20);
			cmd(world, "tp @a " + (purple[0].getX() + 8) + " " + (purple[0].getY() + 6) + " " + (purple[0].getZ() + 8) + " facing " + purple[0].getX() + " " + purple[0].getY() + " " + purple[0].getZ());
			context.waitTicks(40);
			context.takeScreenshot("lila-heiss");
			world.getServer().runOnServer(server -> {
				var level = server.overworld();
				int rock = 0, star = 0;
				for (BlockPos p : BlockPos.betweenClosed(purple[0].offset(-6, -6, -6), purple[0].offset(6, 6, 6))) {
					var s = level.getBlockState(p);
					if (s.is(Meteors.PURPLE_STAR_METEORITE)) star++;
					if (s.is(Meteors.PURPLE_METEORITE)) {
						rock++;
						s.tick(level, p.immutable(), level.getRandom());
					}
				}
				check(rock > 25 && star == 2, "lila Brocken unvollständig: " + rock + " " + star);
				var drops = net.minecraft.world.level.block.Block.getDrops(Meteors.PURPLE_STAR_METEORITE.defaultBlockState(), level, purple[0], null, null, new ItemStack(net.minecraft.world.item.Items.IRON_PICKAXE));
				System.out.println("[meteor] lila Beute " + drops);
				check(drops.size() == 1 && drops.getFirst().is(Meteors.PURPLE_STAR_SHARD), "falsche Beute " + drops);
			});
			cmd(world, "gamemode creative @a", "clear @a", "give @a lostchapters:purple_star_shard", "give @a lostchapters:purple_star_lamp", "give @a lostchapters:purple_star_meteorite", "give @a lostchapters:purple_meteorite",
				"setblock " + (purple[0].getX() + 5) + " " + (purple[0].getY() + 1) + " " + (purple[0].getZ() + 1) + " lostchapters:purple_star_lamp", "time set noon");
			context.waitTicks(40);
			context.takeScreenshot("lila-kalt");
			// Ein kleiner Raum aus allen Bau- und Dekoblöcken, bei Nacht. Links normal, rechts lila.
			BlockPos room = purple[0].offset(30, 0, 30);
			world.getServer().runOnServer(server -> {
				var level = server.overworld();
				int y = level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, room).getY();
				var air = net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
				for (int side = 0; side < 2; side++) {
					var c = de.derpvpclient.lostchapters.meteor.MeteorBlocks.ALL.get(side);
					int x0 = room.getX() + side * 8;
					for (int x = 0; x < 8; x++) {
						for (int z = 0; z < 8; z++) {
							level.setBlockAndUpdate(new BlockPos(x0 + x, y - 1, room.getZ() + z), (x + z) % 2 == 0 ? c.tile.defaultBlockState() : c.polished.defaultBlockState());
							for (int h = 0; h < 6; h++) level.setBlockAndUpdate(new BlockPos(x0 + x, y + h, room.getZ() + z), air);
						}
						for (int h = 0; h < 5; h++) {
							var wall = h == 4 ? c.chiseled : h > 0 && x > 1 && x < 4 ? c.sky : h > 0 && x > 4 && x < 7 ? c.glass : c.bricks;
							level.setBlockAndUpdate(new BlockPos(x0 + x, y + h, room.getZ()), wall.defaultBlockState());
						}
						level.setBlockAndUpdate(new BlockPos(x0 + x, y + 4, room.getZ() + 1), c.slab.defaultBlockState().setValue(net.minecraft.world.level.block.SlabBlock.TYPE, net.minecraft.world.level.block.state.properties.SlabType.DOUBLE));
						if (x % 3 == 1) level.setBlockAndUpdate(new BlockPos(x0 + x, y + 3, room.getZ() + 1), c.hangingStar.defaultBlockState());
					}
					for (int z = 5; z < 8; z++) level.setBlockAndUpdate(new BlockPos(x0 + (side == 0 ? 0 : 7), y, room.getZ() + z), c.wall.defaultBlockState());
					level.setBlockAndUpdate(new BlockPos(x0 + 2, y, room.getZ() + 1), c.stairs.defaultBlockState());
					level.setBlockAndUpdate(new BlockPos(x0 + 5, y, room.getZ() + 1), c.slab.defaultBlockState());
					for (int i = 0; i < 3; i++) {
						BlockPos p = new BlockPos(x0 + 2 + i * 2, y - 1, room.getZ() + 4);
						var pig = new net.minecraft.world.entity.animal.pig.Pig(net.minecraft.world.entity.EntityTypes.PIG, level);
						if (i == 1) {
							pig.setNoAi(true);
							pig.snapTo(p.getX() + 0.5, y + 0.2, p.getZ() + 0.5, 0, 0);
							level.addFreshEntity(pig);
						}
						level.getBlockState(p).getBlock().stepOn(level, p, level.getBlockState(p), pig);
						check(level.getBlockState(p).getValue(de.derpvpclient.lostchapters.meteor.StarTileBlock.LIT), "Fliese leuchtet nicht");
					}
				}
				for (var command : new String[] {"clear @a", "gamemode spectator @a", "time set midnight", "tp @a " + (room.getX() + 8) + " " + (y + 3) + " " + (room.getZ() + 12) + " 180 12"})
					server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), command);
			});
			context.waitTicks(20);
			context.takeScreenshot("sternenraum");
			context.waitTicks(100);
			world.getServer().runOnServer(server -> {
				var level = server.overworld();
				int lit = 0;
				for (BlockPos p : BlockPos.betweenClosed(room.offset(-1, -8, -1), room.offset(17, 8, 9))) {
					var s = level.getBlockState(p);
					if (s.getBlock() instanceof de.derpvpclient.lostchapters.meteor.StarTileBlock && s.getValue(de.derpvpclient.lostchapters.meteor.StarTileBlock.LIT)) lit++;
				}
				System.out.println("[meteor] Fliesen noch an: " + lit);
				check(lit <= 2, "Fliesen gehen nicht aus: " + lit);
			});
			// Neben Gebautem schlägt nichts ein: überall Bretter, also keine freie Stelle.
			world.getServer().runOnServer(server -> {
				var level = server.overworld();
				var p = level.players().getFirst();
				check(MeteorShowers.impactNear(level, p), "ohne Bretter muss es gehen");
				BlockPos me = p.blockPosition();
				for (int x = -70; x <= 70; x += 7) for (int z = -70; z <= 70; z += 7)
					level.setBlockAndUpdate(level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, me.offset(x, 0, z)), net.minecraft.world.level.block.Blocks.OAK_PLANKS.defaultBlockState());
				for (int i = 0; i < 20; i++) check(!MeteorShowers.impactNear(level, p), "Einschlag neben Gebautem");
				System.out.println("[meteor] Bauwerke geschont");
			});
		}
	}
}
