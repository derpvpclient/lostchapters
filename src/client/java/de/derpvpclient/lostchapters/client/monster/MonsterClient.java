package de.derpvpclient.lostchapters.client.monster;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.monster.Monsters;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.CreeperRenderer;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.SkeletonRenderer;
import net.minecraft.client.renderer.entity.SpiderRenderer;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.spider.Spider;

/** Die Monster-Varianten nutzen die Vanilla-Modelle, nur mit eigener Textur. */
public final class MonsterClient {
	private MonsterClient() {}

	public static void init() {
		skeleton(Monsters.PEAT_SKELETON, "peat_skeleton");
		skeleton(Monsters.SALT_SKELETON, "salt_skeleton");
		creeper(Monsters.MARSH_GAS_CREEPER, "marsh_gas_creeper");
		creeper(Monsters.KELP_CREEPER, "kelp_creeper");
		spider(Monsters.RAFT_SPIDER, "raft_spider");
		spider(Monsters.CLIFF_SPIDER, "cliff_spider");
		Identifier zombie = tex("barnacle_zombie");
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, Monsters.BARNACLE_ZOMBIE, c -> new ZombieRenderer(c) {
			@Override
			public Identifier getTextureLocation(ZombieRenderState state) {
				return zombie;
			}
		});
	}

	private static Identifier tex(String name) {
		return Ids.of("textures/entity/" + name + ".png");
	}

	private static void skeleton(net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.monster.skeleton.Skeleton> type, String name) {
		Identifier t = tex(name);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, type, c -> new SkeletonRenderer(c) {
			@Override
			public Identifier getTextureLocation(SkeletonRenderState state) {
				return t;
			}
		});
	}

	private static void creeper(net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.monster.Creeper> type, String name) {
		Identifier t = tex(name);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, type, c -> new CreeperRenderer(c) {
			@Override
			public Identifier getTextureLocation(CreeperRenderState state) {
				return t;
			}
		});
	}

	private static void spider(net.minecraft.world.entity.EntityType<? extends Spider> type, String name) {
		Identifier t = tex(name);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, type, c -> new SpiderRenderer<Spider>(c) {
			@Override
			public Identifier getTextureLocation(LivingEntityRenderState state) {
				return t;
			}
		});
	}
}
