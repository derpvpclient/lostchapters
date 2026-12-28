package de.derpvpclient.lostchapters.gametest;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.caravan.CaravanBlocks;
import de.derpvpclient.lostchapters.caravan.CaravanItems;
import de.derpvpclient.lostchapters.caravan.entity.CaravanEntities;
import de.derpvpclient.lostchapters.caravan.entity.CaravanTrader;
import de.derpvpclient.lostchapters.caravan.entity.LoadGiant;
import de.derpvpclient.lostchapters.caravan.entity.SandSailer;
import de.derpvpclient.lostchapters.caravan.world.CaravanRoutes;
import de.derpvpclient.lostchapters.caravan.world.Mirages;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/** Spieltests "caravan-ride" (mitfahren, umherlaufen, Glocke, Überfall, Preise) und "caravan-life" (Tiere, Gegner, Segler, Peitsche, Fata Morgana). */
final class CaravanRideCheck {
	private CaravanRideCheck() {}

	private static ServerPlayer player(MinecraftServer s) {
		return s.getPlayerList().getPlayers().getFirst();
	}

	private static LoadGiant giant(MinecraftServer s) {
		return s.overworld().getEntities(CaravanEntities.LOAD_GIANT, LoadGiant::isCaravan).stream().findFirst().orElse(null);
	}

	private static boolean has(MinecraftServer s, String name) {
		return player(s).getAdvancements().getOrStartProgress(s.getAdvancements().get(Ids.of("caravan/" + name))).isDone();
	}

	/** Abstand des Spielers zum Lastriesen, in dessen Blickrichtung gedreht. */
	private static String local(Vec3 p, Vec3 g) {
		return String.format("%.2f/%.2f/%.2f", p.x - g.x, p.y - g.y, p.z - g.z);
	}

