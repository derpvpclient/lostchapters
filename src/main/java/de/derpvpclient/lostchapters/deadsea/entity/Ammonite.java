package de.derpvpclient.lostchapters.deadsea.entity;

import de.derpvpclient.lostchapters.deadsea.DeadSeaEntities;
import de.derpvpclient.lostchapters.deadsea.DeadSeaSounds;
import de.derpvpclient.lostchapters.deadsea.DeadSeaTags;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/** Ammonit: gemächliche Schnecke. Bei Gefahr zieht sie sich in ihr Haus zurück, dann prallen Pfeile ab und Schläge richten kaum etwas aus. */
public class Ammonite extends Animal {
	private static final EntityDataAccessor<Boolean> HIDING = SynchedEntityData.defineId(Ammonite.class, EntityDataSerializers.BOOLEAN);
	private int hideTicks;
	/** Für die weiche Bewegung (nur Client): 1 = ganz im Haus. */
	public float hide, oHide;

	public Ammonite(EntityType<? extends Ammonite> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 14.0).add(Attributes.MOVEMENT_SPEED, 0.11).add(Attributes.KNOCKBACK_RESISTANCE, 0.5).add(Attributes.STEP_HEIGHT, 1.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
		this.goalSelector.addGoal(3, new TemptGoal(this, 1.2, s -> s.is(DeadSeaTags.AMMONITE_FOOD), false));
		this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.2));
		this.goalSelector.addGoal(5, new RandomStrollGoal(this, 1.0, 80));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		super.defineSynchedData(data);
		data.define(HIDING, false);
	}

	public boolean isHiding() {
		return this.entityData.get(HIDING);
	}

	private void hide(int ticks) {
		if (!this.isHiding()) this.playSound(DeadSeaSounds.AMMONITE_HIDE, 0.8F, this.getVoicePitch());
		this.entityData.set(HIDING, true);
		this.hideTicks = Math.max(this.hideTicks, ticks);
		this.getNavigation().stop();
	}

	/** Gefahr: Gegner in der Nähe oder ein Spieler, der heranrennt. Wer schleicht oder Futter hält, macht ihr keine Angst. */
	private boolean inDanger() {
		return !this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(4, 2, 4), e -> e.isAlive() && (e instanceof Enemy && !(e instanceof ReefMoray m && m.isHidden())
			|| e instanceof Player p && !p.isSpectator() && p.isSprinting() && !this.isFood(p.getMainHandItem()))).isEmpty();
	}

	/** Läuft in aiStep, denn im Haus (starr) wird customServerAiStep nicht ausgeführt. */
	private void watch() {
		if (this.tickCount % 5 == 0 && this.inDanger()) this.hide(60);
		if (this.hideTicks > 0 && --this.hideTicks == 0) this.entityData.set(HIDING, false);
	}

	/** Im Haus steht sie still. */
	@Override
	public boolean isImmobile() {
		return super.isImmobile() || this.isHiding();
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (!this.level().isClientSide() && this.isAlive() && !this.isNoAi()) this.watch();
		if (this.level().isClientSide()) {
			this.oHide = this.hide;
			this.hide = Math.clamp(this.hide + (this.isHiding() ? 0.25F : -0.08F), 0.0F, 1.0F);
		}
	}

	@Override
	public ProjectileDeflection deflection(Projectile projectile) {
		return this.isHiding() ? ProjectileDeflection.REVERSE : super.deflection(projectile);
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		boolean shell = this.isHiding() && !source.is(DamageTypeTags.BYPASSES_ARMOR);
		boolean hurt = super.hurtServer(level, source, shell ? amount * 0.2F : amount);
		if (hurt && this.isAlive()) this.hide(100);
		return hurt;
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(DeadSeaTags.AMMONITE_FOOD);
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		return DeadSeaEntities.AMMONITE.create(level, EntitySpawnReason.BREEDING);
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return DeadSeaSounds.AMMONITE_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return DeadSeaSounds.AMMONITE_DEATH;
	}
}
