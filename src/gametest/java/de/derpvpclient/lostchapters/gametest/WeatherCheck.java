package de.derpvpclient.lostchapters.gametest;

import de.derpvpclient.lostchapters.weather.Front;
import de.derpvpclient.lostchapters.weather.Fronts;
import de.derpvpclient.lostchapters.weather.Sky;
import de.derpvpclient.lostchapters.weather.WeatherBlocks;
import de.derpvpclient.lostchapters.weather.WeatherEntities;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.weather.WeatherItems;
import de.derpvpclient.lostchapters.weather.block.FreshSnowBlock;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.client.CameraType;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import de.derpvpclient.lostchapters.client.weather.WeatherOptionsScreen;
import de.derpvpclient.lostchapters.weather.block.WeatherGlassBlock;
import de.derpvpclient.lostchapters.weather.block.WindBlockEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

/** Spieltests des Wetter-Updates: ./gradlew runClientGameTest -Ptest=weather-sky (oder -mobs, -items, -mill, -world). */
final class WeatherCheck {
	private WeatherCheck() {}

	private static final StringBuilder OUT = new StringBuilder();

	static void run(ClientGameTestContext context, String part) {
		switch (part) {
			case "sky" -> sky(context);
			case "mobs" -> mobs(context);
			case "items" -> items(context);
			case "devil" -> devil(context);
			case "rockets" -> rockets(context);
			case "millbuild" -> WeatherMill.build(context);
			case "mill" -> WeatherMill.find(context);
			default -> throw new IllegalArgumentException(part);
		}
	}

	static void cmd(net.minecraft.server.MinecraftServer server, String... commands) {
		StormCheck.run(server, commands);
	}

	static void check(boolean ok, String what) {
		OUT.append(ok ? "ok    " : "FEHLT ").append(what).append('\n');
		StormCheck.write("weather-result.txt", OUT);
	}

	/** Drei Gebiete nebeneinander auf der flachen Welt: Wiese mit Teich und Hügel, Wüste, Schneeland. */
	static void lands(TestSingleplayerContext world) {
		world.getServer().runOnServer(server -> {
			cmd(server, "gamerule spawn_mobs false", "gamerule advance_time false", "gamerule advance_weather false", "gamemode creative @a", "time set 2000");
			for (int i = 0; i < 3; i++) {
				int x = i * 400;
				cmd(server, "forceload add " + (x - 64) + " -64 " + (x + 63) + " 63");
				String biome = new String[] {"plains", "desert", "snowy_plains"}[i];
				for (int dx = -64; dx < 64; dx += 32) for (int dz = -64; dz < 64; dz += 32) cmd(server, "fillbiome " + (x + dx) + " -64 " + dz + " " + (x + dx + 31) + " -34 " + (dz + 31) + " " + biome);
				if (i == 1) for (int dx = -64; dx < 64; dx += 32) for (int dz = -64; dz < 64; dz += 32) cmd(server, "fill " + (x + dx) + " -62 " + dz + " " + (x + dx + 31) + " -61 " + (dz + 31) + " sand");
				String top = i == 1 ? "sand" : "grass_block";
				// Hügel hinten, Senken vorn
				for (int h = 0; h < 7; h++) cmd(server, "fill " + (x - 30 + h * 2) + " " + (-60 + h) + " " + (-50 + h * 2) + " " + (x + 14 - h * 3) + " " + (-60 + h) + " " + (-26 - h * 2) + " " + top);
				for (int n = 0; n < 9; n++) cmd(server, "fill " + (x - 9 + n * 5 % 19) + " -61 " + (-4 - n * 3) + " " + (x - 8 + n * 5 % 19) + " -61 " + (-3 - n * 3) + " air");
			}
			cmd(server, "fill 6 -61 -20 16 -61 -8 water", "fill 400 -62 -10 404 -62 -6 sandstone",
				"place feature oak -9 -60 -12", "place feature oak 3 -60 -24", "place feature birch -16 -60 -20", "place feature spruce 795 -60 -14", "place feature spruce 806 -60 -20");
		});
	}

