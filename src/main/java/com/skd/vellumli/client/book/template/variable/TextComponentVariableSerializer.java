package com.skd.vellumli.client.book.template.variable;

import com.google.gson.JsonElement;

import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Component.Serializer;

import com.skd.vellumli.api.IVariableSerializer;

public class TextComponentVariableSerializer implements IVariableSerializer<Component> {
	@Override
	public Component fromJson(JsonElement json, HolderLookup.Provider registries) {
		if (json.isJsonNull()) {
			return Component.literal("");
		}
		if (json.isJsonPrimitive()) {
			return Component.literal(json.getAsString());
		}
		return Serializer.fromJson(json);
	}

	@Override
	public JsonElement toJson(Component stack, HolderLookup.Provider registries) {
		return Serializer.toJsonTree(stack);
	}
}
