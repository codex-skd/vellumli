package com.skd.vellumli.forge.network;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import com.skd.vellumli.client.book.ClientBookRegistry;

import org.jetbrains.annotations.Nullable;

public final class ClientMessageHandler {
	private ClientMessageHandler() {}

	public static void handleOpenBook(ResourceLocation book, @Nullable ResourceLocation entry, int page) {
		try {
			ClientBookRegistry.INSTANCE.displayBookGui(book, entry, page);
		} catch (Exception e) {
			var connection = Minecraft.getInstance().getConnection();
			if (connection != null) {
				connection.getConnection().disconnect(
						Component.translatable("vellumli.networking.open_book.failed", e.getMessage()));
			}
		}
	}

	public static void handleReloadContents() {
		try {
			ClientBookRegistry.INSTANCE.reload();
		} catch (Exception e) {
			var connection = Minecraft.getInstance().getConnection();
			if (connection != null) {
				connection.getConnection().disconnect(
						Component.translatable("vellumli.networking.reload_contents.failed", e.getMessage()));
			}
		}
	}
}
