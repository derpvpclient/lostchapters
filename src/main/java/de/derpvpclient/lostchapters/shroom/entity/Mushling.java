package de.derpvpclient.lostchapters.shroom.entity;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.shroom.ShroomMobs;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.LookAtTradingPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TradeWithPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/**
 * Pilzling: Bewohner des Riesenpilzwalds, handelt mit Smaragden. Kleidung und Name zeigen seinen Beruf, der bestimmt die Angebote (data/lostchapters/trade_set/mushling).
 * Kommt ein Monster nah, duckt er sich unter seinen Hut. Dann halten ihn alle für einen Pilz, und Schläge prallen fast ganz ab.
 */
public class Mushling extends AbstractVillager implements Phased {
	/** Hutfarben und Berufe. Reihenfolge nicht ändern, sie steht in den Speicherständen. */
	public static final String[] LOOKS = {"red", "brown", "glow"};
	public static final String[] JOBS = {"cook", "gardener", "lamplighter", "brewer", "weaver"};
	private static final EntityDataAccessor<Integer> LOOK = SynchedEntityData.defineId(Mushling.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> JOB = SynchedEntityData.defineId(Mushling.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Boolean> HIDING = SynchedEntityData.defineId(Mushling.class, EntityDataSerializers.BOOLEAN);
	private static final int RESTOCK_TICKS = 12000;
	private int hideTicks;
	private long lastRestock;
	private float pose;
	private float poseO;

	public Mushling(EntityType<? extends Mushling> type, Level level) {
		super(type, level);
		this.getNavigation().setCanOpenDoors(true);
		// Wie beim Dorfbewohner: Um das Haus herum bis zur Tür ist der Weg länger als die üblichen 16 Blöcke.
		this.getNavigation().setRequiredPathLength(48.0F);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 16.0).add(Attributes.MOVEMENT_SPEED, 0.25);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(LOOK, 0);
		builder.define(JOB, 0);
		builder.define(HIDING, false);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new TradeWithPlayerGoal(this));
		this.goalSelector.addGoal(1, new LookAtTradingPlayerGoal(this));
		this.goalSelector.addGoal(2, new OpenDoorGoal(this, true));
		this.goalSelector.addGoal(3, new GoHomeGoal());
		this.goalSelector.addGoal(4, new MoveTowardsRestrictionGoal(this, 0.8));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7) {
			@Override
			public boolean canUse() {
				return !Mushling.this.isBedtime() && super.canUse();
			}
		});
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
	}

	private boolean isBedtime() {
		return this.hasHome() && this.level().isDarkOutside();
	}

	@Override
	public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData group) {
		this.setLook(this.random.nextInt(LOOKS.length));
		this.setJob(this.random.nextInt(JOBS.length));
		return super.finalizeSpawn(level, difficulty, reason, group);
	}

	/** Nummer der Textur: Beruf mal Hutfarbe. */
	@Override
	public int look() {
		return this.job() * LOOKS.length + this.entityData.get(LOOK);
	}

	public int job() {
		return this.entityData.get(JOB);
	}

	public void setJob(int job) {
		this.entityData.set(JOB, Math.clamp(job, 0, JOBS.length - 1));
	}

	@Override
	protected Component getTypeName() {
		return Component.translatable("entity.lostchapters.mushling." + JOBS[this.job()]);
	}

	public void setLook(int look) {
		this.entityData.set(LOOK, Math.clamp(look, 0, LOOKS.length - 1));
	}

	public boolean isHiding() {
		return this.entityData.get(HIDING);
	}

	@Override
	public int phase() {
		return this.isHiding() ? 1 : 0;
	}

	@Override
	public float pose(float partialTicks) {
		return Mth.lerp(partialTicks, this.poseO, this.pose);
	}

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
		if (HIDING.equals(accessor)) this.refreshDimensions();
		super.onSyncedDataUpdated(accessor);
	}

	@Override
	protected EntityDimensions getDefaultDimensions(Pose pose) {
		EntityDimensions size = super.getDefaultDimensions(pose);
		return this.isHiding() ? size.scale(1.0F, 0.5F) : size;
	}

	private void hide(int ticks) {
		this.hideTicks = Math.max(this.hideTicks, ticks);
		if (this.isHiding()) return;
		this.entityData.set(HIDING, true);
		this.getNavigation().stop();
		this.stopTrading();
		this.playSound(ShroomMobs.MUSHLING_HIDE, 0.8F, 1.0F);
	}

	@Override
	public void tick() {
		super.tick();
		this.poseO = this.pose;
		this.pose = Math.clamp(this.pose + (this.isHiding() ? 0.25F : -0.12F), 0.0F, 1.0F);
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (!(this.level() instanceof ServerLevel level) || this.isNoAi()) return;
		if (this.tickCount % 10 == 0 && !level.getEntitiesOfClass(Monster.class, this.getBoundingBox().inflate(7.0, 3.0, 7.0),
			m -> m.isAlive() && !(m instanceof MorelLurker lurker && lurker.isBuried()) && this.hasLineOfSight(m)).isEmpty()) this.hide(60);
		if (this.hideTicks > 0 && --this.hideTicks == 0) this.entityData.set(HIDING, false);
		if (this.offers != null && !this.isTrading() && level.getGameTime() - this.lastRestock >= RESTOCK_TICKS) {
			this.offers.forEach(MerchantOffer::resetUses);
			this.lastRestock = level.getGameTime();
		}
	}

	/** Auf dem Heimweg schubsen sich Pilzlinge nicht, sonst klemmen zwei Mitbewohner nebeneinander vor der Tür fest. */
	@Override
	protected void doPush(Entity entity) {
		if (!(entity instanceof Mushling && this.isBedtime() && this.getNavigation().isInProgress())) super.doPush(entity);
	}

	/** Geduckt bewegt er sich nicht. */
	@Override
	protected boolean isImmobile() {
		return super.isImmobile() || this.isHiding();
	}

	/** Geduckt ist er für Monster nur ein Pilz. */
	@Override
	public boolean canBeSeenAsEnemy() {
		return !this.isHiding() && super.canBeSeenAsEnemy();
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		boolean hurt = super.hurtServer(level, source, this.isHiding() && source.getEntity() != null ? damage * 0.25F : damage);
		if (hurt && this.isAlive()) this.hide(100);
		return hurt;
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		if (!this.isAlive() || this.isTrading() || this.isBaby() || this.isHiding()) return super.mobInteract(player, hand);
		if (hand == InteractionHand.MAIN_HAND) player.awardStat(Stats.TALKED_TO_VILLAGER);
		if (!this.level().isClientSide()) {
			if (this.getOffers().isEmpty()) return InteractionResult.CONSUME;
			this.setTradingPlayer(player);
			this.openTradingScreen(player, this.getDisplayName(), 1);
		}
		return InteractionResult.SUCCESS_SERVER;
	}

	@Override
	protected void updateTrades(ServerLevel level) {
		this.lastRestock = level.getGameTime();
		for (String kind : new String[] {"buying", "selling"})
			this.addOffersFromTradeSet(level, this.getOffers(), ResourceKey.<TradeSet>create(Registries.TRADE_SET, Ids.of("mushling/" + JOBS[this.job()] + "_" + kind)));
	}

	@Override
	protected void rewardTradeXp(MerchantOffer offer) {
		if (offer.shouldRewardExp())
			this.level().addFreshEntity(new ExperienceOrb(this.level(), this.getX(), this.getY() + 0.5, this.getZ(), 3 + this.random.nextInt(4)));
	}

	@Override
	public boolean showProgressBar() {
		return false;
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		return null;
	}

	@Override
	public boolean removeWhenFarAway(double distSqr) {
		return false;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putInt("Look", this.entityData.get(LOOK));
		output.putInt("Job", this.job());
		output.putLong("LastRestock", this.lastRestock);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.setLook(input.getIntOr("Look", 0));
		// Bis 0.13 war der Beruf die Hutfarbe.
		this.setJob(input.getIntOr("Job", input.getIntOr("Look", 0)));
		this.lastRestock = input.getLongOr("LastRestock", 0L);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return this.isHiding() ? null : ShroomMobs.MUSHLING_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ShroomMobs.MUSHLING_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ShroomMobs.MUSHLING_DEATH;
	}

	@Override
	protected SoundEvent getTradeUpdatedSound(boolean validTrade) {
		return validTrade ? ShroomMobs.MUSHLING_YES : ShroomMobs.MUSHLING_NO;
	}

	@Override
	public SoundEvent getNotifyTradeSound() {
		return ShroomMobs.MUSHLING_YES;
	}

	/** Abends geht er in sein Pilzhaus und bleibt bis zum Morgen dort. */
	private class GoHomeGoal extends net.minecraft.world.entity.ai.goal.Goal {
		GoHomeGoal() {
			this.setFlags(java.util.EnumSet.of(Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			return Mushling.this.isBedtime() && !Mushling.this.getHomePosition().closerToCenterThan(Mushling.this.position(), 2.0);
		}

		@Override
		public boolean canContinueToUse() {
			return this.canUse() && !Mushling.this.getNavigation().isDone();
		}

		@Override
		public void start() {
			var home = Mushling.this.getHomePosition();
			Mushling.this.getNavigation().moveTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5, 0.9);
		}
	}
}
