package de.derpvpclient.lostchapters.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;

/**
 * Teil von "wreckcrab": Porträts des Wrackkrebses, dann Sturmanker und Magmahammer in der Hand, im Inventar und beim Rechtsklick.
 * Zum Schluss fallen beide Bosse durch den Spieler, ihre Beute steht in weapons-result.txt.
 */
final class WeaponCheck {
	private WeaponCheck() {}

	private static final int Y = 200;
	private static final AABB ARENA = new AABB(-30, Y - 5, -30, 40, Y + 20, 40);

	static void run(ClientGameTestContext context) {
		StringBuilder out = new StringBuilder();
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(40);
			world.getServer().runOnServer(server -> run(server, "time set 6000", "weather clear", "gamerule spawn_mobs false", "gamerule advance_time false", "difficulty normal",
				"gamemode spectator @a", "forceload add -20 -20 40 40", "fill -20 " + (Y - 1) + " -20 30 " + (Y - 1) + " 30 lostchapters:tidal_mud",
				"summon lostchapters:storm_warden 6.5 " + Y + " 6.5 {NoAI:1b,PersistenceRequired:1b,Rotation:[180f,0f]}"));
			context.getInput().pressKey(o -> o.keyToggleGui);
			portrait(context, world, "1-front", "6.5 " + (Y + 1.2) + " -3.5 0 2");
			portrait(context, world, "2-corner", "-0.5 " + (Y + 2) + " -1.5 -41 5");
			portrait(context, world, "3-side", "16.5 " + (Y + 1.5) + " 7 90 2");
			portrait(context, world, "4-back", "12.5 " + (Y + 3) + " 14.5 143 10");
			world.getServer().runOnServer(server -> {
				clear(server);
				run(server, "summon lostchapters:crater_lord 6.5 " + Y + " 6.5 {NoAI:1b,PersistenceRequired:1b,Rotation:[180f,0f]}");
			});
			portrait(context, world, "5-craterlord", "6.5 " + (Y + 1.2) + " -3.5 0 2");

			// In seiner Heimat: die Halle von Rungholt am Abend.
			world.getServer().runOnServer(server -> {
				clear(server);
				run(server, "time set 12600", "place template lostchapters:rungholt -9 " + (Y - 3) + " -9", "summon lostchapters:storm_warden 6.5 " + Y + " 8.5 {NoAI:1b,PersistenceRequired:1b,Rotation:[165f,0f]}");
			});
			portrait(context, world, "6-rungholt", "3.5 " + (Y + 1.5) + " 0.5 -22 0");
			world.getServer().runOnServer(server -> {
				for (int i = 0; i < 16; i++) run(server, "fill -20 " + (Y - 4 + i) + " -20 30 " + (Y - 4 + i) + " 30 " + (i == 3 ? "lostchapters:tidal_mud" : "air"));
				run(server, "time set 6000");
			});
			context.getInput().pressKey(o -> o.keyToggleGui);

			for (String weapon : new String[] {"storm_anchor", "magma_hammer"}) {
				world.getServer().runOnServer(server -> {
					clear(server);
					run(server, "gamemode survival @a", "effect give @a resistance infinite 4 true", "clear @a", "tp @a 6.5 " + Y + " 6.5 0 0", "item replace entity @a weapon.mainhand with lostchapters:" + weapon);
				});
				context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
				context.waitTicks(30);
				context.takeScreenshot("weapon-" + weapon + "-1-front");
				context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));
				context.waitTicks(10);
				context.takeScreenshot("weapon-" + weapon + "-2-hand");
				context.getInput().pressKey(o -> o.keyInventory);
				context.waitTicks(10);
				double[] pos = context.computeOnClient(c -> {
					double scale = c.getWindow().getGuiScale();
					return new double[] {((c.getWindow().getGuiScaledWidth() - 176) / 2 + 16) * scale, ((c.getWindow().getGuiScaledHeight() - 166) / 2 + 150) * scale};
				});
				context.getInput().setCursorPos(pos[0], pos[1]);
				context.waitTicks(5);
				context.takeScreenshot("weapon-" + weapon + "-3-inventory");
				context.runOnClient(client -> client.gui.setScreen(null));
				world.getServer().runOnServer(server -> {
					for (String p : new String[] {"10.5 %d 9.5", "2.5 %d 9.5", "6.5 %d 11.5"}) run(server, "summon husk " + p.formatted(Y) + " {Silent:1b,PersistenceRequired:1b,attributes:[{id:\"movement_speed\",base:0}]}");
				});
				context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_BACK));
				context.waitTicks(10);
				context.getInput().pressKey(o -> o.keyUse);
				for (int i = 0; i < 5; i++) {
					context.waitTicks(i == 0 ? 3 : 8);
					context.takeScreenshot("weapon-" + weapon + "-4-use-" + i);
				}
				String husks = world.getServer().computeOnServer(server ->
					server.overworld().getEntitiesOfClass(net.minecraft.world.entity.monster.zombie.Husk.class, ARENA).stream().map(h -> String.valueOf(h.getHealth())).toList().toString());
				out.append(weapon).append(": Husks danach ").append(husks).append('\n');
			}
			for (String boss : new String[] {"storm_warden", "crater_lord"}) {
				world.getServer().runOnServer(server -> {
					clear(server);
					run(server, "clear @a", "tp @a -10.5 " + Y + " -10.5", "summon lostchapters:" + boss + " 12.5 " + Y + " 12.5 {PersistenceRequired:1b}",
						"damage @e[type=lostchapters:" + boss + ",limit=1] 5000 minecraft:player_attack by @p");
				});
				context.waitTicks(40);
				String loot = world.getServer().computeOnServer(server ->
					server.overworld().getEntitiesOfClass(ItemEntity.class, ARENA).stream().map(e -> e.getItem().toString()).toList().toString());
				out.append(boss).append(" lässt fallen: ").append(loot).append('\n');
			}
		}
		try {
			java.nio.file.Files.writeString(net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir().resolve("weapons-result.txt"), out);
		} catch (java.io.IOException e) {
			throw new java.io.UncheckedIOException(e);
		}
	}

	private static void portrait(ClientGameTestContext context, TestSingleplayerContext world, String name, String at) {
		world.getServer().runOnServer(server -> run(server, "tp @a " + at));
		context.waitTicks(25);
		context.takeScreenshot("wreckcrab-" + name);
	}

	private static void clear(MinecraftServer server) {
		server.overworld().getEntitiesOfClass(net.minecraft.world.entity.Entity.class, ARENA, e -> !(e instanceof net.minecraft.world.entity.player.Player)).forEach(net.minecraft.world.entity.Entity::discard);
	}

	private static void run(MinecraftServer server, String... commands) {
		for (String c : commands) server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), c);
	}
}
