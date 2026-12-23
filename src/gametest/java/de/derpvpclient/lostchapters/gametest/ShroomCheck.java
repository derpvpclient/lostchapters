package de.derpvpclient.lostchapters.gametest;

import de.derpvpclient.lostchapters.shroom.ShroomMobs;
import de.derpvpclient.lostchapters.shroom.entity.MorelLurker;
import de.derpvpclient.lostchapters.shroom.entity.Mushling;
import de.derpvpclient.lostchapters.shroom.entity.Puffroller;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.AABB;

/** Pilzwesen: Bilder, Handel, Ducken, Angriffe, Pilzhaus im echten Biom. ./gradlew runClientGameTest -Ptest=shroom, Ergebnis in shroom-result.txt. */
final class ShroomCheck {
	private ShroomCheck() {}

	private static final int Y = 100;
	private static final StringBuilder OUT = new StringBuilder();

	/** Teil "shroom" ist die Arena, "shroom-trade" der Handel per Klick, "shroom-forest" das echte Biom; beide können gleichzeitig laufen. */
	static void run(ClientGameTestContext context, String part) {
		if (part.endsWith("forest")) biome(context);
		else if (part.endsWith("trade")) trade(context);
		else arena(context);
		finish();
	}

	/** Echter Rechtsklick auf jeden Beruf, Angebot anklicken, Ware nehmen. */
	private static void trade(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(40);
			cmd(world, "time set 6000", "gamerule spawn_mobs false", "gamerule advance_time false", "gamemode survival @a", "fill -10 99 -10 20 99 20 mycelium");
			for (int look = 0; look < Mushling.JOBS.length; look++) {
				String name = Mushling.JOBS[look];
				cmd(world, "kill @e[type=!player]", "clear @a");
				context.waitTicks(25); // bis der vorige umgefallen und weg ist
				cmd(world, "give @a emerald 64", "tp @a 5.5 100 6.5 0 0", "summon lostchapters:mushling 5.5 100 8.5 {Look:" + look % 3 + ",Job:" + look + "}",
					"execute as @a at @s anchored eyes run tp @s ~ ~ ~ facing entity @e[type=lostchapters:mushling,limit=1] eyes");
				context.waitTicks(5);
				context.getInput().pressKey(o -> o.keyUse);
				context.waitTicks(10);
				boolean open = context.computeOnClient(c -> c.player.containerMenu instanceof net.minecraft.world.inventory.MerchantMenu);
				check("Rechtsklick öffnet den Handel: " + name, open);
				if (!open) continue;
				int offer = context.computeOnClient(c -> {
					var offers = ((net.minecraft.world.inventory.MerchantMenu) c.player.containerMenu).getOffers();
					for (int i = 0; i < offers.size(); i++) if (offers.get(i).getCostA().is(net.minecraft.world.item.Items.EMERALD)) return i;
					return -1;
				});
				click(context, 5 + 40, 18 + 20 * offer + 10);
				context.takeScreenshot("shroom-trade-" + name);
				click(context, 220 + 8, 37 + 8);
				String bought = world.getServer().computeOnServer(s -> {
					var player = s.getPlayerList().getPlayers().getFirst();
					return player.containerMenu.getCarried() + ", benutzt " + all(s, ShroomMobs.MUSHLING).getFirst().getOffers().get(offer).getUses();
				});
				OUT.append("   gekauft: ").append(bought).append('\n');
				check("Kaufen klappt: " + name, bought.endsWith("benutzt 1") && !bought.startsWith("0 "));
				context.getInput().pressKey(com.mojang.blaze3d.platform.InputConstants.KEY_ESCAPE);
				context.waitTicks(10);
			}
			check("Errungenschaft fürs Handeln", world.getServer().computeOnServer(s -> s.getPlayerList().getPlayers().getFirst().getAdvancements()
				.getOrStartProgress(s.getAdvancements().get(Identifier.fromNamespaceAndPath("lostchapters", "shroom/mushling_trade"))).isDone()));
		}
	}

	/** Klick relativ zur linken oberen Ecke des Handelsfensters (276 x 166). */
	private static void click(ClientGameTestContext context, int x, int y) {
		double[] pos = context.computeOnClient(c -> {
			double scale = c.getWindow().getGuiScale();
			return new double[] {((c.getWindow().getGuiScaledWidth() - 276) / 2 + x) * scale, ((c.getWindow().getGuiScaledHeight() - 166) / 2 + y) * scale};
		});
		context.getInput().setCursorPos(pos[0], pos[1]);
		context.waitTicks(2);
		context.getInput().pressMouse(com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT);
		context.waitTicks(5);
	}

	private static void arena(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(40);
			cmd(world, "time set 6000", "weather clear", "difficulty normal", "gamerule spawn_mobs false", "gamerule advance_time false", "gamemode creative @a",
				"effect give @a invisibility infinite 0 true", "forceload add -16 -16 48 48", "fill -10 99 -10 40 99 30 mycelium", "fill -10 98 -10 40 98 30 dirt");
			// Reihe zum Ansehen, dazu ein Dorfbewohner als Maßstab.
			String still = "{NoAI:1b,PersistenceRequired:1b,Rotation:[180f,0f]";
			for (int i = 0; i < Mushling.JOBS.length; i++) cmd(world, "summon lostchapters:mushling " + (i * 1.6 - 2.7) + " 100 6.5 " + still + ",Look:" + i % 3 + ",Job:" + i + "}");
			cmd(world, "summon villager 5.7 100 6.5 " + still + "}", "summon lostchapters:puffroller 7.6 100 6.5 " + still + "}", "summon lostchapters:morel_lurker 9.3 100 6.5 " + still + "}",
				"summon lostchapters:morel_lurker 11 100 6.5 {Tags:[\"up\"],NoAI:1b,PersistenceRequired:1b,Rotation:[180f,0f]}", "summon lostchapters:veilcap 12.9 100.6 6.5 " + still + "}");
			world.getServer().runOnServer(s -> phase(s, "up", MorelLurker.UP));
			cmd(world, "tp @a 6.6 101 -0.5 0 10");
			context.waitTicks(60);
			context.takeScreenshot("shroom-1-row");
			cmd(world, "tp @a 0.5 100.2 2.2 0 14");
			context.waitTicks(20);
			context.takeScreenshot("shroom-2-mushlings");
			cmd(world, "tp @a 10.2 100.4 2.2 0 12");
			context.waitTicks(20);
			context.takeScreenshot("shroom-3-monsters");
			cmd(world, "kill @e[type=!player]");

			OUT.append(world.getServer().computeOnServer(ShroomCheck::data));
			// Ducken: ein Zombie kommt, der Pilzling verschwindet unter dem Hut.
			cmd(world, "gamemode spectator @a", "tp @a 3 101 9 0 20", "summon lostchapters:mushling 3.5 100 12.5 {Look:0}", "summon zombie 6.5 100 13.5 {PersistenceRequired:1b,equipment:{head:{id:\"minecraft:iron_helmet\"}}}");
			context.waitTicks(60);
			context.takeScreenshot("shroom-4-hiding");
			check("Pilzling duckt sich vor dem Zombie", world.getServer().computeOnServer(s -> all(s, ShroomMobs.MUSHLING).getFirst().isHiding()));
			check("Zombie lässt ihn in Ruhe", world.getServer().computeOnServer(s -> all(s, ShroomMobs.MUSHLING).getFirst().getHealth() == 16.0F));
			cmd(world, "kill @e[type=zombie]");
			context.waitTicks(80);
			check("Pilzling steht wieder auf", world.getServer().computeOnServer(s -> !all(s, ShroomMobs.MUSHLING).getFirst().isHiding()));
			cmd(world, "kill @e[type=!player]");

			// Rollbovist trifft einen stehenden Spieler; hinter einer Wand prallt er ab.
			fight(world, context, "summon lostchapters:puffroller 5.5 100 12.5");
			context.waitTicks(90);
			check("Rollbovist trifft", hurt(world));
			cmd(world, "kill @e[type=!player]", "effect give @a instant_health 1 10 true");
			fight(world, context, "summon lostchapters:puffroller 5.5 100 12.5");
			boolean crashed = false;
			for (int i = 0; i < 120 && !crashed; i++) {
				context.waitTicks(1);
				if (world.getServer().computeOnServer(s -> !all(s, ShroomMobs.PUFFROLLER).isEmpty() && all(s, ShroomMobs.PUFFROLLER).getFirst().phase() == Puffroller.ROLLING)) {
					cmd(world, "fill 1 100 9 10 102 9 stone");
					context.waitTicks(20);
					crashed = world.getServer().computeOnServer(s -> all(s, ShroomMobs.PUFFROLLER).getFirst().phase() == Puffroller.DIZZY);
					break;
				}
			}
			check("Rollbovist prallt an der Wand ab", crashed);
			context.takeScreenshot("shroom-5-crash");
			cmd(world, "fill 1 100 9 10 102 9 air", "kill @e[type=!player]", "effect give @a instant_health 1 10 true");

			// Morchelschreck: zittert auf 6 Blöcke, springt bei 3 heraus und schlägt zu.
			cmd(world, "gamemode survival @a", "tp @a 5.5 100 6.5 0 10", "summon lostchapters:morel_lurker 5.5 100 12.5 {PersistenceRequired:1b}");
			context.waitTicks(30);
			check("Morchelschreck zittert", world.getServer().computeOnServer(s -> all(s, ShroomMobs.MOREL_LURKER).getFirst().phase() == MorelLurker.TREMBLING));
			context.takeScreenshot("shroom-6-buried");
			cmd(world, "tp @a 5.5 100 9.7 0 10");
			context.waitTicks(12);
			check("Morchelschreck springt heraus", world.getServer().computeOnServer(s -> !all(s, ShroomMobs.MOREL_LURKER).getFirst().isBuried()));
			context.waitTicks(50);
			check("Morchelschreck trifft", hurt(world));
			cmd(world, "kill @e[type=!player]", "effect give @a instant_health 1 10 true");

			// Schleierling: schwebt über den Spieler, zieht sich zusammen, es regnet Sporen.
			cmd(world, "tp @a 5.5 100 6.5 0 -30");
			context.waitTicks(20);
			cmd(world, "summon lostchapters:veilcap 5.5 103 14.5 {PersistenceRequired:1b}");
			boolean closed = false, rained = false;
			for (int i = 0; i < 400 && !rained; i++) {
				context.waitTicks(1);
				boolean closing = world.getServer().computeOnServer(s -> !all(s, ShroomMobs.VEILCAP).isEmpty() && all(s, ShroomMobs.VEILCAP).getFirst().phase() == 1);
				if (closing && !closed) {
					context.waitTicks(12);
					cmd(world, "execute as @a at @s run tp @s ~ ~ ~ 0 -75");
					context.waitTicks(3);
					context.takeScreenshot("shroom-7-veil-closing");
				}
				closed |= closing;
				rained = world.getServer().computeOnServer(s -> !s.overworld().getEntitiesOfClass(AreaEffectCloud.class, new AABB(-20, 90, -20, 50, 120, 50)).isEmpty());
			}
			check("Schleierling kündigt den Regen an", closed);
			check("Es regnet Sporen", rained);
			context.waitTicks(20);
			check("Sporen vergiften", world.getServer().computeOnServer(s -> s.getPlayerList().getPlayers().getFirst().hasEffect(net.minecraft.world.effect.MobEffects.POISON)));
			cmd(world, "kill @e[type=!player]", "effect clear @a", "gamemode creative @a", "effect give @a invisibility infinite 0 true");

			// Pilzhaus allein, abends: die Bewohner gehen hinein.
			cmd(world, "place feature lostchapters:mushroom_house 20 100 15", "time set 13500");
			check("Pilzhaus steht mit Bewohnern", world.getServer().computeOnServer(s -> !all(s, ShroomMobs.MUSHLING).isEmpty()));
			cmd(world, "tp @a 9 105 5 -48 18");
			context.waitTicks(60);
			context.takeScreenshot("shroom-8-house");
			cmd(world, "gamemode spectator @a", "tp @a 21.8 101.2 16.8 135 25");
			context.waitTicks(30);
			context.takeScreenshot("shroom-9-inside");
			// Heimweg für alle vier Türrichtungen: alle Bewohner starten hinter dem Haus und müssen außen herum durch die Tür.
			cmd(world, "kill @e[type=!player]", "forceload add 48 -16 127 79", "fill 45 99 -10 115 99 60 mycelium");
			String doors = world.getServer().computeOnServer(s -> {
				var level = s.overworld();
				var fronts = net.minecraft.core.Direction.Plane.HORIZONTAL.stream().toList();
				StringBuilder built = new StringBuilder();
				for (int i = 0; i < 4; i++) {
					var front = fronts.get(i);
					BlockPos home = new BlockPos(62 + i % 2 * 35, 100, 8 + i / 2 * 35);
					AABB plot = new AABB(home).inflate(7, 0, 7).expandTowards(0, 8, 0);
					// Die Türrichtung ist zufällig: neu bauen, bis sie passt.
					for (int tries = 0; tries < 60; tries++) {
						s.getCommands().performPrefixedCommand(s.createCommandSourceStack().withSuppressedOutput(), "place feature lostchapters:mushroom_house " + home.getX() + " 100 " + home.getZ());
						if (level.getBlockState(home.relative(front, 3)).getBlock() instanceof net.minecraft.world.level.block.DoorBlock) {
							built.append(front.getName()).append(' ');
							break;
						}
						level.getEntitiesOfClass(Entity.class, plot, e -> !(e instanceof net.minecraft.world.entity.player.Player)).forEach(Entity::discard);
						for (BlockPos p : BlockPos.betweenClosed(home.offset(-7, 0, -7), home.offset(7, 8, 7))) level.setBlock(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2 | 16);
						for (BlockPos p : BlockPos.betweenClosed(home.offset(-7, -1, -7), home.offset(7, -1, 7))) level.setBlock(p, net.minecraft.world.level.block.Blocks.MYCELIUM.defaultBlockState(), 2);
					}
					double side = -1.5;
					for (Mushling m : level.getEntitiesOfClass(Mushling.class, plot)) {
						var start = net.minecraft.world.phys.Vec3.atBottomCenterOf(home.relative(front.getOpposite(), 10)).add(front.getStepZ() * side, 0, front.getStepX() * side);
						m.teleportTo(start.x, start.y, start.z);
						side += 3;
					}
				}
				return built.toString();
			});
			check("Pilzhäuser mit Tür nach " + doors, doors.split(" ").length == 4);
			context.waitTicks(500);
			String distances = world.getServer().computeOnServer(s -> "   Abstand zum Haus: " + all(s, ShroomMobs.MUSHLING).stream()
				.map(m -> String.format("%.1f", Math.sqrt(m.getHomePosition().distToCenterSqr(m.position())))).toList() + "\n");
			OUT.append(distances);
			check("Pilzling findet abends durch die Tür heim", world.getServer().computeOnServer(s -> all(s, ShroomMobs.MUSHLING).stream()
				.allMatch(m -> m.getHomePosition().closerToCenterThan(m.position(), 3.2))));
			cmd(world, "gamemode creative @a");
		}
	}

	private static void finish() {
		try {
			java.nio.file.Files.writeString(net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir().resolve("shroom-result.txt"), OUT);
		} catch (java.io.IOException e) {
			throw new java.io.UncheckedIOException(e);
		}
		if (OUT.toString().contains("FEHLT")) throw new AssertionError(OUT);
	}

	/** Normale Welt: stehen Pilzhäuser im Riesenpilzwald, und spawnen nachts die Pilzmonster? */
	private static void biome(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> s.setSeed("lostchapters")).create()) {
			context.waitTicks(100);
			cmd(world, "time set 6000", "gamerule advance_time false", "weather clear", "difficulty normal", "gamemode spectator @a");
			var key = ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("lostchapters", "giant_mushroom_forest"));
			BlockPos found = world.getServer().computeOnServer(s -> s.overworld().findClosestBiome3d(h -> h.is(key), BlockPos.containing(0, 64, 0), 8000, 32, 64).getFirst());
			BlockPos home = null;
			for (int i = 0; i < 9 && home == null; i++) {
				cmd(world, "tp @a " + (found.getX() + (i % 3 - 1) * 160) + " 130 " + (found.getZ() + (i / 3 - 1) * 160));
				context.waitTicks(300);
				home = world.getServer().computeOnServer(s -> {
					List<Mushling> folk = all(s, ShroomMobs.MUSHLING);
					OUT.append("Pilzlinge im Umkreis: ").append(folk.size()).append('\n');
					return folk.isEmpty() ? null : folk.getFirst().getHomePosition();
				});
			}
			check("Pilzhaus im Riesenpilzwald", home != null);
			if (home == null) return;
			cmd(world, "tp @a " + (home.getX() - 11) + " " + (home.getY() + 6) + " " + (home.getZ() - 11) + " -45 22");
			context.waitTicks(100);
			context.takeScreenshot("shroom-10-forest");
			cmd(world, "time set 18000");
			context.waitTicks(40);
			context.takeScreenshot("shroom-11-forest-night");
			// Vanillas eigene Spawnrunde an vielen Stellen im Biom, nachts an der Oberfläche.
			BlockPos center = home;
			// Zuschauer zählen beim Spawnen nicht als Spieler.
			cmd(world, "gamemode creative @a", "gamerule spawn_mobs false", "kill @e[type=!player]");
			var spawned = world.getServer().computeOnServer(s -> {
				var level = s.overworld();
				java.util.Map<String, Integer> count = new java.util.TreeMap<>();
				for (int i = 0; i < 1500; i++) {
					BlockPos at = level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
						center.offset(level.getRandom().nextInt(121) - 60, 0, level.getRandom().nextInt(121) - 60));
					if (!level.isLoaded(at) || !level.getBiome(at).is(key)) continue;
					net.minecraft.world.level.NaturalSpawner.spawnCategoryForPosition(net.minecraft.world.entity.MobCategory.MONSTER, level, at);
					for (var m : List.copyOf(level.getEntities(net.minecraft.world.level.entity.EntityTypeTest.forClass(net.minecraft.world.entity.Mob.class), Entity::isAlive))) {
						count.merge(EntityType.getKey(m.getType()).getPath(), 1, Integer::sum);
						m.discard();
					}
				}
				return count;
			});
			OUT.append("Nachts im Biom gespawnt: ").append(spawned).append('\n');
			for (String type : List.of("puffroller", "morel_lurker", "veilcap")) check("Spawnt von selbst: " + type, spawned.containsKey(type));
		}
	}

	private static String data(MinecraftServer server) {
		StringBuilder out = new StringBuilder();
		for (EntityType<?> type : List.of(ShroomMobs.MUSHLING, ShroomMobs.PUFFROLLER, ShroomMobs.MOREL_LURKER, ShroomMobs.VEILCAP))
			line(out, "Beute " + EntityType.getKey(type).getPath(), server.reloadableRegistries().getLootTable(type.getDefaultLootTable().orElseThrow()) != LootTable.EMPTY);
		for (String a : new String[] {"mushling_trade", "morel_surprise", "inedible"})
			line(out, "Errungenschaft " + a, server.getAdvancements().get(Identifier.fromNamespaceAndPath("lostchapters", "shroom/" + a)) != null);
		for (int job = 0; job < Mushling.JOBS.length; job++) {
			Mushling m = ShroomMobs.MUSHLING.create(server.overworld(), net.minecraft.world.entity.EntitySpawnReason.COMMAND);
			m.setJob(job);
			var offers = m.getOffers();
			line(out, "Fünf Angebote " + Mushling.JOBS[job], offers.size() == 5);
			offers.forEach(o -> out.append("   ").append(o.getCostA()).append(" -> ").append(o.getResult()).append('\n'));
		}
		return out.toString();
	}

	private static void fight(TestSingleplayerContext world, ClientGameTestContext context, String summon) {
		cmd(world, "effect clear @a", "gamemode survival @a", "tp @a 5.5 100 6.5 0 10");
		context.waitTicks(5);
		cmd(world, summon + " {PersistenceRequired:1b}");
	}

	private static boolean hurt(TestSingleplayerContext world) {
		return world.getServer().computeOnServer(s -> s.getPlayerList().getPlayers().getFirst().getHealth() < 20.0F);
	}

	private static void phase(MinecraftServer server, String tag, int phase) {
		for (MorelLurker m : all(server, ShroomMobs.MOREL_LURKER)) if (m.entityTags().contains(tag)) m.setPhase(phase);
	}

	private static <T extends Entity> List<T> all(MinecraftServer server, EntityType<T> type) {
		return List.copyOf(server.overworld().getEntities(type, Entity::isAlive));
	}

	private static void check(String what, boolean ok) {
		line(OUT, what, ok);
	}

	private static void line(StringBuilder out, String what, boolean ok) {
		out.append(what).append(": ").append(ok ? "ja" : "FEHLT").append('\n');
	}

	private static void cmd(TestSingleplayerContext world, String... commands) {
		world.getServer().runOnServer(server -> {
			for (String c : commands) server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), c);
		});
	}
}
