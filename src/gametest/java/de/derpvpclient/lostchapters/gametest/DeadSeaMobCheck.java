package de.derpvpclient.lostchapters.gametest;

import de.derpvpclient.lostchapters.deadsea.DeadSeaEntities;
import de.derpvpclient.lostchapters.deadsea.entity.Ammonite;
import de.derpvpclient.lostchapters.deadsea.entity.PickledPiglin;
import de.derpvpclient.lostchapters.deadsea.entity.ReefMoray;
import de.derpvpclient.lostchapters.deadsea.entity.SaltRay;
import de.derpvpclient.lostchapters.deadsea.entity.Saltling;
import java.util.concurrent.atomic.AtomicReference;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;

/** Spieltest "nether-mobs": Bilder aller Tiere und Gegner, danach die eine Idee, die jedes Wesen ausmacht. */
final class DeadSeaMobCheck {
	private DeadSeaMobCheck() {}

	private static final StringBuilder OUT = new StringBuilder();

	static void check(String what, boolean ok) {
		OUT.append(ok ? "OK      " : "FEHLER  ").append(what).append('\n');
	}

	static <T extends Mob> T spawn(ServerLevel level, EntityType<T> type, double x, double y, double z, float yaw, boolean ai) {
		T mob = type.create(level, EntitySpawnReason.COMMAND);
		mob.snapTo(x, y, z, yaw, 0);
		mob.setYHeadRot(yaw);
		mob.setYBodyRot(yaw);
		mob.setNoAi(!ai);
		mob.setPersistenceRequired();
		level.addFreshEntity(mob);
		return mob;
	}

	private static void clear(ServerLevel level) {
		level.getEntitiesOfClass(Entity.class, new AABB(-40, -64, -40, 60, 0, 60), e -> !(e instanceof Player)).forEach(Entity::discard);
	}

