package de.derpvpclient.lostchapters.silkwood.queen;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Kokonlaterne: Monster im Umkreis von 16 Blöcken laufen zu ihr, solange kein Spieler in ihrer Nähe ist. */
public class CocoonLanternBlock extends LanternBlock {
	private static final VoxelShape STANDING = Block.box(4, 0, 4, 12, 12, 12), HANGS = Block.box(4, 1, 4, 12, 16, 12);
	private static final int EVERY = 40, RANGE = 16;

	public CocoonLanternBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return state.getValue(HANGING) ? HANGS : STANDING;
	}

	@Override
	protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
		super.onPlace(state, level, pos, old, moved);
		if (!level.isClientSide() && !old.is(this)) level.scheduleTick(pos, this, EVERY);
	}

	/** In Bauwerken wird sie ohne onPlace gesetzt, dann stößt der Zufallstick sie an. */
	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!level.getBlockTicks().hasScheduledTick(pos, this)) level.scheduleTick(pos, this, EVERY);
	}

	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		level.scheduleTick(pos, this, EVERY + random.nextInt(8));
		// Weit weg von allen Spielern lohnt sich die Suche nicht.
		if (!level.hasNearbyAlivePlayer(pos.getX(), pos.getY(), pos.getZ(), 64)) return;
		List<Mob> mobs = level.getEntitiesOfClass(Mob.class, new AABB(pos).inflate(RANGE), m -> m instanceof Enemy && m.isAlive() && !m.isNoAi() && !m.isPassenger() && pos.closerToCenterThan(m.position(), RANGE));
		for (Mob mob : mobs.subList(0, Math.min(24, mobs.size()))) {
			Player near = level.getNearestPlayer(mob.getX(), mob.getY(), mob.getZ(), 8, e -> e instanceof Player p && NightQueen.valid(p));
			if (near != null || mob.getTarget() != null && mob.distanceTo(mob.getTarget()) < 8) continue;
			mob.setTarget(null);
			if (pos.distToCenterSqr(mob.position()) > 5) mob.getNavigation().moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 1.0);
			else mob.getLookControl().setLookAt(pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5);
		}
	}
}
