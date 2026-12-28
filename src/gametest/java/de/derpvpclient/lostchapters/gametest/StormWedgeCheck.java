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

/** Spieltest "storm-wedge": Donnerkeil werfen, zurückholen, alle Verlustfälle, dazu Trommelring und Schreine. */
final class StormWedgeCheck {
	private StormWedgeCheck() {}

	private static final StringBuilder OUT = new StringBuilder();
	private static final AABB ARENA = new AABB(-40, 150, -40, 60, 260, 60);

	private static void check(String what, boolean ok) {
		OUT.append(ok ? "OK      " : "FEHLER  ").append(what).append('\n');
	}

	private static ServerPlayer player(MinecraftServer server) {
		return server.getPlayerList().getPlayers().getFirst();
	}

	private static void use(MinecraftServer server) {
		ServerPlayer p = player(server);
		p.getMainHandItem().use(server.overworld(), p, InteractionHand.MAIN_HAND);
	}

	private static List<ThrownWedge> wedges(MinecraftServer server) {
		return server.overworld().getEntitiesOfClass(ThrownWedge.class, ARENA);
	}

	private static boolean thrown(MinecraftServer server) {
		return player(server).getMainHandItem().has(ThunderWedgeItem.THROWN);
	}

	static void run(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(40);
			world.getServer().runOnServer(server -> StormCheck.run(server, "time set 6000", "weather clear", "gamerule spawn_mobs false", "gamerule advance_time false", "gamerule keep_inventory true", "gamerule immediate_respawn true", "forceload add -20 -20 40 40",
				"fill -14 199 -14 34 199 34 lostchapters:schist", "gamemode survival @a", "tp @a 5.5 200 0.5 0 0", "clear @a", "effect give @a resistance infinite 4 true", "item replace entity @a weapon.mainhand with lostchapters:thunder_wedge",
				"fill 0 200 20 10 205 20 stone"));
			context.waitTicks(20);
			context.takeScreenshot("wedge-1-hand");
			context.runOnClient(client -> client.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_FRONT));
			context.waitTicks(10);
			context.takeScreenshot("wedge-2-front");
			context.runOnClient(client -> client.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK));
			world.getServer().runOnServer(server -> {
				for (int i = 0; i < 5; i++) StormCheck.run(server, "summon husk 5.5 200 " + (4 + i * 3) + ".5 {NoAI:1b,Silent:1b,PersistenceRequired:1b}");
				use(server);
			});
			context.waitTicks(20);
			context.takeScreenshot("wedge-3-stuck");
			world.getServer().runOnServer(server -> {
				check("Geworfen: Keil steckt, Fassung bleibt im Slot, kein Schaden in der Hand", thrown(server) && wedges(server).size() == 1 && player(server).getMainHandItem().getOrDefault(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS, net.minecraft.world.item.component.ItemAttributeModifiers.EMPTY).modifiers().isEmpty());
				for (Husk h : server.overworld().getEntitiesOfClass(Husk.class, ARENA)) OUT.append("  Husk ").append(h.getHealth()).append('\n');
				check("Der Wurf trifft alle fünf in der Reihe", server.overworld().getEntitiesOfClass(Husk.class, ARENA).stream().allMatch(h -> h.getHealth() < 20));
				use(server);
			});
			context.waitTicks(3);
			context.takeScreenshot("wedge-4-recall");
			context.waitTicks(20);
			world.getServer().runOnServer(server -> {
				check("Zurückgeholt, wieder volle Waffe", !thrown(server) && wedges(server).isEmpty() && !player(server).getMainHandItem().getOrDefault(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS, net.minecraft.world.item.component.ItemAttributeModifiers.EMPTY).modifiers().isEmpty());
				check("Der Blitz trifft alle auf der Linie", server.overworld().getEntitiesOfClass(Husk.class, ARENA).stream().allMatch(h -> h.getHealth() < 10));
				// Leere: nach unten in die Tiefe werfen.
				StormCheck.run(server, "tp @a 5.5 200 0.5 0 -90");
				use(server);
				wedges(server).forEach(w -> w.setPos(5, -200, 5));
			});
			context.waitTicks(60);
			world.getServer().runOnServer(server -> check("Leere: der Keil ist wieder da (" + thrown(server) + ")", player(server).getMainHandItem().is(StormItems.THUNDER_WEDGE)));
			world.getServer().runOnServer(server -> {
				if (thrown(server)) use(server);
				StormCheck.run(server, "tp @a 5.5 200 0.5 0 0");
				use(server);
				StormCheck.run(server, "kill @a");
			});
			context.waitTicks(60);
			world.getServer().runOnServer(server -> {
				check("Tod: Waffe behalten, Keil zurück", player(server).getInventory().countItem(StormItems.THUNDER_WEDGE) == 1 && !thrown(server) && wedges(server).isEmpty());
				StormCheck.run(server, "tp @a 5.5 200 0.5 0 0");
			});
			context.waitTicks(10);
			world.getServer().runOnServer(server -> {
				use(server);
				// Neu geladene Welt: der geworfene Keil wird nie gespeichert.
				check("Der geworfene Keil wird nicht gespeichert", !StormEntities.THROWN_WEDGE.canSerialize());
				wedges(server).forEach(Entity::discard);
			});
			context.waitTicks(25);
			world.getServer().runOnServer(server -> {
				check("Nach dem Neuladen kehrt er von selbst zurück", !thrown(server));
				// Trommelring: aus acht Blöcken landen.
				server.overworld().getEntitiesOfClass(Husk.class, ARENA).forEach(Entity::discard);
				de.derpvpclient.lostchapters.dungeon.Dungeons.worn(player(server)).setItem(1, new ItemStack(de.derpvpclient.lostchapters.dungeon.Dungeons.DRUM_RING));
				StormCheck.run(server, "effect give @a resistance infinite 4 true", "summon husk 7.5 200 0.5 {NoAI:0b,Silent:1b,attributes:[{id:\"movement_speed\",base:0}]}", "tp @a 5.5 208 0.5 0 20");
			});
			context.waitTicks(20);
			context.takeScreenshot("wedge-5-ring");
			context.waitTicks(15);
			world.getServer().runOnServer(server -> {
				double x = server.overworld().getEntitiesOfClass(Husk.class, ARENA).getFirst().getX();
				check("Trommelring stößt den Gegner weg (von 7,5 nach " + String.format("%.1f", x) + ")", x > 9);
				server.overworld().getEntitiesOfClass(Husk.class, ARENA).forEach(Entity::discard);
				StormCheck.run(server, "gamemode spectator @a", "tp @a 5.5 203 -2.5 0 20");
				String[] c = {"blue", "yellow", "red", "green"};
				for (int i = 0; i < 4; i++) StormCheck.run(server, "setblock " + (i * 4) + " 200 10 lostchapters:chiseled_schist_bricks", "setblock " + (i * 4) + " 201 10 lostchapters:shrine_drum_" + c[i] + "[facing=north]", "setblock " + (i * 4) + " 202 10 lightning_rod");
				for (int i = 0; i < 4; i++) {
					BlockPos p = new BlockPos(i * 4, 201, 10);
					server.overworld().getBlockState(p).useWithoutItem(server.overworld(), player(server), new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(p), Direction.NORTH, p, false));
				}
			});
			context.waitTicks(29);
			context.takeScreenshot("wedge-6-shrines");
		}
		StormCheck.write("storm-wedge-result.txt", OUT);
		if (OUT.indexOf("FEHLER") >= 0) throw new AssertionError(OUT);
	}
}
