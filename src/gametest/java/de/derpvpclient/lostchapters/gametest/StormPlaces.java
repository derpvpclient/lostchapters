package de.derpvpclient.lostchapters.gametest;

import de.derpvpclient.lostchapters.storm.StormBlocks;
import de.derpvpclient.lostchapters.storm.StormEntities;
import de.derpvpclient.lostchapters.storm.StormWeather;
import de.derpvpclient.lostchapters.storm.block.ShrineDrumBlock;
import de.derpvpclient.lostchapters.storm.block.ThunderDrumBlock;
import java.util.Map;
import java.util.TreeMap;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Bauwerke des Gewitter-Updates: "storm-hut" baut die Vorlage der Wetterhütte, "storm-temple" und "storm-hutplace" suchen und prüfen sie in einer echten Welt. */
final class StormPlaces {
	private StormPlaces() {}

	private static final String PINE = "lostchapters:lightning_pine_";
	private static final String BRICKS = "lostchapters:schist_bricks";

	/** 13 x 13 x 11, Boden bei y=0, Tür nach Süden. Hütte aus Blitzkiefer mit Vordach, Kamin und Blitzableitern. */
	private static void weatherHut(MinecraftServer server, BlockPos origin) {
		CoastStructures b = new CoastStructures(server, origin, new Vec3i(13, 13, 11), 41);
		b.fill(1, 1, 0, 11, 9, 10, "air");
		b.fill(1, 0, 1, 11, 0, 10, BRICKS);
		b.fill(3, 0, 2, 9, 0, 7, PINE + "planks");
		// Wände auf einem Sockel aus Schieferziegeln.
		b.fill(2, 1, 1, 10, 1, 8, BRICKS);
		b.fill(2, 2, 1, 10, 4, 8, PINE + "planks");
		b.fill(2, 5, 2, 10, 5, 8, PINE + "planks");
		for (int x : new int[] {2, 10}) {
			b.gable(x, 0, 10, 5, PINE + "planks");
			b.fill(x, 1, 1, x, 4, 1, PINE + "log");
			b.fill(x, 1, 8, x, 5, 8, PINE + "log");
			b.fill(x, 1, 10, x, 3, 10, PINE + "log");
		}
		b.fill(3, 1, 2, 9, 5, 7, "air");
		b.fill(3, 6, 3, 9, 6, 7, "air");
		b.fill(3, 7, 4, 9, 7, 6, "air");
		b.fill(3, 8, 5, 9, 8, 5, "air");
		// Dach.
		for (int i = 0; i < 5; i++) {
			b.fill(1, 4 + i, i, 11, 4 + i, i, PINE + "stairs[facing=south]");
			b.fill(1, 4 + i, 10 - i, 11, 4 + i, 10 - i, PINE + "stairs[facing=north]");
		}
		b.fill(1, 9, 5, 11, 9, 5, PINE + "slab");
		// Tür und Fenster aus Blitzglas.
		b.set(7, 1, 8, PINE + "door[facing=north,half=lower]");
		b.set(7, 2, 8, PINE + "door[facing=north,half=upper]");
		b.fill(4, 2, 8, 4, 3, 8, "lostchapters:lightning_glass");
		b.fill(2, 2, 5, 2, 3, 5, "lostchapters:lightning_glass");
		b.fill(6, 2, 1, 6, 3, 1, "lostchapters:lightning_glass");
		// Kamin mit Blitzableiter.
		b.fill(9, 1, 2, 9, 10, 2, BRICKS);
		b.set(9, 1, 3, "campfire[facing=south]");
		b.fill(8, 1, 3, 8, 1, 3, "lostchapters:schist_brick_wall");
		b.set(9, 11, 2, "waxed_copper_block");
		b.set(9, 12, 2, "waxed_lightning_rod");
		// Einrichtung.
		b.set(3, 1, 2, "cartography_table");
		b.set(4, 1, 2, "lectern[facing=south]");
		b.set(5, 1, 2, CoastStructures.chest("south", "weather_hut"));
		b.set(3, 1, 7, "light_blue_bed[facing=west,part=head]");
		b.set(4, 1, 7, "light_blue_bed[facing=west,part=foot]");
		b.set(9, 1, 7, "barrel[facing=up]");
		b.set(9, 1, 6, "crafting_table");
		b.fill(5, 1, 4, 7, 1, 5, "gray_carpet");
		b.fill(6, 7, 5, 6, 8, 5, "copper_chain[axis=y]");
		b.set(6, 6, 5, "lostchapters:storm_lamp");
		// Vor dem Haus misst er Regen und Blitz.
		b.set(9, 1, 9, "cauldron");
		b.set(6, 3, 9, PINE + "wall_sign[facing=south]{front_text:{messages:[\"\",{translate:\"lostchapters.weather_hut.sign\"},\"\",\"\"]}}");
		b.fill(12, 0, 9, 12, 0, 9, BRICKS);
		b.set(12, 1, 9, "waxed_copper_block");
		b.set(12, 2, 9, "waxed_lightning_rod");
		b.summon("lostchapters:storm_researcher", 6.5, 1.1, 5.5, "{}");
		b.save("weather_hut");
	}

