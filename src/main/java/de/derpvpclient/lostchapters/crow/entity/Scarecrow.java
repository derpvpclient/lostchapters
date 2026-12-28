package de.derpvpclient.lostchapters.crow.entity;

import de.derpvpclient.lostchapters.crow.CrowAdvancements;
import de.derpvpclient.lostchapters.crow.CrowItems;
import de.derpvpclient.lostchapters.crow.CrowSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Rotations;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Vogelscheuche: lässt sich anziehen wie ein Rüstungsständer. Mit Hut oder Hemd hält sie wilde Krähen vom Feld fern.
 * Nackt nehmen die Krähen sie nicht ernst und setzen sich auf ihre Arme.
 */
public class Scarecrow extends ArmorStand {
	/** So weit reicht der Schutz einer angezogenen Vogelscheuche. */
	public static final double REACH = 16;
	private static final int MAX_CROWS = 3;

	public Scarecrow(EntityType<? extends Scarecrow> type, Level level) {
		super(type, level);
		this.setShowArms(true);
		this.setRightArmPose(new Rotations(0.0F, 0.0F, 86.0F));
		this.setLeftArmPose(new Rotations(0.0F, 0.0F, -86.0F));
	}

	public boolean isDressed() {
		return this.hasItemInSlot(EquipmentSlot.HEAD) || this.hasItemInSlot(EquipmentSlot.CHEST);
	}

	/** Steht hier in der Nähe eine angezogene Vogelscheuche? */
	public static boolean guards(Level level, BlockPos pos) {
		return !level.getEntitiesOfClass(Scarecrow.class, new AABB(pos).inflate(REACH, 8, REACH), Scarecrow::isDressed).isEmpty();
	}

	@Override
	public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
		boolean before = this.isDressed();
		InteractionResult result = super.interact(player, hand, location);
		if (!before && this.isDressed() && player instanceof ServerPlayer p) {
			CrowAdvancements.award(p, "dress_up");
			this.getPassengers().forEach(e -> {
				if (e instanceof Crow crow && !crow.isTame()) crow.startle(this.position());
			});
		}
		return result;
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		if (this.isRemoved() || !level.getGameRules().get(GameRules.MOB_GRIEFING) && source.getEntity() instanceof Mob) return false;
		if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			this.kill(level, source);
			return false;
		}
		if (this.isInvulnerableTo(level, source) || this.isMarker()) return false;
		if (source.is(DamageTypeTags.IS_EXPLOSION)) {
			this.breakUp(level, source, false);
			return false;
		}
		// Stroh brennt.
		if (source.is(DamageTypeTags.IGNITES_ARMOR_STANDS) || source.is(DamageTypeTags.BURNS_ARMOR_STANDS)) {
			if (!this.isOnFire()) this.igniteForSeconds(5.0F);
			else if (this.getHealth() > 4.0F) this.setHealth(this.getHealth() - 4.0F);
			else this.breakUp(level, source, false);
			return false;
		}
		boolean always = source.is(DamageTypeTags.ALWAYS_KILLS_ARMOR_STANDS);
		if (!always && !source.is(DamageTypeTags.CAN_BREAK_ARMOR_STAND)) return false;
		if (source.getEntity() instanceof Player player && !player.getAbilities().mayBuild) return false;
		if (source.isCreativePlayer()) {
			this.particles(level);
			this.playSound(CrowSounds.SCARECROW_BREAK, 1.0F, 1.0F);
			this.kill(level, source);
			return true;
		}
		long time = level.getGameTime();
		if (time - this.lastHit > 5L && !always) {
			level.broadcastEntityEvent(this, (byte) 32);
			this.playSound(CrowSounds.SCARECROW_HIT, 0.5F, 1.0F);
			this.gameEvent(GameEvent.ENTITY_DAMAGE, source.getEntity());
			this.lastHit = time;
		} else {
			this.breakUp(level, source, true);
		}
		return true;
	}

	/** Beim zweiten Schlag fällt sie um und gibt alles her, was sie anhat. */
	private void breakUp(ServerLevel level, DamageSource source, boolean item) {
		this.particles(level);
		this.playSound(CrowSounds.SCARECROW_BREAK, 1.0F, 1.0F);
		if (item) {
			ItemStack self = new ItemStack(CrowItems.SCARECROW);
			self.set(DataComponents.CUSTOM_NAME, this.getCustomName());
			Block.popResource(level, this.blockPosition(), self);
		}
		for (EquipmentSlot slot : EquipmentSlot.VALUES) {
			ItemStack worn = this.equipment.set(slot, ItemStack.EMPTY);
			if (!worn.isEmpty()) Block.popResource(level, this.blockPosition().above(), worn);
		}
		this.kill(level, source);
	}

	private void particles(ServerLevel level) {
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.HAY_BLOCK.defaultBlockState()), this.getX(), this.getY(0.66), this.getZ(), 14, 0.2, 0.5, 0.2, 0.05);
	}

	@Override
	public void handleEntityEvent(@EntityEvent.Value byte id) {
		if (id != 32) super.handleEntityEvent(id);
		else if (this.level().isClientSide()) this.lastHit = this.level().getGameTime();
	}

	@Override
	public ItemStack getPickResult() {
		return new ItemStack(CrowItems.SCARECROW);
	}

	// ---------- Sitzplätze für Krähen ----------

	@Override
	protected boolean canAddPassenger(Entity passenger) {
		return passenger instanceof Crow && this.getPassengers().size() < MAX_CROWS;
	}

	/** Erst auf den rechten Arm, dann auf den linken und zuletzt auf den Kopf. */
	@Override
	protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scale) {
		double side = switch (this.getPassengers().indexOf(passenger)) {
			case 0 -> -0.62;
			case 1 -> 0.62;
			default -> 0;
		};
		return new Vec3(side, side == 0 ? this.hasItemInSlot(EquipmentSlot.HEAD) ? 2.2 : 1.96 : 1.5, 0).yRot(-this.getYRot() * (float) (Math.PI / 180));
	}
}
