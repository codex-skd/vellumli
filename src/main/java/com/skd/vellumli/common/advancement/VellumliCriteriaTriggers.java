package com.skd.vellumli.common.advancement;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.resources.ResourceLocation;

import java.util.function.BiConsumer;

public class VellumliCriteriaTriggers {
	public static final BookOpenTrigger BOOK_OPEN = new BookOpenTrigger();

	public static void submitTriggerRegistrations(BiConsumer<ResourceLocation, ?> consumer) {
		// Forge 1.20.1 registers criteria via CriteriaTriggers in common setup
	}

	public static void register() {
		CriteriaTriggers.register(BOOK_OPEN);
	}
}
