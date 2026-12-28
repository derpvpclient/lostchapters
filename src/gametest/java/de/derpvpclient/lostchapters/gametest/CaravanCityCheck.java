package de.derpvpclient.lostchapters.gametest;

import de.derpvpclient.lostchapters.caravan.CaravanBlocks;
import de.derpvpclient.lostchapters.caravan.CaravanItems;
import de.derpvpclient.lostchapters.caravan.CaravanTags;
import de.derpvpclient.lostchapters.caravan.block.CanalTileBlock;
import de.derpvpclient.lostchapters.caravan.block.CityWellBlockEntity;
import de.derpvpclient.lostchapters.caravan.block.ClayJarBlock;
import de.derpvpclient.lostchapters.caravan.block.SluiceWheelBlock;
import de.derpvpclient.lostchapters.caravan.world.Stations;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Spieltest "caravan-places": echte Oase und echte Stadt suchen, alle drei Schleusen wie ein Spieler öffnen, jede Stufe ansehen. */
final class CaravanCityCheck {
	private CaravanCityCheck() {}

	static void run(ClientGameTestContext context) {
		StringBuilder out = new StringBuilder();
		try (TestSingleplayerContext world = CaravanCheck.real(context)) {
			var server = world.getServer();
			server.runOnServer(s -> {
				for (var key : List.of(CaravanTags.OASIS, CaravanTags.CITY)) {
					List<Integer> far = new ArrayList<>();
					for (int i = 0; i < 8; i++) {
						BlockPos from = new BlockPos((int) (Math.cos(i * Math.PI / 4) * 3000), 64, (int) (Math.sin(i * Math.PI / 4) * 3000)), hit = Stations.nearest(s.overworld(), key, from, 3000);
						far.add(hit == null ? -1 : (int) Math.sqrt(Stations.flat(from, hit)));
					}
					out.append(key.identifier().getPath()).append(": Entfernung von acht Stellen ").append(far).append('\n');
				}
			});
			BlockPos oasis = visit(context, world, out, true);
			if (oasis != null) {
				int x = oasis.getX(), y = oasis.getY(), z = oasis.getZ();
				CaravanCheck.shot(context, world, "oasis-0", x + 34, y + 20, z + 34, 135, 24);
				CaravanCheck.shot(context, world, "oasis-1", x - 14, y + 3, z - 14, -45, 3);
				CaravanCheck.shot(context, world, "oasis-2", x + 0.5, y + 48, z + 0.5, 0, 90);
			}
			BlockPos zero = visit(context, world, out, false);
			if (zero == null) {
				StormCheck.write("caravan-places.txt", out);
				return;
			}
			views(context, world, zero, 0);
			double x = zero.getX(), y = zero.getY(), z = zero.getZ();
			CaravanCheck.shot(context, world, "city-tower", x + 20.5, y + 12, z + 15.5, 180, 60);
			CaravanCheck.shot(context, world, "city-tunnel", x + 14.5, y - 7.2, z + 15.5, 90, 5);
			CaravanCheck.shot(context, world, "city-sand", x + 0.5, y - 7.2, z - 15, 180, 5);
			CaravanCheck.shot(context, world, "city-canal", x + 23.5, y - 6, z - 0.5, -90, 30);
			CaravanCheck.shot(context, world, "city-jars", x - 22, y - 6.5, z - 0.5, 90, 15);
			for (SluiceWheelBlock.Lock lock : SluiceWheelBlock.Lock.values()) {
				server.runOnServer(s -> open(s.overworld(), s.getPlayerList().getPlayers().getFirst(), zero, lock, out));
				context.waitTicks(120);
				if (lock == SluiceWheelBlock.Lock.NONE) CaravanCheck.shot(context, world, "city-moving", x + 30, y + 24, z + 40, 143, 28);
				context.waitTicks(150);
				views(context, world, zero, lock.ordinal() + 1);
			}
			CaravanCheck.shot(context, world, "city-street-0", x + 0.5, y + 2, z + 14.5, 180, 0);
			CaravanCheck.shot(context, world, "city-street-1", x - 12, y + 2, z + 4.5, -70, 0);
			CaravanCheck.shot(context, world, "city-street-2", x + 12.5, y + 3, z - 10.5, 60, 8);
			CaravanCheck.shot(context, world, "city-tunnel-wet", x + 14.5, y - 7.2, z + 15.5, 90, 5);
			server.runOnServer(s -> {
				out.append("Wesen am Ende: ").append(CaravanCheck.around(s.overworld(), zero, 45)).append('\n');
				int sand = 0;
				for (BlockPos p : BlockPos.betweenClosed(zero.offset(-36, -12, -36), zero.offset(36, 22, 36))) if (s.overworld().getBlockState(p).is(CaravanBlocks.CITY_SAND)) sand++;
				out.append("Stadtsand übrig: ").append(sand).append('\n');
			});
		}
		StormCheck.write("caravan-places.txt", out);
	}

	private static void views(ClientGameTestContext context, TestSingleplayerContext world, BlockPos zero, int stage) {
		double x = zero.getX(), y = zero.getY(), z = zero.getZ();
		CaravanCheck.shot(context, world, "city-" + stage + "-a", x + 38, y + 26, z + 44, 140, 28);
		if (stage != 1) CaravanCheck.shot(context, world, "city-" + stage + "-b", x - 2, y + 14, z + 46, 180, 8);
	}

