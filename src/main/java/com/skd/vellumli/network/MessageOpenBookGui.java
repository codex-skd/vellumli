package com.skd.vellumli.network;

import java.util.function.Supplier;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.fml.DistExecutor;

import com.skd.vellumli.forge.network.ClientMessageHandler;

import org.jetbrains.annotations.Nullable;

public class MessageOpenBookGui {
	private final ResourceLocation book;
	@Nullable
	private final ResourceLocation entry;
	private final int page;

	public MessageOpenBookGui(ResourceLocation book, @Nullable ResourceLocation entry, int page) {
		this.book = book;
		this.entry = entry;
		this.page = page;
	}

	public static void encode(MessageOpenBookGui msg, FriendlyByteBuf buf) {
		buf.writeResourceLocation(msg.book);
		buf.writeBoolean(msg.entry != null);
		if (msg.entry != null) {
			buf.writeResourceLocation(msg.entry);
		}
		buf.writeVarInt(msg.page);
	}

	public static MessageOpenBookGui decode(FriendlyByteBuf buf) {
		ResourceLocation book = buf.readResourceLocation();
		ResourceLocation entry = buf.readBoolean() ? buf.readResourceLocation() : null;
		int page = buf.readVarInt();
		return new MessageOpenBookGui(book, entry, page);
	}

	public static void handle(MessageOpenBookGui msg, Supplier<NetworkEvent.Context> sup) {
		NetworkEvent.Context ctx = sup.get();
		ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientMessageHandler.handleOpenBook(msg.book, msg.entry, msg.page)));
		ctx.setPacketHandled(true);
	}
}
