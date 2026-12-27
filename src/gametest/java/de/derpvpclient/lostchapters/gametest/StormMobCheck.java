package de.derpvpclient.lostchapters.gametest;


import de.derpvpclient.lostchapters.storm.StormBlocks;
import de.derpvpclient.lostchapters.storm.StormEntities;
import de.derpvpclient.lostchapters.storm.StormItems;
import de.derpvpclient.lostchapters.storm.StormWeather;
import de.derpvpclient.lostchapters.storm.entity.BallLightning;
import de.derpvpclient.lostchapters.storm.entity.Marmot;
import de.derpvpclient.lostchapters.storm.entity.StormBison;
import de.derpvpclient.lostchapters.storm.entity.TempleGuard;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Spieltest "storm-mobs": Bilder aller Wesen, danach prüft er zu jedem die eine Idee, die ihn ausmacht. */
final class StormMobCheck {
	private StormMobCheck() {}

	private static final StringBuilder OUT = new StringBuilder();
	private static final AABB ARENA = new AABB(-30, 190, -30, 60, 230, 60);

	private static void check(String what, boolean ok) {
		OUT.append(ok ? "OK      " : "FEHLER  ").append(what).append('\n');
	}

	private static <T extends Mob> T spawn(ServerLevel level, EntityType<T> type, double x, double z, float yaw, boolean ai) {
		T mob = type.create(level, EntitySpawnReason.COMMAND);
		mob.snapTo(x, 200, z, yaw, 0);
		mob.setYHeadRot(yaw);
		mob.setYBodyRot(yaw);
		mob.setNoAi(!ai);
		mob.setPersistenceRequired();
		level.addFreshEntity(mob);
		return mob;
	}

