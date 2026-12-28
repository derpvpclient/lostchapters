package de.derpvpclient.lostchapters.gametest;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.ModEntities;
import de.derpvpclient.lostchapters.entity.Crane;
import de.derpvpclient.lostchapters.springs.SpringBlocks;
import de.derpvpclient.lostchapters.springs.SpringTags;
import de.derpvpclient.lostchapters.springs.Warmth;
import de.derpvpclient.lostchapters.springs.block.PaperLanternBlock;
import de.derpvpclient.lostchapters.springs.entity.FloatingLantern;
import de.derpvpclient.lostchapters.springs.entity.SpringEntities;
import de.derpvpclient.lostchapters.springs.entity.Tanuki;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Spieltests des Heiße-Quellen-Updates: "springs-look", "springs-bath", "springs-lantern", "springs-world". "springs-picture" macht nur Bilder einer Quelle am Abend. */
final class SpringCheck {
	private SpringCheck() {}

	private static final StringBuilder OUT = new StringBuilder();
	private static final String N = "lostchapters:";

	static void run(ClientGameTestContext context, String part) {
		OUT.setLength(0);
		try {
			switch (part) {
				case "look" -> look(context);
				case "bath" -> bath(context);
				case "lantern" -> lantern(context);
				case "world" -> world(context);
				case "picture" -> picture(context);
				default -> throw new IllegalArgumentException(part);
			}
		} finally {
			StormCheck.write("springs-" + part + ".txt", OUT);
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
		CaravanCheck.shot(context, world, "springs-" + name, x, y, z, yaw, pitch);
		run(world, "gamemode survival @a");
	}

	private static boolean until(ClientGameTestContext context, TestSingleplayerContext world, int ticks, Predicate<ServerLevel> done) {
		for (int t = 0; t < ticks; t += 10) {
			if (world.getServer().computeOnServer(s -> done.test(s.overworld()))) {
				OUT.append("      nach ").append(t).append(" Ticks\n");
				return true;
			}
			context.waitTicks(10);
		}
		return false;
	}

	private static <T extends Entity> List<T> all(ServerLevel level, EntityType<T> type) {
		return level.getEntities(type, new AABB(-40, -64, -40, 40, 200, 40), e -> true).stream().map(e -> (T) e).toList();
	}

	private static boolean done(TestSingleplayerContext world, String name) {
		return world.getServer().computeOnServer(s -> {
			var a = s.getAdvancements().get(Ids.of("springs/" + name));
			return a != null && s.getPlayerList().getPlayers().getFirst().getAdvancements().getOrStartProgress(a).isDone();
		});
	}

	/** Wiese mit einem Becken von 7 x 7, Rand auf y -51: außen eins tief, in der Mitte zwei, dort Quellstein. */
	private static TestSingleplayerContext pool(ClientGameTestContext context) {
		TestSingleplayerContext world = CaravanCheck.flat(context);
		run(world, "fill -30 -60 -30 30 -52 30 dirt", "fill -30 -51 -30 30 -51 30 grass_block", "fill -4 -53 -4 4 -51 4 stone", "fill -3 -51 -3 3 -51 3 water", "fill -1 -52 -1 1 -52 1 water", "setblock 0 -53 0 " + N + "spring_stone");
		context.waitTicks(40);
		return world;
	}

	private static void look(ClientGameTestContext context) {
		String still = "{NoAI:1b,Rotation:[160f,0f]}";
		try (TestSingleplayerContext world = pool(context)) {
			run(world, "summon " + N + "tanuki 8 -50 0 " + still, "summon " + N + "tanuki 10 -50 0 {NoAI:1b,Rotation:[200f,0f],equipment:{head:{id:\"minecraft:cherry_leaves\",count:1}}}", "summon " + N + "tanuki 11.5 -50 0 {NoAI:1b,Age:-24000,Rotation:[160f,0f]}",
				"summon fox 6 -50 0 " + still, "summon " + N + "crane 13.5 -50 0 {NoAI:1b,RedCrowned:1b,Rotation:[120f,0f]}", "summon " + N + "crane 15.5 -50 0 {NoAI:1b,Rotation:[120f,0f]}", "summon " + N + "crane 14.5 -50 1.5 {NoAI:1b,RedCrowned:1b,Age:-24000,Rotation:[120f,0f]}");
			for (int i = 0; i < 16; i++) {
				String c = DyeColor.byId(i).getSerializedName();
				run(world, "setblock " + (-20 + i) + " -50 12 " + N + c + "_paper_lantern", "setblock " + (-20 + i) + " -46 12 stone_bricks", "setblock " + (-20 + i) + " -47 12 " + N + c + "_paper_lantern[hanging=true,lit=true]");
			}
			run(world, "setblock 10 -50 8 " + N + "stone_lantern", "setblock 8 -50 8 lantern", "fill 12 -50 8 14 -48 8 " + N + "spring_stone", "fill 15 -50 8 17 -48 8 magma_block", "fill 18 -50 8 20 -48 8 andesite");
			context.waitTicks(80);
			shot(context, world, "tiere", 11, -48.8, -4, 0, 12);
			shot(context, world, "marderhund", 9.2, -49.6, -2.2, 0, 14);
			shot(context, world, "marderhund-seite", 5.8, -49.4, -1.8, -45, 14);
			shot(context, world, "kranich", 14.5, -49.2, -3, 0, 12);
			shot(context, world, "laternen", -12.5, -48, 4, 0, 5);
			shot(context, world, "laternen-nah", -16.5, -48.6, 9.3, 0, 0);
			shot(context, world, "bloecke", 13, -48.2, 3.4, 0, 14);
			run(world, "time set 18000");
			shot(context, world, "laternen-nacht", -12.5, -48, 4, 0, 5);
			run(world, "time set 5000", "gamemode creative @a", "tp @a 11 -50 -3 0 5");
			String[] items = {"raw_tanuki", "cooked_tanuki", "tanuki_spawn_egg", "white_paper_lantern", "red_paper_lantern", "cyan_paper_lantern", "stone_lantern", "spring_stone", "black_paper_lantern"};
			for (int i = 0; i < 9; i++) run(world, "item replace entity @a hotbar." + i + " with " + N + items[i]);
			run(world, "effect give @a lostchapters:warmth 100");
			context.waitTicks(10);
			context.getInput().pressKey(o -> o.keyToggleGui);
			context.waitTicks(10);
			context.takeScreenshot("springs-items");
		}
	}

	private static void bath(ClientGameTestContext context) {
		try (TestSingleplayerContext world = pool(context)) {
			check("Wasser im Becken ist heiß", world.getServer().computeOnServer(s -> BlockPos.betweenClosedStream(-3, -51, -3, 3, -51, 3).allMatch(p -> s.overworld().getBlockState(p).is(SpringBlocks.HOT_SPRING_WATER))));
			run(world, "gamerule natural_health_regeneration false", "difficulty normal", "gamemode survival @a", "effect clear @a", "tp @a 2.5 -51 -2.5 45 10");
			world.getServer().runOnServer(s -> s.getPlayerList().getPlayers().getFirst().setHealth(8));
			context.waitTicks(200);
			float alone = world.getServer().computeOnServer(s -> s.getPlayerList().getPlayers().getFirst().getHealth());
			OUT.append("      allein in 200 Ticks von 8 auf ").append(alone).append('\n');
			check("Quelle heilt langsam", alone >= 11 && alone <= 13);
			run(world, "summon " + N + "tanuki 6 -50 0 {PersistenceRequired:1b}", "summon " + N + "tanuki 0 -50 6 {PersistenceRequired:1b}");
			check("Marderhund badet", until(context, world, 700, l -> all(l, SpringEntities.TANUKI).stream().anyMatch(Tanuki::isBathing)));
			check("Marderhund setzt sich ein Blatt auf", until(context, world, 900, l -> all(l, SpringEntities.TANUKI).stream().anyMatch(t -> t.isBathing() && t.hasLeaf())));
			check("Badegesellschaft", until(context, world, 200, l -> done(l, "bath_company")));
			check("Wie neugeboren", until(context, world, 800, l -> done(l, "good_as_new")));
			Vec3 at = world.getServer().computeOnServer(s -> all(s.overworld(), SpringEntities.TANUKI).stream().filter(Tanuki::isBathing).findFirst().orElseThrow().position());
			OUT.append("      badet bei ").append(at).append('\n');
			shot(context, world, "bad", -5, -48, -6, -40, 25);
			shot(context, world, "bad-nah", at.x - 1.3, at.y + 0.5, at.z - 1.7, -38, 22);
			run(world, "tp @a 8 -50 8 0 0");
			context.waitTicks(20);
			world.getServer().runOnServer(s -> {
				ServerLevel l = s.overworld();
				ServerPlayer p = l.players().getFirst();
				check("Wärme hält draußen an: " + (p.hasEffect(Warmth.EFFECT) ? p.getEffect(Warmth.EFFECT).getDuration() : 0), p.hasEffect(Warmth.EFFECT) && p.getEffect(Warmth.EFFECT).getDuration() > 600);
				// Laub geben und zurücknehmen
				Tanuki t = all(l, SpringEntities.TANUKI).getFirst();
				boolean own = t.hasLeaf();
				p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.CHERRY_LEAVES, 2));
				t.mobInteract(p, InteractionHand.MAIN_HAND);
				check("Kirschlaub aufgesetzt (vorher eigenes: " + own + ")", t.getItemBySlot(EquipmentSlot.HEAD).is(Items.CHERRY_LEAVES) && p.getMainHandItem().getCount() == 1);
				p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
				p.setShiftKeyDown(true);
				t.mobInteract(p, InteractionHand.MAIN_HAND);
				p.setShiftKeyDown(false);
				check("Laub zurückgenommen", !t.hasLeaf());
				check("Eigenes Blatt fällt nicht als Laubblock", l.getEntitiesOfClass(ItemEntity.class, new AABB(-20, -60, -20, 20, -40, 20)).stream().allMatch(i -> i.getItem().is(Items.CHERRY_LEAVES)));
			});
			check("Blatt vor dem Kopf", done(world, "leaf_hat"));
			// Quellstein weg: das Wasser kühlt ab. Quellstein hin: es wird wieder heiß.
			run(world, "setblock 0 -53 0 stone");
			check("Wasser kühlt ab", until(context, world, 300, l -> BlockPos.betweenClosedStream(-3, -51, -3, 3, -51, 3).allMatch(p -> l.getBlockState(p).is(Blocks.WATER))));
			run(world, "setblock 0 -53 0 " + N + "spring_stone");
			check("Wasser wird wieder heiß", until(context, world, 300, l -> BlockPos.betweenClosedStream(-3, -51, -3, 3, -51, 3).allMatch(p -> l.getBlockState(p).is(SpringBlocks.HOT_SPRING_WATER))));
			// Kraniche im Regen
			run(world, "weather rain", "kill @e[type=" + N + "tanuki]", "tp @a 10 -50 4 -90 10");
			for (int i = 0; i < 4; i++) run(world, "summon " + N + "crane " + (15 + i % 2 * 2) + " -50 " + (3 + i / 2 * 2) + " {RedCrowned:1b,PersistenceRequired:1b}");
			check("Kraniche tanzen gemeinsam im Regen", until(context, world, 1200, l -> all(l, ModEntities.CRANE).stream().filter(c -> ((Crane) c).danceTicks > 0).count() >= 3));
			Vec3 crane = world.getServer().computeOnServer(s -> all(s.overworld(), ModEntities.CRANE).getFirst().position());
			shot(context, world, "tanz", crane.x - 4, -48.6, crane.z - 3, -50, 12);
			check("Tanz im Regen", done(world, "rain_dance"));
		}
	}

	private static boolean done(ServerLevel level, String name) {
		var a = level.getServer().getAdvancements().get(Ids.of("springs/" + name));
		return a != null && level.players().getFirst().getAdvancements().getOrStartProgress(a).isDone();
	}

	private static void use(ServerPlayer p, BlockPos pos, ItemStack stack) {
		p.setItemInHand(InteractionHand.MAIN_HAND, stack);
		p.gameMode.useItemOn(p, p.level(), stack, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
	}

	private static void lantern(ClientGameTestContext context) {
		BlockPos a = new BlockPos(6, -50, 0), hung = new BlockPos(8, -48, 0), roofed = new BlockPos(6, -50, 6);
		try (TestSingleplayerContext world = pool(context)) {
			run(world, "gamemode survival @a", "tp @a 7 -50 -3 0 10", "setblock 6 -50 0 " + N + "red_paper_lantern", "setblock 8 -47 0 stone", "setblock 8 -48 0 " + N + "blue_paper_lantern[hanging=true]", "fill 3 -44 3 10 -44 10 stone", "setblock 6 -50 6 " + N + "lime_paper_lantern", "setblock 12 -50 0 oak_fence");
			world.getServer().runOnServer(s -> {
				ServerPlayer p = s.getPlayerList().getPlayers().getFirst();
				use(p, a, new ItemStack(Items.FLINT_AND_STEEL));
				use(p, hung, new ItemStack(Items.TORCH, 3));
				use(p, roofed, new ItemStack(Items.FIRE_CHARGE, 1));
				check("Freistehende Laterne hebt ab", s.overworld().getBlockState(a).isAir() && all(s.overworld(), SpringEntities.FLOATING_LANTERN).stream().anyMatch(e -> e.getColor() == DyeColor.RED));
				check("Hängende Laterne leuchtet und bleibt", s.overworld().getBlockState(hung).is(SpringBlocks.PAPER_LANTERNS.get(DyeColor.BLUE)) && s.overworld().getBlockState(hung).getValue(PaperLanternBlock.LIT));
				check("Fackel nicht verbraucht, Feuerkugel schon", p.getMainHandItem().isEmpty());
			});
			check("Errungenschaft Aufsteigen", done(world, "lift_off"));
			check("Unter der Decke hängt sie sich fest", until(context, world, 300, l -> BlockPos.betweenClosedStream(3, -45, 3, 10, -45, 10).anyMatch(q -> l.getBlockState(q).is(SpringBlocks.PAPER_LANTERNS.get(DyeColor.LIME)))));
			world.getServer().runOnServer(s -> all(s.overworld(), SpringEntities.FLOATING_LANTERN).forEach(e -> OUT.append("      schwebt: ").append(e.getColor()).append(' ').append(e.position()).append('\n')));
			// An die Leine und an den Zaun
			world.getServer().runOnServer(s -> {
				ServerLevel l = s.overworld();
				ServerPlayer p = l.players().getFirst();
				all(l, SpringEntities.FLOATING_LANTERN).forEach(Entity::discard);
				l.setBlockAndUpdate(a, SpringBlocks.PAPER_LANTERNS.get(DyeColor.ORANGE).defaultBlockState());
				use(p, a, new ItemStack(Items.FLINT_AND_STEEL));
				FloatingLantern f = all(l, SpringEntities.FLOATING_LANTERN).getFirst();
				p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.LEAD, 2));
				p.interactOn(f, InteractionHand.MAIN_HAND, Vec3.ZERO);
				check("Leine hält die Laterne", f.isLeashed() && f.getLeashHolder() == p);
			});
			context.waitTicks(100);
			world.getServer().runOnServer(s -> {
				FloatingLantern f = all(s.overworld(), SpringEntities.FLOATING_LANTERN).getFirst();
				ServerPlayer p = s.getPlayerList().getPlayers().getFirst();
				OUT.append("      über dem Spieler: ").append(f.position().subtract(p.position())).append('\n');
				StormCheck.run(s, "tp @a 12 -50 -2 0 10");
			});
			context.waitTicks(40);
			world.getServer().runOnServer(s -> use(s.getPlayerList().getPlayers().getFirst(), new BlockPos(12, -50, 0), new ItemStack(Items.LEAD)));
			check("Bleib doch noch", until(context, world, 200, l -> done(l, "tied_down")));
			context.waitTicks(100);
			world.getServer().runOnServer(s -> {
				FloatingLantern f = all(s.overworld(), SpringEntities.FLOATING_LANTERN).getFirst();
				OUT.append("      über dem Zaun: ").append(f.position()).append('\n');
				check("Hängt ruhig über dem Zaun", f.isLeashed() && Math.abs(f.getX() - 12.5) < 1.5 && f.getY() > -48.5 && f.getY() < -45);
				check("Umgebung wird beleuchtet", BlockPos.betweenClosedStream(BlockPos.containing(f.position()).offset(-1, -1, -1), BlockPos.containing(f.position()).offset(1, 1, 1)).anyMatch(q -> s.overworld().getBlockState(q).is(SpringBlocks.LANTERN_GLOW)));
			});
			run(world, "time set 13400");
			context.waitTicks(20);
			shot(context, world, "leine", 9, -48.6, -4, -40, 2);
			world.getServer().runOnServer(s -> {
				ServerPlayer p = s.getPlayerList().getPlayers().getFirst();
				all(s.overworld(), SpringEntities.FLOATING_LANTERN).getFirst().hurtServer(s.overworld(), s.overworld().damageSources().playerAttack(p), 1);
			});
			check("Schein verschwindet", until(context, world, 100, l -> BlockPos.betweenClosedStream(8, -50, -4, 16, -42, 4).noneMatch(q -> l.getBlockState(q).is(SpringBlocks.LANTERN_GLOW))));
			check("Laterne fällt als Item", world.getServer().computeOnServer(s -> s.overworld().getEntitiesOfClass(ItemEntity.class, new AABB(0, -60, -10, 25, -30, 12)).stream().anyMatch(i -> i.getItem().is(SpringBlocks.PAPER_LANTERNS.get(DyeColor.ORANGE).asItem()))));
			// Lichterfest
			run(world, "kill @e[type=item]", "tp @a 0 -50 -12 0 0", "time set 13000");
			for (int k = 0; k < 3; k++) {
				int round = k;
				world.getServer().runOnServer(s -> {
					ServerLevel l = s.overworld();
					for (int i = 0; i < 16; i++) {
						BlockPos p = new BlockPos(-14 + i * 2 - round % 2, -50, 6 + (i * 7 + round * 5) % 13);
						l.setBlockAndUpdate(p, SpringBlocks.PAPER_LANTERNS.get(DyeColor.byId(i)).defaultBlockState());
						use(l.players().getFirst(), p, new ItemStack(Items.FLINT_AND_STEEL));
					}
				});
				context.waitTicks(70);
			}
			world.getServer().runOnServer(s -> OUT.append("      schweben: ").append(all(s.overworld(), SpringEntities.FLOATING_LANTERN).size()).append('\n'));
			check("Lichterfest", done(world, "festival"));
			shot(context, world, "lichterfest", 0, -49, -10, 0, -14);
			shot(context, world, "lichterfest-oben", -14, -42, -6, -30, 4);
			// Kerze läuft ab
			run(world, "kill @e[type=" + N + "floating_lantern]", "summon " + N + "floating_lantern 0 -45 8 {Color:\"pink\",Burnt:2380}");
			check("Laterne erlischt", until(context, world, 100, l -> all(l, SpringEntities.FLOATING_LANTERN).isEmpty()));
		}
	}

	private static void world(ClientGameTestContext context) {
		try (TestSingleplayerContext world = CaravanCheck.real(context)) {
			var server = world.getServer();
			BlockPos near = server.computeOnServer(s -> {
				ServerLevel level = s.overworld();
				Map<String, Integer> share = new TreeMap<>();
				int all = 0;
				BlockPos best = null;
				for (int x = -12000; x < 12000; x += 96) for (int z = -12000; z < 12000; z += 96) {
					var biome = level.getUncachedBiome(x, 80, z);
					share.merge(biome.unwrapKey().orElseThrow().identifier().getPath(), 1, Integer::sum);
					all++;
					if (biome.is(SpringTags.HOT_SPRINGS) && (best == null || best.distSqr(BlockPos.ZERO) > (double) x * x + (double) z * z)) best = new BlockPos(x, 0, z);
				}
				for (String k : new String[] {"hot_springs", "forest", "jungle", "bamboo_jungle", "birch_forest", "savanna", "plains"}) OUT.append("      ").append(k).append(' ').append(share.getOrDefault(k, 0) * 1000 / all / 10.0).append(" %\n");
				return best;
			});
			check("Biom gefunden: " + near, near != null);
			if (near == null) return;
			ResourceKey<Structure> key = ResourceKey.create(Registries.STRUCTURE, Ids.of("hot_spring_shrine"));
			BlockPos from = near;
			for (int i = 0; i < 2; i++) {
				BlockPos start = from;
				BlockPos at = server.computeOnServer(s -> {
					var holder = s.registryAccess().lookupOrThrow(Registries.STRUCTURE).getOrThrow(key);
					var hit = s.overworld().getChunkSource().getGenerator().findNearestMapStructure(s.overworld(), HolderSet.direct(holder), start, 60, false);
					if (hit == null) return null;
					BlockPos c = hit.getFirst();
					return s.overworld().getChunk(c.getX() >> 4, c.getZ() >> 4).getStartForStructure(holder.value()).getBoundingBox().getCenter();
				});
				check("Schrein " + i + " gefunden: " + at, at != null);
				if (at == null) return;
				from = at.offset(1200, 0, 900);
				int x = at.getX(), z = at.getZ();
				run(world, "gamemode spectator @a", "tp @a " + x + " 120 " + z + " 0 40");
				context.waitTicks(400);
				int y = server.computeOnServer(s -> s.overworld().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x + 12, z + 12));
				shot(context, world, "schrein-" + i + "-oben", x, y + 32, z - 34, 0, 42);
				for (int k = 0; k < 4; k++) shot(context, world, "schrein-" + i + "-" + k, x + (k % 2 == 0 ? 13 : -13), y + 7, z + (k < 2 ? 13 : -13), k == 0 ? 135 : k == 1 ? -135 : k == 2 ? 45 : -45, 20);
				BlockPos pool = server.computeOnServer(s -> {
					ServerLevel l = s.overworld();
					Map<String, Integer> found = new TreeMap<>();
					int pools = 0;
					BlockPos best = null;
					for (BlockPos p : BlockPos.betweenClosed(x - 96, 60, z - 96, x + 96, 130, z + 96)) {
						var b = l.getBlockState(p);
						String n = BuiltInRegistries.BLOCK.getKey(b.getBlock()).toString();
						if (n.startsWith("lostchapters") || n.contains("bamboo") || n.contains("mangrove")) found.merge(n, 1, Integer::sum);
						if (b.is(SpringBlocks.SPRING_STONE) && (best == null || p.distSqr(at) < best.distSqr(at))) best = p.immutable();
					}
					OUT.append("      ").append(found).append("\n      Wesen ").append(CaravanCheck.around(l, at, 96)).append('\n');
					return best;
				});
				check("Quelle in der Nähe: " + pool, pool != null);
				if (pool == null) continue;
				shot(context, world, "quelle-" + i + "-a", pool.getX() - 10, pool.getY() + 8, pool.getZ() - 10, -45, 28);
				shot(context, world, "quelle-" + i + "-b", pool.getX() + 9, pool.getY() + 5, pool.getZ() + 9, 135, 18);
				run(world, "time set 13200");
				shot(context, world, "schrein-" + i + "-abend", x, y + 3, z + 16, 180, 8);
				shot(context, world, "quelle-" + i + "-abend", pool.getX() + 8, pool.getY() + 4, pool.getZ() - 8, 45, 14);
				run(world, "time set 5000");
				shot(context, world, "quelle-" + i + "-oben", pool.getX(), pool.getY() + 26, pool.getZ() - 24, 0, 45);
			}
		}
	}

	/** Quelle neben einem Schrein in der Testwelt, abends mit badenden Marderhunden und aufsteigenden Laternen. */
	private static void picture(ClientGameTestContext context) {
		int x = 1191, y = 90, z = -58;
		try (TestSingleplayerContext world = CaravanCheck.real(context)) {
			run(world, "tp @a " + x + " 100 " + (z - 14));
			context.waitTicks(300);
			for (int i = 0; i < 5; i++) run(world, "summon " + N + "tanuki " + (x - 3 + i * 1.5) + " " + (y + 2) + " " + (z + (i % 2) * 2 - 1) + " {PersistenceRequired:1b}");
			context.waitTicks(600);
			String[] colours = {"red", "orange", "white", "yellow", "pink", "light_blue", "white", "red"};
			for (int i = 0; i < 32; i++) run(world, "summon " + N + "floating_lantern " + (x - 14 + i * 7 % 29) + " " + (y + 5 + i * 5 % 13) + " " + (z - 10 + i * 11 % 23) + " {Color:\"" + colours[i % 8] + "\"}");
			run(world, "time set 12900");
			shot(context, world, "abend-1", x + 9, y + 4, z + 9, 135, 6);
			shot(context, world, "abend-2", x - 9, y + 4, z + 9, -135, 6);
			shot(context, world, "abend-3", x + 5, y + 2.5, z + 6, 140, 16);
			shot(context, world, "abend-4", x - 9, y + 5, z - 9, -45, 8);
		}
	}
}
