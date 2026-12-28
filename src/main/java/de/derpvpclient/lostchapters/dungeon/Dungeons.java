package de.derpvpclient.lostchapters.dungeon;

import de.derpvpclient.lostchapters.Ids;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.gamerules.GameRules;

/** Dungeons und Artefakte: Artefakt-Slots am Spieler, die Artefakte selbst und der Dungeonschlüssel. */
public final class Dungeons {
	private Dungeons() {}

	public static final int SLOTS = 5;
	public static final List<Item> CREATIVE = new ArrayList<>();
	public static final List<ArtifactItem> ARTIFACTS = new ArrayList<>();

	// Werte bewusst klein: ein Artefakt hilft spürbar, ersetzt aber keine Rüstung, keinen Trank und keine Verzauberung.
	public static final ArtifactItem RING_OF_STRENGTH = artifact("ring_of_strength", Rarity.RARE, ArtifactItem.Kind.RING,
		mod(Attributes.ATTACK_DAMAGE, 1, Operation.ADD_VALUE));
	public static final ArtifactItem RING_OF_HASTE = artifact("ring_of_haste", Rarity.RARE, ArtifactItem.Kind.RING,
		mod(Attributes.MOVEMENT_SPEED, 0.08, Operation.ADD_MULTIPLIED_TOTAL));
	public static final ArtifactItem RING_OF_FORTUNE = artifact("ring_of_fortune", Rarity.RARE, ArtifactItem.Kind.RING,
		mod(Attributes.LUCK, 1, Operation.ADD_VALUE));
	public static final ArtifactItem RING_OF_THE_MINER = artifact("ring_of_the_miner", Rarity.UNCOMMON, ArtifactItem.Kind.RING,
		mod(Attributes.BLOCK_BREAK_SPEED, 0.1, Operation.ADD_MULTIPLIED_TOTAL));
	public static final ArtifactItem RING_OF_REACH = artifact("ring_of_reach", Rarity.UNCOMMON, ArtifactItem.Kind.RING,
		mod(Attributes.BLOCK_INTERACTION_RANGE, 1, Operation.ADD_VALUE));
	public static final ArtifactItem AMULET_OF_LIFE = artifact("amulet_of_life", Rarity.EPIC, ArtifactItem.Kind.AMULET,
		mod(Attributes.MAX_HEALTH, 2, Operation.ADD_VALUE));
	public static final ArtifactItem AMULET_OF_THE_DEEP = artifact("amulet_of_the_deep", Rarity.RARE, ArtifactItem.Kind.AMULET,
		mod(Attributes.OXYGEN_BONUS, 1, Operation.ADD_VALUE), mod(Attributes.WATER_MOVEMENT_EFFICIENCY, 0.2, Operation.ADD_VALUE));
	public static final ArtifactItem AMULET_OF_EMBERS = artifact("amulet_of_embers", Rarity.RARE, ArtifactItem.Kind.AMULET,
		mod(Attributes.BURNING_TIME, -0.5, Operation.ADD_MULTIPLIED_TOTAL));
	public static final ArtifactItem FENCERS_AMULET = artifact("fencers_amulet", Rarity.RARE, ArtifactItem.Kind.AMULET,
		mod(Attributes.ATTACK_SPEED, 0.08, Operation.ADD_MULTIPLIED_TOTAL));
	public static final ArtifactItem FEATHER_BELT = artifact("feather_belt", Rarity.RARE, ArtifactItem.Kind.BELT,
		mod(Attributes.FALL_DAMAGE_MULTIPLIER, -0.5, Operation.ADD_MULTIPLIED_TOTAL));
	public static final ArtifactItem GIANTS_BELT = artifact("giants_belt", Rarity.RARE, ArtifactItem.Kind.BELT,
		mod(Attributes.ARMOR, 2, Operation.ADD_VALUE), mod(Attributes.KNOCKBACK_RESISTANCE, 0.2, Operation.ADD_VALUE));
	public static final ArtifactItem CLIMBERS_BELT = artifact("climbers_belt", Rarity.UNCOMMON, ArtifactItem.Kind.BELT,
		mod(Attributes.STEP_HEIGHT, 0.5, Operation.ADD_VALUE));
	/** Heilt alle 8 Sekunden ein halbes Herz (siehe Tick unten). */
	public static final ArtifactItem TALISMAN_OF_HEALING = artifact("talisman_of_healing", Rarity.EPIC, ArtifactItem.Kind.CHARM);
	/** Doppelsprung: einmal pro Sprung in der Luft noch einmal springen (siehe DoubleJumpPayload). */
	public static final ArtifactItem TALISMAN_OF_CLOUDS = artifact("talisman_of_clouds", Rarity.EPIC, ArtifactItem.Kind.CHARM);
	public static final ArtifactItem TALISMAN_OF_SHADOWS = artifact("talisman_of_shadows", Rarity.UNCOMMON, ArtifactItem.Kind.CHARM,
		mod(Attributes.SNEAKING_SPEED, 0.2, Operation.ADD_VALUE));

