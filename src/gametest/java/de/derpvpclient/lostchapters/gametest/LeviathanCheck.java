package de.derpvpclient.lostchapters.gametest;

import de.derpvpclient.lostchapters.deadsea.DeadSeaBlocks;
import de.derpvpclient.lostchapters.deadsea.DeadSeaEntities;
import de.derpvpclient.lostchapters.deadsea.DeadSeaItems;
import de.derpvpclient.lostchapters.deadsea.block.PetrifiedHeartBlock;
import de.derpvpclient.lostchapters.deadsea.entity.Leviathan;
import de.derpvpclient.lostchapters.dungeon.Dungeons;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Spieltests "nether-boss" (Ruf, jeder Angriff, Kruste, Phasen, Beute) und "nether-harpoon" (Harpune und Laugenring). */
final class LeviathanCheck {
	private LeviathanCheck() {}

	private static final StringBuilder OUT = new StringBuilder();
	private static final BlockPos HEART = new BlockPos(0, -58, 0);

	private static void check(String what, boolean ok) {
		OUT.append(ok ? "OK      " : "FEHLER  ").append(what).append('\n');
	}

	private static ServerPlayer player(MinecraftServer s) {
		return s.getPlayerList().getPlayers().getFirst();
	}

	private static Leviathan boss(MinecraftServer s) {
		return s.overworld().getEntitiesOfClass(Leviathan.class, new AABB(HEART).inflate(60)).stream().findFirst().orElse(null);
	}

	static void run(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			var server = world.getServer();
			server.runOnServer(s -> StormCheck.run(s, "gamerule spawn_mobs false", "time set 6000", "difficulty normal", "forceload add -32 -32 31 31", "fill -31 -60 -31 0 -59 0 lostchapters:salt_crust", "fill 1 -60 -31 31 -59 0 lostchapters:salt_crust",
				"fill -31 -60 1 0 -59 31 lostchapters:salt_crust", "fill 1 -60 1 31 -59 31 lostchapters:salt_crust", "fill 11 -60 -3 16 -59 2 lostchapters:brine", "setblock 0 -58 0 lostchapters:petrified_heart",
				"gamemode survival @a", "effect give @a resistance infinite 4 true", "effect give @a regeneration infinite 4 true", "attribute @p knockback_resistance base set 1", "tp @a 0 -58 -2.5 0 25", "give @p lostchapters:salt_heart"));
			context.waitTicks(30);
			server.runOnServer(s -> {
				ServerPlayer p = player(s);
				ItemStack heart = new ItemStack(DeadSeaItems.SALT_HEART);
				p.setItemInHand(InteractionHand.MAIN_HAND, heart);
				p.gameMode.useItemOn(p, s.overworld(), heart, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(HEART), Direction.NORTH, HEART, false));
				check("Salzherz weckt das Herz", s.overworld().getBlockState(HEART).getValue(PetrifiedHeartBlock.BEATING) && heart.isEmpty());
				check("Leviathan ist da", boss(s) != null);
				StormCheck.run(s, "tp @a -14 -54 -14 -45 20");
				player(s).setNoGravity(true);
			});
			context.waitTicks(45);
			context.takeScreenshot("nether-boss-cruise");
			String[] names = {"leap", "snap", "rain", "wave"};
			int[] kinds = {Leviathan.WARN, Leviathan.SNAP, Leviathan.RAIN, Leviathan.WAVE};
			for (int i = 0; i < 4; i++) {
				int kind = kinds[i];
				server.runOnServer(s -> {
					StormCheck.run(s, "tp @a -8 -58 -8 -45 5");
					player(s).setNoGravity(false);
					boss(s).snapTo(6, HEART.getY() - Leviathan.DEPTH, 6, 135, 0);
					boss(s).begin(kind, player(s));
				});
				int seen = -1, shots = 0;
				for (int t = 0; t < 130 && shots < 3; t++) {
					context.waitTick();
					int[] now = server.computeOnServer(s -> new int[] {boss(s).state(), boss(s).tickCount});
					if (now[0] != seen) {
						seen = now[0];
						if (seen == Leviathan.STALK || seen == Leviathan.CRUISE) continue;
						context.waitTicks(seen == Leviathan.WARN ? 22 : seen == Leviathan.LEAP ? 11 : seen == Leviathan.SNAP ? 17 : seen == Leviathan.RAIN ? 44 : seen == Leviathan.WAVE ? 34 : 4);
						context.takeScreenshot("nether-boss-" + names[i] + "-" + shots++);
					}
				}
			}
			// Von der Seite, ganz zu sehen
			server.runOnServer(s -> {
				boss(s).snapTo(4, HEART.getY(), 10, 90, 0);
				boss(s).begin(Leviathan.RAIN, player(s));
			});
			context.waitTicks(75);
			server.runOnServer(s -> {
				Leviathan b = boss(s);
				Vec3 side = b.position().add(Vec3.directionFromRotation(0, b.getYRot() + 75).scale(11));
				player(s).setNoGravity(true);
				StormCheck.run(s, "tp @a " + side.x + " -55 " + side.z + " facing entity @e[type=lostchapters:leviathan,limit=1] eyes");
			});
			context.waitTicks(5);
			context.takeScreenshot("nether-boss-side");

