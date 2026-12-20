package de.derpvpclient.lostchapters.gametest;

import de.derpvpclient.lostchapters.ModBlocks;
import de.derpvpclient.lostchapters.ModItems;
import de.derpvpclient.lostchapters.entity.BogBody;
import de.derpvpclient.lostchapters.entity.BogWarden;
import de.derpvpclient.lostchapters.entity.Wisp;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import java.util.stream.StreamSupport;

/** Spielt Bosskampf und Schatzfinder automatisch durch und schreibt, was passiert ist, nach fight-result.txt. */
final class FightCheck {
	private FightCheck() {
	}

	static void run(ClientGameTestContext context) {
		StringBuilder out = new StringBuilder();
		try (TestSingleplayerContext world = context.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> s.setSeed("lostchapters")).create()) {
			context.waitTicks(100);
			// --- Schatzfinder beim Hünengrab ---
			world.getServer().runOnServer(server -> {
				cmd(server, "gamemode survival @a");
				cmd(server, "difficulty normal");
				cmd(server, "gamerule doMobSpawning false");
				cmd(server, "tp @a 569 90 2400");
				ServerPlayer p = player(server);
				p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.WISP_IN_A_BOTTLE));
				p.getAbilities().invulnerable = true;
				p.getAbilities().flying = true;
				p.getAbilities().mayfly = true;
				p.onUpdateAbilities();
			});
			context.waitTicks(120);
			world.getServer().runOnServer(server -> {
				ServerPlayer p = player(server);
				var data = p.getMainHandItem().get(DataComponents.CUSTOM_MODEL_DATA);
				out.append("Flasche flackert: ").append(data == null ? "nichts" : data.strings()).append('\n');
				p.getMainHandItem().use(p.level(), p, InteractionHand.MAIN_HAND);
				var wisps = p.level().getEntitiesOfClass(Wisp.class, p.getBoundingBox().inflate(4));
				out.append("Freigelassene Irrlichter: ").append(wisps.size()).append(", Hand danach: ").append(p.getMainHandItem().getItem()).append('\n');
			});
			context.waitTicks(80);
			world.getServer().runOnServer(server -> {
				ServerPlayer p = player(server);
				var wisps = p.level().getEntitiesOfClass(Wisp.class, p.getBoundingBox().inflate(20));
				out.append("Irrlicht nach 4 s: ").append(wisps.isEmpty() ? "weg (am Ziel oder verglüht)" : "bei " + wisps.get(0).blockPosition() + ", Spieler bei " + p.blockPosition()).append('\n');
			});

			// --- Bosskampf auf flachem Gelände ---
			BlockPos altar = new BlockPos(600, 200, 600);
			world.getServer().runOnServer(server -> {
				cmd(server, "tp @a 600 205 597 0 0");
				player(server).getAbilities().flying = true;
				player(server).onUpdateAbilities();
			});
			context.waitTicks(100);
			world.getServer().runOnServer(server -> {
				cmd(server, "fill 580 199 580 620 199 620 lostchapters:peat_bricks");
				cmd(server, "fill 580 200 580 620 206 620 air");
				cmd(server, "setblock 600 200 600 lostchapters:bog_altar");
				cmd(server, "tp @a 600 200 597 0 0");
				ServerPlayer p = player(server);
				p.getAbilities().invulnerable = false;
				p.getAbilities().flying = false;
				p.getAbilities().mayfly = false;
				p.onUpdateAbilities();
				p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.BRONZE_FIBULA));
			});
			context.waitTicks(40);
			world.getServer().runOnServer(server -> {
				ServerPlayer p = player(server);
				var level = p.level();
				var state = level.getBlockState(altar);
				out.append("Altar: ").append(state.is(ModBlocks.BOG_ALTAR)).append('\n');
				var result = p.gameMode.useItemOn(p, level, p.getMainHandItem(), InteractionHand.MAIN_HAND,
					new BlockHitResult(Vec3.atCenterOf(altar), net.minecraft.core.Direction.UP, altar, false));
				out.append("Fibel auf Altar: ").append(result).append(", Hand danach: ").append(p.getMainHandItem()).append('\n');
				var wardens = level.getEntitiesOfClass(BogWarden.class, new AABB(altar).inflate(10));
				out.append("Moorwächter erschienen: ").append(wardens.size()).append('\n');
				p.setHealth(p.getMaxHealth());
				cmd(server, "effect give @a resistance 60 3 true");
				cmd(server, "effect give @a regeneration 60 2 true");
				cmd(server, "tp @a 600 200 590");
			});
			context.waitTicks(200);
			world.getServer().runOnServer(server -> {
				ServerPlayer p = player(server);
				out.append("Spieler nach 10 s: Leben ").append(p.getHealth()).append(", Position ").append(p.blockPosition())
					.append(", Langsamkeit ").append(p.hasEffect(net.minecraft.world.effect.MobEffects.SLOWNESS)).append('\n');
				BogWarden w = StreamSupport.stream(p.level().getAllEntities().spliterator(), false).filter(e -> e instanceof BogWarden).map(e -> (BogWarden) e).findFirst().orElse(null);
				if (w == null) {
					out.append("Wächter fehlt!\n");
					return;
				}
				out.append("Wächter Ziel: ").append(w.getTarget() == null ? "keins" : w.getTarget().getName().getString()).append('\n');
				w.hurtServer(p.level(), p.damageSources().playerAttack(p), 90.0F);
				p.setHealth(p.getMaxHealth());
			});
			context.waitTicks(20);
			world.getServer().runOnServer(server -> {
				ServerPlayer p = player(server);
				BogWarden w = StreamSupport.stream(p.level().getAllEntities().spliterator(), false).filter(e -> e instanceof BogWarden).map(e -> (BogWarden) e).findFirst().orElse(null);
				int bodies = p.level().getEntitiesOfClass(BogBody.class, new AABB(altar).inflate(30)).size();
				out.append("Nach 90 Schaden: Leben ").append(w == null ? "-" : w.getHealth()).append(", Moorleichen ").append(bodies).append('\n');
				if (w != null) {
					w.hurtServer(p.level(), p.damageSources().playerAttack(p), 60.0F);
					w.hurtServer(p.level(), p.damageSources().playerAttack(p), 1.0F);
				}
			});
			context.waitTicks(20);
			world.getServer().runOnServer(server -> {
				ServerPlayer p = player(server);
				BogWarden w = StreamSupport.stream(p.level().getAllEntities().spliterator(), false).filter(e -> e instanceof BogWarden).map(e -> (BogWarden) e).findFirst().orElse(null);
				out.append("Wütend-Geschwindigkeit: ").append(w == null ? "-" : w.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED).getBaseValue()).append('\n');
				if (w != null) {
					w.setHealth(1.0F);
					w.hurtServer(p.level(), p.damageSources().playerAttack(p), 50.0F);
					out.append("Wächter tot: ").append(!w.isAlive()).append('\n');
				}
				p.setHealth(p.getMaxHealth());
			});
			context.waitTicks(30);
			world.getServer().runOnServer(server -> {
				ServerPlayer p = player(server);
				var drops = p.level().getEntitiesOfClass(ItemEntity.class, new AABB(altar).inflate(30));
				StringBuilder names = new StringBuilder();
				for (ItemEntity e : drops) names.append(e.getItem().getItem()).append(" x").append(e.getItem().getCount()).append(", ");
				out.append("Beute: ").append(names).append('\n');
				var adv = server.getAdvancements().get(net.minecraft.resources.Identifier.fromNamespaceAndPath("lostchapters", "moor/heart_of_the_bog"));
				out.append("Fortschritt Herz des Moores: ").append(adv == null ? "fehlt" : p.getAdvancements().getOrStartProgress(adv).isDone()).append('\n');
			});
			context.takeScreenshot("fight-end");
		}
		try {
			java.nio.file.Files.writeString(net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir().resolve("fight-result.txt"), out);
		} catch (java.io.IOException e) {
			throw new java.io.UncheckedIOException(e);
		}
	}

	private static ServerPlayer player(MinecraftServer server) {
		return server.getPlayerList().getPlayers().get(0);
	}

	private static void cmd(MinecraftServer server, String command) {
		server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), command);
	}
}