	/** Trommelring des Donnergottes: wer aus mindestens drei Blöcken Höhe landet, schlägt eine Druckwelle (siehe Tick unten). */
	public static final ArtifactItem DRUM_RING = artifact("drum_ring", Rarity.EPIC, ArtifactItem.Kind.RING);

	/** Laugenring des Leviathans: löscht den Träger, sobald er nicht mehr im Feuer steht (siehe Tick unten). */
	public static final ArtifactItem BRINE_RING = artifact("brine_ring", Rarity.EPIC, ArtifactItem.Kind.RING);

	/** Mondbrosche der Königin der Nacht: im Dunkeln bemerken Monster den Träger erst aus der Nähe (siehe MoonBroochMixin). */
	public static final ArtifactItem MOON_BROOCH = artifact("moon_brooch", Rarity.EPIC, ArtifactItem.Kind.AMULET);

	/** Öffnet den Tresor ganz unten im Dungeon. Fällt aus den Prüfungsspawnern. */
	public static final Item DUNGEON_KEY = register("dungeon_key", Item::new, new Item.Properties().rarity(Rarity.UNCOMMON));

	/** Unendliches Essen: sättigt wie das Vorbild, wird nie verbraucht, danach 15 Sekunden Pause. Liegt sehr selten bei den Artefakten. */
	public static final Item ENDLESS_STEAK = register("endless_steak", EndlessFoodItem::new,
		new Item.Properties().rarity(Rarity.EPIC).food(net.minecraft.world.food.Foods.COOKED_BEEF).useCooldown(15.0F));
	public static final Item ENDLESS_GOLDEN_CARROT = register("endless_golden_carrot", EndlessFoodItem::new,
		new Item.Properties().rarity(Rarity.EPIC).food(net.minecraft.world.food.Foods.GOLDEN_CARROT).useCooldown(15.0F));

	/** Die fünf Artefakt-Slots jedes Spielers. Bleiben beim Tod erhalten, wenn keepInventory an ist; sonst fallen sie raus. */
	public static final AttachmentType<SimpleContainer> WORN = AttachmentRegistry.<SimpleContainer>builder()
		.persistent(ItemStack.OPTIONAL_CODEC.listOf().xmap(Dungeons::container, c -> List.copyOf(c.getItems())))
		.initializer(() -> new SimpleContainer(SLOTS))
		.copyOnDeath()
		.buildAndRegister(Ids.of("artifacts"));

	/** Was man an einem Spieler oder Boss sieht: getragene Artefakte, an alle Clients geschickt. Bei Bossen gespeichert. */
	public static final AttachmentType<List<ItemStack>> VISIBLE = AttachmentRegistry.<List<ItemStack>>builder()
		.persistent(ItemStack.OPTIONAL_CODEC.listOf())
		.syncWith(ItemStack.OPTIONAL_LIST_STREAM_CODEC, net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate.all())
		.buildAndRegister(Ids.of("visible_artifacts"));

	/** Ganz seltene Artefakte: nur Bosse tragen sie und lassen sie manchmal fallen. */
	public static final List<ArtifactItem> BOSS_ARTIFACTS = List.of(AMULET_OF_LIFE, TALISMAN_OF_HEALING, TALISMAN_OF_CLOUDS);

	public static final ResourceKey<net.minecraft.world.item.enchantment.Enchantment> VAMPIRISM = ResourceKey.create(Registries.ENCHANTMENT, Ids.of("vampirism"));

	/** Sprungtaste in der Luft gedrückt. Der Server prüft Talisman und ob der Doppelsprung noch frei ist. */
	public record DoubleJumpPayload() implements CustomPacketPayload {
		public static final Type<DoubleJumpPayload> TYPE = new Type<>(Ids.of("double_jump"));
		public static final StreamCodec<RegistryFriendlyByteBuf, DoubleJumpPayload> CODEC = StreamCodec.unit(new DoubleJumpPayload());

