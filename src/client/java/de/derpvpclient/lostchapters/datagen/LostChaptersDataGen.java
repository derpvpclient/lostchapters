package de.derpvpclient.lostchapters.datagen;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

/** Erzeugt Modelle, Blockzustände, Beute, Rezepte, Tags und Sprachdateien: ./gradlew runDatagen */
public class LostChaptersDataGen implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator generator) {
		FabricDataGenerator.Pack pack = generator.createPack();
		pack.addProvider(ModelGen::new);
		pack.addProvider(BlockLootGen::new);
		pack.addProvider(RecipeGen::new);
		BlockTagGen blocks = pack.addProvider(BlockTagGen::new);
		pack.addProvider((out, reg) -> new ItemTagGen(out, reg, blocks));
		pack.addProvider(CoastModelGen::new);
		pack.addProvider(CoastLootGen::new);
		pack.addProvider(CoastRecipeGen::new);
		pack.addProvider(VolcanoModelGen::new);
		pack.addProvider(VolcanoLootGen::new);
		pack.addProvider(VolcanoRecipeGen::new);
		pack.addProvider(PrehistoricModelGen::new);
		pack.addProvider(PrehistoricLootGen::new);
		pack.addProvider(PrehistoricRecipeGen::new);
		pack.addProvider(StormModelGen::new);
		pack.addProvider(StormLootGen::new);
		pack.addProvider(StormRecipeGen::new);
		pack.addProvider(WeatherModelGen::new);
		pack.addProvider(WeatherLootGen::new);
		pack.addProvider(WeatherRecipeGen::new);
		pack.addProvider(DeadSeaModelGen::new);
		pack.addProvider(DeadSeaLootGen::new);
		pack.addProvider(DeadSeaRecipeGen::new);
		pack.addProvider(SilkWorldModelGen::new);
		pack.addProvider(SilkWorldLootGen::new);
		pack.addProvider(SilkWorldRecipeGen::new);
		pack.addProvider(SilkMobModelGen::new);
		pack.addProvider(SilkMobRecipeGen::new);
		pack.addProvider(CaravanModelGen::new);
		pack.addProvider(CaravanLootGen::new);
		pack.addProvider(CaravanRecipeGen::new);
		pack.addProvider(BeaverModelGen::new);
		pack.addProvider(BeaverLootGen::new);
		pack.addProvider(BeaverRecipeGen::new);
		pack.addProvider(CrowModelGen::new);
		pack.addProvider(CrowLootGen::new);
		pack.addProvider(CrowRecipeGen::new);
		pack.addProvider(RootModelGen::new);
		pack.addProvider(RootLootGen::new);
		pack.addProvider(RootRecipeGen::new);
		pack.addProvider(SpringModelGen::new);
		pack.addProvider(FjordModelGen::new);
		pack.addProvider(SpringLootGen::new);
		pack.addProvider(FjordLootGen::new);
		pack.addProvider(SpringRecipeGen::new);
		pack.addProvider(FjordRecipeGen::new);
		pack.addProvider(QueenModelGen::new);
		pack.addProvider(QueenRecipeGen::new);
		pack.addProvider(QueenLootGen::new);
		pack.addProvider(MarbleGen.Models::new);
		pack.addProvider(MarbleGen.Loot::new);
		pack.addProvider(MarbleGen.Recipes::new);
		pack.addProvider(LangGen.German::new);
		pack.addProvider(LangGen.Austrian::new);
		pack.addProvider(LangGen.Swiss::new);
		pack.addProvider(LangGen.English::new);
	}
}
