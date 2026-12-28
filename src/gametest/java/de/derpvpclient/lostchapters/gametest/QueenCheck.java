package de.derpvpclient.lostchapters.gametest;

import de.derpvpclient.lostchapters.dungeon.Dungeons;
import de.derpvpclient.lostchapters.silkwood.SilkItems;
import de.derpvpclient.lostchapters.silkwood.queen.MoonDaisBlock;
import de.derpvpclient.lostchapters.silkwood.queen.NightMoth;
import de.derpvpclient.lostchapters.silkwood.queen.NightQueen;
import de.derpvpclient.lostchapters.silkwood.queen.QueenBlocks;
import de.derpvpclient.lostchapters.silkwood.queen.QueenItems;
import de.derpvpclient.lostchapters.silkwood.queen.RingLanternBlock;
import de.derpvpclient.lostchapters.silkwood.queen.SilkThread;
import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Spieltests der Königin der Nacht: "end-queen-look" (Bilder), "end-queen-fight" (Kampf mit Prüfungen), "end-queen-items" (Fächer, Brosche, Laterne). */
final class QueenCheck {
	private QueenCheck() {}

	private static final StringBuilder OUT = new StringBuilder();
	/** Mondsockel mitten in einer Plattform über der Leere des Ends. */
	private static final BlockPos DAIS = new BlockPos(8, 100, 408);

	private static void check(String what, boolean ok) {
		OUT.append(ok ? "OK      " : "FEHLER  ").append(what).append('\n');
	}

	static void run(ClientGameTestContext context, String part) {
		OUT.setLength(0);
		if (part.endsWith("look")) look(context);
		else if (part.endsWith("items")) items(context);
		else fight(context);
	}

	private static ServerPlayer player(MinecraftServer s) {
		return s.getPlayerList().getPlayers().getFirst();
	}

	private static ServerLevel end(MinecraftServer s) {
		return s.getLevel(Level.END);
	}

	private static NightQueen boss(MinecraftServer s) {
		return end(s).getEntitiesOfClass(NightQueen.class, new AABB(DAIS).inflate(70)).stream().findFirst().orElse(null);
	}

	private static void cmd(MinecraftServer s, String... commands) {
		for (String c : commands) StormCheck.run(s, "execute in minecraft:the_end run " + c);
	}

	private static String at(double x, double y, double z) {
		return (DAIS.getX() + 0.5 + x) + " " + (DAIS.getY() + y) + " " + (DAIS.getZ() + 0.5 + z);
	}

	private static BlockPos lamp(int i) {
		return DAIS.offset((int) Math.round(Math.cos(i * Math.PI / 4) * 12), 4, (int) Math.round(Math.sin(i * Math.PI / 4) * 12));
	}

	private static void arena(MinecraftServer s) {
		cmd(s, "gamerule spawn_mobs false", "difficulty normal", "forceload add -24 376 40 440");
		ServerLevel level = end(s);
		for (int x = -17; x <= 17; x++) for (int z = -17; z <= 17; z++) if (x * x + z * z <= 17.5 * 17.5) {
			double d = Math.sqrt(x * x + z * z);
			level.setBlockAndUpdate(DAIS.offset(x, -1, z), (Math.abs(d - 9) < 0.5 || Math.abs(d - 4) < 0.5 ? Blocks.PURPUR_BLOCK : Blocks.END_STONE).defaultBlockState());
			level.setBlockAndUpdate(DAIS.offset(x, -2, z), Blocks.END_STONE.defaultBlockState());
		}
		level.setBlockAndUpdate(DAIS, QueenBlocks.MOON_DAIS.defaultBlockState());
		Block post = Blocks.POLISHED_DEEPSLATE;
		for (int i = 0; i < 8; i++) {
			level.setBlockAndUpdate(lamp(i), QueenBlocks.RING_LANTERN.defaultBlockState());
			for (int y = 1; y < 4; y++) level.setBlockAndUpdate(lamp(i).below(y), post.defaultBlockState());
			level.setBlockAndUpdate(lamp(i).below(4), Blocks.PURPUR_BLOCK.defaultBlockState());
		}
	}

	private static boolean lit(MinecraftServer s, int i) {
		var state = end(s).getBlockState(lamp(i));
		return state.is(QueenBlocks.RING_LANTERN) && state.getValue(RingLanternBlock.LIT);
	}

