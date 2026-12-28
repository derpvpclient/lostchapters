package de.derpvpclient.lostchapters;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LostChapters implements ModInitializer {
	public static final String MOD_ID = "lostchapters";
	public static final Logger LOG = LoggerFactory.getLogger("Lost Chapters");

	@Override
	public void onInitialize() {
		ModBlocks.init();
		ModEntities.init();
		ModItems.init();
		ModSetup.init();
		de.derpvpclient.lostchapters.coast.CoastSetup.init();
		de.derpvpclient.lostchapters.volcano.VolcanoSetup.init();
		de.derpvpclient.lostchapters.shroom.ShroomSetup.init();
		de.derpvpclient.lostchapters.sea.SeaSetup.init();
		de.derpvpclient.lostchapters.prehistoric.PrehistoricSetup.init();
		de.derpvpclient.lostchapters.dungeon.Dungeons.init();
		de.derpvpclient.lostchapters.monster.Monsters.init();
		de.derpvpclient.lostchapters.beta.BetaSetup.init();
		de.derpvpclient.lostchapters.storm.StormSetup.init();
		de.derpvpclient.lostchapters.meteor.Meteors.init();
		de.derpvpclient.lostchapters.weather.WeatherSetup.init();
		de.derpvpclient.lostchapters.deadsea.DeadSeaSetup.init();
		de.derpvpclient.lostchapters.silkwood.SilkwoodSetup.init();
		de.derpvpclient.lostchapters.marble.Marble.init();
		de.derpvpclient.lostchapters.caravan.CaravanSetup.init();
		de.derpvpclient.lostchapters.beaver.BeaverSetup.init();
		de.derpvpclient.lostchapters.crow.CrowSetup.init();
		de.derpvpclient.lostchapters.roots.RootSetup.init();
		de.derpvpclient.lostchapters.springs.SpringSetup.init();
		de.derpvpclient.lostchapters.fjord.FjordSetup.init();
		LOG.info("Lost Chapters geladen");
	}
}
