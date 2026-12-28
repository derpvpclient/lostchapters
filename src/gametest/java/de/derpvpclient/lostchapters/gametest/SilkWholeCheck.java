package de.derpvpclient.lostchapters.gametest;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.silkwood.block.DrainedLampBlock;
import de.derpvpclient.lostchapters.silkwood.queen.NightQueen;
import de.derpvpclient.lostchapters.silkwood.queen.QueenBlocks;
import java.util.Map;
import java.util.TreeMap;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Spieltest "end-whole": alles zusammen in einer echten Welt. Turmwachen, natürliche Spawns, Bosskampf im echten Lichterkreis, Beute, Errungenschaften, Speichern. */
final class SilkWholeCheck {
	private SilkWholeCheck() {}

	private static final StringBuilder OUT = new StringBuilder();

	private static void check(String what, boolean ok) {
		OUT.append(ok ? "OK      " : "FEHLER  ").append(what).append('\n');
	}

	private static ServerLevel end(MinecraftServer s) {
		return s.getLevel(Level.END);
	}

	private static ServerPlayer player(MinecraftServer s) {
		return s.getPlayerList().getPlayers().getFirst();
	}

	private static NightQueen queen(MinecraftServer s, BlockPos at) {
		return end(s).getEntitiesOfClass(NightQueen.class, new AABB(at).inflate(60)).stream().findFirst().orElse(null);
	}

	private static BlockPos find(MinecraftServer s, String name) {
		var hit = end(s).getChunkSource().getGenerator().findNearestMapStructure(end(s),
			HolderSet.direct(end(s).registryAccess().lookupOrThrow(Registries.STRUCTURE).getOrThrow(ResourceKey.create(Registries.STRUCTURE, Ids.of(name)))), new BlockPos(1100, 64, 0), 60, false);
		return hit.getFirst().offset(8, 0, 8);
	}

	private static Map<String, Integer> mobs(MinecraftServer s, BlockPos at, double reach) {
		Map<String, Integer> mobs = new TreeMap<>();
		end(s).getEntitiesOfClass(Mob.class, new AABB(at).inflate(reach)).forEach(m -> mobs.merge(BuiltInRegistries.ENTITY_TYPE.getKey(m.getType()).getPath(), 1, Integer::sum));
		return mobs;
	}

	private static boolean done(MinecraftServer s, String name) {
		var a = s.getAdvancements().get(Ids.of("silkwood/" + name));
		return a != null && player(s).getAdvancements().getOrStartProgress(a).isDone();
	}

