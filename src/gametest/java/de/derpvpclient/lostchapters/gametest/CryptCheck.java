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
import net.minecraft.world.phys.Vec3;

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
					.append(", Rüstung ").append(k[0].getArmorValue()).append(" (Brust-Slot leer: ").append(k[0].getItemBySlot(EquipmentSlot.CHEST).isEmpty()).append(")")
					.append(", Größe ").append(k[0].getScale()).append('\n');
			});
			context.takeScreenshot("crypt-hall");
			if (k[0] != null) {
				// Von vorn und von der Seite, noch schlafend (Kreativmodus weckt ihn nicht).
				world.getServer().runOnServer(server -> run(server, "tp @a 110.5 -28.6 28.5 0 -4"));
				context.waitTicks(15);
				context.takeScreenshot("crypt-knight-front");
				world.getServer().runOnServer(server -> run(server, "tp @a 106.5 -28.6 35.5 -90 8"));
				context.waitTicks(15);
				context.takeScreenshot("crypt-knight-side");
				world.getServer().runOnServer(server -> run(server, "tp @a 113.5 -28.6 32.5 135 8"));
				context.waitTicks(15);
				context.takeScreenshot("crypt-knight-back");
				world.getServer().runOnServer(server -> run(server, "tp @a 110.5 -29 26.5 0 10"));
				context.waitTicks(10);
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
					if (t == 3 || t == 12) context.takeScreenshot("crypt-knight-fight-" + t);
				}
				out.append("Schild gehoben: ").append(seen[0]).append(", Ansturm: ").append(seen[1]).append(", betäubt gesehen: ").append(seen[2]).append('\n');
				// Nahkampf: Spieler dicht davor, dann müssen Gruftschlag und Wirbel kommen.
				java.util.Set<Byte> modes = new java.util.TreeSet<>();
				boolean[] shot = new boolean[2];
				for (int t = 0; t < 120; t++) {
					if (t % 20 == 0) world.getServer().runOnServer(server -> {
						var p = server.getPlayerList().getPlayers().get(0);
						Vec3 front = k[0].position().add(net.minecraft.world.phys.Vec3.directionFromRotation(0, k[0].getYRot()).scale(3.0));
						run(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f facing entity @e[type=lostchapters:crypt_knight,limit=1] feet", front.x, k[0].getY(), front.z));
						p.setHealth(p.getMaxHealth());
					});
					context.waitTicks(4);
					byte[] m = new byte[1];
					world.getServer().runOnServer(server -> { m[0] = k[0].mode(); modes.add(m[0]); });
					int which = m[0] == CryptKnight.MODE_SLAM_WINDUP && !shot[0] ? 0 : m[0] == CryptKnight.MODE_SPIN_WINDUP && !shot[1] ? 1 : -1;
					if (which >= 0) {
						shot[which] = true;
						// Ein paar Schritte zurück und hinsehen, damit der Ritter ganz im Bild ist.
						world.getServer().runOnServer(server -> {
							Vec3 back = k[0].position().add(Vec3.directionFromRotation(0, k[0].getYRot()).scale(6.0));
							run(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f facing entity @e[type=lostchapters:crypt_knight,limit=1] eyes", back.x, k[0].getY(), back.z));
						});
						context.waitTicks(which == 0 ? 6 : 4);
						context.takeScreenshot(which == 0 ? "crypt-knight-slam-windup" : "crypt-knight-spin-windup");
						context.waitTicks(which == 0 ? 12 : 10);
						context.takeScreenshot(which == 0 ? "crypt-knight-slam-hit" : "crypt-knight-spin-hit");
					}
				}
				out.append("Haltungen gesehen (1 Anlauf, 2 Ansturm, 3 betäubt, 4/5 Gruftschlag, 6/7 Wirbel): ").append(modes).append('\n');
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
			// Rittergroßschwert: Rechtsklick prescht nach vorn und trifft, was im Weg steht.
			world.getServer().runOnServer(server -> {
				run(server, "kill @e[type=!player,type=!item]");
				run(server, "gamemode survival @a");
				run(server, "tp @a 110.5 -29 18.5 0 0");
				run(server, "summon zombie 110.5 -29 21.5 {NoAI:1b}");
			});
			context.waitTicks(10);
			double[] before = new double[2];
			world.getServer().runOnServer(server -> {
				var p = server.getPlayerList().getPlayers().get(0);
				p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(Crypt.KNIGHT_GREATSWORD));
				before[0] = p.getZ();
				Crypt.KNIGHT_GREATSWORD.use(p.level(), p, net.minecraft.world.InteractionHand.MAIN_HAND);
			});
			context.waitTicks(10);
			world.getServer().runOnServer(server -> {
				var p = server.getPlayerList().getPlayers().get(0);
				var z = server.overworld().getEntitiesOfClass(net.minecraft.world.entity.monster.zombie.Zombie.class, new AABB(98, -40, -2, 124, -10, 44));
				out.append("Großschwert-Ansturm: Spieler ").append(String.format("%.1f", p.getZ() - before[0])).append(" Blöcke vor, Zombie Leben ")
					.append(z.isEmpty() ? "tot" : String.valueOf(z.get(0).getHealth())).append(" (soll < 20)\n");
				run(server, "tp @a 110.5 -29 24.5 180 0");
			});
			context.runOnClient(client -> client.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_FRONT));
			context.waitTicks(15);
			context.takeScreenshot("crypt-greatsword-player");
			context.runOnClient(client -> client.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON));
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