	private static void click(MinecraftServer s, BlockPos pos, ItemStack stack) {
		ServerPlayer p = player(s);
		p.setItemInHand(InteractionHand.MAIN_HAND, stack);
		p.gameMode.useItemOn(p, p.level(), stack, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.NORTH, pos, false));
	}

	/** Wartet, bis die Bedingung am Server stimmt; gibt die Ticks zurück oder -1. */
	private static int until(ClientGameTestContext context, TestSingleplayerContext world, int most, Predicate<MinecraftServer> done) {
		for (int t = 0; t < most; t++) {
			if (world.getServer().computeOnServer(done::test)) return t;
			context.waitTick();
		}
		return -1;
	}

	// ---------- Bilder ----------
	private static void look(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			var server = world.getServer();
			server.runOnServer(s -> {
				cmd(s, "gamemode survival @a", "effect give @a resistance infinite 4 true", "effect give @a night_vision infinite 0 true");
				arena(s);
				cmd(s, "tp @a " + at(0, 0, -14) + " 0 -5");
			});
			context.waitTicks(60);
			// Blöcke: Laterne an und aus, Sockel, Kokonlaterne stehend und hängend
			server.runOnServer(s -> {
				ServerLevel level = end(s);
				level.setBlockAndUpdate(DAIS.offset(2, 0, -6), QueenBlocks.RING_LANTERN.defaultBlockState());
				level.setBlockAndUpdate(DAIS.offset(0, 0, -6), QueenBlocks.RING_LANTERN.defaultBlockState().setValue(RingLanternBlock.LIT, true));
				level.setBlockAndUpdate(DAIS.offset(-2, 0, -6), QueenBlocks.MOON_DAIS.defaultBlockState());
				level.setBlockAndUpdate(DAIS.offset(-3, 0, -6), QueenBlocks.COCOON_LANTERN.defaultBlockState());
				level.setBlockAndUpdate(DAIS.offset(1, 2, -6), Blocks.END_STONE.defaultBlockState());
				level.setBlockAndUpdate(DAIS.offset(1, 1, -6), QueenBlocks.COCOON_LANTERN.defaultBlockState().setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true));
				cmd(s, "effect clear @a night_vision", "tp @a " + at(-0.3, 0.6, -9) + " 0 24");
				player(s).setNoGravity(true);
			});
			context.waitTicks(20);
			context.takeScreenshot("queen-blocks");
			server.runOnServer(s -> {
				for (BlockPos p : BlockPos.betweenClosed(DAIS.offset(-3, 0, -6), DAIS.offset(3, 2, -6))) end(s).setBlockAndUpdate(p, Blocks.AIR.defaultBlockState());
				cmd(s, "tp @a " + at(0, 0, -2) + " 0 5");
				click(s, DAIS, new ItemStack(QueenBlocks.COCOON_LANTERN));
				cmd(s, "tp @a " + at(-4, 0.5, -14) + " -8 -8");
				player(s).setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
			});
			context.waitTicks(20);
			// Von vorn: Schweben, Blick
			server.runOnServer(s -> {
				boss(s).snapTo(DAIS.getX() + 0.5, DAIS.getY() + 5, DAIS.getZ() + 6, 180, 0);
				boss(s).begin(NightQueen.WEAVE, player(s));
			});
			context.waitTicks(12);
			context.takeScreenshot("queen-hover");
			context.waitTicks(50);
			context.takeScreenshot("queen-threads");
			server.runOnServer(s -> boss(s).begin(NightQueen.GAZE, player(s)));
			context.waitTicks(NightQueen.GAZE_OPEN - 4);
			context.takeScreenshot("queen-gaze");
			context.waitTicks(70);
			server.runOnServer(s -> {
				cmd(s, "effect clear @a nausea", "tp @a " + at(-5, 0.5, -12) + " -20 -8");
				boss(s).begin(NightQueen.DUST, player(s));
			});
			context.waitTicks(60);
			context.takeScreenshot("queen-dust");
			server.runOnServer(s -> {
				cmd(s, "effect clear @a darkness", "effect clear @a slowness", "tp @a " + at(3, 3, -14) + " 0 -14");
				click(s, lamp(0), ItemStack.EMPTY);
			});
			until(context, world, 700, s -> boss(s).state() == NightQueen.AIM);
			context.waitTicks(30);
			context.takeScreenshot("queen-aim");
			until(context, world, 60, s -> boss(s).state() == NightQueen.DIVE);
			context.waitTicks(6);
			context.takeScreenshot("queen-dive");
			until(context, world, 60, s -> boss(s).state() == NightQueen.STUNNED);
			context.waitTicks(30);
			server.runOnServer(s -> {
				Vec3 b = boss(s).position();
				StormCheck.run(s, "execute in minecraft:the_end run tp @a " + (b.x - 5) + " " + (b.y + 4.5) + " " + (b.z - 6) + " -40 30");
			});
			context.waitTicks(8);
			context.takeScreenshot("queen-stunned");
			server.runOnServer(s -> boss(s).begin(NightQueen.SWOOP_AIM, player(s)));
			server.runOnServer(s -> cmd(s, "tp @a " + at(-9, 1, -6) + " -60 0"));
			until(context, world, 60, s -> boss(s).state() == NightQueen.SWOOP);
			context.waitTicks(5);
			context.takeScreenshot("queen-swoop");
			server.runOnServer(s -> {
				cmd(s, "tp @a " + at(-4, 0.5, -14) + " -8 -8");
				boss(s).setHealth(boss(s).getMaxHealth() * 0.6F);
			});
			context.waitTicks(45);
			context.takeScreenshot("queen-phase2");
			server.runOnServer(s -> {
				boss(s).setHealth(boss(s).getMaxHealth() * 0.3F);
				for (NightMoth m : end(s).getEntitiesOfClass(NightMoth.class, new AABB(DAIS).inflate(40))) m.discard();
			});
			context.waitTicks(60);
			server.runOnServer(s -> {
				boss(s).snapTo(DAIS.getX() + 0.5, DAIS.getY() + 4, DAIS.getZ() + 6, 180, 0);
				boss(s).begin(NightQueen.WEAVE, player(s));
				cmd(s, "effect clear @a", "tp @a " + at(-4, 0.5, -14) + " -8 -8");
			});
			context.waitTicks(20);
			context.takeScreenshot("queen-phase3");
			server.runOnServer(s -> boss(s).kill(end(s)));
			context.waitTicks(45);
			context.takeScreenshot("queen-death");
			context.waitTicks(60);
			// Fächer und Brosche
			server.runOnServer(s -> {
				ServerPlayer p = player(s);
				p.setNoGravity(false);
				Mob moth = DeadSeaMobCheck.spawn(end(s), de.derpvpclient.lostchapters.silkwood.queen.QueenEntities.NIGHT_MOTH, DAIS.getX() - 1.2, DAIS.getY() + 1.2, DAIS.getZ() - 4.2, 160, false);
				for (int i = 0; i < 8; i++) RingLanternCheck.light(end(s), lamp(i));
				cmd(s, "effect give @a night_vision infinite 0 true", "tp @a " + at(0, 0, -7) + " 30 5");
				p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(QueenItems.WING_FAN));
			});
			context.waitTicks(30);
			context.takeScreenshot("fan-first");
			server.runOnServer(s -> {
				Dungeons.worn(player(s)).setItem(0, new ItemStack(Dungeons.MOON_BROOCH));
			});
			server.runOnServer(s -> end(s).getEntitiesOfClass(NightMoth.class, new AABB(DAIS).inflate(40)).forEach(net.minecraft.world.entity.Entity::discard));
			context.runOnClient(c -> c.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
			context.waitTicks(30);
			context.takeScreenshot("fan-third-front");
			context.runOnClient(c -> c.options.setCameraType(CameraType.THIRD_PERSON_BACK));
			context.waitTicks(10);
			context.takeScreenshot("fan-third-back");
			server.runOnServer(s -> player(s).setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY));
			context.runOnClient(c -> c.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
			server.runOnServer(s -> cmd(s, "tp @a " + at(0, 0, -7) + " 0 0"));
			context.waitTicks(10);
			context.takeScreenshot("brooch");
			context.runOnClient(c -> c.options.setCameraType(CameraType.FIRST_PERSON));
			server.runOnServer(s -> {
				var inv = player(s).getInventory();
				Item[] show = {QueenItems.WING_FAN, Items.TRIDENT, Items.DIAMOND_SWORD, Items.BRUSH, Items.MACE, Dungeons.MOON_BROOCH, Dungeons.AMULET_OF_LIFE, Items.HEART_OF_THE_SEA, Items.AMETHYST_SHARD,
					QueenBlocks.COCOON_LANTERN.asItem(), Items.LANTERN, Items.SOUL_LANTERN, QueenBlocks.RING_LANTERN.asItem(), Items.SEA_LANTERN, QueenBlocks.MOON_DAIS.asItem(), Items.LODESTONE, SilkItems.MOON_SILK, SilkItems.BEETLE_PLATE,
					net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(de.derpvpclient.lostchapters.Ids.of("night_queen_spawn_egg")), net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(de.derpvpclient.lostchapters.Ids.of("night_moth_spawn_egg"))};
				for (int i = 0; i < show.length; i++) inv.setItem(9 + i, new ItemStack(show[i]));
			});
			context.waitTicks(5);
			context.setScreen(() -> new InventoryScreen(context.computeOnClient(c -> c.player)));
			context.waitTicks(5);
			context.takeScreenshot("queen-inventory");
			context.setScreen(() -> null);
		}
	}

	private static final class RingLanternCheck {
		static void light(ServerLevel level, BlockPos p) {
			level.setBlockAndUpdate(p, QueenBlocks.RING_LANTERN.defaultBlockState().setValue(RingLanternBlock.LIT, true));
		}
	}

	// ---------- Kampf ----------
	private static void heal(MinecraftServer s) {
		ServerPlayer p = player(s);
		p.removeAllEffects();
		p.setHealth(p.getMaxHealth());
	}

	private static float hurt(MinecraftServer s, boolean arrow) {
		NightQueen b = boss(s);
		float before = b.getHealth();
		b.hurtServer(end(s), arrow ? end(s).damageSources().arrow(new Arrow(EntityTypes.ARROW, end(s)), player(s)) : end(s).damageSources().playerAttack(player(s)), 20);
		return before - b.getHealth();
	}

	private static int floor(MinecraftServer s) {
		int n = 0;
		for (BlockPos p : BlockPos.betweenClosed(DAIS.offset(-18, -2, -18), DAIS.offset(18, 5, 18))) if (!end(s).getBlockState(p).isAir()) n++;
		return n;
	}

	private static void fight(ClientGameTestContext context) {
		net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave save;
		int[] blocks = new int[1];
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			save = world.getWorldSave();
			var server = world.getServer();
			server.runOnServer(s -> {
				cmd(s, "gamemode survival @a", "attribute @p max_health base set 400", "attribute @p knockback_resistance base set 1", "gamerule natural_health_regeneration false", "gamerule keep_inventory true");
				arena(s);
				cmd(s, "tp @a " + at(0, 0, -3) + " 0 20", "difficulty peaceful");
				blocks[0] = floor(s);
			});
			context.waitTicks(60);
			server.runOnServer(s -> {
				heal(s);
				ItemStack lantern = new ItemStack(QueenBlocks.COCOON_LANTERN);
				click(s, DAIS, lantern);
				check("friedlich: kein Ruf, Laterne bleibt", boss(s) == null && lantern.getCount() == 1);
				cmd(s, "difficulty normal");
				RingLanternCheck.light(end(s), lamp(3));
				click(s, DAIS, lantern);
				check("Kokonlaterne ruft sie und wird verbraucht", boss(s) != null && lantern.isEmpty() && end(s).getBlockState(DAIS).getValue(MoonDaisBlock.AWAKE));
				check("zu Beginn sind alle Laternen aus", !lit(s, 3) && boss(s).ring().size() == 8);
				check("500 Leben für einen Spieler", boss(s).getMaxHealth() == 500);
			});
			context.waitTicks(20);
			float[] air = new float[2];
			server.runOnServer(s -> air[0] = hurt(s, false));
			context.waitTicks(24);
			server.runOnServer(s -> {
				air[1] = hurt(s, true);
				click(s, lamp(4), ItemStack.EMPTY);
				check("Rechtsklick zündet die Ringlaterne an", lit(s, 4));
				cmd(s, "tp @a " + at(6, 0, 0) + " 90 0");
			});
			int aim = until(context, world, 400, s -> boss(s).state() == NightQueen.AIM);
			int dive = until(context, world, 80, s -> boss(s).state() == NightQueen.DIVE);
			int stun = until(context, world, 80, s -> boss(s).state() == NightQueen.STUNNED);
			check("Licht lockt sie zum Sturzflug (nach " + aim + " Ticks), Ansage " + dive + " Ticks, Flug " + stun, aim >= 0 && dive >= 25 && stun >= 5);
			context.waitTicks(20);
			server.runOnServer(s -> {
				NightQueen b = boss(s);
				check("Laterne ist aus", !lit(s, 4));
				check("sie liegt am Boden (Höhe " + (b.getY() - DAIS.getY()) + ", Abstand zur Mitte " + b.position().subtract(Vec3.atBottomCenterOf(DAIS)).horizontalDistance() + ")", Math.abs(b.getY() - DAIS.getY()) < 0.1);
				float ground = hurt(s, false);
				check("Schaden am Boden " + ground + ", in der Luft Schwert " + air[0] + ", Pfeil " + air[1], ground > air[0] && air[0] > air[1] && air[1] > 0);
			});
			int down = 20 + until(context, world, 200, s -> boss(s).state() != NightQueen.STUNNED);
			check("benommen für " + down + " Ticks", down >= 100 && down <= 120);
			context.waitTicks(30);
			// Staub
			server.runOnServer(s -> {
				heal(s);
				boss(s).begin(NightQueen.DUST, player(s));
			});
			context.waitTicks(36);
			boolean early = server.computeOnServer(s -> player(s).hasEffect(MobEffects.DARKNESS));
			int dust = until(context, world, 60, s -> player(s).hasEffect(MobEffects.DARKNESS) && player(s).hasEffect(MobEffects.SLOWNESS));
			check("Staub ist angekündigt und wirkt in der Wolke", !early && dust >= 0);
			// Blick: weggesehen, dann hingesehen
			for (boolean looks : new boolean[] {false, true}) {
				server.runOnServer(s -> {
					cmd(s, "tp @a " + at(-8, 0, 0) + " 0 0");
					heal(s);
					boss(s).begin(NightQueen.GAZE, player(s));
				});
				boolean dizzy = false;
				for (int t = 0; t < NightQueen.GAZE_END; t++) {
					server.runOnServer(s -> {
						ServerPlayer p = player(s);
						Vec3 to = boss(s).position().add(0, 3, 0).subtract(p.getEyePosition()).scale(looks ? 1 : -1);
						cmd(s, "tp @a " + at(-8, 0, 0) + " " + Math.toDegrees(Math.atan2(-to.x, to.z)) + " " + -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance())));
					});
					context.waitTick();
					dizzy |= server.computeOnServer(s -> player(s).hasEffect(MobEffects.NAUSEA));
				}
				check(looks ? "Blick verwirrt, wer hinsieht" : "wer wegsieht, bleibt verschont", dizzy == looks);
			}
			// Fäden
			server.runOnServer(s -> {
				heal(s);
				boss(s).begin(NightQueen.WEAVE, player(s));
			});
			context.waitTicks(30);
			server.runOnServer(s -> check("sie spinnt Fäden", !end(s).getEntitiesOfClass(SilkThread.class, new AABB(DAIS).inflate(40)).isEmpty()));
			String[] ways = {"stehend", "geduckt", "durchgeschlagen"};
			for (int i = 0; i < 3; i++) {
				int way = i;
				server.runOnServer(s -> {
					end(s).getEntitiesOfClass(SilkThread.class, new AABB(DAIS).inflate(40)).forEach(net.minecraft.world.entity.Entity::discard);
					heal(s);
					cmd(s, "tp @a " + at(-8, 0, 0) + " 90 0");
				});
				if (way == 1) context.getInput().holdKey(o -> o.keyShift);
				context.waitTicks(5);
				server.runOnServer(s -> {
					Vec3 p = Vec3.atBottomCenterOf(DAIS).add(way == 2 ? -9 : -8, SilkThread.HEIGHT, 0);
					SilkThread.span(end(s), boss(s), p.add(0, 0, -5), p.add(0, 0, 5));
				});
				context.waitTicks(SilkThread.GLINT - 5);
				boolean before = server.computeOnServer(s -> player(s).hasEffect(MobEffects.SLOWNESS));
				context.waitTicks(8);
				if (way == 2) context.getInput().pressKey(o -> o.keyAttack);
				context.waitTicks(6);
				server.runOnServer(s -> {
					boolean stuck = player(s).hasEffect(MobEffects.SLOWNESS), there = end(s).getEntitiesOfClass(SilkThread.class, new AABB(DAIS).inflate(40)).stream().anyMatch(t -> Math.abs(t.span().x) < 0.1 && Math.abs(t.span().z - 10) < 0.1);
					check("Faden " + ways[way] + ": gefangen " + stuck + ", Faden da " + there, !before && (way == 0 ? stuck && !there : way == 1 ? !stuck && there : !stuck && !there));
				});
				if (way == 1) context.getInput().releaseKey(o -> o.keyShift);
			}
			// Tiefflug
			server.runOnServer(s -> {
				heal(s);
				cmd(s, "tp @a " + at(-6, 0, 3) + " 90 0");
				boss(s).begin(NightQueen.SWOOP_AIM, player(s));
			});
			int swoop = until(context, world, 80, s -> boss(s).state() == NightQueen.SWOOP);
			double low = 99;
			for (int t = 0; t < 50 && server.computeOnServer(s -> boss(s).state() == NightQueen.SWOOP); t++) {
				low = Math.min(low, server.computeOnServer(s -> boss(s).getY() - DAIS.getY()));
				context.waitTick();
			}
			float lost = server.computeOnServer(s -> player(s).getMaxHealth() - player(s).getHealth());
			check("Tiefflug nach " + swoop + " Ticks Ansage, Höhe " + low + ", trifft Stehende (" + lost + ")", swoop >= 20 && low < 0.5 && lost > 4);
			// Phase 2
			server.runOnServer(s -> {
				heal(s);
				boss(s).setHealth(boss(s).getMaxHealth() * 0.6F);
				for (int i = 1; i < 4; i++) RingLanternCheck.light(end(s), lamp(i));
			});
			context.waitTicks(3);
			server.runOnServer(s -> {
				check("Phase 2 ruft Falter: " + end(s).getEntitiesOfClass(NightMoth.class, new AABB(DAIS).inflate(40)).size(), boss(s).phase() == 2 && !end(s).getEntitiesOfClass(NightMoth.class, new AABB(DAIS).inflate(40)).isEmpty());
				boss(s).begin(NightQueen.GUST, player(s));
			});
			context.waitTicks(40);
			server.runOnServer(s -> check("Windstoß weht die Laternen aus", !lit(s, 1) && !lit(s, 2) && !lit(s, 3)));
			// Phase 3
			server.runOnServer(s -> {
				RingLanternCheck.light(end(s), lamp(5));
				boss(s).setHealth(boss(s).getMaxHealth() * 0.3F);
				end(s).getEntitiesOfClass(NightMoth.class, new AABB(DAIS).inflate(40)).forEach(net.minecraft.world.entity.Entity::discard);
			});
			context.waitTicks(3);
			server.runOnServer(s -> {
				check("Phase 3: alle Lichter aus", boss(s).phase() == 3 && !lit(s, 5));
				player(s).setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.TORCH));
				heal(s);
			});
			int hunt = until(context, world, 260, s -> boss(s).state() == NightQueen.SWOOP);
			check("sie jagt den Fackelträger (nach " + hunt + " Ticks)", hunt >= 0);
			server.runOnServer(s -> {
				player(s).setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
				heal(s);
				click(s, lamp(6), ItemStack.EMPTY);
			});
			int again = until(context, world, 700, s -> boss(s).state() == NightQueen.STUNNED);
			check("auch in Phase 3 lockt eine Laterne sie herunter (nach " + again + " Ticks)", again >= 0);
			// Frei laufen lassen: bleibt sie in der Arena?
			double far = 0, high = 0;
			for (int t = 0; t < 500; t++) {
				double[] d = server.computeOnServer(s -> {
					if (t100(s)) heal(s);
					return new double[] {boss(s).position().subtract(Vec3.atBottomCenterOf(DAIS)).horizontalDistance(), Math.abs(boss(s).getY() - DAIS.getY())};
				});
				far = Math.max(far, d[0]);
				high = Math.max(high, d[1]);
				context.waitTick();
			}
			check("bleibt in der Arena (größter Abstand " + far + ", größte Höhe " + high + ")", far < 17 && high < 14);
			server.runOnServer(s -> {
				check("kein Block zerstört", floor(s) == blocks[0]);
				heal(s);
			});
		}
		// Speichern und laden
		try (TestSingleplayerContext world = save.open()) {
			var server = world.getServer();
			until(context, world, 200, s -> boss(s) != null);
			server.runOnServer(s -> {
				NightQueen b = boss(s);
				check("nach dem Laden ist sie noch da, Phase und Heimat stimmen", b != null && b.phase() == 3 && DAIS.equals(b.home()) && end(s).getBlockState(DAIS).getValue(MoonDaisBlock.AWAKE));
				heal(s);
				// Alle gehen weg
				cmd(s, "forceload add 100 400 130 420", "fill 110 99 405 116 99 411 end_stone", "tp @a 113 100 408");
			});
			context.waitTicks(560);
			boolean still = server.computeOnServer(s -> boss(s) != null);
			context.waitTicks(80);
			server.runOnServer(s -> {
				List<ItemEntity> items = end(s).getEntitiesOfClass(ItemEntity.class, new AABB(DAIS).inflate(6));
				check("sind alle fort, verschwindet sie und gibt die Laterne zurück", still && boss(s) == null && !end(s).getBlockState(DAIS).getValue(MoonDaisBlock.AWAKE) && items.stream().anyMatch(i -> i.getItem().is(QueenBlocks.COCOON_LANTERN.asItem())));
				items.forEach(ItemEntity::discard);
				cmd(s, "tp @a " + at(0, 0, -3) + " 0 20");
			});
			context.waitTicks(20);
			server.runOnServer(s -> {
				click(s, DAIS, new ItemStack(QueenBlocks.COCOON_LANTERN));
				check("sie lässt sich noch einmal rufen", boss(s) != null && boss(s).phase() == 1);
			});
			context.waitTicks(10);
			server.runOnServer(s -> boss(s).hurtServer(end(s), end(s).damageSources().playerAttack(player(s)), 100000));
			context.waitTicks(100);
			server.runOnServer(s -> {
				List<ItemStack> loot = end(s).getEntitiesOfClass(ItemEntity.class, new AABB(DAIS).inflate(40)).stream().map(ItemEntity::getItem).toList();
				Item[] want = {QueenItems.WING_FAN, Dungeons.MOON_BROOCH, SilkItems.MOON_SILK, SilkItems.BEETLE_PLATE};
				boolean all = true;
				for (Item w : want) all &= loot.stream().anyMatch(i -> i.is(w)) || player(s).getInventory().contains(new ItemStack(w));
				check("Beute " + loot, all);
				check("am Ende brennen alle Laternen", lit(s, 0) && lit(s, 4));
			});
		}
		StormCheck.write("end-queen-fight.txt", OUT);
	}

	private static boolean t100(MinecraftServer s) {
		return s.getTickCount() % 40 == 0;
	}

	// ---------- Items ----------
	private static void items(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			var server = world.getServer();
			Mob[] foe = new Mob[3];
			server.runOnServer(s -> {
				StormCheck.run(s, "gamerule spawn_mobs false", "gamerule advance_time false", "time set 18000", "difficulty normal", "gamemode survival @a", "effect give @a saturation infinite 0 true", "tp @a 0.5 -60 0.5 0 0",
					"item replace entity @p weapon.mainhand with lostchapters:wing_fan");
				for (int i = 0; i < 3; i++) foe[i] = DeadSeaMobCheck.spawn(s.overworld(), EntityTypes.HUSK, -0.7 + i * 1.2, -60, 2.6, 180, false);
			});
			context.waitTicks(40);
			context.takeScreenshot("fan-foes");
			server.runOnServer(s -> player(s).attack(foe[1]));
			context.waitTicks(3);
			server.runOnServer(s -> {
				check("Hieb trifft alle drei: " + foe[0].getHealth() + ", " + foe[1].getHealth() + ", " + foe[2].getHealth(), foe[0].getHealth() < 20 && foe[1].getHealth() < 20 && foe[2].getHealth() < 20);
				for (Mob m : foe) {
					m.setNoAi(false);
					m.setHealth(20);
				}
			});
			context.getInput().pressKey(o -> o.keyUse);
			context.waitTicks(4);
			context.takeScreenshot("fan-gust");
			context.waitTicks(10);
			server.runOnServer(s -> {
				check("Windstoß weht sie fort: z " + foe[0].getZ() + ", " + foe[1].getZ() + ", " + foe[2].getZ(), foe[0].getZ() > 5 && foe[1].getZ() > 5 && foe[2].getZ() > 5);
				check("danach Abklingzeit, Haltbarkeit " + player(s).getMainHandItem().getDamageValue(), player(s).getCooldowns().isOnCooldown(player(s).getMainHandItem()) && player(s).getMainHandItem().getDamageValue() >= 2);
				for (Mob m : foe) m.discard();
				StormCheck.run(s, "tp @a 0.5 -60 0.5 0 85");
			});
			context.waitTicks(60);
			float[] life = new float[1];
			server.runOnServer(s -> life[0] = player(s).getHealth());
			context.getInput().pressKey(o -> o.keyUse);
			double top = -60;
			for (int t = 0; t < 70; t++) {
				context.waitTick();
				top = Math.max(top, server.computeOnServer(s -> player(s).getY()));
			}
			double peak = top + 60;
			server.runOnServer(s -> {
				check("nach unten gezielt trägt er " + peak + " Blöcke hoch", peak > 5 && peak < 12);
				check("weiche Landung (Leben " + player(s).getHealth() + ")", player(s).onGround() && player(s).getHealth() >= life[0]);
				player(s).setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.ELYTRA));
				StormCheck.run(s, "tp @a 0.5 60 0.5 0 0");
			});
			context.waitTicks(6);
			context.getInput().holdKeyFor(o -> o.keyJump, 3);
			context.waitTicks(25);
			context.runOnClient(c -> c.options.setCameraType(CameraType.THIRD_PERSON_BACK));
			double[] speed = new double[2];
			boolean glides = server.computeOnServer(s -> player(s).isFallFlying());
			speed[0] = context.computeOnClient(c -> c.player.getDeltaMovement().length());
			context.getInput().pressKey(o -> o.keyUse);
			context.waitTicks(3);
			speed[1] = context.computeOnClient(c -> c.player.getDeltaMovement().length());
			context.takeScreenshot("fan-glide");
			check("Schub im Gleitflug (" + glides + "): " + speed[0] + " -> " + speed[1], glides && speed[1] > speed[0] + 0.4);
			context.runOnClient(c -> c.options.setCameraType(CameraType.FIRST_PERSON));
			server.runOnServer(s -> {
				var a = s.getAdvancements().get(de.derpvpclient.lostchapters.Ids.of("silkwood/fresh_air"));
				if (a == null) OUT.append("HINWEIS Errungenschaft silkwood/fresh_air gibt es noch nicht (kommt mit end-world)\n");
				else check("Errungenschaft fresh_air", player(s).getAdvancements().getOrStartProgress(a).isDone());
				player(s).setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
				player(s).stopFallFlying();
				StormCheck.run(s, "effect give @a slow_falling 5 0 true", "tp @a 0.5 -60 0.5 0 0");
				foe[0] = DeadSeaMobCheck.spawn(s.overworld(), EntityTypes.HUSK, 0.5, -60, 20.5, 180, false);
				foe[1] = DeadSeaMobCheck.spawn(s.overworld(), EntityTypes.HUSK, 3.5, -60, 10.5, 180, false);
			});
			context.waitTicks(20);
			TargetingConditions sees = TargetingConditions.forCombat().range(35);
			server.runOnServer(s -> {
				boolean far = sees.test(s.overworld(), foe[0], player(s));
				Dungeons.worn(player(s)).setItem(0, new ItemStack(Dungeons.MOON_BROOCH));
				check("mit Brosche im Dunkeln: von 20 Blöcken nicht, von 10 schon gesehen", far && !sees.test(s.overworld(), foe[0], player(s)) && sees.test(s.overworld(), foe[1], player(s)));
				StormCheck.run(s, "setblock 1 -60 0 glowstone");
			});
			context.waitTicks(10);
			server.runOnServer(s -> {
				check("im Hellen hilft die Brosche nicht", sees.test(s.overworld(), foe[0], player(s)));
				foe[0].discard();
				foe[1].discard();
				StormCheck.run(s, "setblock 1 -60 0 air", "tp @a 0.5 -60 0.5 0 0", "setblock 0 -60 30 lostchapters:cocoon_lantern");
				foe[0] = DeadSeaMobCheck.spawn(s.overworld(), EntityTypes.HUSK, 10.5, -60, 36.5, 180, true);
				foe[1] = DeadSeaMobCheck.spawn(s.overworld(), EntityTypes.HUSK, -11.5, -60, 34.5, 180, true);
				// Zu weit weg, der hier bleibt unbeeindruckt
				foe[2] = DeadSeaMobCheck.spawn(s.overworld(), EntityTypes.HUSK, 24.5, -60, 34.5, 180, false);
			});
			context.waitTicks(330);
			server.runOnServer(s -> {
				Vec3 lamp = new Vec3(0.5, -60, 30.5);
				check("Kokonlaterne lockt: Abstände " + foe[0].position().distanceTo(lamp) + ", " + foe[1].position().distanceTo(lamp), foe[0].position().distanceTo(lamp) < 5 && foe[1].position().distanceTo(lamp) < 5);
				StormCheck.run(s, "tp @a 0.5 -60 20.5 0 5");
			});
			context.waitTicks(4);
			context.takeScreenshot("lantern-lure");
		}
		StormCheck.write("end-queen-items.txt", OUT);
	}
}
