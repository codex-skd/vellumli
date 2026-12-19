package com.skd.vellumli.mixin.client;

import net.minecraft.network.protocol.game.ClientboundUpdateAdvancementsPacket;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.skd.vellumli.client.base.ClientAdvancements;

@Mixin(net.minecraft.client.multiplayer.ClientAdvancements.class)
public abstract class MixinClientAdvancements {

	@Inject(at = @At("RETURN"), method = "update", remap = false)
	public void vellumli_onSync(ClientboundUpdateAdvancementsPacket packet, CallbackInfo info) {
		ClientAdvancements.onClientPacket();
	}
}