	static void buildHut(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(20);
			world.getServer().runOnServer(server -> StormCheck.run(server, "gamerule spawn_mobs false", "time set 6000", "forceload add 0 0 30 30", "gamemode spectator @a", "tp @a 18 -36 20 145 15"));
			context.waitTicks(40);
			world.getServer().runOnServer(server -> weatherHut(server, new BlockPos(0, -61, 0)));
			context.getInput().pressKey(o -> o.keyToggleGui);
			context.waitTicks(40);
			world.getServer().runOnServer(server -> StormCheck.run(server, "tp @a 17 -56 17 140 15"));
			context.waitTicks(20);
			context.takeScreenshot("storm-hut-1");
			world.getServer().runOnServer(server -> StormCheck.run(server, "tp @a 9 -58.6 7.4 125 15"));
			context.waitTicks(20);
			context.takeScreenshot("storm-hut-2-inside");
		}
	}

	private static BlockPos locate(ServerLevel level, String name) {
		var holder = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getOrThrow(ResourceKey.create(Registries.STRUCTURE, Identifier.fromNamespaceAndPath("lostchapters", name)));
		var hit = level.getChunkSource().getGenerator().findNearestMapStructure(level, HolderSet.direct(holder), BlockPos.ZERO, 150, false);
		return hit == null ? null : hit.getFirst();
	}

	private static String chests(ServerLevel level, BlockPos from, BlockPos to) {
		StringBuilder out = new StringBuilder();
		for (BlockPos p : BlockPos.betweenClosed(from, to)) if (level.getBlockEntity(p) instanceof RandomizableContainerBlockEntity c && c.getLootTable() != null) {
			out.append("  Truhe ").append(p.toShortString()).append(" (").append(c.getLootTable().identifier().getPath()).append("): ");
			c.unpackLootTable(null);
			for (int i = 0; i < c.getContainerSize(); i++) if (!c.getItem(i).isEmpty()) out.append(c.getItem(i)).append(", ");
			out.append('\n');
		}
		return out.toString();
	}

	static void run(ClientGameTestContext context, boolean withTemple) {
		StringBuilder out = new StringBuilder();
		TestWorldSave save;
		BlockPos[] drum = new BlockPos[1];
		try (TestSingleplayerContext world = context.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> s.setSeed("lostchapters")).create()) {
			save = world.getWorldSave();
			context.waitTicks(40);
			context.getInput().pressKey(o -> o.keyToggleGui);
			world.getServer().runOnServer(server -> StormCheck.run(server, "time set 5000", "gamerule advance_time false", "gamerule advance_weather false", "gamerule spawn_mobs false", "difficulty normal", "weather clear", "gamemode spectator @a"));
			BlockPos temple = !withTemple ? null : world.getServer().computeOnServer(server -> locate(server.overworld(), "summit_temple"));
			out.append("Gipfeltempel: ").append(temple).append('\n');
			if (temple != null) {
				// Der Tempel steht in der Mitte seines Chunks.
				int x = temple.getX() + 8, z = temple.getZ() + 8;
				world.getServer().runOnServer(server -> {
					StormWeather.force(server.overworld(), StormWeather.Phase.CALM, 100000);
					StormCheck.run(server, "forceload add " + (x - 60) + " " + (z - 60) + " " + (x + 60) + " " + (z + 60), "tp @a " + x + " 250 " + z);
				});
				context.waitTicks(300);
				Map<Integer, BlockPos> shrines = new TreeMap<>();
				world.getServer().runOnServer(server -> {
					ServerLevel level = server.overworld();
					for (int y = level.getMaxY(); y > 60 && drum[0] == null; y--) if (level.getBlockState(new BlockPos(x, y, z)).getBlock() instanceof ThunderDrumBlock) drum[0] = new BlockPos(x, y, z);
					out.append("  Trommel ").append(drum[0]).append('\n');
					if (drum[0] == null) return;
					for (BlockPos p : BlockPos.betweenClosed(x - 60, drum[0].getY() - 60, z - 60, x + 60, drum[0].getY(), z + 60)) {
						if (level.getBlockState(p).getBlock() instanceof ShrineDrumBlock s) shrines.put(s.color.ordinal(), p.immutable());
					}
					out.append("  Schreine ").append(shrines).append('\n');
					out.append("  Tempelwachen ").append(level.getEntities(StormEntities.TEMPLE_GUARD, new AABB(drum[0]).inflate(30), e -> true).size()).append('\n');
					out.append(chests(level, drum[0].offset(-22, -8, -22), drum[0].offset(22, 2, 22)));
				});
				if (drum[0] != null) {
					int y = drum[0].getY();
					shot(context, world, "storm-temple-1-far", (x - 85) + " " + (y + 5) + " " + (z - 60) + " -55 14");
					shot(context, world, "storm-temple-2-above", (x + 30) + " " + (y + 22) + " " + (z + 26) + " 131 36");
					shot(context, world, "storm-temple-3-platform", x + " " + (y + 3) + " " + (z + 15) + " 180 14");
					for (var e : shrines.entrySet()) {
						BlockPos s = e.getValue();
						Direction d = world.getServer().computeOnServer(server -> server.overworld().getBlockState(s).getValue(ShrineDrumBlock.FACING));
						shot(context, world, "storm-temple-4-shrine-" + e.getKey(), (s.getX() + 0.5 + d.getStepX() * 5 + d.getStepZ() * 3) + " " + (s.getY() + 0.5) + " " + (s.getZ() + 0.5 + d.getStepZ() * 5 + d.getStepX() * 3) + " facing " + (s.getX() + 0.5) + " " + (s.getY() + 1) + " " + (s.getZ() + 0.5));
					}
					// Der ganze Ablauf am echten Ort: laden, Gewitter, Blitz, Donnergott.
					world.getServer().runOnServer(server -> {
						ServerLevel level = server.overworld();
						level.setBlockAndUpdate(drum[0], level.getBlockState(drum[0]).setValue(ThunderDrumBlock.CHARGED, true));
						StormWeather.force(level, StormWeather.Phase.STORM, 100000);
						level.scheduleTick(drum[0], level.getBlockState(drum[0]).getBlock(), 5);
						StormCheck.run(server, "tp @a " + x + " " + (y + 4) + " " + (z + 14) + " 180 14");
					});
					context.waitTicks(160);
					out.append("  Donnergott gekommen: ").append((String) world.getServer().computeOnServer(server -> "" + server.overworld().getEntities(StormEntities.THUNDER_GOD, new AABB(drum[0]).inflate(30), e -> true).size())).append('\n');
					context.takeScreenshot("storm-temple-5-god");
					world.getServer().runOnServer(server -> StormCheck.run(server, "kill @e[type=lostchapters:thunder_god]", "forceload remove all"));
					spawns(context, world, out, drum[0]);
					// Errungenschaften: was der Besuch von selbst gebracht hat, dann der ganze Reiter.
					world.getServer().runOnServer(server -> {
						var player = server.getPlayerList().getPlayers().getFirst();
						for (var a : server.getAdvancements().getAllAdvancements()) if (a.id().getPath().startsWith("storm/"))
							out.append("  ").append(a.id().getPath()).append(player.getAdvancements().getOrStartProgress(a).isDone() ? ": geschafft" : ": offen").append('\n');
						StormCheck.run(server, "advancement revoke @a everything", "advancement grant @a from lostchapters:storm/root");
					});
					context.waitTicks(100);
					context.getInput().pressKey(o -> o.keyAdvancements);
					context.waitTicks(10);
					context.takeScreenshot("storm-temple-6-advancements");
					context.setScreen(() -> null);
				}
			}
			BlockPos hut = withTemple ? null : world.getServer().computeOnServer(server -> locate(server.overworld(), "weather_hut"));
			out.append("Wetterhütte: ").append(hut).append('\n');
			if (hut != null) {
				world.getServer().runOnServer(server -> {
					StormWeather.force(server.overworld(), StormWeather.Phase.CALM, 100000);
					StormCheck.run(server, "tp @a " + hut.getX() + " 200 " + hut.getZ());
				});
				context.waitTicks(200);
				BlockPos lamp = world.getServer().computeOnServer(server -> {
					ServerLevel level = server.overworld();
					for (BlockPos p : BlockPos.betweenClosed(hut.getX() - 16, 60, hut.getZ() - 16, hut.getX() + 16, 260, hut.getZ() + 16)) if (level.getBlockState(p).is(StormBlocks.STORM_LAMP)) return p.immutable();
					return null;
				});
				out.append("  Lampe ").append(lamp).append('\n');
				if (lamp != null) {
					world.getServer().runOnServer(server -> {
						ServerLevel level = server.overworld();
						out.append("  Sturmforscher ").append(level.getEntities(StormEntities.RESEARCHER, new AABB(lamp).inflate(16), e -> true).size()).append('\n');
						out.append(chests(level, lamp.offset(-9, -8, -9), lamp.offset(9, 3, 9)));
					});
					int i = 0;
					for (int[] o : new int[][] {{13, 13}, {-13, 13}, {13, -13}, {-13, -13}}) shot(context, world, "storm-hut-place-" + i++, (lamp.getX() + o[0]) + " " + (lamp.getY() + 4) + " " + (lamp.getZ() + o[1]) + " facing " + lamp.getX() + " " + (lamp.getY() - 1) + " " + lamp.getZ());
				}
				spawns(context, world, out, hut);
			}
		}
		// Speichern und neu laden: Wachen und Trommel müssen noch da sein.
		if (drum[0] != null) try (TestSingleplayerContext world = save.open()) {
			world.getServer().runOnServer(server -> StormCheck.run(server, "gamemode spectator @a", "tp @a " + drum[0].getX() + " " + (drum[0].getY() + 5) + " " + drum[0].getZ()));
			context.waitTicks(200);
			world.getServer().runOnServer(server -> {
				ServerLevel level = server.overworld();
				BlockState state = level.getBlockState(drum[0]);
				out.append("Neu geladen: ").append(state).append(", Tempelwachen ").append(level.getEntities(StormEntities.TEMPLE_GUARD, new AABB(drum[0]).inflate(30), e -> true).size()).append('\n');
			});
		}
		StormCheck.write(withTemple ? "storm-temple-result.txt" : "storm-hutplace-result.txt", out);
	}

	/** Was hier von selbst auftaucht: erst am Tag, dann in der Gewitternacht. */
	private static void spawns(ClientGameTestContext context, TestSingleplayerContext world, StringBuilder out, BlockPos at) {
		world.getServer().runOnServer(server -> StormCheck.run(server, "gamerule spawn_mobs true", "gamemode creative @a", "tp @a " + (at.getX() + 40) + " 230 " + (at.getZ() + 40), "effect give @a levitation infinite 0 true", "effect give @a slow_falling infinite 0 true", "time set 1000"));
		for (String when : new String[] {"Tag", "Gewitternacht"}) {
			if (when.equals("Gewitternacht")) world.getServer().runOnServer(server -> {
				StormCheck.run(server, "time set 18000", "effect clear @a levitation");
				StormWeather.force(server.overworld(), StormWeather.Phase.STORM, 100000);
			});
			context.waitTicks(500);
			world.getServer().runOnServer(server -> {
				Map<String, Integer> counts = new TreeMap<>();
				for (Entity e : server.overworld().getAllEntities()) if (e instanceof LivingEntity) counts.merge(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath(), 1, Integer::sum);
				out.append("  ").append(when).append(": ").append(counts).append('\n');
			});
		}
		world.getServer().runOnServer(server -> StormCheck.run(server, "gamemode spectator @a", "effect clear @a", "time set 5000", "gamerule spawn_mobs false"));
	}

	private static void shot(ClientGameTestContext context, TestSingleplayerContext world, String name, String tp) {
		world.getServer().runOnServer(server -> StormCheck.run(server, "tp @a " + tp));
		context.waitTicks(40);
		context.takeScreenshot(name);
	}
}
