package de.derpvpclient.lostchapters.gametest;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.roots.RootBlocks;
import de.derpvpclient.lostchapters.roots.RootItems;
import de.derpvpclient.lostchapters.roots.RootTags;
import de.derpvpclient.lostchapters.roots.block.GlowTuberBlock;
import de.derpvpclient.lostchapters.roots.entity.EmberBeetle;
import de.derpvpclient.lostchapters.roots.entity.Mole;
import de.derpvpclient.lostchapters.roots.entity.RootEntities;
import de.derpvpclient.lostchapters.roots.entity.RootSpider;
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
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.AABB;

/** Prüft das Wurzelhöhlen-Update: -Ptest=roots-look, roots-mole, roots-spider oder roots-world. */
final class RootCheck {
	private RootCheck() {}

	private static final StringBuilder OUT = new StringBuilder();
	private static final String N = "lostchapters:";

	static void run(ClientGameTestContext context, String part) {
		OUT.setLength(0);
		try {
			switch (part) {
				case "look" -> look(context);
				case "mole" -> mole(context);
				case "spider" -> spider(context);
				case "world" -> world(context);
				default -> throw new IllegalArgumentException(part);
			}
		} finally {
			StormCheck.write("roots-" + part + ".txt", OUT);
		}
	}

	private static void check(String what, boolean ok) {
		OUT.append(ok ? "OK    " : "FEHLT ").append(what).append('\n');
	}

	private static void shot(ClientGameTestContext context, TestSingleplayerContext world, String name, double x, double y, double z, double yaw, double pitch) {
		CaravanCheck.shot(context, world, "roots-" + name, x, y, z, yaw, pitch);
	}

