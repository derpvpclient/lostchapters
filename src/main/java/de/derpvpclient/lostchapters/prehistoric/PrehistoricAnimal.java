package de.derpvpclient.lostchapters.prehistoric;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.jspecify.annotations.Nullable;

/**
 * Gemeinsames aller Urzeittiere: ein Zustand für die Animation, Klänge nach dem Namen des Tiers (entity.NAME.ambient, hurt, death),
 * und Saurier legen beim Vermehren ein Ei. Ein neues Tier braucht nur eine Unterklasse mit Zielen.
 */
public abstract class PrehistoricAnimal extends Animal {
	private static final EntityDataAccessor<Integer> ACTION = SynchedEntityData.defineId(PrehistoricAnimal.class, EntityDataSerializers.INT);
	/** Nichts Besonderes. Jede Unterklasse zählt ihre eigenen Zustände ab 1. */
	public static final int IDLE = 0;

	/** Wann der Zustand zuletzt gewechselt hat (tickCount), auf Client und Server. */
	public int actionStart;

	protected PrehistoricAnimal(EntityType<? extends PrehistoricAnimal> type, Level level) {
		super(type, level);
	}

	public static boolean checkSpawnRules(EntityType<? extends PrehistoricAnimal> type, LevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
		var ground = level.getBlockState(pos.below());
		return (ground.is(BlockTags.DIRT) || ground.is(BlockTags.ANIMALS_SPAWNABLE_ON) || ground.is(Blocks.MUD))
			&& (EntitySpawnReason.ignoresLightRequirements(reason) || isBrightEnoughToSpawn(level, pos));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(ACTION, IDLE);
	}

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
		super.onSyncedDataUpdated(accessor);
		if (ACTION.equals(accessor)) this.actionStart = this.tickCount;
	}

	public int action() {
		return this.entityData.get(ACTION);
	}

	public void setAction(int action) {
		if (action != this.action()) this.entityData.set(ACTION, action);
	}

	/** Das Ei dieser Art, oder null, wenn sie lebende Junge bekommt. */
	protected @Nullable Block egg() {
		return null;
	}

	/** Reagiert darauf, dass ein Spieler ein Ei aus der Nähe zerschlägt oder mitnimmt. */
	public void onEggStolen(Player thief) {}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		return (AgeableMob) this.getType().create(level, EntitySpawnReason.BREEDING);
	}

	@Override
	public void spawnChildFromBreeding(ServerLevel level, Animal partner) {
		Block egg = this.egg();
		if (egg == null) {
			super.spawnChildFromBreeding(level, partner);
			return;
		}
		ItemEntity drop = new ItemEntity(level, this.getX(), this.getY(), this.getZ(), new ItemStack(egg));
		drop.setDefaultPickUpDelay();
		this.finalizeSpawnChildFromBreeding(level, partner, null);
		this.playSound(SoundEvents.SNIFFER_EGG_PLOP, 1.0F, this.getVoicePitch() * 0.6F);
		level.addFreshEntity(drop);
	}

	private SoundEvent sound(String kind) {
		return PrehistoricSetup.sound(BuiltInRegistries.ENTITY_TYPE.getKey(this.getType()).getPath(), kind);
	}

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return this.sound("ambient");
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return this.sound("hurt");
	}

	@Override
	protected SoundEvent getDeathSound() {
		return this.sound("death");
	}
}
