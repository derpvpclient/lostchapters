package de.derpvpclient.lostchapters.gametest;

import de.derpvpclient.lostchapters.ModBlocks;
import de.derpvpclient.lostchapters.ModEntities;
import de.derpvpclient.lostchapters.beaver.BeaverBlocks;
import de.derpvpclient.lostchapters.beaver.BeaverTags;
import de.derpvpclient.lostchapters.beaver.block.DamBlock;
import de.derpvpclient.lostchapters.beaver.block.MusselBedBlock;
import de.derpvpclient.lostchapters.beaver.entity.BeaverEntities;
import de.derpvpclient.lostchapters.beaver.entity.LogChestRaft;
import de.derpvpclient.lostchapters.beaver.entity.LogRaft;
import de.derpvpclient.lostchapters.beaver.entity.Otter;
import de.derpvpclient.lostchapters.entity.Beaver;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Spieltests des Biberfluss-Updates: "beaver-look", "beaver-build", "beaver-life", "beaver-world". */
final class BeaverCheck {
	private BeaverCheck() {}

	private static final StringBuilder OUT = new StringBuilder();

	static void run(ClientGameTestContext context, String part) {
		OUT.setLength(0);
		try {
			switch (part) {
				case "look" -> look(context);
				case "build" -> build(context);
				case "gnaw" -> gnaw(context);
				case "both" -> both(context);
				case "life" -> life(context);
				case "world" -> world(context);
				default -> throw new IllegalArgumentException(part);
			}
		} finally {
			StormCheck.write("beaver-" + part + ".txt", OUT);
		}
	}

	private static void check(String what, boolean ok) {
		OUT.append(ok ? "OK    " : "FEHLT ").append(what).append('\n');
	}

	private static void shot(ClientGameTestContext context, TestSingleplayerContext world, String name, double x, double y, double z, double yaw, double pitch) {
		world.getServer().runOnServer(s -> StormCheck.run(s, "gamemode spectator @a"));
		CaravanCheck.shot(context, world, "beaver-" + name, x, y, z, yaw, pitch);
		world.getServer().runOnServer(s -> StormCheck.run(s, "gamemode survival @a"));
	}

	/** Hochebene mit einem elf Blöcke breiten, drei Blöcke tiefen Fluss entlang z. Wasseroberfläche bei y -51. */
	private static TestSingleplayerContext river(ClientGameTestContext context) {
		TestSingleplayerContext world = CaravanCheck.flat(context);
		world.getServer().runOnServer(s -> StormCheck.run(s, "gamerule spawn_mobs false", "fill -30 -60 -30 30 -52 -1 dirt", "fill -30 -60 0 30 -52 30 dirt", "fill -30 -51 -30 30 -51 30 grass_block", "fill -5 -53 -30 5 -51 30 water", "fill -5 -54 -30 5 -54 30 gravel",
			"fill -5 -60 -31 5 -51 -31 stone", "fill -5 -60 31 5 -51 31 stone"));
		return world;
	}

