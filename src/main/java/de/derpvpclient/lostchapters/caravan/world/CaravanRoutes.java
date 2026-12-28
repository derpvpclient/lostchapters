package de.derpvpclient.lostchapters.caravan.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.caravan.block.CaravanBellBlock;
import de.derpvpclient.lostchapters.caravan.entity.CaravanEntities;
import de.derpvpclient.lostchapters.caravan.entity.LoadGiant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import org.jspecify.annotations.Nullable;

/**
 * Alle Karawanen der Welt. Solange niemand in der Nähe ist, wandert eine Karawane nur als Punkt auf der Karte;
 * kommt ein Spieler heran, steht an dieser Stelle der Lastriese mit seinem Händler.
 */
public final class CaravanRoutes extends SavedData {
	/** Blöcke pro Tick, im Bild wie als Punkt auf der Karte. */
	public static final double SPEED = 0.13;
	private static final int SHOW = 100, HIDE = 140, MAX = 8, REST = 3600, RANGE = 1500;
	/** So lange ist ein Dorfplatz zuhause nach einem Besuch nicht wieder dran: drei Tage. */
	private static final long BELL_PAUSE = 72000;
	public static final long GRUDGE = 120000, THANKS = 24000;

	private static final Codec<CaravanRoutes> CODEC = RecordCodecBuilder.create(i -> i.group(
		Route.CODEC.listOf().fieldOf("routes").forGetter(r -> r.routes),
		Codec.unboundedMap(Codec.STRING, Codec.LONG).fieldOf("bells").forGetter(r -> {
			Map<String, Long> out = new HashMap<>();
			r.bells.forEach((pos, time) -> out.put(Long.toString(pos.asLong()), time));
			return out;
		}),
		Codec.unboundedMap(UUIDUtil.STRING_CODEC, Codec.LONG).fieldOf("grudges").forGetter(r -> r.grudges),
		Codec.unboundedMap(UUIDUtil.STRING_CODEC, Codec.LONG).fieldOf("thanks").forGetter(r -> r.thanks)
	).apply(i, CaravanRoutes::new));
	private static final SavedDataType<CaravanRoutes> TYPE = new SavedDataType<>(Ids.of("caravans"), CaravanRoutes::new, CODEC, DataFixTypes.SAVED_DATA_STOPWATCHES);

	/** Eine Karawane: wo sie ist, wohin sie will und wie lange sie noch rastet. */
	public static final class Route {
		static final Codec<Route> CODEC = RecordCodecBuilder.create(i -> i.group(
			Codec.DOUBLE.fieldOf("x").forGetter(r -> r.x), Codec.DOUBLE.fieldOf("z").forGetter(r -> r.z),
			BlockPos.CODEC.fieldOf("from").forGetter(r -> r.from), BlockPos.CODEC.fieldOf("to").forGetter(r -> r.to),
			Codec.LONG.fieldOf("rest").forGetter(r -> r.rest), Codec.BOOL.fieldOf("bell").forGetter(r -> r.bell)
		).apply(i, Route::new));

		public double x, z;
		public BlockPos from, to;
		/** Spielzeit, bis zu der gerastet wird. */
		public long rest;
		/** Ziel ist eine Karawanenglocke. */
		public boolean bell;
		private @Nullable LoadGiant giant;

		Route(double x, double z, BlockPos from, BlockPos to, long rest, boolean bell) {
			this.x = x;
			this.z = z;
			this.from = from;
			this.to = to;
			this.rest = rest;
			this.bell = bell;
		}

		public BlockPos pos() {
			return BlockPos.containing(this.x, 64, this.z);
		}

		public boolean isResting(Level level) {
			return level.getGameTime() < this.rest;
		}

		/** Abstand zum Ziel in der Ebene. */
		public double left() {
			return Math.hypot(this.to.getX() + 0.5 - this.x, this.to.getZ() + 0.5 - this.z);
		}

		/** Vor einer Glocke hält der Riese mit etwas Abstand, damit er niemandem auf dem Beet steht. */
		public double stop() {
			return this.bell ? 9 : 2;
		}

		/** Waren der Station, an der sie zuletzt war. */
		public int goods() {
			return Math.floorMod((this.from.getX() >> 4) * 7 + (this.from.getZ() >> 4) * 3, 4);
		}
	}

