package de.derpvpclient.lostchapters.monster;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Floßspinne: läuft über das Wasser der Moortümpel, wie ihr echtes Vorbild (gleicher Trick wie der Schreiter auf Lava).
 * Ihr Biss spinnt ein: man ist kurz langsamer und kann kaum springen.
 * Ihr Biss spinnt ein: man ist kurz langsamer und kann kaum springen. */
public class RaftSpider extends Spider {
	private static final VoxelShape SURFACE = Block.column(16.0, 0.0, 14.0);

	public RaftSpider(EntityType<? extends RaftSpider> type, Level level) {
		super(type, level);
	}

	@Override
	public boolean canStandOnFluid(FluidState fluid) {
		return fluid.is(FluidTags.WATER);
	}

	@Override
	public VoxelShape getLiquidCollisionShape() {
		return SURFACE;
	}

	@Override
	public boolean doHurtTarget(ServerLevel level, Entity target) {
		boolean hit = super.doHurtTarget(level, target);
		if (hit && target instanceof LivingEntity living) living.addEffect(new MobEffectInstance(Monsters.WEBBED, 80), this);
		return hit;
	}

	@Override
	public void tick() {
		super.tick();
		// Unter Wasser geraten (z. B. hineingestoßen): wieder nach oben treiben.
		if (this.isEyeInFluid(FluidTags.WATER)) this.setDeltaMovement(this.getDeltaMovement().scale(0.5).add(0.0, 0.08, 0.0));
	}
}