	static void run(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			var server = world.getServer();
			server.runOnServer(s -> {
				StormCheck.run(s, "gamerule spawn_mobs false", "time set 6000", "gamemode spectator @a", "fill -10 -61 -10 40 -61 30 lostchapters:salt_crust", "difficulty normal");
				ServerLevel level = s.overworld();
				spawn(level, DeadSeaEntities.SALT_RAY, 0, -60, 6, 200, false);
				SaltRay baby = spawn(level, DeadSeaEntities.SALT_RAY, 3, -60, 5, 160, false);
				baby.setBaby(true);
				spawn(level, DeadSeaEntities.AMMONITE, 6, -60, 5, 215, false);
				spawn(level, DeadSeaEntities.AMMONITE, 8, -60, 5, 100, false);
				spawn(level, DeadSeaEntities.AMMONITE, 9.5, -60, 4, 180, false).setBaby(true);
				spawn(level, DeadSeaEntities.SALTLING, 12, -60, 5, 180, false);
				spawn(level, DeadSeaEntities.PICKLED_PIGLIN, 14.5, -60, 5, 180, false);
				spawn(level, DeadSeaEntities.PICKLED_PIGLIN, 16, -60, 5, 130, false);
				spawn(level, DeadSeaEntities.FISHBONE_SKELETON, 18, -60, 5, 180, false).setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BOW));
				spawn(level, DeadSeaEntities.REEF_MORAY, 21, -60, 5, 180, false);
			});
			context.getInput().pressKey(o -> o.keyToggleGui);
			context.waitTicks(40);
			for (String[] at : new String[][] {{"1", "2.5 -58.5 0 0 18"}, {"2", "9 -58.5 0.5 0 15"}, {"3", "16.5 -58.8 0.5 -15 10"}}) {
				server.runOnServer(s -> StormCheck.run(s, "tp @a " + at[1]));
				context.waitTicks(20);
				context.takeScreenshot("nether-mobs-" + at[0]);
			}

			// Salzling: schläft, bis nebenan abgebaut wird. Lauge löst ihn auf.
			AtomicReference<Mob> a = new AtomicReference<>(), b = new AtomicReference<>(), c = new AtomicReference<>();
			server.runOnServer(s -> {
				ServerLevel level = s.overworld();
				clear(level);
				StormCheck.run(s, "gamemode survival @a", "tp @a 0 -60 0 0 20", "effect give @a resistance infinite 4 true", "attribute @p knockback_resistance base set 1", "fill 14 -61 14 17 -61 17 lostchapters:brine");
				a.set(spawn(level, DeadSeaEntities.SALTLING, 0, -60, 4, 180, true));
				b.set(spawn(level, DeadSeaEntities.SALTLING, 16, -60.5, 16, 180, true));
				c.set(spawn(level, DeadSeaEntities.SALT_RAY, 15, -58, 15, 180, true));
			});
			context.waitTicks(30);
			server.runOnServer(s -> {
				check("Salzling schläft neben dem Spieler", !((Saltling) a.get()).isAwake());
				Player p = s.getPlayerList().getPlayers().getFirst();
				Saltling.disturb(s.overworld(), new BlockPos(1, -61, 2), p);
				check("Abbauen weckt ihn", ((Saltling) a.get()).isAwake());
			});
			context.waitTicks(14);
			context.takeScreenshot("nether-mobs-saltling");
			context.waitTicks(80);
			server.runOnServer(s -> {
				check("Lauge schadet dem Salzling", b.get().getHealth() < b.get().getMaxHealth() || !b.get().isAlive());
				check("Rochen schwebt über Lauge (y " + c.get().getY() + ")", c.get().getY() > -60.6);
				clear(s.overworld());
				a.set(spawn(s.overworld(), DeadSeaEntities.PICKLED_PIGLIN, 0, -60, 3.5, 180, true));
				StormCheck.run(s, "tp @a 0 -60 0 0 20", "item replace entity @p armor.head with golden_helmet");
			});
			context.waitTicks(30);
			server.runOnServer(s -> {
				check("Mit Gold bleibt der Piglin starr", !((PickledPiglin) a.get()).isAwake());
				StormCheck.run(s, "item replace entity @p armor.head with air");
			});
			context.waitTicks(12);
			context.takeScreenshot("nether-mobs-piglin");
			server.runOnServer(s -> {
				check("Ohne Gold wacht er auf", ((PickledPiglin) a.get()).isAwake());
				clear(s.overworld());
				StormCheck.run(s, "attribute @p knockback_resistance base set 1", "effect clear @a", "effect give @a instant_health 1 5", "tp @a 0 -60 0 0 20");
				a.set(spawn(s.overworld(), DeadSeaEntities.REEF_MORAY, 0, -60, 2.8, 180, true));
			});
			context.waitTicks(33);
			server.runOnServer(s -> {
				check("Muräne warnt erst", ((ReefMoray) a.get()).eyesGlow());
				check("vor dem Schnapper kein Schaden", s.getPlayerList().getPlayers().getFirst().getHealth() >= 20);
			});
			context.waitTicks(10);
			context.takeScreenshot("nether-mobs-moray");
			context.waitTicks(10);
			server.runOnServer(s -> {
				check("dann beißt sie zu", s.getPlayerList().getPlayers().getFirst().getHealth() < 20);
				clear(s.overworld());
				a.set(spawn(s.overworld(), DeadSeaEntities.AMMONITE, 0, -60, 4, 180, true));
				b.set(spawn(s.overworld(), DeadSeaEntities.FISHBONE_SKELETON, 2, -60, 5, 180, false));
			});
			context.waitTicks(20);
			context.takeScreenshot("nether-mobs-ammonite");
			server.runOnServer(s -> {
				check("Ammonit verkriecht sich vor Gegnern", ((Ammonite) a.get()).isHiding());
				float before = a.get().getHealth();
				a.get().hurtServer(s.overworld(), s.overworld().damageSources().mobAttack(b.get()), 5);
				check("im Haus kaum Schaden (" + (before - a.get().getHealth()) + ")", before - a.get().getHealth() < 1.5F);
				s.overworld().getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, a.get().getBoundingBox().inflate(30)).forEach(net.minecraft.world.entity.Entity::discard);
			});
			context.waitTicks(130);
			server.runOnServer(s -> {
				check("Ohne Gefahr kommt er wieder heraus", !((de.derpvpclient.lostchapters.deadsea.entity.Ammonite) a.get()).isHiding());
				clear(s.overworld());
				SaltRay ray = spawn(s.overworld(), DeadSeaEntities.SALT_RAY, 0, -60, 3, 0, true);
				ray.setTame(true);
				s.getPlayerList().getPlayers().getFirst().startRiding(ray);
				a.set(ray);
			});
			context.getInput().holdKey(o -> o.keyUp);
			context.waitTicks(40);
			context.getInput().releaseKey(o -> o.keyUp);
			server.runOnServer(s -> check("Rochen trägt den Reiter vorwärts (z " + a.get().getZ() + ")", a.get().getZ() > 8));
		}
		StormCheck.write("nether-mobs.txt", OUT);
	}
}
