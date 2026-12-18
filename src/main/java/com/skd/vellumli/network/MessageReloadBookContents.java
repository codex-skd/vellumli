package com.skd.vellumli.network;

import java.util.function.Supplier;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.fml.DistExecutor;

import com.skd.vellumli.forge.network.ClientMessageHandler;

public class MessageReloadBookContents {
	public MessageReloadBookContents() {}

	public static void encode(MessageReloadBookContents msg, FriendlyByteBuf buf) {}

	public static MessageReloadBookContents decode(FriendlyByteBuf buf) {
		return new MessageReloadBookContents();
	}

	public static void handle(MessageReloadBookContents msg, Supplier<NetworkEvent.Context> sup) {
		NetworkEvent.Context ctx = sup.get();
		ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> ClientMessageHandler::handleReloadContents));
		ctx.setPacketHandled(true);
	}
}
