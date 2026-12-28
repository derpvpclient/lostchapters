package de.derpvpclient.lostchapters.gametest;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.crow.CrowBlocks;
import de.derpvpclient.lostchapters.crow.CrowItems;
import de.derpvpclient.lostchapters.crow.CrowTags;
import de.derpvpclient.lostchapters.crow.block.CrowNestBlock;
import de.derpvpclient.lostchapters.crow.block.WindChimeBlock;
import de.derpvpclient.lostchapters.crow.entity.Crow;
import de.derpvpclient.lostchapters.crow.entity.CrowEntities;
import de.derpvpclient.lostchapters.crow.entity.Scarecrow;
import de.derpvpclient.lostchapters.crow.entity.Strawman;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Spieltests des Krähenfelder-Updates: "crow-look", "crow-life", "crow-strawman", "crow-world". */
final class CrowCheck {
	private CrowCheck() {}

	private static final StringBuilder OUT = new StringBuilder();

	static void run(ClientGameTestContext context, String part) {
		OUT.setLength(0);
		try {
			switch (part) {
				case "look" -> look(context);
				case "life" -> life(context);
				case "strawman" -> strawman(context);
				case "world" -> world(context);
				default -> throw new IllegalArgumentException(part);
			}
		} finally {
			StormCheck.write("crow-" + part + ".txt", OUT);
		}
	}

	private static void check(String what, boolean ok) {
		OUT.append(ok ? "OK    " : "FEHLT ").append(what).append('\n');
	}

	private static void shot(ClientGameTestContext context, TestSingleplayerContext world, String name, double x, double y, double z, double yaw, double pitch) {
		CaravanCheck.shot(context, world, "crow-" + name, x, y, z, yaw, pitch);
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
		return level.getEntities(type, new AABB(-40, -64, -40, 40, -20, 40), Entity::isAlive).stream().map(e -> (T) e).toList();
	}

	private static ServerPlayer player(ServerLevel level) {
		return level.players().getFirst();
	}

	private static boolean done(ServerLevel level, String name) {
		var a = level.getServer().getAdvancements().get(Ids.of("crow/" + name));
		return a != null && player(level).getAdvancements().getOrStartProgress(a).isDone();
	}

	// ---------- Aussehen ----------