	private static void look(ClientGameTestContext context) {
		String still = "{NoAI:1b,Rotation:[160f,0f]}", n = "lostchapters:";
		try (TestSingleplayerContext world = river(context)) {
			world.getServer().runOnServer(s -> {
				StormCheck.run(s, "summon " + n + "beaver -9 -50 0 " + still, "summon " + n + "beaver -11 -50 0 {NoAI:1b,Rotation:[160f,0f],equipment:{mainhand:{id:\"minecraft:oak_log\",count:3}}}", "summon " + n + "beaver -13 -50 0 {NoAI:1b,Age:-24000,Rotation:[160f,0f]}",
					"summon " + n + "otter -15 -50 0 " + still, "summon " + n + "otter -16.5 -50 0 {NoAI:1b,Age:-24000,Rotation:[160f,0f]}", "summon cat -18 -50 0 " + still, "summon wolf -7 -50 0 " + still,
					"summon " + n + "log_raft 0 -50.6 2 {Rotation:[160f,0f]}", "summon " + n + "log_chest_raft 3 -50.6 2 {Rotation:[200f,0f]}", "summon oak_boat -3 -50.6 2 {Rotation:[160f,0f]}");
				String[] woods = {"oak", "birch", "spruce", "alder"};
				for (int i = 0; i < 4; i++) StormCheck.run(s, "setblock " + (8 + i * 2) + " -50 4 " + n + "gnawed_" + woods[i] + "_log", "setblock " + (8 + i * 2) + " -49 4 " + (i == 3 ? n : "") + woods[i] + "_log", "setblock " + (8 + i * 2) + " -50 0 " + n + "mussel_bed[mussels=" + (i + 1) + ",waterlogged=false]");
				for (int x = 7; x < 16; x += 1) StormCheck.run(s, "setblock " + x + " -50 7 " + n + "reeds[half=lower]", "setblock " + x + " -49 7 " + n + "reeds[half=upper]");
				for (int f = 0; f < 8; f++) StormCheck.run(s, "fill -5 -51 " + (8 + f * 2) + " 5 -51 " + (9 + f * 2) + " " + n + "rapids[flow=" + f + "]");
			});
			context.waitTicks(40);
			shot(context, world, "tiere", -11.5, -48.6, -5, 0, 14);
			shot(context, world, "biber", -11, -49.6, -2.6, 0, 8);
			shot(context, world, "otter", -15.5, -49.8, -2.2, 0, 14);
			shot(context, world, "flosse", 0, -48, -3, 0, 24);
			shot(context, world, "bloecke", 11, -48.4, -4, 0, 14);
			shot(context, world, "strom", 0, -43, 8, 0, 45);
			world.getServer().runOnServer(s -> StormCheck.run(s, "gamemode creative @a", "tp @a 11 -50 -3 0 5"));
			String[] items = {"log_raft", "raw_mussel", "cooked_mussel", "raw_otter", "cooked_otter", "reeds", "gnawed_oak_log", "otter_spawn_egg", "beaver_dam"};
			world.getServer().runOnServer(s -> {
				for (int i = 0; i < 9; i++) StormCheck.run(s, "item replace entity @a hotbar." + i + " with lostchapters:" + items[i]);
			});
			context.waitTicks(10);
			context.getInput().pressKey(o -> o.keyToggleGui);
			context.waitTicks(10);
			context.takeScreenshot("beaver-items");
		}
	}

	private static int count(ServerLevel level, Predicate<BlockState> what) {
		int n = 0;
		for (BlockPos p : BlockPos.betweenClosed(-29, -56, -29, 29, -40, 29)) if (what.test(level.getBlockState(p))) n++;
		return n;
	}

	private static boolean until(ClientGameTestContext context, TestSingleplayerContext world, int ticks, Predicate<ServerLevel> done) {
		for (int t = 0; t < ticks; t += 20) {
			if (world.getServer().computeOnServer(s -> done.test(s.overworld()))) {
				OUT.append("      nach ").append(t).append(" Ticks\n");
				return true;
			}
			context.waitTicks(20);
		}
		return false;
	}

	private static <T extends Entity> T one(ServerLevel level, EntityType<T> type) {
		return level.getEntities(type, new AABB(-30, -60, -30, 30, -30, 30), e -> true).stream().findFirst().orElseThrow();
	}

	private static void give(TestSingleplayerContext world, ItemStack stack) {
		world.getServer().runOnServer(s -> {
			ServerPlayer p = s.getPlayerList().getPlayers().getFirst();
			Beaver b = one(s.overworld(), ModEntities.BEAVER);
			p.setItemInHand(InteractionHand.MAIN_HAND, stack);
			b.mobInteract(p, InteractionHand.MAIN_HAND);
			OUT.append("      Plan ").append(b.getPlan() == null ? "keiner" : b.getPlan().size() + " Abschnitte, fehlen " + b.getPlan().missing(s.overworld()).size()).append(", Biber trägt ").append(b.getMainHandItem()).append(", Spieler behält ").append(p.getMainHandItem()).append('\n');
		});
	}

