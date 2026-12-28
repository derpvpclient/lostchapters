package de.derpvpclient.lostchapters.caravan.block;

import de.derpvpclient.lostchapters.caravan.CaravanAdvancements;
import de.derpvpclient.lostchapters.caravan.CaravanBlocks;
import de.derpvpclient.lostchapters.caravan.CaravanSounds;
import de.derpvpclient.lostchapters.caravan.entity.CaravanEntities;
import de.derpvpclient.lostchapters.caravan.entity.CaravanTrader;
import de.derpvpclient.lostchapters.caravan.entity.JarCrawler;
import de.derpvpclient.lostchapters.caravan.world.City;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/** Steuert die Verwandlung der Stadt: von der Mitte aus weicht der Sand Ring für Ring, dahinter erscheint, was zur neuen Stufe gehört. */
public class CityWellBlockEntity extends BlockEntity {
	/** Dauer einer Verwandlung. */
	private static final int TICKS = 240;
	private long seed;
	private boolean known;
	/** Verbleibende Ticks der laufenden Verwandlung, 0 = ruhig. */
	private int left;

	public CityWellBlockEntity(BlockPos pos, BlockState state) {
		super(CaravanBlocks.CITY_WELL_ENTITY, pos, state);
	}

	/** Brunnen der Stadt, zu der diese Stelle gehört. */
	public static @Nullable CityWellBlockEntity near(ServerLevel level, BlockPos pos) {
		for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++)
			for (BlockEntity e : level.getChunk((pos.getX() >> 4) + x, (pos.getZ() >> 4) + z).getBlockEntities().values())
				if (e instanceof CityWellBlockEntity well && Math.abs(e.getBlockPos().getX() - pos.getX()) <= City.RADIUS && Math.abs(e.getBlockPos().getZ() - pos.getZ()) <= City.RADIUS) return well;
		return null;
	}

	public int stage() {
		return this.getBlockState().getValue(CityWellBlock.STAGE);
	}

	public boolean isBusy() {
		return this.left > 0;
	}

	/** Nur im echten Bauwerk gibt es einen Plan. Ein Brunnen aus dem Kreativ-Menü bleibt Zierde. */
	private boolean findSeed(ServerLevel level) {
		if (this.known) return true;
		Found found = new Found();
		level.structureManager().getAllStructuresAt(this.worldPosition).forEach((structure, refs) -> {
			if (!(structure instanceof de.derpvpclient.lostchapters.caravan.world.CaravanStructure)) return;
			StructureStart start = level.structureManager().getStructureAt(this.worldPosition, structure);
			if (!start.getPieces().isEmpty()) found.value = de.derpvpclient.lostchapters.caravan.world.CaravanStructure.seedOf(start);
		});
		if (found.value == null) return false;
		this.seed = found.value;
		this.known = true;
		this.setChanged();
		return true;
	}

	private static final class Found {
		Long value;
	}

	public void setSeed(long seed) {
		this.seed = seed;
		this.known = true;
		this.setChanged();
	}

	public void advance(ServerLevel level, ServerPlayer player) {
		if (this.stage() >= 3 || !this.findSeed(level)) return;
		int now = this.stage() + 1;
		level.setBlock(this.worldPosition, this.getBlockState().setValue(CityWellBlock.STAGE, now), Block.UPDATE_ALL);
		this.left = TICKS;
		this.setChanged();
		for (ServerPlayer p : level.players()) if (p.blockPosition().closerThan(this.worldPosition, 80)) {
			CaravanAdvancements.award(p, "water_marches");
			p.sendOverlayMessage(net.minecraft.network.chat.Component.translatable("lostchapters.city.stage" + now));
		}
	}

	static void tick(Level level, BlockPos pos, BlockState state, CityWellBlockEntity well) {
		if (!(level instanceof ServerLevel server)) return;
		if (well.left <= 0) {
			if (well.stage() == 3 && server.getGameTime() % 40 == 0) server.sendParticles(ParticleTypes.SPLASH, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 12, 0.2, 0.1, 0.2, 0.1);
			return;
		}
		int stage = well.stage();
		City city = City.of(well.seed);
		double from = (1 - (double) well.left / TICKS) * (City.RADIUS + 2), to = (1 - (double) (well.left - 1) / TICKS) * (City.RADIUS + 2);
		well.left--;
		well.setChanged();
		BlockPos zero = pos.below();
		int r = Mth.ceil(to);
		for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
			double d = Math.sqrt(x * x + z * z);
			if (d >= from && d < to) well.column(server, city, zero, x, z, stage);
		}
		if (well.left % 20 == 0) server.playSound(null, pos, CaravanSounds.SAND_RUSH, SoundSource.BLOCKS, 4.0F, 0.9F + server.getRandom().nextFloat() * 0.2F);
		if (well.left == 0 && stage == 3) well.wake(server, city, zero);
	}

	/** Eine Säule: Stadtsand bis zur neuen Höhe weg, dann die neuen Blöcke, aber nur in Luft, Sand und Wasser. Was Spieler gebaut haben, bleibt. */
	private void column(ServerLevel level, City city, BlockPos zero, int x, int z, int stage) {
		int keep = city.sandHeight(x, z, stage);
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		boolean fell = false;
		for (int y = City.TOP; y > -4; y--) {
			if (y <= keep && y > 0) continue;
			pos.setWithOffset(zero, x, y, z);
			if (!level.getBlockState(pos).is(CaravanBlocks.CITY_SAND)) continue;
			level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
			fell = true;
		}
		if (fell && level.getRandom().nextInt(3) == 0)
			level.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState()), zero.getX() + x + 0.5, zero.getY() + keep + 2, zero.getZ() + z + 0.5, 4, 0.4, 0.8, 0.4, 0);
		for (int s = 1; s <= stage; s++) {
			Map<BlockPos, BlockState> plan = city.later.get(s - 1);
			for (int y = City.BOTTOM; y <= City.TOP; y++) {
				BlockState want = plan.get(new BlockPos(x, y, z));
				if (want == null) continue;
				pos.setWithOffset(zero, x, y, z);
				BlockState old = level.getBlockState(pos);
				// Ältere Stufen nur dort nachholen, wo noch Stadtsand lag.
				if (s < stage && !fell) continue;
				boolean soil = want.is(Blocks.GRASS_BLOCK) && (old.is(Blocks.SAND) || old.is(Blocks.SMOOTH_SANDSTONE) || old.is(Blocks.SANDSTONE) || old.is(Blocks.CUT_SANDSTONE));
				if (old.isAir() || old.is(CaravanBlocks.CITY_SAND) || soil || old.canBeReplaced() && !old.is(want.getBlock())) level.setBlock(pos, want, Block.UPDATE_CLIENTS);
			}
		}
	}

	/** Die Stadt lebt: Händler ziehen in den Basar. */
	private void wake(ServerLevel level, City city, BlockPos zero) {
		int i = 0;
		for (BlockPos p : city.traders) {
			CaravanTrader t = CaravanEntities.TRADER.create(level, EntitySpawnReason.STRUCTURE);
			if (t == null) continue;
			BlockPos at = zero.offset(p);
			t.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0, 0);
			t.settle(at, i);
			level.addFreshEntity(t);
			i++;
		}
		for (BlockPos p : city.crawlers) if (p.getY() > 0) {
			JarCrawler c = CaravanEntities.JAR_CRAWLER.create(level, EntitySpawnReason.STRUCTURE);
			BlockPos at = zero.offset(p);
			if (c == null || !level.getBlockState(at).isAir()) continue;
			c.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0, 0);
			c.setHiding(true);
			c.setPersistenceRequired();
			level.addFreshEntity(c);
		}
		for (ServerPlayer p : level.players()) if (p.blockPosition().closerThan(zero, 80)) CaravanAdvancements.award(p, "out_of_the_sand");
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putLong("seed", this.seed);
		output.putBoolean("known", this.known);
		output.putInt("left", this.left);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		this.seed = input.getLongOr("seed", 0L);
		this.known = input.getBooleanOr("known", false);
		this.left = input.getIntOr("left", 0);
	}
}