			// Kruste: fast kein Schaden; Landung in der Lauge löst sie.
			server.runOnServer(s -> {
				Leviathan b = boss(s);
				check("sichtbar ist er treffbar", !b.isSubmerged());
				float before = b.getHealth();
				b.hurtServer(s.overworld(), s.overworld().damageSources().playerAttack(player(s)), 20);
				check("Kruste hält Schläge ab (" + (before - b.getHealth()) + " von 20)", before - b.getHealth() < 3.5F);
				player(s).setNoGravity(false);
				StormCheck.run(s, "tp @a 13 -58 -0.5 0 10");
				b.snapTo(2, HEART.getY() - Leviathan.DEPTH, 8, 0, 0);
				b.begin(Leviathan.WARN, player(s));
			});
			context.waitTicks(20);
			server.runOnServer(s -> StormCheck.run(s, "tp @a 6 -58 -9 -40 10"));
			boolean beached = false;
			for (int t = 0; t < 80 && !beached; t++) {
				context.waitTick();
				beached = server.computeOnServer(s -> boss(s).state() == Leviathan.BEACHED);
			}
			boolean stranded = beached;
			context.waitTicks(16);
			context.takeScreenshot("nether-boss-beached");
			server.runOnServer(s -> {
				Leviathan b = boss(s);
				check("in der Lauge strandet er ohne Kruste", stranded && !b.hasCrust());
				float before = b.getHealth();
				b.hurtServer(s.overworld(), s.overworld().damageSources().playerAttack(player(s)), 20);
				check("ohne Kruste voller Schaden (" + (before - b.getHealth()) + ")", before - b.getHealth() > 12);
				b.setHealth(b.getMaxHealth() * 0.6F);
			});
			context.waitTicks(4);
			server.runOnServer(s -> {
				check("Phase 2", boss(s).phase() == 2);
				boss(s).setHealth(boss(s).getMaxHealth() * 0.3F);
				StormCheck.run(s, "tp @a -11 -55 -11 -45 25");
				player(s).setNoGravity(true);
			});
			context.waitTicks(12);
			context.takeScreenshot("nether-boss-pool");
			server.runOnServer(s -> {
				check("Phase 3 öffnet das Becken", boss(s).phase() == 3 && s.overworld().getBlockState(HEART.offset(4, -1, 0)).is(DeadSeaBlocks.BRINE));
				check("das Herz steht noch", s.overworld().getBlockState(HEART).is(DeadSeaBlocks.PETRIFIED_HEART));
				boss(s).kill(s.overworld());
			});
			context.waitTicks(40);
			context.takeScreenshot("nether-boss-death");
			context.waitTicks(60);
			server.runOnServer(s -> {
				List<ItemStack> loot = s.overworld().getEntitiesOfClass(ItemEntity.class, new AABB(HEART).inflate(40)).stream().map(ItemEntity::getItem).toList();
				check("Beute " + loot, loot.stream().anyMatch(i -> i.is(DeadSeaItems.BONE_HARPOON)) && loot.stream().anyMatch(i -> i.is(Dungeons.BRINE_RING)));
				check("Herz steht wieder still", !s.overworld().getBlockState(HEART).getValue(PetrifiedHeartBlock.BEATING));
				ServerPlayer p = player(s);
				p.setNoGravity(false);
				Leviathan.summon(s.overworld(), HEART);
				check("neuer Ruf salzt das Becken zu", !s.overworld().getBlockState(HEART.offset(4, -1, 0)).is(DeadSeaBlocks.BRINE) && s.overworld().getBlockState(new BlockPos(13, -59, 0)).is(DeadSeaBlocks.BRINE));
			});
		}
		StormCheck.write("nether-boss.txt", OUT);
	}

	static void harpoon(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			var server = world.getServer();
			Mob[] foe = new Mob[1];
			server.runOnServer(s -> {
				StormCheck.run(s, "gamerule spawn_mobs false", "time set 6000", "difficulty normal", "fill -10 -61 -10 10 -61 30 lostchapters:salt_crust", "gamemode survival @a", "effect give @a resistance infinite 4 true",
					"tp @a 0 -60 0 0 3", "fill -3 -60 24 3 -50 26 lostchapters:reef_rock", "item replace entity @p weapon.mainhand with lostchapters:bone_harpoon");
				foe[0] = DeadSeaMobCheck.spawn(s.overworld(), DeadSeaEntities.PICKLED_PIGLIN, 0, -60, 12, 180, true);
			});
			context.waitTicks(30);
			context.takeScreenshot("nether-harpoon-hand");
			context.getInput().pressKey(o -> o.keyUse);
			context.waitTicks(5);
			context.takeScreenshot("nether-harpoon-throw");
			context.waitTicks(25);
			server.runOnServer(s -> {
				check("kleiner Gegner wird herangezogen (z " + foe[0].getZ() + ", Leben " + foe[0].getHealth() + ")", foe[0].getZ() < 5 && foe[0].getHealth() < 24);
				foe[0].discard();
				check("Harpune ist wieder am Schaft", !player(s).getMainHandItem().has(de.derpvpclient.lostchapters.deadsea.BoneHarpoonItem.THROWN));
				StormCheck.run(s, "tp @a 0 -60 4 0 -22");
			});
			context.waitTicks(15);
			context.getInput().pressKey(o -> o.keyTogglePerspective);
			context.getInput().pressKey(o -> o.keyUse);
			context.waitTicks(17);
			context.takeScreenshot("nether-harpoon-pull");
			context.waitTicks(20);
			server.runOnServer(s -> {
				check("Felsen zieht den Werfer (" + player(s).position() + ")", player(s).getZ() > 18);
				Dungeons.worn(player(s)).setItem(1, new ItemStack(Dungeons.BRINE_RING));
				StormCheck.run(s, "tp @a 0 -60 0 160 0", "effect clear @a");
			});
			context.waitTicks(15);
			server.runOnServer(s -> {
				check("angelegt", Dungeons.wears(player(s), Dungeons.BRINE_RING));
				player(s).igniteForSeconds(8);
			});
			context.waitTicks(4);
			server.runOnServer(s -> {
				check("Laugenring löscht", !player(s).isOnFire());
				StormCheck.run(s, "setblock 0 -60 0 lostchapters:brine", "tp @a 0.5 -60 0.5 160 0");
			});
			context.waitTicks(10);
			context.takeScreenshot("nether-harpoon-back");
		}
		StormCheck.write("nether-harpoon.txt", OUT);
	}
}
