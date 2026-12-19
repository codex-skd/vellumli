package com.skd.vellumli.mixin.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.skd.vellumli.client.handler.TooltipHandler;

@Mixin(GuiGraphics.class)
public abstract class MixinGuiGraphics {
	@Inject(method = "renderTooltip(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;II)V", at = @At("HEAD"))
	private void vellumli_tooltip(net.minecraft.client.gui.Font font, ItemStack stack, int x, int y, CallbackInfo ci) {
		TooltipHandler.onTooltip((GuiGraphics) (Object) this, stack, x, y);
	}
}
