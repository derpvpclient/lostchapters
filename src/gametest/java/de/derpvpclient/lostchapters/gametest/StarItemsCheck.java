package de.derpvpclient.lostchapters.gametest;

import de.derpvpclient.lostchapters.meteor.MeteorItems;
import de.derpvpclient.lostchapters.meteor.MeteorShowers;
import de.derpvpclient.lostchapters.meteor.Meteors;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Prüft Sternenpfeil, Sternenkompass und leuchtende Verzierung: ./gradlew runClientGameTest -Ptest=sterne */
final class StarItemsCheck {
	private StarItemsCheck() {}

	private static void cmd(TestSingleplayerContext world, String... commands) {
		world.getServer().runOnServer(server -> {
			for (String c : commands) server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), c);
		});
	}

	private static void check(boolean ok, String what) {
		if (!ok) throw new AssertionError(what);
	}

	static void run(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(40);
			cmd(world, "gamemode creative @a", "weather clear", "time set midnight", "kill @e[type=!player]", "gamerule spawn_mobs false",
				"execute as @a at @s run fill ~-4 ~ ~9 ~4 ~4 ~9 lostchapters:meteorite_bricks",
				"execute as @a at @s run summon armor_stand ~-1.5 ~ ~4 {Rotation:[180f,0f],equipment:{head:{id:\"netherite_helmet\",components:{trim:{material:\"lostchapters:star\",pattern:\"silence\"}}},chest:{id:\"netherite_chestplate\",components:{trim:{material:\"lostchapters:star\",pattern:\"silence\"}}},legs:{id:\"netherite_leggings\",components:{trim:{material:\"lostchapters:star\",pattern:\"silence\"}}},feet:{id:\"netherite_boots\",components:{trim:{material:\"lostchapters:star\",pattern:\"silence\"}}}}}",
				"execute as @a at @s run summon armor_stand ~0 ~ ~4 {Rotation:[180f,0f],equipment:{head:{id:\"netherite_helmet\",components:{trim:{material:\"amethyst\",pattern:\"silence\"}}},chest:{id:\"netherite_chestplate\",components:{trim:{material:\"amethyst\",pattern:\"silence\"}}},legs:{id:\"netherite_leggings\",components:{trim:{material:\"amethyst\",pattern:\"silence\"}}},feet:{id:\"netherite_boots\",components:{trim:{material:\"amethyst\",pattern:\"silence\"}}}}}",
				"execute as @a at @s run summon armor_stand ~1.5 ~ ~4 {Rotation:[180f,0f],equipment:{head:{id:\"netherite_helmet\",components:{trim:{material:\"lostchapters:purple_star\",pattern:\"silence\"}}},chest:{id:\"netherite_chestplate\",components:{trim:{material:\"lostchapters:purple_star\",pattern:\"silence\"}}},legs:{id:\"netherite_leggings\",components:{trim:{material:\"lostchapters:purple_star\",pattern:\"silence\"}}},feet:{id:\"netherite_boots\",components:{trim:{material:\"lostchapters:purple_star\",pattern:\"silence\"}}}}}",
				"tp @a ~ ~ ~ 0 8");
			cmd(world, "execute as @a at @s run tp @s ~ ~ ~ 0 8", "clear @a");
			context.waitTicks(40);
			context.takeScreenshot("stern-ruestung");

			// Pfeil: an die Wand schießen, dort muss es hell werden und später wieder dunkel.
			BlockPos[] glow = new BlockPos[1];
			world.getServer().runOnServer(server -> {
				var p = server.getPlayerList().getPlayers().getFirst();
				var level = p.level();
				ItemStack stack = new ItemStack(MeteorItems.STAR_ARROW);
				AbstractArrow arrow = ((net.minecraft.world.item.ArrowItem) MeteorItems.STAR_ARROW).createArrow(level, stack, p, null);
				arrow.setPos(p.getX() + 3, p.getY() + 2, p.getZ() - 14);
				arrow.shoot(0, 0.12, 1, 1.6F, 0);
				level.addFreshEntity(arrow);
			});
			context.waitTicks(9);
			context.takeScreenshot("stern-pfeil-flug");
			context.waitTicks(25);
			world.getServer().runOnServer(server -> {
				var level = server.overworld();
				BlockPos me = level.players().getFirst().blockPosition();
				for (BlockPos p : BlockPos.betweenClosed(me.offset(-10, -3, -20), me.offset(10, 8, 20))) if (level.getBlockState(p).is(MeteorItems.STAR_GLOW)) glow[0] = p.immutable();
				check(glow[0] != null, "kein Licht am Pfeil");
				check(level.getMaxLocalRawBrightness(glow[0]) >= 14, "Pfeil leuchtet nicht");
			});
			context.takeScreenshot("stern-pfeil-licht");

			// Kompass: erst ohne Ziel, dann mit Einschlag, dann ausgeräumt.
			cmd(world, "give @a lostchapters:star_compass", "give @a lostchapters:star_arrow 8");
			context.waitTicks(25);
			world.getServer().runOnServer(server -> {
				var p = server.getPlayerList().getPlayers().getFirst();
				var t = p.getInventory().getItem(0).get(DataComponents.LODESTONE_TRACKER);
				check(t != null && t.target().isEmpty(), "Kompass zeigt ohne Einschlag wohin: " + t);
				check(MeteorShowers.impactNear(p.level(), p, true), "keine Einschlagstelle");
			});
			context.waitTicks(110);
			BlockPos[] core = new BlockPos[1];
			world.getServer().runOnServer(server -> {
				var p = server.getPlayerList().getPlayers().getFirst();
				var t = p.getInventory().getItem(0).get(DataComponents.LODESTONE_TRACKER);
				check(t.target().isPresent(), "Kompass findet den Einschlag nicht");
				core[0] = t.target().get().pos();
				check(p.level().getBlockState(core[0]).is(Meteors.PURPLE_STAR_METEORITE), "Kompass zeigt nicht auf den Kern");
				Vec3 to = Vec3.atCenterOf(core[0]);
				p.connection.teleport(p.getX(), p.getY(), p.getZ(), (float) Math.toDegrees(Math.atan2(-(to.x - p.getX()), to.z - p.getZ())), 0);
			});
			context.waitTicks(60);
			context.takeScreenshot("stern-kompass");
			world.getServer().runOnServer(server -> {
				var level = server.overworld();
				for (BlockPos p : BlockPos.betweenClosed(core[0].offset(-3, -3, -3), core[0].offset(3, 3, 3))) level.setBlockAndUpdate(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
				var p = level.players().getFirst();
				p.connection.teleport(core[0].getX() + 10.5, p.getY(), core[0].getZ() + 0.5, 90, 0);
			});
			context.waitTicks(45);
			world.getServer().runOnServer(server -> {
				var level = server.overworld();
				var t = level.players().getFirst().getInventory().getItem(0).get(DataComponents.LODESTONE_TRACKER);
				check(t.target().isEmpty(), "Kompass merkt nicht, dass der Brocken weg ist");
				level.getBlockState(glow[0]).tick(level, glow[0], level.getRandom());
				check(level.getBlockState(glow[0]).isAir(), "Licht bleibt an");
				System.out.println("[sterne] alles in Ordnung");
			});
		}
	}
}
