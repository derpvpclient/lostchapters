package de.derpvpclient.lostchapters.crow.block;

import de.derpvpclient.lostchapters.crow.CrowBlocks;
import de.derpvpclient.lostchapters.crow.entity.Strawman;
import de.derpvpclient.lostchapters.weather.Fronts;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Schwingen des Windspiels (nur bei den Spielern) und das Lauschen auf Strohmänner (nur auf dem Server). */
public class WindChimeBlockEntity extends BlockEntity {
	/** So weit hört das Windspiel einen Strohmann schleichen. */
	private static final double REACH = 12;
	/** Ausschlag von 0 bis 1 und die Zeit fürs Pendeln. */
	public float strength, oStrength;
	public int time;
	private int quiet = 40;
	private boolean outside;

	public WindChimeBlockEntity(BlockPos pos, BlockState state) {
		super(CrowBlocks.CHIME_ENTITY, pos, state);
	}

	@Override
	public boolean triggerEvent(int id, int data) {
		if (id != 1) return super.triggerEvent(id, data);
		this.strength = 1;
		return true;
	}

	static void swing(Level level, BlockPos pos, BlockState state, WindChimeBlockEntity chime) {
		chime.oStrength = chime.strength;
		if (chime.time++ % 100 == 0) chime.outside = nearSky(level, pos);
		// Unter der Erde und in geschlossenen Räumen steht die Luft.
		float wind = chime.outside ? Fronts.windStrength(level, pos) : 0;
		float rest = 0.06F + wind * 0.5F;
		chime.strength += (rest - chime.strength) * (chime.strength > rest ? 0.025F : 0.05F);
		if (chime.quiet-- > 0 || wind <= 0) return;
		chime.quiet = 30 + level.getRandom().nextInt((int) (260 - 220 * Math.min(1, wind)));
		chime.strength = Math.max(chime.strength, 0.25F + wind * 0.5F);
		level.playLocalSound(pos, ((WindChimeBlock) state.getBlock()).sound(), SoundSource.BLOCKS, 0.12F + wind * 0.4F, 0.9F + level.getRandom().nextFloat() * 0.2F, false);
	}

	/** Steht auf einer Seite in bis zu zwei Blöcken der Himmel offen? Dann kommt Wind unter das Vordach. */
	private static boolean nearSky(Level level, BlockPos pos) {
		if (level.dimension() != Level.OVERWORLD) return false;
		for (int i = 1; i <= 2; i++) if (level.canSeeSky(pos.north(i)) || level.canSeeSky(pos.south(i)) || level.canSeeSky(pos.west(i)) || level.canSeeSky(pos.east(i))) return true;
		return false;
	}

	static void listen(Level level, BlockPos pos, BlockState state, WindChimeBlockEntity chime) {
		if ((level.getGameTime() + pos.hashCode()) % 20 != 0 || !(level instanceof ServerLevel server) || !(state.getBlock() instanceof WindChimeBlock block)) return;
		if (!level.getEntitiesOfClass(Strawman.class, new AABB(pos).inflate(REACH), Strawman::sneaks).isEmpty()) block.warn(server, pos, state);
	}
}
