package de.derpvpclient.lostchapters.weather;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.meteor.MeteorShowers;
import de.derpvpclient.lostchapters.mixin.ItemEntityAccess;
import de.derpvpclient.lostchapters.weather.block.FreshSnowBlock;
import de.derpvpclient.lostchapters.weather.block.PuddleBlock;
import java.util.Map;
import java.util.WeakHashMap;
import de.derpvpclient.lostchapters.weather.item.Umbrellas;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome.Precipitation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.AABB;

/** Was das Wetter mit Boden und Spielern macht. Läuft nur auf dem Server. */
public final class WeatherEffects {
	private WeatherEffects() {}

	public static final ResourceKey<DamageType> HAIL = ResourceKey.create(Registries.DAMAGE_TYPE, Ids.of("hail"));
	private static final ResourceKey<LootTable> SANDSTORM_FINDS = ResourceKey.create(Registries.LOOT_TABLE, Ids.of("archaeology/sandstorm"));
	/** Hagel und Kälte nehmen nie mehr als bis auf drei Herzen. */
	private static final float LAST_HEARTS = 6;
	private static final int FROZEN = 140;
	private static final Map<ServerPlayer, Record> RECORDS = new WeakHashMap<>();

	/** Merkt sich je Spieler, was in der laufenden Front schon war. */
	private static class Record {
		long front;
		int underUmbrella, finds;
		boolean hail, open;
	}

	static void init() {
		ServerTickEvents.END_LEVEL_TICK.register(level -> {
			if (level.dimension() != Level.OVERWORLD) return;
			for (ServerPlayer player : level.players()) if (!player.isSpectator() && player.isAlive()) tick(level, player);
		});
	}

	// ---------- Boden ----------

