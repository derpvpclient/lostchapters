package de.derpvpclient.lostchapters.dungeon;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import net.minecraft.world.item.equipment.trim.TrimMaterials;
import net.minecraft.world.item.equipment.trim.TrimPatterns;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Der Gruftritter: ein gerüsteter Toter, der in der Rittergruft tief unter der Erde auf seinem Podest wacht.
 * Er schläft, bis jemand näher als zwölf Blöcke kommt oder ihn schlägt.
 * <ul>
 * <li>Schildwall: Er hebt den Schild und blockt alles von vorn. Von der Seite oder von hinten trifft man.</li>
 * <li>Ansturm (ab fünf Blöcken Abstand): Er scharrt eine Sekunde lang mit Rauch und Gebrüll und stürmt dann geradeaus.
 * Wer ausweicht, lässt ihn gegen eine Säule oder Wand krachen. Dann ist er drei Sekunden betäubt und ohne Schild.</li>
 * <li>Unter der Hälfte Leben ruft er zwei Gruftwachen und stürmt schneller.</li>
 * </ul>
 */
public class CryptKnight extends Skeleton {
	private final ServerBossEvent bossEvent = new ServerBossEvent(Mth.createInsecureUUID(this.random), this.getDisplayName(),
		BossEvent.BossBarColor.WHITE, BossEvent.BossBarOverlay.NOTCHED_10);
	private boolean dormant;
	private int phase;
	private int actionCooldown = 60;
	private int guardTicks;
	private int windupTicks;
	private int dashTicks;
	private int stunTicks;
	private Vec3 dashDir = Vec3.ZERO;
	private final Set<LivingEntity> dashHits = new HashSet<>();

	public CryptKnight(EntityType<? extends CryptKnight> type, Level level) {
		super(type, level);
		this.xpReward = 150;
		this.setPersistenceRequired();
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
			.add(Attributes.MAX_HEALTH, 240.0)
			.add(Attributes.ATTACK_DAMAGE, 7.0)
			.add(Attributes.MOVEMENT_SPEED, 0.27)
			.add(Attributes.KNOCKBACK_RESISTANCE, 0.8)
			.add(Attributes.FOLLOW_RANGE, 40.0)
			.add(Attributes.SCALE, 1.3);
	}

