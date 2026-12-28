package com.skd.vellumli.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.network.CustomPayloadEvent;
import net.minecraftforge.fml.DistExecutor;

import com.skd.vellumli.forge.network.ClientMessageHandler;

import org.jetbrains.annotations.Nullable;

public record MessageOpenBookGui(ResourceLocation book, @Nullable ResourceLocation entry, int page) {

	public static void encode(MessageOpenBookGui msg, FriendlyByteBuf buf) {
		buf.writeResourceLocation(msg.book);
		String entryStr = msg.entry == null ? "" : msg.entry.toString();
		buf.writeUtf(entryStr);
		buf.writeVarInt(msg.page);
	}

	public static MessageOpenBookGui decode(FriendlyByteBuf buf) {
		ResourceLocation book = buf.readResourceLocation();
		String entryStr = buf.readUtf();
		ResourceLocation entry = entryStr.isEmpty() ? null : ResourceLocation.tryParse(entryStr);
		int page = buf.readVarInt();
		return new MessageOpenBookGui(book, entry, page);
	}

	public void handle(CustomPayloadEvent.Context ctx) {
		ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientMessageHandler.handleOpenBook(book, entry, page)));
	}
}
