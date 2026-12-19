package com.skd.vellumli;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.fabricmc.loader.api.FabricLoader;

import com.skd.vellumli.api.VellumliConfigAccess;
import com.skd.vellumli.common.base.VellumliConfig;

import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Config {
	private static final String FILE_NAME = "vellumli.json";
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	public static boolean disableAdvancementLocking = false;
	public static List<String> noAdvancementBooks = new ArrayList<>();
	public static boolean testingMode = false;
	public static String inventoryButtonBook = "";
	public static boolean useShiftForQuickLookup = false;
	public static VellumliConfigAccess.TextOverflowMode overflowMode = VellumliConfigAccess.TextOverflowMode.RESIZE;
	public static int quickLookupTime = 10;

	public static void load() {
		Path path = FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
		JsonObject root = null;

		if (Files.exists(path)) {
			try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
				JsonElement element = JsonParser.parseReader(reader);
				if (element != null && element.isJsonObject()) {
					root = element.getAsJsonObject();
				} else {
					com.skd.vellumli.api.VellumliAPI.LOGGER.warn("Config file {} is not a JSON object, using defaults", path);
				}
			} catch (Exception e) {
				com.skd.vellumli.api.VellumliAPI.LOGGER.error("Could not read config file {}, using defaults", path, e);
			}
		} else {
			try {
				Files.createDirectories(path.getParent());
				try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
					GSON.toJson(defaults(), writer);
				}
				com.skd.vellumli.api.VellumliAPI.LOGGER.info("Created default config file {}", path);
			} catch (IOException e) {
				com.skd.vellumli.api.VellumliAPI.LOGGER.error("Could not create default config file {}", path, e);
			}
		}

		apply(root != null ? root : new JsonObject());

		VellumliConfig.set(new VellumliConfigAccess() {
			@Override
			public boolean disableAdvancementLocking() {
				return disableAdvancementLocking;
			}

			@Override
			public List<String> noAdvancementBooks() {
				return noAdvancementBooks;
			}

			@Override
			public boolean testingMode() {
				return testingMode;
			}

			@Override
			public String inventoryButtonBook() {
				return inventoryButtonBook;
			}

			@Override
			public boolean useShiftForQuickLookup() {
				return useShiftForQuickLookup;
			}

			@Override
			public TextOverflowMode overflowMode() {
				return overflowMode;
			}

			@Override
			public int quickLookupTime() {
				return quickLookupTime;
			}
		});
	}

	private static JsonObject defaults() {
		JsonObject root = new JsonObject();
		root.addProperty("disableAdvancementLocking", false);
		JsonArray arr = new JsonArray();
		root.add("noAdvancementBooks", arr);
		root.addProperty("testingMode", false);
		root.addProperty("inventoryButtonBook", "");
		root.addProperty("useShiftForQuickLookup", false);
		root.addProperty("textOverflowMode", VellumliConfigAccess.TextOverflowMode.RESIZE.name());
		root.addProperty("quickLookupTime", 10);
		return root;
	}

	private static void apply(JsonObject root) {
		disableAdvancementLocking = getBoolean(root, "disableAdvancementLocking", false);
		noAdvancementBooks = getStringList(root, "noAdvancementBooks", new ArrayList<>());
		testingMode = getBoolean(root, "testingMode", false);
		inventoryButtonBook = getString(root, "inventoryButtonBook", "");
		useShiftForQuickLookup = getBoolean(root, "useShiftForQuickLookup", false);
		overflowMode = getEnum(root, "textOverflowMode", VellumliConfigAccess.TextOverflowMode.RESIZE, VellumliConfigAccess.TextOverflowMode.class);
		quickLookupTime = getInt(root, "quickLookupTime", 10);
	}

	private static boolean getBoolean(JsonObject parent, String key, boolean def) {
		JsonElement element = parent.get(key);
		if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isBoolean()) {
			return element.getAsBoolean();
		}
		return def;
	}

	private static String getString(JsonObject parent, String key, String def) {
		JsonElement element = parent.get(key);
		if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
			return element.getAsString();
		}
		return def;
	}

	private static int getInt(JsonObject parent, String key, int def) {
		JsonElement element = parent.get(key);
		if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()) {
			return element.getAsInt();
		}
		return def;
	}

	private static List<String> getStringList(JsonObject parent, String key, List<String> def) {
		JsonElement element = parent.get(key);
		List<String> out = new ArrayList<>();
		if (element != null && element.isJsonArray()) {
			for (JsonElement e : element.getAsJsonArray()) {
				if (e.isJsonPrimitive() && e.getAsJsonPrimitive().isString()) {
					out.add(e.getAsString());
				}
			}
			return out;
		}
		return def;
	}

	private static <T extends Enum<T>> T getEnum(JsonObject parent, String key, T def, Class<T> type) {
		JsonElement element = parent.get(key);
		if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
			try {
				return Enum.valueOf(type, element.getAsString().toUpperCase(java.util.Locale.ROOT));
			} catch (IllegalArgumentException e) {
				com.skd.vellumli.api.VellumliAPI.LOGGER.warn("Invalid value '{}' for config key '{}', using {}", element.getAsString(), key, def);
			}
		}
		return def;
	}
}
