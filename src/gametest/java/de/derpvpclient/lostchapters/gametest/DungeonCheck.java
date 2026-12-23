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
				world.getServer().runOnServer(server -> run(server, "gamemode spectator @a"));
				world.getServer().runOnServer(server -> run(server, "tp @a " + (ruin.getX() + 0.5) + " " + (ruin.getY() + 30) + " " + (ruin.getZ() - 20.5) + " 0 50"));
				context.waitTicks(100);
				context.takeScreenshot("dungeon-ruin-above");
				world.getServer().runOnServer(server -> run(server, "gamemode creative @a"));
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
					.append(" (soll 22), Angriff ").append(p.getAttributeValue(Attributes.ATTACK_DAMAGE))
					.append(" (soll 2), Fallschaden x").append(p.getAttributeValue(Attributes.FALL_DAMAGE_MULTIPLIER))
					.append(" (soll 0.5)\n");
				Dungeons.worn(p).clearContent();
			});
			context.waitTicks(45);
			world.getServer().runOnServer(server -> {
				ServerPlayer p = server.getPlayerList().getPlayers().get(0);
				out.append("Abgelegt: Leben ").append(p.getAttributeValue(Attributes.MAX_HEALTH)).append(", Angriff ").append(p.getAttributeValue(Attributes.ATTACK_DAMAGE))
					.append('\n');
				var worn = Dungeons.worn(p);
				var set = new net.minecraft.world.item.Item[] {Dungeons.AMULET_OF_LIFE, Dungeons.RING_OF_STRENGTH, Dungeons.RING_OF_REACH, Dungeons.CLIMBERS_BELT, Dungeons.TALISMAN_OF_CLOUDS};
				for (int i = 0; i < set.length; i++) worn.setItem(i, new ItemStack(set[i]));
				for (var item : Dungeons.CREATIVE) p.getInventory().add(new ItemStack(item));
				out.append("Artefakte: ");
				for (var a : Dungeons.ARTIFACTS) out.append(BuiltInRegistries.ITEM.getKey(a).getPath()).append(' ');
				out.append('\n');
			});
			// Slots im Inventar: Shift-Klick legt an, Rechtsklick legt an.
			world.getServer().runOnServer(server -> {
				ServerPlayer p = server.getPlayerList().getPlayers().get(0);
				var worn = Dungeons.worn(p);
				worn.setItem(3, ItemStack.EMPTY);
				p.getInventory().setItem(9, new ItemStack(Dungeons.GIANTS_BELT));
				p.inventoryMenu.quickMoveStack(p, 9);
				out.append("Shift-Klick Gürtel: Slot 4 = ").append(worn.getItem(3)).append(", Inventar = ").append(p.getInventory().getItem(9)).append('\n');
				worn.setItem(4, ItemStack.EMPTY);
				p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(Dungeons.TALISMAN_OF_HEALING));
				Dungeons.TALISMAN_OF_HEALING.use(p.level(), p, net.minecraft.world.InteractionHand.MAIN_HAND);
				out.append("Rechtsklick Talisman: Slot 5 = ").append(worn.getItem(4)).append(", Hand = ").append(p.getMainHandItem()).append('\n');
				worn.setItem(4, new ItemStack(Dungeons.TALISMAN_OF_CLOUDS));
				out.append("Inventar-Slots: ").append(p.inventoryMenu.slots.size()).append(" (soll 51)\n");
				run(server, "gamemode survival @a");
				run(server, "effect give @a speed 60 0");
				run(server, "effect give @a resistance infinite 255 true");
				run(server, "kill @e[type=!player,type=!item,distance=..64]");
			});
			context.waitTicks(10);
			context.runOnClient(client -> client.gui.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(client.player)));
			context.waitTicks(20);
			context.takeScreenshot("dungeon-artifacts-screen");
			// Wie bei Trinkets: Maus auf Brustpanzer klappt Amulett und Talisman auf, auf der Zweithand die Ringe.
			hover(context, 8, 26);
			context.takeScreenshot("dungeon-artifacts-hover-chest");
			out.append("Brust aufgeklappt: ").append(open()).append(" (soll 0)");
			hover(context, -10, 26);
			out.append(", auf dem Amulett-Slot noch offen: ").append(open()).append(" (soll 0)");
			hover(context, 77, 62);
			context.takeScreenshot("dungeon-artifacts-hover-hand");
			out.append(", Zweithand: ").append(open()).append(" (soll 2)");
			hover(context, 8, 44);
			context.takeScreenshot("dungeon-artifacts-hover-legs");
			out.append(", Hose: ").append(open()).append(" (soll 1)");
			hover(context, 120, 120);
			out.append(", weg: ").append(open()).append(" (soll -1)\n");
			context.runOnClient(client -> client.gui.setScreen(null));
			world.getServer().runOnServer(server -> run(server, "gamemode creative @a"));
			context.waitTicks(10);
			context.runOnClient(client -> client.gui.setScreen(new net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen(client.player, client.player.connection.enabledFeatures(), true)));
			context.waitTicks(10);
			context.runOnClient(client -> {
				var screen = (net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen) client.gui.screen();
				var tab = net.minecraft.core.registries.BuiltInRegistries.CREATIVE_MODE_TAB.getValueOrThrow(net.minecraft.world.item.CreativeModeTabs.INVENTORY);
				try {
					var m = screen.getClass().getDeclaredMethod("selectTab", net.minecraft.world.item.CreativeModeTab.class);
					m.setAccessible(true);
					m.invoke(screen, tab);
				} catch (ReflectiveOperationException e) {
					throw new RuntimeException(e);
				}
			});
			context.waitTicks(10);
			context.takeScreenshot("dungeon-artifacts-creative");
			hover(context, 54, 33);
			context.takeScreenshot("dungeon-artifacts-creative-hover-chest");
			out.append("Kreativ Brust aufgeklappt: ").append(open()).append(" (soll 0)\n");
			hover(context, 35, 20);
			context.takeScreenshot("dungeon-artifacts-creative-hover-hand");
			context.runOnClient(client -> out.append("Fenster: ").append(client.gui.screen() == null ? "keins" : client.gui.screen().getClass().getSimpleName()).append('\n'));
			context.runOnClient(client -> client.gui.setScreen(null));
			// Sichtbar am Körper: Spieler von vorn, dann beide Bosse mit ihrem Artefakt.
			world.getServer().runOnServer(server -> {
				run(server, "fill 108 60 8 122 70 22 air");
				run(server, "fill 108 59 8 122 59 22 stone_bricks");
				run(server, "tp @a 113.5 60 13.5 180 10");
				run(server, "summon lostchapters:bog_warden 109.5 60 18.5 {NoAI:1b,Rotation:[180f,0f]}");
				run(server, "summon lostchapters:storm_warden 118.5 60 18.5 {NoAI:1b,Rotation:[180f,0f]}");
				run(server, "time set 6000");
			});
			context.waitTicks(40);
			context.runOnClient(client -> client.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_FRONT));
			context.waitTicks(10);
			context.takeScreenshot("dungeon-worn-player");
			context.runOnClient(client -> client.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON));
			world.getServer().runOnServer(server -> run(server, "tp @a 114 61 8 0 5"));
			context.waitTicks(20);
			context.takeScreenshot("dungeon-worn-bosses");
			world.getServer().runOnServer(server -> {
				for (var e : server.overworld().getAllEntities()) {
					if (e.hasAttached(Dungeons.VISIBLE) && !(e instanceof ServerPlayer)) out.append("Boss trägt: ").append(e.getAttached(Dungeons.VISIBLE)).append('\n');
				}
				run(server, "kill @e[type=!player]");
			});
			// Verzauberungen geladen? Vampirismus heilt beim Schlag.
			world.getServer().runOnServer(server -> {
				ServerPlayer p = server.getPlayerList().getPlayers().get(0);
				var reg = server.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
				out.append("Verzauberungen: ");
				for (String n : new String[] {"vampirism", "thunderstrike", "wisdom", "vitality"})
					out.append(n).append(reg.get(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENCHANTMENT, de.derpvpclient.lostchapters.Ids.of(n))).isPresent() ? " ok " : " FEHLT ");
				out.append('\n');
				ItemStack sword = new ItemStack(net.minecraft.world.item.Items.IRON_SWORD);
				sword.enchant(reg.getOrThrow(Dungeons.VAMPIRISM), 2);
				p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, sword);
				p.setHealth(10);
				var z = net.minecraft.world.entity.EntityTypes.ZOMBIE.create(server.overworld(), net.minecraft.world.entity.EntitySpawnReason.COMMAND);
				z.setPos(p.getX() + 1, p.getY(), p.getZ());
				z.setNoAi(true);
				server.overworld().addFreshEntity(z);
				p.attack(z);
				out.append("Vampirismus II: Leben nach Schlag ").append(p.getHealth()).append(" (soll > 10)\n");
				z.discard();
			});
			context.runOnClient(client -> {
				out.append("Tooltip Ring der Reichweite:\n");
				for (var line : new ItemStack(Dungeons.RING_OF_REACH).getTooltipLines(net.minecraft.world.item.Item.TooltipContext.of(client.level), client.player, net.minecraft.world.item.TooltipFlag.NORMAL))
					out.append("  ").append(line.getString()).append('\n');
			});
			// Doppelsprung: in der Luft fallen lassen, Sprung schicken, Server muss nach oben stoßen.
			world.getServer().runOnServer(server -> run(server, "gamemode survival @a"));
			world.getServer().runOnServer(server -> run(server, "tp @a 113.5 200 13.5"));
			context.waitTicks(6);
			context.runOnClient(client -> ClientPlayNetworking.send(new Dungeons.DoubleJumpPayload()));
			context.waitTicks(2);
			context.runOnClient(client -> out.append("Doppelsprung: Client-Tempo y ").append(client.player.getDeltaMovement().y).append(" (soll > 0)\n"));
			context.runOnClient(client -> ClientPlayNetworking.send(new Dungeons.DoubleJumpPayload()));
			context.waitTicks(2);
			context.runOnClient(client -> out.append("Zweiter Versuch: y ").append(client.player.getDeltaMovement().y).append(" (soll unter 0.42, kein zweiter Stoß)\n"));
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

	/** Maus auf die Mitte des Slots an Fensterstelle (x, y) legen, wie ein Spieler. */
	private static void hover(ClientGameTestContext context, int x, int y) {
		double[] at = new double[2];
		context.runOnClient(client -> {
			var screen = (de.derpvpclient.lostchapters.mixin.client.ContainerScreenAccess) client.gui.screen();
			double scale = client.getWindow().getGuiScale();
			at[0] = (screen.lostchapters$leftPos() + x + 8) * scale;
			at[1] = (screen.lostchapters$topPos() + y + 8) * scale;
		});
		context.getInput().setCursorPos(at[0], at[1]);
		context.waitTicks(5);
	}

	private static int open() {
		return de.derpvpclient.lostchapters.dungeon.ArtifactSlot.openGroup;
	}
}
