package com.skd.vellumli.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

import com.skd.vellumli.api.VellumliAPI;

import org.jetbrains.annotations.Nullable;

public record MessageOpenBookGui(ResourceLocation book, @Nullable ResourceLocation entry, int page) {
	public static final ResourceLocation ID = new ResourceLocation(VellumliAPI.MOD_ID, "open_book_gui");

	public void encode(FriendlyByteBuf buf) {
		buf.writeResourceLocation(book);
		buf.writeBoolean(entry != null);
		if (entry != null) {
			buf.writeResourceLocation(entry);
		}
		buf.writeVarInt(page);
	}

	public static MessageOpenBookGui decode(FriendlyByteBuf buf) {
		ResourceLocation book = buf.readResourceLocation();
		ResourceLocation entry = buf.readBoolean() ? buf.readResourceLocation() : null;
		int page = buf.readVarInt();
		return new MessageOpenBookGui(book, entry, page);
	}
}