	private static void build(ClientGameTestContext context) {
		try (TestSingleplayerContext world = river(context)) {
			world.getServer().runOnServer(s -> StormCheck.run(s, "gamemode survival @a", "tp @a -9 -50 0 -90 20", "summon lostchapters:beaver -8 -50 1 {PersistenceRequired:1b}"));
			context.waitTicks(20);
			give(world, new ItemStack(Items.OAK_LOG, 4));
			context.waitTicks(200);
			shot(context, world, "bau-1", -9, -47, -8, -50, 25);
			world.getServer().runOnServer(s -> StormCheck.run(s, "tp @a -9 -50 0 -90 20"));
			give(world, new ItemStack(Items.BIRCH_LOG, 40));
			check("Damm fertig und staut", until(context, world, 1600, l -> count(l, b -> b.getBlock() instanceof DamBlock && b.getValue(DamBlock.HOLDS)) > 8));
			context.waitTicks(300);
			int[] pond = {0};
			world.getServer().runOnServer(s -> pond[0] = count(s.overworld(), b -> b.is(BeaverBlocks.POND_WATER)));
			OUT.append("      Stauwasser: ").append(pond[0]).append('\n');
			check("Teich hinter dem Damm", pond[0] > 100);
			check("Errungenschaft Dammbaumeister", done(world, "master_builder"));
			shot(context, world, "damm", -13, -40, 12, -140, 28);
			shot(context, world, "damm-nah", 2, -47, 7, 170, 25);
			shot(context, world, "teich", 6, -43, -16, 20, 28);
			// Burg
			world.getServer().runOnServer(s -> StormCheck.run(s, "tp @a -8 -48 -3 -90 20"));
			give(world, new ItemStack(Items.OAK_LOG, 64));
			check("Burg fertig", until(context, world, 3000, l -> {
				Beaver b = one(l, ModEntities.BEAVER);
				return b.getPlan() != null && b.getPlan().lodge && b.getPlan().finished;
			}));
			shot(context, world, "burg", -15, -42, -15, -50, 25);
			check("Errungenschaft Burg", done(world, "own_home"));
			// Loch: der Teich läuft aus, der Biber bessert aus.
			BlockPos hole = world.getServer().computeOnServer(s -> {
				ServerLevel l = s.overworld();
				check("Flussabwärts steigt nichts", BlockPos.betweenClosedStream(-20, -50, 6, 20, -50, 29).noneMatch(q -> l.getBlockState(q).is(BeaverBlocks.POND_WATER)));
				one(l, ModEntities.BEAVER).setNoAi(true);
				BlockPos p = BlockPos.betweenClosedStream(-4, -50, -29, 4, -50, 29).filter(q -> l.getBlockState(q).is(ModBlocks.BEAVER_DAM) && l.getBlockState(q).getValue(DamBlock.HOLDS)).map(BlockPos::immutable).findFirst().orElseThrow();
				l.destroyBlock(p, false);
				return p;
			});
			check("Teich läuft leer", until(context, world, 600, l -> count(l, b -> b.is(BeaverBlocks.POND_WATER)) == 0));
			world.getServer().runOnServer(s -> {
				Beaver b = one(s.overworld(), ModEntities.BEAVER);
				b.setNoAi(false);
				StormCheck.run(s, "place feature minecraft:birch -9 -50 " + hole.getZ(), "place feature minecraft:oak -12 -50 " + (hole.getZ() + 4), "clear @a", "tp @a -20 -50 -15");
			});
			check("Biber nagt einen Baum an", until(context, world, 4000, l -> count(l, b -> BeaverBlocks.GNAWING.containsValue(b.getBlock())) > 0));
			check("Damm ausgebessert", until(context, world, 2400, l -> count(l, b -> b.is(BeaverBlocks.POND_WATER)) > 60));
			shot(context, world, "genagt", -14, -48, hole.getZ() - 5, -45, 15);
		}
	}

