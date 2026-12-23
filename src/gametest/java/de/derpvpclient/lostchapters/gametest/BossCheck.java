package de.derpvpclient.lostchapters.gametest;

import de.derpvpclient.lostchapters.entity.BossMonster;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.monster.zombie.Husk;
import net.minecraft.world.phys.AABB;

/**
 * Spieltest "bosses" (oder "bosses-bog_warden" und so weiter): löst jeden Angriff der drei Bosse einmal aus, macht Bilder vom Ausholen und
 * vom Treffer und schreibt auf, ob eine stehende Zielpuppe getroffen wird und eine, die zur Seite geht, nicht.
 */
final class BossCheck {
	private BossCheck() {}

	private static final int Y = 200;
	private static final AABB ARENA = new AABB(-40, Y - 5, -40, 60, Y + 30, 60);
	/** Ticks nach Beginn: Bild vom Ausholen, Ausweichen (bei Geschossen erst, wenn sie fliegen), Bild vom Höhepunkt. */
	private record Attack(String name, int id, double distance, int windup, int dodge, int hit) {}
	private record Boss(String id, Attack... attacks) {}

	private static final Boss[] BOSSES = {
		new Boss("bog_warden", new Attack("roots", 0, 9, 11, 11, 34), new Attack("leap", 1, 9, 20, 26, 46), new Attack("moss", 2, 10, 10, 14, 18), new Attack("spores", 3, 4, 16, 16, 50)),
		new Boss("storm_warden", new Attack("wave", 0, 10, 12, 12, 26), new Attack("anchor", 1, 11, 11, 11, 20), new Attack("whirlpool", 2, 5, 14, 14, 36), new Attack("lightning", 3, 9, 20, 20, 26)),
		new Boss("crater_lord", new Attack("meteors", 0, 9, 21, 30, 44), new Attack("stomp", 1, 6, 12, 12, 24), new Attack("spit", 2, 11, 11, 14, 18), new Attack("cracks", 3, 9, 16, 16, 44), new Attack("charge", 4, 12, 16, 16, 30), new Attack("charge_wall", 4, 12, 16, 16, 38))
	};

	static void run(ClientGameTestContext context, String only) {
		StringBuilder out = new StringBuilder();
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(40);
			world.getServer().runOnServer(server -> {
				for (String c : new String[] {"time set 6000", "weather clear", "gamerule spawn_mobs false", "gamerule advance_time false", "difficulty normal", "gamemode spectator @a", "forceload add -20 -20 40 40",
					"fill -14 " + (Y - 1) + " -14 30 " + (Y - 1) + " 30 grass_block"}) run(server, c);
			});
			for (Boss boss : BOSSES) {
				if (!only.isEmpty() && !only.equals(boss.id)) continue;
				for (Attack a : boss.attacks) {
					// Erst mit stehendem Ziel und Bildern, dann mit einem, das nach dem Ausholen zur Seite geht.
					float still = once(context, world, boss, a, false);
					float dodged = once(context, world, boss, a, true);
					out.append(boss.id).append(' ').append(a.name).append(": Schaden stehend ").append(still).append(", ausgewichen ").append(dodged).append('\n');
				}
				// Letzte Phase: Leiste, Helfer und der stärkere erste Angriff.
				world.getServer().runOnServer(server -> {
					BossMonster b = server.overworld().getEntitiesOfClass(BossMonster.class, ARENA).getFirst();
					b.setHealth(b.getMaxHealth() * 0.3F);
				});
				context.waitTicks(20);
				world.getServer().runOnServer(server -> {
					BossMonster b = server.overworld().getEntitiesOfClass(BossMonster.class, ARENA).getFirst();
					b.startAttack(server.overworld(), 0, server.overworld().getEntitiesOfClass(Husk.class, ARENA).getFirst());
				});
				context.waitTicks(34);
				context.takeScreenshot("boss-" + boss.id + "-zz-phase");
			}
		}
		try {
			java.nio.file.Files.writeString(net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir().resolve("bosses-result.txt"), out);
		} catch (java.io.IOException e) {
			throw new java.io.UncheckedIOException(e);
		}
	}

	private static float once(ClientGameTestContext context, TestSingleplayerContext world, Boss boss, Attack a, boolean dodge) {
		world.getServer().runOnServer(server -> {
			run(server, "fill 4 " + Y + " 8 13 " + (Y + 3) + " 8 " + (a.name.endsWith("wall") ? "stone_bricks" : "air"));
			// Sofort weg statt /kill, sonst findet die Suche unten noch die Sterbenden.
			server.overworld().getEntitiesOfClass(net.minecraft.world.entity.Entity.class, ARENA, e -> !(e instanceof net.minecraft.world.entity.player.Player)).forEach(net.minecraft.world.entity.Entity::discard);
			run(server, "summon lostchapters:" + boss.id + " 8.5 " + Y + " 14.5 {PersistenceRequired:1b,Rotation:[180f,0f]}");
			run(server, "summon husk 8.5 " + Y + " " + (14.5 - a.distance) + " {Silent:1b,PersistenceRequired:1b,attributes:[{id:\"max_health\",base:400},{id:\"movement_speed\",base:0}],Health:400f}");
			run(server, "tp @a " + (8.5 + 8) + " " + (Y + 3) + " " + (14.5 - a.distance / 2 - 4) + " 63 14");
		});
		context.waitTicks(15);
		world.getServer().runOnServer(server -> {
			BossMonster b = server.overworld().getEntitiesOfClass(BossMonster.class, ARENA).getFirst();
			Husk husk = server.overworld().getEntitiesOfClass(Husk.class, ARENA).getFirst();
			b.setTarget(husk);
			b.startAttack(server.overworld(), a.id, husk);
		});
		context.waitTicks(dodge ? a.dodge : a.windup);
		if (!dodge) context.takeScreenshot("boss-" + boss.id + "-" + a.name + "-1");
		else world.getServer().runOnServer(server -> {
			Husk husk = server.overworld().getEntitiesOfClass(Husk.class, ARENA).getFirst();
			husk.teleportTo(husk.getX() - 9, husk.getY(), husk.getZ() - 2);
		});
		context.waitTicks(a.hit - (dodge ? a.dodge : a.windup));
		if (!dodge) context.takeScreenshot("boss-" + boss.id + "-" + a.name + "-2");
		// Kürzer als die Pause bis zum nächsten Angriff.
		context.waitTicks(Math.max(1, 56 - a.hit));
		return world.getServer().computeOnServer(server -> {
			Husk husk = server.overworld().getEntitiesOfClass(Husk.class, ARENA).stream().findFirst().orElse(null);
			return husk == null ? 400.0F : 400.0F - husk.getHealth();
		});
	}

	private static void run(MinecraftServer server, String command) {
		server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), command);
	}
}
