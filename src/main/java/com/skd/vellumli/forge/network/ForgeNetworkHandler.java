package com.skd.vellumli.forge.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import com.skd.vellumli.api.VellumliAPI;
import com.skd.vellumli.network.MessageOpenBookGui;
import com.skd.vellumli.network.MessageReloadBookContents;

import org.jetbrains.annotations.Nullable;

public class ForgeNetworkHandler {
	private static final int PROTOCOL_VERSION = 1;
	public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(new ResourceLocation(VellumliAPI.MOD_ID, "main"),
			() -> String.valueOf(PROTOCOL_VERSION), String.valueOf(PROTOCOL_VERSION)::equals, String.valueOf(PROTOCOL_VERSION)::equals);

	public static void setupPackets() {
		int id = 0;
		CHANNEL.registerMessage(id++, MessageOpenBookGui.class, MessageOpenBookGui::encode, MessageOpenBookGui::decode, MessageOpenBookGui::handle);
		CHANNEL.registerMessage(id++, MessageReloadBookContents.class, MessageReloadBookContents::encode, MessageReloadBookContents::decode, MessageReloadBookContents::handle);
	}

	public static void sendOpenBook(ServerPlayer player, ResourceLocation book, @Nullable ResourceLocation entry, int page) {
		CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new MessageOpenBookGui(book, entry, page));
	}

	public static void sendReloadBookContents(MinecraftServer server) {
		CHANNEL.send(PacketDistributor.ALL.noArg(), new MessageReloadBookContents());
	}
}