	private static boolean done(TestSingleplayerContext world, String name) {
		return world.getServer().computeOnServer(s -> {
			var a = s.getAdvancements().get(de.derpvpclient.lostchapters.Ids.of("beaver/" + name));
			return a != null && s.getPlayerList().getPlayers().getFirst().getAdvancements().getOrStartProgress(a).isDone();
		});
	}

	/** Kurzer Weg zum Ausbessern: der Damm steht schon, ein Stück fehlt, Holz gibt es nur am Baum. */
	private static void gnaw(ClientGameTestContext context) {
		try (TestSingleplayerContext world = river(context)) {
			world.getServer().runOnServer(s -> {
				ServerLevel l = s.overworld();
				StormCheck.run(s, "gamemode survival @a", "tp @a -20 -50 -8 -60 15", "summon lostchapters:beaver -8 -50 1 {PersistenceRequired:1b}", "place feature minecraft:birch -10 -50 4", "place feature minecraft:oak -13 -50 7");
				var plan = de.derpvpclient.lostchapters.beaver.world.DamPlan.across(l, new BlockPos(0, -51, 0));
				plan.missing(l).forEach(part -> part.forEach(p -> l.setBlockAndUpdate(p, ModBlocks.BEAVER_DAM.defaultBlockState())));
				plan.complete(l);
				for (int y = -53; y <= -50; y++) l.setBlockAndUpdate(new BlockPos(1, y, 0), y == -50 ? net.minecraft.world.level.block.Blocks.AIR.defaultBlockState() : net.minecraft.world.level.block.Blocks.WATER.defaultBlockState());
				one(l, ModEntities.BEAVER).setWork(plan, ItemStack.EMPTY);
			});
			check("Biber nagt einen Baum an", until(context, world, 1600, l -> count(l, b -> BeaverBlocks.GNAWING.containsValue(b.getBlock())) > 0));
			world.getServer().runOnServer(s -> OUT.append("      Biber bei ").append(one(s.overworld(), ModEntities.BEAVER).position()).append(" mit ").append(one(s.overworld(), ModEntities.BEAVER).getMainHandItem()).append('\n'));
			shot(context, world, "genagt", -16, -49.5, 1, -60, 12);
			check("Damm ausgebessert", until(context, world, 1200, l -> l.getBlockState(new BlockPos(1, -50, 0)).is(ModBlocks.BEAVER_DAM)));
			check("Wasser gestaut", until(context, world, 400, l -> count(l, b -> b.is(BeaverBlocks.POND_WATER)) > 60));
		}
	}

	/** Damm und Burg stehen, dann fehlt ein Stück Damm: der Biber muss von der Burg zum Damm wechseln. */
	private static void both(ClientGameTestContext context) {
		try (TestSingleplayerContext world = river(context)) {
			world.getServer().runOnServer(s -> {
				ServerLevel l = s.overworld();
				StormCheck.run(s, "gamemode survival @a", "tp @a -9 -50 -3 -90 20", "summon lostchapters:beaver -8 -50 1 {PersistenceRequired:1b}");
				var plan = de.derpvpclient.lostchapters.beaver.world.DamPlan.across(l, new BlockPos(0, -51, 0));
				plan.missing(l).forEach(part -> part.forEach(p -> l.setBlockAndUpdate(p, ModBlocks.BEAVER_DAM.defaultBlockState())));
				plan.complete(l);
				one(l, ModEntities.BEAVER).setWork(plan, ItemStack.EMPTY);
			});
			context.waitTicks(200);
			give(world, new ItemStack(Items.OAK_LOG, 64));
			check("Burg fertig", until(context, world, 2400, l -> one(l, ModEntities.BEAVER).getPlan().finished && one(l, ModEntities.BEAVER).getPlan().lodge));
			world.getServer().runOnServer(s -> {
				ServerLevel l = s.overworld();
				OUT.append("      Biber bei ").append(one(l, ModEntities.BEAVER).position()).append(", Burg bei ").append(one(l, ModEntities.BEAVER).getPlan().middle()).append(", übrig: ").append(one(l, ModEntities.BEAVER).getMainHandItem()).append('\n');
				one(l, ModEntities.BEAVER).setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
				l.destroyBlock(new BlockPos(1, -50, 0), false);
				StormCheck.run(s, "clear @a", "tp @a -20 -50 -15", "place feature minecraft:birch -10 -50 4", "place feature minecraft:oak -13 -50 7");
			});
			for (int i = 0; i < 12; i++) {
				context.waitTicks(100);
				world.getServer().runOnServer(s -> {
					ServerLevel l = s.overworld();
					Beaver b = one(l, ModEntities.BEAVER);
					OUT.append("      bei ").append(b.position()).append(" Burg ").append(b.getPlan() == null ? "kein Plan" : b.getPlan().lodge + " fehlen " + b.getPlan().missing(l).size()).append(" trägt ").append(b.getMainHandItem()).append(" genagt ").append(count(l, q -> BeaverBlocks.GNAWING.containsValue(q.getBlock()))).append(' ')
						.append(l.getBlockState(new BlockPos(1, -50, 0))).append('\n');
				});
			}
			check("Damm ausgebessert", world.getServer().computeOnServer(s -> s.overworld().getBlockState(new BlockPos(1, -50, 0)).is(ModBlocks.BEAVER_DAM)));
			shot(context, world, "beides", -12, -44, 10, -150, 28);
		}
	}

