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
			world.getServer().runOnServer(server -> check(MeteorShowers.impactNear(server.overworld(), server.overworld().players().getFirst()), "keine Einschlagstelle"));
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
			String near = (at[0].getX() + 5) + " " + (at[0].getY() + 2) + " " + (at[0].getZ() + 4);
			cmd(world, "gamemode spectator @a", "tp @a " + near + " facing " + at[0].getX() + " " + at[0].getY() + " " + at[0].getZ());
			context.waitTicks(30);
			context.takeScreenshot("meteor-heiss");
			world.getServer().runOnServer(server -> {
				var level = server.overworld();
				var state = level.getBlockState(at[0]);
				check(state.getValue(MeteoriteBlock.HOT), "nicht heiß");
				for (BlockPos p : BlockPos.betweenClosed(at[0].offset(-3, -3, -3), at[0].offset(3, 3, 3)))
					if (level.getBlockState(p).is(Meteors.METEORITE)) level.getBlockState(p).tick(level, p.immutable(), level.getRandom());
				check(!level.getBlockState(at[0]).getValue(MeteoriteBlock.HOT), "nicht abgekühlt");
				var drops = net.minecraft.world.level.block.Block.getDrops(level.getBlockState(at[0]), level, at[0], null, null, new ItemStack(net.minecraft.world.item.Items.IRON_PICKAXE));
				System.out.println("[meteor] Beute " + drops);
				check(drops.size() == 1 && drops.getFirst().is(Meteors.STAR_SHARD), "falsche Beute " + drops);
			});
			cmd(world, "setblock " + (at[0].getX() + 2) + " " + (at[0].getY() + 1) + " " + (at[0].getZ() + 1) + " lostchapters:star_lamp", "time set noon");
			context.waitTicks(30);
			context.takeScreenshot("meteor-kalt");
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
