package com.skd.vellumli.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

import com.skd.vellumli.api.VellumliAPI;

public record MessageReloadBookContents() {
	public static final ResourceLocation ID = new ResourceLocation(VellumliAPI.MOD_ID, "reload_book_contents");

	public void encode(FriendlyByteBuf buf) {}

	public static MessageReloadBookContents decode(FriendlyByteBuf buf) {
		return new MessageReloadBookContents();
	}
}