	static void ride(ClientGameTestContext context) {
		StringBuilder out = new StringBuilder();
		try (TestSingleplayerContext world = CaravanCheck.flat(context, "difficulty normal", "gamemode survival @a", "tp @a 4 -60 4", "setblock 100 -60 0 lostchapters:caravan_bell", "setblock 102 -61 3 water", "setblock 98 -60 3 campfire")) {
			var server = world.getServer();
			BlockPos bell = new BlockPos(100, -60, 0);
			server.runOnServer(s -> {
				CaravanRoutes.of(s.overworld()).addBell(s.overworld(), bell);
				CaravanRoutes.Route r = CaravanRoutes.of(s.overworld()).start(s.overworld(), new BlockPos(0, -60, 0), 100);
				r.to = bell;
				r.bell = true;
				r.from = new BlockPos(0, -60, 0);
			});
			context.waitTicks(40);
			server.runOnServer(s -> {
				ServerPlayer p = player(s);
				LoadGiant g = giant(s);
				g.interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO);
				out.append("ohne Smaragde oben: ").append(g.carries(p));
				p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.EMERALD, 5));
				g.interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO);
				out.append(", danach Smaragde ").append(p.getMainHandItem().getCount()).append(", Ort ").append(local(p.position(), g.position())).append('\n');
			});
			context.waitTicks(20);
			for (int i = 0; i < 34; i++) {
				if (i == 10) context.getInput().holdKeyFor(o -> o.keyUp, 6);
				if (i == 14) context.getInput().holdKeyFor(o -> o.keyJump, 2);
				if (i == 3) server.runOnServer(s -> StormCheck.run(s, "rotate @a -50 12"));
				if (i == 20) context.getInput().pressKey(o -> o.keyTogglePerspective);
				if (i == 23) for (int k = 0; k < 2; k++) context.getInput().pressKey(o -> o.keyTogglePerspective);
				if (i == 4 || i == 22) context.takeScreenshot("caravan-ride-" + i);
				context.waitTicks(20);
				String client = context.computeOnClient(mc -> {
					for (var e : mc.level.entitiesForRendering()) if (e instanceof LoadGiant g) return local(mc.player.position(), g.position()) + (mc.player.onGround() ? " steht" : " fällt");
					return "?";
				});
				server.runOnServer(s -> {
					LoadGiant g = giant(s);
					if (g != null) out.append(String.format("%5.1f ", g.getX())).append("Server ").append(local(player(s).position(), g.position())).append(g.carries(player(s)) ? " oben" : " NICHT OBEN").append(", Client ").append(client).append('\n');
				});
			}
			context.waitTicks(120);
			context.takeScreenshot("caravan-ride-home");
			server.runOnServer(s -> {
				out.append("Mitgefahren: ").append(has(s, "hitched_ride")).append(", Zuhause: ").append(has(s, "next_stop_home")).append(", rastet: ").append(CaravanRoutes.of(s.overworld()).all().getFirst().isResting(s.overworld())).append('\n');
				out.append("Preis eines Händlers: ").append(prices(s)).append('\n');
				StormCheck.run(s, "time set 18000", "effect give @a resistance 60 5", "effect give @a night_vision 60");
				giant(s).alarm();
			});
			context.waitTicks(300);
			context.takeScreenshot("caravan-raid");
			server.runOnServer(s -> StormCheck.run(s, "rotate @a 0 60"));
			context.waitTicks(200);
			context.takeScreenshot("caravan-raid-below");
			server.runOnServer(s -> {
				LoadGiant g = giant(s);
				out.append("Überfall: ").append(CaravanCheck.around(s.overworld(), g.blockPosition(), 40)).append(", Leben ").append(g.getHealth()).append(" von ").append(g.getMaxHealth()).append('\n');
				for (var h : s.overworld().getEntities(EntityTypes.HUSK, h -> true)) h.kill(s.overworld());
			});
			context.waitTicks(60);
			server.runOnServer(s -> {
				out.append("Dankbar: ").append(CaravanRoutes.of(s.overworld()).isGratefulTo(player(s))).append(", Preise danach: ").append(prices(s)).append('\n');
				LoadGiant g = giant(s);
				g.hurtServer(s.overworld(), s.overworld().damageSources().playerAttack(player(s)), 2);
				out.append("Nach einem Angriff verärgert: ").append(CaravanRoutes.of(s.overworld()).isAngryAt(player(s))).append('\n');
			});
		}
		StormCheck.write("caravan-ride.txt", out);
	}

	private static String prices(MinecraftServer s) {
		StringBuilder b = new StringBuilder();
		for (CaravanTrader t : s.overworld().getEntities(CaravanEntities.TRADER, t -> true)) {
			t.mobInteract(player(s), InteractionHand.MAIN_HAND);
			for (var o : t.getOffers()) b.append(o.getCostA().getCount()).append(' ').append(o.getCostA().getItem()).append(" > ").append(o.getResult()).append("; ");
			player(s).closeContainer();
			break;
		}
		return b.toString();
	}

	static void life(ClientGameTestContext context) {
		StringBuilder out = new StringBuilder();
		try (TestSingleplayerContext world = CaravanCheck.flat(context, "difficulty normal", "gamemode survival @a", "tp @a 0 -60 -20 0 5", "fill -30 -62 30 30 -61 150 sand", "effect give @a resistance 600 4", "effect give @a saturation 600 1")) {
			var server = world.getServer();
			// Skorpion: vergräbt sich, warnt, sticht
			server.runOnServer(s -> StormCheck.run(s, "summon lostchapters:sand_scorpion 0 -60 -8"));
			for (int i = 0; i < 6; i++) {
				context.waitTicks(25);
				if (i % 2 == 1) context.takeScreenshot("caravan-scorpion-" + i);
			}
			server.runOnServer(s -> {
				out.append("Skorpion: Spieler-Effekte ").append(player(s).getActiveEffects().stream().map(e -> e.getEffect().getRegisteredName()).toList()).append(", ").append(CaravanCheck.around(s.overworld(), new BlockPos(0, -60, -10), 20)).append('\n');
				StormCheck.run(s, "kill @e[type=!player]", "effect clear @a poison", "tp @a 0 -60 -20 0 15", "summon lostchapters:jar_crawler 0 -60 -13");
			});
			for (int i = 0; i < 4; i++) {
				context.waitTicks(30);
				context.takeScreenshot("caravan-jar-" + i);
			}
			server.runOnServer(s -> {
				for (var c : s.overworld().getEntities(CaravanEntities.JAR_CRAWLER, c -> true)) c.hurtServer(s.overworld(), s.overworld().damageSources().playerAttack(player(s)), 6);
				out.append("Krug zerschlagen: ").append(has(s, "not_all_jars")).append('\n');
				StormCheck.run(s, "kill @e[type=!player]", "tp @a 0 -60 -20 0 5", "summon skeleton 0 -60 -17 {equipment:{mainhand:{id:\"minecraft:bow\"},head:{id:\"minecraft:iron_helmet\"}}}", "item replace entity @a weapon.mainhand with lostchapters:stinger_whip");
			});
			context.waitTicks(5);
			server.runOnServer(s -> {
				for (var c : s.overworld().getEntities(EntityTypes.SKELETON, c -> true)) {
					player(s).attack(c);
					out.append("Peitsche: Skelett hält ").append(c.getMainHandItem()).append(", Errungenschaft ").append(has(s, "dusted_off")).append('\n');
				}
				StormCheck.run(s, "kill @e[type=!player]", "tp @a 0 -60 -20 0 10");
				for (int i = 0; i < 3; i++) StormCheck.run(s, "summon lostchapters:ostrich " + (i * 3 - 3) + " -60 -10", "summon lostchapters:jerboa " + (i * 2 - 2) + " -60 -14");
				StormCheck.run(s, "summon lostchapters:load_giant 10 -60 0 {Age:-24000}", "setblock 5 -60 -8 lostchapters:ostrich_egg[hatch=2]");
			});
			context.waitTicks(60);
			context.takeScreenshot("caravan-animals-0");
			// Straußenei ausbrüten, Fohlen zähmen
			server.runOnServer(s -> {
				BlockPos egg = new BlockPos(5, -60, -8);
				for (int i = 0; i < 400 && s.overworld().getBlockState(egg).is(CaravanBlocks.OSTRICH_EGG); i++) s.overworld().getBlockState(egg).randomTick(s.overworld(), egg, s.overworld().getRandom());
				out.append("Aus dem Ei geschlüpft: ").append(s.overworld().getEntities(CaravanEntities.OSTRICH, LivingEntity::isBaby).size()).append('\n');
				ServerPlayer p = player(s);
				p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(CaravanItems.DATES, 64));
				int fed = 0;
				for (LoadGiant g : s.overworld().getEntities(CaravanEntities.LOAD_GIANT, g -> true)) {
					while (!g.isTame() && fed < 40) {
						g.mobInteract(p, InteractionHand.MAIN_HAND);
						fed++;
					}
					g.setAge(0);
					out.append("Jungtier gezähmt nach Datteln: ").append(fed).append(", ").append(g.isTame()).append('\n');
					for (int i = 0; i < 5; i++) {
						p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.CHEST));
						if (i < 4) g.interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO);
					}
					p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
					out.append("Truhen: ").append(g.chests()).append('\n');
					g.interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO);
					out.append("Reitet: ").append(p.getVehicle() == g).append('\n');
				}
			});
			context.waitTicks(20);
			context.getInput().pressKey(o -> o.keyTogglePerspective);
			double from = server.computeOnServer(s -> player(s).getZ() + player(s).getX());
			context.getInput().holdKeyFor(o -> o.keyUp, 60);
			context.takeScreenshot("caravan-own-giant");
			server.runOnServer(s -> {
				out.append("Geritten: ").append(String.format("%.1f", Math.abs(player(s).getZ() + player(s).getX() - from))).append('\n');
				player(s).stopRiding();
				StormCheck.run(s, "kill @e[type=!player]", "tp @a 0 -60 -20 0 5");
				SandSailer sail = CaravanEntities.SAND_SAILER.create(s.overworld(), net.minecraft.world.entity.EntitySpawnReason.EVENT);
				sail.snapTo(0.5, -60, -18, 0, 0);
				s.overworld().addFreshEntity(sail);
				player(s).startRiding(sail);
			});
			context.waitTicks(10);
			context.getInput().holdKeyFor(o -> o.keyUp, 100);
			context.takeScreenshot("caravan-sailer");
			server.runOnServer(s -> out.append("Segler nach 5 s: ").append(String.format("%.1f", player(s).getZ() + 18)).append(" Blöcke\n"));
			context.getInput().holdKeyFor(o -> o.keyUp, 100);
			server.runOnServer(s -> {
				out.append("Segler nach 10 s: ").append(String.format("%.1f", player(s).getZ() + 18)).append(" Blöcke\n");
				player(s).stopRiding();
				StormCheck.run(s, "kill @e[type=!player]", "tp @a 0 -60 -20 0 2");
				net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player(s), new Mirages.MiragePayload(new BlockPos(0, -60, 85), 2400));
			});
			context.getInput().pressKey(o -> o.keyTogglePerspective);
			context.getInput().pressKey(o -> o.keyTogglePerspective);
			context.waitTicks(120);
			context.takeScreenshot("caravan-mirage");
		}
		StormCheck.write("caravan-life.txt", out);
	}
}
