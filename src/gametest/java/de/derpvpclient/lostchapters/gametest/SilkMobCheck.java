package de.derpvpclient.lostchapters.gametest;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.silkwood.SilkItems;
import de.derpvpclient.lostchapters.silkwood.block.DrainedLampBlockEntity;
import de.derpvpclient.lostchapters.silkwood.entity.BallBeetle;
import de.derpvpclient.lostchapters.silkwood.entity.EmptyHusk;
import de.derpvpclient.lostchapters.silkwood.entity.LightEater;
import de.derpvpclient.lostchapters.silkwood.entity.MoonMoth;
import de.derpvpclient.lostchapters.silkwood.entity.ShroudedEnderman;
import de.derpvpclient.lostchapters.silkwood.entity.SilkMobs;
import de.derpvpclient.lostchapters.silkwood.entity.SilkSpinner;
import de.derpvpclient.lostchapters.silkwood.entity.Silkworm;
import java.util.List;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;

/** Spieltests "end-mobs-look" (alle Wesen und Items im Bild) und "end-mobs-behaviour" (die eine Idee jedes Wesens, geprüft mit Bericht). */
final class SilkMobCheck {
	private SilkMobCheck() {}

	private static final StringBuilder OUT = new StringBuilder();
	private static ClientGameTestContext context;
	private static TestSingleplayerContext world;
	private static Mob a, b;

	private static void check(String what, boolean ok) {
		OUT.append(ok ? "OK      " : "FEHLER  ").append(what).append('\n');
		StormCheck.write("end-mobs.txt", OUT);
	}

	private static <T extends Mob> T spawn(ServerLevel level, EntityType<T> type, double x, double y, double z, float yaw, boolean ai) {
		T mob = type.create(level, EntitySpawnReason.COMMAND);
		mob.snapTo(x, y, z, yaw, 0);
		mob.setYHeadRot(yaw);
		mob.setYBodyRot(yaw);
		mob.setNoAi(!ai);
		mob.setPersistenceRequired();
		level.addFreshEntity(mob);
		return mob;
	}

	private static void server(Consumer<ServerLevel> what) {
		world.getServer().runOnServer(s -> what.accept(s.overworld()));
	}

	private static void run(String... commands) {
		world.getServer().runOnServer(s -> StormCheck.run(s, commands));
	}

	private static ServerPlayer player(ServerLevel level) {
		return level.getServer().getPlayerList().getPlayers().getFirst();
	}

	private static void clear() {
		server(l -> l.getEntitiesOfClass(Entity.class, new AABB(-60, -64, -60, 80, 40, 80), e -> !(e instanceof Player)).forEach(Entity::discard));
	}

	/** Wartet bis zu einer Grenze, bis die Bedingung (auf dem Server) stimmt. */
	private static boolean until(int ticks, java.util.function.Predicate<ServerLevel> done) {
		boolean[] ok = {false};
		for (int i = 0; i < ticks && !ok[0]; i += 2) {
			context.waitTicks(2);
			server(l -> ok[0] = done.test(l));
		}
		return ok[0];
	}

	private static boolean drops(ServerLevel l, net.minecraft.world.item.Item item) {
		return !l.getEntitiesOfClass(ItemEntity.class, new AABB(-60, -64, -60, 80, 40, 80), e -> e.getItem().is(item)).isEmpty();
	}

	static void run(ClientGameTestContext c, String part) {
		context = c;
		try (TestSingleplayerContext w = c.worldBuilder().create()) {
			world = w;
			run("gamerule spawn_mobs false", "gamerule advance_time false", "time set 6000", "weather clear", "difficulty normal", "fill -20 -61 -20 44 -61 44 end_stone");
			if (part.contains("look")) look();
			else behaviour();
		}
	}

	private static void shot(String name, String at) {
		run("tp @a " + at);
		context.waitTicks(16);
		context.takeScreenshot("end-mobs-" + name);
	}

