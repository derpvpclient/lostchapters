package de.derpvpclient.lostchapters.gametest;

import de.derpvpclient.lostchapters.dungeon.Crypt;
import de.derpvpclient.lostchapters.dungeon.CryptKnight;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;

/** -Ptest=knightposes: alle Haltungen des Gruftritters nebeneinander, daneben Zombie, Diener und Eisengolem zum Vergleich. */
final class KnightPoses {
	private KnightPoses() {}

	private static final byte[] MODES = {CryptKnight.MODE_DORMANT, CryptKnight.MODE_IDLE, CryptKnight.MODE_SLAM_WINDUP, CryptKnight.MODE_SLAM,
		CryptKnight.MODE_SPIN_WINDUP, CryptKnight.MODE_DASH};

	static void run(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(40);
			world.getServer().runOnServer(server -> {
				for (String c : new String[] {"gamerule spawn_mobs false", "gamerule advance_time false", "time set 6000", "weather clear", "forceload add -16 -16 56 16",
					"fill -10 99 -16 50 99 12 smooth_stone", "fill -10 100 -16 50 110 12 air", "fill -10 100 9 50 106 9 polished_deepslate",
					"gamemode creative @a", "tp @a 20 102 -14 0 8"}) run(server, c);
				ServerLevel level = server.overworld();
				for (int i = 0; i < MODES.length; i++) {
					CryptKnight k = Crypt.CRYPT_KNIGHT.create(level, EntitySpawnReason.COMMAND);
					k.snapTo(i * 6, 100, 3.5, 180, 0);
					k.finalizeSpawn(level, level.getCurrentDifficultyAt(BlockPos.containing(k.position())), EntitySpawnReason.COMMAND, null);
					k.setDormant(true); // keine Bossleiste für die Ausstellungsstücke
					k.setYHeadRot(180);
					k.setYBodyRot(180);
					level.addFreshEntity(k);
					k.showMode(MODES[i]);
				}
				run(server, "summon husk 36 100 3.5 {NoAI:1b,Rotation:[180f,0f]}");
				run(server, "summon lostchapters:storm_warden 41 100 3.5 {NoAI:1b,Rotation:[180f,0f]}");
				run(server, "summon lostchapters:crater_lord 47 100 3.5 {NoAI:1b,Rotation:[180f,0f]}");
			});
			context.getInput().pressKey(options -> options.keyToggleGui);
			context.waitTicks(40);
			context.takeScreenshot("knight-poses-all");
			world.getServer().runOnServer(server -> run(server, "tp @a 6 101.5 -5.5 0 8"));
			context.waitTicks(20);
			context.takeScreenshot("knight-poses-left");
			world.getServer().runOnServer(server -> run(server, "tp @a 24 101.5 -5.5 0 8"));
			context.waitTicks(20);
			context.takeScreenshot("knight-poses-right");
			world.getServer().runOnServer(server -> run(server, "tp @a 36 101.5 -5 10 8"));
			context.waitTicks(20);
			context.takeScreenshot("knight-scale");
			world.getServer().runOnServer(server -> run(server, "tp @a 10 102 -1.5 45 10"));
			context.waitTicks(20);
			context.takeScreenshot("knight-poses-side");
			world.getServer().runOnServer(server -> run(server, "tp @a 6 102 8.4 180 12"));
			context.waitTicks(20);
			context.takeScreenshot("knight-back");
			// Nahaufnahmen der Waffe: Kampfhaltung, ausgeholt, eingeschlagen.
			for (String[] shot : new String[][] {{"knight-hand", "tp @a 6.4 100.9 -0.6 0 -28"}, {"knight-slam-close", "tp @a 12.3 100.9 -1.5 0 -32"},
				{"knight-slam-hit", "tp @a 18.3 101 -0.5 0 12"}}) {
				world.getServer().runOnServer(server -> run(server, shot[1]));
				context.waitTicks(20);
				context.takeScreenshot(shot[0]);
			}
			// Das Runenschwert in der Hand des Spielers, von vorn.
			world.getServer().runOnServer(server -> {
				run(server, "tp @e[type=lostchapters:crypt_knight] 0 -200 0");
				run(server, "kill @e[type=item]");
				run(server, "item replace entity @a weapon.mainhand with lostchapters:knight_blade");
				run(server, "item replace entity @a weapon.offhand with iron_sword"); // Vergleich mit Vanilla
				run(server, "tp @a 20 100 0 180 0");
			});
			context.runOnClient(client -> client.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_FRONT));
			context.waitTicks(20);
			context.takeScreenshot("knight-blade-player");
			world.getServer().runOnServer(server -> run(server, "tp @a 20 100 0 90 0"));
			context.waitTicks(10);
			context.takeScreenshot("knight-blade-player-side");
			world.getServer().runOnServer(server -> run(server, "tp @a 20 100 0 180 0"));
			context.runOnClient(client -> client.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK));
			context.waitTicks(10);
			context.takeScreenshot("knight-blade-player-back");
			context.runOnClient(client -> client.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON));
			context.getInput().pressKey(options -> options.keyToggleGui);
			context.waitTicks(10);
			context.takeScreenshot("knight-blade-firstperson");
			// Bossleiste: ein wacher Ritter (Kreativspieler greift er nicht an).
			world.getServer().runOnServer(server -> {
				ServerLevel level = server.overworld();
				CryptKnight k = Crypt.CRYPT_KNIGHT.create(level, EntitySpawnReason.COMMAND);
				k.snapTo(20, 100, -2, 180, 0);
				level.addFreshEntity(k);
				run(server, "tp @a 20 101 -10 0 8");
			});
			context.waitTicks(40);
			context.takeScreenshot("knight-bossbar");
			world.getServer().runOnServer(server -> {
				for (CryptKnight k : server.overworld().getEntitiesOfClass(CryptKnight.class, new net.minecraft.world.phys.AABB(17, 95, -5, 23, 110, 1))) k.setHealth(100);
			});
			context.waitTicks(10);
			context.takeScreenshot("knight-bossbar-half");
		}
	}

	private static void run(MinecraftServer server, String command) {
		server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), command);
	}
}
