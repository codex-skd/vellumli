package com.skd.vellumli.fabric.network;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import com.skd.vellumli.client.book.ClientBookRegistry;
import com.skd.vellumli.network.MessageOpenBookGui;
import com.skd.vellumli.network.MessageReloadBookContents;

import org.jetbrains.annotations.Nullable;

public class FabricNetworkHandler {
	public static void registerPayloads() {
		PayloadTypeRegistry.clientboundPlay().register(MessageOpenBookGui.TYPE, MessageOpenBookGui.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(MessageReloadBookContents.TYPE, MessageReloadBookContents.CODEC);
	}

	public static void registerClientReceivers() {
		ClientPlayNetworking.registerGlobalReceiver(MessageOpenBookGui.TYPE, (payload, context) -> {
			try {
				ClientBookRegistry.INSTANCE.displayBookGui(payload.book(), payload.entry(), payload.page());
			} catch (Exception e) {
				context.responseSender().disconnect(Component.translatable("vellumli.networking.open_book.failed", e.getMessage()));
			}
		});
		ClientPlayNetworking.registerGlobalReceiver(MessageReloadBookContents.TYPE, (payload, context) -> {
			try {
				ClientBookRegistry.INSTANCE.reload();
			} catch (Exception e) {
				context.responseSender().disconnect(Component.translatable("vellumli.networking.reload_contents.failed", e.getMessage()));
			}
		});
	}

	public static void sendOpenBook(ServerPlayer player, Identifier book, @Nullable Identifier entry, int page) {
		ServerPlayNetworking.send(player, new MessageOpenBookGui(book, entry, page));
	}

	public static void sendReloadBookContents(MinecraftServer server) {
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			ServerPlayNetworking.send(player, new MessageReloadBookContents());
		}
	}
}
