package com.skd.vellumli.common.advancement;

import com.google.gson.JsonObject;

import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.SerializationContext;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;

import com.skd.vellumli.api.VellumliAPI;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class BookOpenTrigger extends SimpleCriterionTrigger<BookOpenTrigger.TriggerInstance> {
	public static final ResourceLocation ID = new ResourceLocation(VellumliAPI.MOD_ID, "open_book");

	@Override
	public ResourceLocation getId() {
		return ID;
	}

	@Override
	protected TriggerInstance createInstance(JsonObject json, ContextAwarePredicate predicate, DeserializationContext context) {
		ResourceLocation book = new ResourceLocation(GsonHelper.getAsString(json, "book"));
		ResourceLocation entry = json.has("entry") ? new ResourceLocation(GsonHelper.getAsString(json, "entry")) : null;
		int page = GsonHelper.getAsInt(json, "page", 0);
		return new TriggerInstance(predicate, book, entry, page);
	}

	public void trigger(@NotNull ServerPlayer player, @NotNull ResourceLocation book) {
		trigger(player, instance -> instance.matches(book, null, 0));
	}

	public void trigger(@NotNull ServerPlayer player, @NotNull ResourceLocation book, @Nullable ResourceLocation entry, int page) {
		trigger(player, instance -> instance.matches(book, entry, page));
	}

	public static class TriggerInstance extends AbstractCriterionTriggerInstance {
		private final ResourceLocation book;
		@Nullable
		private final ResourceLocation entry;
		private final int page;

		public TriggerInstance(ContextAwarePredicate player, ResourceLocation book, @Nullable ResourceLocation entry, int page) {
			super(ID, player);
			this.book = book;
			this.entry = entry;
			this.page = page;
		}

		public boolean matches(@NotNull ResourceLocation book, @Nullable ResourceLocation entry, int page) {
			return this.book.equals(book) && (this.entry == null || this.entry.equals(entry)) && (this.page == 0 || this.page == page);
		}

		@Override
		public JsonObject serializeToJson(SerializationContext context) {
			JsonObject json = super.serializeToJson(context);
			json.addProperty("book", book.toString());
			if (entry != null) {
				json.addProperty("entry", entry.toString());
			}
			if (page != 0) {
				json.addProperty("page", page);
			}
			return json;
		}
	}
}