	private final List<Route> routes;
	private final Map<BlockPos, Long> bells = new HashMap<>();
	private final Map<UUID, Long> grudges, thanks;

	private CaravanRoutes() {
		this(List.of(), Map.of(), Map.of(), Map.of());
	}

	private CaravanRoutes(List<Route> routes, Map<String, Long> bells, Map<UUID, Long> grudges, Map<UUID, Long> thanks) {
		this.routes = new ArrayList<>(routes);
		bells.forEach((key, time) -> this.bells.put(BlockPos.of(Long.parseLong(key)), time));
		this.grudges = new HashMap<>(grudges);
		this.thanks = new HashMap<>(thanks);
	}

	public static void init() {
		ServerTickEvents.END_LEVEL_TICK.register(level -> {
			if (level.dimension() == Level.OVERWORLD && level.getGameTime() % 10 == 0 && level.tickRateManager().runsNormally()) of(level).tick(level);
		});
	}

	public static CaravanRoutes of(ServerLevel level) {
		return level.getServer().overworld().getDataStorage().computeIfAbsent(TYPE);
	}

	public List<Route> all() {
		return this.routes;
	}

	// ---------- Ansehen ----------

	public boolean isAngryAt(Player player) {
		return this.grudges.getOrDefault(player.getUUID(), 0L) > player.level().getGameTime();
	}

	public boolean isGratefulTo(Player player) {
		return this.thanks.getOrDefault(player.getUUID(), 0L) > player.level().getGameTime();
	}

	public void offend(Player player) {
		this.grudges.put(player.getUUID(), player.level().getGameTime() + GRUDGE);
		this.thanks.remove(player.getUUID());
		this.setDirty();
	}

	public void thank(Player player) {
		if (this.isAngryAt(player)) return;
		this.thanks.put(player.getUUID(), player.level().getGameTime() + THANKS);
		this.setDirty();
	}

	// ---------- Glocken ----------

	/** Die erste Karawane kommt schon nach etwa einem halben Tag. */
	public void addBell(ServerLevel level, BlockPos pos) {
		if (this.bells.putIfAbsent(pos.immutable(), level.getGameTime() - BELL_PAUSE + 12000) == null) this.setDirty();
	}

	public void removeBell(BlockPos pos) {
		if (this.bells.remove(pos) == null) return;
		this.setDirty();
		for (Route r : this.routes) if (r.bell && r.to.equals(pos)) {
			r.bell = false;
			r.to = r.from;
		}
	}

	private @Nullable BlockPos dueBell(ServerLevel level, BlockPos near, double range) {
		for (var e : this.bells.entrySet()) {
			if (level.getGameTime() - e.getValue() < BELL_PAUSE || Stations.flat(e.getKey(), near) > range * range) continue;
			if (this.routes.stream().noneMatch(r -> r.bell && r.to.equals(e.getKey()))) return e.getKey();
		}
		return null;
	}

	// ---------- Reise ----------

	/** Startet eine Karawane, die an "at" rastet und danach weiterzieht. */
	public Route start(ServerLevel level, BlockPos at, int rest) {
		Route r = new Route(at.getX() + 0.5, at.getZ() + 0.5, at, at, level.getGameTime() + rest, false);
		this.routes.add(r);
		this.setDirty();
		return r;
	}

	private void tick(ServerLevel level) {
		if (level.getGameTime() % 200 == 0) this.populate(level);
		if (this.routes.isEmpty()) return;
		for (Route r : List.copyOf(this.routes)) {
			if (r.giant != null && r.giant.isRemoved()) {
				// Gestorben: Die Karawane gibt es nicht mehr. Entladen: Sie zieht als Punkt weiter.
				if (r.giant.isDeadOrDying()) this.routes.remove(r);
				r.giant = null;
				continue;
			}
			if (r.giant != null) {
				r.x = r.giant.getX();
				r.z = r.giant.getZ();
			} else if (!r.isResting(level) && r.left() > r.stop()) {
				double step = Math.min(SPEED * 10, r.left());
				double dx = r.to.getX() + 0.5 - r.x, dz = r.to.getZ() + 0.5 - r.z, d = Math.hypot(dx, dz);
				r.x += dx / d * step;
				r.z += dz / d * step;
			}
			if (!r.isResting(level) && (r.giant == null || r.giant.isCalm())) {
				if (r.left() <= r.stop() + 0.5) this.arrive(level, r);
			}
			this.show(level, r);
		}
		this.setDirty();
	}

