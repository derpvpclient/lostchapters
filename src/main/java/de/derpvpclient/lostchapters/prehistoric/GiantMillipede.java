package de.derpvpclient.lostchapters.prehistoric;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.TallGrassBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;

/**
 * Riesentausendfüßer (Arthropleura): harmloser, drei Blöcke langer Laubfresser. Wo er entlangkriecht, düngt er den Boden:
 * Pflanzen in seiner Nähe wachsen wie mit Knochenmehl. Ein lebender Dünger für das Feld.
 */
public class GiantMillipede extends PrehistoricAnimal {
	public static final int MUNCH = 1;
	private int nextMeal = 200;

	public GiantMillipede(EntityType<? extends GiantMillipede> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 14.0).add(Attributes.MOVEMENT_SPEED, 0.17).add(Attributes.ARMOR, 6.0).add(Attributes.STEP_HEIGHT, 1.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new PanicGoal(this, 1.7));
		this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
		this.goalSelector.addGoal(3, new TemptGoal(this, 1.2, s -> s.is(PrehistoricSetup.PLANT_EATER_FOOD), false));
		this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0));
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(PrehistoricSetup.PLANT_EATER_FOOD);
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (this.action() == MUNCH) {
			this.getNavigation().stop();
			if (this.tickCount - this.actionStart > 40) {
				this.setAction(IDLE);
				this.fertilize(level);
			}
		} else if (--this.nextMeal <= 0 && !this.isBaby() && this.onGround()) {
			this.nextMeal = 400 + this.random.nextInt(400);
			if (level.getGameRules().get(GameRules.MOB_GRIEFING) && this.findPlant(level) != null) {
				this.setAction(MUNCH);
				this.playSound(SoundEvents.SNIFFER_EAT, 0.6F, 1.4F);
			}
		}
	}

	private void fertilize(ServerLevel level) {
		BlockPos plant = this.findPlant(level);
		// Knochenmehl-Partikel zeigen, was gewachsen ist.
		if (plant != null && BoneMealItem.growCrop(new ItemStack(net.minecraft.world.item.Items.BONE_MEAL), level, plant)) level.levelEvent(1505, plant, 15);
	}

	/** Nur Feldpflanzen, Setzlinge und Farne, damit nicht überall hohes Gras und Blumen sprießen. */
	private @org.jspecify.annotations.Nullable BlockPos findPlant(ServerLevel level) {
		for (BlockPos pos : BlockPos.randomBetweenClosed(this.random, 40, this.getBlockX() - 3, this.getBlockY() - 1, this.getBlockZ() - 3, this.getBlockX() + 3, this.getBlockY() + 1, this.getBlockZ() + 3)) {
			BlockState state = level.getBlockState(pos);
			Block block = state.getBlock();
			if (block instanceof CropBlock crop ? !crop.isMaxAge(state) : block instanceof SaplingBlock || block instanceof StemBlock || block instanceof TallGrassBlock) return pos.immutable();
		}
		return null;
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
		this.playSound(SoundEvents.SPIDER_STEP, 0.15F, 0.7F);
	}
}