	static void at(TestSingleplayerContext world, int land, String where) {
		world.getServer().runOnServer(server -> cmd(server, "tp @a " + land * 400 + where));
	}

	private static void force(TestSingleplayerContext world, Front front, int age) {
		world.getServer().runOnServer(server -> Fronts.force(server.overworld(), front, age));
	}

	/** Lässt das Wetter am Boden in kurzer Zeit so viel tun wie sonst in vielen Minuten. */
	private static void ground(TestSingleplayerContext world, int land, int times) {
		world.getServer().runOnServer(server -> {
			ServerLevel level = server.overworld();
			for (int i = 0; i < times; i++) for (int x = -30; x < 30; x++) for (int z = -50; z < 10; z++) if (level.getRandom().nextInt(3) == 0) level.tickPrecipitation(new BlockPos(land * 400 + x, 0, z));
		});
	}

	private static int count(ServerLevel level, int land, Block block) {
		int n = 0;
		for (BlockPos p : BlockPos.betweenClosed(land * 400 - 30, -61, -50, land * 400 + 30, -48, 10)) if (level.getBlockState(p).is(block)) n++;
		return n;
	}

	private static float vaneAngle(ClientGameTestContext context) {
		return context.computeOnClient(client -> net.minecraft.util.Mth.wrapDegrees(((WindBlockEntity) client.level.getBlockEntity(new BlockPos(-4, -60, 0))).angle));
	}

	private static void look(ClientGameTestContext context, CameraType type) {
		context.runOnClient(client -> client.options.setCameraType(type));
	}

