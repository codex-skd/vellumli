package vazkii.patchouli.api;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import org.jetbrains.annotations.Nullable;

import com.skd.vellumli.api.VellumliAPI;
import com.skd.vellumli.compat.patchouli.BridgeMultiblock;
import com.skd.vellumli.compat.patchouli.BridgeStateMatcher;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

/**
 * Compatibility stand-in for the Patchouli API. Book, config and template methods are forwarded to
 * Vellumli. The multiblock API is implemented locally as a working no-op bridge because Vellumli
 * does not have multiblock support yet.
 */
public final class PatchouliAPI {

	private static final IPatchouliAPI INSTANCE = new Bridge();

	private PatchouliAPI() {}

	public static IPatchouliAPI get() {
		return INSTANCE;
	}

	public interface IPatchouliAPI {

		/** Always {@code false}: the bridge is a working implementation. */
		boolean isStub();

		void setConfigFlag(String flag, boolean value);

		boolean getConfigFlag(String flag);

		void openBookGUI(ServerPlayer player, ResourceLocation book);

		ItemStack getBookStack(ResourceLocation book);

		// ================================================================================================
		// Multiblocks
		// ================================================================================================

		/**
		 * Gets a multiblock by its ID, or null if none exists for it.
		 */
		@Nullable
		IMultiblock getMultiblock(ResourceLocation id);

		/**
		 * Registers a multiblock given its resource location. This takes care of both registering it
		 * and setting its resource location to the one passed.
		 */
		IMultiblock registerMultiblock(ResourceLocation id, IMultiblock mb);

		/**
		 * @return The multiblock currently being visualized in-world or null if no multiblock is visualized. Only works
		 *         clientside.
		 */
		@Nullable
		IMultiblock getCurrentMultiblock();

		/**
		 * Sets the given multiblock as the currently visualized one. This overwrites any currently visualized
		 * multiblock.
		 * Only works clientside.
		 * 
		 * @param multiblock  The multiblock to visualize
		 * @param displayName The name to show above the completion bar
		 * @param center      Where to place the multiblock's center
		 * @param rotation    Orientation to visualize
		 */
		void showMultiblock(IMultiblock multiblock, Component displayName, BlockPos center, Rotation rotation);

		/**
		 * Clears the currently visualized multiblock. Only works clientside.
		 */
		void clearMultiblock();

		/**
		 * Creates a multiblock given the pattern and targets given. This works in the same way as
		 * recipe registrations do, except it's a 2D array. The pattern works in the same way as
		 * you'd register a multiblock using JSON. Check the page on Multiblocks on the Patchouli
		 * wiki for more info.
		 * <br>
		 * <br>
		 * As for the target array, it's in also in the same format as recipes. One char followed
		 * by one Object, so on and so forth, defining each type. The Object can be a Block, an
		 * BlockState, or an IStateMatcher.
		 */
		IMultiblock makeMultiblock(String[][] pattern, Object... targets);

		/**
		 * Create a sparse multiblock. This is useful in situations where the multiblock is large and unwieldy
		 * to specify in a 2D grid. The center of a sparse multiblock is always (0, 0, 0), and the keys
		 * of {@code positions} are relative to that space.
		 */
		IMultiblock makeSparseMultiblock(Map<BlockPos, IStateMatcher> positions);

		/**
		 * Creates an IStateMatcher using the passed in BlockState for display and the passed in
		 * predicate for validation.
		 */
		IStateMatcher predicateMatcher(BlockState display, Predicate<BlockState> predicate);

		/**
		 * Creates an IStateMatcher with the passed in Block's default state for display and the
		 * passed in predicate for validation.
		 */
		IStateMatcher predicateMatcher(Block display, Predicate<BlockState> predicate);

		/**
		 * Creates an IStateMatcher with the passed in BlockState for display and validation,
		 * requiring that the state in world be exactly the same.
		 */
		IStateMatcher stateMatcher(BlockState state);

		/**
		 * Creates an IStateMatcher with the passed in BlockState for display and validation,
		 * requiring that only the specified properties are the same.
		 */
		IStateMatcher propertyMatcher(BlockState state, Property<?>... properties);

		/**
		 * Creates an IStateMatcher with the passed in Block's default state for display and
		 * validation, requiring that the state in world have only the same block.
		 */
		IStateMatcher looseBlockMatcher(Block block);

		/**
		 * Creates an IStateMatcher with the passed in Block's default state for display and
		 * validation, requiring that the state in world be exactly the same.
		 */
		IStateMatcher strictBlockMatcher(Block block);

		/**
		 * Creates an IStateMatcher that always validates to true, and shows the BlockState
		 * passed when displayed.
		 */
		IStateMatcher displayOnlyMatcher(BlockState state);

		/**
		 * Creates an IStateMatcher that always validates to true, and shows the passed in
		 * Block's default state when displayed.
		 */
		IStateMatcher displayOnlyMatcher(Block block);

