package com.skd.vellumli.common.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import com.skd.vellumli.api.VellumliAPI;
import com.skd.vellumli.client.book.BookEntry;
import com.skd.vellumli.common.base.VellumliSounds;
import com.skd.vellumli.common.book.Book;
import com.skd.vellumli.common.book.BookRegistry;

import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

public class ItemModBook extends Item {

	public ItemModBook(Properties props) {
		super(props);
	}

	public static float getCompletion(ItemStack stack) {
		Book book = getBook(stack);
		float progression = 0F; // default incomplete

		if (book != null) {
			int totalEntries = 0;
			int unlockedEntries = 0;

			for (BookEntry entry : book.getContents().entries.values()) {
				if (!entry.isSecret()) {
					totalEntries++;
					if (!entry.isLocked()) {
						unlockedEntries++;
					}
				}
			}

			progression = ((float) unlockedEntries) / Math.max(1f, (float) totalEntries);
		}

		return progression;
	}

	public static ItemStack forBook(Book book) {
		return forBook(book.id).create();
	}

	public static ItemStackTemplate forBook(Identifier book) {
		return new ItemStackTemplate(VellumliItems.BOOK, 1, DataComponentPatch.builder().set(VellumliDataComponents.BOOK, book).build());
	}

	// SoftImplement IItemExtension
	public String getCreatorModId(HolderLookup.Provider registries, ItemStack itemStack) {
		var book = getBook(itemStack);
		if (book != null) {
			return book.owner.getId();
		}
		return BuiltInRegistries.ITEM.getKey(this).getNamespace();
	}

	public static Book getBook(ItemStack stack) {
		Identifier res = getBookId(stack);
		if (res == null) {
			return null;
		}
		return BookRegistry.INSTANCE.books.get(res);
	}

	/**
	 * Book id of the stack: {@code vellumli:book} first, then the {@code patchouli:book} alias if present.
	 */
	@Nullable
	public static Identifier getBookId(ItemStack stack) {
		if (stack.has(VellumliDataComponents.BOOK)) {
			return stack.get(VellumliDataComponents.BOOK);
		}

		DataComponentType<?> alias = PatchouliAliasItems.getBookComponent();
		if (alias != null) {
			Object value = stack.get(alias);
			if (value instanceof Identifier id) {
				return id;
			}
		}
		return null;
	}

	@Override
	public Component getName(ItemStack stack) {
		Book book = getBook(stack);
		if (book != null) {
			return Component.translatable(book.name);
		}

		return super.getName(stack);
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> tooltip, TooltipFlag flag) {

		Identifier rl = getBookId(stack);
		if (flag.isAdvanced()) {
			tooltip.accept(Component.literal("Book ID: " + rl).withStyle(ChatFormatting.GRAY));
		}

		Book book = getBook(stack);
		if (book != null && !book.getContents().isErrored()) {
			tooltip.accept(book.getSubtitle().withStyle(ChatFormatting.GRAY));
		} else if (book == null) {
			if (rl == null) {
				tooltip.accept(Component.translatable("item.vellumli.guide_book.undefined")
						.withStyle(ChatFormatting.DARK_GRAY));
			} else {
				tooltip.accept(Component.translatable("item.vellumli.guide_book.invalid", rl.toString())
						.withStyle(ChatFormatting.DARK_GRAY));
			}
		}
	}

	@Override
	public InteractionResult use(Level worldIn, Player playerIn, InteractionHand handIn) {
		ItemStack stack = playerIn.getItemInHand(handIn);
		Book book = getBook(stack);
		if (book == null) {
			return InteractionResult.FAIL;
		}

		if (playerIn instanceof ServerPlayer) {
			VellumliAPI.get().openBookGUI((ServerPlayer) playerIn, book.id);

			// This plays the sound to others nearby, playing to the actual opening player handled from the packet
			SoundEvent sfx = VellumliSounds.getSound(book.openSound, VellumliSounds.BOOK_OPEN);
			playerIn.playSound(sfx, 1F, (float) (0.7 + Math.random() * 0.4));
		}

		return worldIn.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.SUCCESS_SERVER;
	}

}