	private static void use(ServerPlayer player, ItemStack stack, BlockPos pos) {
		player.setItemInHand(InteractionHand.MAIN_HAND, stack);
		player.gameMode.useItemOn(player, player.level(), player.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(pos).add(0, 0.5, 0), Direction.UP, pos, false));
	}

	private static void items(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(20);
			lands(world);
			context.getInput().pressKey(o -> o.keyToggleGui);
			at(world, 0, " -60 5 180 5");
			String[] vanes = {"weather_vane", "exposed_weather_vane", "weathered_weather_vane", "waxed_oxidized_weather_vane"};
			world.getServer().runOnServer(server -> {
				for (int i = 0; i < 4; i++) cmd(server, "setblock " + (i * 2 - 4) + " -60 0 lostchapters:" + vanes[i], "setblock " + (i - 3) + " -60 2 lostchapters:weather_glass[facing=south,frog=true,step=" + i + "]");
				cmd(server, "setblock 1 -60 2 lostchapters:weather_glass[facing=south]", "fill 0 -60 -12 0 -52 -12 oak_log", "setblock 0 -53 -11 lostchapters:windmill_sails[facing=south]");
				check(WeatheringCopper.getNext(WeatherBlocks.VANES.get(0)).orElse(null) == WeatherBlocks.VANES.get(1), "Wetterhahn läuft an");
				check(HoneycombItem.getWaxed(WeatherBlocks.VANES.get(2).defaultBlockState()).map(s -> s.is(WeatherBlocks.WAXED_VANES.get(2))).orElse(false), "Wetterhahn lässt sich wachsen");
			});
			context.waitTicks(20);
			context.takeScreenshot("weather-items-1");
			// Der Hahn zeigt auf die laufende Front.
			for (Front front : new Front[] {Front.COLD, Front.STORM}) {
				force(world, front, 0);
				context.waitTicks(160);
				float a = vaneAngle(context);
				check(Math.abs(net.minecraft.util.Mth.wrapDegrees(a - front.from.toYRot())) < 25, "Hahn zeigt nach " + front.from + ": " + a);
			}
			world.getServer().runOnServer(server -> cmd(server, "weatherfront clear"));
			at(world, 0, " -60 4.6 180 25");
			context.waitTicks(200);
			context.takeScreenshot("weather-items-2-glass");
			world.getServer().runOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
				ServerLevel level = player.level();
				BlockPos glass = new BlockPos(1, -60, 2);
				cmd(server, "gamemode survival @a", "effect give @a resistance 999 1 true");
				use(player, new ItemStack(WeatherItems.TREE_FROG_BOTTLE), glass);
				var state = level.getBlockState(glass);
				check(state.getValue(WeatherGlassBlock.FROG) && player.getMainHandItem().is(Items.GLASS_BOTTLE), "Frosch sitzt im Glas");
				check(state.getAnalogOutputSignal(level, glass, Direction.NORTH) == state.getValue(WeatherGlassBlock.STEP) * 4 + 3, "Vergleicher am Glas");
				level.setBlockAndUpdate(new BlockPos(-3, -60, 2), Blocks.AIR.defaultBlockState());
				check(!level.getEntities(WeatherEntities.TREE_FROG, new AABB(-3, -60, 2, -2, -59, 3).inflate(2), e -> true).isEmpty(), "Frosch entkommt dem zerbrochenen Glas");
				cmd(server, "kill @e[type=lostchapters:tree_frog]", "clear @a", "item replace entity @a weapon.mainhand with lostchapters:red_umbrella", "item replace entity @a weapon.offhand with bread");
			});
			at(world, 0, " -60 5 0 0");
			context.waitTicks(20);
			context.getInput().pressKey(o -> o.keyToggleGui);
			context.waitTicks(5);
			context.takeScreenshot("weather-items-3-umbrella-hand");
			context.getInput().pressKey(o -> o.keyToggleGui);
			look(context, CameraType.THIRD_PERSON_FRONT);
			context.waitTicks(30);
			context.takeScreenshot("weather-items-4-umbrella-front");
			look(context, CameraType.THIRD_PERSON_BACK);
			at(world, 0, " -60 5 60 10");
			world.getServer().runOnServer(server -> cmd(server, "item replace entity @a weapon.offhand with lostchapters:light_blue_umbrella"));
			context.waitTicks(10);
			context.takeScreenshot("weather-items-5-umbrella-back");
			// Bei Windstille fällt man, bei Sturm trägt der Schirm.
			for (boolean windy : new boolean[] {false, true}) {
				if (windy) force(world, Front.STORM, 600);
				world.getServer().runOnServer(server -> cmd(server, "effect clear @a", "effect give @a instant_health 1 5", "tp @a 0 " + (windy ? -35 : -46) + " 5 180 10"));
				int ticks = 0;
				while (ticks++ < 400 && !(ticks > 10 && context.computeOnClient(client -> client.player.onGround()))) {
					context.waitTick();
					if (windy && ticks == 60) context.takeScreenshot("weather-items-6-glide");
				}
				int t = ticks;
				context.waitTicks(5);
				float health = world.getServer().computeOnServer(server -> server.getPlayerList().getPlayers().getFirst().getHealth());
				check(windy ? t > 120 && health > 15 : t < 80 && health < 16, (windy ? "Schirm trägt bei Sturm: " : "Ohne Wind fällt man: ") + t + " Ticks, Leben " + health);
				world.getServer().runOnServer(server -> cmd(server, "effect give @a instant_health 1 5", "effect give @a resistance 999 4 true"));
			}
			look(context, CameraType.FIRST_PERSON);
			context.runOnClient(client -> client.gui.setScreen(new WeatherOptionsScreen(null)));
			context.waitTicks(10);
			context.takeScreenshot("weather-items-9-options");
			context.runOnClient(client -> client.gui.setScreen(null));
		}
	}

	private static void rockets(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(20);
			lands(world);
			context.getInput().pressKey(o -> o.keyToggleGui);
			// Wolkenraketen
			world.getServer().runOnServer(server -> cmd(server, "weatherfront clear"));
			at(world, 0, " -60 5 180 -10");
			context.waitTicks(20);
			for (Item rocket : new Item[] {WeatherItems.COLD_ROCKET, WeatherItems.CLEAR_ROCKET}) {
				world.getServer().runOnServer(server -> use(server.getPlayerList().getPlayers().getFirst(), new ItemStack(rocket), new BlockPos(3, -61, -4)));
				context.waitTicks(18);
				if (rocket == WeatherItems.COLD_ROCKET) context.takeScreenshot("weather-items-7-rocket");
				at(world, 0, " -60 3 200 -78");
				context.waitTicks(46);
				context.takeScreenshot("weather-items-8-burst-" + (rocket == WeatherItems.COLD_ROCKET ? "cold" : "clear"));
				world.getServer().runOnServer(server -> {
					var s = Fronts.state(server.overworld());
					check(rocket == WeatherItems.COLD_ROCKET ? s.active() && s.front() == Front.COLD : !server.overworld().getWeatherData().isRaining(), "Wolkenrakete " + rocket + ": " + s.front() + " " + s.active());
				});
				at(world, 0, " -60 5 180 -10");
				context.waitTicks(20);
			}
			world.getServer().runOnServer(server -> {
				cmd(server, "fill 1 -50 -6 5 -50 -2 stone", "kill @e[type=item]");
				use(server.getPlayerList().getPlayers().getFirst(), new ItemStack(WeatherItems.RAIN_ROCKET), new BlockPos(3, -61, -4));
			});
			context.waitTicks(80);
			world.getServer().runOnServer(server -> check(server.overworld().getEntitiesOfClass(ItemEntity.class, new AABB(BlockPos.ZERO).inflate(60), e -> e.getItem().is(WeatherItems.RAIN_ROCKET)).size() == 1 && !Fronts.state(server.overworld()).active(), "Rakete an der Decke fällt herunter"));
			// Errungenschaften, die der Mod selbst vergibt, müssen als Datei vorhanden sein.
			world.getServer().runOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
				for (String name : new String[] {"hit_by_hail", "under_the_umbrella", "fishing_in_the_mist", "snow_of_yesterday", "croak_ahead", "sand_in_the_gears", "sponge_over_it"}) {
					var a = server.getAdvancements().get(Ids.of("weather/" + name));
					if (name.equals("sponge_over_it")) check(player.getAdvancements().getOrStartProgress(a).isDone(), "Schwamm drüber ist geschafft");
					else check(a != null && a.value().criteria().containsKey("done"), "Errungenschaft " + name);
				}
				var all = server.getAdvancements().get(Ids.of("weather/no_bad_weather"));
				check(all != null && all.value().criteria().size() == 7, "Errungenschaft no_bad_weather");
			});
		}
	}

	/** Nur ein Bild: zwei Staubteufel, einer steht still, einer jagt eingesaugten Dingen nach. */
	private static void devil(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(20);
			lands(world);
			context.getInput().pressKey(o -> o.keyToggleGui);
			at(world, 1, " -60 6 180 -5");
			force(world, Front.STORM, 620);
			world.getServer().runOnServer(server -> cmd(server, "summon lostchapters:dust_devil 402 -60 0 {NoAI:1b}", "summon lostchapters:dust_devil 398 -60 -1", "summon item 399 -60 1 {Item:{id:\"diamond_sword\",count:1}}", "summon item 397 -60 0 {Item:{id:\"bread\",count:5}}"));
			for (int i = 1; i <= 4; i++) {
				context.waitTicks(20);
				context.takeScreenshot("weather-devil-" + i);
			}
		}
	}

	private static void mobs(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(20);
			lands(world);
			context.getInput().pressKey(o -> o.keyToggleGui);
			at(world, 0, " -60 6 180 5");
			world.getServer().runOnServer(server -> cmd(server, "summon lostchapters:deer 0 -60 0 {NoAI:1b,Buck:1b,Rotation:[60f,0f]}", "summon lostchapters:deer 3 -60 -1 {NoAI:1b,Rotation:[-30f,0f]}",
				"summon lostchapters:deer 5 -60 1 {NoAI:1b,Age:-20000,Rotation:[20f,0f]}", "summon lostchapters:tree_frog -2 -60 3 {NoAI:1b,Rotation:[20f,0f]}", "summon lostchapters:tree_frog -3 -60 3 {NoAI:1b,Rotation:[80f,0f]}",
				"summon frog 1.5 -60 3 {NoAI:1b,Rotation:[0f,0f]}", "summon cow -4 -60 -2 {NoAI:1b,Rotation:[60f,0f]}", "fill -8 -60 -3 -6 -58 -3 stone", "setblock -7 -59 -2 lostchapters:antlers[facing=south]",
				"summon lostchapters:tree_frog -5 -60 -8", "summon lostchapters:tree_frog 4 -60 -20"));
			context.waitTicks(30);
			context.takeScreenshot("weather-mobs-1");
			at(world, 0, " -59.6 5 170 25");
			context.waitTicks(150);
			context.takeScreenshot("weather-mobs-2-frogs");
			// Fangen und freilassen
			world.getServer().runOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
				ServerLevel level = player.level();
				cmd(server, "gamemode survival @a", "effect give @a resistance 999 4 true");
				var frog = level.getEntities(WeatherEntities.TREE_FROG, new AABB(-4, -61, 2, 0, -55, 4), e -> true).getFirst();
				player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GLASS_BOTTLE));
				frog.interact(player, InteractionHand.MAIN_HAND, frog.position());
				check(player.getMainHandItem().is(WeatherItems.TREE_FROG_BOTTLE) && frog.isRemoved(), "Laubfrosch in der Flasche");
				// Scheuer Hirsch: läuft vor einem stehenden Spieler weg, bleibt beim Schleichen
				cmd(server, "kill @e[type=!player]", "summon lostchapters:deer 0 -60 -4 {Buck:1b}");
			});
			context.waitTicks(60);
			world.getServer().runOnServer(server -> {
				var deer = server.overworld().getEntities(WeatherEntities.DEER, new AABB(BlockPos.ZERO).inflate(100), e -> true).getFirst();
				double d = deer.distanceTo(server.getPlayerList().getPlayers().getFirst());
				check(d > 14, "Hirsch flieht: " + d);
				cmd(server, "kill @e[type=!player]", "tp @a 0 -60 6 180 5");
			});
			context.getInput().holdKey(o -> o.keyShift);
			context.waitTicks(5);
			world.getServer().runOnServer(server -> cmd(server, "summon lostchapters:deer 0 -60 1 {Buck:1b}"));
			context.waitTicks(60);
			world.getServer().runOnServer(server -> {
				var deer = server.overworld().getEntities(WeatherEntities.DEER, new AABB(BlockPos.ZERO).inflate(100), e -> true).getFirst();
				check(deer.distanceTo(server.getPlayerList().getPlayers().getFirst()) < 12, "Hirsch bleibt beim Schleichen: " + deer.distanceTo(server.getPlayerList().getPlayers().getFirst()));
				cmd(server, "kill @e[type=!player]", "gamerule spawn_mobs true", "time set 70500", "weatherfront mist", "time set 72500");
			});
			context.getInput().releaseKey(o -> o.keyShift);
			// Sie kommen zufällig, im Schnitt alle paar Hundert Ticks. Der dichte Nebel dauert etwa 2400.
			for (int i = 0; i < 24 && world.getServer().computeOnServer(server -> server.overworld().getEntities(WeatherEntities.DEER, new AABB(BlockPos.ZERO).inflate(100), e -> true).isEmpty()); i++) context.waitTicks(100);
			world.getServer().runOnServer(server -> {
				int n = server.overworld().getEntities(WeatherEntities.DEER, new AABB(BlockPos.ZERO).inflate(100), e -> true).size();
				check(n > 0, "Hirsche kommen im Nebel: " + n);
				cmd(server, "gamerule spawn_mobs false", "kill @e[type=!player]", "difficulty normal", "time set 77000", "gamemode creative @a", "clear @a");
			});
			// Staubteufel
			at(world, 1, " -60 6 180 -5");
			force(world, Front.STORM, 620);
			world.getServer().runOnServer(server -> cmd(server, "summon lostchapters:dust_devil 400 -60 -1", "summon item 401 -60 2 {Item:{id:\"diamond_sword\",count:1}}", "summon item 398 -60 0 {Item:{id:\"bread\",count:5}}", "summon item 402 -60 -2 {Item:{id:\"copper_ingot\",count:3}}"));
			context.waitTicks(100);
			context.takeScreenshot("weather-mobs-3-devil");
			force(world, Front.RAIN, 0);
			context.waitTicks(70);
			world.getServer().runOnServer(server -> {
				var devil = server.overworld().getEntities(WeatherEntities.DUST_DEVIL, new AABB(400, -60, 0, 401, -59, 1).inflate(100), e -> true).getFirst();
				check(!devil.shown(0).isEmpty(), "Staubteufel saugt ein: " + devil.shown(0) + devil.shown(1) + devil.shown(2));
				cmd(server, "gamemode survival @a", "execute as @e[type=lostchapters:dust_devil] at @s run tp @s 400 -60 4", "tp @a 400 -60 6 180 -5");
			});
			context.takeScreenshot("weather-mobs-4-devil-near");
			double[] top = {-60};
			for (int i = 0; i < 130; i++) {
				context.waitTick();
				top[0] = Math.max(top[0], world.getServer().computeOnServer(server -> server.getPlayerList().getPlayers().getFirst().getY()));
			}
			check(top[0] > -57, "Spieler fliegt hoch: " + (top[0] + 60));
			world.getServer().runOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
				var devil = server.overworld().getEntities(WeatherEntities.DUST_DEVIL, new AABB(400, -60, 0, 401, -59, 1).inflate(100), e -> true).getFirst();
				devil.hurtServer(server.overworld(), server.overworld().damageSources().playerAttack(player), 10);
				check(devil.isAlive() && devil.getHealth() > 15, "Klinge richtet wenig aus: " + devil.getHealth());
				player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WATER_BUCKET));
				devil.interact(player, InteractionHand.MAIN_HAND, devil.position());
				check(!devil.isAlive() && player.getMainHandItem().is(Items.BUCKET), "Wassereimer löst ihn auf");
				int back = server.overworld().getEntitiesOfClass(ItemEntity.class, devil.getBoundingBox().inflate(6), e -> e.getItem().is(Items.DIAMOND_SWORD) || e.getItem().is(Items.BREAD)).size();
				check(back == 2, "Eingesaugtes kommt zurück: " + back);
			});
			context.waitTicks(10);
		}
	}

	private static void sky(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(20);
			lands(world);
			context.getInput().pressKey(o -> o.keyToggleGui);
			String view = " -60 6 180 2";
			at(world, 0, view);
			context.waitTicks(40);
			context.takeScreenshot("weather-0-clear");
			// Regen und Pfützen
			force(world, Front.RAIN, 0);
			ground(world, 0, 2);
			context.waitTicks(120);
			context.takeScreenshot("weather-1-rain");
			at(world, 0, " -57 -16 200 45");
			context.waitTicks(20);
			context.takeScreenshot("weather-1-puddles");
			at(world, 0, view);
			world.getServer().runOnServer(server -> check(count(server.overworld(), 0, WeatherBlocks.PUDDLE) > 3, "Pfützen: " + count(server.overworld(), 0, WeatherBlocks.PUDDLE)));
			// Kältefront: Neuschnee, auch auf Gras, danach taut er
			force(world, Front.COLD, 0);
			ground(world, 0, 1);
			ground(world, 2, 4);
			context.waitTicks(120);
			context.takeScreenshot("weather-2-snow");
			world.getServer().runOnServer(server -> {
				ServerLevel level = server.overworld();
				check(Fronts.skyAt(level, new BlockPos(0, -60, 0)) == Sky.SNOW, "Schnee auf der Wiese");
				check(Fronts.skyAt(level, new BlockPos(400, -60, 0)) == Sky.CLOUDS, "Wüste bleibt trocken");
				int snow = count(level, 0, WeatherBlocks.FRESH_SNOW), high = 0;
				for (BlockPos p : BlockPos.betweenClosed(770, -61, -50, 830, -48, 10)) if (level.getBlockState(p).is(WeatherBlocks.FRESH_SNOW) && level.getBlockState(p).getValue(FreshSnowBlock.LAYERS) == 3) high++;
				check(snow > 500, "Neuschnee: " + snow);
				check(high > 200, "Dreifacher Schnee im Schneeland: " + high);
				cmd(server, "weatherfront clear");
			});
			context.waitTicks(5);
			world.getServer().runOnServer(server -> cmd(server, "time add 24000"));
			context.waitTicks(5);
			world.getServer().runOnServer(server -> {
				ServerLevel level = server.overworld();
				check(Fronts.isThawing(level), "Es taut am nächsten Tag");
				for (int i = 0; i < 4; i++) for (BlockPos p : BlockPos.betweenClosed(-30, -61, -50, 30, -48, 10)) if (level.getBlockState(p).is(WeatherBlocks.FRESH_SNOW)) level.getBlockState(p).randomTick(level, p, level.getRandom());
				check(count(level, 0, WeatherBlocks.FRESH_SNOW) == 0, "Neuschnee getaut");
			});
			// Morgennebel
			world.getServer().runOnServer(server -> cmd(server, "time set 70500", "weatherfront mist", "time set 71900"));
			context.waitTicks(280);
			context.takeScreenshot("weather-3-mist");
			world.getServer().runOnServer(server -> {
				check(Fronts.mistAt(server.overworld(), new BlockPos(0, -60, 0)) > 0.9F, "Nebel auf der Wiese");
				check(Fronts.mistAt(server.overworld(), new BlockPos(400, -60, 0)) == 0, "Kein Nebel in der Wüste");
			});
			at(world, 2, view);
			context.waitTicks(40);
			context.takeScreenshot("weather-4-icemist");
			at(world, 0, view);
			world.getServer().runOnServer(server -> cmd(server, "time set 77000"));
			// Hagel: grünlicher Himmel, dann Körner
			force(world, Front.STORM, 450);
			context.waitTicks(130);
			context.takeScreenshot("weather-5-hail-sky");
			world.getServer().runOnServer(server -> {
				cmd(server, "gamemode survival @a", "effect clear @a");
				server.getPlayerList().getPlayers().getFirst().setHealth(20);
			});
			context.waitTicks(400);
			context.takeScreenshot("weather-6-hail");
			context.waitTicks(500);
			world.getServer().runOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
				check(player.getHealth() < 20 && player.getHealth() >= 6, "Hagel trifft, Leben " + player.getHealth());
				int stones = player.level().getEntitiesOfClass(ItemEntity.class, new AABB(player.blockPosition()).inflate(20), e -> e.getItem().is(WeatherItems.HAILSTONE)).size();
				check(stones + player.getInventory().countItem(WeatherItems.HAILSTONE) > 3, "Hagelkörner am Boden: " + stones);
				cmd(server, "gamemode creative @a", "weatherfront clear", "weatherfront rainbow");
			});
			world.getServer().runOnServer(server -> cmd(server, "time set 81500", "tp @a 0 -58 6 -90 -14"));
			context.waitTicks(260);
			context.takeScreenshot("weather-7-rainbow");
			// Sandsturm
			at(world, 1, " -60 6 0 -2");
			world.getServer().runOnServer(server -> cmd(server, "time set 77000"));
			force(world, Front.STORM, 250);
			context.waitTicks(80);
			context.takeScreenshot("weather-8-sandwall");
			force(world, Front.STORM, 570);
			at(world, 1, view);
			context.waitTicks(200);
			context.takeScreenshot("weather-9-sandstorm");
			// Schneesturm: friert langsam, auch die Wand davor
			at(world, 2, " -60 6 0 -2");
			force(world, Front.STORM, 250);
			context.waitTicks(80);
			context.takeScreenshot("weather-10-snowwall");
			force(world, Front.STORM, 570);
			world.getServer().runOnServer(server -> cmd(server, "gamemode survival @a"));
			at(world, 2, view);
			context.waitTicks(400);
			context.takeScreenshot("weather-11-blizzard");
			world.getServer().runOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
				check(player.getTicksFrozen() > 40, "Kälte im Schneesturm: " + player.getTicksFrozen());
				check(player.level().getHeight(Heightmap.Types.MOTION_BLOCKING, 800, 0) <= player.getBlockY() + 1, "Spieler steht draußen");
			});
		}
	}
}
