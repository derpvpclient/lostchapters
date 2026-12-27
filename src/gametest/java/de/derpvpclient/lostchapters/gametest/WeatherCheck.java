package de.derpvpclient.lostchapters.gametest;

import de.derpvpclient.lostchapters.weather.Front;
import de.derpvpclient.lostchapters.weather.Fronts;
import de.derpvpclient.lostchapters.weather.Sky;
import de.derpvpclient.lostchapters.weather.WeatherBlocks;
import de.derpvpclient.lostchapters.weather.WeatherItems;
import de.derpvpclient.lostchapters.weather.block.FreshSnowBlock;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

/** Spieltests des Wetter-Updates: ./gradlew runClientGameTest -Ptest=weather-sky (oder -mobs, -items, -mill, -world). */
final class WeatherCheck {
	private WeatherCheck() {}

	private static final StringBuilder OUT = new StringBuilder();

	static void run(ClientGameTestContext context, String part) {
		switch (part) {
			case "sky" -> sky(context);
			default -> throw new IllegalArgumentException(part);
		}
	}

	static void cmd(net.minecraft.server.MinecraftServer server, String... commands) {
		StormCheck.run(server, commands);
	}

	static void check(boolean ok, String what) {
		OUT.append(ok ? "ok    " : "FEHLT ").append(what).append('\n');
		StormCheck.write("weather-result.txt", OUT);
	}

	/** Drei Gebiete nebeneinander auf der flachen Welt: Wiese mit Teich und Hügel, Wüste, Schneeland. */
	static void lands(TestSingleplayerContext world) {
		world.getServer().runOnServer(server -> {
			cmd(server, "gamerule spawn_mobs false", "gamerule advance_time false", "gamerule advance_weather false", "gamemode creative @a", "time set 2000");
			for (int i = 0; i < 3; i++) {
				int x = i * 400;
				cmd(server, "forceload add " + (x - 64) + " -64 " + (x + 63) + " 63");
				String biome = new String[] {"plains", "desert", "snowy_plains"}[i];
				for (int dx = -64; dx < 64; dx += 32) for (int dz = -64; dz < 64; dz += 32) cmd(server, "fillbiome " + (x + dx) + " -64 " + dz + " " + (x + dx + 31) + " -34 " + (dz + 31) + " " + biome);
				if (i == 1) for (int dx = -64; dx < 64; dx += 32) for (int dz = -64; dz < 64; dz += 32) cmd(server, "fill " + (x + dx) + " -62 " + dz + " " + (x + dx + 31) + " -61 " + (dz + 31) + " sand");
				String top = i == 1 ? "sand" : "grass_block";
				// Hügel hinten, Senken vorn
				for (int h = 0; h < 7; h++) cmd(server, "fill " + (x - 30 + h * 2) + " " + (-60 + h) + " " + (-50 + h * 2) + " " + (x + 14 - h * 3) + " " + (-60 + h) + " " + (-26 - h * 2) + " " + top);
				for (int n = 0; n < 9; n++) cmd(server, "fill " + (x - 9 + n * 5 % 19) + " -61 " + (-4 - n * 3) + " " + (x - 8 + n * 5 % 19) + " -61 " + (-3 - n * 3) + " air");
			}
			cmd(server, "fill 6 -61 -20 16 -61 -8 water", "fill 400 -62 -10 404 -62 -6 sandstone",
				"place feature oak -9 -60 -12", "place feature oak 3 -60 -24", "place feature birch -16 -60 -20", "place feature spruce 795 -60 -14", "place feature spruce 806 -60 -20");
		});
	}

	static void at(TestSingleplayerContext world, int land, String where) {
		world.getServer().runOnServer(server -> cmd(server, "tp @a " + land * 400 + where));
	}

	private static void force(TestSingleplayerContext world, Front front, int age) {
		world.getServer().runOnServer(server -> Fronts.force(server.overworld(), front, age));
	}

	/** Lässt das Wetter am Boden in kurzer Zeit so viel tun wie sonst in vielen Minuten. */
	private static void ground(TestSingleplayerContext world, int land, int times) {
		world.getServer().runOnServer(server -> {
			ServerLevel level = server.overworld();
			for (int i = 0; i < times; i++) for (int x = -30; x < 30; x++) for (int z = -50; z < 10; z++) if (level.getRandom().nextInt(3) == 0) level.tickPrecipitation(new BlockPos(land * 400 + x, 0, z));
		});
	}

	private static int count(ServerLevel level, int land, Block block) {
		int n = 0;
		for (BlockPos p : BlockPos.betweenClosed(land * 400 - 30, -61, -50, land * 400 + 30, -48, 10)) if (level.getBlockState(p).is(block)) n++;
		return n;
	}

