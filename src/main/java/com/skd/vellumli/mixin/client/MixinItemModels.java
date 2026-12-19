package com.skd.vellumli.mixin.client;

import com.mojang.serialization.MapCodec;

import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModels;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.skd.vellumli.client.base.BookModel;

/**
 * Registers the {@code vellumli:book} item model type, which loaders other than NeoForge expose no event for.
 */
@Mixin(ItemModels.class)
public class MixinItemModels {
	@Shadow
	@Final
	private static ExtraCodecs.LateBoundIdMapper<Identifier, MapCodec<? extends ItemModel.Unbaked>> ID_MAPPER;

	@Inject(method = "bootstrap", at = @At("TAIL"))
	private static void vellumli$registerBookModel(CallbackInfo ci) {
		ID_MAPPER.put(BookModel.Unbaked.ID, BookModel.Unbaked.MAP_CODEC);
	}
}
