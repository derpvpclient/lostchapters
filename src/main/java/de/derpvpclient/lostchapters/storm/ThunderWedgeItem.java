package de.derpvpclient.lostchapters.storm;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.storm.entity.StormEffect;
import de.derpvpclient.lostchapters.storm.entity.ThrownWedge;
import java.util.UUID;
import net.minecraft.core.Registry;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Donnerkeil: Rechtsklick wirft ihn, noch ein Rechtsklick holt ihn zurück, und ein Blitz trifft alle Gegner auf der Linie dazwischen.
 * Beim Werfen bleibt der Gegenstand als leere Fassung im Slot. So übersteht er Leere, Tod, Neustart und fremde Hände:
 * findet sich der geworfene Keil nicht mehr, ist er einfach wieder da.
 */
public class ThunderWedgeItem extends Item {
	/** Kennung des geworfenen Keils. Nur vorhanden, solange er unterwegs ist. */
	public static final DataComponentType<UUID> THROWN = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, Ids.of("thrown_wedge"),
		DataComponentType.<UUID>builder().persistent(UUIDUtil.CODEC).networkSynchronized(UUIDUtil.STREAM_CODEC).build());
	private static final float LINE_DAMAGE = 9.0F;
	private static final double REACH = 80;

	public ThunderWedgeItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
		UUID thrown = stack.get(THROWN);
		if (thrown != null) {
			recall(server, player, stack, thrown);
			player.getCooldowns().addCooldown(stack, 20);
			return InteractionResult.SUCCESS;
		}
		ThrownWedge wedge = ThrownWedge.launch(server, player);
		stack.set(THROWN, wedge.getUUID());
		// Die leere Fassung schlägt nicht zu.
		stack.set(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
		server.playSound(null, player.blockPosition(), StormSounds.WEDGE_THROW, SoundSource.PLAYERS, 1.0F, 1.0F);
		player.getCooldowns().addCooldown(stack, 6);
		return InteractionResult.SUCCESS;
	}

	private static void restore(ItemStack stack) {
		stack.remove(THROWN);
		stack.set(DataComponents.ATTRIBUTE_MODIFIERS, stack.getPrototype().getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY));
	}

	private static void recall(ServerLevel level, Player player, ItemStack stack, UUID thrown) {
		restore(stack);
		Entity wedge = level.getEntity(thrown);
		if (!(wedge instanceof ThrownWedge) || wedge.distanceToSqr(player) > REACH * REACH) {
			if (wedge != null) wedge.discard();
			return;
		}
		Vec3 a = player.position().add(0, player.getBbHeight() * 0.6, 0), b = wedge.position();
		wedge.discard();
		StormEffect.line(level, a, b, 1.0F);
		level.playSound(null, player.blockPosition(), StormSounds.WEDGE_RECALL, SoundSource.PLAYERS, 1.2F, 1.0F);
		Vec3 way = b.subtract(a);
		double length = way.length();
		int enemies = 0;
		for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(a, b).inflate(1.5), e -> ThrownWedge.canHit(player, e))) {
			Vec3 middle = e.position().add(0, e.getBbHeight() * 0.5, 0);
			double f = length < 0.01 ? 0 : Math.clamp(middle.subtract(a).dot(way) / (length * length), 0.0, 1.0);
			Vec3 near = a.add(way.scale(f));
			// Abstand der Linie zur Trefferbox, nicht nur zur Mitte.
			if (e.getBoundingBox().inflate(0.7).contains(near) && e.hurtServer(level, new DamageSource(player.damageSources().playerAttack(player).typeHolder(), player), LINE_DAMAGE) && e instanceof Enemy) enemies++;
		}
		if (enemies >= 5 && player instanceof ServerPlayer sp) StormAdvancements.award(sp, "all_in_line");
	}

	/** Ist der geworfene Keil nicht mehr da (anderer Ort, Neustart, Tod), kehrt er von selbst zurück. */
	@Override
	public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
		super.inventoryTick(stack, level, owner, slot);
		UUID thrown = stack.get(THROWN);
		if (thrown != null && owner.tickCount % 20 == 0 && level.getEntity(thrown) == null) restore(stack);
	}
}
