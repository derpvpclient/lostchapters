package de.derpvpclient.lostchapters.prehistoric;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SnifferEggBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Saurier-Ei: schlüpft wie das Schnüffler-Ei, auf Moos doppelt so schnell. In Nestern der Welt ruht es, bis es ein Spieler mitnimmt.
 * Wer es nimmt, während ein ausgewachsenes Tier der Art in der Nähe ist, bekommt Ärger.
 */
public class DinosaurEggBlock extends SnifferEggBlock {
	private static final VoxelShape SHAPE = Block.column(10.0, 0.0, 13.0);
	private final Supplier<EntityType<? extends PrehistoricAnimal>> animal;

	public DinosaurEggBlock(Supplier<EntityType<? extends PrehistoricAnimal>> animal, Properties properties) {
		super(properties);
		this.animal = animal;
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (this.getHatchLevel(state) < MAX_HATCH_LEVEL) {
			super.tick(state, level, pos, random);
			return;
		}
		level.playSound(null, pos, SoundEvents.SNIFFER_EGG_HATCH, SoundSource.BLOCKS, 0.7F, 0.9F + random.nextFloat() * 0.2F);
		level.destroyBlock(pos, false);
		PrehistoricAnimal baby = this.animal.get().create(level, EntitySpawnReason.BREEDING);
		if (baby == null) return;
		baby.setBaby(true);
		baby.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, random.nextFloat() * 360.0F, 0.0F);
		level.addFreshEntity(baby);
	}

	@Override
	public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
		if (!level.isClientSide() && !player.isCreative())
			level.getEntitiesOfClass(PrehistoricAnimal.class, new AABB(pos).inflate(16.0), a -> a.getType() == this.animal.get()).forEach(a -> a.onEggStolen(player));
		return super.playerWillDestroy(level, pos, state, player);
	}
}
