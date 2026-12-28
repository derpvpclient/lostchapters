package de.derpvpclient.lostchapters.gametest;

import de.derpvpclient.lostchapters.storm.*;
import de.derpvpclient.lostchapters.storm.entity.*;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.zombie.Husk;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Spieltest "storm-god": jeder Angriff einmal gegen eine stehende Zielpuppe und einmal gegen eine, die richtig ausweicht, dann Kupfermast, Phasen und Beute. */
final class StormGodCheck {
	private StormGodCheck() {}

	private static final StringBuilder OUT = new StringBuilder();
	private static final AABB ARENA = new AABB(-40, 190, -40, 60, 260, 60);
	private static final String[] NAMES = {"blau", "gelb", "rot", "gruen", "faeuste", "ruf"};

	private static void check(String what, boolean ok) {
		OUT.append(ok ? "OK      " : "FEHLER  ").append(what).append('\n');
	}

	private static ThunderGod god(MinecraftServer server) {
		return server.overworld().getEntitiesOfClass(ThunderGod.class, ARENA).getFirst();
	}

	private static Husk husk(MinecraftServer server) {
		return server.overworld().getEntitiesOfClass(Husk.class, ARENA).getFirst();
	}

	private static void setup(MinecraftServer server, double distance, float health) {
		server.overworld().getEntitiesOfClass(Entity.class, ARENA, e -> !(e instanceof Player)).forEach(Entity::discard);
		StormCheck.run(server, "fill -14 200 -14 34 206 34 air", "summon lostchapters:thunder_god 8.5 200 16.5 {Rotation:[180f,0f],Scaled:1b}",
			"summon husk 8.5 200 " + (16.5 - distance) + " {Silent:1b,PersistenceRequired:1b,attributes:[{id:\"max_health\",base:400},{id:\"movement_speed\",base:0}],Health:400f}",
			"tp @a 17.5 204 5.5 40 12");
		god(server).setHealth(god(server).getMaxHealth() * health);
	}

	private static float attack(ClientGameTestContext context, TestSingleplayerContext world, int id, double distance, boolean dodge, float health) {
		world.getServer().runOnServer(server -> setup(server, distance, health));
		context.waitTicks(12);
		int phase = world.getServer().computeOnServer(server -> god(server).phase());
		int[] times = ThunderGod.times(id, phase);
		int last = times[times.length - 1];
		world.getServer().runOnServer(server -> {
			god(server).setTarget(husk(server));
			god(server).startAttack(server.overworld(), id, husk(server));
		});
		context.waitTicks(times[0] + 1);
		if (!dodge) context.takeScreenshot("god-" + NAMES[id] + "-1");
		context.waitTicks(times[1] - times[0] + 3);
		if (dodge) world.getServer().runOnServer(server -> {
			Husk h = husk(server);
			switch (id) {
				case ThunderGod.BLUE, ThunderGod.POUND -> { h.setNoGravity(true); h.setDeltaMovement(Vec3.ZERO); h.teleportTo(h.getX(), h.getY() + 1, h.getZ()); }
				case ThunderGod.GREEN -> StormCheck.run(server, "fill 5 200 12 12 203 12 stone_bricks");
				default -> h.teleportTo(h.getX() - 5, h.getY(), h.getZ());
			}
		});
		context.waitTicks(last - times[1] - 3 + 5);
		if (!dodge) context.takeScreenshot("god-" + NAMES[id] + "-2");
		context.waitTicks(22);
		return world.getServer().computeOnServer(server -> {
			if (dodge) OUT.append("  Ziel am Ende bei ").append(husk(server).position()).append('\n');
			return 400 - husk(server).getHealth();
		});
	}

