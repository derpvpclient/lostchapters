package de.derpvpclient.lostchapters.weather.entity;

import de.derpvpclient.lostchapters.weather.Fronts;
import de.derpvpclient.lostchapters.weather.WeatherEntities;
import de.derpvpclient.lostchapters.weather.WeatherItems;
import de.derpvpclient.lostchapters.weather.WeatherSounds;
import de.derpvpclient.lostchapters.weather.WeatherTags;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/**
 * Hirsch: kommt nur im Morgennebel auf die Wiesen. Wer rennt oder geht, sieht ihn nur weglaufen, wer schleicht, darf ganz nah heran.
 * Auf der Flucht verliert ein Bock manchmal sein Geweih, das später nachwächst.
 */
public class Deer extends Animal {
	private static final EntityDataAccessor<Boolean> ANTLERS = SynchedEntityData.defineId(Deer.class, EntityDataSerializers.BOOLEAN);
	private static final int REGROW = 24000;
	private boolean buck, visitor;
	private int regrow, alarm;

	public Deer(EntityType<? extends Deer> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 16.0).add(Attributes.MOVEMENT_SPEED, 0.24).add(Attributes.STEP_HEIGHT, 1.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new PanicGoal(this, 1.9));
		this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
		this.goalSelector.addGoal(3, new Flee(this));
		this.goalSelector.addGoal(4, new TemptGoal(this, 1.0, s -> s.is(WeatherTags.DEER_FOOD), false));
		this.goalSelector.addGoal(5, new FollowParentGoal(this, 1.2));
		this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8, 0.0008F));
		this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0F));
		this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
	}

	/** Läuft vor Spielern davon, die nicht schleichen. */
	private static class Flee extends AvoidEntityGoal<Player> {
		private final Deer deer;

		Flee(Deer deer) {
			super(deer, Player.class, e -> !e.isDiscrete(), 15.0F, 1.5, 1.9, EntitySelector.NO_CREATIVE_OR_SPECTATOR);
			this.deer = deer;
		}

		@Override
		public void start() {
			super.start();
			this.deer.startled();
		}
	}

	private void startled() {
		if (this.alarm == 0 && !this.isBaby()) this.playSound(WeatherSounds.DEER_ALARM, 1.0F, 0.9F + this.random.nextFloat() * 0.2F);
		this.alarm = 200;
		if (this.hasAntlers() && this.random.nextInt(7) == 0 && this.level() instanceof ServerLevel level) {
			this.spawnAtLocation(level, WeatherItems.ANTLERS);
			this.entityData.set(ANTLERS, false);
			this.regrow = REGROW;
		}
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		super.defineSynchedData(data);
		data.define(ANTLERS, false);
	}

	public boolean hasAntlers() {
		return this.entityData.get(ANTLERS) && !this.isBaby();
	}

	public void setBuck(boolean buck) {
		this.buck = buck;
		this.entityData.set(ANTLERS, buck);
	}

	/** Kam mit dem Nebel und geht wieder mit ihm. */
	public void setVisitor() {
		this.visitor = true;
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (!(this.level() instanceof ServerLevel level)) return;
		if (this.alarm > 0) this.alarm--;
		if (this.regrow > 0 && --this.regrow == 0) this.entityData.set(ANTLERS, this.buck);
		if (this.visitor && this.tickCount % 40 == 0 && Fronts.mistAt(level, this.blockPosition()) < 0.05F) {
			// Der Nebel ist weg: ab in den Wald. Verschwindet erst außer Sichtweite.
			Player near = level.getNearestPlayer(this, 40);
			if (near == null) this.discard();
			else {
				var away = this.position().subtract(near.position()).multiply(1, 0, 1).normalize().scale(16).add(this.position());
				this.getNavigation().moveTo(away.x, away.y, away.z, 1.4);
			}
		}
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		InteractionResult result = super.mobInteract(player, hand);
		// Gefüttert bleibt er da.
		if (result.consumesAction()) this.visitor = false;
		return result;
	}

	@Override
	public boolean requiresCustomPersistence() {
		return super.requiresCustomPersistence() || this.isLeashed();
	}

	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData group) {
		this.setBuck(this.random.nextInt(5) < 2);
		return super.finalizeSpawn(level, difficulty, reason, group);
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput out) {
		super.addAdditionalSaveData(out);
		out.putBoolean("Buck", this.buck);
		out.putBoolean("Visitor", this.visitor);
		out.putInt("Regrow", this.regrow);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput in) {
		super.readAdditionalSaveData(in);
		this.setBuck(in.getBooleanOr("Buck", false));
		this.visitor = in.getBooleanOr("Visitor", false);
		this.regrow = in.getIntOr("Regrow", 0);
		if (this.regrow > 0) this.entityData.set(ANTLERS, false);
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(WeatherTags.DEER_FOOD);
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		Deer fawn = WeatherEntities.DEER.create(level, EntitySpawnReason.BREEDING);
		if (fawn != null) fawn.setBuck(this.random.nextBoolean());
		return fawn;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return WeatherSounds.DEER_AMBIENT;
	}

	@Override
	public int getAmbientSoundInterval() {
		return 400;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return WeatherSounds.DEER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return WeatherSounds.DEER_DEATH;
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
		this.playSound(SoundEvents.SHEEP_STEP, 0.12F, 0.9F);
	}
}
