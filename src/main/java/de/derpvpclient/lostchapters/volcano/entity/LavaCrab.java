package de.derpvpclient.lostchapters.volcano.entity;

import de.derpvpclient.lostchapters.coast.entity.HermitCrab;
import de.derpvpclient.lostchapters.volcano.VolcanoEntities;
import de.derpvpclient.lostchapters.volcano.VolcanoTags;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathType;
import org.jspecify.annotations.Nullable;

/**
 * Lavakrebs: Krebs mit glühendem Basaltpanzer. Feuerfest, läuft über Lava und versteckt sich wie der Einsiedlerkrebs, wenn man ihn trifft.
 */
public class LavaCrab extends HermitCrab {
	public LavaCrab(EntityType<? extends LavaCrab> type, Level level) {
		super(type, level);
		this.setPathfindingMalus(PathType.LAVA, 0.0F);
		this.setPathfindingMalus(PathType.FIRE_IN_NEIGHBOR, 0.0F);
		this.setPathfindingMalus(PathType.FIRE, 0.0F);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
		this.goalSelector.addGoal(3, new TemptGoal(this, 1.0, s -> s.is(VolcanoTags.LAVA_CRAB_FOOD), false));
		this.goalSelector.addGoal(5, new RandomStrollGoal(this, 1.0));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 4.0F));
	}

	@Override
	public boolean canStandOnFluid(FluidState fluid) {
		return fluid.is(net.minecraft.tags.FluidTags.LAVA);
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.level().isClientSide() && this.random.nextInt(12) == 0)
			this.level().addParticle(ParticleTypes.SMALL_FLAME, this.getRandomX(0.4), this.getY() + 0.4, this.getRandomZ(0.4), 0.0, 0.01, 0.0);
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(VolcanoTags.LAVA_CRAB_FOOD);
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		return VolcanoEntities.LAVA_CRAB.create(level, EntitySpawnReason.BREEDING);
	}
}
