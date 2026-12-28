package de.derpvpclient.lostchapters.caravan.block;

import de.derpvpclient.lostchapters.Ids;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Tonkrug. Gestellte Krüge sind leer und fallen als Block, die alten aus der Stadt zerbrechen und geben ihren Inhalt frei. */
public class ClayJarBlock extends Block {
	public enum Content implements StringRepresentable {
		EMPTY("empty"), LOOT("loot"), CRANK("crank");

		private final String name;

		Content(String name) {
			this.name = name;
		}

		@Override
		public String getSerializedName() {
			return this.name;
		}
	}

	public static final EnumProperty<Content> CONTENT = EnumProperty.create("content", Content.class);
	private static final VoxelShape SHAPE = Block.column(14.0, 0.0, 16.0);
	private static final ResourceKey<LootTable> LOOT = ResourceKey.create(Registries.LOOT_TABLE, Ids.of("gameplay/clay_jar"));
	private static final ResourceKey<LootTable> CRANK = ResourceKey.create(Registries.LOOT_TABLE, Ids.of("gameplay/clay_jar_crank"));

	public ClayJarBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(CONTENT, Content.EMPTY));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(CONTENT);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
		if (state.getValue(CONTENT) == Content.EMPTY) return super.getDrops(state, params);
		ServerLevel level = params.getLevel();
		LootTable table = level.getServer().reloadableRegistries().getLootTable(state.getValue(CONTENT) == Content.CRANK ? CRANK : LOOT);
		return table.getRandomItems(params.withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.BLOCK_STATE, state)
			.create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.BLOCK));
	}
}
