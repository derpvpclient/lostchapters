package de.derpvpclient.lostchapters.silkwood.block;

import de.derpvpclient.lostchapters.silkwood.entity.SilkMobSounds;
import de.derpvpclient.lostchapters.silkwood.entity.SilkMobs;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/** Merkt sich die echte Lampe und wie lange es noch dunkel bleibt. Beides wird gespeichert und übersteht so auch einen Neustart. */
public class DrainedLampBlockEntity extends BlockEntity {
	private @Nullable BlockState original;
	private int left;

	public DrainedLampBlockEntity(BlockPos pos, BlockState state) {
		super(SilkMobs.DRAINED_LAMP_ENTITY, pos, state);
	}

	void start(BlockState original, int ticks) {
		this.original = original;
		this.left = ticks;
		this.setChanged();
	}

	public @Nullable BlockState original() {
		return this.original;
	}

	static void tick(Level level, BlockPos pos, BlockState state, DrainedLampBlockEntity lamp) {
		if (!(level instanceof ServerLevel server)) return;
		if (lamp.original == null) {
			server.removeBlock(pos, false);
			return;
		}
		lamp.setChanged();
		if (lamp.left % 20 == 0) server.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 1, 0.15, 0.15, 0.15, 0.0);
		if (--lamp.left > 0) return;
		DrainedLampBlock.restore(server, pos, lamp.original);
		server.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 6, 0.25, 0.25, 0.25, 0.03);
		server.playSound(null, pos, SilkMobSounds.LAMP_RETURN, SoundSource.BLOCKS, 0.7F, 0.95F + server.getRandom().nextFloat() * 0.1F);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.storeNullable("original", BlockState.CODEC, this.original);
		output.putInt("left", this.left);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		this.original = input.read("original", BlockState.CODEC).orElse(null);
		this.left = input.getIntOr("left", 0);
	}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
		return this.saveWithoutMetadata(registries);
	}
}