	/** Aufgerufen aus WeatherGroundMixin für zufällige Stellen in geladenen Gebieten. */
	public static void onGround(ServerLevel level, BlockPos column) {
		if (level.dimension() != Level.OVERWORLD || !Fronts.state(level).active()) return;
		RandomSource random = level.getRandom();
		for (int i = 0; i < 3; i++) {
			BlockPos at = i == 0 ? column : column.offset(random.nextInt(17) - 8, 0, random.nextInt(17) - 8);
			if (!level.isLoaded(at)) continue;
			BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, at);
			switch (Fronts.skyAt(level, top)) {
				case SNOW, BLIZZARD -> {
					if (Fronts.state(level).front() != Front.RAIN) FreshSnowBlock.snowOn(level, top, isColdLand(level, top));
				}
				case RAIN, HAIL -> PuddleBlock.fill(level, top);
				default -> {}
			}
		}
	}

	private static boolean isColdLand(Level level, BlockPos pos) {
		return level.getBiome(pos).value().getPrecipitationAt(pos, level.getSeaLevel()) == Precipitation.SNOW;
	}

	// ---------- Spieler ----------

	/** Der Schirm geht auf, sobald man ihn in die Hand nimmt. Trägt ihn der Wind, gibt es keinen Fallschaden, er nutzt sich aber ab. */
	private static void umbrella(ServerLevel level, ServerPlayer player, Record record) {
		boolean open = Umbrellas.isHeld(player);
		if (open && !record.open) level.playSound(null, player, WeatherSounds.UMBRELLA_OPEN, SoundSource.PLAYERS, 0.7F, 0.95F + level.getRandom().nextFloat() * 0.1F);
		record.open = open;
		if (!open || player.fallDistance <= 0 || !Umbrellas.isCarried(player)) return;
		player.resetFallDistance();
		if (player.tickCount % 20 == 0) wearUmbrella(player);
	}

	private static void wearUmbrella(ServerPlayer player) {
		boolean main = player.getMainHandItem().is(WeatherTags.UMBRELLAS);
		(main ? player.getMainHandItem() : player.getOffhandItem()).hurtAndBreak(1, player, main ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
	}

	private static void tick(ServerLevel level, ServerPlayer player) {
		BlockPos head = BlockPos.containing(player.getEyePosition());
		Sky sky = Fronts.skyAt(level, head);
		boolean outside = Fronts.isExposed(level, head);
		Record record = RECORDS.computeIfAbsent(player, p -> new Record());
		Fronts.State state = Fronts.state(level);
		if (record.front != state.start()) {
			record.front = state.start();
			record.underUmbrella = record.finds = 0;
		}
		if (sky == Sky.HAIL) hail(level, player, record, outside);
		else if (record.hail) {
			long all = state.hailEnd() - state.start() - Fronts.ANNOUNCE;
			if (record.underUmbrella > all * 0.9) WeatherAdvancements.award(player, "under_the_umbrella");
			record.hail = false;
		}
		if (outside && sky == Sky.BLIZZARD) freeze(level, player, head);
		if (sky == Sky.SANDSTORM && record.finds < 3 && level.getRandom().nextInt(3600) == 0 && uncover(level, player)) record.finds++;
		umbrella(level, player, record);
		if (player.tickCount % 20 == 0) {
			if (outside) witness(player, level, sky, head);
			if (Fronts.isThawing(level) && level.getBlockState(player.blockPosition()).is(WeatherBlocks.FRESH_SNOW) && player.getKnownMovement().horizontalDistanceSqr() > 1.0E-3)
				WeatherAdvancements.award(player, "snow_of_yesterday");
		}
	}

	/** „Es gibt kein schlechtes Wetter“: jedes Wetter einmal draußen erlebt. */
	private static void witness(ServerPlayer player, ServerLevel level, Sky sky, BlockPos pos) {
		String seen = switch (sky) {
			case RAIN -> "rain";
			case SNOW -> "snow";
			case HAIL -> "hail";
			case SANDSTORM -> "sandstorm";
			case BLIZZARD -> "blizzard";
			default -> null;
		};
		if (seen != null) WeatherAdvancements.award(player, "no_bad_weather", seen);
		if (Fronts.mistAt(level, pos) > 0.6F) WeatherAdvancements.award(player, "no_bad_weather", "mist");
		if (Fronts.isRainbowAt(level, pos)) WeatherAdvancements.award(player, "no_bad_weather", "rainbow");
	}

	private static void hail(ServerLevel level, ServerPlayer player, Record record, boolean outside) {
		record.hail = true;
		RandomSource random = level.getRandom();
		if (random.nextInt(14) == 0) dropHailstone(level, player.blockPosition().offset(random.nextInt(21) - 10, 0, random.nextInt(21) - 10));
		if (!outside) return;
		boolean umbrella = Umbrellas.isHeld(player);
		if (umbrella) record.underUmbrella++;
		if (random.nextInt(60) != 0) return;
		ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
		if (umbrella) {
			wearUmbrella(player);
			level.playSound(null, player.blockPosition(), WeatherSounds.HAIL_HIT, SoundSource.WEATHER, 0.5F, 0.7F);
		} else if (!helmet.isEmpty()) level.playSound(null, player.blockPosition(), WeatherSounds.HAIL_HELMET, SoundSource.WEATHER, 0.6F, 0.9F + random.nextFloat() * 0.3F);
		else if (!player.getAbilities().invulnerable) {
			level.playSound(null, player.blockPosition(), WeatherSounds.HAIL_HIT, SoundSource.WEATHER, 0.7F, 1.0F);
			if (WeatherConfig.hailDamage() && player.getHealth() >= LAST_HEARTS + 1)
				player.hurtServer(level, new DamageSource(level.damageSources().damageTypes.getOrThrow(HAIL)), 1);
			WeatherAdvancements.award(player, "hit_by_hail");
		}
	}

	/** Legt ein Hagelkorn auf offenen Boden, das nach kurzer Zeit wieder verschwindet. */
	private static void dropHailstone(ServerLevel level, BlockPos near) {
		if (!level.isLoaded(near)) return;
		BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, near);
		if (Fronts.skyAt(level, top) != Sky.HAIL || !level.getFluidState(top.below()).isEmpty()) return;
		if (level.getEntitiesOfClass(ItemEntity.class, new AABB(top).inflate(16), e -> e.getItem().is(WeatherItems.HAILSTONE)).size() >= 14) return;
		RandomSource random = level.getRandom();
		ItemEntity stone = new ItemEntity(level, top.getX() + random.nextDouble(), top.getY() + 3, top.getZ() + random.nextDouble(), new ItemStack(WeatherItems.HAILSTONE), 0, -0.6, 0);
		stone.setPickUpDelay(12);
		// Items verschwinden nach 6000 Ticks. Dieses schmilzt schon nach 40 Sekunden.
		((ItemEntityAccess) stone).lostchapters$setAge(5200);
		level.addFreshEntity(stone);
	}

	/** Langsames Frieren im Schneesturm. Lederrüstung, ein Dach oder die Wärme eines Lagerfeuers schützen. */
	private static void freeze(ServerLevel level, ServerPlayer player, BlockPos head) {
		if (player.getAbilities().invulnerable || !player.canFreeze() || level.getBrightness(LightLayer.BLOCK, head) >= 9) return;
		// Vanilla taut jeden Tick um zwei auf, das wird hier ausgeglichen.
		int cap = player.getHealth() > LAST_HEARTS ? FROZEN + 5 : FROZEN - 10;
		player.setTicksFrozen(Math.min(cap, player.getTicksFrozen() + 2 + (player.tickCount % 5 == 0 ? 1 : 0)));
	}

	/** Der Sturm legt selten verdächtigen Sand frei. Nur natürlicher Sand, weit weg von allem Gebauten. */
	private static boolean uncover(ServerLevel level, ServerPlayer player) {
		RandomSource random = level.getRandom();
		double angle = random.nextDouble() * Math.PI * 2, distance = 8 + random.nextInt(16);
		BlockPos at = player.blockPosition().offset((int) (Math.cos(angle) * distance), 0, (int) (Math.sin(angle) * distance));
		if (!level.isLoaded(at)) return false;
		BlockPos ground = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, at).below();
		if (!level.getBlockState(ground).is(Blocks.SAND) || !level.getBlockState(ground.below()).isSolidRender() || Fronts.skyAt(level, ground) != Sky.SANDSTORM
			|| MeteorShowers.somethingBuilt(level, ground)) return false;
		level.setBlockAndUpdate(ground, Blocks.SUSPICIOUS_SAND.defaultBlockState());
		if (level.getBlockEntity(ground) instanceof BrushableBlockEntity brushable) brushable.setLootTable(SANDSTORM_FINDS, random.nextLong());
		return true;
	}
}