	private static boolean until(ClientGameTestContext context, TestSingleplayerContext world, int ticks, int step, Predicate<ServerLevel> done) {
		for (int t = 0; t < ticks; t += step) {
			if (world.getServer().computeOnServer(s -> done.test(s.overworld()))) {
				OUT.append("      nach ").append(t).append(" Ticks\n");
				return true;
			}
			context.waitTicks(step);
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
		var a = level.getServer().getAdvancements().get(Ids.of("roots/" + name));
		return a != null && player(level).getAdvancements().getOrStartProgress(a).isDone();
	}

	private static List<ItemStack> items(ServerLevel level) {
		return all(level, EntityTypes.ITEM).stream().map(ItemEntity::getItem).toList();
	}

	// ---------- Aussehen ----------

	private static void look(ClientGameTestContext context) {
		String still = "{NoAI:1b,OnGround:1b,Rotation:[150f,0f]}";
		try (TestSingleplayerContext world = CaravanCheck.flat(context)) {
			world.getServer().runOnServer(s -> {
				StormCheck.run(s, "fill -30 -61 -30 30 -61 30 grass_block", "summon " + N + "mole 0 -60 0 " + still, "summon " + N + "mole 1.3 -60 0 {NoAI:1b,OnGround:1b,Rotation:[215f,0f]}", "summon " + N + "mole 2.3 -60 0 {NoAI:1b,OnGround:1b,Age:-24000,Rotation:[160f,0f]}",
					"summon " + N + "ember_beetle -1.2 -59.4 -0.6 {NoAI:1b,NoGravity:1b,Rotation:[140f,0f]}", "summon rabbit 3.4 -60 0 " + still, "summon " + N + "root_spider -4 -60 0.5 " + still, "summon spider -6.5 -60 0.5 " + still,
					// Decke: eine Spinne auf der Lauer zwischen Wurzeln
					"fill 6 -55 -2 14 -54 6 " + N + "rootwood_log[axis=x]", "fill 6 -60 7 14 -54 7 " + N + "humus", "summon " + N + "root_spider 10 -55.8 2 {NoAI:1b,ceiling:-55f,Rotation:[180f,0f]}");
				for (int i = 0; i < 5; i++) StormCheck.run(s, "setblock " + (7 + i * 2 - (i > 1 ? 1 : 0)) + " -56 4 " + N + "root_strand[tip=false]", "setblock " + (7 + i * 2 - (i > 1 ? 1 : 0)) + " -57 4 " + N + "root_strand");
				String w = N + "rootwood_";
				StormCheck.run(s, "fill -20 -60 6 -18 -57 6 " + w + "log", "fill -17 -60 6 -15 -57 6 " + N + "glowing_root", "fill -14 -60 6 -12 -57 6 stripped_oak_log".replace("stripped_oak_log", N + "stripped_rootwood_log"), "fill -11 -60 6 -8 -57 6 " + w + "planks", "fill -7 -60 6 -5 -57 6 " + N + "humus",
					"setblock -20 -60 3 " + w + "door[half=lower,facing=south]", "setblock -20 -59 3 " + w + "door[half=upper,facing=south]", "setblock -18 -60 3 " + w + "trapdoor[open=true,facing=north]", "setblock -17 -60 3 " + w + "stairs[facing=south]", "setblock -16 -60 3 " + w + "slab", "setblock -15 -60 3 " + w + "fence",
					"setblock -14 -60 3 " + w + "fence_gate", "setblock -13 -60 3 " + w + "shelf[facing=north]", "setblock -12 -60 3 " + w + "sign[rotation=8]", "setblock -10 -60 3 " + w + "log[axis=z]", "setblock -9 -60 3 " + N + "glowing_root[axis=z]", "setblock -11 -58 4 " + w + "planks", "setblock -11 -59 4 " + w + "hanging_sign[rotation=8]");
				for (int a = 0; a < 3; a++) StormCheck.run(s, "setblock " + (-7 + a) + " -60 3 " + N + "glow_tuber[age=" + a + "]", "setblock " + (-7 + a) + " -58 5 " + N + "glow_tuber[age=" + a + ",facing=north]");
				StormCheck.run(s, "setblock -3 -60 3 " + N + "molehill", "setblock -2 -60 5 " + N + "molehill", "setblock -1 -60 3 " + N + "ember_beetle_jar", "setblock 0 -58 3 oak_planks", "setblock 0 -59 3 " + N + "ember_beetle_jar[hanging=true]", "setblock 1 -60 3 lantern");
			});
			context.waitTicks(40);
			shot(context, world, "tiere", 0.7, -60.9, -2.2, 0, 16);
			shot(context, world, "kaefer", -1.2, -60.4, -2.0, 0, 16);
			shot(context, world, "spinnen", -5, -59.6, -3.6, 0, 12);
			shot(context, world, "lauer", 10.5, -59.2, -1.5, 0, -30);
			shot(context, world, "bloecke", -14.5, -59.8, -3, 0, 6);
			shot(context, world, "kleinkram", -3, -59.6, -0.6, 0, 12);
			world.getServer().runOnServer(s -> StormCheck.run(s, "time set 18000"));
			shot(context, world, "nacht", -8, -58.8, -4, 12, 8);
			world.getServer().runOnServer(s -> {
				StormCheck.run(s, "time set 6000", "gamemode creative @a", "clear @a");
				String[] items = {"grub", "cooked_grub", "raw_mole", "cooked_mole", "glow_tuber", "root_strand", "molehill", "ember_beetle_jar", "rootwood_door"};
				for (int i = 0; i < 9; i++) StormCheck.run(s, "item replace entity @a hotbar." + i + " with " + N + items[i]);
				String[] more = {"mole_spawn_egg", "ember_beetle_spawn_egg", "root_spider_spawn_egg", "rootwood_sign", "rootwood_hanging_sign", "glowing_root", "humus", "rootwood_shelf", "rootwood_log"};
				for (int i = 0; i < 9; i++) StormCheck.run(s, "item replace entity @a inventory." + (18 + i) + " with " + N + more[i]);
			});
			context.getInput().pressKey(o -> o.keyInventory);
			context.waitTicks(10);
			context.takeScreenshot("roots-items");
		}
	}

	// ---------- Maulwurf, Glutkäfer, Pflanzen ----------

	private static void mole(ClientGameTestContext context) {
		try (TestSingleplayerContext world = CaravanCheck.flat(context)) {
			BlockPos ore = new BlockPos(9, -59, 3);
			world.getServer().runOnServer(s -> {
				ServerLevel l = s.overworld();
				// Ein Hügel aus Erde und Stein mit Erz darin, daneben gebaute Mauer, die er stehen lassen muss.
				StormCheck.run(s, "gamemode survival @a", "tp @a 0 -60 -3 0 0", "fill -30 -61 -30 30 -61 30 grass_block", "fill 3 -60 -3 14 -57 8 stone", "fill 3 -60 0 6 -57 6 dirt", "setblock 9 -59 3 iron_ore", "fill 6 -60 -3 6 -57 2 oak_planks", "summon " + N + "mole 0.5 -60 0.5");
				ServerPlayer p = player(l);
				Mole m = all(l, RootEntities.MOLE).getFirst();
				p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(RootItems.GRUB, 3));
				m.mobInteract(p, InteractionHand.MAIN_HAND);
				check("Engerling gefressen, er gräbt los", m.isDigging() && p.getMainHandItem().getCount() == 2 && done(l, "feed_mole"));
				m.mobInteract(p, InteractionHand.MAIN_HAND);
				check("Unterwegs nimmt er keinen zweiten", p.getMainHandItem().getCount() == 2);
			});
			context.waitTicks(25);
			CaravanCheck.shot(context, world, "roots-graebt", 0.2, -59.6, -4, -25, 14);
			world.getServer().runOnServer(s -> StormCheck.run(s, "gamemode survival @a", "tp @a 0 -60 -3 0 0"));
			check("Er meldet das Erz", until(context, world, 600, 10, l -> all(l, RootEntities.MOLE).getFirst().mode() == Mole.POINTING));
			world.getServer().runOnServer(s -> {
				ServerLevel l = s.overworld();
				Mole m = all(l, RootEntities.MOLE).getFirst();
				check("steht direkt daneben, Erz ist noch da", m.blockPosition().distManhattan(ore) == 1 && l.getBlockState(ore).is(Blocks.IRON_ORE));
				check("Bretter unversehrt", BlockPos.betweenClosedStream(6, -60, -3, 6, -57, 2).allMatch(q -> l.getBlockState(q).is(Blocks.OAK_PLANKS)));
				check("Errungenschaft Erz", done(l, "mole_ore"));
				OUT.append("      Gang: ").append(BlockPos.betweenClosedStream(3, -60, -3, 14, -57, 8).filter(q -> l.getBlockState(q).isAir()).count()).append(" Blöcke, Leben ").append(m.getHealth()).append('\n');
				BlockPos at = m.blockPosition();
				StormCheck.run(s, "gamemode spectator @a", "setblock " + at.getX() + " " + (at.getY() + 1) + " " + (at.getZ() - 2) + " " + "air", "fill " + (at.getX() - 1) + " " + at.getY() + " " + (at.getZ() - 3) + " " + (at.getX() + 1) + " " + (at.getY() + 1) + " " + (at.getZ() - 1) + " air", "setblock " + (at.getX() - 1) + " " + at.getY() + " " + (at.getZ() - 2) + " " + N + "glow_tuber[age=2]");
				StormCheck.run(s, "tp @a " + (at.getX() + 0.5) + " " + (at.getY() - 0.9) + " " + (at.getZ() - 1.9) + " 0 20");
			});
			context.waitTicks(15);
			context.takeScreenshot("roots-zeigt");
			gifts(context, world);
			small(context, world);
		}
	}