	private static BlockPos visit(ClientGameTestContext context, TestSingleplayerContext world, StringBuilder out, boolean oasis) {
		BlockPos found = world.getServer().computeOnServer(s -> {
			long start = System.nanoTime();
			BlockPos hit = Stations.nearest(s.overworld(), oasis ? CaravanTags.OASIS : CaravanTags.CITY, BlockPos.ZERO, 6000);
			out.append(oasis ? "Oase" : "Stadt").append(" bei ").append(hit).append(", Suche ").append((System.nanoTime() - start) / 1000000).append(" ms\n");
			return hit;
		});
		if (found == null) return null;
		world.getServer().runOnServer(s -> StormCheck.run(s, "tp @a " + found.getX() + " 120 " + found.getZ() + " 0 60"));
		context.waitTicks(260);
		return world.getServer().computeOnServer(s -> {
			ServerLevel level = s.overworld();
			for (BlockPos p : BlockPos.betweenClosed(found.offset(-20, 0, -20).atY(50), found.offset(20, 0, 20).atY(150))) {
				BlockState b = level.getBlockState(p);
				if (oasis ? b.is(Blocks.CAMPFIRE) : b.is(CaravanBlocks.CITY_WELL)) {
					out.append("  Mitte ").append(p).append(", Biom ").append(level.getBiome(p).unwrapKey().orElseThrow().identifier()).append('\n');
					return oasis ? new BlockPos(found.getX(), p.getY() - 1, found.getZ()) : p.below().immutable();
				}
			}
			out.append("  Mitte nicht gefunden\n");
			return null;
		});
	}

	/** Öffnet eine Schleuse mit den Mitteln eines Spielers. */
	private static void open(ServerLevel level, ServerPlayer player, BlockPos zero, SluiceWheelBlock.Lock lock, StringBuilder out) {
		BlockPos wheel = null, spring = null, crank = null;
		for (BlockPos p : BlockPos.betweenClosed(zero.offset(-36, -12, -36), zero.offset(36, 0, 36))) {
			BlockState s = level.getBlockState(p);
			if (s.is(CaravanBlocks.SLUICE_WHEEL) && s.getValue(SluiceWheelBlock.LOCK) == lock) wheel = p.immutable();
			if (s.is(CaravanBlocks.CANAL_TILE) && s.getValue(CanalTileBlock.SHAPE) == CanalTileBlock.Shape.SPRING) spring = p.immutable();
			if (s.is(CaravanBlocks.CLAY_JAR) && s.getValue(ClayJarBlock.CONTENT) == ClayJarBlock.Content.CRANK) crank = p.immutable();
		}
		out.append("Schleuse ").append(lock).append(" bei ").append(wheel == null ? null : wheel.subtract(zero));
		player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
		use(level, player, wheel);
		out.append(", ohne Lösung offen: ").append(level.getBlockState(wheel).getValue(SluiceWheelBlock.OPEN));
		if (lock == SluiceWheelBlock.Lock.CANAL) {
			List<BlockPos> path = new ArrayList<>();
			BlockState s = level.getBlockState(spring);
			Direction d = s.getValue(CanalTileBlock.FACING);
			boolean solved = solve(level, spring.relative(d), d, new java.util.HashSet<>(), path);
			out.append(", lösbar: ").append(solved).append(" mit ").append(path.size()).append(" Steinen");
			// Ein ganzer Kreis am letzten Stein lässt das Netz neu rechnen, wie beim Drehen von Hand.
			for (int i = 0; i < 4; i++) use(level, player, path.getFirst());
			use(level, player, wheel);
		} else if (lock == SluiceWheelBlock.Lock.CRANK) {
			var drops = Block.getDrops(level.getBlockState(crank), level, crank, null, player, ItemStack.EMPTY);
			out.append(", Krug ").append(crank.subtract(zero)).append(" gibt ").append(drops);
			player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(CaravanItems.SLUICE_CRANK));
			level.getBlockState(wheel).useItemOn(player.getMainHandItem(), level, player, InteractionHand.MAIN_HAND, hit(wheel));
		}
		CityWellBlockEntity well = CityWellBlockEntity.near(level, wheel);
		out.append(", danach offen: ").append(level.getBlockState(wheel).getValue(SluiceWheelBlock.OPEN)).append(", Stufe ").append(well == null ? -1 : well.stage()).append('\n');
	}

	private static BlockHitResult hit(BlockPos p) {
		return new BlockHitResult(Vec3.atCenterOf(p), Direction.UP, p, false);
	}

	private static void use(ServerLevel level, ServerPlayer player, BlockPos p) {
		level.getBlockState(p).useWithoutItem(level, player, hit(p));
	}

	/** Sucht einen Weg zum Ablauf und stellt die Steine auf dem Weg passend hin. */
	private static boolean solve(ServerLevel level, BlockPos p, Direction from, Set<BlockPos> seen, List<BlockPos> path) {
		BlockState s = level.getBlockState(p);
		if (!s.is(CaravanBlocks.CANAL_TILE)) return false;
		if (s.getValue(CanalTileBlock.SHAPE) == CanalTileBlock.Shape.END) return CanalTileBlock.opensTo(s, from.getOpposite());
		if (!seen.add(p)) return false;
		for (Direction f : Direction.Plane.HORIZONTAL) {
			BlockState t = s.setValue(CanalTileBlock.FACING, f);
			if (!CanalTileBlock.opensTo(t, from.getOpposite())) continue;
			for (Direction to : Direction.Plane.HORIZONTAL) if (to != from.getOpposite() && CanalTileBlock.opensTo(t, to) && solve(level, p.relative(to), to, seen, path)) {
				level.setBlock(p, t, Block.UPDATE_CLIENTS);
				path.add(p);
				return true;
			}
		}
		seen.remove(p);
		return false;
	}
}
