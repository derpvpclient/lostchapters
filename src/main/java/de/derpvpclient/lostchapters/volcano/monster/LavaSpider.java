package de.derpvpclient.lostchapters.volcano.monster;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Lavaspinne: feuerfest, läuft über Lava wie die Floßspinne über Wasser, ihr Biss setzt in Brand. */
public class LavaSpider extends Spider {
	private static final VoxelShape SURFACE = Block.column(16.0, 0.0, 14.0);

	public LavaSpider(EntityType<? extends LavaSpider> type, Level level) {
		super(type, level);
		this.setPathfindingMalus(PathType.LAVA, 0.0F);
		this.setPathfindingMalus(PathType.FIRE, 0.0F);
	}

	@Override
	public boolean canStandOnFluid(FluidState fluid) {
		return fluid.is(FluidTags.LAVA);
	}

	@Override
	public VoxelShape getLiquidCollisionShape() {
		return SURFACE;
	}

	@Override
	public boolean doHurtTarget(ServerLevel level, Entity target) {
		boolean hit = super.doHurtTarget(level, target);
		if (hit) target.igniteForSeconds(3.0F);
		return hit;
	}
}
