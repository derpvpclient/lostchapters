package de.derpvpclient.lostchapters.shroom.entity;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** Gemeinsames der Pilzmonster: eine Phase, die der Client kennt, damit er Angriffe sichtbar ankündigt. Phase 0 ist die Ruhe. */
public abstract class ShroomMonster extends Monster implements Phased {
	private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(ShroomMonster.class, EntityDataSerializers.INT);
	private float pose;
	private float poseO;

	protected ShroomMonster(EntityType<? extends ShroomMonster> type, Level level) {
		super(type, level);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(PHASE, 0);
	}

	@Override
	public int phase() {
		return this.entityData.get(PHASE);
	}

	public void setPhase(int phase) {
		this.entityData.set(PHASE, phase);
	}

	/** Ob die Bewegung in dieser Phase ausgeführt (1) oder zurückgenommen (0) wird. */
	protected abstract boolean posed(int phase);

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
		if (PHASE.equals(accessor)) this.refreshDimensions();
		super.onSyncedDataUpdated(accessor);
	}

	@Override
	public void tick() {
		super.tick();
		this.poseO = this.pose;
		this.pose = Math.clamp(this.pose + (this.posed(this.phase()) ? 0.12F : -0.12F), 0.0F, 1.0F);
	}

	@Override
	public float pose(float partialTicks) {
		return Mth.lerp(partialTicks, this.poseO, this.pose);
	}
}
