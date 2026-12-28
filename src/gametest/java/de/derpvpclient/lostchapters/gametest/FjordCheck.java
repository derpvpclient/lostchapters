package de.derpvpclient.lostchapters.gametest;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.fjord.FjordBlocks;
import de.derpvpclient.lostchapters.fjord.FjordItems;
import de.derpvpclient.lostchapters.fjord.FjordTags;
import de.derpvpclient.lostchapters.fjord.block.RuneStoneBlock;
import de.derpvpclient.lostchapters.fjord.entity.FjordEntities;
import de.derpvpclient.lostchapters.fjord.entity.Longship;
import de.derpvpclient.lostchapters.fjord.entity.Reindeer;
import de.derpvpclient.lostchapters.fjord.entity.Troll;
import de.derpvpclient.lostchapters.fjord.entity.TrollStatue;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Spieltests des Fjord-Updates: "fjord-land" zeigt die Landschaft, "fjord-look" alle Figuren und Blöcke, "fjord-troll", "fjord-boat" und "fjord-animals" das Verhalten, "fjord-world" Trollhöhlen, "fjord-houses" Bootshäuser. */
final class FjordCheck {
	private FjordCheck() {}

	private static final StringBuilder OUT = new StringBuilder();
	private static final String N = "lostchapters:";

	static void run(ClientGameTestContext context, String part) {
		OUT.setLength(0);
		try {
			switch (part) {
				case "land" -> land(context);
				case "look" -> look(context);
				case "troll" -> troll(context);
				case "houses" -> houses(context);
				case "boat" -> boat(context);
				case "animals" -> animals(context);
				case "world" -> world(context);
				default -> throw new IllegalArgumentException(part);
			}
		} finally {
			StormCheck.write("fjord-" + part + ".txt", OUT);
		}
	}

	private static void check(String what, boolean ok) {
		OUT.append(ok ? "OK    " : "FEHLT ").append(what).append('\n');
	}

	private static void run(TestSingleplayerContext world, String... commands) {
		world.getServer().runOnServer(s -> StormCheck.run(s, commands));
	}

	private static void shot(ClientGameTestContext context, TestSingleplayerContext world, String name, double x, double y, double z, double yaw, double pitch) {
		run(world, "gamemode spectator @a");
		CaravanCheck.shot(context, world, "fjord-" + name, x, y, z, yaw, pitch);
	}

	/** Mitten auf dem Wasser, möglichst weit vom Rand des Bioms: die nächsten Fjorde beim Ursprung. */
	private static List<BlockPos> fjords(ServerLevel level, int count, int reach) {
		Map<String, Integer> share = new TreeMap<>();
		List<BlockPos> hits = new java.util.ArrayList<>();
		int all = 0;
		for (int x = -reach; x < reach; x += 64) for (int z = -reach; z < reach; z += 64) {
			var biome = level.getUncachedBiome(x, 80, z);
			share.merge(biome.unwrapKey().orElseThrow().identifier().getPath(), 1, Integer::sum);
			all++;
			if (biome.is(FjordTags.FJORD)) hits.add(new BlockPos(x, 0, z));
		}
		for (String k : new String[] {"fjord", "storm_highlands", "lightning_forest", "chalk_cliffs", "taiga", "snowy_plains", "snowy_slopes", "river", "beaver_river"}) OUT.append("      ").append(k).append(' ').append(share.getOrDefault(k, 0) * 1000 / all / 10.0).append(" %\n");
		hits.sort(java.util.Comparator.comparingDouble(p -> p.distSqr(BlockPos.ZERO)));
		List<BlockPos> out = new java.util.ArrayList<>();
		var gen = level.getChunkSource().getGenerator();
		var state = level.getChunkSource().randomState();
		for (BlockPos p : hits) {
			if (out.size() >= count) break;
			if (out.stream().anyMatch(o -> o.distSqr(p) < 700 * 700)) continue;
			// Tiefste Stelle in der Nähe suchen.
			BlockPos best = null;
			for (int dx = -48; dx <= 48; dx += 12) for (int dz = -48; dz <= 48; dz += 12) {
				int y = gen.getFirstOccupiedHeight(p.getX() + dx, p.getZ() + dz, net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG, level, state);
				if (y > 24 && y < 42 && (best == null || y < best.getY())) best = new BlockPos(p.getX() + dx, y, p.getZ() + dz);
			}
			if (best != null) out.add(best);
		}
		return out;
	}

