package com.skd.vellumli.api;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.Event;

import com.skd.vellumli.client.book.BookContents;
import com.skd.vellumli.common.book.Book;
import com.skd.vellumli.common.book.BookRegistry;

import org.jetbrains.annotations.Nullable;

public class BookContentsReloadEvent extends Event {
	private final ResourceLocation book;

	public BookContentsReloadEvent(ResourceLocation book) {
		this.book = book;
	}

	@Nullable
	public BookContents getBookContents() {
		Book b = BookRegistry.INSTANCE.books.get(this.book);
		return b != null ? b.getContents() : null;
	}

	public ResourceLocation getBook() {
		return this.book;
	}
}
