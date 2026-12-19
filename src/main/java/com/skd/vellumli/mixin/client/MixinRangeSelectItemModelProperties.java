package com.skd.vellumli.mixin.client;

import com.mojang.serialization.MapCodec;

import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperties;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.skd.vellumli.client.base.BookCompletionModelProperty;

/**
 * Registers the {@code vellumli:completion} range-select property, which loaders other than NeoForge expose no event for.
 */
@Mixin(RangeSelectItemModelProperties.class)
public class MixinRangeSelectItemModelProperties {
	@Shadow
	@Final
	private static ExtraCodecs.LateBoundIdMapper<Identifier, MapCodec<? extends RangeSelectItemModelProperty>> ID_MAPPER;

	@Inject(method = "bootstrap", at = @At("TAIL"))
	private static void vellumli$registerCompletion(CallbackInfo ci) {
		ID_MAPPER.put(BookCompletionModelProperty.ID, BookCompletionModelProperty.MAP_CODEC);
	}
}
