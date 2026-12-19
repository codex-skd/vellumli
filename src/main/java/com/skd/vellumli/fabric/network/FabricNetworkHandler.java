package com.skd.vellumli.fabric.network;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import com.skd.vellumli.client.book.ClientBookRegistry;
import com.skd.vellumli.network.MessageOpenBookGui;
import com.skd.vellumli.network.MessageReloadBookContents;

import org.jetbrains.annotations.Nullable;

public class FabricNetworkHandler {
	public static void registerClientReceivers() {
		ClientPlayNetworking.registerGlobalReceiver(MessageOpenBookGui.ID, (client, handler, buf, responseSender) -> {
			MessageOpenBookGui msg = MessageOpenBookGui.decode(buf);
			client.execute(() -> {
				try {
					ClientBookRegistry.INSTANCE.displayBookGui(msg.book(), msg.entry(), msg.page());
				} catch (Exception e) {
					handler.getConnection().disconnect(Component.translatable("vellumli.networking.open_book.failed", e.getMessage()));
				}
			});
		});
		ClientPlayNetworking.registerGlobalReceiver(MessageReloadBookContents.ID, (client, handler, buf, responseSender) -> {
			client.execute(() -> {
				try {
					ClientBookRegistry.INSTANCE.reload();
				} catch (Exception e) {
					handler.getConnection().disconnect(Component.translatable("vellumli.networking.reload_contents.failed", e.getMessage()));
				}
			});
		});
	}

	public static void sendOpenBook(ServerPlayer player, ResourceLocation book, @Nullable ResourceLocation entry, int page) {
		FriendlyByteBuf buf = PacketByteBufs.create();
		new MessageOpenBookGui(book, entry, page).encode(buf);
		ServerPlayNetworking.send(player, MessageOpenBookGui.ID, buf);
	}

	public static void sendReloadBookContents(MinecraftServer server) {
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			FriendlyByteBuf buf = PacketByteBufs.create();
			new MessageReloadBookContents().encode(buf);
			ServerPlayNetworking.send(player, MessageReloadBookContents.ID, buf);
		}
	}
}
