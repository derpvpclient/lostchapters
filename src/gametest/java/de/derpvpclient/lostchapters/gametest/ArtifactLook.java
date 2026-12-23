package de.derpvpclient.lostchapters.gametest;

import de.derpvpclient.lostchapters.dungeon.ArtifactItem;
import de.derpvpclient.lostchapters.dungeon.Dungeons;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** -Ptest=artifactlook: Artefakte am Spieler (zwei Sätze, vorn und hinten) und alle Artefakte im Inventar. */
final class ArtifactLook {
	private ArtifactLook() {}

	static void run(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(40);
			world.getServer().runOnServer(server -> {
				for (String c : new String[] {"gamerule spawn_mobs false", "gamerule advance_time false", "time set 6000", "weather clear",
					"fill -6 99 -6 6 99 6 smooth_stone", "fill -6 100 -6 6 106 6 air", "tp @a 0.5 100 0.5 180 10", "gamemode survival @a"}) run(server, c);
			});
			context.getInput().pressKey(options -> options.keyToggleGui);
			context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
			ArtifactItem[][] sets = {
				{Dungeons.AMULET_OF_LIFE, Dungeons.RING_OF_STRENGTH, Dungeons.RING_OF_HASTE, Dungeons.FEATHER_BELT, Dungeons.TALISMAN_OF_HEALING},
				{Dungeons.AMULET_OF_EMBERS, Dungeons.RING_OF_FORTUNE, Dungeons.RING_OF_REACH, Dungeons.GIANTS_BELT, Dungeons.TALISMAN_OF_CLOUDS},
				{Dungeons.AMULET_OF_THE_DEEP, Dungeons.RING_OF_THE_MINER, Dungeons.RING_OF_REACH, Dungeons.CLIMBERS_BELT, Dungeons.TALISMAN_OF_SHADOWS}};
			for (int s = 0; s < sets.length; s++) {
				ArtifactItem[] set = sets[s];
				world.getServer().runOnServer(server -> {
					var worn = Dungeons.worn(player(server));
					for (int i = 0; i < set.length; i++) worn.setItem(i, new ItemStack(set[i]));
				});
				context.waitTicks(30);
				context.takeScreenshot("artifact-worn-" + (s + 1));
			}
			context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_BACK));
			context.waitTicks(15);
			context.takeScreenshot("artifact-worn-back");
			context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));
			context.getInput().pressKey(options -> options.keyToggleGui);
			world.getServer().runOnServer(server -> {
				ServerPlayer p = player(server);
				for (int i = 0; i < Dungeons.ARTIFACTS.size() && i < 27; i++) p.getInventory().setItem(9 + i, new ItemStack(Dungeons.ARTIFACTS.get(i)));
			});
			context.waitTicks(10);
			context.setScreen(() -> new InventoryScreen(context.computeOnClient(client -> client.player)));
			context.waitTicks(10);
			context.getInput().setCursorPos(5, 5); // Maus weg, sonst verdeckt ein Tooltip die Artefakte
			context.waitTicks(5);
			context.takeScreenshot("artifact-inventory");
			context.setScreen(() -> null);
		}
	}

	private static ServerPlayer player(MinecraftServer server) {
		return server.getPlayerList().getPlayers().get(0);
	}

	private static void run(MinecraftServer server, String command) {
		server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), command);
	}
}