	private static void look(ClientGameTestContext context) {
		String n = "lostchapters:", still = "{NoAI:1b,OnGround:1b,Rotation:[160f,0f]}";
		try (TestSingleplayerContext world = CaravanCheck.flat(context)) {
			world.getServer().runOnServer(s -> {
				StormCheck.run(s, "fill -30 -61 -30 30 -61 30 grass_block", "summon " + n + "crow 0 -60 0 " + still, "summon " + n + "crow 1.2 -60 0 {NoAI:1b,OnGround:1b,Rotation:[230f,0f],equipment:{mainhand:{id:\"minecraft:emerald\"}}}", "summon " + n + "crow 2.2 -60 0 {NoAI:1b,OnGround:1b,Age:-24000,Rotation:[160f,0f]}",
					"summon " + n + "crow 0.6 -58.4 1.5 {NoAI:1b,NoGravity:1b,Rotation:[120f,0f]}", "summon chicken -1.2 -60 0 " + still, "summon parrot -2.2 -60 0 " + still,
					"summon " + n + "scarecrow 5 -60 2 {Rotation:[180f,0f]}", "summon " + n + "strawman 7.5 -60 2 {NoAI:1b,Rotation:[180f,0f]}",
					"summon " + n + "scarecrow 10 -60 2 {Rotation:[180f,0f],equipment:{head:{id:\"" + n + "straw_hat\"},chest:{id:\"leather_chestplate\"},mainhand:{id:\"iron_hoe\"}}}",
					"summon " + n + "scarecrow 12.5 -60 2 {Rotation:[180f,0f],equipment:{head:{id:\"carved_pumpkin\"},chest:{id:\"iron_chestplate\"},legs:{id:\"iron_leggings\"},feet:{id:\"iron_boots\"}}}", "summon armor_stand 15 -60 2 {Rotation:[180f,0f]}");
				String[] chimes = {"bamboo", "copper", "amethyst"};
				StormCheck.run(s, "fill -12 -57 2 -6 -57 2 oak_planks");
				for (int i = 0; i < 3; i++) StormCheck.run(s, "setblock " + (-11 + i * 2) + " -58 2 " + n + chimes[i] + "_wind_chime");
				StormCheck.run(s, "setblock -12 -60 1 " + n + "crow_nest[full=true]", "setblock -10 -60 1 " + n + "crow_nest", "fill -8 -60 6 0 -60 10 " + n + "wild_grain", "fill 1 -60 6 5 -60 10 wheat[age=7]", "fill -20 -60 6 -14 -57 6 " + n + "straw_thatch", "fill -13 -60 6 -10 -57 6 " + n + "reed_thatch",
					"fill -20 -60 4 -14 -60 4 " + n + "straw_thatch_stairs[facing=south]", "fill -20 -60 2 -14 -60 2 " + n + "straw_thatch_slab");
			});
			context.waitTicks(40);
			shot(context, world, "kraehen", 0.3, -60, -3.2, 0, 8);
			shot(context, world, "scheuchen", 10, -60.2, -5, 0, 0);
			shot(context, world, "bloecke", -11, -59.5, -3.5, 0, 8);
			shot(context, world, "windspiele", -9, -59.6, -0.6, 0, -5);
			shot(context, world, "korn", -1, -57, 2, 0, 28);
			// Nah heran: stehen beide wirklich gleich da?
			shot(context, world, "zwillinge", 6.2, -60.2, -1.6, 0, 0);
			world.getServer().runOnServer(s -> {
				ServerPlayer p = player(s.overworld());
				StormCheck.run(s, "gamemode creative @a", "tp @a 20 -60 0 0 0", "item replace entity @a armor.head with " + n + "straw_hat");
				Crow crow = all(s.overworld(), CrowEntities.CROW).stream().filter(c -> !c.isBaby()).findFirst().orElseThrow();
				crow.tame(p);
				crow.setNoAi(false);
				crow.teleportTo(20, -60, 1);
				p.setShiftKeyDown(true);
				crow.mobInteract(p, InteractionHand.MAIN_HAND);
				p.setShiftKeyDown(false);
				String[] items = {"scarecrow", "straw_hat", "raw_crow", "cooked_crow", "bamboo_wind_chime", "copper_wind_chime", "amethyst_wind_chime", "crow_spawn_egg", "strawman_spawn_egg"};
				for (int i = 0; i < 9; i++) StormCheck.run(s, "item replace entity @a hotbar." + i + " with " + n + items[i]);
			});
			context.runOnClient(c -> c.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_FRONT));
			context.waitTicks(20);
			context.takeScreenshot("crow-hut");
			context.runOnClient(c -> c.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON));
			context.getInput().pressKey(o -> o.keyToggleGui);
			context.waitTicks(10);
			context.takeScreenshot("crow-items");
		}
	}

	// ---------- Krähe ----------

	private static void life(ClientGameTestContext context) {
		String n = "lostchapters:";
		try (TestSingleplayerContext world = CaravanCheck.flat(context)) {
			world.getServer().runOnServer(s -> StormCheck.run(s, "gamemode spectator @a", "tp @a 0 -50 -25 0 40", "fill -30 -61 -30 30 -61 30 grass_block", "fill -3 -61 -3 3 -61 3 farmland[moisture=7]", "fill -3 -60 -3 3 -60 3 wheat[age=1]",
				"setblock 12 -60 0 oak_log", "setblock 12 -59 0 " + n + "crow_nest", "summon " + n + "crow 6 -60 6", "summon " + n + "crow 7 -60 6", "summon " + n + "crow 7 -60 7"));
			check("Krähen fressen Saat", until(context, world, 1600, l -> BlockPos.betweenClosedStream(-3, -60, -3, 3, -60, 3).anyMatch(p -> l.getBlockState(p).isAir())));
			world.getServer().runOnServer(s -> StormCheck.run(s, "fill -3 -61 -3 3 -61 3 farmland[moisture=7]", "fill -3 -60 -3 3 -60 3 wheat[age=1]", "setblock 0 -60 0 air", "summon " + n + "scarecrow 0 -60 0 {equipment:{head:{id:\"" + n + "straw_hat\"}}}", "summon item 9 -60 3 {Item:{id:\"minecraft:gold_nugget\",count:3},PickupDelay:0}"));
			check("Krähe stiehlt Goldklumpen", until(context, world, 1200, l -> all(l, CrowEntities.CROW).stream().anyMatch(c -> c.getMainHandItem().is(Items.GOLD_NUGGET))));
			check("und versteckt ihn im Nest", until(context, world, 1600, l -> l.getBlockState(new BlockPos(12, -59, 0)).getValue(CrowNestBlock.FULL)));
			context.waitTicks(1200);
			world.getServer().runOnServer(s -> {
				ServerLevel l = s.overworld();
				check("Vogelscheuche mit Hut schützt das Feld", BlockPos.betweenClosedStream(-3, -60, -3, 3, -60, 3).filter(p -> l.getBlockState(p).isAir()).count() == 1);
				// Nackte Scheuche als Sitzplatz, Nest ausräumen
				StormCheck.run(s, "kill @e[type=" + n + "scarecrow]", "kill @e[type=item]", "fill -3 -60 -3 3 -60 3 air", "summon " + n + "scarecrow 0 -60 0 {Rotation:[180f,0f]}", "summon " + n + "strawman 3 -60 0 {Rotation:[180f,0f],PersistenceRequired:1b}");
			});
			check("Krähe setzt sich auf die Vogelscheuche", until(context, world, 2400, l -> all(l, CrowEntities.SCARECROW).getFirst().isVehicle()));
			context.waitTicks(600);
			world.getServer().runOnServer(s -> check("aber nie auf den Strohmann", !all(s.overworld(), CrowEntities.STRAWMAN).getFirst().isVehicle()));
			OUT.append("      auf der Scheuche: ").append((int) world.getServer().computeOnServer(s -> all(s.overworld(), CrowEntities.SCARECROW).getFirst().getPassengers().size())).append('\n');
			shot(context, world, "sitzt", 1.5, -59.6, -5, 0, 4);
			tame(context, world);
		}
	}

	private static void tame(ClientGameTestContext context, TestSingleplayerContext world) {
		String n = "lostchapters:";
		world.getServer().runOnServer(s -> {
			ServerLevel l = s.overworld();
			StormCheck.run(s, "kill @e[type=!player]", "gamemode survival @a", "tp @a 11 -60 -1 0 0", "summon " + n + "crow 13 -60 0");
			BlockPos nest = new BlockPos(12, -59, 0);
			ServerPlayer p = player(l);
			l.getBlockState(nest).useWithoutItem(l, p, new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(nest), net.minecraft.core.Direction.UP, nest, false));
			check("Goldklumpen aus dem Nest", p.getInventory().contains(new ItemStack(Items.GOLD_NUGGET)) && done(l, "nest_egg"));
			Crow crow = all(l, CrowEntities.CROW).getFirst();
			p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WHEAT_SEEDS, 64));
			for (int i = 0; i < 60 && !crow.isTame(); i++) crow.mobInteract(p, InteractionHand.MAIN_HAND);
			check("Krähe gezähmt", crow.isTame() && done(l, "tame_crow"));
			p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.SWEET_BERRIES, 4));
			crow.mobInteract(p, InteractionHand.MAIN_HAND);
			p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
			p.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
			StormCheck.run(s, "clear @a");
		});
		check("Krähe bringt ein Fundstück", until(context, world, 1200, l -> done(l, "crow_gift")));
		context.waitTicks(40);
		world.getServer().runOnServer(s -> {
			ServerLevel l = s.overworld();
			ServerPlayer p = player(l);
			OUT.append("      im Inventar: ").append(p.getInventory().getNonEquipmentItems().stream().filter(i -> !i.isEmpty()).toList()).append(", am Boden: ").append(all(l, net.minecraft.world.entity.EntityTypes.ITEM).stream().map(ItemEntity::getItem).toList()).append('\n');
			Crow crow = all(l, CrowEntities.CROW).getFirst();
			p.setItemSlot(EquipmentSlot.HEAD, new ItemStack(CrowItems.STRAW_HAT));
			p.setShiftKeyDown(true);
			crow.mobInteract(p, InteractionHand.MAIN_HAND);
			p.setShiftKeyDown(false);
			check("Krähe auf dem Hut", crow.isOnHat() && done(l, "crow_on_hat"));
		});
		context.waitTicks(40);
		world.getServer().runOnServer(s -> {
			ServerLevel l = s.overworld();
			Crow crow = all(l, CrowEntities.CROW).getFirst();
			check("sitzt oben, unverletzt", crow.isOnHat() && crow.getY() > player(l).getY() + 1.8 && crow.getHealth() == crow.getMaxHealth());
			player(l).setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
		});
		context.waitTicks(5);
		world.getServer().runOnServer(s -> check("Hut ab, Krähe ab", !all(s.overworld(), CrowEntities.CROW).getFirst().isOnHat()));
	}

	// ---------- Strohmann ----------

	private static void strawman(ClientGameTestContext context) {
		String n = "lostchapters:";
		try (TestSingleplayerContext world = CaravanCheck.flat(context)) {
			world.getServer().runOnServer(s -> StormCheck.run(s, "fill -30 -61 -30 30 -61 30 grass_block", "gamemode survival @a", "tp @a 0 -60 -12 0 0", "summon " + n + "strawman 0 -60 4 {Rotation:[180f,0f],PersistenceRequired:1b}", "setblock 6 -57 -6 oak_planks", "setblock 6 -58 -6 " + n + "copper_wind_chime"));
			context.waitTicks(100);
			world.getServer().runOnServer(s -> {
				Strawman m = all(s.overworld(), CrowEntities.STRAWMAN).getFirst();
				check("Tagsüber steht er still", !m.isAwake() && m.distanceToSqr(0, -60, 4) < 1);
				StormCheck.run(s, "time set 15000");
			});
			context.waitTicks(100);
			context.takeScreenshot("crow-strohmann-angesehen");
			world.getServer().runOnServer(s -> {
				Strawman m = all(s.overworld(), CrowEntities.STRAWMAN).getFirst();
				check("Nachts wach, aber angesehen erstarrt", m.isAwake() && m.distanceToSqr(0, -60, 4) < 1);
				StormCheck.run(s, "tp @a 0 -60 0.5 0 0");
			});
			context.waitTicks(10);
			context.takeScreenshot("crow-strohmann-augen");
			world.getServer().runOnServer(s -> StormCheck.run(s, "tp @a 0 -60 -12 180 0"));
			context.waitTicks(50);
			double[] z = {0};
			world.getServer().runOnServer(s -> {
				ServerLevel l = s.overworld();
				Strawman m = all(l, CrowEntities.STRAWMAN).getFirst();
				z[0] = m.getZ();
				check("Weggesehen: er kommt näher", m.getZ() < 2);
				check("Windspiel warnt mit Redstone", l.getBlockState(new BlockPos(6, -58, -6)).getValue(WindChimeBlock.POWERED));
				StormCheck.run(s, "tp @a 0 -60 -12 0 0");
			});
			context.waitTicks(4);
			world.getServer().runOnServer(s -> z[0] = all(s.overworld(), CrowEntities.STRAWMAN).getFirst().getZ());
			context.waitTicks(40);
			context.takeScreenshot("crow-strohmann-nah");
			world.getServer().runOnServer(s -> {
				check("Hingesehen: er steht wieder", Math.abs(all(s.overworld(), CrowEntities.STRAWMAN).getFirst().getZ() - z[0]) < 0.3);
				StormCheck.run(s, "tp @a 0 -60 -12 180 0");
			});
			check("Von hinten schlägt er zu", until(context, world, 200, l -> player(l).getHealth() < player(l).getMaxHealth()));
			world.getServer().runOnServer(s -> {
				ServerLevel l = s.overworld();
				ServerPlayer p = player(l);
				p.setHealth(20);
				StormCheck.run(s, "tp @a ~ ~ ~ facing entity @e[type=" + n + "strawman,limit=1]");
				Strawman m = all(l, CrowEntities.STRAWMAN).getFirst();
				m.hurtServer(l, l.damageSources().playerAttack(p), 100);
				check("Besiegt", m.isDeadOrDying() && done(l, "strawman"));
			});
			context.waitTicks(30);
			world.getServer().runOnServer(s -> {
				ServerLevel l = s.overworld();
				OUT.append("      Beute: ").append(all(l, net.minecraft.world.entity.EntityTypes.ITEM).stream().map(ItemEntity::getItem).toList()).append(player(l).getInventory().getNonEquipmentItems().stream().filter(i -> !i.isEmpty()).toList()).append('\n');
				// Vogelscheuche abbauen: beim zweiten Schlag kommt alles zurück.
				StormCheck.run(s, "kill @e[type=item]", "clear @a", "summon " + n + "scarecrow 10 -60 10 {equipment:{head:{id:\"" + n + "straw_hat\"}}}");
				Scarecrow c = all(l, CrowEntities.SCARECROW).getFirst();
				c.hurtServer(l, l.damageSources().playerAttack(player(l)), 1);
				check("Erster Schlag wackelt nur", c.isAlive());
				c.hurtServer(l, l.damageSources().playerAttack(player(l)), 1);
				var items = all(l, net.minecraft.world.entity.EntityTypes.ITEM).stream().map(ItemEntity::getItem).toList();
				check("Zweiter Schlag gibt Scheuche und Hut zurück", c.isRemoved() && items.stream().anyMatch(i -> i.is(CrowItems.SCARECROW)) && items.stream().anyMatch(i -> i.is(CrowItems.STRAW_HAT)));
			});
		}
	}

	// ---------- Welt ----------

	private static int ground(TestSingleplayerContext world, int x, int z) {
		return world.getServer().computeOnServer(s -> s.overworld().getHeight(Heightmap.Types.OCEAN_FLOOR, x, z));
	}

	private static void world(ClientGameTestContext context) {
		try (TestSingleplayerContext world = CaravanCheck.real(context)) {
			BlockPos at = world.getServer().computeOnServer(s -> {
				ServerLevel level = s.overworld();
				Map<String, Integer> share = new TreeMap<>();
				int all = 0;
				for (int x = -16000; x < 16000; x += 128) for (int z = -16000; z < 16000; z += 128) {
					share.merge(level.getUncachedBiome(x, 80, z).unwrapKey().orElseThrow().identifier().getPath(), 1, Integer::sum);
					all++;
				}
				for (String k : new String[] {"crow_fields", "plains", "storm_highlands", "beaver_river", "dappled_forest"}) OUT.append("      ").append(k).append(' ').append(share.getOrDefault(k, 0) * 1000 / all / 10.0).append(" %\n");
				var farm = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getOrThrow(ResourceKey.create(Registries.STRUCTURE, Ids.of("abandoned_farm")));
				var found = level.getChunkSource().getGenerator().findNearestMapStructure(level, net.minecraft.core.HolderSet.<Structure>direct(farm), BlockPos.ZERO, 100, false);
				check("Verlassener Hof gefunden", found != null);
				if (found == null) return BlockPos.ZERO;
				OUT.append("      Hof bei ").append(found.getFirst()).append('\n');
				return found.getFirst();
			});
			world.getServer().runOnServer(s -> StormCheck.run(s, "tp @a " + (at.getX() + 8) + " 110 " + (at.getZ() + 8)));
			context.waitTicks(200);
			int x = at.getX() + 8, z = at.getZ() + 8;
			int y = world.getServer().computeOnServer(s -> {
				ServerLevel l = s.overworld();
				int[] n = {0, 0, 0};
				AABB box = new AABB(x - 24, -64, z - 24, x + 24, 320, z + 24);
				n[0] = l.getEntitiesOfClass(Scarecrow.class, box).size();
				n[1] = l.getEntitiesOfClass(Strawman.class, box).size();
				n[2] = l.getEntitiesOfClass(Crow.class, box).size();
				OUT.append("      Vogelscheuchen ").append(n[0]).append(", Strohmänner ").append(n[1]).append(", Krähen ").append(n[2]).append('\n');
				check("Zwei Vogelscheuchen und ein Strohmann", n[0] == 2 && n[1] == 1);
				check("im Biom Krähenfelder", l.getBiome(new BlockPos(x, 70, z)).is(CrowTags.CROW_FIELDS));
				return l.getHeight(Heightmap.Types.OCEAN_FLOOR, x + 1, z - 1);
			});
			for (int i = 0; i < 4; i++) shot(context, world, "hof-" + i, x + new int[] {0, 34, 0, -34}[i], y + 14, z + new int[] {-34, 0, 34, 0}[i], i * 90, 22);
			shot(context, world, "hof-oben", x, y + 46, z - 20, 0, 68);
			// Auf Augenhöhe: der Weg zum Hof, dann das Feld in der Dämmerung und nachts.
			shot(context, world, "weg", x + 24, ground(world, x + 24, z), z + 0.5, 90, 4);
			shot(context, world, "feld", x + 40, ground(world, x + 40, z + 14) + 1, z + 14, 110, 6);
			world.getServer().runOnServer(s -> StormCheck.run(s, "time set 12800"));
			context.waitTicks(20);
			shot(context, world, "abend", x + 24, ground(world, x + 24, z), z + 0.5, 90, 4);
			var man = world.getServer().computeOnServer(s -> s.overworld().getEntitiesOfClass(Strawman.class, new AABB(x - 24, -64, z - 24, x + 24, 320, z + 24)).getFirst().position());
			for (int i = 0; i < 4; i++) shot(context, world, "strohmann-" + i, man.x + new int[] {4, 0, -4, 0}[i], man.y + 0.2, man.z + new int[] {0, 4, 0, -4}[i], new int[] {90, 180, -90, 0}[i], 2);
		}
	}
}
