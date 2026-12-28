package de.derpvpclient.lostchapters.silkwood.entity;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.silkwood.SilkAdvancements;
import de.derpvpclient.lostchapters.silkwood.SilkLights;
import de.derpvpclient.lostchapters.silkwood.block.DrainedLampBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Lichtfresser: saugt die hellste Lampe leer, wird dabei größer und jagt jeden, der Licht trägt. Nach ein paar Sekunden leuchtet die Lampe wieder. */
public class LightEater extends Monster {
	private static final EntityDataAccessor<Byte> MOUTH = SynchedEntityData.defineId(LightEater.class, EntityDataSerializers.BYTE);
	private static final EntityDataAccessor<Integer> MEALS = SynchedEntityData.defineId(LightEater.class, EntityDataSerializers.INT);
	private static final byte SHUT = 0, SUCK = 1, SNARL = 2;
	/** Saugzeit, dunkle Zeit, Pause nach dem Fressen, größte Mahlzeit. */
	public static final int SUCK_TICKS = 45, DARK_TICKS = 160, FULL_TICKS = 240, MOST = 4;
	private @Nullable BlockPos lamp;
	private @Nullable Vec3 goal;
	private int search, suck, full, snarl, pause;
	/** Für die weiche Bewegung (nur Client): 1 = Maul weit offen. */
	public float gape, oGape;