	private static void land(ClientGameTestContext context) {
		try (TestSingleplayerContext world = CaravanCheck.real(context)) {
			long from = System.nanoTime();
			List<BlockPos> at = world.getServer().computeOnServer(s -> fjords(s.overworld(), 3, 9600));
			OUT.append("      ").append(at).append(" Suche ").append((System.nanoTime() - from) / 1000000).append(" ms\n");
			int i = 0;
			for (BlockPos p : at) {
				int x = p.getX(), z = p.getZ();
				run(world, "tp @a " + x + " 120 " + z + " 0 40");
				context.waitTicks(200);
				shot(context, world, "land-" + i + "-oben", x, 150, z - 60, 0, 42);
				for (int k = 0; k < 4; k++) shot(context, world, "land-" + i + "-wasser-" + k, x, 67, z, k * 90 + 45, -4);
				i++;
			}
		}
	}

	// ---------- Hilfen ----------

	private static boolean until(ClientGameTestContext context, TestSingleplayerContext world, int ticks, Predicate<ServerLevel> done) {
		for (int t = 0; t < ticks; t += 5) {
			if (world.getServer().computeOnServer(s -> done.test(s.overworld()))) {
				OUT.append("      nach ").append(t).append(" Ticks\n");
				return true;
			}
			context.waitTicks(5);
		}
		return false;
	}

	private static <T extends Entity> List<T> all(ServerLevel level, EntityType<T> type) {
		List<T> out = new ArrayList<>();
		for (Entity e : level.getAllEntities()) if (e.getType() == type) out.add((T) e);
		return out;
	}

	private static boolean done(ServerLevel level, String name) {
		var a = level.getServer().getAdvancements().get(Ids.of("fjord/" + name));
		return a != null && level.players().getFirst().getAdvancements().getOrStartProgress(a).isDone();
	}

	private static boolean done(TestSingleplayerContext world, String name) {
		return world.getServer().computeOnServer(s -> done(s.overworld(), name));
	}

	private static void items(ClientGameTestContext context, TestSingleplayerContext world, String shot, String... items) {
		run(world, "gamemode creative @a");
		for (int i = 0; i < items.length; i++) run(world, "item replace entity @a hotbar." + i + " with " + N + items[i]);
		context.waitTicks(10);
		context.getInput().pressKey(o -> o.keyToggleGui);
		context.waitTicks(10);
		context.takeScreenshot("fjord-" + shot);
		context.getInput().pressKey(o -> o.keyToggleGui);
	}

	// ---------- Aussehen ----------

