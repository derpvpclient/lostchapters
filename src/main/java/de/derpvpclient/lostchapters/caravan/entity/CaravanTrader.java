package de.derpvpclient.lostchapters.caravan.entity;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.caravan.world.CaravanRoutes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.InteractGoal;
import net.minecraft.world.entity.ai.goal.LookAtTradingPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.TradeWithPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Karawanenhändler: reist auf dem Lastriesen mit oder wohnt im Basar der freigelegten Stadt. Was er anbietet, hängt von der letzten Station ab. */
public class CaravanTrader extends WanderingTrader {
	private static final EntityDataAccessor<Integer> GOODS = SynchedEntityData.defineId(CaravanTrader.class, EntityDataSerializers.INT);
	/** Gehört zu einer Karawane und verschwindet mit ihr. */
	private boolean travelling;

	public CaravanTrader(EntityType<? extends CaravanTrader> type, Level level) {
		super(type, level);
		this.setPersistenceRequired();
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		super.defineSynchedData(data);
		data.define(GOODS, 0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new TradeWithPlayerGoal(this));
		this.goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Zombie.class, 8.0F, 0.5, 0.5));
		this.goalSelector.addGoal(1, new PanicGoal(this, 0.5));
		this.goalSelector.addGoal(1, new LookAtTradingPlayerGoal(this));
		this.goalSelector.addGoal(4, new MoveTowardsRestrictionGoal(this, 0.4));
		this.goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 0.3));
		this.goalSelector.addGoal(9, new InteractGoal(this, Player.class, 4.0F, 1.0F));
	}

	public int goods() {
		return this.entityData.get(GOODS);
	}

	/** Neue Station, neue Waren. */
	public void setGoods(int goods) {
		goods = Math.floorMod(goods, 4);
		if (goods == this.goods() && this.offers != null) return;
		this.entityData.set(GOODS, goods);
		this.offers = null;
	}

	/** Sesshaft im Basar. */
	public void settle(BlockPos home, int goods) {
		this.setGoods(goods);
		this.setHomeTo(home, 5);
	}

	void travel(int goods) {
		this.travelling = true;
		this.setGoods(goods);
	}

	@Override
	protected void updateTrades(ServerLevel level) {
		this.addOffersFromTradeSet(level, this.getOffers(), ResourceKey.<TradeSet>create(Registries.TRADE_SET, Ids.of("caravan_goods_" + this.goods())));
		this.addOffersFromTradeSet(level, this.getOffers(), ResourceKey.<TradeSet>create(Registries.TRADE_SET, Ids.of("caravan_common")));
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		if (this.level() instanceof ServerLevel level && this.isAlive() && !this.isTrading()) {
			CaravanRoutes routes = CaravanRoutes.of(level);
			if (routes.isAngryAt(player)) {
				this.setUnhappy(player);
				return InteractionResult.SUCCESS_SERVER;
			}
			boolean thanks = routes.isGratefulTo(player);
			for (MerchantOffer o : this.getOffers()) {
				o.resetSpecialPriceDiff();
				if (thanks) o.addToSpecialPriceDiff(-Math.max(1, o.getBaseCostA().getCount() * 3 / 10));
			}
		}
		return super.mobInteract(player, hand);
	}

	private void setUnhappy(Player player) {
		this.makeSound(this.getTradeUpdatedSound(false));
		player.sendOverlayMessage(Component.translatable("entity.lostchapters.caravan_trader.angry"));
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		if (source.getEntity() instanceof Player p && !p.isCreative()) CaravanRoutes.of(level).offend(p);
		return super.hurtServer(level, source, amount);
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (!this.hasHome() && !this.isPassenger()) this.setHomeTo(this.blockPosition(), 7);
	}

	@Override
	public boolean shouldBeSaved() {
		return !this.travelling && super.shouldBeSaved();
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putInt("Goods", this.goods());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.entityData.set(GOODS, Math.floorMod(input.getIntOr("Goods", 0), 4));
	}
}