	public LightEater(EntityType<? extends LightEater> type, Level level) {
		super(type, level);
		this.setNoGravity(true);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 20.0).add(Attributes.ATTACK_DAMAGE, 5.0).add(Attributes.FOLLOW_RANGE, 20.0).add(Attributes.MOVEMENT_SPEED, 0.15);
	}

	@Override
	protected void registerGoals() {
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, (e, level) -> SilkLights.carriesLight(e) && e.distanceTo(this) < 14));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		super.defineSynchedData(data);
		data.define(MOUTH, SHUT);
		data.define(MEALS, 0);
	}

	public int meals() {
		return this.entityData.get(MEALS);
	}

	public boolean isGaping() {
		return this.entityData.get(MOUTH) != SHUT;
	}

	private void grow(int meals) {
		this.entityData.set(MEALS, meals);
		this.getAttribute(Attributes.SCALE).addOrReplacePermanentModifier(new AttributeModifier(Ids.of("light_meals"), meals * 0.2, AttributeModifier.Operation.ADD_VALUE));
		this.getAttribute(Attributes.MAX_HEALTH).addOrReplacePermanentModifier(new AttributeModifier(Ids.of("light_meals"), meals * 4.0, AttributeModifier.Operation.ADD_VALUE));
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (this.full > 0) this.full--;
		if (this.pause > 0) this.pause--;
		LivingEntity target = this.getTarget();
		if (this.suck > 0) this.suck(level);
		else if (target != null && target.isAlive()) this.hunt(level, target);
		else this.seek(level);
	}

	private void seek(ServerLevel level) {
		this.entityData.set(MOUTH, SHUT);
		this.snarl = 0;
		if (--this.search <= 0) {
			this.search = 40 + this.random.nextInt(20);
			this.lamp = this.full > 0 || !level.getGameRules().get(GameRules.MOB_GRIEFING) ? null
				: SilkLights.brightest(level, this.blockPosition(), 20, 10, (p, s) -> DrainedLampBlock.canDrain(level, p, s));
			if (this.lamp == null) this.goal = Flight.wander(this, 8);
		}
		if (this.lamp == null) {
			if (this.goal != null) Flight.steer(this, this.goal.add(0, Math.sin(this.tickCount * 0.1) * 0.4, 0), 0.09, 6);
			return;
		}
		Vec3 light = Vec3.atCenterOf(this.lamp);
		Vec3 side = this.position().subtract(light).multiply(1, 0, 1);
		side = side.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : side.normalize();
		// Er schwebt vor der Lampe, das Maul auf ihrer Höhe.
		Vec3 spot = light.add(side.scale(0.9 + this.getBbWidth() * 0.6)).subtract(0, this.getBbHeight() * 0.4, 0);
		Flight.steer(this, spot, 0.12, 8);
		if (this.position().distanceTo(spot) > 1.2) return;
		this.suck = SUCK_TICKS;
		this.entityData.set(MOUTH, SUCK);
		this.playSound(SilkMobSounds.EATER_DRAIN, 1.2F, 1.1F - this.meals() * 0.08F);
	}

	private void suck(ServerLevel level) {
		if (this.lamp == null || !DrainedLampBlock.canDrain(level, this.lamp, level.getBlockState(this.lamp)) || this.position().distanceTo(Vec3.atCenterOf(this.lamp)) > 4) {
			this.suck = 0;
			return;
		}
		Vec3 light = Vec3.atCenterOf(this.lamp);
		Flight.face(this, light.x, light.z, 12);
		this.setDeltaMovement(this.getDeltaMovement().scale(0.8));
		// Das Licht strömt sichtbar ins Maul.
		Vec3 flow = this.getEyePosition().subtract(0, 0.2, 0).subtract(light);
		for (int i = 0; i < 2; i++)
			level.sendParticles(ParticleTypes.END_ROD, light.x + this.random.nextGaussian() * 0.12, light.y + this.random.nextGaussian() * 0.12, light.z + this.random.nextGaussian() * 0.12, 0, flow.x, flow.y, flow.z, 0.09);
		if (--this.suck > 0) return;
		if (DrainedLampBlock.drain(level, this.lamp, DARK_TICKS)) {
			if (this.meals() < MOST) this.grow(this.meals() + 1);
			this.heal(8);
			for (ServerPlayer p : level.players()) if (p.distanceTo(this) <= 16 && p.hasLineOfSight(this)) SilkAdvancements.award(p, "lights_out");
		}
		this.lamp = null;
		this.full = FULL_TICKS;
		this.search = 20;
		this.entityData.set(MOUTH, SHUT);
	}

	/** Biss: Er reißt eine halbe Sekunde lang das Maul auf, dann schnappt er zu. Wer zurückweicht, entkommt. */
	private void hunt(ServerLevel level, LivingEntity target) {
		double reach = this.getBbWidth() * 0.5 + target.getBbWidth() * 0.5 + 0.8;
		double away = target.position().add(0, target.getBbHeight() * 0.4, 0).distanceTo(this.position());
		if (this.snarl > 0) {
			Flight.face(this, target.getX(), target.getZ(), 6);
			this.setDeltaMovement(this.getDeltaMovement().scale(0.7));
			if (--this.snarl > 0) return;
			this.entityData.set(MOUTH, SHUT);
			this.playSound(SilkMobSounds.EATER_BITE, 1.0F, this.getVoicePitch());
			this.pause = 25;
			Vec3 way = target.position().subtract(this.position());
			this.setDeltaMovement(way.normalize().scale(0.35));
			if (away < reach + 0.4) this.doHurtTarget(level, target);
			return;
		}
		Flight.steer(this, target.position().add(0, target.getBbHeight() * 0.4, 0), this.pause > 0 ? 0.05 : 0.17, 10);
		if (this.pause > 0 || away > reach || !this.hasLineOfSight(target)) return;
		this.snarl = 11;
		this.entityData.set(MOUTH, SNARL);
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (!this.level().isClientSide()) return;
		this.oGape = this.gape;
		this.gape = Math.clamp(this.gape + (this.isGaping() ? 0.14F : -0.34F), 0.0F, 1.0F);
	}

	@Override
	public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
		return false;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SilkMobSounds.EATER_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SilkMobSounds.EATER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SilkMobSounds.EATER_DEATH;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putInt("Meals", this.meals());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.grow(Math.clamp(input.getIntOr("Meals", 0), 0, MOST));
	}
}
