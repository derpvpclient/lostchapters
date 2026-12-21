package de.derpvpclient.lostchapters.gametest;

import de.derpvpclient.lostchapters.monster.Monsters;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.level.storage.loot.LootTable;

/** Monster-Varianten: Bilder, Floßspinne auf dem Wasser, Gaswolke, Beute, Errungenschaften. ./gradlew runClientGameTest -Ptest=monsters */
final class MonsterCheck {
	private MonsterCheck() {}

	private static final int Y = 100;
	private static final String[] MOBS = {"peat_skeleton", "marsh_gas_creeper", "raft_spider", "bog_body", "barnacle_zombie", "salt_skeleton", "kelp_creeper", "cliff_spider"};

	static void run(ClientGameTestContext context) {
		StringBuilder out = new StringBuilder();
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(40);
			world.getServer().runOnServer(server -> {
				for (String c : new String[] {"time set 6000", "weather clear", "difficulty normal", "gamerule spawn_mobs false", "gamerule advance_time false", "gamemode creative @a", "effect give @a invisibility infinite 0 true",
					"forceload add -8 -8 40 40"}) run(server, c);
				run(server, "fill -4 " + (Y - 1) + " -4 30 " + (Y - 1) + " 24 grass_block");
				run(server, "fill -4 " + Y + " -4 30 " + (Y + 12) + " 24 air");
				for (int i = 0; i < MOBS.length; i++) {
					run(server, "summon lostchapters:" + MOBS[i] + " " + (i * 2.2 + 0.5) + " " + Y + " 6.5 {NoAI:1b,PersistenceRequired:1b,Rotation:[180f,0f]}");
				}
				// Teich für die Floßspinne, Kriecher daneben angezündet.
				run(server, "fill -5 " + (Y - 4) + " 11 31 " + (Y - 1) + " 24 stone");
				run(server, "fill -4 " + (Y - 3) + " 12 30 " + (Y - 1) + " 23 water");
				run(server, "summon lostchapters:raft_spider 13.5 " + Y + " 18.5 {PersistenceRequired:1b,CustomName:'Test'}");
				// Untote in der Sonne, ein Schwein als Opfer für den Floßspinnen-Biss.
				for (String u : new String[] {"peat_skeleton", "salt_skeleton", "barnacle_zombie", "bog_body"})
					run(server, "summon lostchapters:" + u + " -2.5 " + Y + " -2.5 {CustomName:'Sonne',PersistenceRequired:1b}");
				run(server, "summon pig 24.5 " + Y + " 20.5 {NoAI:1b,CustomName:'Opfer'}");
				run(server, "summon lostchapters:marsh_gas_creeper 26.5 " + Y + " 8.5 {PersistenceRequired:1b,ignited:1b}");
			});
			context.waitTicks(30);
			world.getServer().runOnServer(server -> run(server, "tp @a 8 " + (Y + 1.5) + " 1 0 10"));
			context.waitTicks(30);
			context.takeScreenshot("monsters-1-row");
			world.getServer().runOnServer(server -> run(server, "tp @a 12 " + (Y + 4) + " 10 90 30"));
			context.waitTicks(80);
			context.takeScreenshot("monsters-2-pond-and-gas");
			out.append(world.getServer().computeOnServer(MonsterCheck::check));
		}
		try {
			java.nio.file.Files.writeString(net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir().resolve("monsters-result.txt"), out);
		} catch (java.io.IOException e) {
			throw new java.io.UncheckedIOException(e);
		}
		if (out.toString().contains("FEHLT") || out.toString().contains("FALSCH")) throw new AssertionError(out);
	}

	private static String check(MinecraftServer server) {
		StringBuilder out = new StringBuilder();
		var level = server.overworld();
		for (var type : new net.minecraft.world.entity.EntityType<?>[] {Monsters.PEAT_SKELETON, Monsters.MARSH_GAS_CREEPER, Monsters.RAFT_SPIDER,
			Monsters.BARNACLE_ZOMBIE, Monsters.SALT_SKELETON, Monsters.KELP_CREEPER, Monsters.CLIFF_SPIDER}) {
			var table = server.reloadableRegistries().getLootTable(type.getDefaultLootTable().orElseThrow());
			out.append("Beute ").append(BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath()).append(": ").append(table == LootTable.EMPTY ? "FEHLT" : "da").append('\n');
		}
		for (String a : new String[] {"bog_vermin", "coast_guard", "monster_hunter"}) {
			out.append("Errungenschaft ").append(a).append(": ")
				.append(server.getAdvancements().get(Identifier.fromNamespaceAndPath("lostchapters", "monster/" + a)) != null ? "da" : "FEHLT").append('\n');
		}
		for (var e : level.getAllEntities()) {
			if (e.getType() == Monsters.RAFT_SPIDER) {
				out.append("Floßspinne bei ").append(e.blockPosition().toShortString()).append(((net.minecraft.world.entity.Mob) e).isNoAi() ? " (Reihe)\n" : "\n");
				if (((net.minecraft.world.entity.Mob) e).isNoAi()) continue;
				out.append("Floßspinne y=").append(String.format("%.2f", e.getY())).append(e.getY() > Y - 0.3 ? " (auf dem Wasser)" : " FALSCH: gesunken").append(", darunter ").append(level.getBlockState(e.blockPosition().below()).getBlock().getName().getString()).append('\n');
			}
		}
		for (var e : level.getAllEntities()) {
			if ("Sonne".equals(e.getCustomName() == null ? "" : e.getCustomName().getString()))
				out.append("In der Sonne ").append(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath()).append(": ").append(e.isOnFire() ? "brennt" : "FALSCH: brennt nicht").append('\n');
		}
		var pig = level.getEntities(net.minecraft.world.entity.EntityTypes.PIG, p -> true).getFirst();
		var biter = Monsters.RAFT_SPIDER.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
		biter.setPos(pig.position());
		biter.doHurtTarget(level, pig);
		out.append("Biss der Floßspinne: ").append(pig.hasEffect(Monsters.WEBBED) ? "eingesponnen" : "FEHLT").append('\n');
		boolean cloud = false;
		for (var e : level.getAllEntities()) cloud |= e instanceof AreaEffectCloud; // Vanilla-Kriecher ohne Effekte hinterlassen keine Wolke
		out.append("Gaswolke nach Explosion: ").append(cloud ? "da" : "FEHLT").append('\n');
		return out.toString();
	}

	private static void run(MinecraftServer server, String command) {
		server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), command);
	}
}