	private static void gifts(ClientGameTestContext context, TestSingleplayerContext world) {
		world.getServer().runOnServer(s -> {
			ServerLevel l = s.overworld();
			StormCheck.run(s, "gamemode survival @a", "clear @a", "kill @e[type=!player]", "fill -30 -60 -30 30 -50 30 air", "tp @a -8 -60 -8 0 0");
			Mole m = RootEntities.MOLE.create(l, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
			// Alter Freund, dessen Fundstück fällig ist.
			var tag = net.minecraft.world.level.storage.TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING, l.registryAccess());
			m.saveWithoutId(tag);
			tag.store("friend", net.minecraft.core.UUIDUtil.CODEC, player(l).getUUID());
			tag.putInt("gift", 0);
			m.load(net.minecraft.world.level.storage.TagValueInput.create(net.minecraft.util.ProblemReporter.DISCARDING, l.registryAccess(), tag.buildResult()));
			m.snapTo(-8, -60, -4, 0, 0);
			l.addFreshEntity(m);
			var table = l.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, Ids.of("gameplay/mole_finds")));
			OUT.append("      Fundtabelle: ").append(table == net.minecraft.world.level.storage.loot.LootTable.EMPTY ? "leer" : "da").append('\n');
		});
		check("Er taucht ein", until(context, world, 1200, 5, l -> all(l, RootEntities.MOLE).getFirst().mode() == Mole.BURIED));
		context.waitTicks(6);
		CaravanCheck.shot(context, world, "roots-taucht", world.getServer().computeOnServer(s -> all(s.overworld(), RootEntities.MOLE).getFirst().getX()), -60.2,
			world.getServer().computeOnServer(s -> all(s.overworld(), RootEntities.MOLE).getFirst().getZ()) - 2.4, 0, 24);
		world.getServer().runOnServer(s -> StormCheck.run(s, "gamemode survival @a", "tp @a -8 -60 -8 0 0"));
		check("und bringt ein Fundstück", until(context, world, 1500, 10, l -> done(l, "mole_gift")));
		context.waitTicks(40);
		world.getServer().runOnServer(s -> OUT.append("      ").append(player(s.overworld()).getInventory().getNonEquipmentItems().stream().filter(i -> !i.isEmpty()).toList()).append(items(s.overworld())).append('\n'));
		world.getServer().runOnServer(s -> {
			ServerLevel l = s.overworld();
			// Nachwuchs mit Leuchtknollen
			StormCheck.run(s, "kill @e[type=!player]", "summon " + N + "mole -8 -60 -6", "summon " + N + "mole -7 -60 -6");
			ServerPlayer p = player(l);
			p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(RootBlocks.GLOW_TUBER, 4));
			for (Mole m : all(l, RootEntities.MOLE)) m.mobInteract(p, InteractionHand.MAIN_HAND);
		});
		check("Leuchtknollen: ein Junges", until(context, world, 400, 10, l -> all(l, RootEntities.MOLE).stream().anyMatch(Mole::isBaby)));
	}

	private static void small(ClientGameTestContext context, TestSingleplayerContext world) {
		world.getServer().runOnServer(s -> {
			ServerLevel l = s.overworld();
			StormCheck.run(s, "kill @e[type=!player]", "clear @a", "tp @a 0 -60 -3 0 0", "summon " + N + "ember_beetle 0 -58.5 0");
			ServerPlayer p = player(l);
			p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GLASS_BOTTLE));
			EmberBeetle b = all(l, RootEntities.EMBER_BEETLE).getFirst();
			b.interact(p, InteractionHand.MAIN_HAND, b.position());
			check("Glutkäfer im Glas", p.getMainHandItem().is(RootBlocks.BEETLE_JAR.asItem()) && b.isRemoved() && done(l, "beetle_jar"));
			StormCheck.run(s, "setblock 3 -60 0 " + N + "ember_beetle_jar", "clear @a");
			p.setShiftKeyDown(true);
			BlockPos jar = new BlockPos(3, -60, 0);
			l.getBlockState(jar).useWithoutItem(l, p, new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(jar), net.minecraft.core.Direction.UP, jar, false));
			p.setShiftKeyDown(false);
			check("und wieder frei, Flasche zurück", l.getBlockState(jar).isAir() && p.getInventory().contains(new ItemStack(Items.GLASS_BOTTLE)) && all(l, RootEntities.EMBER_BEETLE).size() == 1);
			// Leuchtknolle wächst nur auf gutem Boden, Strang lässt sich beklettern
			StormCheck.run(s, "setblock 6 -61 0 " + N + "humus", "setblock 6 -60 0 " + N + "glow_tuber", "setblock 8 -61 0 stone", "setblock 8 -60 0 " + N + "glow_tuber", "gamerule random_tick_speed 1000", "fill 10 -52 0 10 -52 0 oak_log", "setblock 10 -53 0 " + N + "root_strand");
			check("Strang zum Klettern", l.getBlockState(new BlockPos(10, -53, 0)).is(net.minecraft.tags.BlockTags.CLIMBABLE));
		});
		check("Leuchtknolle wächst auf Humus", until(context, world, 400, 10, l -> l.getBlockState(new BlockPos(6, -60, 0)).getValue(GlowTuberBlock.AGE) == 2));
		world.getServer().runOnServer(s -> {
			ServerLevel l = s.overworld();
			check("nicht auf Stein", l.getBlockState(new BlockPos(8, -60, 0)).getValue(GlowTuberBlock.AGE) == 0);
			StormCheck.run(s, "gamerule random_tick_speed 3", "kill @e[type=item]", "setblock 6 -60 0 air destroy", "summon " + N + "mole 5 -60 5", "summon " + N + "ember_beetle 5 -59 5");
			for (Entity e : l.getEntities((Entity) null, new AABB(-40, -64, -40, 40, -20, 40), e -> e instanceof Mole || e instanceof EmberBeetle)) e.kill(l);
			int grubs = 0;
			for (int i = 0; i < 200; i++) {
				var drops = net.minecraft.world.level.block.Block.getDrops(RootBlocks.HUMUS.defaultBlockState(), l, new BlockPos(0, -61, 0), null, null, ItemStack.EMPTY);
				if (drops.stream().anyMatch(d -> d.is(RootItems.GRUB))) grubs++;
			}
			OUT.append("      Engerlinge in 200 Humus: ").append(grubs).append(", Beute: ").append(items(l)).append('\n');
			check("Humus gibt manchmal Engerlinge", grubs > 10 && grubs < 60);
			check("Rohes Maulwurffleisch", items(l).stream().anyMatch(i -> i.is(RootItems.RAW_MOLE)));
		});
	}

	// ---------- Wurzelspinne ----------

	private static RootSpider spider(ServerLevel level) {
		return all(level, RootEntities.ROOT_SPIDER).getFirst();
	}

	private static void spider(ClientGameTestContext context) {
		try (TestSingleplayerContext world = CaravanCheck.flat(context)) {
			world.getServer().runOnServer(s -> {
				StormCheck.run(s, "fill -12 -61 -12 12 -52 12 " + N + "humus", "fill -11 -60 -11 11 -53 11 air", "fill -11 -60 -11 -11 -60 11 " + N + "glow_tuber[age=2]", "fill 11 -60 -11 11 -60 11 " + N + "glow_tuber[age=2]", "fill -10 -54 -10 10 -54 10 light[level=15]", "gamemode survival @a", "tp @a 0 -60 -8 0 -8",
					"summon " + N + "root_spider 0 -60 0 {ceiling:-52f,PersistenceRequired:1b}");
			});
			context.waitTicks(40);
			context.takeScreenshot("roots-decke");
			world.getServer().runOnServer(s -> {
				RootSpider spider = spider(s.overworld());
				check("Lauert an der Decke", spider.mode() == RootSpider.LURK && Math.abs(spider.getY() + spider.getBbHeight() + 52) < 0.1);
				StormCheck.run(s, "tp @a 0 -60 -1.5 0 -30");
			});
			check("Warnt, wenn man darunter geht", until(context, world, 60, 1, l -> spider(l).mode() == RootSpider.WARN));
			context.waitTicks(16);
			context.runOnClient(c -> c.player.setXRot(45));
			context.waitTicks(2);
			context.takeScreenshot("roots-schatten");
			check("und fällt", until(context, world, 60, 1, l -> spider(l).mode() == RootSpider.DROP));
			boolean hit = until(context, world, 40, 1, l -> player(l).getHealth() < 20);
			check("Wer stehen bleibt, wird getroffen", hit);
			world.getServer().runOnServer(s -> {
				OUT.append("      Leben danach ").append(player(s.overworld()).getHealth()).append('\n');
				StormCheck.run(s, "kill @e[type=!player]", "effect clear @a", "effect give @a instant_health", "tp @a 0 -60 -8 0 0", "summon " + N + "root_spider 0 -60 0 {ceiling:-52f,PersistenceRequired:1b}");
			});
			context.waitTicks(30);
			world.getServer().runOnServer(s -> StormCheck.run(s, "tp @a 0 -60 -1.5 0 0"));
			until(context, world, 60, 1, l -> spider(l).mode() == RootSpider.WARN);
			// Schatten steht: jetzt ausweichen.
			context.waitTicks(28);
			world.getServer().runOnServer(s -> {
				StormCheck.run(s, "tp @a ~ ~ ~-4.5 0 -22");
			});
			until(context, world, 60, 1, l -> spider(l).mode() == RootSpider.DROP);
			context.waitTicks(6);
			context.takeScreenshot("roots-faellt");
			context.runOnClient(c -> c.player.setXRot(16));
			check("Ausgewichen: sie steckt fest", until(context, world, 40, 1, l -> spider(l).mode() == RootSpider.STUCK));
			context.waitTicks(8);
			context.takeScreenshot("roots-steckt");
			world.getServer().runOnServer(s -> {
				ServerLevel l = s.overworld();
				RootSpider spider = spider(l);
				check("Spieler unverletzt", player(l).getHealth() == 20);
				float before = spider.getHealth();
				spider.hurtServer(l, l.damageSources().playerAttack(player(l)), 5);
				check("Doppelter Schaden", Math.abs(before - spider.getHealth() - 10) < 0.5);
			});
			context.waitTicks(80);
			world.getServer().runOnServer(s -> check("Kommt wieder frei", spider(s.overworld()).mode() == RootSpider.GROUND));
			world.getServer().runOnServer(s -> StormCheck.run(s, "gamemode creative @a"));
			check("und klettert zurück an die Decke", until(context, world, 600, 5, l -> spider(l).mode() == RootSpider.LURK));
			world.getServer().runOnServer(s -> {
				ServerLevel l = s.overworld();
				StormCheck.run(s, "kill @e[type=!player]", "gamemode survival @a", "effect give @a instant_health", "tp @a 0 -60 -8 0 0", "summon " + N + "root_spider 0 -60 0 {ceiling:-52f,PersistenceRequired:1b}");
			});
			context.waitTicks(30);
			world.getServer().runOnServer(s -> StormCheck.run(s, "tp @a 0 -60 -1.5 0 0"));
			until(context, world, 60, 1, l -> spider(l).mode() == RootSpider.WARN);
			context.waitTicks(28);
			world.getServer().runOnServer(s -> StormCheck.run(s, "tp @a ~ ~ ~-4 0 10"));
			until(context, world, 60, 1, l -> spider(l).mode() == RootSpider.STUCK);
			world.getServer().runOnServer(s -> {
				ServerLevel l = s.overworld();
				spider(l).hurtServer(l, l.damageSources().playerAttack(player(l)), 100);
				check("Feststeckend besiegt: Errungenschaft", done(l, "spider_stuck"));
			});
			context.waitTicks(25);
			world.getServer().runOnServer(s -> OUT.append("      Beute: ").append(items(s.overworld())).append('\n'));
		}
	}

	// ---------- Welt ----------

	private static void world(ClientGameTestContext context) {
		try (TestSingleplayerContext world = CaravanCheck.real(context)) {
			BlockPos at = world.getServer().computeOnServer(s -> {
				ServerLevel level = s.overworld();
				Map<String, Integer> share = new TreeMap<>();
				int all = 0;
				for (int x = -8000; x < 8000; x += 128) for (int z = -8000; z < 8000; z += 128) for (int y : new int[] {-30, 0, 30}) {
					share.merge(level.getUncachedBiome(x, y, z).unwrapKey().orElseThrow().identifier().getPath(), 1, Integer::sum);
					all++;
				}
				for (String k : new String[] {"root_caves", "lush_caves", "dripstone_caves", "deep_dark", "sulfur_caves"}) OUT.append("      ").append(k).append(' ').append(share.getOrDefault(k, 0) * 1000 / all / 10.0).append(" %\n");
				var tree = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getOrThrow(ResourceKey.create(Registries.STRUCTURE, Ids.of("ancient_tree")));
				var found = level.getChunkSource().getGenerator().findNearestMapStructure(level, net.minecraft.core.HolderSet.<Structure>direct(tree), BlockPos.ZERO, 100, false);
				check("Uralter Baum gefunden", found != null);
				if (found == null) return BlockPos.ZERO;
				OUT.append("      Baum bei ").append(found.getFirst()).append(", Entfernung ").append((int) Math.sqrt(found.getFirst().distSqr(BlockPos.ZERO))).append('\n');
				return found.getFirst();
			});
			world.getServer().runOnServer(s -> StormCheck.run(s, "tp @a " + (at.getX() + 8) + " 110 " + (at.getZ() + 8)));
			context.waitTicks(200);
			int x = at.getX() + 8, z = at.getZ() + 8;
			int[] y = world.getServer().computeOnServer(s -> {
				ServerLevel l = s.overworld();
				var start = l.structureManager().getAllStructuresAt(new BlockPos(x, 40, z));
				AABB box = new AABB(x - 28, -64, z - 28, x + 28, 320, z + 28);
				OUT.append("      Maulwürfe ").append(l.getEntitiesOfClass(Mole.class, box).size()).append(", Glutkäfer ").append(l.getEntitiesOfClass(EmberBeetle.class, box).size()).append(", Wurzelspinnen ").append(l.getEntitiesOfClass(RootSpider.class, box).size()).append(", Bauwerke hier ").append(start.size()).append('\n');
				int hills = 0, tubers = 0, ores = 0, logs = 0, lowest = 320;
				for (BlockPos p : BlockPos.betweenClosed(x - 24, -50, z - 24, x + 24, 110, z + 24)) {
					var b = l.getBlockState(p);
					if (b.is(RootBlocks.MOLEHILL)) hills++;
					if (b.is(RootBlocks.GLOW_TUBER)) tubers++;
					if (b.is(RootTags.ROOTWOOD_LOGS)) {
						logs++;
						if (l.getBlockState(p.above()).isAir() && Math.abs(p.getX() - x) < 3 && Math.abs(p.getZ() - z) < 3) lowest = Math.min(lowest, p.getY());
					}
				}
				OUT.append("      Hügel ").append(hills).append(", Leuchtknollen ").append(tubers).append(", Wurzelholz ").append(logs).append(", tiefstes Holz ").append(lowest).append('\n');
				check("Maulwurfshügel am Eingang", hills > 0);
				check("Leuchtknollen darunter", tubers > 5);
				return new int[] {l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x + 1, z + 10), lowest};
			});
			for (int i = 0; i < 4; i++) shot(context, world, "baum-" + i, x + new int[] {0, 30, 0, -30}[i], y[0] + 12, z + new int[] {-30, 0, 30, 0}[i], i * 90, 6);
			shot(context, world, "eingang", x + 1, y[0], z + 13, 180, 0);
			shot(context, world, "treppe", x + 1, y[0], z + 4, 180, 35);
			hall(context, world, x, z);
			// Eine gewöhnliche Wurzelhöhle fern vom Baum.
			BlockPos cave = world.getServer().computeOnServer(s -> {
				ServerLevel l = s.overworld();
				for (int r = 26; r < 120; r += 4) for (int a = 0; a < 24; a++) {
					int cx = x + (int) (Math.cos(a * Math.PI / 12) * r), cz = z + (int) (Math.sin(a * Math.PI / 12) * r);
					for (int cy = -40; cy < 45; cy += 4) {
						BlockPos p = new BlockPos(cx, cy, cz);
						if (l.getBiome(p).is(RootTags.ROOT_CAVES) && BlockPos.betweenClosedStream(p.offset(-2, 0, -2), p.offset(2, 3, 2)).allMatch(q -> !l.getBlockState(q).isSolidRender() && l.getFluidState(q).isEmpty())) return p;
					}
				}
				return null;
			});
			check("Wurzelhöhle in der Nähe", cave != null);
			if (cave != null) for (int i = 0; i < 4; i++) shot(context, world, "hoehle-" + i, cave.getX(), cave.getY(), cave.getZ(), i * 90, 8);
		}
	}

	/** Vier Blicke in die Halle unter dem Baum, von der Mitte und vom Rand. */
	private static void hall(ClientGameTestContext context, TestSingleplayerContext world, int x, int z) {
		int y = world.getServer().computeOnServer(s -> {
			ServerLevel l = s.overworld();
			// Die Halle: tiefster Bereich, in dem ein Kreis um die Mitte frei ist.
			for (int h = -30; h < 60; h++) {
				int hh = h;
				if (java.util.stream.IntStream.range(0, 8).filter(i -> l.getBlockState(new BlockPos(x + (int) (Math.cos(i * Math.PI / 4) * 7), hh, z + (int) (Math.sin(i * Math.PI / 4) * 7))).isAir()).count() >= 6) return h;
			}
			return 0;
		});
		OUT.append("      Halle auf ").append(y).append('\n');
		for (int i = 0; i < 4; i++) shot(context, world, "halle-" + i, x + new int[] {0, 8, 0, -8}[i], y + 1.5, z + new int[] {-8, 0, 8, 0}[i], i * 90, 2);
	}
}