	private static void life(ClientGameTestContext context) {
		try (TestSingleplayerContext world = river(context)) {
			world.getServer().runOnServer(s -> {
				StormCheck.run(s, "gamemode survival @a", "tp @a -7 -50 -12 -90 20", "summon lostchapters:otter 0 -52 -10 {PersistenceRequired:1b}", "fill -1 -53 -8 1 -53 -6 lostchapters:mussel_bed[mussels=4]");
				check("Muschelbank steht", s.overworld().getBlockState(new BlockPos(0, -53, -7)).is(BeaverBlocks.MUSSEL_BED));
				check("Rohe Muschel ist das Item der Muschelbank", BeaverBlocks.MUSSEL_BED.asItem() == de.derpvpclient.lostchapters.beaver.BeaverItems.RAW_MUSSEL);
			});
			check("Otter knackt eine Muschel", until(context, world, 1600, l -> one(l, BeaverEntities.OTTER).mode() == Otter.CRACKS));
			context.waitTicks(70);
			Vec3 at = world.getServer().computeOnServer(s -> one(s.overworld(), BeaverEntities.OTTER).position());
			OUT.append("      Otter bei ").append(at).append('\n');
			shot(context, world, "knackt", at.x, at.y - 0.3, at.z - 1.9, 0, 32);
			check("Eine Muschel weniger", world.getServer().computeOnServer(s -> BlockPos.betweenClosedStream(-1, -53, -8, 1, -53, -6).anyMatch(p -> s.overworld().getBlockState(p).is(BeaverBlocks.MUSSEL_BED) && s.overworld().getBlockState(p).getValue(MusselBedBlock.MUSSELS) < 4)));
			check("Otter treibt auf dem Rücken", until(context, world, 3000, l -> one(l, BeaverEntities.OTTER).mode() == Otter.FLOATS));
			context.waitTicks(40);
			at = world.getServer().computeOnServer(s -> one(s.overworld(), BeaverEntities.OTTER).position());
			shot(context, world, "treibt", at.x, at.y - 0.3, at.z - 1.9, 0, 32);
			world.getServer().runOnServer(s -> {
				ServerPlayer p = s.getPlayerList().getPlayers().getFirst();
				StormCheck.run(s, "tp @a -7 -50 -8 -90 20");
				p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.COD, 3));
				one(s.overworld(), BeaverEntities.OTTER).mobInteract(p, InteractionHand.MAIN_HAND);
				check("Fisch gefressen", p.getMainHandItem().getCount() == 2);
			});
			check("Otter bringt etwas", until(context, world, 1200, l -> done(world, "fishy_friendship")));
			world.getServer().runOnServer(s -> {
				ServerLevel l = s.overworld();
				OUT.append("      Otter bei ").append(one(l, BeaverEntities.OTTER).position()).append('\n');
				l.getEntitiesOfClass(ItemEntity.class, new AABB(-30, -60, -30, 30, -30, 30)).forEach(i -> OUT.append("      gebracht: ").append(i.getItem()).append('\n'));
				OUT.append("      im Beutel: ").append(l.players().getFirst().getInventory().getItem(1)).append('\n');
				// Floß in der Strömung
				StormCheck.run(s, "fill -5 -51 5 5 -51 28 lostchapters:rapids[flow=0]", "summon lostchapters:log_raft 0 -50.6 6");
			});
			context.waitTicks(60);
			world.getServer().runOnServer(s -> {
				LogRaft raft = one(s.overworld(), BeaverEntities.LOG_RAFT);
				OUT.append("      Floß bei ").append(raft.position()).append('\n');
				check("Strömung treibt das Floß", raft.getZ() > 10);
				raft.discard();
				StormCheck.run(s, "fill -5 -51 5 5 -51 28 water", "summon lostchapters:log_raft 0 -50.6 10", "summon lostchapters:beaver 2 -50 10");
				raft = one(s.overworld(), BeaverEntities.LOG_RAFT);
				ServerPlayer p = s.getPlayerList().getPlayers().getFirst();
				p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.CHEST));
				raft.interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO);
				LogChestRaft chest = one(s.overworld(), BeaverEntities.LOG_CHEST_RAFT);
				check("Truhe aufs Floß gestellt", p.getMainHandItem().isEmpty() && chest.getContainerSize() == 27);
				p.startRiding(chest);
				one(s.overworld(), ModEntities.BEAVER).startRiding(chest);
				check("Zwei Plätze neben der Truhe", chest.getPassengers().size() == 2);
			});
			context.waitTicks(50);
			check("Errungenschaft Alle an Bord", done(world, "all_aboard"));
			context.getInput().pressKey(o -> o.keyTogglePerspective);
			context.waitTicks(10);
			context.takeScreenshot("caravan-beaver-fahrt");
			context.getInput().holdKey(o -> o.keyUp);
			world.getServer().runOnServer(s -> StormCheck.run(s, "fill -5 -51 -28 5 -51 28 lostchapters:rapids[flow=0]"));
			context.waitTicks(60);
			context.getInput().releaseKey(o -> o.keyUp);
			world.getServer().runOnServer(s -> {
				LogChestRaft raft = one(s.overworld(), BeaverEntities.LOG_CHEST_RAFT);
				OUT.append("      gefahren bis ").append(raft.position()).append('\n');
				raft.getItemStacks().set(0, new ItemStack(Items.DIAMOND, 3));
				raft.destroy(s.overworld(), s.overworld().damageSources().generic());
				raft.discard();
			});
			context.waitTicks(5);
			world.getServer().runOnServer(s -> {
				Map<String, Integer> items = new TreeMap<>();
				s.overworld().getEntitiesOfClass(ItemEntity.class, new AABB(-30, -62, -32, 30, -30, 32)).forEach(i -> items.merge(i.getItem().getItem().toString(), i.getItem().getCount(), Integer::sum));
				// Der Spieler saß darauf und hebt sofort auf, was ihm vor die Füße fällt.
				var bag = s.getPlayerList().getPlayers().getFirst().getInventory();
				for (int i = 0; i < bag.getContainerSize(); i++) if (!bag.getItem(i).isEmpty()) items.merge(bag.getItem(i).getItem().toString(), bag.getItem(i).getCount(), Integer::sum);
				OUT.append("      Beute vom Floß: ").append(items).append('\n');
				check("Floß, Truhe und Inhalt fallen heraus", items.containsKey("lostchapters:log_raft") && items.containsKey("minecraft:chest") && items.containsKey("minecraft:diamond"));
			});
		}
	}

	private static void world(ClientGameTestContext context) {
		try (TestSingleplayerContext world = CaravanCheck.real(context)) {
			var server = world.getServer();
			server.runOnServer(s -> {
				ServerLevel level = s.overworld();
				Map<String, Integer> share = new TreeMap<>();
				for (int x = -12000; x < 12000; x += 96) for (int z = -12000; z < 12000; z += 96) share.merge(level.getUncachedBiome(x, 62, z).unwrapKey().orElseThrow().identifier().getPath(), 1, Integer::sum);
				share.forEach((k, v) -> {
					if (k.contains("river")) OUT.append(k).append(' ').append(v * 1000 / 62500 / 10.0).append(" %\n");
				});
			});
			ResourceKey<Structure> key = ResourceKey.create(Registries.STRUCTURE, de.derpvpclient.lostchapters.Ids.of("beaver_pond"));
			BlockPos from = BlockPos.ZERO;
			for (int i = 0; i < 3; i++) {
				BlockPos start = from;
				BlockPos at = server.computeOnServer(s -> {
					var holder = s.registryAccess().lookupOrThrow(Registries.STRUCTURE).getOrThrow(key);
					var hit = s.overworld().getChunkSource().getGenerator().findNearestMapStructure(s.overworld(), net.minecraft.core.HolderSet.direct(holder), start, 60, false);
					if (hit == null) return null;
					BlockPos c = hit.getFirst();
					return s.overworld().getChunk(c.getX() >> 4, c.getZ() >> 4).getStartForStructure(holder.value()).getBoundingBox().getCenter().atY(62);
				});
				check("Biberteich " + i + " gefunden: " + at, at != null);
				if (at == null) return;
				from = at.offset(1500, 0, 1500 * (i % 2 == 0 ? 1 : -1));
				int x = at.getX(), z = at.getZ();
				server.runOnServer(s -> StormCheck.run(s, "tp @a " + x + " 100 " + z + " 0 40"));
				context.waitTicks(400);
				shot(context, world, "teich-" + i + "-oben", x, 104, z - 38, 0, 52);
				shot(context, world, "teich-" + i + "-a", x - 18, 78, z - 18, -45, 34);
				shot(context, world, "teich-" + i + "-b", x + 14, 74, z + 14, 135, 30);
				server.runOnServer(s -> {
					Map<String, Integer> found = new TreeMap<>();
					for (BlockPos p : BlockPos.betweenClosed(x - 44, 48, z - 44, x + 44, 80, z + 44)) {
						var b = s.overworld().getBlockState(p);
						if (!b.isAir()) found.merge(BuiltInRegistries.BLOCK.getKey(b.getBlock()).getPath() + (b.getBlock() instanceof DamBlock && b.getValue(DamBlock.HOLDS) ? "_staut" : ""), 1, Integer::sum);
					}
					OUT.append("  Wesen ").append(CaravanCheck.around(s.overworld(), at.atY(62), 80)).append("\n  ").append(found).append('\n');
				});
			}
			// Eine Stromschnelle suchen
			BlockPos rapids = server.computeOnServer(s -> {
				ServerLevel l = s.overworld();
				for (int r = 0; r < 6000; r += 48) for (int a = 0; a < 24; a++) {
					int x = (int) (Math.cos(a * Math.PI / 12) * r), z = (int) (Math.sin(a * Math.PI / 12) * r);
					if (!l.getUncachedBiome(x, 62, z).is(BeaverTags.BEAVER_RIVER)) continue;
					l.getChunk(x >> 4, z >> 4);
					for (BlockPos p : BlockPos.betweenClosed(x & ~15, 62, z & ~15, x | 15, 62, z | 15)) if (l.getBlockState(p).is(BeaverBlocks.RAPIDS)) return p.immutable();
				}
				return null;
			});
			check("Stromschnelle gefunden: " + rapids, rapids != null);
			if (rapids == null) return;
			int x = rapids.getX(), z = rapids.getZ();
			server.runOnServer(s -> StormCheck.run(s, "tp @a " + x + " 90 " + z + " 0 40"));
			context.waitTicks(400);
			shot(context, world, "schnelle-oben", x, 100, z - 40, 0, 45);
			for (int i = 0; i < 4; i++) shot(context, world, "schnelle-" + i, x + 0.5, 66, z + 0.5, i * 90 + 20, 14);
		}
	}
}
