package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.monster.Monsters.*;

import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider.TranslationBuilder;
import net.minecraft.world.entity.EntityType;

/** Namen der Monster-Varianten und ihrer Errungenschaften. Wird aus LangGen (Deutsch und Englisch) aufgerufen. */
public final class MonsterLang {
	private MonsterLang() {}

	public static void german(TranslationBuilder t) {
		mob(t, PEAT_SKELETON, "Torfskelett", "Torfskelett-Spawn-Ei");
		mob(t, MARSH_GAS_CREEPER, "Sumpfgaskriecher", "Sumpfgaskriecher-Spawn-Ei");
		mob(t, RAFT_SPIDER, "Floßspinne", "Floßspinnen-Spawn-Ei");
		mob(t, BARNACLE_ZOMBIE, "Seepockenleiche", "Seepockenleichen-Spawn-Ei");
		mob(t, SALT_SKELETON, "Salzskelett", "Salzskelett-Spawn-Ei");
		mob(t, KELP_CREEPER, "Tangkriecher", "Tangkriecher-Spawn-Ei");
		mob(t, CLIFF_SPIDER, "Kreidespinne", "Kreidespinnen-Spawn-Ei");
		t.add(WEBBED.value(), "Eingesponnen");
		adv(t, "bog_vermin", "Moorgesindel", "Besiege Moorleiche, Torfskelett, Sumpfgaskriecher und Floßspinne");
		adv(t, "coast_guard", "Küstenwache", "Besiege Seepockenleiche, Salzskelett, Tangkriecher und Kreidespinne");
		adv(t, "monster_hunter", "Schrecken der Schrecken", "Besiege jedes Monster aus Moor und Küste, auch den Laternenmann");
	}

	public static void english(TranslationBuilder t) {
		mob(t, PEAT_SKELETON, "Peat Skeleton", "Peat Skeleton Spawn Egg");
		mob(t, MARSH_GAS_CREEPER, "Marsh Gas Creeper", "Marsh Gas Creeper Spawn Egg");
		mob(t, RAFT_SPIDER, "Raft Spider", "Raft Spider Spawn Egg");
		mob(t, BARNACLE_ZOMBIE, "Barnacle Zombie", "Barnacle Zombie Spawn Egg");
		mob(t, SALT_SKELETON, "Salt Skeleton", "Salt Skeleton Spawn Egg");
		mob(t, KELP_CREEPER, "Kelp Creeper", "Kelp Creeper Spawn Egg");
		mob(t, CLIFF_SPIDER, "Chalk Spider", "Chalk Spider Spawn Egg");
		t.add(WEBBED.value(), "Webbed");
		adv(t, "bog_vermin", "Bog Vermin", "Defeat a Bog Body, Peat Skeleton, Marsh Gas Creeper and Raft Spider");
		adv(t, "coast_guard", "Coast Guard", "Defeat a Barnacle Zombie, Salt Skeleton, Kelp Creeper and Chalk Spider");
		adv(t, "monster_hunter", "Terror of Terrors", "Defeat every monster of the bog and the coast, the Lantern Man included");
	}

	private static void mob(TranslationBuilder t, EntityType<?> type, String name, String egg) {
		t.add(type, name);
		t.add("item." + type.getDescriptionId().substring("entity.".length()) + "_spawn_egg", egg);
	}

	private static void adv(TranslationBuilder t, String key, String title, String desc) {
		t.add("advancements.lostchapters." + key + ".title", title);
		t.add("advancements.lostchapters." + key + ".description", desc);
	}
}
