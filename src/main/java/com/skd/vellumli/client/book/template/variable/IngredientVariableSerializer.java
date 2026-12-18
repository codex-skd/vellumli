package com.skd.vellumli.client.book.template.variable;

import com.google.gson.JsonElement;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.crafting.Ingredient;

import com.skd.vellumli.api.IVariableSerializer;
import com.skd.vellumli.common.util.ItemStackUtil;

public class IngredientVariableSerializer implements IVariableSerializer<Ingredient> {
	@Override
	public Ingredient fromJson(JsonElement json, HolderLookup.Provider registries) {
		return (json.isJsonPrimitive()) ? ItemStackUtil.loadIngredientFromString(json.getAsString(), registries) : Ingredient.fromJson(json);
	}

	@Override
	public JsonElement toJson(Ingredient stack, HolderLookup.Provider registries) {
		return stack.toJson();
	}
}
