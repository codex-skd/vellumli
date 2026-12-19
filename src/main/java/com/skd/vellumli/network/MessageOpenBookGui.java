package com.skd.vellumli.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.network.CustomPayloadEvent;
import net.minecraftforge.fml.loading.FMLEnvironment;

import com.skd.vellumli.forge.network.ClientMessageHandler;

import org.jetbrains.annotations.Nullable;

public record MessageOpenBookGui(Identifier book, @Nullable Identifier entry, int page) {

	public static void encode(MessageOpenBookGui msg, FriendlyByteBuf buf) {
		buf.writeUtf(msg.book.toString());
		buf.writeUtf(msg.entry == null ? "" : msg.entry.toString());
		buf.writeVarInt(msg.page);
	}

	public static MessageOpenBookGui decode(FriendlyByteBuf buf) {
		Identifier book = Identifier.parse(buf.readUtf());
		String entryStr = buf.readUtf();
		Identifier entry = entryStr.isEmpty() ? null : Identifier.tryParse(entryStr);
		int page = buf.readVarInt();
		return new MessageOpenBookGui(book, entry, page);
	}

	public void handle(CustomPayloadEvent.Context ctx) {
		ctx.enqueueWork(() -> {
			if (FMLEnvironment.dist == Dist.CLIENT) {
				ClientMessageHandler.handleOpenBook(book, entry, page);
			}
		});
	}
}
