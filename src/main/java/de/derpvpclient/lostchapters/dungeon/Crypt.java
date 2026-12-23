package de.derpvpclient.lostchapters.dungeon;

import de.derpvpclient.lostchapters.Ids;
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
import net.minecraft.world.phys.Vec3;

/** Rittergruft: der Gruftritter, seine Klinge und das Spawn-Ei. Bauwerk und Beute in tools/dungeon-data.js. */
public final class Crypt {
	private Crypt() {}

	public static final EntityType<CryptKnight> CRYPT_KNIGHT = entity("crypt_knight",
		EntityType.Builder.of(CryptKnight::new, MobCategory.MONSTER).sized(1.0F, 2.5F).eyeHeight(2.1F).clientTrackingRange(12));

	/** Zweihänder des Gruftritters: wuchtig wie der Magmahammer. Rechtsklick: Ansturm nach vorn (siehe KnightGreatsword). */
	public static final Item KNIGHT_GREATSWORD = item("knight_blade", KnightGreatsword::new, // Kennung aus 0.11.0 behalten, sonst verschwinden gefundene Klingen
		new Item.Properties().sword(ToolMaterial.DIAMOND, 6.0F, -3.0F).rarity(Rarity.EPIC));
	public static final Item CRYPT_KNIGHT_SPAWN_EGG = item("crypt_knight_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(CRYPT_KNIGHT));

	/**
	 * Rechtsklick: Ansturm wie der Ritter selbst. Man prescht etwa fünf Blöcke nach vorn; wer im Weg steht, nimmt 7 Schaden
	 * und wird zur Seite geschleudert. Fünf Sekunden Abklingzeit, kostet 3 Haltbarkeit (wie der Magmahammer).
	 */
	public static class KnightGreatsword extends Item {
		public KnightGreatsword(Properties props) {
			super(props);
		}

		@Override
		public InteractionResult use(Level level, Player player, InteractionHand hand) {
			ItemStack stack = player.getItemInHand(hand);
			if (level instanceof ServerLevel server) {
				Vec3 look = player.getLookAngle();
				Vec3 dir = new Vec3(look.x, 0, look.z).normalize();
				Vec3 from = player.position(), to = from.add(dir.scale(6.0));
				for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().expandTowards(dir.scale(6.0)).inflate(1.0),
					e -> e != player && e.isAlive() && !(e instanceof Player p && (p.isSpectator() || p.isCreative())))) {
					Vec3 rel = e.position().subtract(from);
					double along = rel.dot(dir);
					if (along < -0.5 || along > 6.5 || rel.subtract(dir.scale(along)).horizontalDistance() > 1.6) continue;
					e.hurtServer(server, player.damageSources().playerAttack(player), 7.0F);
					Vec3 side = rel.subtract(dir.scale(along));
					push(e, side.lengthSqr() < 0.01 ? new Vec3(-dir.z, 0, dir.x) : side, 0.9);
				}
				for (double d = 0; d <= 6.0; d += 0.75) {
					Vec3 p = from.add(dir.scale(d));
					server.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.x, p.y + 0.3, p.z, 2, 0.2, 0.1, 0.2, 0.01);
				}
				server.sendParticles(ParticleTypes.SWEEP_ATTACK, to.x, to.y + 1.0, to.z, 1, 0, 0, 0, 0);
				server.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.PLAYERS, 0.6F, 1.6F);
				player.setDeltaMovement(dir.x * 2.4, 0.1, dir.z * 2.4);
				player.resetFallDistance();
				if (player instanceof net.minecraft.server.level.ServerPlayer sp) sp.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(sp));
				stack.hurtAndBreak(3, player, hand == InteractionHand.MAIN_HAND ? net.minecraft.world.entity.EquipmentSlot.MAINHAND : net.minecraft.world.entity.EquipmentSlot.OFFHAND);
			}
			player.getCooldowns().addCooldown(stack, 100);
			return InteractionResult.SUCCESS;
		}
	}

	static void init() {
		FabricDefaultAttributeRegistry.register(CRYPT_KNIGHT, CryptKnight.createAttributes());
		de.derpvpclient.lostchapters.ModItems.CREATIVE.add(CRYPT_KNIGHT_SPAWN_EGG);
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
