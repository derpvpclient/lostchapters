package de.derpvpclient.lostchapters.gametest;

import de.derpvpclient.lostchapters.dungeon.Dungeons;
import java.nio.file.Files;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

/**
 * -Ptest=dungeonbuild baut die Versunkene Feste neu und speichert sie.
 * -Ptest=dungeon setzt sie per /place in eine Welt, zählt Spawner, Tresor und Truhen, prüft die Artefakte und macht Bilder.
 * Ergebnis in run/dungeon-result.txt.
 */
final class DungeonCheck {
	private DungeonCheck() {}

	static void build(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(40);
			world.getServer().runOnServer(server -> {
				run(server, "gamerule spawn_mobs false");
				run(server, "forceload add 0 0 40 40");
			});
			context.waitTicks(40);
			world.getServer().runOnServer(server -> DungeonStructure.build(server, new BlockPos(0, -40, 0)));
			context.waitTicks(20);
		}
	}

	static void run(ClientGameTestContext context) {
		StringBuilder out = new StringBuilder();
		try (TestSingleplayerContext world = context.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> s.setSeed("lostchapters")).create()) {
			context.waitTicks(40);
			world.getServer().runOnServer(server -> {
				for (String c : new String[] {"gamerule spawn_mobs false", "gamerule advance_time false", "time set 6000", "forceload add 0 0 60 60",
					"gamemode creative @a"}) run(server, c);
			});
			context.waitTicks(40);
			world.getServer().runOnServer(server -> run(server, "place structure lostchapters:sunken_keep 16 -20 16"));
			context.waitTicks(100);
			BlockPos[] vault = new BlockPos[1];
			world.getServer().runOnServer(server -> {
				var level = server.overworld();
				int spawners = 0, chests = 0, vaults = 0;
				for (BlockPos p : BlockPos.betweenClosed(-10, -64, -10, 60, 200, 60)) {
					var s = level.getBlockState(p);
					if (s.is(Blocks.TRIAL_SPAWNER)) {
						spawners++;
						var tag = level.getBlockEntity(p).saveWithoutMetadata(level.registryAccess());
						if (!tag.toString().contains("lostchapters:dungeon/floor_")) out.append("Spawner ohne Konfiguration: ").append(p).append(' ').append(tag).append('\n');
					} else if (s.is(Blocks.CHEST)) chests++;
					else if (s.is(Blocks.VAULT)) {
						vaults++;
						vault[0] = p.immutable();
						out.append("Tresor: ").append(level.getBlockEntity(p).saveWithoutMetadata(level.registryAccess())).append('\n');
					}
				}
				out.append("Spawner ").append(spawners).append(" (soll 9), Truhen ").append(chests).append(" (soll 8), Tresor ").append(vaults).append('\n');
			});
			// Bilder: Vorlage ohne Drehung bei x=100 einsetzen, Kamera im Südost-Raum jeder Etage, dann die Ruine.
			world.getServer().runOnServer(server -> {
				run(server, "forceload add 96 -4 124 24");
				run(server, "fill 98 -31 -2 124 -6 24 stone");
				run(server, "place template lostchapters:sunken_keep 100 -30 0");
				run(server, "effect give @a night_vision infinite 0 true");
			});
			context.waitTicks(40);
			for (int f = 3; f >= 1; f--) {
				int y = -30 + (3 - f) * 6 + 1;
				world.getServer().runOnServer(server -> run(server, "tp @a 113.5 " + y + " 13.5 -45 15"));
				context.waitTicks(40);
				context.takeScreenshot("dungeon-floor-" + f);
			}
			// Echte Weltgenerierung: nächste Feste suchen und die Ruine von außen zeigen.
			BlockPos ruin = world.getServer().computeOnServer(server -> {
				var level = server.overworld();
				var key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.STRUCTURE, de.derpvpclient.lostchapters.Ids.of("sunken_keep"));
				var holder = level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.STRUCTURE).getOrThrow(key);
				BlockPos found = level.findNearestMapStructure(net.minecraft.core.HolderSet.direct(holder), new BlockPos(2000, 0, 2000), 200, false);
				if (found == null) return null;
				var start = level.structureManager().getStartForStructure(holder.value(), level.getChunk(found));
				if (start == null || start.getPieces().isEmpty()) return null;
				var box = start.getPieces().get(0).getBoundingBox();
				BlockPos top = null;
				for (BlockPos p : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
					if (level.getBlockState(p).is(Blocks.LADDER) && (top == null || p.getY() > top.getY())) top = p.immutable();
				}
				return top;
			});
			out.append("Feste in der Welt, oberste Leiter: ").append(ruin).append('\n');
			if (ruin != null) world.getServer().runOnServer(server -> out.append("Gelände dort: ").append(server.overworld().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, ruin.getX(), ruin.getZ())).append('\n'));
			if (ruin != null) {
				world.getServer().runOnServer(server -> run(server, "effect clear @a night_vision"));
				world.getServer().runOnServer(server -> run(server, "tp @a " + (ruin.getX() + 0.5) + " " + (ruin.getY() + 6) + " " + (ruin.getZ() - 9.5) + " 0 30"));
				context.waitTicks(200);
				context.takeScreenshot("dungeon-ruin");
			}

			// Artefakte: Amulett des Lebens, Ring der Stärke, Federgürtel anlegen und Werte prüfen.
			world.getServer().runOnServer(server -> {
				ServerPlayer p = server.getPlayerList().getPlayers().get(0);
				var worn = Dungeons.worn(p);
				worn.setItem(0, new ItemStack(Dungeons.AMULET_OF_LIFE));
				worn.setItem(1, new ItemStack(Dungeons.RING_OF_STRENGTH));
				worn.setItem(3, new ItemStack(Dungeons.FEATHER_BELT));
				worn.setItem(4, new ItemStack(Dungeons.TALISMAN_OF_HEALING));
			});
			context.waitTicks(45);
			world.getServer().runOnServer(server -> {
				ServerPlayer p = server.getPlayerList().getPlayers().get(0);
				out.append("Mit Artefakten: Leben ").append(p.getAttributeValue(Attributes.MAX_HEALTH))
					.append(" (soll 24), Angriff ").append(p.getAttributeValue(Attributes.ATTACK_DAMAGE))
					.append(" (soll 3), Fallschaden x").append(p.getAttributeValue(Attributes.FALL_DAMAGE_MULTIPLIER))
					.append(" (soll 0), Regeneration ").append(p.hasEffect(net.minecraft.world.effect.MobEffects.REGENERATION)).append('\n');
				Dungeons.worn(p).clearContent();
			});
			context.waitTicks(45);
			world.getServer().runOnServer(server -> {
				ServerPlayer p = server.getPlayerList().getPlayers().get(0);
				out.append("Abgelegt: Leben ").append(p.getAttributeValue(Attributes.MAX_HEALTH)).append(", Angriff ").append(p.getAttributeValue(Attributes.ATTACK_DAMAGE))
					.append(", Regeneration ").append(p.hasEffect(net.minecraft.world.effect.MobEffects.REGENERATION)).append('\n');
				var worn = Dungeons.worn(p);
				for (int i = 0; i < Dungeons.ARTIFACTS.size() && i < 5; i++) worn.setItem(i, new ItemStack(Dungeons.ARTIFACTS.get(i == 0 ? 3 : i == 3 ? 6 : i == 4 ? 8 : i)));
				for (var item : Dungeons.CREATIVE) p.getInventory().add(new ItemStack(item));
				out.append("Artefakte: ");
				for (var a : Dungeons.ARTIFACTS) out.append(BuiltInRegistries.ITEM.getKey(a).getPath()).append(' ');
				out.append('\n');
			});
			context.runOnClient(client -> ClientPlayNetworking.send(new Dungeons.OpenPayload()));
			context.waitTicks(20);
			context.takeScreenshot("dungeon-artifacts-screen");
			context.runOnClient(client -> out.append("Fenster: ").append(client.gui.screen() == null ? "keins" : client.gui.screen().getClass().getSimpleName()).append('\n'));
			context.runOnClient(client -> client.gui.setScreen(null));
		}
		try {
			Files.writeString(FabricLoader.getInstance().getGameDir().resolve("dungeon-result.txt"), out);
		} catch (java.io.IOException e) {
			throw new java.io.UncheckedIOException(e);
		}
	}

	private static void run(MinecraftServer server, String command) {
		server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command);
	}
}