	static void run(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(40);
			world.getServer().runOnServer(server -> StormCheck.run(server, "time set 6000", "weather clear", "gamerule spawn_mobs false", "gamerule advance_time false", "difficulty normal", "gamemode spectator @a",
				"forceload add -20 -20 40 40", "fill -14 199 -14 34 199 34 lostchapters:schist_bricks"));
			context.runOnClient(client -> client.options.guiScale().set(2));
			for (int id = 0; id < 4; id++) {
				float still = attack(context, world, id, id == ThunderGod.RED ? 9 : 7, false, 1), dodged = attack(context, world, id, id == ThunderGod.RED ? 9 : 7, true, 1);
				check("Angriff " + NAMES[id] + ": stehend " + still + ", ausgewichen " + dodged, still > 0 && dodged == 0);
			}
			float still = attack(context, world, ThunderGod.POUND, 7, false, 0.3F), dodged = attack(context, world, ThunderGod.POUND, 7, true, 0.3F);
			// Der erste Ring kommt vor dem Ausweichen, darum zählt hier nur, dass es deutlich weniger ist.
			check("Fäuste: stehend " + still + ", ab dem zweiten Schlag gesprungen " + dodged, still > dodged + 15);
			float call = attack(context, world, ThunderGod.CALL, 9, false, 0.3F);
			check("Ruf in Phase 3: " + call, call > 0);

			// Kupfermast: der Blitz geht in den Stab, der Spieler schlägt drauf, der Gott ist betäubt und verliert eine Trommel.
			world.getServer().runOnServer(server -> {
				setup(server, 9, 1);
				StormCheck.run(server, "setblock 11 200 8 copper_block", "setblock 11 201 8 lightning_rod");
			});
			context.waitTicks(12);
			world.getServer().runOnServer(server -> {
				god(server).setTarget(husk(server));
				god(server).startAttack(server.overworld(), ThunderGod.YELLOW, husk(server));
			});
			context.waitTicks(49);
			context.takeScreenshot("god-mast-1");
			world.getServer().runOnServer(server -> {
				check("Blitz geht in den Mast statt auf das Ziel", husk(server).getHealth() == 400 && god(server).isRodCharged(new BlockPos(11, 201, 8)));
				ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
				net.fabricmc.fabric.api.event.player.AttackBlockCallback.EVENT.invoker().interact(player, server.overworld(), InteractionHand.MAIN_HAND, new BlockPos(11, 201, 8), Direction.UP);
			});
			context.waitTicks(4);
			context.takeScreenshot("god-mast-2");
			context.waitTicks(26);
			context.takeScreenshot("god-betaeubt");
			world.getServer().runOnServer(server -> {
				ThunderGod god = god(server);
				int broken = 0;
				for (int i = 0; i < 4; i++) if (god.isBroken(i)) broken++;
				check("Schlag auf den Mast: betäubt " + god.isStunned() + ", zerbrochene Trommeln " + broken + ", Leben " + god.getHealth(), god.isStunned() && broken == 1 && god.getHealth() < 400);
			});
			// Phase 3: Leiste mit vier zerbrochenen Trommeln, Speichern und Laden, Tod und Beute.
			world.getServer().runOnServer(server -> god(server).setHealth(120));
			context.waitTicks(10);
			context.takeScreenshot("god-phase3");
			world.getServer().runOnServer(server -> {
				ThunderGod god = god(server);
				check("Unter einem Drittel Phase 3, alle Trommeln ab", god.phase() == 3 && god.isBroken(0) && god.isBroken(1) && god.isBroken(2) && god.isBroken(3));
				var problems = net.minecraft.util.ProblemReporter.DISCARDING;
				var out = net.minecraft.world.level.storage.TagValueOutput.createWithContext(problems, server.registryAccess());
				god.saveWithoutId(out);
				ThunderGod copy = StormEntities.THUNDER_GOD.create(server.overworld(), net.minecraft.world.entity.EntitySpawnReason.LOAD);
				copy.load(net.minecraft.world.level.storage.TagValueInput.create(problems, server.registryAccess(), out.buildResult()));
				check("Gespeichert und geladen: Phase " + copy.phase() + ", Leben " + copy.getHealth(), copy.phase() == 3 && copy.isBroken(2) && copy.getHealth() == god.getHealth());
				god.hurtServer(server.overworld(), server.overworld().damageSources().playerAttack(server.getPlayerList().getPlayers().getFirst()), 5000);
			});
			context.waitTicks(30);
			world.getServer().runOnServer(server -> {
				List<ItemStack> loot = server.overworld().getEntitiesOfClass(ItemEntity.class, ARENA).stream().map(ItemEntity::getItem).toList();
				check("Beute " + loot, loot.stream().anyMatch(s -> s.is(StormItems.THUNDER_WEDGE)) && loot.stream().anyMatch(s -> s.is(de.derpvpclient.lostchapters.dungeon.Dungeons.DRUM_RING)));
				// Herbeirufen: geladene Trommel, Blitz daneben.
				StormCheck.run(server, "fill -14 200 -14 34 206 34 air", "setblock 8 200 8 lostchapters:thunder_drum[charged=true]");
				StormWeather.bolt(server.overworld(), new Vec3(9.5, 200, 9.5));
			});
			context.waitTicks(30);
			context.takeScreenshot("god-gerufen");
			world.getServer().runOnServer(server -> check("Blitz an der geladenen Trommel ruft ihn, die Trommel ist entladen",
				server.overworld().getEntitiesOfClass(ThunderGod.class, ARENA).size() == 1 && !server.overworld().getBlockState(new BlockPos(8, 200, 8)).getValue(de.derpvpclient.lostchapters.storm.block.ThunderDrumBlock.CHARGED)));
		}
		StormCheck.write("storm-god-result.txt", OUT);
		if (OUT.indexOf("FEHLER") >= 0) throw new AssertionError(OUT);
	}
}
