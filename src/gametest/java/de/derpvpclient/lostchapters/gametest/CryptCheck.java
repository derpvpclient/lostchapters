package de.derpvpclient.lostchapters.gametest;

import de.derpvpclient.lostchapters.dungeon.Crypt;
import de.derpvpclient.lostchapters.dungeon.CryptKnight;
import java.nio.file.Files;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;

/**
 * Rittergruft: -Ptest=cryptbuild baut die Vorlage, -Ptest=crypt setzt sie ein, weckt den Ritter, beobachtet den Kampf
 * und sucht eine echt generierte Gruft. Ergebnis in crypt-result.txt.
 */
final class CryptCheck {
	private CryptCheck() {}

	static void build(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(40);
			world.getServer().runOnServer(server -> {
				run(server, "gamerule spawn_mobs false");
				run(server, "forceload add 0 0 40 60");
			});
			context.waitTicks(40);
			world.getServer().runOnServer(server -> CryptStructure.build(server, new BlockPos(0, -40, 0)));
			context.waitTicks(20);
		}
	}

	static void run(ClientGameTestContext context) {
		StringBuilder out = new StringBuilder();
		try (TestSingleplayerContext world = context.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> s.setSeed("lostchapters")).create()) {
			context.waitTicks(40);
			world.getServer().runOnServer(server -> {
				for (String c : new String[] {"gamerule spawn_mobs false", "gamerule advance_time false", "time set 18000", "forceload add 96 -4 124 44",
					"fill 98 -31 -2 122 -19 42 stone", "place template lostchapters:knight_crypt 100 -30 0", "effect give @a night_vision infinite 0 true",
					"gamemode creative @a", "tp @a 110.5 -29 17.5 0 5"}) run(server, c);
			});
			context.waitTicks(60);
			CryptKnight[] k = new CryptKnight[1];
			world.getServer().runOnServer(server -> {
				var list = server.overworld().getEntitiesOfClass(CryptKnight.class, new AABB(98, -40, -2, 124, -10, 44));
				out.append("Ritter in der Vorlage: ").append(list.size()).append(" (soll 1)\n");
				if (list.isEmpty()) return;
				k[0] = list.get(0);
				out.append("Schläft: ").append(k[0].isNoAi()).append(", Hand: ").append(k[0].getMainHandItem()).append(", Schild: ").append(k[0].getOffhandItem())
					.append(", Brust: ").append(k[0].getItemBySlot(EquipmentSlot.CHEST)).append(" Zier ").append(k[0].getItemBySlot(EquipmentSlot.CHEST).get(net.minecraft.core.component.DataComponents.TRIM) != null)
					.append(", Größe ").append(k[0].getScale()).append('\n');
			});
			context.takeScreenshot("crypt-hall");
			if (k[0] != null) {
				world.getServer().runOnServer(server -> run(server, "tp @a 110.5 -29 26.5 0 10"));
				context.waitTicks(10);
				context.takeScreenshot("crypt-knight-sleeping");
				// Wecken: im Überlebensmodus näher als zwölf Blöcke, mit viel Leben, damit der Test den ganzen Kampf sieht.
				world.getServer().runOnServer(server -> {
					run(server, "gamemode survival @a");
					run(server, "effect give @a resistance infinite 4 true");
					run(server, "effect give @a regeneration infinite 4 true");
				});
				context.waitTicks(20);
				world.getServer().runOnServer(server -> out.append("Nach Annäherung wach: ").append(!k[0].isNoAi()).append('\n'));
				context.waitTicks(20);
				context.takeScreenshot("crypt-knight-awake");
				// Spieler an die Westwand: der Ansturm trifft ihn und kracht danach in die Wand.
				world.getServer().runOnServer(server -> run(server, "tp @a 101.5 -29 26.5 -90 0"));
				boolean[] seen = new boolean[3];
				for (int t = 0; t < 30; t++) {
					context.waitTicks(10);
					world.getServer().runOnServer(server -> {
						if (k[0].isBlocking()) seen[0] = true;
						if (k[0].getDeltaMovement().horizontalDistance() > 0.4) seen[1] = true;
						if (k[0].isStunned()) seen[2] = true;
					});
					if (t == 6) context.takeScreenshot("crypt-knight-fight");
				}
				out.append("Schild gehoben: ").append(seen[0]).append(", Ansturm: ").append(seen[1]).append(", betäubt gesehen: ").append(seen[2]).append('\n');
				world.getServer().runOnServer(server -> {
					var p = server.getPlayerList().getPlayers().get(0);
					out.append("Spieler lebt: ").append(p.isAlive()).append(", Ritter Leben ").append(k[0].getHealth()).append('\n');
					run(server, "gamemode creative @a");
					k[0].kill(server.overworld());
				});
				context.waitTicks(20);
				world.getServer().runOnServer(server -> {
					out.append("Beute: ");
					for (ItemEntity i : server.overworld().getEntitiesOfClass(ItemEntity.class, new AABB(98, -40, -2, 124, -10, 44))) out.append(i.getItem()).append(", ");
					out.append('\n');
				});
			}
			// Echte Gruft in der Welt suchen.
			world.getServer().runOnServer(server -> {
				var level = server.overworld();
				var key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.STRUCTURE, de.derpvpclient.lostchapters.Ids.of("knight_crypt"));
				var holder = level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.STRUCTURE).getOrThrow(key);
				BlockPos found = level.findNearestMapStructure(net.minecraft.core.HolderSet.direct(holder), new BlockPos(0, 0, 0), 100, false);
				out.append("Gruft in der Welt: ").append(found).append('\n');
				if (found == null) return;
				var start = level.structureManager().getStartForStructure(holder.value(), level.getChunk(found));
				if (start != null && !start.getPieces().isEmpty()) out.append("Lage: ").append(start.getPieces().get(0).getBoundingBox()).append('\n');
				out.append("Ritter dort: ").append(level.getEntitiesOfClass(CryptKnight.class, new AABB(found).inflate(64, 128, 64)).size()).append('\n');
			});
		}
		try {
			Files.writeString(FabricLoader.getInstance().getGameDir().resolve("crypt-result.txt"), out);
		} catch (java.io.IOException e) {
			throw new java.io.UncheckedIOException(e);
		}
	}

	private static void run(MinecraftServer server, String command) {
		server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), command);
	}
}
