package com.skd.vellumli.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.network.CustomPayloadEvent;
import net.minecraftforge.fml.loading.FMLEnvironment;

import com.skd.vellumli.forge.network.ClientMessageHandler;

public record MessageReloadBookContents() {

	public static void encode(MessageReloadBookContents msg, FriendlyByteBuf buf) {
	}

	public static MessageReloadBookContents decode(FriendlyByteBuf buf) {
		return new MessageReloadBookContents();
	}

	public void handle(CustomPayloadEvent.Context ctx) {
		ctx.enqueueWork(() -> {
			if (FMLEnvironment.dist == Dist.CLIENT) {
				ClientMessageHandler.handleReloadContents();
			}
		});
	}
}
