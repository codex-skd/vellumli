package vazkii.patchouli.api;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import com.skd.vellumli.api.VellumliAPI;

/**
 * Minimal stand-in for the Patchouli API. Every call is forwarded to Vellumli. Only the methods that
 * mods in the wild are known to call are provided; add more here when a mod needs them.
 */
public final class PatchouliAPI {

	private static final IPatchouliAPI INSTANCE = new Bridge();

	private PatchouliAPI() {}

	public static IPatchouliAPI get() {
		return INSTANCE;
	}

	public interface IPatchouliAPI {

		/** Always {@code false}: the bridge is a working implementation backed by Vellumli. */
		boolean isStub();

		void setConfigFlag(String flag, boolean value);

		boolean getConfigFlag(String flag);

		void openBookGUI(ServerPlayer player, ResourceLocation book);

		ItemStack getBookStack(ResourceLocation book);
	}

	private static final class Bridge implements IPatchouliAPI {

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
	}
}