		/**
		 * @return A state matcher that accepts any block in the given tag
		 */
		IStateMatcher tagMatcher(TagKey<Block> block);

		/**
		 * Creates an IStateMatcher that accepts only air blocks.
		 */
		IStateMatcher airMatcher();

		/**
		 * Creates an IStateMatcher that accepts anything.
		 */
		IStateMatcher anyMatcher();
	}

	private static final class Bridge implements IPatchouliAPI {

		private static final Map<ResourceLocation, IMultiblock> MULTIBLOCKS = new ConcurrentHashMap<>();

		@Override
		public boolean isStub() {
			return false;
		}

		@Override
		public void setConfigFlag(String flag, boolean value) {
			VellumliAPI.get().setConfigFlag(flag, value);
		}

		@Override
		public boolean getConfigFlag(String flag) {
			return VellumliAPI.get().getConfigFlag(flag);
		}

		@Override
		public void openBookGUI(ServerPlayer player, ResourceLocation book) {
			VellumliAPI.get().openBookGUI(player, book);
		}

		@Override
		public ItemStack getBookStack(ResourceLocation book) {
			return VellumliAPI.get().getBookStack(book);
		}

		@Override
		public IMultiblock getMultiblock(ResourceLocation id) {
			return id == null ? null : MULTIBLOCKS.get(id);
		}

		@Override
		public IMultiblock registerMultiblock(ResourceLocation id, IMultiblock mb) {
			if (mb == null) {
				mb = BridgeMultiblock.INSTANCE;
			}
			mb.setId(id);
			if (id != null) {
				MULTIBLOCKS.put(id, mb);
			}
			return mb;
		}

		@Override
		public IMultiblock getCurrentMultiblock() {
			return null;
		}

		@Override
		public void showMultiblock(IMultiblock multiblock, Component displayName, BlockPos center, Rotation rotation) {
			// NO-OP
		}

		@Override
		public void clearMultiblock() {
			// NO-OP
		}

		@Override
		public IMultiblock makeMultiblock(String[][] pattern, Object... targets) {
			return BridgeMultiblock.INSTANCE;
		}

		@Override
		public IMultiblock makeSparseMultiblock(Map<BlockPos, IStateMatcher> positions) {
			return BridgeMultiblock.INSTANCE;
		}

		@Override
		public IStateMatcher predicateMatcher(BlockState display, Predicate<BlockState> predicate) {
			return new BridgeStateMatcher(display, (w, p, s) -> predicate.test(s));
		}

		@Override
		public IStateMatcher predicateMatcher(Block display, Predicate<BlockState> predicate) {
			return predicateMatcher(display.defaultBlockState(), predicate);
		}

		@Override
		public IStateMatcher stateMatcher(BlockState state) {
			return new BridgeStateMatcher(state, (w, p, s) -> s == state);
		}

		@Override
		public IStateMatcher propertyMatcher(BlockState state, Property<?>... properties) {
			return new BridgeStateMatcher(state, (w, p, s) -> {
				if (s.getBlock() != state.getBlock()) {
					return false;
				}
				for (Property<?> property : properties) {
					if (!s.hasProperty(property) || !state.hasProperty(property) || !s.getValue(property).equals(state.getValue(property))) {
						return false;
					}
				}
				return true;
			});
		}

		@Override
		public IStateMatcher looseBlockMatcher(Block block) {
			return new BridgeStateMatcher(block.defaultBlockState(), (w, p, s) -> s.getBlock() == block);
		}

		@Override
		public IStateMatcher strictBlockMatcher(Block block) {
			return stateMatcher(block.defaultBlockState());
		}

		@Override
		public IStateMatcher displayOnlyMatcher(BlockState state) {
			return new BridgeStateMatcher(state, (w, p, s) -> true);
		}

		@Override
		public IStateMatcher displayOnlyMatcher(Block block) {
			return displayOnlyMatcher(block.defaultBlockState());
		}

		@Override
		public IStateMatcher tagMatcher(TagKey<Block> tag) {
			return new IStateMatcher() {
				@Override
				public BlockState getDisplayedState(long ticks) {
					return BuiltInRegistries.BLOCK.getTag(tag).map(n -> {
						int idx = (int) ((ticks / 20) % n.size());
						return n.get(idx).value().defaultBlockState();
					}).orElse(Blocks.BEDROCK.defaultBlockState());
				}

				@Override
				public TriPredicate<BlockGetter, BlockPos, BlockState> getStatePredicate() {
					return (w, p, s) -> s.is(tag);
				}
			};
		}

		@Override
		public IStateMatcher airMatcher() {
			return new BridgeStateMatcher(Blocks.AIR.defaultBlockState(), (w, p, s) -> s.isAir());
		}

		@Override
		public IStateMatcher anyMatcher() {
			return new BridgeStateMatcher(Blocks.AIR.defaultBlockState(), (w, p, s) -> true);
		}
	}
}