		@Override
		public Type<DoubleJumpPayload> type() {
			return TYPE;
		}
	}

	/** Wer seinen Doppelsprung schon verbraucht hat; wird bei Bodenkontakt wieder frei. */
	private static final java.util.Set<ServerPlayer> JUMPED = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

	public static SimpleContainer worn(net.minecraft.world.entity.player.Player player) {
		return player.getAttachedOrCreate(WORN);
	}

	public static void init() {
		Crypt.init();
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Ids.of("dungeons"), CreativeModeTab.builder(CreativeModeTab.Row.TOP, 2)
			.title(Component.translatable("itemGroup.lostchapters.dungeons"))
			.icon(() -> new ItemStack(AMULET_OF_LIFE))
			.displayItems((params, out) -> {
				// Sortiert wie im Artefakt-Fenster: Amulette, Ringe, Gürtel, Talismane; dann Schlüssel und die Feste-Verzauberungen.
				ARTIFACTS.stream().sorted(java.util.Comparator.comparing(a -> a.kind)).forEach(out::accept);
				out.accept(DUNGEON_KEY);
				out.accept(Crypt.KNIGHT_GREATSWORD);
				params.holders().lookupOrThrow(Registries.ENCHANTMENT).listElements()
					.filter(e -> e.key().identifier().getNamespace().equals(de.derpvpclient.lostchapters.LostChapters.MOD_ID))
					.forEach(e -> out.accept(net.minecraft.world.item.enchantment.EnchantmentHelper.createBook(
						new net.minecraft.world.item.enchantment.EnchantmentInstance(e, e.value().getMaxLevel()))));
			})
			.build());

		// Essen steht nur im Essens-Reiter.
		net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents.modifyOutputEvent(net.minecraft.world.item.CreativeModeTabs.FOOD_AND_DRINKS).register(out -> {
			out.accept(ENDLESS_STEAK);
			out.accept(ENDLESS_GOLDEN_CARROT);
		});

