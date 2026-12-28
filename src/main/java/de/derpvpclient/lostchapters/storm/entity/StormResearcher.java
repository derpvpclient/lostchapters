package de.derpvpclient.lostchapters.storm.entity;

import de.derpvpclient.lostchapters.Ids;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.InteractGoal;
import net.minecraft.world.entity.ai.goal.LookAtTradingPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.TradeWithPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.level.Level;

/** Sturmforscher: wohnt in der Wetterhütte und kauft und verkauft alles rund ums Gewitter. Angebote: data/lostchapters/trade_set/storm_researcher. */
public class StormResearcher extends WanderingTrader {
	private static final ResourceKey<TradeSet> TRADES = ResourceKey.create(Registries.TRADE_SET, Ids.of("storm_researcher"));

	public StormResearcher(EntityType<? extends StormResearcher> type, Level level) {
		super(type, level);
		this.setPersistenceRequired();
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new TradeWithPlayerGoal(this));
		this.goalSelector.addGoal(1, new PanicGoal(this, 0.5));
		this.goalSelector.addGoal(1, new LookAtTradingPlayerGoal(this));
		this.goalSelector.addGoal(4, new MoveTowardsRestrictionGoal(this, 0.4));
		this.goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 0.3));
		this.goalSelector.addGoal(9, new InteractGoal(this, Player.class, 4.0F, 1.0F));
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		// Bleibt bei seiner Hütte.
		if (!this.hasHome()) this.setHomeTo(this.blockPosition(), 7);
	}

	@Override
	protected void updateTrades(ServerLevel level) {
		this.addOffersFromTradeSet(level, this.getOffers(), TRADES);
	}

	/** Ihn hat der Blitz schon oft getroffen. */
	@Override
	public void thunderHit(ServerLevel level, LightningBolt bolt) {
	}
}
