package de.derpvpclient.lostchapters.datagen;

import de.derpvpclient.lostchapters.roots.RootBlocks;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider.TranslationBuilder;

/** Texte des Wurzelhöhlen-Updates: je Zeile Schlüssel, Deutsch, Englisch. Wird aus LangGen aufgerufen. */
public final class RootLang {
	private RootLang() {}

	private static final String[][] TEXTS = {
		{"itemGroup.lostchapters.roots", "Lost Chapters: Wurzelhöhlen", "Lost Chapters: Root Caves"},
		{"biome.lostchapters.root_caves", "Wurzelhöhlen", "Root Caves"},
		{"block.lostchapters.rootwood_shelf", "Wurzelholzregal", "Rootwood Shelf"},
		{"block.lostchapters.glowing_root", "Leuchtende Wurzel", "Glowing Root"},
		{"block.lostchapters.humus", "Humus", "Humus"},
		{"block.lostchapters.root_strand", "Wurzelstrang", "Root Strand"},
		{"block.lostchapters.glow_tuber", "Leuchtknolle", "Glow Tuber"},
		{"block.lostchapters.molehill", "Maulwurfshügel", "Molehill"},
		{"block.lostchapters.ember_beetle_jar", "Glutkäferglas", "Ember Beetle Jar"},
		{"item.lostchapters.grub", "Engerling", "Grub"},
		{"item.lostchapters.cooked_grub", "Gebratener Engerling", "Cooked Grub"},
		{"item.lostchapters.raw_mole", "Rohes Maulwurffleisch", "Raw Mole"},
		{"item.lostchapters.cooked_mole", "Gebratenes Maulwurffleisch", "Cooked Mole"},
		{"item.lostchapters.mole_spawn_egg", "Maulwurf-Spawn-Ei", "Mole Spawn Egg"},
		{"item.lostchapters.ember_beetle_spawn_egg", "Glutkäfer-Spawn-Ei", "Ember Beetle Spawn Egg"},
		{"item.lostchapters.root_spider_spawn_egg", "Wurzelspinnen-Spawn-Ei", "Root Spider Spawn Egg"},
		{"entity.lostchapters.mole", "Maulwurf", "Mole"},
		{"entity.lostchapters.ember_beetle", "Glutkäfer", "Ember Beetle"},
		{"entity.lostchapters.root_spider", "Wurzelspinne", "Root Spider"},
		{"subtitles.lostchapters.entity.mole.ambient", "Maulwurf fiept", "Mole squeaks"},
		{"subtitles.lostchapters.entity.mole.hurt", "Maulwurf nimmt Schaden", "Mole hurts"},
		{"subtitles.lostchapters.entity.mole.death", "Maulwurf stirbt", "Mole dies"},
		{"subtitles.lostchapters.entity.mole.eat", "Maulwurf frisst", "Mole eats"},
		{"subtitles.lostchapters.entity.mole.sniff", "Maulwurf schnuppert", "Mole sniffs"},
		{"subtitles.lostchapters.entity.mole.dig", "Maulwurf gräbt", "Mole digs"},
		{"subtitles.lostchapters.entity.mole.find", "Maulwurf hat etwas gefunden", "Mole finds something"},
		{"subtitles.lostchapters.entity.ember_beetle.ambient", "Glutkäfer brummt", "Ember Beetle buzzes"},
		{"subtitles.lostchapters.entity.ember_beetle.hurt", "Glutkäfer nimmt Schaden", "Ember Beetle hurts"},
		{"subtitles.lostchapters.entity.ember_beetle.death", "Glutkäfer stirbt", "Ember Beetle dies"},
		{"subtitles.lostchapters.entity.ember_beetle.catch", "Glutkäfer gefangen", "Ember Beetle caught"},
		{"subtitles.lostchapters.entity.root_spider.ambient", "Wurzelspinne zischt", "Root Spider hisses"},
		{"subtitles.lostchapters.entity.root_spider.warn", "Wurzeln knarren", "Roots creak"},
		{"subtitles.lostchapters.entity.root_spider.drop", "Wurzelspinne lässt sich fallen", "Root Spider drops"},
		{"subtitles.lostchapters.entity.root_spider.stuck", "Wurzelspinne steckt fest", "Root Spider gets stuck"},
		{"subtitles.lostchapters.entity.root_spider.hurt", "Wurzelspinne nimmt Schaden", "Root Spider hurts"},
		{"subtitles.lostchapters.entity.root_spider.death", "Wurzelspinne stirbt", "Root Spider dies"},
		{"advancements.lostchapters.roots.root.title", "Zurück zu den Wurzeln", "Back to the Roots"},
		{"advancements.lostchapters.roots.root.description", "Finde die Wurzelhöhlen", "Find the Root Caves"},
		{"advancements.lostchapters.roots.feed_mole.title", "Der Wurm muss dem Maulwurf schmecken", "Grub's Up"},
		{"advancements.lostchapters.roots.feed_mole.description", "Füttere einen Maulwurf mit einem Engerling", "Feed a mole a grub"},
		{"advancements.lostchapters.roots.mole_ore.title", "Blindes Vertrauen", "Blind Trust"},
		{"advancements.lostchapters.roots.mole_ore.description", "Lass dich von einem Maulwurf zu Erz führen", "Let a mole lead you to ore"},
		{"advancements.lostchapters.roots.mole_gift.title", "Bodenschatz", "Down to Earth"},
		{"advancements.lostchapters.roots.mole_gift.description", "Nimm ein Fundstück von einem Maulwurf an", "Receive a find from a mole"},
		{"advancements.lostchapters.roots.beetle_jar.title", "Glut im Glas", "Bottled Glow"},
		{"advancements.lostchapters.roots.beetle_jar.description", "Fange einen Glutkäfer mit einer Glasflasche", "Catch an Ember Beetle in a glass bottle"},
		{"advancements.lostchapters.roots.spider_stuck.title", "Reingefallen!", "Know When to Drop It"},
		{"advancements.lostchapters.roots.spider_stuck.description", "Weiche einer Wurzelspinne aus und besiege sie, solange sie feststeckt", "Dodge a Root Spider and defeat it while it is stuck"},
	};

	public static void german(TranslationBuilder t) {
		for (String[] s : TEXTS) t.add(s[0], s[1]);
		VolcanoLang.wood(t, RootBlocks.ROOT, true, "Wurzelholz", "Wurzelholzstamm", "Wurzelholz");
	}

	public static void english(TranslationBuilder t) {
		for (String[] s : TEXTS) t.add(s[0], s[2]);
		VolcanoLang.wood(t, RootBlocks.ROOT, false, "Rootwood", "Rootwood Log", "Rootwood");
	}
}