	static void run(ClientGameTestContext context) {
		OUT.setLength(0);
		net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave save;
		BlockPos lamp;
		try (TestSingleplayerContext world = context.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> s.setSeed("lostchapters")).create()) {
			var server = world.getServer();
			save = world.getWorldSave();
			context.waitTicks(40);
			// Turm: Wachen stehen bereit
			BlockPos tower = server.computeOnServer(s -> {
				StormCheck.run(s, "difficulty normal", "gamemode spectator @a", "gamerule spawn_mobs false");
				BlockPos p = find(s, "cocooned_tower");
				StormCheck.run(s, "execute in the_end run tp @a " + p.getX() + " 95 " + p.getZ() + " 0 30");
				return p;
			});
			context.waitTicks(260);
			server.runOnServer(s -> {
				var m = mobs(s, tower.atY(80), 45);
				OUT.append("Turm: ").append(m).append('\n');
				check("leere Hüllen bewachen den Turm", m.getOrDefault("empty_husk", 0) >= 3);
				check("Errungenschaft Am seidenen Faden", done(s, "root"));
				// Natürliche Spawns
				StormCheck.run(s, "gamerule spawn_mobs true", "gamemode creative @a", "effect give @a minecraft:resistance infinite 4 true");
			});
			context.waitTicks(500);
			server.runOnServer(s -> OUT.append("Wesen nach 25 s: ").append(mobs(s, tower.atY(80), 128)).append('\n'));
			context.takeScreenshot("whole-forest");
			// Gelöschte Lampe über Speichern und Laden
			lamp = server.computeOnServer(s -> {
				BlockPos p = tower.atY(200);
				end(s).setBlockAndUpdate(p, Blocks.GLOWSTONE.defaultBlockState());
				check("Lampe lässt sich leeren", DrainedLampBlock.drain(end(s), p, 400));
				return p;
			});
			// Lichterkreis: Kampf an Ort und Stelle
			BlockPos ring = server.computeOnServer(s -> {
				BlockPos p = find(s, "ring_of_lights");
				StormCheck.run(s, "gamerule spawn_mobs false", "gamemode spectator @a", "execute in the_end run tp @a " + p.getX() + " 95 " + p.getZ() + " 0 40");
				return p;
			});
			context.waitTicks(260);
			BlockPos dais = server.computeOnServer(s -> {
				int lanterns = 0;
				BlockPos found = null;
				for (BlockPos p : BlockPos.betweenClosed(ring.offset(-24, 0, -24).atY(30), ring.offset(24, 0, 24).atY(110))) {
					if (end(s).getBlockState(p).is(QueenBlocks.MOON_DAIS)) found = p.immutable();
				}
				if (found != null) for (BlockPos p : BlockPos.betweenClosed(found.offset(-14, 0, -14), found.offset(14, 8, 14))) if (end(s).getBlockState(p).is(QueenBlocks.RING_LANTERN)) lanterns++;
				OUT.append("Mondsockel ").append(found).append(", Laternen ").append(lanterns).append('\n');
				check("Lichterkreis hat Sockel und acht Laternen", found != null && lanterns == 8);
				StormCheck.run(s, "gamemode survival @a", "execute in the_end run tp @a " + (found.getX() + 0.5) + " " + found.getY() + " " + (found.getZ() + 6.5) + " 180 -15");
				return found;
			});
			context.waitTicks(30);
			server.runOnServer(s -> {
				ServerPlayer p = player(s);
				ItemStack stack = new ItemStack(QueenBlocks.COCOON_LANTERN);
				p.setItemInHand(InteractionHand.MAIN_HAND, stack);
				p.gameMode.useItemOn(p, p.level(), stack, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(dais), Direction.UP, dais, false));
				check("Königin erscheint, Laterne verbraucht", queen(s, dais) != null && p.getMainHandItem().isEmpty());
			});
			int[] stuns = new int[1];
			// Laternen anzünden wie ein Spieler; sie muss hineinstürzen. Danach bekommt sie Schläge, bis alle Phasen durch sind.
			int[] phase = new int[1];
			for (int t = 0; t < 1600; t += 10) {
				boolean over = server.computeOnServer(s -> {
					NightQueen q = queen(s, dais);
					if (q == null || !q.isAlive()) return true;
					ServerPlayer p = player(s);
					p.setHealth(p.getMaxHealth());
					phase[0] = Math.max(phase[0], q.phase());
					if (q.state() == NightQueen.STUNNED) {
						stuns[0]++;
						q.hurtServer(end(s), end(s).damageSources().playerAttack(p), 30);
					} else {
						for (BlockPos l : BlockPos.betweenClosed(dais.offset(-14, 0, -14), dais.offset(14, 7, 14)))
							if (end(s).getBlockState(l).is(QueenBlocks.RING_LANTERN)) {
								p.gameMode.useItemOn(p, p.level(), p.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(l), Direction.UP, l.immutable(), false));
								break;
							}
					}
					double off = q.position().subtract(Vec3.atCenterOf(dais)).horizontalDistance();
					if (off > 30) check("Königin bleibt im Kreis (" + (int) off + ")", false);
					return false;
				});
				if (over) break;
				context.waitTicks(10);
				if (t == 100 || t == 400) context.takeScreenshot("whole-fight-" + t);
			}
			context.waitTicks(120);
			OUT.append("Treffer am Boden: ").append(stuns[0]).append(", höchste Phase ").append(phase[0]).append('\n');
			server.runOnServer(s -> {
				check("alle drei Phasen, dann besiegt", phase[0] == 3 && queen(s, dais) == null);
				Map<String, Integer> loot = new TreeMap<>();
				end(s).getEntitiesOfClass(ItemEntity.class, new AABB(dais).inflate(40)).forEach(i -> loot.merge(BuiltInRegistries.ITEM.getKey(i.getItem().getItem()).getPath(), i.getItem().getCount(), Integer::sum));
				player(s).getInventory().forEach(i -> { if (!i.isEmpty()) loot.merge(BuiltInRegistries.ITEM.getKey(i.getItem()).getPath(), i.getCount(), Integer::sum); });
				OUT.append("Beute: ").append(loot).append('\n');
				check("Flügelfächer und Mondbrosche", loot.containsKey("wing_fan") && loot.containsKey("moon_brooch"));
				check("Errungenschaft Gute Nacht", done(s, "good_night"));
				for (String a : new String[] {"hungry_caterpillar", "lights_out", "nobody_home", "fresh_air"}) {
					de.derpvpclient.lostchapters.silkwood.SilkAdvancements.award(player(s), a);
					check("Errungenschaft vergeben: " + a, done(s, a));
				}
				check("Lampe noch leer", !end(s).getBlockState(lamp).is(Blocks.GLOWSTONE) || !end(s).isLoaded(lamp));
				OUT.append("Sockel danach: ").append(end(s).getBlockState(dais)).append('\n');
			});
			context.takeScreenshot("whole-after");
		}
		try (TestSingleplayerContext world = save.open()) {
			context.waitTicks(40);
			world.getServer().runOnServer(s -> StormCheck.run(s, "gamemode spectator @a", "execute in the_end run tp @a " + lamp.getX() + " 195 " + lamp.getZ()));
			context.waitTicks(560);
			world.getServer().runOnServer(s -> check("geleerte Lampe leuchtet nach dem Laden wieder", end(s).getBlockState(lamp).is(Blocks.GLOWSTONE)));
		}
		StormCheck.write("end-whole.txt", OUT);
		if (OUT.indexOf("FEHLER") >= 0) throw new AssertionError(OUT.toString());
	}
}