	private static void sky(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(20);
			lands(world);
			context.getInput().pressKey(o -> o.keyToggleGui);
			String view = " -60 6 180 2";
			at(world, 0, view);
			context.waitTicks(40);
			context.takeScreenshot("weather-0-clear");
			// Regen und Pfützen
			force(world, Front.RAIN, 0);
			ground(world, 0, 2);
			context.waitTicks(120);
			context.takeScreenshot("weather-1-rain");
			at(world, 0, " -57 -16 200 45");
			context.waitTicks(20);
			context.takeScreenshot("weather-1-puddles");
			at(world, 0, view);
			world.getServer().runOnServer(server -> check(count(server.overworld(), 0, WeatherBlocks.PUDDLE) > 3, "Pfützen: " + count(server.overworld(), 0, WeatherBlocks.PUDDLE)));
			// Kältefront: Neuschnee, auch auf Gras, danach taut er
			force(world, Front.COLD, 0);
			ground(world, 0, 1);
			ground(world, 2, 4);
			context.waitTicks(120);
			context.takeScreenshot("weather-2-snow");
			world.getServer().runOnServer(server -> {
				ServerLevel level = server.overworld();
				check(Fronts.skyAt(level, new BlockPos(0, -60, 0)) == Sky.SNOW, "Schnee auf der Wiese");
				check(Fronts.skyAt(level, new BlockPos(400, -60, 0)) == Sky.CLOUDS, "Wüste bleibt trocken");
				int snow = count(level, 0, WeatherBlocks.FRESH_SNOW), high = 0;
				for (BlockPos p : BlockPos.betweenClosed(770, -61, -50, 830, -48, 10)) if (level.getBlockState(p).is(WeatherBlocks.FRESH_SNOW) && level.getBlockState(p).getValue(FreshSnowBlock.LAYERS) == 3) high++;
				check(snow > 500, "Neuschnee: " + snow);
				check(high > 200, "Dreifacher Schnee im Schneeland: " + high);
				cmd(server, "weatherfront clear");
			});
			context.waitTicks(5);
			world.getServer().runOnServer(server -> cmd(server, "time add 24000"));
			context.waitTicks(5);
			world.getServer().runOnServer(server -> {
				ServerLevel level = server.overworld();
				check(Fronts.isThawing(level), "Es taut am nächsten Tag");
				for (int i = 0; i < 4; i++) for (BlockPos p : BlockPos.betweenClosed(-30, -61, -50, 30, -48, 10)) if (level.getBlockState(p).is(WeatherBlocks.FRESH_SNOW)) level.getBlockState(p).randomTick(level, p, level.getRandom());
				check(count(level, 0, WeatherBlocks.FRESH_SNOW) == 0, "Neuschnee getaut");
			});
			// Morgennebel
			world.getServer().runOnServer(server -> cmd(server, "time set 70500", "weatherfront mist", "time set 71900"));
			context.waitTicks(280);
			context.takeScreenshot("weather-3-mist");
			world.getServer().runOnServer(server -> {
				check(Fronts.mistAt(server.overworld(), new BlockPos(0, -60, 0)) > 0.9F, "Nebel auf der Wiese");
				check(Fronts.mistAt(server.overworld(), new BlockPos(400, -60, 0)) == 0, "Kein Nebel in der Wüste");
			});
			at(world, 2, view);
			context.waitTicks(40);
			context.takeScreenshot("weather-4-icemist");
			at(world, 0, view);
			world.getServer().runOnServer(server -> cmd(server, "time set 77000"));
			// Hagel: grünlicher Himmel, dann Körner
			force(world, Front.STORM, 450);
			context.waitTicks(130);
			context.takeScreenshot("weather-5-hail-sky");
			world.getServer().runOnServer(server -> {
				cmd(server, "gamemode survival @a", "effect clear @a");
				server.getPlayerList().getPlayers().getFirst().setHealth(20);
			});
			context.waitTicks(400);
			context.takeScreenshot("weather-6-hail");
			context.waitTicks(500);
			world.getServer().runOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
				check(player.getHealth() < 20 && player.getHealth() >= 6, "Hagel trifft, Leben " + player.getHealth());
				int stones = player.level().getEntitiesOfClass(ItemEntity.class, new AABB(player.blockPosition()).inflate(20), e -> e.getItem().is(WeatherItems.HAILSTONE)).size();
				check(stones + player.getInventory().countItem(WeatherItems.HAILSTONE) > 3, "Hagelkörner am Boden: " + stones);
				cmd(server, "gamemode creative @a", "weatherfront clear", "weatherfront rainbow");
			});
			world.getServer().runOnServer(server -> cmd(server, "time set 81500", "tp @a 0 -58 6 -90 -14"));
			context.waitTicks(260);
			context.takeScreenshot("weather-7-rainbow");
			// Sandsturm
			at(world, 1, " -60 6 0 -2");
			world.getServer().runOnServer(server -> cmd(server, "time set 77000"));
			force(world, Front.STORM, 250);
			context.waitTicks(80);
			context.takeScreenshot("weather-8-sandwall");
			force(world, Front.STORM, 570);
			at(world, 1, view);
			context.waitTicks(200);
			context.takeScreenshot("weather-9-sandstorm");
			// Schneesturm: friert langsam, auch die Wand davor
			at(world, 2, " -60 6 0 -2");
			force(world, Front.STORM, 250);
			context.waitTicks(80);
			context.takeScreenshot("weather-10-snowwall");
			force(world, Front.STORM, 570);
			world.getServer().runOnServer(server -> cmd(server, "gamemode survival @a"));
			at(world, 2, view);
			context.waitTicks(400);
			context.takeScreenshot("weather-11-blizzard");
			world.getServer().runOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
				check(player.getTicksFrozen() > 40, "Kälte im Schneesturm: " + player.getTicksFrozen());
				check(player.level().getHeight(Heightmap.Types.MOTION_BLOCKING, 800, 0) <= player.getBlockY() + 1, "Spieler steht draußen");
			});
		}
	}
}