	/** Volle Eisenrüstung mit Kupfer-Zier, Ritterklinge und Schild. Nichts davon fällt beim Tod (Beute kommt aus der Beutetabelle). */
	@Override
	protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
		var materials = this.registryAccess().lookupOrThrow(Registries.TRIM_MATERIAL);
		var patterns = this.registryAccess().lookupOrThrow(Registries.TRIM_PATTERN);
		ArmorTrim trim = new ArmorTrim(materials.getOrThrow(TrimMaterials.COPPER), patterns.getOrThrow(TrimPatterns.SENTRY));
		var armor = new net.minecraft.world.item.Item[] {Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS};
		var slots = new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
		for (int i = 0; i < 4; i++) {
			ItemStack stack = new ItemStack(armor[i]);
			stack.set(DataComponents.TRIM, trim);
			this.setItemSlot(slots[i], stack);
		}
		this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Crypt.KNIGHT_BLADE));
		this.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
		for (EquipmentSlot slot : EquipmentSlot.values()) this.setDropChance(slot, 0.0F);
	}

	@Override
	public net.minecraft.world.entity.@Nullable SpawnGroupData finalizeSpawn(net.minecraft.world.level.ServerLevelAccessor level, DifficultyInstance difficulty,
		EntitySpawnReason reason, net.minecraft.world.entity.SpawnGroupData data) {
		data = super.finalizeSpawn(level, difficulty, reason, data);
		this.setCanPickUpLoot(false);
		return data;
	}

	/** In der Gruft schläft er; ein Spawn-Ei weckt ihn sofort. */
	public void setDormant(boolean dormant) {
		this.dormant = dormant;
		this.setNoAi(dormant);
	}

	public boolean isStunned() {
		return this.stunTicks > 0;
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (!(this.level() instanceof ServerLevel level)) return;
		if (this.dormant) {
			Player near = level.getNearestPlayer(this, 12.0);
			if (near != null && !near.isCreative() && !near.isSpectator() && this.hasLineOfSight(near)) this.wake(level, near);
			else if (this.tickCount % 40 == 0) level.sendParticles(ParticleTypes.SOUL, this.getX(), this.getEyeY(), this.getZ(), 1, 0.2, 0.2, 0.2, 0.01);
		}
	}

	private void wake(ServerLevel level, @Nullable LivingEntity by) {
		this.setDormant(false);
		this.playSound(SoundEvents.BELL_RESONATE, 2.0F, 0.6F);
		this.playSound(SoundEvents.ARMOR_EQUIP_NETHERITE.value(), 2.0F, 0.7F);
		level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, this.getX(), this.getY() + 1, this.getZ(), 30, 0.5, 1.0, 0.5, 0.02);
		for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(48))) this.bossEvent.addPlayer(p);
		if (by != null) this.setTarget(by);
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		if (this.dormant) this.wake(level, source.getEntity() instanceof LivingEntity l ? l : null);
		return super.hurtServer(level, source, this.stunTicks > 0 ? amount * 1.5F : amount);
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
		LivingEntity target = this.getTarget();

		if (this.stunTicks > 0) {
			this.stunTicks--;
			this.getNavigation().stop();
			if (this.tickCount % 5 == 0) level.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY() + this.getBbHeight() + 0.2, this.getZ(), 4, 0.3, 0.1, 0.3, 0.05);
			return;
		}
		if (this.dashTicks > 0) {
			this.dash(level);
			return;
		}
		if (this.windupTicks > 0) {
			this.getNavigation().stop();
			if (target != null) this.getLookControl().setLookAt(target, 30.0F, 30.0F);
			level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 0.1, this.getZ(), 2, 0.4, 0.0, 0.4, 0.01);
			if (--this.windupTicks == 0) {
				Vec3 to = target != null ? target.position().subtract(this.position()) : this.getLookAngle();
				this.dashDir = new Vec3(to.x, 0, to.z).normalize();
				this.dashTicks = 24;
				this.dashHits.clear();
				this.playSound(SoundEvents.RAVAGER_ROAR, 1.5F, 1.4F);
			}
			return;
		}
		if (this.guardTicks > 0 && --this.guardTicks == 0) this.stopUsingItem();

		if (this.phase == 0 && this.getHealth() < this.getMaxHealth() / 2) {
			this.phase = 1;
			this.bossEvent.setColor(BossEvent.BossBarColor.BLUE);
			this.playSound(SoundEvents.BELL_RESONATE, 3.0F, 0.5F);
			for (ServerPlayer p : this.bossEvent.getPlayers()) p.sendOverlayMessage(Component.translatable("lostchapters.crypt_knight.rage"));
			for (int i = 0; i < 2; i++) this.summonGuard(level, i);
		}

		if (target == null || !target.isAlive() || --this.actionCooldown > 0) return;
		this.actionCooldown = this.phase >= 1 ? 50 : 70;
		if (this.distanceTo(target) > 5.0F && this.hasLineOfSight(target)) {
			// Ansturm: erst ankündigen, dann geradeaus.
			this.stopUsingItem();
			this.guardTicks = 0;
			this.windupTicks = this.phase >= 1 ? 14 : 20;
			this.playSound(SoundEvents.RAVAGER_STEP, 2.0F, 0.6F);
			this.playSound(SoundEvents.ZOMBIE_ATTACK_IRON_DOOR, 1.0F, 0.6F);
		} else {
			this.startUsingItem(InteractionHand.OFF_HAND);
			this.guardTicks = 50;
			this.playSound(SoundEvents.ARMOR_EQUIP_IRON.value(), 1.5F, 0.8F);
		}
	}

	private void dash(ServerLevel level) {
		this.dashTicks--;
		double speed = this.phase >= 1 ? 0.95 : 0.8;
		this.setDeltaMovement(this.dashDir.x * speed, this.getDeltaMovement().y, this.dashDir.z * speed);
		this.setYRot((float) (Mth.atan2(this.dashDir.z, this.dashDir.x) * Mth.RAD_TO_DEG) - 90.0F);
		this.yBodyRot = this.getYRot();
		this.yHeadRot = this.getYRot();
		level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.1, this.getZ(), 1, 0.2, 0.0, 0.2, 0.0);
		for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.4), e -> e != this && e.isAlive() && !(e instanceof CryptKnight))) {
			if (!this.dashHits.add(e)) continue;
			e.hurtServer(level, this.damageSources().mobAttack(this), 12.0F);
			Crypt.push(e, this.dashDir, 1.4);
		}
		if (this.horizontalCollision && this.dashTicks < 22) {
			// Gegen Säule oder Wand gekracht: betäubt, Schild unten.
			this.dashTicks = 0;
			this.stunTicks = 60;
			this.stopUsingItem();
			this.setDeltaMovement(Vec3.ZERO);
			this.playSound(SoundEvents.ANVIL_LAND, 1.5F, 0.6F);
			level.sendParticles(ParticleTypes.EXPLOSION, this.getX() + this.dashDir.x, this.getY() + 1.2, this.getZ() + this.dashDir.z, 1, 0, 0, 0, 0);
		}
	}

	private void summonGuard(ServerLevel level, int i) {
		Skeleton guard = EntityTypes.SKELETON.create(level, EntitySpawnReason.MOB_SUMMONED);
		if (guard == null) return;
		double a = this.random.nextDouble() * Math.PI * 2 + i * Math.PI;
		guard.snapTo(this.getX() + Math.cos(a) * 3, this.getY(), this.getZ() + Math.sin(a) * 3, this.random.nextFloat() * 360.0F, 0.0F);
		guard.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.CHAINMAIL_HELMET));
		guard.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.STONE_SWORD));
		guard.reassessWeaponGoal();
		guard.setTarget(this.getTarget());
		level.addFreshEntity(guard);
		level.sendParticles(ParticleTypes.SOUL, guard.getX(), guard.getY() + 1, guard.getZ(), 20, 0.3, 0.6, 0.3, 0.02);
	}

	@Override
	public boolean doHurtTarget(ServerLevel level, Entity target) {
		return this.stunTicks <= 0 && super.doHurtTarget(level, target);
	}

	@Override
	public boolean causeFallDamage(double fallDistance, float damageModifier, DamageSource source) {
		return false;
	}

	@Override
	public boolean removeWhenFarAway(double distSqr) {
		return false;
	}

	@Override
	public void startSeenByPlayer(ServerPlayer player) {
		super.startSeenByPlayer(player);
		if (!this.dormant) this.bossEvent.addPlayer(player);
	}

	@Override
	public void stopSeenByPlayer(ServerPlayer player) {
		super.stopSeenByPlayer(player);
		this.bossEvent.removePlayer(player);
	}

	@Override
	public void setCustomName(@Nullable Component name) {
		super.setCustomName(name);
		this.bossEvent.setName(this.getDisplayName());
	}

	@Override
	public float getVoicePitch() {
		return 0.6F;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putBoolean("Dormant", this.dormant);
		output.putInt("Phase", this.phase);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.dormant = input.getBooleanOr("Dormant", false);
		this.phase = input.getIntOr("Phase", 0);
		if (this.phase >= 1) this.bossEvent.setColor(BossEvent.BossBarColor.BLUE);
		if (this.hasCustomName()) this.bossEvent.setName(this.getDisplayName());
	}
}