		PayloadTypeRegistry.serverboundPlay().register(DoubleJumpPayload.TYPE, DoubleJumpPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(DoubleJumpPayload.TYPE, (payload, context) -> {
			ServerPlayer p = context.player();
			if (p.onGround() || p.isInWater() || p.onClimbable() || p.getAbilities().flying || !wears(p, TALISMAN_OF_CLOUDS) || !JUMPED.add(p)) return;
			var v = p.getDeltaMovement();
			p.setDeltaMovement(v.x, 0.42, v.z);
			p.resetFallDistance();
			p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(p));
			p.level().sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD, p.getX(), p.getY(), p.getZ(), 8, 0.3, 0.05, 0.3, 0.02);
		});

		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				drumLanding(player);
				brineRing(player);
			}
			JUMPED.removeIf(p -> p.onGround() || p.isInWater() || p.onClimbable());
			// Jede Sekunde: getragene Artefakte wirken, abgelegte hören auf.
			if (server.getTickCount() % 20 != 0) return;
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				List<ItemStack> shown = worn(player).getItems().stream().map(ItemStack::copy).toList();
				List<ItemStack> before = player.getAttached(VISIBLE);
				if (before == null || !ItemStack.listMatches(before, shown)) player.setAttached(VISIBLE, shown);
				for (ArtifactItem artifact : ARTIFACTS) artifact.apply(player, player.isAlive() && wears(player, artifact));
				if (server.getTickCount() % 160 == 0 && player.isAlive() && wears(player, TALISMAN_OF_HEALING)) player.heal(1);
			}
		});

		// Bosse tragen ein ganz seltenes Artefakt sichtbar am Körper und lassen es in jedem zweiten Kampf fallen.
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
			if (isBoss(entity) && !entity.hasAttached(VISIBLE)) {
				entity.setAttached(VISIBLE, List.of(new ItemStack(BOSS_ARTIFACTS.get(level.getRandom().nextInt(BOSS_ARTIFACTS.size())))));
			}
		});
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			if (isBoss(entity) && entity.level() instanceof ServerLevel level && level.getRandom().nextBoolean()) {
				for (ItemStack stack : entity.getAttachedOrElse(VISIBLE, List.<ItemStack>of())) entity.spawnAtLocation(level, stack.copy());
			}
		});

		// Vampirismus: wer mit der Waffe direkt trifft, heilt sich um 10 % des Schadens je Stufe.
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, base, taken, blocked) -> {
			if (taken <= 0 || !source.isDirect() || !(source.getEntity() instanceof net.minecraft.world.entity.LivingEntity attacker)) return;
			var vampirism = entity.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(VAMPIRISM);
			if (vampirism.isEmpty()) return;
			int level = net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(vampirism.get(), attacker.getMainHandItem());
			if (level > 0) attacker.heal(taken * 0.1F * level);
		});

		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			if (!(entity instanceof ServerPlayer player) || !(player.level() instanceof ServerLevel level)) return;
			if (level.getGameRules().get(GameRules.KEEP_INVENTORY)) return;
			SimpleContainer worn = worn(player);
			Containers.dropContents(level, player, worn);
			worn.clearContent();
		});
	}

	/** Fallhöhe im letzten Tick, für den Trommelring. */
	private static final java.util.Map<ServerPlayer, Double> FALLING = new java.util.WeakHashMap<>();

	private static void drumLanding(ServerPlayer player) {
		double before = FALLING.getOrDefault(player, 0.0);
		FALLING.put(player, player.fallDistance);
		if (before < 3 || player.fallDistance > 0 || !player.onGround() || !player.isAlive() || player.isSpectator() || !wears(player, DRUM_RING)) return;
		ServerLevel level = player.level();
		float radius = (float) Math.min(8, 4 + before * 0.25);
		de.derpvpclient.lostchapters.storm.entity.StormEffect.ring(level, player.position(), radius, 0, null);
		level.playSound(null, player.blockPosition(), de.derpvpclient.lostchapters.storm.StormSounds.DRUMS[0], net.minecraft.sounds.SoundSource.PLAYERS, 1.2F, 1.1F);
		for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, player.getBoundingBox().inflate(radius, 2, radius),
			e -> e instanceof net.minecraft.world.entity.monster.Enemy && e.distanceToSqr(player) < radius * radius)) {
			var out = new net.minecraft.world.phys.Vec3(e.getX() - player.getX(), 0, e.getZ() - player.getZ()).normalize().scale(1.3 * (1 - e.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE)));
			e.setDeltaMovement(out.x, 0.45, out.z);
			e.needsSync = true;
		}
	}

	private static void brineRing(ServerPlayer player) {
		if (!player.isOnFire() || player.isInLava() || !wears(player, BRINE_RING)) return;
		if (player.level().getBlockStates(player.getBoundingBox().deflate(1.0E-4)).anyMatch(s -> s.is(net.minecraft.tags.BlockTags.FIRE) || s.is(net.minecraft.tags.BlockTags.CAMPFIRES))) return;
		player.clearFire();
		player.level().playSound(null, player.blockPosition(), net.minecraft.sounds.SoundEvents.GENERIC_EXTINGUISH_FIRE, net.minecraft.sounds.SoundSource.PLAYERS, 0.5F, 1.3F);
		player.level().sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD, player.getX(), player.getY() + 0.8, player.getZ(), 8, 0.25, 0.5, 0.25, 0.02);
	}

	private static boolean isBoss(net.minecraft.world.entity.Entity e) {
		return e instanceof de.derpvpclient.lostchapters.entity.BogWarden || e instanceof de.derpvpclient.lostchapters.coast.entity.StormWarden
			|| e instanceof CryptKnight;
	}

	public static boolean wears(ServerPlayer player, ArtifactItem artifact) {
		return worn(player).hasAnyMatching(s -> s.is(artifact));
	}

	static SimpleContainer container(List<ItemStack> stacks) {
		SimpleContainer c = new SimpleContainer(SLOTS);
		for (int i = 0; i < Math.min(SLOTS, stacks.size()); i++) c.setItem(i, stacks.get(i));
		return c;
	}

	private static ArtifactItem.Mod mod(Holder<Attribute> attribute, double amount, Operation op) {
		return new ArtifactItem.Mod(attribute, amount, op);
	}

	private static ArtifactItem artifact(String name, Rarity rarity, ArtifactItem.Kind kind, ArtifactItem.Mod... mods) {
		ArtifactItem item = (ArtifactItem) register(name, p -> new ArtifactItem(p, kind, mods), new Item.Properties().rarity(rarity));
		ARTIFACTS.add(item);
		return item;
	}

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties props) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Ids.of(name));
		Item item = Registry.register(BuiltInRegistries.ITEM, key, factory.apply(props.setId(key)));
		CREATIVE.add(item);
		return item;
	}
}