	private static void look(ClientGameTestContext context) {
		try (TestSingleplayerContext world = CaravanCheck.flat(context)) {
			run(world, "time set 6000", "summon " + N + "reindeer 0 -60 0 {NoAI:1b,Rotation:[150f,0f]}", "summon " + N + "reindeer 2.5 -60 1 {NoAI:1b,Tame:1b,CustomName:\"Rudolph\",Rotation:[200f,0f],equipment:{saddle:{id:\"minecraft:saddle\",count:1}}}",
				"summon " + N + "reindeer 4.5 -60 0 {NoAI:1b,Age:-24000,Rotation:[160f,0f]}", "summon horse -3 -60 0 {NoAI:1b,Rotation:[160f,0f]}",
				"summon " + N + "orca 0 -59 14 {NoAI:1b,NoGravity:1b,Rotation:[120f,0f]}", "summon " + N + "orca 6 -59 14 {NoAI:1b,NoGravity:1b,Age:-24000,Rotation:[120f,0f]}", "summon dolphin 9 -59 13 {NoAI:1b,NoGravity:1b,Rotation:[120f,0f]}",
				"summon " + N + "longship 0 -60 30 {Rotation:[125f,0f]}", "summon " + N + "longship 12 -60 30 {Rotation:[90f,0f],Sail:\"blue\"}", "summon oak_boat 6 -60 25 {Rotation:[125f,0f]}");
			for (int i = 0; i < 6; i++) run(world, "summon villager 12 -60 " + (36 + i) + " {NoAI:1b,Tags:[\"v\"]}");
			world.getServer().runOnServer(s -> {
				var ship = all(s.overworld(), FjordEntities.LONGSHIP).stream().max(Comparator.comparingDouble(Entity::getX)).orElseThrow();
				for (Entity e : List.copyOf(all(s.overworld(), EntityTypes.VILLAGER))) e.startRiding(ship, true, false);
				check("Sechs sitzen im Langboot", ship.getPassengers().size() == 6);
			});
			for (int i = 0; i < 3; i++) run(world, "summon " + N + "troll_statue " + (i * 5) + " -60 45 {Statue:" + i + ",Rotation:[160f,0f]}");
			run(world, "setblock 20 -60 0 " + N + "rune_stone[half=lower,facing=north]", "setblock 20 -59 0 " + N + "rune_stone[half=upper,facing=north]", "setblock 22 -60 0 " + N + "rune_stone[half=lower,facing=north,lit=true]", "setblock 22 -59 0 " + N + "rune_stone[half=upper,facing=north,lit=true]",
				"fill 24 -60 0 26 -60 2 stone", "fill 24 -59 0 26 -59 2 " + N + "troll_moss", "setblock 27 -60 0 moss_carpet", "setblock 18 -60 0 stone");
			context.waitTicks(60);
			shot(context, world, "rentiere", 1.5, -58.6, -5, 0, 10);
			shot(context, world, "rentier-nah", -2.2, -58.9, -2.6, -35, 8);
			shot(context, world, "orcas", 3, -57.5, 7, 0, 10);
			shot(context, world, "langboote", 5, -55, 18, 0, 15);
			shot(context, world, "langboot-voll", 18, -56, 24, 45, 15);
			shot(context, world, "langboot-seite", 12, -58, 20, 0, 0);
			shot(context, world, "statuen", 5, -58, 37, 0, 3);
			shot(context, world, "bloecke", 22, -58.2, -4, 0, 12);
			run(world, "time set 18000", "effect give @a night_vision infinite", "summon " + N + "troll 0 -60 60 {NoAI:1b,Mode:0,Rotation:[160f,0f]}", "summon " + N + "troll 6 -60 60 {NoAI:1b,Mode:2,Rotation:[160f,0f]}", "summon " + N + "troll 12 -60 60 {NoAI:1b,Mode:2,Rotation:[90f,0f]}", "summon iron_golem 16 -60 60 {NoAI:1b,Rotation:[160f,0f]}");
			context.waitTicks(10);
			shot(context, world, "trolle", 6, -57.8, 51, 0, 5);
			shot(context, world, "troll-schlaeft", -3, -58, 55, -30, 12);
			shot(context, world, "troll-nah", 4.5, -57.6, 55, -10, 0);
			run(world, "tp @a 30 -60 -10 0 0", "effect clear @a", "time set 5000");
			items(context, world, "items", "longship", "troll_statue", "rune_stone", "troll_moss", "raw_reindeer", "cooked_reindeer", "raw_orca", "cooked_orca", "troll_spawn_egg");
			items(context, world, "items-2", "reindeer_spawn_egg", "orca_spawn_egg");
		}
	}

	// ---------- Troll ----------