	private void arrive(ServerLevel level, Route r) {
		boolean moved = !r.from.equals(r.to);
		if (moved) {
			if (r.giant != null) r.giant.arrive(r.to, r.bell);
			if (r.bell) {
				this.bells.replace(r.to, level.getGameTime());
				if (level.isLoaded(r.to) && level.getBlockState(r.to).getBlock() instanceof CaravanBellBlock) CaravanBellBlock.ring(level, r.to);
			}
			r.from = r.to;
			r.rest = level.getGameTime() + REST;
			if (r.giant != null) r.giant.unload(r);
		} else {
			this.leave(level, r);
		}
	}

	/** Rast vorbei: nächste Station wählen. Eine fällige Glocke geht vor. */
	private void leave(ServerLevel level, Route r) {
		BlockPos bell = this.dueBell(level, r.pos(), RANGE * 2);
		if (bell != null) {
			r.to = bell;
			r.bell = true;
		} else {
			List<BlockPos> next = Stations.rests(level, r.pos(), RANGE);
			next.removeIf(p -> Stations.flat(p, r.from) < 64 * 64);
			if (next.isEmpty()) {
				r.rest = level.getGameTime() + REST;
				return;
			}
			r.to = next.get(level.getRandom().nextInt(Math.min(3, next.size())));
			r.bell = false;
		}
		if (r.giant != null) r.giant.pack();
	}

	/** In der Nähe von Spielern gibt es immer irgendwo eine Karawane, und fällige Glocken bekommen Besuch. */
	private void populate(ServerLevel level) {
		this.routes.removeIf(r -> r.giant == null && !r.bell && level.players().stream().noneMatch(p -> Stations.flat(p.blockPosition(), r.pos()) < 3000.0 * 3000.0));
		for (ServerPlayer p : level.players()) {
			if (this.routes.size() >= MAX) return;
			BlockPos bell = this.dueBell(level, p.blockPosition(), 200);
			if (bell != null) {
				// Kommt von außerhalb der Sicht, sonst stünde sie plötzlich im Garten.
				Route r = this.start(level, bell, 0);
				for (int i = 0; i < 16; i++) {
					double a = level.getRandom().nextDouble() * Math.PI * 2;
					r.x = bell.getX() + Math.cos(a) * 190;
					r.z = bell.getZ() + Math.sin(a) * 190;
					if (!level.getBiome(BlockPos.containing(r.x, 64, r.z)).is(net.minecraft.tags.BiomeTags.IS_OCEAN)) break;
				}
				r.from = r.pos();
				r.bell = true;
				continue;
			}
			if (this.routes.stream().anyMatch(r -> Stations.flat(r.pos(), p.blockPosition()) < 900 * 900)) continue;
			if (!level.getBiome(p.blockPosition()).is(de.derpvpclient.lostchapters.caravan.CaravanTags.CARAVAN_LAND)) continue;
			List<BlockPos> near = Stations.rests(level, p.blockPosition(), 900);
			if (!near.isEmpty()) this.start(level, near.getFirst(), REST);
		}
	}

	/** Aus dem Punkt auf der Karte wird ein echter Lastriese und umgekehrt. */
	private void show(ServerLevel level, Route r) {
		double near = level.players().stream().filter(p -> !p.isSpectator()).mapToDouble(p -> Math.hypot(p.getX() - r.x, p.getZ() - r.z)).min().orElse(1e9);
		if (r.giant == null && near < SHOW) {
			BlockPos at = r.pos();
			if (!level.areEntitiesLoaded(net.minecraft.world.level.ChunkPos.containing(at).pack())) return;
			LoadGiant giant = CaravanEntities.LOAD_GIANT.create(level, EntitySpawnReason.EVENT);
			if (giant == null) return;
			double dx = r.to.getX() - r.x, dz = r.to.getZ() - r.z;
			float yaw = dx * dx + dz * dz < 9 ? level.getRandom().nextInt(4) * 90 : (float) Math.toDegrees(Math.atan2(-dx, dz));
			giant.snapTo(r.x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at.getX(), at.getZ()), r.z, yaw, 0);
			giant.setCaravan(r);
			level.addFreshEntity(giant);
			giant.join(r);
			r.giant = giant;
		} else if (r.giant != null && near > HIDE) {
			r.giant.dismiss();
			r.giant = null;
		}
	}
}