	private static void look() {
		run("gamemode creative @a", "item replace entity @a armor.chest with air", "time set 13800", "effect give @a night_vision infinite 0 true");
		server(l -> {
			spawn(l, SilkMobs.SILKWORM, 0, -60, 6, 215, false);
			spawn(l, SilkMobs.SILKWORM, 2.6, -60, 5, 170, false).setBaby(true);
			spawn(l, SilkMobs.BALL_BEETLE, 5, -60, 6, 220, false);
			spawn(l, SilkMobs.MOON_MOTH, 7.6, -59, 5.4, 200, false);
			spawn(l, SilkMobs.LIGHT_EATER, 10.5, -59, 6, 200, false);
			spawn(l, SilkMobs.EMPTY_HUSK, 13.5, -60, 6, 200, false);
			spawn(l, SilkMobs.SHROUDED_ENDERMAN, 16, -60, 6, 195, false);
			spawn(l, SilkMobs.SILK_SPINNER, 18.5, -60, 6, 200, false);
			var zombie = spawn(l, net.minecraft.world.entity.EntityTypes.ZOMBIE, 20.6, -60, 6, 180, false);
			zombie.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
			// Von der Seite und von hinten.
			EntityType<?>[] all = {SilkMobs.SILKWORM, SilkMobs.BALL_BEETLE, SilkMobs.MOON_MOTH, SilkMobs.LIGHT_EATER, SilkMobs.EMPTY_HUSK, SilkMobs.SHROUDED_ENDERMAN, SilkMobs.SILK_SPINNER};
			for (int i = 0; i < 7; i++) {
				@SuppressWarnings("unchecked") EntityType<? extends Mob> t = (EntityType<? extends Mob>) all[i];
				spawn(l, t, i * 3.2, -60 + (i == 2 || i == 3 ? 1 : 0), 26, 90, false);
				spawn(l, t, i * 3.2, -60 + (i == 2 || i == 3 ? 1 : 0), 36, 20, false);
			}
		});
		context.getInput().pressKey(o -> o.keyToggleGui);
		context.waitTicks(60);
		shot("line", "10 -58.6 -4.5 0 10");
		shot("animals", "4 -58.4 0.8 0 22");
		shot("enemies", "14.3 -58.6 0.6 0 10");
		shot("side", "9.6 -58.6 17 0 12");
		shot("back", "9.6 -57.5 30 0 25");
		clear();
		// Ein Fadenspinner am Faden, ein Kokon, ein gähnender Lichtfresser und eine Hülle beim Ausholen.
		run("gamemode survival @a", "effect give @a resistance infinite 4 true", "fill 25 -53 0 35 -53 10 dark_oak_leaves[persistent=true]");
		server(l -> {
			a = spawn(l, SilkMobs.SILK_SPINNER, 30, -60, 5, 180, true);
			Silkworm worm = spawn(l, SilkMobs.SILKWORM, 33, -60, 5, 220, true);
			b = worm;
		});
		for (int i = 0; i < 3; i++) {
			server(l -> {
				((Silkworm) b).feed(player(l));
				if (!((Silkworm) b).isCocoon()) ((Silkworm) b).hurry(10000);
			});
			context.waitTicks(4);
		}
		run("gamemode spectator @a", "tp @a 31.5 -58.5 -0.5 0 4");
		context.waitTicks(80);
		server(l -> {
			a.discard();
			a = spawn(l, SilkMobs.SILK_SPINNER, 30, -60, 5, 180, true);
			((SilkSpinner) a).climb();
		});
		context.waitTicks(16);
		context.takeScreenshot("end-mobs-thread");
		clear();
		run("time set 6000", "gamemode creative @a", "tp @a 0 -60 -14 0 8");
		context.getInput().pressKey(o -> o.keyToggleGui);
		String[] items = {"raw_silkworm", "cooked_silkworm", "raw_moth", "cooked_moth", "raw_beetle", "cooked_beetle", "wing_dust", "dark_dust", "wing_case", "beetle_plate", "silkworm_spawn_egg", "moon_moth_spawn_egg",
			"ball_beetle_spawn_egg", "light_eater_spawn_egg", "silk_spinner_spawn_egg", "empty_husk_spawn_egg", "shrouded_enderman_spawn_egg"};
		for (int i = 0; i < items.length; i++) run("item replace entity @a inventory." + i + " with lostchapters:" + items[i]);
		server(l -> {
			ItemStack wings = shimmer(l, new ItemStack(Items.ELYTRA));
			player(l).getInventory().setItem(30, wings.copy());
			ItemStack broken = wings.copy();
			broken.setDamageValue(broken.getMaxDamage() - 1);
			player(l).getInventory().setItem(31, broken);
			player(l).setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, wings);
		});
		run("gamemode survival @a");
		context.waitTicks(130);
		context.getInput().pressKey(o -> o.keyInventory);
		context.waitTicks(20);
		context.takeScreenshot("end-mobs-items");
		context.setScreen(() -> null);
		context.waitTicks(5);
		context.runOnClient(m -> m.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK));
		context.waitTicks(20);
		context.takeScreenshot("end-mobs-elytra");
	}

	/** Setzt Elytren und Flügeldecke in den Werkraster und liefert, was das Rezept ergibt. */
	private static ItemStack shimmer(ServerLevel l, ItemStack elytra) {
		CraftingInput input = CraftingInput.of(2, 1, List.of(elytra, new ItemStack(SilkMobs.WING_CASE)));
		return l.getServer().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, l).map(r -> r.value().assemble(input)).orElse(ItemStack.EMPTY);
	}

	private static void behaviour() {
		run("gamemode survival @a", "effect give @a resistance infinite 4 true", "effect give @a saturation infinite 0 true", "attribute @p knockback_resistance base set 1", "tp @a 0 -60 0 0 15");
		context.waitTicks(20);

		// --- Seidenraupe ---
		server(l -> {
			a = spawn(l, SilkMobs.SILKWORM, 0, -60, 3, 180, true);
			player(l).setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.OAK_LEAVES, 8));
			a.interact(player(l), InteractionHand.MAIN_HAND, a.position());
			check("Raupe frisst Laub und trägt Seide", ((Silkworm) a).isSilky() && player(l).getMainHandItem().getCount() == 7);
			player(l).setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.SHEARS));
			a.interact(player(l), InteractionHand.MAIN_HAND, a.position());
			check("Schere erntet Mondseide", !((Silkworm) a).isSilky() && drops(l, SilkItems.MOON_SILK));
		});
		clearItems();
		server(l -> {
			((Silkworm) a).feed(player(l));
			((Silkworm) a).hurry(10000);
		});
		check("ohne Schere fällt die Seide von selbst", until(20, l -> drops(l, SilkItems.MOON_SILK)));
		server(l -> {
			((Silkworm) a).feed(player(l));
			check("nach drei Mahlzeiten verpuppt sie sich", ((Silkworm) a).isCocoon());
			((Silkworm) a).hurry(Silkworm.PUPATE - 40);
		});
		context.waitTicks(25);
		context.takeScreenshot("end-mobs-cocoon");
		check("aus dem Kokon schlüpft ein Mondfalter", until(60, l -> !l.getEntitiesOfClass(MoonMoth.class, new AABB(-10, -64, -10, 10, -40, 14)).isEmpty() && a.isRemoved()));
		clear();

		// --- Mondfalter ---
		run("setblock 12 -60 12 stone", "setblock 12 -59 12 lantern", "setblock 13 -61 13 farmland[moisture=7]", "setblock 13 -60 13 wheat[age=0]", "setblock 14 -61 13 farmland[moisture=7]", "setblock 14 -60 13 wheat[age=0]",
			"item replace entity @p weapon.mainhand with air", "tp @a 8 -60 6 -30 10");
		server(l -> a = spawn(l, SilkMobs.MOON_MOTH, 0, -57, 0, 0, true));
		check("Falter fliegt zum Licht", until(300, l -> a.distanceToSqr(12.5, -58.5, 12.5) < 9));
		context.waitTicks(30);
		context.takeScreenshot("end-mobs-moth");
		check("Falter ruht sich auf der Laterne aus", until(700, l -> ((MoonMoth) a).isResting()));
		server(l -> {
			for (int i = 0; i < 40; i++) ((MoonMoth) a).growNearby(l);
			check("Weizen in der Nähe wächst", l.getBlockState(new BlockPos(13, -60, 13)).getValue(BlockStateProperties.AGE_7) + l.getBlockState(new BlockPos(14, -60, 13)).getValue(BlockStateProperties.AGE_7) > 0);
		});
		run("fill 12 -60 12 14 -59 13 air", "fill 12 -61 12 14 -61 13 end_stone", "tp @a 0 -60 0 0 15", "item replace entity @p weapon.mainhand with torch");
		check("und folgt einer Fackel in der Hand", until(300, l -> a.distanceTo(player(l)) < 4));
		run("item replace entity @p weapon.mainhand with air");
		clear();

		// --- Kugelkäfer ---
		server(l -> {
			a = spawn(l, SilkMobs.BALL_BEETLE, 0, -60, 3, 180, true);
			b = spawn(l, SilkMobs.BALL_BEETLE, 3, -60, 6, 90, true);
			float health = a.getHealth();
			a.hurtServer(l, l.damageSources().playerAttack(player(l)), 3);
			check("Schlag von vorn trifft die Kugel, nicht den Käfer", !((BallBeetle) a).hasBall() && a.getHealth() == health && drops(l, Items.END_STONE));
			((BallBeetle) a).hurry();
			int pearls = 0;
			for (int i = 0; i < 80; i++) ((BallBeetle) b).breakBall(l);
			for (ItemEntity e : l.getEntitiesOfClass(ItemEntity.class, b.getBoundingBox().inflate(6), e -> e.getItem().is(Items.ENDER_PEARL))) pearls += e.getItem().getCount();
			check("manchmal mit Enderperle (" + pearls + " aus 80)", pearls > 0 && pearls < 30);
		});
		context.waitTicks(55);
		context.takeScreenshot("end-mobs-beetle");
		check("rollt sich auf Endstein eine neue Kugel", until(120, l -> ((BallBeetle) a).hasBall()));
		clear();

		// --- Lichtfresser: Laterne, dazu eine hängende Laterne mit Fackel daran und Verbotenes ---
		BlockPos lamp = new BlockPos(0, -58, 8);
		run("time set 18000", "tp @a -3 -60 2 -20 -5", "setblock 0 -57 8 stone", "setblock 0 -58 8 lantern[hanging=true]");
		server(l -> a = spawn(l, SilkMobs.LIGHT_EATER, 5, -58, 12, 90, true));
		check("Lichtfresser reißt an der Lampe das Maul auf", until(300, l -> ((LightEater) a).isGaping()));
		context.waitTicks(20);
		context.takeScreenshot("end-mobs-eater");
		check("und saugt sie leer", until(80, l -> l.getBlockState(lamp).is(SilkMobs.DRAINED_LAMP)));
		context.waitTicks(10);
		context.takeScreenshot("end-mobs-drained");
		server(l -> {
			check("Lampe leuchtet nicht mehr", l.getBlockState(lamp).getLightEmission() == 0);
			check("er ist gewachsen (" + a.getScale() + ")", ((LightEater) a).meals() == 1 && a.getScale() > 1.15F);
			DrainedLampBlockEntity e = (DrainedLampBlockEntity) l.getBlockEntity(lamp);
			var tag = e.saveWithFullMetadata(l.registryAccess());
			check("Lampe wird gespeichert", BlockEntity.loadStatic(lamp, e.getBlockState(), tag, l.registryAccess()) instanceof DrainedLampBlockEntity again && again.original().is(Blocks.LANTERN));
			var done = l.getServer().getAdvancements().get(Ids.of("silkwood/lights_out"));
			OUT.append("        Errungenschaft lights_out ").append(done == null ? "liegt noch nicht vor (Weltteil)" : "erhalten: " + player(l).getAdvancements().getOrStartProgress(done).isDone()).append('\n');
		});
		check("nach einigen Sekunden hängt die echte Laterne wieder da", until(240, l -> l.getBlockState(lamp).is(Blocks.LANTERN) && l.getBlockState(lamp).getValue(BlockStateProperties.HANGING)));
		clear();
		run("setblock 4 -60 8 redstone_lamp[lit=true]", "setblock 5 -60 8 lostchapters:cocoon_lantern", "setblock 6 -60 8 lostchapters:ring_lantern[lit=true]", "setblock 7 -60 8 beacon", "setblock 8 -60 8 glowstone", "setblock 8 -59 8 rail");
		server(l -> {
			for (int x = 5; x < 8; x++) check("tabu: " + l.getBlockState(new BlockPos(x, -60, 8)).getBlock(), !de.derpvpclient.lostchapters.silkwood.block.DrainedLampBlock.drain(l, new BlockPos(x, -60, 8), 20));
			check("Leuchtstein lässt sich leeren", de.derpvpclient.lostchapters.silkwood.block.DrainedLampBlock.drain(l, new BlockPos(8, -60, 8), 20));
			check("Schiene darauf bleibt liegen", l.getBlockState(new BlockPos(8, -59, 8)).is(Blocks.RAIL));
			de.derpvpclient.lostchapters.silkwood.block.DrainedLampBlock.drain(l, new BlockPos(4, -60, 8), 400);
			l.destroyBlock(new BlockPos(4, -60, 8), true);
			check("Abbauen gibt die echte Lampe", drops(l, Items.REDSTONE_LAMP));
		});
		context.waitTicks(30);
		server(l -> check("Leuchtstein und Schiene sind unversehrt", l.getBlockState(new BlockPos(8, -60, 8)).is(Blocks.GLOWSTONE) && l.getBlockState(new BlockPos(8, -59, 8)).is(Blocks.RAIL)));
		run("gamerule mob_griefing false");
		server(l -> a = spawn(l, SilkMobs.LIGHT_EATER, 5, -58, 12, 90, true));
		check("ohne mobGriefing bleibt das Licht an", !until(200, l -> ((LightEater) a).isGaping() && a.getTarget() == null));
		run("gamerule mob_griefing true", "fill 0 -60 8 9 -57 8 air", "time set 6000");
		clear();

		// --- Fadenspinner ---
		run("fill -8 -50 -8 12 -50 12 dark_oak_leaves[persistent=true]", "tp @a 0 -60 0 0 -20");
		server(l -> {
			a = spawn(l, SilkMobs.SILK_SPINNER, 2, -60, 5, 180, true);
			((SilkSpinner) a).climb();
		});
		check("Fadenspinner klettert ans Blätterdach", until(120, l -> ((SilkSpinner) a).mode() == SilkSpinner.LURK));
		check("schwebt über den Spieler und warnt", until(260, l -> ((SilkSpinner) a).mode() == SilkSpinner.WARN));
		run("execute at @p run tp @p ~ ~ ~-1.2 0 -40");
		check("kommt am Faden herunter", until(60, l -> ((SilkSpinner) a).mode() == SilkSpinner.DROP && ((SilkSpinner) a).thread() > 3));
		context.takeScreenshot("end-mobs-spinner");
		server(l -> {
			// Pfeil quer durch den Faden, einen Block über dem Spinner.
			var arrow = new net.minecraft.world.entity.projectile.arrow.Arrow(l, a.getX() - 4, a.getY() + 2.3, a.getZ(), new ItemStack(Items.ARROW), null);
			arrow.setDeltaMovement(2, 0.05, 0);
			l.addFreshEntity(arrow);
		});
		check("ein Pfeil zerreißt den Faden", until(20, l -> ((SilkSpinner) a).mode() >= SilkSpinner.FALL));
		check("er stürzt ab, nimmt Schaden und liegt betäubt da", until(60, l -> ((SilkSpinner) a).mode() == SilkSpinner.STUNNED && a.getHealth() <= 12.5F));
		context.waitTicks(8);
		run("execute at @e[type=lostchapters:silk_spinner] run tp @p ~2.2 ~ ~-2.2 45 30");
		context.waitTicks(6);
		context.takeScreenshot("end-mobs-stunned");
		clear();
		server(l -> {
			a = spawn(l, SilkMobs.SILK_SPINNER, 0, -60, 3, 180, true);
			((SilkSpinner) a).climb();
		});
		until(120, l -> ((SilkSpinner) a).thread() > 0 && a.getY() > -56);
		server(l -> player(l).lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, a.position().add(0, a.getBbHeight() + 1, 0)));
		run("execute at @e[type=lostchapters:silk_spinner] run tp @p ~ ~1 ~-2.5 0 0");
		server(l -> {
			player(l).swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, true);
			OUT.append("        Modus vor dem Schlag ").append(((SilkSpinner) a).mode()).append(", Faden ").append(((SilkSpinner) a).thread()).append('\n');
		});
		check("ein Schlag durch den Faden auch", until(6, l -> ((SilkSpinner) a).mode() >= SilkSpinner.FALL));
		run("fill -8 -50 -8 12 -50 12 air", "tp @a 0 -60 0 0 10");
		clear();

		// --- Leere Hülle ---
		run("effect clear @a", "effect give @a instant_health 1 5");
		server(l -> {
			a = spawn(l, SilkMobs.EMPTY_HUSK, 0, -60, 7, 180, true);
			a.setTarget(player(l));
		});
		context.waitTicks(10);
		server(l -> {
			float h = a.getHealth();
			a.hurtServer(l, l.damageSources().playerAttack(player(l)), 6);
			check("Schild hält Schläge von vorn ab", a.getHealth() == h && !((EmptyHusk) a).isOpen());
		});
		context.takeScreenshot("end-mobs-shield");
		check("zum Stoß öffnet sie sich", until(200, l -> ((EmptyHusk) a).isOpen()));
		float[] before = {0};
		server(l -> {
			before[0] = player(l).getHealth();
			float h = a.getHealth();
			a.hurtServer(l, l.damageSources().playerAttack(player(l)), 6);
			check("offen ist sie verwundbar", a.getHealth() < h);
		});
		context.waitTicks(14);
		context.takeScreenshot("end-mobs-windup");
		check("dann erst trifft die Lanze", until(20, l -> player(l).getHealth() < before[0]));
		context.takeScreenshot("end-mobs-stab");
		check("und der Schild geht wieder zu", until(40, l -> !((EmptyHusk) a).isOpen()));
		server(l -> {
			float h = a.getHealth();
			player(l).snapTo(a.getX() - Math.sin(Math.toRadians(-a.yBodyRot)) * 2, a.getY(), a.getZ() - Math.cos(Math.toRadians(a.yBodyRot)) * 2);
			a.hurtServer(l, l.damageSources().playerAttack(player(l)), 6);
			check("von hinten nützt der Schild nichts", a.getHealth() < h);
		});
		clear();

		// --- Verhüllter Enderman ---
		run("effect give @a resistance infinite 4 true", "time set 14000", "effect give @a night_vision infinite 0 true", "effect give @a instant_health 1 5", "tp @a 0 -60 0 0 -10");
		server(l -> a = spawn(l, SilkMobs.SHROUDED_ENDERMAN, 0, -60, 7, 180, true));
		server(l -> player(l).lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, a.getEyePosition()));
		context.waitTicks(40);
		server(l -> check("Anstarren lässt ihn kalt", a.getTarget() == null && !((ShroudedEnderman) a).isListening()));
		context.getInput().holdKey(o -> o.keyShift);
		context.waitTicks(5);
		context.getInput().holdKey(o -> o.keyRight);
		context.waitTicks(30);
		context.getInput().releaseKey(o -> o.keyRight);
		server(l -> check("Schleichen hört er nicht", a.getTarget() == null && !((ShroudedEnderman) a).isListening()));
		context.getInput().releaseKey(o -> o.keyShift);
		context.waitTicks(5);
		context.getInput().holdKeyFor(o -> o.keyJump, 4);
		check("einen Sprung hört er und lauscht", until(40, l -> ((ShroudedEnderman) a).isListening()));
		context.waitTicks(8);
		context.takeScreenshot("end-mobs-enderman");
		check("danach greift er an", until(50, l -> a.getTarget() instanceof Player));
		clear();

		// --- Rezepte und Items ---
		server(l -> {
			ItemStack elytra = new ItemStack(Items.ELYTRA);
			elytra.setDamageValue(100);
			elytra.enchant(l.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.UNBREAKING), 3);
			ItemStack out = shimmer(l, elytra);
			check("Elytren mit Flügeldecke schillern", out.is(Items.ELYTRA) && out.get(DataComponents.EQUIPPABLE).assetId().orElseThrow().identifier().equals(Ids.of("chitin_elytra")));
			check("Abnutzung und Verzauberung bleiben", out.getDamageValue() == 100 && !out.getEnchantments().isEmpty() && out.has(DataComponents.GLIDER));
			check("Flügeldecke repariert Elytren, Phantomhaut weiterhin", elytra.isValidRepairItem(new ItemStack(SilkMobs.WING_CASE)) && elytra.isValidRepairItem(new ItemStack(Items.PHANTOM_MEMBRANE)));
			l.setBlockAndUpdate(new BlockPos(2, -61, 2), Blocks.FARMLAND.defaultBlockState());
			l.setBlockAndUpdate(new BlockPos(2, -60, 2), Blocks.WHEAT.defaultBlockState());
			check("Flügelstaub wirkt wie Knochenmehl", net.minecraft.world.item.BoneMealItem.growCrop(new ItemStack(SilkMobs.WING_DUST), l, new BlockPos(2, -60, 2)));
		});
	}

	private static void clearItems() {
		server(l -> l.getEntitiesOfClass(ItemEntity.class, new AABB(-60, -64, -60, 80, 40, 80)).forEach(Entity::discard));
	}
}
