package com.skd.vellumli.forge.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

import com.skd.vellumli.api.VellumliAPI;
import com.skd.vellumli.network.MessageOpenBookGui;
import com.skd.vellumli.network.MessageReloadBookContents;

import org.jetbrains.annotations.Nullable;

public class ForgeNetworkHandler {
	private static final int PROTOCOL_VERSION = 1;
	public static final SimpleChannel CHANNEL = ChannelBuilder
			.named(ResourceLocation.fromNamespaceAndPath(VellumliAPI.MOD_ID, "main"))
			.networkProtocolVersion(PROTOCOL_VERSION)
			.simpleChannel();

	public static void setupPackets() {
		CHANNEL.messageBuilder(MessageOpenBookGui.class, NetworkDirection.PLAY_TO_CLIENT)
				.encoder(MessageOpenBookGui::encode)
				.decoder(MessageOpenBookGui::decode)
				.consumerMainThread((msg, ctx) -> msg.handle(ctx))
				.add();
		CHANNEL.messageBuilder(MessageReloadBookContents.class, NetworkDirection.PLAY_TO_CLIENT)
				.encoder(MessageReloadBookContents::encode)
				.decoder(MessageReloadBookContents::decode)
				.consumerMainThread((msg, ctx) -> msg.handle(ctx))
				.add();
	}

	public static void sendOpenBook(ServerPlayer player, ResourceLocation book, @Nullable ResourceLocation entry, int page) {
		CHANNEL.send(new MessageOpenBookGui(book, entry, page), PacketDistributor.PLAYER.with(player));
	}

	public static void sendReloadBookContents(MinecraftServer server) {
		CHANNEL.send(new MessageReloadBookContents(), PacketDistributor.ALL.noArg());
	}
}