	private static void troll(ClientGameTestContext context) {
		try (TestSingleplayerContext world = CaravanCheck.flat(context)) {
			// Eine Höhle aus Stein, der Troll liegt darin, der Runenstein steht daneben.
			run(world, "gamerule advance_time false", "time set 6000", "difficulty normal", "fill -4 -60 -4 4 -54 4 stone", "fill -3 -60 -4 3 -56 3 air", "tp @a 0 -60 -20 0 0", "gamemode survival @a",
				"summon " + N + "troll 0 -60 0 {Mode:0,Rotation:[180f,0f]}");
			world.getServer().runOnServer(s -> use(s.overworld().players().getFirst(), new BlockPos(14, -61, -14), new ItemStack(FjordBlocks.RUNE_STONE)));
			check("Runenstein steht zweiteilig", world.getServer().computeOnServer(s -> s.overworld().getBlockState(new BlockPos(14, -59, -14)).is(FjordBlocks.RUNE_STONE)));
			context.waitTicks(200);
			check("Schläft am Tag im Schatten", world.getServer().computeOnServer(s -> all(s.overworld(), FjordEntities.TROLL).getFirst().mode() == Troll.SLEEPS));
			shot(context, world, "schlaf", 0, -58, -9, 0, 8);
			run(world, "tp @a 0 -60 -16 0 0", "gamemode survival @a", "effect give @a resistance infinite 1", "effect give @a regeneration infinite 3", "time set 15000");
			check("Nachts knirscht er und wacht auf", until(context, world, 900, l -> all(l, FjordEntities.TROLL).getFirst().mode() == Troll.WAKES));
			check("Runenstein glüht", until(context, world, 60, l -> l.getBlockState(new BlockPos(14, -60, -14)).getValue(RuneStoneBlock.LIT) && l.hasNeighborSignal(new BlockPos(15, -60, -14))));
			check("Steht auf", until(context, world, 100, l -> all(l, FjordEntities.TROLL).getFirst().mode() == Troll.AWAKE));
			check("Greift an", until(context, world, 300, l -> l.players().getFirst().hurtTime > 0));
			shot(context, world, "angriff", 6, -57, -24, 35, 10);
			// Neben dem Runenstein ist man sicher.
			run(world, "tp @a 14.5 -60 -16.5 0 0", "gamemode survival @a");
			context.waitTicks(30);
			boolean safe = !until(context, world, 200, l -> l.players().getFirst().hurtTime > 0);
			check("Am Runenstein greift er nicht an", safe);
			shot(context, world, "runenstein-nacht", 14.5, -58, -20, 0, 8);
			// Hinaus ins Freie locken, dann geht die Sonne auf.
			run(world, "tp @a 0 -60 -40 0 0", "gamemode survival @a", "tp @e[type=" + N + "troll] 0 -60 -30");
			context.waitTicks(40);
			world.getServer().runOnServer(s -> {
				for (Entity e : s.overworld().getAllEntities()) OUT.append("      ").append(e.getType().toShortString()).append(" bei ").append(e.position()).append(e instanceof Troll t ? " Zustand " + t.mode() + " Leben " + t.getHealth() : "").append('\n');
			});
			run(world, "time set 1000");
			check("Erstarrt in der Sonne", until(context, world, 60, l -> all(l, FjordEntities.TROLL).stream().allMatch(t -> t.mode() == Troll.HARDENS)));
			world.getServer().runOnServer(s -> {
				List<Entity> now = new ArrayList<>(all(s.overworld(), FjordEntities.TROLL));
				now.addAll(all(s.overworld(), FjordEntities.TROLL_STATUE));
				Vec3 t = now.getFirst().position();
				StormCheck.run(s, "gamemode creative @a", "tp @a " + t.x + " -58 " + (t.z - 6) + " 0 5");
			});
			context.waitTicks(12);
			context.takeScreenshot("fjord-erstarrt-halb");
			check("Wird zur Statue", until(context, world, 60, l -> all(l, FjordEntities.TROLL).isEmpty() && all(l, FjordEntities.TROLL_STATUE).size() == 1));
			context.waitTicks(20);
			context.takeScreenshot("fjord-erstarrt");
			check("Wie versteinert", done(world, "statue"));
			check("Runen lügen nicht", done(world, "runes"));
			check("Runenstein erlischt", until(context, world, 140, l -> !l.getBlockState(new BlockPos(14, -60, -14)).getValue(RuneStoneBlock.LIT)));
			// Abbauen und wieder aufstellen.
			run(world, "gamemode survival @a", "clear @a");
			world.getServer().runOnServer(s -> {
				ServerLevel l = s.overworld();
				ServerPlayer p = l.players().getFirst();
				TrollStatue statue = all(l, FjordEntities.TROLL_STATUE).getFirst();
				int pose = statue.pose();
				statue.hurtServer(l, l.damageSources().playerAttack(p), 1);
				check("Ohne Spitzhacke passiert nichts", !statue.isRemoved());
				p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_PICKAXE));
				for (int i = 0; i < 4 && !statue.isRemoved(); i++) statue.hurtServer(l, l.damageSources().playerAttack(p), 1);
				check("Spitzhacke baut sie ab", statue.isRemoved());
				var drop = l.getEntitiesOfClass(ItemEntity.class, statue.getBoundingBox().inflate(3)).stream().map(ItemEntity::getItem).filter(i -> i.is(FjordItems.TROLL_STATUE)).findFirst();
				check("Item behält die Haltung", drop.isPresent() && drop.get().getOrDefault(FjordItems.STATUE_POSE, -1) == pose);
				use(p, new BlockPos(-10, -61, -30), drop.orElse(new ItemStack(FjordItems.TROLL_STATUE)).copy());
				check("Wieder aufgestellt", all(l, FjordEntities.TROLL_STATUE).stream().anyMatch(t -> !t.isRemoved() && t.pose() == pose));
			});
			check("Errungenschaft fürs Abbauen", done(world, "moved_statue"));
			// Heimweg vor Sonnenaufgang.
			run(world, "time set 15000", "gamemode spectator @a", "summon " + N + "troll 0 -60 0 {Mode:2,Home:[I;0,-60,0]}");
			context.waitTicks(20);
			run(world, "tp @e[type=" + N + "troll] 8 -60 -12", "time set 22300");
			check("Geht vor Sonnenaufgang heim und schläft", until(context, world, 500, l -> {
				Troll t = all(l, FjordEntities.TROLL).getFirst();
				return t.mode() == Troll.SLEEPS && t.distanceToSqr(0.5, -60, 0.5) < 6;
			}));
			run(world, "time set 6000", "gamemode survival @a", "tp @a 0 -60 -5 0 0");
			context.waitTicks(60);
			check("Stillstehen weckt ihn nicht", world.getServer().computeOnServer(s -> all(s.overworld(), FjordEntities.TROLL).getFirst().mode() == Troll.SLEEPS));
			for (int i = 0; i < 3; i++) {
				context.getInput().holdKeyFor(o -> o.keyRight, 14);
				context.getInput().holdKeyFor(o -> o.keyLeft, 14);
			}
			check("Herumlaufen weckt ihn", until(context, world, 60, l -> all(l, FjordEntities.TROLL).getFirst().mode() != Troll.SLEEPS));
		}
	}

	private static void use(ServerPlayer p, BlockPos pos, ItemStack stack) {
		p.setItemInHand(InteractionHand.MAIN_HAND, stack);
		p.gameMode.useItemOn(p, p.level(), stack, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos).add(0, 0.5, 0), Direction.UP, pos, false));
	}

	// ---------- Langboot und Orcas ----------

	private static TestSingleplayerContext sea(ClientGameTestContext context) {
		TestSingleplayerContext world = CaravanCheck.flat(context);
		run(world, "time set 6000", "gamerule spawn_mobs false");
		for (int x = -24; x < 24; x += 16) for (int z = -16; z < 160; z += 32) run(world, "fill " + x + " -60 " + z + " " + (x + 15) + " -50 " + (z + 31) + " water");
		for (int x : new int[] {-25, 24}) for (int z = -16; z < 160; z += 32) run(world, "fill " + x + " -60 " + z + " " + x + " -49 " + (z + 31) + " stone");
		run(world, "fill -25 -60 -17 24 -49 -17 stone", "fill -25 -60 160 24 -49 160 stone");
		context.waitTicks(20);
		return world;
	}

	/** Fährt vier Sekunden geradeaus und misst danach die Geschwindigkeit in Blöcken je Sekunde. */
	private static double speed(ClientGameTestContext context, TestSingleplayerContext world) {
		context.getInput().holdKey(o -> o.keyUp);
		context.waitTicks(80);
		double from = world.getServer().computeOnServer(s -> all(s.overworld(), FjordEntities.LONGSHIP).getFirst().getZ());
		context.waitTicks(40);
		double to = world.getServer().computeOnServer(s -> all(s.overworld(), FjordEntities.LONGSHIP).getFirst().getZ());
		context.getInput().releaseKey(o -> o.keyUp);
		return Math.abs(to - from) / 2;
	}

	private static void launch(ClientGameTestContext context, TestSingleplayerContext world, int guests) {
		run(world, "kill @e[type=!player]", "gamemode creative @a", "tp @a 0 -48 -8 0 0", "summon " + N + "longship 0 -49 -8 {Rotation:[0f,0f]}");
		context.waitTicks(30);
		for (int i = 0; i < guests; i++) run(world, "summon villager 0 -48 " + (-8 - i % 3) + " {NoAI:1b}");
		world.getServer().runOnServer(s -> {
			Longship ship = all(s.overworld(), FjordEntities.LONGSHIP).getFirst();
			ship.ejectPassengers();
			check("Einsteigen", s.overworld().players().getFirst().startRiding(ship, true, false));
			for (Entity e : List.copyOf(all(s.overworld(), EntityTypes.VILLAGER))) e.startRiding(ship, true, false);
		});
		context.waitTicks(10);
	}

	private static void boat(ClientGameTestContext context) {
		try (TestSingleplayerContext world = sea(context)) {
			launch(context, world, 0);
			double alone = speed(context, world);
			launch(context, world, 5);
			double full = speed(context, world);
			OUT.append("      allein ").append(alone).append(", zu sechst ").append(full).append(" Blöcke je Sekunde\n");
			check("Allein etwa so schnell wie ein Boot", alone > 6.5 && alone < 9);
			check("Zu sechst schneller", full > alone * 1.3 && full < alone * 1.8);
			check("Volles Boot", done(world, "full_ship"));
			launch(context, world, 2);
			for (int i = 0; i < 3; i++) run(world, "summon " + N + "orca " + (i * 5 - 5) + " -54 " + (4 + i * 3) + " {PersistenceRequired:1b}");
			context.getInput().holdKey(o -> o.keyUp);
			context.waitTicks(90);
			context.takeScreenshot("fjord-geleit-ich");
			context.waitTicks(60);
			context.getInput().releaseKey(o -> o.keyUp);
			world.getServer().runOnServer(s -> {
				Longship ship = all(s.overworld(), FjordEntities.LONGSHIP).getFirst();
				List<Double> away = all(s.overworld(), FjordEntities.ORCA).stream().map(o -> Math.round(o.distanceTo(ship) * 10) / 10.0).toList();
				OUT.append("      Abstand der Orcas ").append(away).append(", Boot bei z ").append(ship.getZ()).append('\n');
				check("Orcas schwimmen neben dem Boot", away.stream().filter(d -> d < 8).count() >= 2);
			});
			check("Geleitschutz", done(world, "escort"));
			// Von außen ansehen: ein Rentier am Ruder ginge nicht, also steuert ein Spieler weiter und die Kamera schwenkt um.
			launch(context, world, 5);
			for (int i = 0; i < 3; i++) run(world, "summon " + N + "orca " + (i * 5 - 5) + " -53 " + (2 + i * 3) + " {PersistenceRequired:1b}");
			context.runOnClient(c -> c.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK));
			context.getInput().holdKey(o -> o.keyUp);
			for (int i = 0; i < 6; i++) {
				context.waitTicks(i == 0 ? 60 : 14);
				context.takeScreenshot("fjord-fahrt-" + i);
			}
			context.getInput().releaseKey(o -> o.keyUp);
			context.runOnClient(c -> c.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON));
			// Segel färben und als Item zurückbekommen.
			world.getServer().runOnServer(s -> {
				ServerLevel l = s.overworld();
				ServerPlayer p = l.players().getFirst();
				Longship ship = all(l, FjordEntities.LONGSHIP).getFirst();
				p.stopRiding();
				p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
				p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DYE.pick(DyeColor.BLUE)));
				ship.interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO);
				check("Segel ist blau", ship.sail() == DyeColor.BLUE);
				ship.ejectPassengers();
				for (int i = 0; i < 12 && !ship.isRemoved(); i++) ship.hurtServer(l, l.damageSources().playerAttack(p), 5);
				var drop = l.getEntitiesOfClass(ItemEntity.class, ship.getBoundingBox().inflate(4)).stream().map(ItemEntity::getItem).filter(i -> i.is(FjordItems.LONGSHIP)).findFirst();
				check("Item merkt sich die Segelfarbe", drop.isPresent() && drop.get().get(DataComponents.BASE_COLOR) == DyeColor.BLUE);
			});
			// Sprung und Blas ohne Boot.
			run(world, "kill @e[type=!player]", "gamemode spectator @a", "tp @a 0 -47 20 0 20");
			for (int i = 0; i < 4; i++) run(world, "summon " + N + "orca " + (i * 4 - 6) + " -53 " + (34 + i * 2) + " {PersistenceRequired:1b}");
			boolean leapt = until(context, world, 700, l -> all(l, FjordEntities.ORCA).stream().anyMatch(o -> o.getY() > -49.2));
			check("Orcas springen", leapt);
			world.getServer().runOnServer(s -> all(s.overworld(), FjordEntities.ORCA).stream().max(Comparator.comparingDouble(Entity::getY)).ifPresent(o -> StormCheck.run(s, "tp @a " + (o.getX() + 7) + " -47.5 " + o.getZ() + " 90 5")));
			context.waitTicks(3);
			context.takeScreenshot("fjord-sprung");
		}
	}

	// ---------- Rentier ----------

	private static double ride(ClientGameTestContext context, TestSingleplayerContext world, int x) {
		world.getServer().runOnServer(s -> {
			Reindeer deer = all(s.overworld(), FjordEntities.REINDEER).getFirst();
			ServerPlayer p = s.overworld().players().getFirst();
			p.stopRiding();
			deer.teleportTo(x, -59, -8);
			deer.setYRot(0);
			StormCheck.run(s, "tp @a " + x + " -59 -8 0 0");
		});
		// Erst muss der Client vom Absteigen wissen, sonst behält er seine alte Stelle.
		context.waitTicks(5);
		world.getServer().runOnServer(s -> {
			Reindeer deer = all(s.overworld(), FjordEntities.REINDEER).getFirst();
			deer.setYRot(0);
			s.overworld().players().getFirst().startRiding(deer, true, false);
		});
		context.waitTicks(20);
		context.getInput().holdKey(o -> o.keyUp);
		context.waitTicks(20);
		double from = context.computeOnClient(c -> c.player.getVehicle().getZ());
		context.waitTicks(40);
		double to = context.computeOnClient(c -> c.player.getVehicle().getZ());
		context.takeScreenshot("fjord-ritt-" + x);
		OUT.append("      Ritt bei ").append(x).append(" von ").append(from).append(" bis ").append(to).append(", Tempo ").append(world.getServer().computeOnServer(s -> all(s.overworld(), FjordEntities.REINDEER).getFirst().getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED)).doubleValue()).append('\n');
		context.getInput().releaseKey(o -> o.keyUp);
		return (to - from) / 2;
	}

	private static void animals(ClientGameTestContext context) {
		try (TestSingleplayerContext world = CaravanCheck.flat(context)) {
			run(world, "time set 6000", "gamerule spawn_mobs false", "fill -10 -60 -12 -1 -60 60 snow", "summon " + N + "reindeer 5 -60 0 {Tame:0b,PersistenceRequired:1b}", "tp @a 5 -60 -3 0 10", "gamemode survival @a", "difficulty peaceful");
			world.getServer().runOnServer(s -> {
				ServerLevel l = s.overworld();
				ServerPlayer p = l.players().getFirst();
				Reindeer deer = all(l, FjordEntities.REINDEER).getFirst();
				p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(FjordBlocks.TROLL_MOSS, 12));
				for (int i = 0; i < 9; i++) deer.mobInteract(p, InteractionHand.MAIN_HAND);
				OUT.append("      Zutrauen nach neunmal Trollmoos ").append(deer.getTemper()).append(", übrig ").append(p.getMainHandItem().getCount()).append('\n');
				check("Trollmoos beruhigt", deer.getTemper() >= 100);
				p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
				deer.mobInteract(p, InteractionHand.MAIN_HAND);
				check("Aufgestiegen", p.getVehicle() == deer);
			});
			check("Wird beim Reiten zahm", until(context, world, 900, l -> {
				Reindeer deer = all(l, FjordEntities.REINDEER).getFirst();
				ServerPlayer p = l.players().getFirst();
				if (p.getVehicle() == null && !deer.isStanding()) p.startRiding(deer, true, false);
				return deer.isTamed();
			}));
			world.getServer().runOnServer(s -> all(s.overworld(), FjordEntities.REINDEER).getFirst().setItemSlot(EquipmentSlot.SADDLE, new ItemStack(Items.SADDLE)));
			double grass = ride(context, world, 8), snow = ride(context, world, -6);
			OUT.append("      Gras ").append(grass).append(", Schnee ").append(snow).append(" Blöcke je Sekunde\n");
			check("Auf Schnee deutlich schneller", snow > grass * 1.25);
			run(world, "gamemode creative @a", "tp @a 5 -60 -4 0 10", "kill @e[type=" + N + "reindeer]", "summon " + N + "reindeer 4 -60 0 {Tame:1b}", "summon " + N + "reindeer 6 -60 0 {Tame:1b,CustomName:\"Rudolf\"}");
			context.waitTicks(10);
			world.getServer().runOnServer(s -> {
				ServerPlayer p = s.overworld().players().getFirst();
				p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(FjordBlocks.TROLL_MOSS, 12));
				for (Reindeer d : all(s.overworld(), FjordEntities.REINDEER)) {
					d.setHealth(d.getMaxHealth());
					d.mobInteract(p, InteractionHand.MAIN_HAND);
				}
			});
			check("Bekommen Nachwuchs", until(context, world, 400, l -> all(l, FjordEntities.REINDEER).stream().anyMatch(Reindeer::isBaby)));
			check("Immer der Nase nach", until(context, world, 60, l -> done(l, "red_nose")));
			shot(context, world, "familie", 5, -58.5, -4, 0, 12);
			run(world, "time set 18000");
			shot(context, world, "nase-nacht", 5, -58.5, -4, 0, 12);
		}
	}

	// ---------- Fundorte ----------

	private static void world(ClientGameTestContext context) {
		try (TestSingleplayerContext world = CaravanCheck.real(context)) {
			List<BlockPos> at = world.getServer().computeOnServer(s -> fjords(s.overworld(), 2, 4800));
			run(world, "gamerule advance_time false", "time set 3000", "gamemode spectator @a");
			int shots = 0;
			Set<String> seen = new HashSet<>();
			for (BlockPos p : at) {
				run(world, "tp @a " + p.getX() + " 130 " + p.getZ() + " 0 60");
				context.waitTicks(240);
				List<Entity> found = world.getServer().computeOnServer(s -> {
					ServerLevel l = s.overworld();
					List<Entity> out = new ArrayList<>(all(l, FjordEntities.TROLL));
					out.addAll(all(l, FjordEntities.TROLL_STATUE));
					out.addAll(all(l, FjordEntities.LONGSHIP));
					OUT.append("      bei ").append(p).append(": Trolle ").append(all(l, FjordEntities.TROLL).size()).append(", Statuen ").append(all(l, FjordEntities.TROLL_STATUE).size()).append(", Langboote ").append(all(l, FjordEntities.LONGSHIP).size())
						.append(", Rentiere ").append(all(l, FjordEntities.REINDEER).size()).append(", Orcas ").append(all(l, FjordEntities.ORCA).size()).append('\n');
					return out;
				});
				for (Entity e : found) {
					String kind = e.getType().toShortString();
					if (shots >= 9 || kind.equals("troll") && seen.contains("troll2") || kind.equals("troll_statue") && seen.contains(kind)) continue;
					seen.add(seen.contains(kind) ? kind + "2" : kind);
					Vec3 v = e.position(), back = Vec3.directionFromRotation(0, e.getYRot());
					if (kind.equals("troll")) {
						shot(context, world, "hoehle-innen-" + shots, v.x + back.x * 6, v.y + 2.2, v.z + back.z * 6, e.getYRot() + 180, 8);
						shot(context, world, "hoehle-aussen-" + shots, v.x + back.x * 20, v.y + 5, v.z + back.z * 20, e.getYRot() + 180, 8);
					} else {
						shot(context, world, kind + "-" + shots, v.x - 14, v.y + 9, v.z - 14, -45, 22);
					}
					shots++;
				}
			}
		}
	}

	private static void houses(ClientGameTestContext context) {
		try (TestSingleplayerContext world = CaravanCheck.real(context)) {
			List<BlockPos> at = world.getServer().computeOnServer(s -> fjords(s.overworld(), 2, 4800));
			run(world, "gamerule advance_time false", "time set 3000", "gamemode spectator @a");
			List<BlockPos> houses = world.getServer().computeOnServer(s -> {
				var set = s.overworld().registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.STRUCTURE);
				var house = set.getOrThrow(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.STRUCTURE, Ids.of("boathouse")));
				List<BlockPos> out = new ArrayList<>();
				for (BlockPos p : at) {
					var hit = s.overworld().getChunkSource().getGenerator().findNearestMapStructure(s.overworld(), net.minecraft.core.HolderSet.direct(house), p, 12, false);
					if (hit != null && !out.contains(hit.getFirst())) out.add(hit.getFirst());
				}
				return out;
			});
			OUT.append("      Bootshäuser ").append(houses).append('\n');
			check("Bootshaus gefunden", !houses.isEmpty());
			int i = 0;
			for (BlockPos h : houses) {
				run(world, "tp @a " + h.getX() + " 90 " + h.getZ() + " 0 60");
				context.waitTicks(160);
				for (int k = 0; k < 4; k++) {
					Vec3 d = Vec3.directionFromRotation(0, k * 90 + 45);
					shot(context, world, "bootshaus-" + i + "-" + k, h.getX() - d.x * 20, 74, h.getZ() - d.z * 20, k * 90 + 45, 18);
				}
				i++;
			}
		}
	}
}
