package com.skd.vellumli.client.book.template.variable;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import com.skd.vellumli.api.IVariableSerializer;

import java.util.Map;

public class ItemStackVariableSerializer implements IVariableSerializer<ItemStack> {
	@Override
	public ItemStack fromJson(JsonElement json, HolderLookup.Provider registries) {
		if (json == null) {
			throw new IllegalArgumentException("Can't create an ItemStack from a null value");
		}

		if (json.isJsonPrimitive() && json.getAsJsonPrimitive().isString()) {
			return com.skd.vellumli.common.util.ItemStackUtil.loadStackFromString(json.getAsString(), registries);
		} else if (json.isJsonObject()) {
			return com.skd.vellumli.common.util.ItemStackUtil.loadStackFromJson(json.getAsJsonObject(), registries);
		}
		throw new IllegalArgumentException("Can't make an ItemStack from an array!");
	}

	@Override
	public JsonElement toJson(ItemStack stack, HolderLookup.Provider registries) {
		if (stack.isEmpty()) {
			return new JsonObject();
		}
		JsonObject ret = new JsonObject();
		ResourceLocation itemId = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem());
		ret.addProperty("item", itemId.toString());
		if (stack.getCount() > 1) {
			ret.addProperty("count", stack.getCount());
		}
		if (stack.hasTag()) {
			CompoundTag tag = stack.getTag();
			if (tag != null) {
				ret.add("nbt", NbtOps.INSTANCE.convertTo(com.mojang.serialization.JsonOps.INSTANCE, tag));
			}
		}
		return ret;
	}
}
