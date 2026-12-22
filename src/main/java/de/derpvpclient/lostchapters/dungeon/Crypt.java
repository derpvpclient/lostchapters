package de.derpvpclient.lostchapters.dungeon;

import de.derpvpclient.lostchapters.Ids;
import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.level.Level;

/** Rittergruft: der Gruftritter, seine Klinge und das Spawn-Ei. Bauwerk und Beute in tools/dungeon-data.js. */
public final class Crypt {
	private Crypt() {}

	public static final EntityType<CryptKnight> CRYPT_KNIGHT = entity("crypt_knight",
		EntityType.Builder.of(CryptKnight::new, MobCategory.MONSTER).sized(0.6F, 1.99F).eyeHeight(1.74F).clientTrackingRange(12));

	/** Schwer wie Diamant, etwas langsamer. Rechtsklick pariert den nächsten Nahkampftreffer (siehe unten). */
	public static final Item KNIGHT_BLADE = item("knight_blade", KnightBlade::new,
		new Item.Properties().sword(ToolMaterial.DIAMOND, 4.0F, -2.6F).rarity(Rarity.EPIC));
	public static final Item CRYPT_KNIGHT_SPAWN_EGG = item("crypt_knight_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(CRYPT_KNIGHT));

	/** Spieler -> Spielzeit, bis zu der die Parade hält. */
	private static final Map<Player, Long> PARRY = new WeakHashMap<>();

	public static class KnightBlade extends Item {
		public KnightBlade(Properties props) {
			super(props);
		}

		@Override
		public InteractionResult use(Level level, Player player, InteractionHand hand) {
			ItemStack stack = player.getItemInHand(hand);
			PARRY.put(player, level.getGameTime() + 10);
			player.getCooldowns().addCooldown(stack, 60);
			level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARMOR_EQUIP_IRON.value(), SoundSource.PLAYERS, 1.0F, 1.4F);
			return InteractionResult.SUCCESS;
		}
	}

	static void init() {
		FabricDefaultAttributeRegistry.register(CRYPT_KNIGHT, CryptKnight.createAttributes());
		de.derpvpclient.lostchapters.ModItems.CREATIVE.add(CRYPT_KNIGHT_SPAWN_EGG);
		// Parade: Nahkampftreffer in der halben Sekunde nach dem Rechtsklick prallen ab, der Angreifer taumelt zurück.
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
			if (!(entity instanceof Player p) || !(source.getDirectEntity() instanceof LivingEntity attacker)) return true;
			Long until = PARRY.get(p);
			if (until == null || p.level().getGameTime() > until) return true;
			PARRY.remove(p);
			push(attacker, attacker.position().subtract(p.position()), 0.9);
			attacker.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1));
			attacker.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0));
			ServerLevel level = (ServerLevel) p.level();
			level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.SHIELD_BLOCK.value(), SoundSource.PLAYERS, 1.0F, 1.2F);
			level.sendParticles(ParticleTypes.CRIT, attacker.getX(), attacker.getEyeY(), attacker.getZ(), 10, 0.3, 0.3, 0.3, 0.2);
			return false;
		});
	}

	/** Stößt weg; Spieler bekommen die Bewegung direkt geschickt, sonst merken sie nichts. */
	static void push(LivingEntity e, net.minecraft.world.phys.Vec3 dir, double strength) {
		var d = new net.minecraft.world.phys.Vec3(dir.x, 0, dir.z).normalize().scale(strength);
		e.setDeltaMovement(e.getDeltaMovement().add(d.x, 0.35, d.z));
		e.needsSync = true;
		if (e instanceof net.minecraft.server.level.ServerPlayer sp) sp.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(sp));
	}

	private static <T extends net.minecraft.world.entity.Entity> EntityType<T> entity(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Ids.of(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	private static Item item(String name, java.util.function.Function<Item.Properties, Item> factory, Item.Properties props) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Ids.of(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(props.setId(key)));
	}
}
