package de.derpvpclient.lostchapters.crow.block;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.crow.CrowBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

/** Inhalt eines Krähennests. */
public class CrowNestBlockEntity extends BlockEntity {
	private static final ResourceKey<LootTable> LOOT = ResourceKey.create(Registries.LOOT_TABLE, Ids.of("chests/crow_nest"));
	private final NonNullList<ItemStack> items = NonNullList.withSize(9, ItemStack.EMPTY);
	/** Beim Erzeugen der Welt gefüllt, gewürfelt wird erst beim ersten Griff hinein. */
	private boolean untouched;

	public CrowNestBlockEntity(BlockPos pos, BlockState state) {
		super(CrowBlocks.NEST_ENTITY, pos, state);
	}

	public void fillLater() {
		this.untouched = true;
	}

	private void unpack(ServerLevel level) {
		if (!this.untouched) return;
		this.untouched = false;
		LootParams params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(this.worldPosition)).create(LootContextParamSets.CHEST);
		for (ItemStack stack : level.getServer().reloadableRegistries().getLootTable(LOOT).getRandomItems(params)) this.put(stack);
	}

	/** Legt etwas hinein. Gibt false zurück, wenn kein Platz ist. */
	public boolean put(ItemStack stack) {
		for (int i = 0; i < this.items.size(); i++) {
			ItemStack at = this.items.get(i);
			if (at.isEmpty()) this.items.set(i, stack.copyAndClear());
			else if (ItemStack.isSameItemSameComponents(at, stack) && at.getCount() + stack.getCount() <= at.getMaxStackSize()) at.grow(stack.copyAndClear().getCount());
			else continue;
			this.update();
			return true;
		}
		return false;
	}

	/** Nimmt das zuletzt Versteckte heraus. */
	public ItemStack take(ServerLevel level) {
		this.unpack(level);
		ItemStack out = ItemStack.EMPTY;
		for (int i = this.items.size() - 1; i >= 0 && out.isEmpty(); i--) out = this.items.set(i, ItemStack.EMPTY);
		this.update();
		return out;
	}

	private void update() {
		this.setChanged();
		if (this.level == null) return;
		boolean full = this.untouched || this.items.stream().anyMatch(s -> !s.isEmpty());
		if (this.getBlockState().getValue(CrowNestBlock.FULL) != full) this.level.setBlock(this.worldPosition, this.getBlockState().setValue(CrowNestBlock.FULL, full), Block.UPDATE_ALL);
	}

	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		if (this.level instanceof ServerLevel server) {
			if (this.untouched) {
				// Der Block ist schon weg, darum nicht mehr umschalten.
				this.untouched = false;
				LootParams params = new LootParams.Builder(server).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos)).create(LootContextParamSets.CHEST);
				server.getServer().reloadableRegistries().getLootTable(LOOT).getRandomItems(params).forEach(s -> Containers.dropItemStack(server, pos.getX(), pos.getY(), pos.getZ(), s));
			}
			Containers.dropContents(server, pos, this.items);
		}
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, this.items);
		output.putBoolean("Untouched", this.untouched);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		this.items.clear();
		ContainerHelper.loadAllItems(input, this.items);
		this.untouched = input.getBooleanOr("Untouched", false);
	}
}