	private static void clear(ServerLevel level) {
		level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, ARENA, e -> !(e instanceof net.minecraft.world.entity.player.Player)).forEach(net.minecraft.world.entity.Entity::discard);
	}

	static void run(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(40);
			world.getServer().runOnServer(server -> {
				StormCheck.run(server, "time set 6000", "weather clear", "gamerule spawn_mobs false", "gamerule advance_time false", "gamerule advance_weather false", "gamemode spectator @a", "forceload add -16 -16 47 47",
					"fill -16 199 -16 47 199 15 grass_block", "fill -16 199 16 47 199 47 grass_block", "fillbiome -16 196 -16 47 207 15 lostchapters:storm_highlands", "fillbiome -16 196 16 47 207 47 lostchapters:storm_highlands");
				ServerLevel level = server.overworld();
				StormWeather.force(level, StormWeather.Phase.CALM, 100000);
				// Reihe 1: Tiere mit Jungtier, aufgeladen, liegend. Reihe 2: Gegner und Forscher.
				spawn(level, StormEntities.BISON, 0, 6, 150, false);
				spawn(level, StormEntities.BISON, 3.4, 6, 205, false).setCharged(true);
				spawn(level, StormEntities.BISON, 6, 5, 180, false).setBaby(true);
				spawn(level, StormEntities.MARMOT, 8, 4, 180, false);
				spawn(level, StormEntities.MARMOT, 9.2, 4, 220, false);
				spawn(level, StormEntities.MARMOT, 10.2, 4, 180, false).setBaby(true);
				spawn(level, StormEntities.BALL_LIGHTNING, 12, 4, 180, false).setPos(12, 201, 4);
				spawn(level, StormEntities.RESEARCHER, 14, 5, 180, false);
				spawn(level, StormEntities.RESEARCHER, 16, 5, 320, false);
				spawn(level, StormEntities.TEMPLE_GUARD, 18.5, 5, 180, false);
				spawn(level, StormEntities.STORM_ZOMBIE, 21, 5, 180, false);
				var skeleton = spawn(level, StormEntities.STORM_SKELETON, 23, 5, 180, false);
				skeleton.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(Items.BOW));
				spawn(level, StormEntities.STORM_CREEPER, 25, 5, 180, false);
				spawn(level, StormEntities.STORM_SPIDER, 27.5, 5, 200, false);
				StormCheck.run(server, "tp @a 5 201.5 -0.5 0 12");
			});
			context.getInput().pressKey(o -> o.keyToggleGui);
			context.waitTicks(60);
			context.takeScreenshot("storm-mobs-1");
			world.getServer().runOnServer(server -> StormCheck.run(server, "tp @a 13.5 201.5 0.5 0 8"));
			context.waitTicks(20);
			context.takeScreenshot("storm-mobs-2");
			world.getServer().runOnServer(server -> StormCheck.run(server, "tp @a 23 201.5 0.5 0 8"));
			context.waitTicks(20);
			context.takeScreenshot("storm-mobs-3");

			// Murmeltier pfeift und verschwindet, Bisons legen sich bei der Warnung hin.
			world.getServer().runOnServer(server -> {
				ServerLevel level = server.overworld();
				clear(level);
				StormCheck.run(server, "tp @a 5 201.5 -0.5 0 12");
				spawn(level, StormEntities.MARMOT, 8, 5, 180, true);
				spawn(level, StormEntities.BISON, 2, 6, 180, true);
				spawn(level, StormEntities.BISON, 5, 8, 180, true);
				StormWeather.force(level, StormWeather.Phase.WARNING, 100000);
			});
			context.waitTicks(80);
			context.takeScreenshot("storm-mobs-4-lying");
			world.getServer().runOnServer(server -> {
				ServerLevel level = server.overworld();
				check("Bisons liegen vor dem Gewitter", level.getEntitiesOfClass(StormBison.class, ARENA).stream().allMatch(StormBison::isLying));
				spawn(level, net.minecraft.world.entity.EntityTypes.HUSK, 14, 5, 90, false);
			});
			context.waitTicks(40);
			world.getServer().runOnServer(server -> {
				ServerLevel level = server.overworld();
				check("Murmeltier verschwindet vor dem Monster im Bau", level.getEntitiesOfClass(Marmot.class, ARENA).stream().allMatch(Marmot::isBurrowed));
				StormWeather.force(level, StormWeather.Phase.STORM, 100000);
				StormBison direct = level.getEntitiesOfClass(StormBison.class, ARENA).getFirst();
				float before = direct.getHealth();
				StormWeather.bolt(level, direct.position());
				OUT.append("Leben vor dem Blitz ").append(before).append('\n');
			});
			context.waitTicks(20);
			world.getServer().runOnServer(server -> {
				ServerLevel level = server.overworld();
				StormBison direct = level.getEntitiesOfClass(StormBison.class, ARENA, StormBison::isCharged).stream().findFirst().orElse(null);
				check("Bison ist nach dem Blitz aufgeladen und unverletzt", direct != null && direct.getHealth() == direct.getMaxHealth());
				if (direct != null) direct.shear(level, SoundSource.PLAYERS, new ItemStack(Items.SHEARS));
				check("Schur gibt Funkenwolle", level.getEntitiesOfClass(ItemEntity.class, ARENA).stream().anyMatch(i -> i.getItem().is(StormBlocks.SPARK_WOOL.asItem())) && !direct.isCharged());
				clear(level);
				// Kugelblitz und Blitzableiter.
				StormCheck.run(server, "setblock 5 200 5 lightning_rod");
				spawn(level, StormEntities.BALL_LIGHTNING, 8, 5, 0, true).setPos(8.5, 201, 5.5);
				check("Sturmcreeper erscheint im Gewitter geladen", StormEntities.STORM_CREEPER.spawn(level, new BlockPos(20, 200, 20), EntitySpawnReason.NATURAL).isPowered());
				var researcher = spawn(level, StormEntities.RESEARCHER, 20, 5, 0, false);
				check("Sturmforscher hat 7 Angebote (" + researcher.getOffers().size() + ")", researcher.getOffers().size() == 7);
				for (var o : researcher.getOffers()) OUT.append("  ").append(o.getCostA()).append(" -> ").append(o.getResult()).append('\n');
			});
			context.waitTicks(60);
			world.getServer().runOnServer(server -> {
				ServerLevel level = server.overworld();
				check("Kugelblitz entlädt sich am Blitzableiter und lässt einen Funkenkern zurück", level.getEntitiesOfClass(BallLightning.class, ARENA).isEmpty()
					&& level.getEntitiesOfClass(ItemEntity.class, ARENA).stream().anyMatch(i -> i.getItem().is(StormItems.SPARK_CORE)));
				clear(level);
				StormCheck.run(server, "setblock 5 200 5 air", "gamemode survival @a", "tp @a 5.5 200 5.5", "item replace entity @a armor.chest with iron_chestplate", "effect clear @a");
				spawn(level, StormEntities.BALL_LIGHTNING, 13, 5.5, 0, true);
			});
			context.waitTicks(100);
			world.getServer().runOnServer(server -> {
				ServerLevel level = server.overworld();
				var player = server.getPlayerList().getPlayers().getFirst();
				check("Kugelblitz trifft den Spieler in Eisenrüstung (Leben " + player.getHealth() + ")", player.getHealth() < 20 && level.getEntitiesOfClass(BallLightning.class, ARENA).isEmpty());
				clear(level);
				StormWeather.force(level, StormWeather.Phase.CALM, 100000);
				StormCheck.run(server, "effect give @a instant_health 1 10", "tp @a 5.5 200 5.5 -90 0");
				spawn(level, StormEntities.TEMPLE_GUARD, 11.5, 5.5, 90, true);
			});
			context.waitTicks(60);
			Vec3 still = world.getServer().computeOnServer(server -> server.overworld().getEntitiesOfClass(TempleGuard.class, ARENA).getFirst().position());
			check("Tempelwache steht ohne Donner still", Math.abs(still.x - 11.5) < 0.05);
			world.getServer().runOnServer(server -> StormWeather.bolt(server.overworld(), new Vec3(11, 200, 25)));
			context.waitTicks(6);
			context.takeScreenshot("storm-mobs-5-guard-step");
			context.waitTicks(14);
			Vec3 step = world.getServer().computeOnServer(server -> server.overworld().getEntitiesOfClass(TempleGuard.class, ARENA).getFirst().position());
			check("Ein Donner, ein Schritt (" + String.format("%.1f", still.x - step.x) + " Blöcke)", still.x - step.x > 1);
			world.getServer().runOnServer(server -> StormCheck.run(server, "tp @a " + (step.x - 1.8) + " 200 5.5 -90 0"));
			context.waitTicks(10);
			world.getServer().runOnServer(server -> StormWeather.bolt(server.overworld(), new Vec3(11, 200, 25)));
			context.waitTicks(20);
			world.getServer().runOnServer(server -> {
				var player = server.getPlayerList().getPlayers().getFirst();
				check("Steht der Spieler davor, schlägt sie zu (Leben " + player.getHealth() + ")", player.getHealth() < 20);
			});
		}
		StormCheck.write("storm-mobs-result.txt", OUT);
		if (OUT.indexOf("FEHLER") >= 0) throw new AssertionError(OUT);
	}
}
